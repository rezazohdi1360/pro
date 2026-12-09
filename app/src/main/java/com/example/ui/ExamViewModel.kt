package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.QuestionSpeechHelper
import com.example.audio.TtsStatus
import com.example.data.ExamQuestionBank
import com.example.data.SettingsRepository
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import com.example.model.ExamQuestion
import com.example.model.ExamSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExamUiState(
    val settings: AppSettings = AppSettings(),
    val ttsStatus: TtsStatus = TtsStatus(),
    val selectedSection: ExamSection = ExamSection.ALL,
    val questionsInSection: List<ExamQuestion> = ExamQuestionBank.allQuestions,
    val currentQuestionIndex: Int = 0,
    val isAnswerRevealedInQuiz: Boolean = false,
    val isAutoSlideRunning: Boolean = false,
    val slideRemainingSeconds: Int = 8,
    val slideShowAllOptions: Boolean = true,
    val showActivationDialog: Boolean = false,
    val activationFeedbackMessage: String? = null,
    val activationSuccess: Boolean = false,
    val examSubmitted: Boolean = false,
) {
    val currentQuestion: ExamQuestion?
        get() = questionsInSection.getOrNull(currentQuestionIndex)

    fun isQuestionUnlocked(question: ExamQuestion): Boolean =
        settings.isActivated || !settings.isTrialExpired()
}

