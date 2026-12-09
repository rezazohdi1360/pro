package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.ExamQuestion
import com.example.ui.ExamUiState
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.OnCorrectGreenContainer
import com.example.ui.theme.OnWrongRedContainer
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedContainer
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    uiState: ExamUiState,
    onSpeakQuestion: (ExamQuestion) -> Unit,
    onClearAnswers: () -> Unit,
    onBackToQuiz: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val questions = uiState.questionsInSection
    val answers = uiState.settings.answeredChoices
    val total = questions.size.coerceAtLeast(1)
    val correctCount = questions.count { answers[it.id] == it.correctOptionIndex }
    val wrongCount = questions.count { answers.containsKey(it.id) && answers[it.id] != it.correctOptionIndex }
    val unansweredCount = questions.size - correctCount - wrongCount

    val rawPercent = ((correctCount.toDouble() / total) * 100.0).roundToInt()
    val negativePercent = (((3.0 * correctCount - wrongCount) / (3.0 * total)) * 100.0).roundToInt()
    val displayPercent = if (uiState.settings.negativeMarkingEnabled) negativePercent else rawPercent

    val answeredQuestions = questions.filter { answers.containsKey(it.id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "کارنامه و مرور پاسخ‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = uiState.selectedSection.titleFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("results_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onClearAnswers,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("results_clear_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("پاک کردن پاسخ‌ها")
                    }

                    Button(
                        onClick = onBackToQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("results_continue_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("ادامه آزمون")
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = GoldenAmber,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = "درصد کل: $displayPercent٪",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = if (uiState.settings.negativeMarkingEnabled) {
                                    "محاسبه با اعمال نمره منفی (درصد بدون نمره منفی: $rawPercent٪)"
                                } else {
                                    "محاسبه بدون نمره منفی (درصد با نمره منفی: $negativePercent٪)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                StatBadge(label = "درست", count = correctCount, color = CorrectGreen)
                                StatBadge(label = "نادرست", count = wrongCount, color = WrongRed)
                                StatBadge(label = "نزده", count = unansweredCount, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (answeredQuestions.isEmpty()) {
                            "هنوز به سوالی در این بخش پاسخ نداده‌اید."
                        } else {
                            "مرور سوالات پاسخ‌داده‌شده (${answeredQuestions.size} سوال)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                items(answeredQuestions, key = { it.id }) { q ->
                    val chosen = answers[q.id] ?: -1
                    val isRight = chosen == q.correctOptionIndex

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRight) CorrectGreenContainer else WrongRedContainer,
                        ),
                        border = BorderStroke(1.dp, if (isRight) CorrectGreen else WrongRed),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = if (isRight) CorrectGreen else WrongRed,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "سوال ${q.id} • ${if (isRight) "پاسخ درست" else "پاسخ نادرست"}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRight) OnCorrectGreenContainer else OnWrongRedContainer,
                                    )
                                }

                                IconButton(
                                    onClick = { onSpeakQuestion(q) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "خواندن سوال و جواب درست",
                                        tint = if (isRight) OnCorrectGreenContainer else OnWrongRedContainer,
                                    )
                                }
                            }

                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (q.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl,
                            ) {
                                Text(
                                    text = q.prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isRight) OnCorrectGreenContainer else OnWrongRedContainer,
                                )
                            }

                            if (!isRight && chosen in q.options.indices) {
                                Text(
                                    text = "انتخاب شما: گزینه ${chosen + 1} — ${q.options[chosen]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnWrongRedContainer,
                                )
                            }
                            Text(
                                text = "جواب درست: گزینه ${q.correctOptionNumberFa} — ${q.correctOptionText}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isRight) OnCorrectGreenContainer else OnWrongRedContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = color,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
