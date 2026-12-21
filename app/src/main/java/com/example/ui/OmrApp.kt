package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppScreen
import com.example.data.model.stringsFor
import com.example.ui.components.AnswerKeyModal
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OmrSheetScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.OmrSheetTheme
import com.example.ui.viewmodel.OmrViewModel
import com.example.util.ShareHelper

@Composable
fun OmrApp(viewModel: OmrViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedSession by viewModel.savedSession.collectAsStateWithLifecycle()
    val attemptHistory by viewModel.attemptHistory.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    OmrSheetTheme(
        omrThemeId = uiState.activeThemeId,
        darkTheme = uiState.isDarkMode,
        language = uiState.language
    ) {
        val s = stringsFor(uiState.language)
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.currentScreen) {
                    AppScreen.SETUP -> {
                        SetupScreen(
                            config = uiState.setupConfig,
                            isDarkMode = uiState.isDarkMode,
                            language = uiState.language,
                            historyCount = attemptHistory.size,
                            savedSession = savedSession,
                            onConfigChange = viewModel::updateSetupConfig,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenHistory = { viewModel.navigateTo(AppScreen.HISTORY) },
                            onStartTest = viewModel::startNewTest,
                            onResumeSession = viewModel::resumeSavedSession,
                            onDiscardSession = viewModel::discardSavedSession
                        )
                    }

                    AppScreen.SHEET -> {
                        OmrSheetScreen(
                            config = uiState.activeConfig,
                            answers = uiState.answers,
                            markedForReview = uiState.markedForReview,
                            elapsedSeconds = uiState.elapsedSeconds,
                            remainingSeconds = uiState.remainingSeconds,
                            isPaused = uiState.isPaused,
                            isSoundEnabled = uiState.isSoundEnabled,
                            isDarkMode = uiState.isDarkMode,
                            language = uiState.language,
                            isFocusMode = uiState.isFocusMode,
                            onBack = viewModel::navigateBack,
                            onSelectBubble = viewModel::selectBubble,
                            onClearBubble = viewModel::clearBubble,
                            onToggleMark = viewModel::toggleMarkForReview,
                            onTogglePause = viewModel::togglePause,
                            onToggleExtraTenMin = viewModel::toggleExtraTenMinutesForE,
                            onToggleSound = viewModel::toggleSound,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleFocusMode = viewModel::toggleFocusMode,
                            onOpenSubmitModal = viewModel::openAnswerKeyModal
                        )
                    }

                    AppScreen.RESULT -> {
                        val res = uiState.currentResult
                        if (res != null) {
                            ResultScreen(
                                result = res,
                                aiState = uiState.aiInsightState,
                                isExportingPdf = uiState.isExportingPdf,
                                language = uiState.language,
                                onBack = viewModel::navigateBack,
                                onOpenHistory = { viewModel.navigateTo(AppScreen.HISTORY) },
                                onToggleLanguage = viewModel::toggleLanguage,
                                onEditAnswerKey = viewModel::openAnswerKeyModal,
                                onToggleBlankPenalty = viewModel::toggleBlankPenaltyOnResult,
                                onGenerateAiInsights = viewModel::generateAiInsights,
                                onDownloadPdf = {
                                    viewModel.exportPdf { file ->
                                        ShareHelper.sharePdf(
                                            context = context,
                                            pdfFile = file,
                                            title = "${res.config.examName} OMR Sheet"
                                        )
                                    }
                                },
                                onCopiedToast = { viewModel.showToast(s.toastCopied) }
                            )
                        } else {
                            LaunchedEffect(Unit) { viewModel.navigateTo(AppScreen.SETUP) }
                        }
                    }

                    AppScreen.HISTORY -> {
                        HistoryScreen(
                            attempts = attemptHistory,
                            onBack = viewModel::navigateBack,
                            onOpenAttempt = viewModel::openHistoryAttempt,
                            onDeleteAttempt = viewModel::deleteAttempt
                        )
                    }
                }

                if (uiState.showAnswerKeyModal) {
                    val editingResult = uiState.currentResult
                    val targetConfig = if (uiState.currentScreen == AppScreen.RESULT && editingResult != null) {
                        editingResult.config
                    } else {
                        uiState.activeConfig
                    }
                    val existingKey = if (uiState.currentScreen == AppScreen.RESULT && editingResult != null) {
                        editingResult.answerKey
                    } else {
                        emptyMap()
                    }
                    AnswerKeyModal(
                        config = targetConfig,
                        initialKey = existingKey,
                        isTimeUp = uiState.isTimeUp,
                        onDismiss = viewModel::dismissAnswerKeyModal,
                        onEvaluate = viewModel::submitWithAnswerKey
                    )
                }
            }
        }
    }
}