data class SectionSummary(
    val section: ExamSection,
    val totalCount: Int,
    val answeredCount: Int,
    val correctCount: Int,
)

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)
    private val speechHelper = QuestionSpeechHelper(application)

    private val _selectedSection = MutableStateFlow(ExamSection.ALL)
    private val _currentIndex = MutableStateFlow(0)
    private val _isAnswerRevealed = MutableStateFlow(false)
    private val _isAutoSlideRunning = MutableStateFlow(false)
    private val _slideRemainingSeconds = MutableStateFlow(8)
    private val _slideShowAllOptions = MutableStateFlow(true)
    private val _showActivationDialog = MutableStateFlow(false)
    private val _activationFeedback = MutableStateFlow<String?>(null)
    private val _activationSuccess = MutableStateFlow(false)
    private val _examSubmitted = MutableStateFlow(false)

    private var autoSlideJob: Job? = null

    val settingsFlow: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val internalFlags = combine(
        _isAnswerRevealed,
        _isAutoSlideRunning,
        _slideRemainingSeconds,
        _slideShowAllOptions,
        _examSubmitted,
    ) { revealed, autoRunning, remaining, showOpts, submitted ->
        InternalSlideFlags(revealed, autoRunning, remaining, showOpts, submitted)
    }

    private val activationFlags = combine(
        _showActivationDialog,
        _activationFeedback,
        _activationSuccess,
    ) { showDialog, feedback, success ->
        Triple(showDialog, feedback, success)
    }

    val uiState: StateFlow<ExamUiState> = combine(
        settingsFlow,
        speechHelper.status,
        _selectedSection,
        _currentIndex,
        internalFlags,
        activationFlags,
    ) { values ->
        val settings = values[0] as AppSettings
        val tts = values[1] as TtsStatus
        val section = values[2] as ExamSection
        val index = values[3] as Int
        val flags = values[4] as InternalSlideFlags
        @Suppress("UNCHECKED_CAST")
        val act = values[5] as Triple<Boolean, String?, Boolean>

        val list = ExamQuestionBank.questionsForSection(section)
        val safeIndex = index.coerceIn(0, (list.size - 1).coerceAtLeast(0))

        ExamUiState(
            settings = settings,
            ttsStatus = tts,
            selectedSection = section,
            questionsInSection = list,
            currentQuestionIndex = safeIndex,
            isAnswerRevealedInQuiz = flags.revealed,
            isAutoSlideRunning = flags.autoRunning,
            slideRemainingSeconds = flags.remaining,
            slideShowAllOptions = flags.showOpts,
            showActivationDialog = act.first,
            activationFeedbackMessage = act.second,
            activationSuccess = act.third,
            examSubmitted = flags.submitted,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ExamUiState())

    init {
        viewModelScope.launch {
            repository.ensureDeviceCodeInitialized()
            val s = settingsFlow.value
            if (s.isTrialExpired() && !s.isActivated) {
                _showActivationDialog.value = true
            }
        }
    }

    fun selectSection(section: ExamSection) {
        stopAutoSlideAndSpeech()
        _selectedSection.value = section
        _currentIndex.value = 0
        _isAnswerRevealed.value = false
        _examSubmitted.value = false
    }

    fun goToQuestion(index: Int, speakIfAutoSlide: Boolean = false) {
        val list = uiState.value.questionsInSection
        if (list.isEmpty()) return
        val safeIndex = index.coerceIn(0, list.lastIndex)
        val target = list[safeIndex]
        if (!uiState.value.isQuestionUnlocked(target)) {
            pauseAutoSlide()
            openActivationDialog()
            return
        }
        _currentIndex.value = safeIndex
        _isAnswerRevealed.value = false
        speechHelper.stop()
        if (speakIfAutoSlide) {
            speakQuestion(target)
        }
    }

    fun nextQuestion() {
        val state = uiState.value
        val next = state.currentQuestionIndex + 1
        if (next < state.questionsInSection.size) {
            goToQuestion(next, speakIfAutoSlide = state.isAutoSlideRunning)
        } else {
            pauseAutoSlide()
        }
    }

    fun previousQuestion() {
        val state = uiState.value
        val prev = state.currentQuestionIndex - 1
        if (prev >= 0) {
            goToQuestion(prev, speakIfAutoSlide = state.isAutoSlideRunning)
        }
    }

    fun selectAnswer(question: ExamQuestion, optionIndex: Int) {
        if (!uiState.value.isQuestionUnlocked(question)) {
            openActivationDialog()
            return
        }
        viewModelScope.launch {
            repository.saveAnswer(question.id, optionIndex)
        }
        if (uiState.value.settings.instantFeedbackInQuiz) {
            _isAnswerRevealed.value = true
        }
    }

    fun revealAndReadCurrentQuestion() {
        val state = uiState.value
        val q = state.currentQuestion ?: return
        if (!state.isQuestionUnlocked(q)) {
            openActivationDialog()
            return
        }
        _isAnswerRevealed.value = true
        speakQuestion(q)
    }

    fun toggleRevealWithoutSpeech() {
        val state = uiState.value
        val q = state.currentQuestion ?: return
        if (!state.isQuestionUnlocked(q)) {
            openActivationDialog()
            return
        }
        _isAnswerRevealed.value = !_isAnswerRevealed.value
    }

    fun speakQuestion(question: ExamQuestion) {
        speechHelper.speakQuestionAndAnswer(question, settingsFlow.value)
    }

    fun speakTestSample() {
        speechHelper.speakTestSample(settingsFlow.value)
    }

    fun stopSpeech() {
        speechHelper.stop()
    }

    fun startAutoSlide(fromBeginningIfLockedOrEnd: Boolean = false) {
        val state = uiState.value
        val list = state.questionsInSection
        if (list.isEmpty()) return

        var idx = state.currentQuestionIndex
        if (fromBeginningIfLockedOrEnd && idx >= list.lastIndex) {
            idx = 0
        }
        val current = list[idx]
        if (!state.isQuestionUnlocked(current)) {
            // Jump to first unlocked question if possible, else ask activation
            val firstUnlocked = list.indexOfFirst { state.isQuestionUnlocked(it) }
            if (firstUnlocked >= 0) {
                idx = firstUnlocked
            } else {
                openActivationDialog()
                return
            }
        }
        _currentIndex.value = idx
        _isAutoSlideRunning.value = true
        startSlideLoop()
    }

    fun pauseAutoSlide() {
        _isAutoSlideRunning.value = false
        autoSlideJob?.cancel()
        autoSlideJob = null
        speechHelper.stop()
    }

    fun toggleAutoSlide() {
        if (_isAutoSlideRunning.value) {
            pauseAutoSlide()
        } else {
            startAutoSlide()
        }
    }

    fun stopAutoSlideAndSpeech() {
        pauseAutoSlide()
    }

    fun toggleSlideShowAllOptions() {
        _slideShowAllOptions.value = !_slideShowAllOptions.value
    }

    private fun startSlideLoop() {
        autoSlideJob?.cancel()
        autoSlideJob = viewModelScope.launch {
            while (_isAutoSlideRunning.value) {
                val state = uiState.value
                val question = state.currentQuestion ?: break
                if (!state.isQuestionUnlocked(question)) {
                    _isAutoSlideRunning.value = false
                    _showActivationDialog.value = true
                    break
                }

                val slideSeconds = settingsFlow.value.slideDurationSeconds
                _slideRemainingSeconds.value = slideSeconds

                if (settingsFlow.value.ttsEnabled) {
                    speechHelper.speakQuestionAndAnswer(question, settingsFlow.value)
                }

                var remaining = slideSeconds
                while (remaining > 0 && _isAutoSlideRunning.value) {
                    _slideRemainingSeconds.value = remaining
                    delay(1000L)
                    remaining--
                }

                // Wait for TTS to finish if configured
                while (_isAutoSlideRunning.value &&
                    settingsFlow.value.waitForTtsBeforeNextSlide &&
                    settingsFlow.value.ttsEnabled &&
                    speechHelper.status.value.isSpeaking
                ) {
                    delay(250L)
                }

                if (!_isAutoSlideRunning.value) break

                val nextIdx = _currentIndex.value + 1
                if (nextIdx >= state.questionsInSection.size) {
                    _isAutoSlideRunning.value = false
                    break
                }
                val nextQ = state.questionsInSection[nextIdx]
                if (!uiState.value.isQuestionUnlocked(nextQ)) {
                    _isAutoSlideRunning.value = false
                    _showActivationDialog.value = true
                    break
                }
                _currentIndex.value = nextIdx
            }
        }
    }

    fun submitExam() {
        stopAutoSlideAndSpeech()
        _examSubmitted.value = true
    }

    fun resetExamSession() {
        stopAutoSlideAndSpeech()
        _examSubmitted.value = false
        _currentIndex.value = 0
        _isAnswerRevealed.value = false
    }

    fun openActivationDialog() {
        _activationFeedback.value = null
        _activationSuccess.value = false
        _showActivationDialog.value = true
    }

    fun dismissActivationDialog() {
        _showActivationDialog.value = false
        _activationFeedback.value = null
    }

    fun submitActivationCode(code: String) {
        if (code.isBlank()) {
            _activationFeedback.value = "لطفاً کد فعال‌سازی را وارد کنید."
            _activationSuccess.value = false
            return
        }
        viewModelScope.launch {
            val deviceCode = settingsFlow.value.deviceRequestCode
            val ok = repository.tryActivate(code, deviceCode)
            if (ok) {
                _activationSuccess.value = true
                _activationFeedback.value = "برنامه با موفقیت فعال‌سازی شد! تمام سوالات آزاد شدند."
            } else {
                _activationSuccess.value = false
                _activationFeedback.value = "کد واردشده معتبر نیست. لطفاً کد صحیح را بررسی کنید."
            }
        }
    }

    fun deactivateForTesting() {
        viewModelScope.launch {
            repository.deactivateForTest()
        }
    }

    fun updateTtsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateTtsEnabled(enabled) }
        if (!enabled) speechHelper.stop()
    }

    fun updateReadCorrectAnswer(enabled: Boolean) {
        viewModelScope.launch { repository.updateReadCorrectAnswer(enabled) }
    }

    fun updateReadEnglishAloud(enabled: Boolean) {
        viewModelScope.launch { repository.updateReadEnglishAloud(enabled) }
    }

    fun updateSpeechRate(rate: Float) {
        viewModelScope.launch { repository.updateSpeechRate(rate) }
    }

    fun updateSlideDuration(seconds: Int) {
        viewModelScope.launch { repository.updateSlideDuration(seconds) }
        if (!_isAutoSlideRunning.value) {
            _slideRemainingSeconds.value = seconds
        }
    }

    fun updateWaitForTts(wait: Boolean) {
        viewModelScope.launch { repository.updateWaitForTts(wait) }
    }

    fun updateInstantFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.updateInstantFeedback(enabled) }
    }

    fun updateNegativeMarking(enabled: Boolean) {
        viewModelScope.launch { repository.updateNegativeMarking(enabled) }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun refreshTts() {
        speechHelper.refreshTtsCapabilities()
    }

    fun toggleSimulatedDay3Preview() {
        viewModelScope.launch {
            val currentlyExpired = settingsFlow.value.isTrialExpired()
            repository.simulateExpiredTrialForDebug(!currentlyExpired)
            if (!currentlyExpired && !settingsFlow.value.isActivated) {
                _showActivationDialog.value = true
            }
        }
    }

    fun clearAllAnswers() {
        viewModelScope.launch {
            repository.clearAnswers()
            _examSubmitted.value = false
            _isAnswerRevealed.value = false
        }
    }

    fun getSectionSummaries(): List<SectionSummary> {
        val answers = settingsFlow.value.answeredChoices
        return ExamSection.entries.map { sec ->
            val questions = ExamQuestionBank.questionsForSection(sec)
            val answered = questions.count { answers.containsKey(it.id) }
            val correct = questions.count { answers[it.id] == it.correctOptionIndex }
            SectionSummary(
                section = sec,
                totalCount = questions.size,
                answeredCount = answered,
                correctCount = correct,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoSlideJob?.cancel()
        speechHelper.shutdown()
    }
}

private data class InternalSlideFlags(
    val revealed: Boolean,
    val autoRunning: Boolean,
    val remaining: Int,
    val showOpts: Boolean,
    val submitted: Boolean,
)
