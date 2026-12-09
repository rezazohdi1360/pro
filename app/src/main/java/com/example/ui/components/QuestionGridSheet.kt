package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamQuestion
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.OnCorrectGreenContainer
import com.example.ui.theme.OnWrongRedContainer
import com.example.ui.theme.WrongRedContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionGridSheet(
    questions: List<ExamQuestion>,
    currentIndex: Int,
    answeredChoices: Map<Int, Int>,
    isActivated: Boolean,
    instantFeedback: Boolean,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "فهرست سوالات این بخش (${questions.size} سوال)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "شماره هر مربع، شماره سوال در دفترچه سال ۱۴۰۵ است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 56.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
            ) {
                itemsIndexed(questions) { index, q ->
                    val unlocked = isActivated || q.isFreeSample
                    val chosen = answeredChoices[q.id]
                    val isCurrent = index == currentIndex

                    val bgColor = when {
                        !unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        chosen != null && instantFeedback -> {
                            if (chosen == q.correctOptionIndex) CorrectGreenContainer else WrongRedContainer
                        }
                        chosen != null -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val textColor = when {
                        !unlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                        chosen != null && instantFeedback -> {
                            if (chosen == q.correctOptionIndex) OnCorrectGreenContainer else OnWrongRedContainer
                        }
                        chosen != null -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        onClick = {
                            onSelectIndex(index)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = if (isCurrent) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        },
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (!unlocked) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "قفل",
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${q.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = textColor,
                                    )
                                }
                            } else {
                                Text(
                                    text = "${q.id}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (chosen != null && instantFeedback && chosen == q.correctOptionIndex) {
                                        CorrectGreen
                                    } else {
                                        textColor
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
