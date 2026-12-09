package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.ExamQuestionBank
import com.example.model.AppThemeMode
import com.example.model.ExamSection
import com.example.ui.ExamViewModel
import com.example.ui.components.ActivationDialog
import com.example.ui.screens.AutoSlideScreen
import com.example.ui.screens.ExamHomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.FoodScienceExamTheme

object AppRoutes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val QUIZ = "quiz"
    const val AUTO_SLIDE = "auto_slide"
    const val RESULTS = "results"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ExamViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            FoodScienceExamTheme(themeMode = uiState.settings.themeMode) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FoodScienceExamApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun FoodScienceExamApp(
    viewModel: ExamViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    if (uiState.showActivationDialog) {
        ActivationDialog(
            isActivated = uiState.settings.isActivated,
            isTrialExpired = uiState.settings.isTrialExpired(),
            remainingHours = uiState.settings.remainingTrialHours(),
            deviceRequestCode = uiState.settings.deviceRequestCode,
            feedbackMessage = uiState.activationFeedbackMessage,
            activationSuccess = uiState.activationSuccess,
            onSubmitCode = viewModel::submitActivationCode,
            onDismiss = viewModel::dismissActivationDialog,
        )
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.WELCOME,
    ) {
        composable(AppRoutes.WELCOME) {
            WelcomeScreen(
                isActivated = uiState.settings.isActivated,
                totalQuestionsCount = ExamQuestionBank.allQuestions.size,
                onEnterExamHub = {
                    navController.navigate(AppRoutes.HOME)
                },
                onStartAutoSlide = {
                    viewModel.selectSection(ExamSection.ALL)
                    viewModel.startAutoSlide(fromBeginningIfLockedOrEnd = true)
                    navController.navigate(AppRoutes.AUTO_SLIDE)
                },
                onOpenActivation = viewModel::openActivationDialog,
                onOpenSettings = {
                    navController.navigate(AppRoutes.SETTINGS)
                },
            )
        }

        composable(AppRoutes.HOME) {
            val summaries = viewModel.getSectionSummaries()
            ExamHomeScreen(
                uiState = uiState,
                summaries = summaries,
                onStartQuiz = { section ->
                    viewModel.selectSection(section)
                    navController.navigate(AppRoutes.QUIZ)
                },
                onStartAutoSlide = { section ->
                    viewModel.selectSection(section)
                    viewModel.startAutoSlide(fromBeginningIfLockedOrEnd = true)
                    navController.navigate(AppRoutes.AUTO_SLIDE)
                },
                onOpenResults = {
                    viewModel.selectSection(ExamSection.ALL)
                    navController.navigate(AppRoutes.RESULTS)
                },
                onOpenSettings = {
                    navController.navigate(AppRoutes.SETTINGS)
                },
                onOpenActivation = viewModel::openActivationDialog,
                onToggleLightDark = {
                    val next = if (uiState.settings.themeMode == AppThemeMode.LIGHT) {
                        AppThemeMode.DARK
                    } else {
                        AppThemeMode.LIGHT
                    }
                    viewModel.updateThemeMode(next)
                },
            )
        }

        composable(AppRoutes.QUIZ) {
            QuizScreen(
                uiState = uiState,
                onSelectOption = viewModel::selectAnswer,
                onRevealAndRead = viewModel::revealAndReadCurrentQuestion,
                onGoToAutoSlide = {
                    viewModel.startAutoSlide(fromBeginningIfLockedOrEnd = false)
                    navController.navigate(AppRoutes.AUTO_SLIDE)
                },
                onPrevious = viewModel::previousQuestion,
                onNext = viewModel::nextQuestion,
                onJumpToIndex = { idx -> viewModel.goToQuestion(idx) },
                onFinishExam = {
                    viewModel.submitExam()
                    navController.navigate(AppRoutes.RESULTS)
                },
                onOpenSettings = {
                    navController.navigate(AppRoutes.SETTINGS)
                },
                onOpenActivation = viewModel::openActivationDialog,
                onNavigateBack = {
                    viewModel.stopSpeech()
                    navController.popBackStack()
                },
            )
        }

        composable(AppRoutes.AUTO_SLIDE) {
            AutoSlideScreen(
                uiState = uiState,
                onToggleAutoSlide = viewModel::toggleAutoSlide,
                onSpeakCurrent = {
                    uiState.currentQuestion?.let { viewModel.speakQuestion(it) }
                },
                onPrevious = viewModel::previousQuestion,
                onNext = viewModel::nextQuestion,
                onOpenSettings = {
                    viewModel.pauseAutoSlide()
                    navController.navigate(AppRoutes.SETTINGS)
                },
                onOpenActivation = {
                    viewModel.pauseAutoSlide()
                    viewModel.openActivationDialog()
                },
                onNavigateBack = {
                    viewModel.stopAutoSlideAndSpeech()
                    navController.popBackStack()
                },
            )
        }

        composable(AppRoutes.RESULTS) {
            ResultsScreen(
                uiState = uiState,
                onSpeakQuestion = viewModel::speakQuestion,
                onClearAnswers = viewModel::clearAllAnswers,
                onBackToQuiz = {
                    if (!navController.popBackStack(AppRoutes.QUIZ, inclusive = false)) {
                        navController.navigate(AppRoutes.QUIZ)
                    }
                },
                onNavigateBack = {
                    viewModel.stopSpeech()
                    navController.popBackStack()
                },
            )
        }

        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onUpdateThemeMode = viewModel::updateThemeMode,
                onUpdateTtsEnabled = viewModel::updateTtsEnabled,
                onUpdateReadCorrectAnswer = viewModel::updateReadCorrectAnswer,
                onUpdateReadEnglish = viewModel::updateReadEnglishAloud,
                onUpdateSpeechRate = viewModel::updateSpeechRate,
                onUpdateSlideDuration = viewModel::updateSlideDuration,
                onUpdateWaitForTts = viewModel::updateWaitForTts,
                onUpdateInstantFeedback = viewModel::updateInstantFeedback,
                onUpdateNegativeMarking = viewModel::updateNegativeMarking,
                onTestVoice = viewModel::speakTestSample,
                onRefreshTts = viewModel::refreshTts,
                onOpenActivation = viewModel::openActivationDialog,
                onToggleTrialPreview = viewModel::toggleSimulatedDay3Preview,
                onClearAnswers = viewModel::clearAllAnswers,
                onNavigateBack = {
                    viewModel.stopSpeech()
                    navController.popBackStack()
                },
            )
        }
    }
}
