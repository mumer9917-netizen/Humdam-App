package com.humdam.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.ConversationStyle
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.util.HumdamAccessibilityHelper
import com.humdam.app.util.TimeOfDaySlot
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationHistorySheet(
    isOpen: Boolean,
    darkTheme: Boolean,
    isUrdu: Boolean,
    accentPalette: AccentPalette,
    entries: List<ConversationHistoryEntity>,
    accessibilityHelper: HumdamAccessibilityHelper,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)
    var showClearConfirm by remember { mutableStateOf(false) }

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd MMM · hh:mm a", Locale.ENGLISH)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = HumdamRadius.lg, topEnd = HumdamRadius.lg),
        containerColor = humdamDialogContainerColor(darkTheme),
        contentColor = if (darkTheme) HumdamColors.DarkTextPrimary else HumdamColors.LightTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    UrduSafeText(
                        text = if (isUrdu) "ہمدم سے گفتگو کی ہسٹری" else "Humdam Conversation History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    UrduSafeText(
                        text = if (isUrdu) {
                            "${entries.size} محفوظ چیک ان · 100% آف لائن"
                        } else {
                            "${entries.size} saved offline check-ins on this device"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                    )
                }

                if (entries.isNotEmpty()) {
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) "سب صاف کریں" else "Clear All",
                        onClick = { showClearConfirm = true },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.DeleteSweep,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (entries.isEmpty()) {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Forum,
                    title = if (isUrdu) "ابھی کوئی گفتگو محفوظ نہیں" else "No Check-Ins Saved Yet",
                    message = if (isUrdu) {
                        "ہوم اسکرین یا نوٹیفکیشن سے اپنا حال بتائیں، ہمدم کا جواب یہاں محفوظ رہے گا۔"
                    } else {
                        "Tap how you feel on Home or from a check-in notification to build your private offline history."
                    },
                    accentColor = accentPrimary,
                    inCard = true
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                ) {
                    items(entries, key = { it.id }) { item ->
                        val slot = TimeOfDaySlot.entries.firstOrNull { it.key == item.periodKey }
                        val style = ConversationStyle.fromId(item.styleId)
                        val formattedTime = runCatching {
                            Instant.ofEpochMilli(item.timestamp)
                                .atZone(ZoneId.systemDefault())
                                .format(formatter)
                        }.getOrDefault(item.dateIso)

                        val sourceLabel = if (item.source == "notification") {
                            if (isUrdu) "نوٹیفکیشن" else "Notification"
                        } else {
                            if (isUrdu) "ڈیش بورڈ" else "Dashboard"
                        }

                        LiquidGlassCard(
                            darkTheme = darkTheme,
                            contentPadding = PaddingValues(HumdamSpacing.lg)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    UrduSafeText(
                                        text = if (isUrdu) {
                                            "${slot?.titleUr ?: "حال احوال"} · ${style.titleUr} · $sourceLabel"
                                        } else {
                                            "${slot?.titleEn ?: "Check-In"} · ${style.titleEn} · $sourceLabel"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accentPrimary
                                    )
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val text = if (isUrdu) item.humdamReplyUr else item.humdamReplyEn
                                            accessibilityHelper.speak(text, preferUrdu = isUrdu)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = if (isUrdu) "سنیں" else "Listen",
                                            tint = accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteEntry(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = if (isUrdu) "حذف کریں" else "Delete",
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(HumdamSpacing.xs))

                            LiquidGlassInsetSurface(
                                darkTheme = darkTheme,
                                cornerRadius = HumdamRadius.sm,
                                contentPadding = PaddingValues(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) "آپ: ${item.userChoiceUr}" else "You: ${item.userChoiceEn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (item.userNote.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    UrduSafeText(
                                        text = "\"${item.userNote}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = HumdamSpacing.sm),
                                color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
                            )

                            UrduSafeText(
                                text = if (isUrdu) "ہمدم:" else "Humdam:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            UrduSafeText(
                                text = if (isUrdu) item.humdamReplyUr else item.humdamReplyEn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    item { Spacer(Modifier.height(HumdamSpacing.lg)) }
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(if (isUrdu) "گفتگو ہسٹری صاف کریں؟" else "Clear Conversation History?")
            },
            text = {
                UrduSafeText(
                    if (isUrdu) {
                        "تمام محفوظ چیک ان پیغامات اس ڈیوائس سے ہٹا دیے جائیں گے۔ آپ کی ڈائری اور خطوط محفوظ رہیں گے۔"
                    } else {
                        "All saved check-in replies will be deleted from this device. Your diary entries and letters will stay untouched."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "جی ہاں، صاف کریں" else "Yes, Clear All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}
