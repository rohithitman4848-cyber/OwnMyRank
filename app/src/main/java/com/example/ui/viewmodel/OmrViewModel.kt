package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiInsightsService
import com.example.data.local.OmrAttemptEntity
import com.example.data.local.OmrRepository
import com.example.data.local.PersistedActiveSession
import com.example.data.model.AiInsightUiState
import com.example.data.model.AppLanguage
import com.example.data.model.AppScreen
import com.example.data.model.EvaluationCalculator
import com.example.data.model.EvaluationResult
import com.example.data.model.ExamConfig
import com.example.data.model.TimerMode
import com.example.data.model.stringsFor
import com.example.ui.theme.OmrThemeId
import com.example.util.OmrPdfGenerator
import com.example.util.PencilSoundPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "OmrViewModel"

data class OmrUiState(
    val currentScreen: AppScreen = AppScreen.SETUP,
    val setupConfig: ExamConfig = ExamConfig(),
    val activeConfig: ExamConfig = ExamConfig(),
    val answers: Map<Int, String> = emptyMap(),
    val markedForReview: Set<Int> = emptySet(),
    val elapsedSeconds: Long = 0L,
    val remainingSeconds: Long = 3600L,
    val isPaused: Boolean = false,
    val isTimeUp: Boolean = false,
    val showAnswerKeyModal: Boolean = false,
    val currentResult: EvaluationResult? = null,
    val aiInsightState: AiInsightUiState = AiInsightUiState.Idle,
    val isDarkMode: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.EN,
    val isFocusMode: Boolean = false,
    val isExportingPdf: Boolean = false,
    val toastMessage: String? = null
) {
    val activeThemeId: OmrThemeId
        get() = when (currentScreen) {
            AppScreen.SETUP, AppScreen.HISTORY -> setupConfig.themeId
            AppScreen.SHEET -> activeConfig.themeId
            AppScreen.RESULT -> currentResult?.config?.themeId ?: setupConfig.themeId
        }
}

class OmrViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OmrRepository(application.applicationContext)
    private val aiService = AiInsightsService()
    private val soundPlayer = PencilSoundPlayer()

    private val _uiState = MutableStateFlow(
        OmrUiState(
            setupConfig = ExamConfig(themeId = repository.getLastThemeId()),
            isDarkMode = repository.isDarkMode(),
            isSoundEnabled = repository.isSoundEnabled(),
            language = repository.getLanguage()
        )
    )
    val uiState: StateFlow<OmrUiState> = _uiState.asStateFlow()

    val savedSession: StateFlow<PersistedActiveSession?> = repository.activeSession
        .map { entity -> entity?.let { repository.toPersistedSession(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val attemptHistory: StateFlow<List<OmrAttemptEntity>> = repository.attempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var autoSaveJob: Job? = null
    private var aiJob: Job? = null

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        repository.setDarkMode(next)
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun toggleSound() {
        val next = !_uiState.value.isSoundEnabled
        repository.setSoundEnabled(next)
        _uiState.update { it.copy(isSoundEnabled = next) }
    }

    fun toggleFocusMode() {
        _uiState.update { it.copy(isFocusMode = !it.isFocusMode) }
    }

    fun setLanguage(language: AppLanguage) {
        repository.setLanguage(language)
        _uiState.update { it.copy(language = language) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        setLanguage(next)
    }

    fun updateSetupConfig(transform: (ExamConfig) -> ExamConfig) {
        _uiState.update { state ->
            val updated = transform(state.setupConfig)
            if (updated.themeId != state.setupConfig.themeId) {
                repository.setLastThemeId(updated.themeId)
            }
            state.copy(setupConfig = updated)
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.SHEET) {
            stopTimer()
        }
        _uiState.update {
            it.copy(
                currentScreen = screen,
                isFocusMode = if (screen != AppScreen.SHEET) false else it.isFocusMode,
                isPaused = false
            )
        }
    }

    fun navigateBack() {
        when (_uiState.value.currentScreen) {
            AppScreen.HISTORY -> navigateTo(AppScreen.SETUP)
            AppScreen.RESULT -> navigateTo(AppScreen.SETUP)
            AppScreen.SHEET -> {
                scheduleAutoSave(immediate = true)
                navigateTo(AppScreen.SETUP)
            }
            AppScreen.SETUP -> Unit
        }
    }

    fun startNewTest() {
        val rawCfg = _uiState.value.setupConfig
        val safeQuestions = rawCfg.totalQuestions.coerceIn(1, 300)
        val safeMinutes = rawCfg.timerMinutes.coerceIn(1, 600)
        val config = rawCfg.copy(
            examName = rawCfg.examName.trim().ifBlank { "OMR Practice Test" },
            totalQuestions = safeQuestions,
            timerMinutes = safeMinutes
        )
        repository.setLastThemeId(config.themeId)
        val initialRemaining = if (config.timerMode == TimerMode.COUNTDOWN) config.effectiveTimerMinutes * 60L else 0L
        _uiState.update {
            it.copy(
                setupConfig = config,
                activeConfig = config,
                answers = emptyMap(),
                markedForReview = emptySet(),
                elapsedSeconds = 0L,
                remainingSeconds = initialRemaining,
                isPaused = false,
                isTimeUp = false,
                showAnswerKeyModal = false,
                currentScreen = AppScreen.SHEET,
                isFocusMode = false
            )
        }
        scheduleAutoSave(immediate = true)
        startTimer()
    }

    fun toggleExtraTenMinutesForE() {
        val state = _uiState.value
        val nextEnabled = !state.activeConfig.extraTenMinutesForE
        val nextConfig = state.activeConfig.copy(extraTenMinutesForE = nextEnabled)
        val nextRemaining = if (nextConfig.timerMode == TimerMode.COUNTDOWN) {
            if (nextEnabled) state.remainingSeconds + 600L
            else (state.remainingSeconds - 600L).coerceAtLeast(60L)
        } else {
            state.remainingSeconds
        }
        _uiState.update {
            it.copy(
                activeConfig = nextConfig,
                remainingSeconds = nextRemaining,
                isTimeUp = if (nextEnabled && nextConfig.timerMode == TimerMode.COUNTDOWN) false else it.isTimeUp,
                toastMessage = stringsFor(it.language).let { s ->
                    if (nextEnabled) s.toastExtraAdded else s.toastExtraRemoved
                }
            )
        }
        scheduleAutoSave(immediate = true)
    }

    fun toggleBlankPenaltyOnResult(applyPenalty: Boolean) {
        val current = _uiState.value.currentResult ?: return
        val recomputed = EvaluationCalculator.evaluate(
            config = current.config,
            answers = current.answers,
            answerKey = current.answerKey,
            markedForReview = current.markedForReview,
            timeTakenSeconds = current.timeTakenSeconds,
            completedAtMillis = current.completedAtMillis,
            attemptId = current.attemptId,
            aiInsightText = current.aiInsightText,
            applyBlankPenaltyOverride = applyPenalty
        )
        _uiState.update { it.copy(currentResult = recomputed) }
        viewModelScope.launch {
            repository.saveAttempt(recomputed)
        }
    }

    fun resumeSavedSession(session: PersistedActiveSession) {
        _uiState.update {
            it.copy(
                setupConfig = session.config,
                activeConfig = session.config,
                answers = session.answers,
                markedForReview = session.markedForReview,
                elapsedSeconds = session.elapsedSeconds,
                remainingSeconds = session.remainingSeconds,
                isPaused = false,
                isTimeUp = session.config.timerMode == TimerMode.COUNTDOWN && session.remainingSeconds <= 0L,
                showAnswerKeyModal = false,
                currentScreen = AppScreen.SHEET
            )
        }
        startTimer()
    }

    fun discardSavedSession() {
        viewModelScope.launch {
            repository.clearActiveSession()
            showToast(stringsFor(_uiState.value.language).toastDraftDiscarded)
        }
    }

    fun selectBubble(questionNumber: Int, option: String) {
        val state = _uiState.value
        if (state.isPaused) return
        val existing = state.answers[questionNumber]
        if (state.activeConfig.strictMode && existing != null) {
            showToast(stringsFor(state.language).toastStrictLocked)
            return
        }
        val nextAnswers = state.answers.toMutableMap()
        if (existing == option) {
            if (state.activeConfig.strictMode) return
            nextAnswers.remove(questionNumber)
        } else {
            nextAnswers[questionNumber] = option
            if (state.isSoundEnabled) {
                soundPlayer.playScratch()
            }
        }
        _uiState.update { it.copy(answers = nextAnswers) }
        scheduleAutoSave(immediate = true)
    }

    fun clearBubble(questionNumber: Int) {
        val state = _uiState.value
        if (state.isPaused || state.activeConfig.strictMode) return
        if (!state.answers.containsKey(questionNumber)) return
        val nextAnswers = state.answers.toMutableMap().apply { remove(questionNumber) }
        _uiState.update { it.copy(answers = nextAnswers) }
        scheduleAutoSave(immediate = true)
    }

    fun toggleMarkForReview(questionNumber: Int) {
        if (_uiState.value.isPaused) return
        val next = _uiState.value.markedForReview.toMutableSet()
        if (questionNumber in next) next.remove(questionNumber) else next.add(questionNumber)
        _uiState.update { it.copy(markedForReview = next) }
        scheduleAutoSave(immediate = true)
    }

    fun togglePause() {
        val nextPaused = !_uiState.value.isPaused
        _uiState.update { it.copy(isPaused = nextPaused) }
        scheduleAutoSave(immediate = true)
    }

    fun openAnswerKeyModal() {
        _uiState.update { it.copy(showAnswerKeyModal = true, isPaused = true) }
    }

    fun dismissAnswerKeyModal() {
        val shouldResume = _uiState.value.currentScreen == AppScreen.SHEET && !_uiState.value.isTimeUp
        _uiState.update { it.copy(showAnswerKeyModal = false, isPaused = !shouldResume) }
    }

    fun submitWithAnswerKey(answerKey: Map<Int, String>) {
        val state = _uiState.value
        val editingExistingResult = state.currentScreen == AppScreen.RESULT && state.currentResult != null
        val config = if (editingExistingResult) state.currentResult.config else state.activeConfig
        val answers = if (editingExistingResult) state.currentResult.answers else state.answers
        val marked = if (editingExistingResult) state.currentResult.markedForReview else state.markedForReview
        val timeTaken = if (editingExistingResult) state.currentResult.timeTakenSeconds else state.elapsedSeconds
        val existingId = if (editingExistingResult) state.currentResult.attemptId else 0L
        val completedAt = if (editingExistingResult) state.currentResult.completedAtMillis else System.currentTimeMillis()

        stopTimer()
        _uiState.update { it.copy(showAnswerKeyModal = false, isFocusMode = false, isPaused = false) }

        val evaluated = EvaluationCalculator.evaluate(
            config = config,
            answers = answers,
            answerKey = answerKey,
            markedForReview = marked,
            timeTakenSeconds = timeTaken,
            completedAtMillis = completedAt,
            attemptId = existingId
        )

        viewModelScope.launch {
            val savedId = repository.saveAttempt(evaluated)
            if (!editingExistingResult) {
                repository.clearActiveSession()
            }
            val finalResult = evaluated.copy(attemptId = savedId)
            _uiState.update {
                it.copy(
                    currentResult = finalResult,
                    currentScreen = AppScreen.RESULT,
                    aiInsightState = AiInsightUiState.Idle,
                    toastMessage = stringsFor(it.language).let { s ->
                        if (answerKey.isEmpty()) s.toastSheetSaved else s.toastEvaluated
                    }
                )
            }
        }
    }

    fun openHistoryAttempt(entity: OmrAttemptEntity) {
        val result = repository.toEvaluationResult(entity)
        val cachedReport = OmrRepository.decodeInsight(entity.aiInsightJson)
        _uiState.update {
            it.copy(
                currentResult = result,
                currentScreen = AppScreen.RESULT,
                aiInsightState = if (cachedReport != null) {
                    AiInsightUiState.Success(cachedReport)
                } else {
                    AiInsightUiState.Idle
                }
            )
        }
    }

    fun deleteAttempt(id: Long) {
        viewModelScope.launch {
            repository.deleteAttempt(id)
            showToast("Attempt deleted")
        }
    }

    fun generateAiInsights() {
        val result = _uiState.value.currentResult ?: return
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            val lang = _uiState.value.language
            _uiState.update { it.copy(aiInsightState = AiInsightUiState.Loading) }
            try {
                val report = aiService.analyzeAttempt(result, lang)
                repository.updateAttemptInsight(result.attemptId, report)
                _uiState.update { state ->
                    state.copy(
                        aiInsightState = AiInsightUiState.Success(report),
                        currentResult = state.currentResult?.copy(
                            aiInsightText = OmrRepository.encodeInsight(report)
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI insight generation failed", e)
                _uiState.update {
                    it.copy(
                        aiInsightState = AiInsightUiState.Error(
                            e.localizedMessage ?: "Could not generate AI insights right now."
                        )
                    )
                }
            }
        }
    }

    fun exportPdf(onReady: (File) -> Unit) {
        val result = _uiState.value.currentResult ?: return
        if (_uiState.value.isExportingPdf) return
        val lang = _uiState.value.language
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            val outcome = runCatching {
                withContext(Dispatchers.IO) {
                    OmrPdfGenerator.generatePdf(getApplication(), result, lang)
                }
            }
            _uiState.update { it.copy(isExportingPdf = false) }
            outcome.onSuccess { file ->
                onReady(file)
            }.onFailure { err ->
                Log.e(TAG, "PDF generation failed", err)
                showToast("PDF export failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var tickCount = 0
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (state.currentScreen != AppScreen.SHEET) break
                if (state.isPaused) continue

                val mode = state.activeConfig.timerMode
                val nextElapsed = state.elapsedSeconds + 1
                var nextRemaining = state.remainingSeconds
                var timeJustEnded = false

                if (mode == TimerMode.COUNTDOWN) {
                    nextRemaining = (state.remainingSeconds - 1).coerceAtLeast(0L)
                    if (nextRemaining == 0L && !state.isTimeUp) {
                        timeJustEnded = true
                    }
                }

                _uiState.update {
                    it.copy(
                        elapsedSeconds = nextElapsed,
                        remainingSeconds = nextRemaining,
                        isTimeUp = it.isTimeUp || timeJustEnded,
                        showAnswerKeyModal = if (timeJustEnded) true else it.showAnswerKeyModal,
                        isPaused = if (timeJustEnded) true else it.isPaused,
                        toastMessage = if (timeJustEnded) "Time's up! Enter answer key to evaluate." else it.toastMessage
                    )
                }

                tickCount++
                if (tickCount % 5 == 0 || timeJustEnded) {
                    persistCurrentSession()
                }
                if (timeJustEnded) break
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun scheduleAutoSave(immediate: Boolean = false) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            if (!immediate) delay(300L)
            persistCurrentSession()
        }
    }

    private suspend fun persistCurrentSession() {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.SHEET) return
        repository.saveActiveSession(
            config = state.activeConfig,
            answers = state.answers,
            marked = state.markedForReview,
            elapsedSeconds = state.elapsedSeconds,
            remainingSeconds = state.remainingSeconds
        )
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
