package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.model.AppSettings
import com.example.model.ExamQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class TtsStatus(
    val isReady: Boolean = false,
    val persianSupported: Boolean = false,
    val englishSupported: Boolean = false,
    val isSpeaking: Boolean = false,
    val needsPersianVoiceInstall: Boolean = false,
    val activeEngineName: String = "",
    val statusNote: String = "در حال آماده‌سازی موتور صوتی...",
)

class QuestionSpeechHelper(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var resolvedPersianLocale: Locale = Locale("fa", "IR")
    private var resolvedPersianVoice: Voice? = null
    private var resolvedEnglishVoice: Voice? = null
    private var triedGoogleEngineFallback = false

    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    init {
        initEngine(enginePackage = null)
    }

    private fun initEngine(enginePackage: String?) {
        tts?.stop()
        tts?.shutdown()
        tts = TextToSpeech(
            appContext,
            { initStatus ->
                if (initStatus == TextToSpeech.SUCCESS) {
                    onEngineInitialized(enginePackage)
                } else if (!triedGoogleEngineFallback && enginePackage == null) {
                    triedGoogleEngineFallback = true
                    initEngine("com.google.android.tts")
                } else {
                    _status.value = TtsStatus(
                        isReady = false,
                        persianSupported = false,
                        englishSupported = false,
                        isSpeaking = false,
                        needsPersianVoiceInstall = true,
                        statusNote = "موتور صوتی روی دستگاه در دسترس نیست. لطفاً موتور گفتار گوگل را بررسی کنید.",
                    )
                }
            },
            enginePackage,
        )
    }

    private fun onEngineInitialized(enginePackage: String?) {
        val engine = tts ?: return

        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _status.value = _status.value.copy(isSpeaking = true)
            }

            override fun onDone(utteranceId: String?) {
                _status.value = _status.value.copy(isSpeaking = false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _status.value = _status.value.copy(isSpeaking = false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _status.value = _status.value.copy(isSpeaking = false)
            }
        })

        // Detect Persian voice across fa-IR, fa, pes, fas
        val persianVoice = findBestVoice(engine, listOf("fa", "pes", "fas"))
        val faIrAvail = runCatching { engine.isLanguageAvailable(Locale("fa", "IR")) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        val faAvail = runCatching { engine.isLanguageAvailable(Locale("fa")) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)

        val faOk = persianVoice != null ||
            faIrAvail >= TextToSpeech.LANG_AVAILABLE ||
            faAvail >= TextToSpeech.LANG_AVAILABLE

        // If default engine has no Persian voice, try switching to Google TTS or any engine supporting fa
        if (!faOk && !triedGoogleEngineFallback) {
            triedGoogleEngineFallback = true
            val googleInstalled = runCatching {
                engine.engines.any { it.name == "com.google.android.tts" }
            }.getOrDefault(false)
            if (googleInstalled && enginePackage != "com.google.android.tts") {
                initEngine("com.google.android.tts")
                return
            }
        }

        resolvedPersianVoice = persianVoice
        resolvedPersianLocale = when {
            persianVoice != null -> persianVoice.locale
            faIrAvail >= TextToSpeech.LANG_AVAILABLE -> Locale("fa", "IR")
            else -> Locale("fa")
        }

        val englishVoice = findBestVoice(engine, listOf("en"))
        resolvedEnglishVoice = englishVoice
        val enAvail = runCatching { engine.isLanguageAvailable(Locale.US) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        val enOk = englishVoice != null || enAvail >= TextToSpeech.LANG_AVAILABLE

        val engineLabel = engine.defaultEngine ?: enginePackage ?: "پیش‌فرض سیستم"
        val note = when {
            faOk && enOk -> "صدای فارسی و انگلیسی آماده پخش است ($engineLabel)."
            faOk -> "صدای فارسی آماده پخش است ($engineLabel)."
            enOk -> "داده صدای فارسی روی دستگاه نصب نیست؛ برای پخش فارسی از دکمه «نصب صدای فارسی» استفاده کنید."
            else -> "موتور گفتار فارسی روی دستگاه یافت نشد."
        }

        _status.value = TtsStatus(
            isReady = true,
            persianSupported = faOk,
            englishSupported = enOk,
            isSpeaking = false,
            needsPersianVoiceInstall = !faOk,
            activeEngineName = engineLabel,
            statusNote = note,
        )
    }

    private fun findBestVoice(engine: TextToSpeech, langCodes: List<String>): Voice? {
        val voices = runCatching { engine.voices }.getOrNull() ?: return null
        val candidates = voices.filter { voice ->
            val lang = voice.locale.language.lowercase(Locale.ROOT)
            langCodes.any { it == lang }
        }
        if (candidates.isEmpty()) return null
        // Prefer local (non-network) high quality voice first, otherwise any matching voice
        return candidates.firstOrNull { !it.isNetworkConnectionRequired }
            ?: candidates.firstOrNull()
    }

    fun speakQuestionAndAnswer(question: ExamQuestion, settings: AppSettings) {
        val engine = tts ?: return
        if (!settings.ttsEnabled || !_status.value.isReady) {
            stop()
            return
        }
        if (question.isLtr && !settings.readEnglishAloud) {
            stop()
            return
        }

        engine.setSpeechRate(settings.speechRate)

        val cleanPrompt = cleanForSpeech(question.prompt)
        val cleanAnswer = cleanForSpeech(question.correctOptionText)

        if (question.isLtr) {
            resolvedEnglishVoice?.let { runCatching { engine.voice = it } }
            engine.language = Locale.US

            val textToSpeak = if (settings.readCorrectAnswerAloud) {
                "Question ${question.id}. $cleanPrompt. Correct answer: choice ${question.correctOptionIndex + 1}, $cleanAnswer."
            } else {
                "Question ${question.id}. $cleanPrompt."
            }
            speakInternal(engine, textToSpeak)
        } else {
            // Always configure Persian voice/locale and attempt playback if supported
            if (!_status.value.persianSupported) {
                // Retry language selection dynamically in case user just installed TTS voice data
                val retryVoice = findBestVoice(engine, listOf("fa", "pes", "fas"))
                val retryAvail = runCatching { engine.isLanguageAvailable(Locale("fa", "IR")) }
                    .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (retryVoice != null || retryAvail >= TextToSpeech.LANG_AVAILABLE) {
                    resolvedPersianVoice = retryVoice
                    resolvedPersianLocale = retryVoice?.locale ?: Locale("fa", "IR")
                    _status.value = _status.value.copy(
                        persianSupported = true,
                        needsPersianVoiceInstall = false,
                        statusNote = "صدای فارسی آماده پخش است.",
                    )
                } else {
                    stop()
                    return
                }
            }

            resolvedPersianVoice?.let { runCatching { engine.voice = it } }
            val langResult = engine.setLanguage(resolvedPersianLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale("fa"))
            }

            val textToSpeak = if (settings.readCorrectAnswerAloud) {
                "سوال ${question.id}. $cleanPrompt. جواب درست، گزینه ${question.correctOptionNumberFa}: $cleanAnswer."
            } else {
                "سوال ${question.id}. $cleanPrompt."
            }
            speakInternal(engine, textToSpeak)
        }
    }

    fun speakTestSample(settings: AppSettings) {
        val engine = tts ?: return
        if (!_status.value.isReady) return
        engine.setSpeechRate(settings.speechRate)

        if (_status.value.persianSupported) {
            resolvedPersianVoice?.let { runCatching { engine.voice = it } }
            engine.language = resolvedPersianLocale
            speakInternal(
                engine,
                "آزمون کارشناسی ارشد صنایع غذایی سال ۱۴۰۵. صدای خواندن فارسی فعال است.",
            )
        } else if (_status.value.englishSupported) {
            resolvedEnglishVoice?.let { runCatching { engine.voice = it } }
            engine.language = Locale.US
            speakInternal(
                engine,
                "Persian voice data is not installed on this device. English voice is ready.",
            )
        }
    }

    private fun speakInternal(engine: TextToSpeech, text: String) {
        _status.value = _status.value.copy(isSpeaking = true)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val utteranceId = UUID.randomUUID().toString()
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (result == TextToSpeech.ERROR) {
            _status.value = _status.value.copy(isSpeaking = false)
        }
    }

    fun refreshTtsCapabilities() {
        initEngine(enginePackage = null)
    }

    fun stop() {
        tts?.stop()
        if (_status.value.isSpeaking) {
            _status.value = _status.value.copy(isSpeaking = false)
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun cleanForSpeech(raw: String): String {
        return raw
            .replace(Regex("\\.{3,}"), " جای خالی ")
            .replace("×", " ضربدر ")
            .replace("≠", " مخالف ")
            .replace("√", " رادیکال ")
            .replace("π", " پی ")
            .replace("٪", " درصد ")
            .replace("%", " درصد ")
            .replace("\n", "، ")
            .trim()
    }

    companion object {
        fun openInstallPersianVoice(context: Context) {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(installIntent)
                true
            }.getOrDefault(false)

            if (!started) {
                val settingsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(settingsIntent) }
            }
        }
    }
}
