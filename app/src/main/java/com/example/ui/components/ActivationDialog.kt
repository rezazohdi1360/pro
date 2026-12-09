package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.GoldenAmberSoft
import com.example.ui.theme.OnCorrectGreenContainer
import com.example.ui.theme.OnGoldenAmber

@Composable
fun ActivationDialog(
    isActivated: Boolean,
    isTrialExpired: Boolean,
    remainingHours: Int,
    deviceRequestCode: String,
    feedbackMessage: String?,
    activationSuccess: Boolean,
    onSubmitCode: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var trackingCodeInput by remember { mutableStateOf("") }
    var activationCodeInput by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = {
            if (!isTrialExpired || isActivated) onDismiss()
        },
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = if (isActivated) Icons.Filled.Verified else Icons.Filled.Key,
                contentDescription = "فعال‌سازی برنامه",
                tint = if (isActivated) CorrectGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
            )
        },
        title = {
            Text(
                text = when {
                    isActivated -> "برنامه به‌صورت دائمی فعال است"
                    isTrialExpired -> "پایان مهلت ۲ روزه رایگان • فعال‌سازی"
                    else -> "فعال‌سازی دائمی برنامه"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isActivated) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CorrectGreenContainer),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = CorrectGreen,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "تمامی امکانات و ۸۹ سوال آزمون کارشناسی ارشد صنایع غذایی ۱۴۰۵ به‌صورت دائمی برای شما فعال هستند.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCorrectGreenContainer,
                                )
                            }
                        }
                    } else {
                        if (!isTrialExpired) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = GoldenAmberSoft),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = "مهلت استفاده رایگان ۲ روزه فعال است (حدود $remainingHours ساعت باقی‌مانده). پس از روز دوم برای ادامه استفاده نیاز به فعال‌سازی دائمی دارید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnGoldenAmber,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        } else {
                            Text(
                                text = "مهلت ۲ روزه رایگان استفاده از برنامه به پایان رسیده است.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }

                        // Bank Card Image 10 (bank_96f120c8.webp -> img_10.webp)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_10),
                                contentDescription = "تصویر کارت بانکی شماره ۱۰ برای فعال‌سازی",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                        }

                        Text(
                            text = "لطفاً مبلغ ۱۰۰ هزار تومان را برای فعال‌سازی دائمی برنامه به حساب سازنده برنامه (بانک ملی ایران - رضا زهدی) واریز کرده، سپس شماره رهگیری را به شماره تلفن 09156481181 ارسال نمایید و کد فعال‌سازی دائمی را در کادر زیر وارد کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        // Card number copy row
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.CreditCard,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "6037-9975-6600-7036",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString("6037997566007036"))
                                            Toast.makeText(context, "شماره کارت کپی شد", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("copy_card_number_button"),
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = "کپی شماره کارت",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Phone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "09156481181",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString("09156481181"))
                                            Toast.makeText(context, "شماره تلفن کپی شد", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("copy_phone_number_button"),
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = "کپی شماره تلفن",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Text(
                                    text = "شناسه دستگاه: $deviceRequestCode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        OutlinedTextField(
                            value = trackingCodeInput,
                            onValueChange = { trackingCodeInput = it },
                            label = { Text("شماره رهگیری واریزی") },
                            placeholder = { Text("شماره پیگیری / رهگیری را وارد کنید") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                textDirection = TextDirection.Ltr,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_code_input"),
                            shape = RoundedCornerShape(12.dp),
                        )

                        OutlinedTextField(
                            value = activationCodeInput,
                            onValueChange = { activationCodeInput = it },
                            label = { Text("کد فعال‌سازی دائمی") },
                            placeholder = { Text("کد فعال‌سازی برنامه را وارد کنید") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                textDirection = TextDirection.Ltr,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("activation_code_input"),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }

                    if (!feedbackMessage.isNullOrBlank()) {
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (activationSuccess) CorrectGreen else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!isActivated) {
                Button(
                    onClick = { onSubmitCode(activationCodeInput) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("activate_confirm_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فعال‌سازی دائمی")
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("بستن")
                }
            }
        },
        dismissButton = {
            if (!isActivated && !isTrialExpired) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("ادامه مهلت ۲ روزه")
                }
            }
        },
    )
}
