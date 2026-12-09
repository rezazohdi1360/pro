package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.QuestionSpeechHelper
import com.example.data.AppGuideExporter
import com.example.model.AppThemeMode
import com.example.ui.ExamUiState
import com.example.ui.theme.CorrectGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: ExamUiState,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onUpdateTtsEnabled: (Boolean) -> Unit,
    onUpdateReadCorrectAnswer: (Boolean) -> Unit,
    onUpdateReadEnglish: (Boolean) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onUpdateSlideDuration: (Int) -> Unit,
    onUpdateWaitForTts: (Boolean) -> Unit,
    onUpdateInstantFeedback: (Boolean) -> Unit,
    onUpdateNegativeMarking: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onRefreshTts: () -> Unit,
    onOpenActivation: () -> Unit,
    onToggleTrialPreview: () -> Unit,
    onClearAnswers: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val settings = uiState.settings
    var showConfirmReset by remember { mutableStateOf(false) }

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            AppGuideExporter.writeToUri(context, uri)
                .onSuccess { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                .onFailure { err -> Toast.makeText(context, err.localizedMessage ?: "خطا در ذخیره فایل", Toast.LENGTH_LONG).show() }
        }
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            title = { Text("پاک کردن سابقه پاسخ‌ها") },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمام پاسخ‌های ثبت‌شده آزمون پاک شوند؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAnswers()
                        showConfirmReset = false
                    },
                ) {
                    Text("بله، پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) {
                    Text("انصراف")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "تنظیمات و امکانات برنامه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Theme Mode Card (Light / Dark / System)
                item {
                    SectionSettingsCard(
                        title = "ظاهر و تم برنامه",
                        icon = Icons.Filled.Brightness6,
                    ) {
                        Text(
                            text = "انتخاب تم روشن یا تاریک برنامه",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onUpdateThemeMode(mode) },
                                    label = { Text(mode.titleFa) },
                                    modifier = Modifier.testTag("theme_mode_${mode.id}"),
                                )
                            }
                        }
                    }
                }

                // Reading & Voice Settings
                item {
                    SectionSettingsCard(
                        title = "تنظیمات خواندن سوال و جواب",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                    ) {
                        SettingSwitchRow(
                            title = "خواندن صوتی سوالات",
                            subtitle = "هنگام زدن دکمه خواندن یا در اسلاید خودکار، متن سوال خوانده شود",
                            checked = settings.ttsEnabled,
                            onCheckedChange = onUpdateTtsEnabled,
                            testTag = "setting_tts_switch",
                        )

                        SettingSwitchRow(
                            title = "خواندن جواب درست پس از سوال",
                            subtitle = "گزینه صحیح بلافاصله بعد از قرائت سوال خوانده شود",
                            checked = settings.readCorrectAnswerAloud,
                            enabled = settings.ttsEnabled,
                            onCheckedChange = onUpdateReadCorrectAnswer,
                            testTag = "setting_read_answer_switch",
                        )

                        SettingSwitchRow(
                            title = "خواندن سوالات زبان انگلیسی",
                            subtitle = "بخش زبان عمومی و تخصصی با تلفظ انگلیسی خوانده شود",
                            checked = settings.readEnglishAloud,
                            enabled = settings.ttsEnabled,
                            onCheckedChange = onUpdateReadEnglish,
                            testTag = "setting_read_english_switch",
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "سرعت خواندن صدا",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${((settings.speechRate * 10).roundToInt() / 10f)}x",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Slider(
                                value = settings.speechRate,
                                onValueChange = onUpdateSpeechRate,
                                valueRange = 0.6f..1.6f,
                                enabled = settings.ttsEnabled,
                                modifier = Modifier.testTag("setting_speech_rate_slider"),
                            )
                        }

                        Text(
                            text = uiState.ttsStatus.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.ttsStatus.needsPersianVoiceInstall) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onTestVoice,
                                enabled = settings.ttsEnabled && uiState.ttsStatus.isReady,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("setting_test_voice_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("تست صدا")
                            }

                            OutlinedButton(
                                onClick = onRefreshTts,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("setting_refresh_tts_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "بررسی مجدد موتور صدا", modifier = Modifier.size(18.dp))
                            }
                        }

                        if (uiState.ttsStatus.needsPersianVoiceInstall) {
                            FilledTonalButton(
                                onClick = { QuestionSpeechHelper.openInstallPersianVoice(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("install_persian_voice_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("نصب یا فعال‌سازی صدای فارسی در تنظیمات گوشی")
                            }
                        }
                    }
                }

                // Slide Duration Settings
                item {
                    SectionSettingsCard(
                        title = "مدت زمان اسلاید سوال",
                        icon = Icons.Filled.Timer,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "زمان نمایش هر سوال در اسلاید خودکار",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${settings.slideDurationSeconds} ثانیه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Slider(
                            value = settings.slideDurationSeconds.toFloat(),
                            onValueChange = { onUpdateSlideDuration(it.roundToInt()) },
                            valueRange = 3f..30f,
                            steps = 26,
                            modifier = Modifier.testTag("setting_slide_duration_slider"),
                        )

                        val presets = listOf(3, 5, 8, 10, 15, 20, 30)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            presets.forEach { sec ->
                                FilterChip(
                                    selected = settings.slideDurationSeconds == sec,
                                    onClick = { onUpdateSlideDuration(sec) },
                                    label = { Text("$sec ثانیه") },
                                    modifier = Modifier.testTag("slide_preset_${sec}s"),
                                )
                            }
                        }

                        SettingSwitchRow(
                            title = "صبر تا پایان خواندن صوتی",
                            subtitle = "اگر قرائت سوال طولانی‌تر از زمان اسلاید بود، پس از اتمام صدا به سوال بعد برود",
                            checked = settings.waitForTtsBeforeNextSlide,
                            onCheckedChange = onUpdateWaitForTts,
                            testTag = "setting_wait_tts_switch",
                        )
                    }
                }

                // Downloadable TXT file of all app features
                item {
                    SectionSettingsCard(
                        title = "فایل راهنمای تمام امکانات برنامه (TXT)",
                        icon = Icons.Filled.Description,
                    ) {
                        Text(
                            text = "می‌توانید فهرست کامل امکانات برنامه، ساختار بخش‌های آزمون ۱۴۰۵ و راهنمای فعال‌سازی را در قالب یک فایل متنی با فرمت .txt دانلود کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Button(
                            onClick = {
                                val res = AppGuideExporter.saveToDownloads(context)
                                res.onSuccess { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }.onFailure {
                                    saveDocumentLauncher.launch(AppGuideExporter.FILE_NAME)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("download_features_txt_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("دانلود فایل امکانات برنامه (.txt)")
                        }

                        OutlinedButton(
                            onClick = { saveDocumentLauncher.launch(AppGuideExporter.FILE_NAME) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_features_txt_as_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("ذخیره فایل TXT در مسیر دلخواه")
                        }
                    }
                }

                // Exam & Activation Settings
                item {
                    SectionSettingsCard(
                        title = "تنظیمات آزمون و فعال‌سازی",
                        icon = Icons.Filled.Quiz,
                    ) {
                        SettingSwitchRow(
                            title = "نمایش فوری جواب درست در آزمون",
                            subtitle = "بلافاصله پس از انتخاب گزینه، درست یا نادرست بودن آن نمایش داده شود",
                            checked = settings.instantFeedbackInQuiz,
                            onCheckedChange = onUpdateInstantFeedback,
                            testTag = "setting_instant_feedback_switch",
                        )

                        SettingSwitchRow(
                            title = "اعمال نمره منفی در کارنامه",
                            subtitle = "محاسبه درصد بر اساس قانون کنکور (هر ۳ پاسخ نادرست، ۱ پاسخ درست را حذف می‌کند)",
                            checked = settings.negativeMarkingEnabled,
                            onCheckedChange = onUpdateNegativeMarking,
                            testTag = "setting_negative_marking_switch",
                        )

                        Button(
                            onClick = onOpenActivation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_activation_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = if (settings.isActivated) Icons.Filled.Verified else Icons.Filled.Key,
                                contentDescription = null,
                                tint = if (settings.isActivated) CorrectGreen else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    settings.isActivated -> "وضعیت: نسخه کامل دائمی فعال است"
                                    settings.isTrialExpired() -> "مهلت ۲ روزه پایان یافته • فعال‌سازی"
                                    else -> "فعال‌سازی دائمی (${settings.remainingTrialHours()} ساعت مهلت رایگان)"
                                },
                            )
                        }

                        if (!settings.isActivated) {
                            OutlinedButton(
                                onClick = onToggleTrialPreview,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_preview_day3_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    if (settings.isTrialExpired()) {
                                        "بازگردانی به حالت مهلت ۲ روزه رایگان"
                                    } else {
                                        "نمایش صفحه فعال‌سازی بعد از روز دوم"
                                    },
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showConfirmReset = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_clear_answers_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("پاک کردن سابقه پاسخ‌های ثبت‌شده")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionSettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
