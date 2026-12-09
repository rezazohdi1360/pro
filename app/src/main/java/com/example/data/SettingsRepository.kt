package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.abs

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "food_exam_1405_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val IS_ACTIVATED = booleanPreferencesKey("is_activated")
        val ACTIVATION_CODE = stringPreferencesKey("activation_code")
        val DEVICE_REQUEST_CODE = stringPreferencesKey("device_request_code")
        val FIRST_LAUNCH_MS = longPreferencesKey("first_launch_ms")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val READ_CORRECT_ANSWER = booleanPreferencesKey("read_correct_answer")
        val READ_ENGLISH_ALOUD = booleanPreferencesKey("read_english_aloud")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SLIDE_DURATION_SEC = intPreferencesKey("slide_duration_sec")
        val WAIT_FOR_TTS = booleanPreferencesKey("wait_for_tts")
        val INSTANT_FEEDBACK = booleanPreferencesKey("instant_feedback")
        val NEGATIVE_MARKING = booleanPreferencesKey("negative_marking")
        val ANSWERED_CHOICES = stringPreferencesKey("answered_choices")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val storedDeviceCode = prefs[Keys.DEVICE_REQUEST_CODE] ?: generateDeviceCode()
        val themeId = prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.id
        val themeMode = AppThemeMode.entries.firstOrNull { it.id == themeId } ?: AppThemeMode.LIGHT
        AppSettings(
            isActivated = prefs[Keys.IS_ACTIVATED] ?: false,
            activationCode = prefs[Keys.ACTIVATION_CODE] ?: "",
            deviceRequestCode = storedDeviceCode,
            firstLaunchTimestampMs = prefs[Keys.FIRST_LAUNCH_MS] ?: 0L,
            themeMode = themeMode,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            readCorrectAnswerAloud = prefs[Keys.READ_CORRECT_ANSWER] ?: true,
            readEnglishAloud = prefs[Keys.READ_ENGLISH_ALOUD] ?: true,
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.6f),
            slideDurationSeconds = (prefs[Keys.SLIDE_DURATION_SEC] ?: 8).coerceIn(3, 30),
            waitForTtsBeforeNextSlide = prefs[Keys.WAIT_FOR_TTS] ?: true,
            instantFeedbackInQuiz = prefs[Keys.INSTANT_FEEDBACK] ?: true,
            negativeMarkingEnabled = prefs[Keys.NEGATIVE_MARKING] ?: false,
            answeredChoices = decodeAnswers(prefs[Keys.ANSWERED_CHOICES] ?: ""),
        )
    }

    suspend fun ensureDeviceCodeInitialized() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.DEVICE_REQUEST_CODE].isNullOrBlank()) {
                prefs[Keys.DEVICE_REQUEST_CODE] = generateDeviceCode()
            }
            if ((prefs[Keys.FIRST_LAUNCH_MS] ?: 0L) <= 0L) {
                prefs[Keys.FIRST_LAUNCH_MS] = System.currentTimeMillis()
            }
        }
    }

    suspend fun tryActivate(rawInput: String, deviceCode: String): Boolean {
        val normalized = normalizeDigitsAndCase(rawInput)
        val expectedDeviceKey = expectedCodeForDevice(deviceCode)
        val isValid = normalized == PRIMARY_ACTIVATION_CODE ||
            normalized == UNIVERSAL_ACTIVATION_CODE ||
            normalized == ALT_ACTIVATION_CODE ||
            normalized == expectedDeviceKey

        if (isValid) {
            context.dataStore.edit { prefs ->
                prefs[Keys.IS_ACTIVATED] = true
                prefs[Keys.ACTIVATION_CODE] = normalized
            }
        }
        return isValid
    }

    suspend fun deactivateForTest() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ACTIVATED] = false
            prefs[Keys.ACTIVATION_CODE] = ""
        }
    }

    suspend fun updateTtsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun updateReadCorrectAnswer(enabled: Boolean) {
        context.dataStore.edit { it[Keys.READ_CORRECT_ANSWER] = enabled }
    }

    suspend fun updateReadEnglishAloud(enabled: Boolean) {
        context.dataStore.edit { it[Keys.READ_ENGLISH_ALOUD] = enabled }
    }

    suspend fun updateSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.6f) }
    }

    suspend fun updateSlideDuration(seconds: Int) {
        context.dataStore.edit { it[Keys.SLIDE_DURATION_SEC] = seconds.coerceIn(3, 30) }
    }

    suspend fun updateWaitForTts(wait: Boolean) {
        context.dataStore.edit { it[Keys.WAIT_FOR_TTS] = wait }
    }

    suspend fun updateInstantFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INSTANT_FEEDBACK] = enabled }
    }

    suspend fun updateNegativeMarking(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NEGATIVE_MARKING] = enabled }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun simulateExpiredTrialForDebug(expired: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FIRST_LAUNCH_MS] = if (expired) {
                System.currentTimeMillis() - AppSettings.TRIAL_DURATION_MS - 60_000L
            } else {
                System.currentTimeMillis()
            }
        }
    }

    suspend fun saveAnswer(questionId: Int, optionIndex: Int) {
        context.dataStore.edit { prefs ->
            val current = decodeAnswers(prefs[Keys.ANSWERED_CHOICES] ?: "").toMutableMap()
            current[questionId] = optionIndex
            prefs[Keys.ANSWERED_CHOICES] = encodeAnswers(current)
        }
    }

    suspend fun clearAnswers() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ANSWERED_CHOICES)
        }
    }

    private fun generateDeviceCode(): String {
        val seed = (System.currentTimeMillis() xor android.os.Build.MODEL.hashCode().toLong())
        val num = (abs(seed) % 8999) + 1000
        return "FS1405-$num"
    }

    companion object {
        const val PRIMARY_ACTIVATION_CODE = "2118"
        const val UNIVERSAL_ACTIVATION_CODE = "14051405"
        const val ALT_ACTIVATION_CODE = "ARSHAD1405"

        fun expectedCodeForDevice(deviceCode: String): String {
            val digits = deviceCode.filter { it.isDigit() }
            val num = digits.toIntOrNull() ?: 1405
            val checksum = ((num * 37) + 1405) % 9000 + 1000
            return "1405$checksum"
        }

        fun normalizeDigitsAndCase(input: String): String {
            val sb = StringBuilder()
            for (ch in input.trim()) {
                when (ch) {
                    in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                    in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                    '-', ' ' -> Unit
                    else -> sb.append(ch.uppercaseChar())
                }
            }
            return sb.toString()
        }

        private fun encodeAnswers(map: Map<Int, Int>): String =
            map.entries.joinToString(",") { "${it.key}:${it.value}" }

        private fun decodeAnswers(raw: String): Map<Int, Int> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val qId = parts[0].toIntOrNull()
                    val opt = parts[1].toIntOrNull()
                    if (qId != null && opt != null) qId to opt else null
                } else {
                    null
                }
            }.toMap()
        }
    }
}
