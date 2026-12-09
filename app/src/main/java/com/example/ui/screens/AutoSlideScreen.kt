package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.audio.QuestionSpeechHelper
import com.example.model.ExamQuestion
import com.example.ui.ExamUiState
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.OnCorrectGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoSlideScreen(
    uiState: ExamUiState,
    onToggleAutoSlide: () -> Unit,
    onSpeakCurrent: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenActivation: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val question = uiState.currentQuestion
    val totalDuration = uiState.settings.slideDurationSeconds.coerceAtLeast(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "نمایش و خواندن سوال و جواب",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = uiState.selectedSection.shortTitleFa +
                                if (question != null) " • سوال ${question.id}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("slide_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("slide_settings_button"),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "تنظیمات خواندن و زمان اسلاید")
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPrevious,
                            enabled = uiState.currentQuestionIndex > 0,
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("slide_prev_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("قبلی")
                        }

                        Button(
                            onClick = onToggleAutoSlide,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("slide_play_pause_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isAutoSlideRunning) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            ),
                        ) {
                            Icon(
                                imageVector = if (uiState.isAutoSlideRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isAutoSlideRunning) "توقف اسلاید" else "شروع اسلاید خودکار",
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedButton(
                            onClick = onNext,
                            enabled = uiState.currentQuestionIndex < uiState.questionsInSection.lastIndex,
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("slide_next_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("بعدی")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }

                    FilledTonalButton(
                        onClick = onSpeakCurrent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("slide_speak_now_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "خواندن همین سوال با جواب درست",
                            fontWeight = FontWeight.SemiBold,
                        )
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
                Text("سوالی موجود نیست.")
            }
            return@Scaffold
        }

        val unlocked = uiState.isQuestionUnlocked(question)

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
                // Landscape layout: Timer + Question on one pane, 4 Colored Options -> Explanation on the other
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SlideTimerCard(
                        uiState = uiState,
                        question = question,
                        totalDuration = totalDuration,
                        onInstallVoice = { QuestionSpeechHelper.openInstallPersianVoice(context) },
                    )
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SlideQuestionCard(
                                question = question,
                                index = uiState.currentQuestionIndex,
                                total = uiState.questionsInSection.size,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SlideFourOptionsWithCorrectHighlighted(question = question)
                            SlideExplanationCard(question = question)
                        }
                    }
                }
            } else {
                // Portrait layout: Timer -> Question -> 4 Options (correct colored green) -> Explanation below
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SlideTimerCard(
                        uiState = uiState,
                        question = question,
                        totalDuration = totalDuration,
                        onInstallVoice = { QuestionSpeechHelper.openInstallPersianVoice(context) },
                    )

                    // 1. ابتدا سوال
                    SlideQuestionCard(
                        question = question,
                        index = uiState.currentQuestionIndex,
                        total = uiState.questionsInSection.size,
                    )

                    // 2. سپس ۴ جواب و گزینه درست رنگی شود
                    SlideFourOptionsWithCorrectHighlighted(question = question)

                    // 3. توضیحات در زیر قرار گیرد
                    SlideExplanationCard(question = question)
                }
            }
        }
    }
}

@Composable
private fun SlideTimerCard(
    uiState: ExamUiState,
    question: ExamQuestion,
    totalDuration: Int,
    onInstallVoice: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (uiState.isAutoSlideRunning) {
                            "اسلاید بعدی تا ${uiState.slideRemainingSeconds} ثانیه"
                        } else {
                            "مدت اسلاید: $totalDuration ثانیه"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (uiState.ttsStatus.isSpeaking) {
                        CorrectGreenContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.ttsEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = null,
                            tint = if (uiState.ttsStatus.isSpeaking) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when {
                                !uiState.settings.ttsEnabled -> "صدا خاموش"
                                uiState.ttsStatus.isSpeaking -> "در حال خواندن..."
                                else -> "آماده خواندن"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = {
                    if (uiState.isAutoSlideRunning) {
                        uiState.slideRemainingSeconds.toFloat() / totalDuration
                    } else {
                        (uiState.currentQuestionIndex + 1).toFloat() /
                            uiState.questionsInSection.size.coerceAtLeast(1)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
            )

            if (uiState.settings.ttsEnabled && uiState.ttsStatus.needsPersianVoiceInstall && !question.isLtr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "داده صدای فارسی روی گوشی نصب نیست",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onInstallVoice) {
                        Text("نصب صدای فارسی")
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideQuestionCard(
    question: ExamQuestion,
    index: Int,
    total: Int,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (question.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "سوال ${index + 1} از $total • دفترچه ${question.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${question.id}- ${question.prompt}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SlideFourOptionsWithCorrectHighlighted(question: ExamQuestion) {
    val optionLabelsFa = listOf("۱", "۲", "۳", "۴")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.forEachIndexed { idx, opt ->
            val isCorrect = idx == question.correctOptionIndex
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isCorrect) CorrectGreenContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isCorrect) 2.dp else 1.dp,
                    color = if (isCorrect) CorrectGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (isCorrect) "slide_correct_option" else "slide_option_$idx"),
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (question.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isCorrect) CorrectGreen else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (question.isLtr) "${idx + 1}" else optionLabelsFa[idx],
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCorrect) OnCorrectGreenContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (isCorrect) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "جواب درست",
                                tint = CorrectGreen,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideExplanationCard(question: ExamQuestion) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CorrectGreenContainer),
        border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slide_explanation_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = CorrectGreen,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "توضیحات (گزینه درست: ${question.correctOptionNumberFa})",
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
