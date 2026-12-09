package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamSection
import com.example.ui.ExamUiState
import com.example.ui.SectionSummary
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.GoldenAmberSoft
import com.example.ui.theme.OnCorrectGreenContainer
import com.example.ui.theme.OnGoldenAmber
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBlueLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamHomeScreen(
    uiState: ExamUiState,
    summaries: List<SectionSummary>,
    onStartQuiz: (ExamSection) -> Unit,
    onStartAutoSlide: (ExamSection) -> Unit,
    onOpenResults: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenActivation: () -> Unit,
    onToggleLightDark: () -> Unit,
) {
    val allSummary = summaries.firstOrNull { it.section == ExamSection.ALL }
    val totalCount = allSummary?.totalCount ?: 0
    val answeredCount = allSummary?.answeredCount ?: 0
    val correctCount = allSummary?.correctCount ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "آزمون ارشد صنایع غذایی ۱۴۰۵",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "بخش آزمون چهارگزینه‌ای و قرائت خودکار",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = onOpenActivation,
                        shape = RoundedCornerShape(50),
                        color = if (uiState.settings.isActivated) CorrectGreenContainer else GoldenAmberSoft,
                        modifier = Modifier.testTag("home_activation_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (uiState.settings.isActivated) Icons.Filled.Verified else Icons.Filled.Key,
                                contentDescription = "وضعیت فعال‌سازی",
                                tint = if (uiState.settings.isActivated) CorrectGreen else OnGoldenAmber,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (uiState.settings.isActivated) "فعال" else "فعال‌سازی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.settings.isActivated) OnCorrectGreenContainer else OnGoldenAmber,
                            )
                        }
                    }

                    val isLight = uiState.settings.themeMode == com.example.model.AppThemeMode.LIGHT
                    IconButton(
                        onClick = onToggleLightDark,
                        modifier = Modifier.testTag("home_theme_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (isLight) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = "تغییر تم روشن و تاریک",
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "تنظیمات")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Hero Dashboard Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(RoyalBlueDark, RoyalBlueLight),
                                    ),
                                )
                                .padding(18.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "وضعیت پیشرفت آزمون ۱۴۰۵",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = "$answeredCount از $totalCount سوال پاسخ داده شده • $correctCount پاسخ درست",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.2f),
                                    ) {
                                        Text(
                                            text = if (totalCount > 0) "${(answeredCount * 100) / totalCount}٪" else "۰٪",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = {
                                        if (totalCount > 0) answeredCount.toFloat() / totalCount else 0f
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = Color(0xFFFFCA45),
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { onStartQuiz(ExamSection.ALL) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("start_full_quiz_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = RoyalBlueDark,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("شروع آزمون کل", fontWeight = FontWeight.Bold)
                                    }

                                    FilledTonalButton(
                                        onClick = { onStartAutoSlide(ExamSection.ALL) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("start_full_slide_button"),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("نمایش و خواندن", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (answeredCount > 0) {
                                    OutlinedButton(
                                        onClick = onOpenResults,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .testTag("view_results_button"),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Assessment,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("مشاهده کارنامه و مرور پاسخ‌ها", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Activation Reminder Banner when in Demo mode
                if (!uiState.settings.isActivated) {
                    item {
                        Card(
                            onClick = onOpenActivation,
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldenAmberSoft),
                            border = BorderStroke(1.dp, Color(0xFFE59B00).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_activation_banner"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = OnGoldenAmber,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (uiState.settings.isTrialExpired()) {
                                            "پایان مهلت ۲ روزه رایگان"
                                        } else {
                                            "مهلت رایگان ۲ روزه (${uiState.settings.remainingTrialHours()} ساعت باقی‌مانده)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnGoldenAmber,
                                    )
                                    Text(
                                        text = "برای فعال‌سازی دائمی برنامه، تصویر کارت بانکی و شماره پیگیری را مشاهده کنید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnGoldenAmber.copy(alpha = 0.9f),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "انتخاب درس یا بخش آزمون",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(
                    items = summaries.filter { it.section != ExamSection.ALL },
                    key = { it.section.id },
                ) { summary ->
                    SectionExamCard(
                        summary = summary,
                        onStartQuiz = { onStartQuiz(summary.section) },
                        onStartAutoSlide = { onStartAutoSlide(summary.section) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionExamCard(
    summary: SectionSummary,
    onStartQuiz: () -> Unit,
    onStartAutoSlide: () -> Unit,
) {
    val icon: ImageVector = when (summary.section) {
        ExamSection.ENGLISH -> Icons.Filled.Translate
        ExamSection.MATH -> Icons.Filled.Calculate
        ExamSection.MICROBIOLOGY -> Icons.Filled.Biotech
        ExamSection.FOOD_TECHNOLOGY -> Icons.Filled.Science
        ExamSection.FOOD_ENGINEERING -> Icons.Filled.Factory
        ExamSection.ALL -> Icons.AutoMirrored.Filled.MenuBook
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.section.titleFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = summary.section.subtitleFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "${summary.totalCount} سوال",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            if (summary.answeredCount > 0) {
                Text(
                    text = "پاسخ‌داده‌شده: ${summary.answeredCount} از ${summary.totalCount} (${summary.correctCount} درست)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CorrectGreen,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("section_quiz_${summary.section.id}"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("شروع آزمون")
                }

                FilledTonalButton(
                    onClick = onStartAutoSlide,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("section_slide_${summary.section.id}"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("نمایش و خواندن")
                }
            }
        }
    }
}
