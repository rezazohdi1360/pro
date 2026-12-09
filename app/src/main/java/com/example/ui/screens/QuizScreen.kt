package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.ExamQuestion
import com.example.ui.ExamUiState
import com.example.ui.components.QuestionGridSheet
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.OnCorrectGreenContainer
import com.example.ui.theme.OnWrongRedContainer
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    uiState: ExamUiState,
    onSelectOption: (ExamQuestion, Int) -> Unit,
    onRevealAndRead: () -> Unit,
    onGoToAutoSlide: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJumpToIndex: (Int) -> Unit,
    onFinishExam: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenActivation: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val question = uiState.currentQuestion
    var showGridSheet by remember { mutableStateOf(false) }
    var passageExpanded by remember(question?.id) { mutableStateOf(true) }

    if (showGridSheet) {
        QuestionGridSheet(
            questions = uiState.questionsInSection,
            currentIndex = uiState.currentQuestionIndex,
            answeredChoices = uiState.settings.answeredChoices,
            isActivated = uiState.settings.isActivated || !uiState.settings.isTrialExpired(),
            instantFeedback = uiState.settings.instantFeedbackInQuiz,
            onSelectIndex = onJumpToIndex,
            onDismiss = { showGridSheet = false },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.selectedSection.shortTitleFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (question != null) {
                            Text(
                                text = "سوال ${uiState.currentQuestionIndex + 1} از ${uiState.questionsInSection.size} • دفترچه: ${question.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("quiz_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showGridSheet = true },
                        modifier = Modifier.testTag("quiz_grid_button"),
                    ) {
                        Icon(Icons.Filled.GridView, contentDescription = "فهرست سوالات")
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("quiz_settings_button"),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "تنظیمات")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = uiState.currentQuestionIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_prev_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("قبلی")
                    }

                    FilledTonalButton(
                        onClick = onFinishExam,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quiz_finish_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کارنامه")
                    }

                    Button(
                        onClick = onNext,
                        enabled = uiState.currentQuestionIndex < uiState.questionsInSection.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("بعدی")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
    ) { innerPadding ->
        if (question == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("سوالی در این بخش یافت نشد.")
            }
            return@Scaffold
        }

        val unlocked = uiState.isQuestionUnlocked(question)
        val chosenIndex = uiState.settings.answeredChoices[question.id]
        val showSolution = uiState.isAnswerRevealedInQuiz ||
            (chosenIndex != null && uiState.settings.instantFeedbackInQuiz)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isLandscapeWide = maxWidth >= 620.dp

            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(modifier = Modifier.widthIn(max = 600.dp)) {
                        LockedQuestionCard(
                            questionId = question.id,
                            onActivateClick = onOpenActivation,
                        )
                    }
                }
            } else if (isLandscapeWide) {
                // Landscape / Wide two-pane layout: Question on one pane, 4 Options -> Explanation on the other
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LinearProgressIndicator(
                        progress = {
                            (uiState.currentQuestionIndex + 1).toFloat() /
                                uiState.questionsInSection.size.coerceAtLeast(1)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            QuizActionButtonsRow(
                                onRevealAndRead = onRevealAndRead,
                                onGoToAutoSlide = onGoToAutoSlide,
                            )
                            QuestionHeaderAndPassage(
                                question = question,
                                passageExpanded = passageExpanded,
                                onTogglePassage = { passageExpanded = !passageExpanded },
                            )
                            QuestionPromptCard(question = question)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OptionsListColumn(
                                question = question,
                                chosenIndex = chosenIndex,
                                showSolution = showSolution,
                                onSelectOption = { idx -> onSelectOption(question, idx) },
                            )
                            ExplanationBelowOptions(
                                question = question,
                                visible = showSolution,
                            )
                        }
                    }
                }
            } else {
                // Portrait vertical layout: Action bar -> Question -> 4 Answers -> Explanation below
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LinearProgressIndicator(
                        progress = {
                            (uiState.currentQuestionIndex + 1).toFloat() /
                                uiState.questionsInSection.size.coerceAtLeast(1)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )

                    QuizActionButtonsRow(
                        onRevealAndRead = onRevealAndRead,
                        onGoToAutoSlide = onGoToAutoSlide,
                    )

                    QuestionHeaderAndPassage(
                        question = question,
                        passageExpanded = passageExpanded,
                        onTogglePassage = { passageExpanded = !passageExpanded },
                    )

                    // 1. ابتدا سوال
                    QuestionPromptCard(question = question)

                    // 2. سپس ۴ جواب (و رنگی شدن گزینه درست)
                    OptionsListColumn(
                        question = question,
                        chosenIndex = chosenIndex,
                        showSolution = showSolution,
                        onSelectOption = { idx -> onSelectOption(question, idx) },
                    )

                    // 3. توضیحات در زیر
                    ExplanationBelowOptions(
                        question = question,
                        visible = showSolution,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizActionButtonsRow(
    onRevealAndRead: () -> Unit,
    onGoToAutoSlide: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onRevealAndRead,
            modifier = Modifier
                .weight(1.35f)
                .height(48.dp)
                .testTag("reveal_and_read_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CorrectGreen,
                contentColor = Color.White,
            ),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "نمایش جواب درست و خواندن",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }

        FilledTonalButton(
            onClick = onGoToAutoSlide,
            modifier = Modifier
                .weight(0.95f)
                .height(48.dp)
                .testTag("switch_to_autoslide_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "اسلاید خودکار",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun QuestionHeaderAndPassage(
    question: ExamQuestion,
    passageExpanded: Boolean,
    onTogglePassage: () -> Unit,
) {
    if (!question.subHeader.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = question.subHeader,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
    }

    if (!question.passageText.isNullOrBlank()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Surface(
                    onClick = onTogglePassage,
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = question.passageTitle ?: "متن درک مطلب",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Icon(
                            imageVector = if (passageExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "باز و بسته کردن متن",
                        )
                    }
                }
                AnimatedVisibility(visible = passageExpanded) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (question.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
                    ) {
                        Text(
                            text = question.passageText,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionPromptCard(question: ExamQuestion) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (question.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Text(
                    text = "${question.id}- ${question.prompt}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun OptionsListColumn(
    question: ExamQuestion,
    chosenIndex: Int?,
    showSolution: Boolean,
    onSelectOption: (Int) -> Unit,
) {
    val optionLabelsFa = listOf("۱", "۲", "۳", "۴")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEachIndexed { index, optionText ->
            val isSelected = chosenIndex == index
            val isCorrect = index == question.correctOptionIndex

            val containerColor = when {
                showSolution && isCorrect -> CorrectGreenContainer
                showSolution && isSelected && !isCorrect -> WrongRedContainer
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                showSolution && isCorrect -> CorrectGreen
                showSolution && isSelected && !isCorrect -> WrongRed
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            }
            val textColor = when {
                showSolution && isCorrect -> OnCorrectGreenContainer
                showSolution && isSelected && !isCorrect -> OnWrongRedContainer
                else -> MaterialTheme.colorScheme.onSurface
            }

            Surface(
                onClick = { onSelectOption(index) },
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                border = BorderStroke(if (isSelected || (showSolution && isCorrect)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("option_$index"),
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (question.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                showSolution && isCorrect -> CorrectGreen
                                showSolution && isSelected && !isCorrect -> WrongRed
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (question.isLtr) "${index + 1}" else optionLabelsFa[index],
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected || (showSolution && isCorrect)) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            fontWeight = if (showSolution && isCorrect) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )

                        if (showSolution && isCorrect) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "پاسخ درست",
                                tint = CorrectGreen,
                            )
                        } else if (showSolution && isSelected && !isCorrect) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "پاسخ نادرست",
                                tint = WrongRed,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationBelowOptions(
    question: ExamQuestion,
    visible: Boolean,
) {
    AnimatedVisibility(visible = visible) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CorrectGreenContainer),
            border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = CorrectGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "پاسخ درست: گزینه ${question.correctOptionNumberFa}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnCorrectGreenContainer,
                    )
                }
                if (question.explanationFa.isNotBlank()) {
                    Text(
                        text = question.explanationFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnCorrectGreenContainer,
                    )
                }
            }
        }
    }
}

@Composable
fun LockedQuestionCard(
    questionId: Int,
    onActivateClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "قفل",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp),
            )
            Text(
                text = "سوال شماره $questionId نیازمند فعال‌سازی دائمی است",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "مهلت ۲ روزه رایگان به پایان رسیده است. برای باز کردن همه سوالات، برنامه را فعال کنید.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onActivateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("locked_card_activate_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("فعال‌سازی برنامه")
            }
        }
    }
}
