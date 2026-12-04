package com.humdam.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.ExerciseItem
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.UserPrefs
import com.humdam.app.ui.theme.ExerciseVectorIcon
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressRing
import com.humdam.app.ui.theme.LiquidGlassSectionHeader
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LtrIsolated
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.util.DeviceTimeManager
import com.humdam.app.util.HumdamAccessibilityHelper
import kotlinx.coroutines.delay

private fun exerciseTimeLabel(key: String, isUrdu: Boolean): String = when (key.lowercase()) {
    "morning" -> if (isUrdu) "صبح" else "Morning"
    "afternoon" -> if (isUrdu) "دوپہر" else "Afternoon"
    "evening" -> if (isUrdu) "شام" else "Evening"
    "night" -> if (isUrdu) "رات" else "Night"
    else -> if (isUrdu) "کسی بھی وقت" else "Anytime"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(
    darkTheme: Boolean,
    prefs: UserPrefs,
    exercises: List<ExerciseItem>,
    completedExerciseIdsToday: Set<Int>,
    accessibilityHelper: HumdamAccessibilityHelper,
    selectedExerciseId: Int? = null,
    selectionNonce: Int = 0,
    onLogExerciseCompleted: (ExerciseItem) -> Unit
) {
    val defaultCategory = prefs.selectedDisabilities.firstOrNull() ?: DisabilityCategory.WHEELCHAIR.id
    var activeCategory by remember { mutableStateOf(defaultCategory) }
    var activeExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var remainingSeconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var sessionStatus by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    val currentSlot = DeviceTimeManager.currentSlot()
    val isUrdu = prefs.languageMode == LanguageMode.URDU
    val isHearingSpeech = activeCategory == DisabilityCategory.HEARING_SPEECH.id ||
        prefs.selectedDisabilities.contains(DisabilityCategory.HEARING_SPEECH.id)
    val accentPrimary = accentPrimaryColor(prefs.accentPalette)

    LaunchedEffect(selectionNonce, selectedExerciseId) {
        if (selectionNonce > 0 && selectedExerciseId != null) {
            exercises.firstOrNull { it.id == selectedExerciseId }?.let { target ->
                activeCategory = target.disability_type
                activeExercise = target
                remainingSeconds = target.duration_seconds
                isRunning = false
                sessionStatus = null
            }
        }
    }

    val filtered = remember(exercises, activeCategory) {
        exercises.filter { it.disability_type == activeCategory }
    }

    LaunchedEffect(isRunning, activeExercise?.id) {
        while (isRunning && activeExercise != null && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds > 0 && remainingSeconds % 15 == 0 && isHearingSpeech) {
                accessibilityHelper.vibratePulse(doublePulse = false)
            }
            if (remainingSeconds == 0) {
                isRunning = false
                activeExercise?.let { ex ->
                    if (isHearingSpeech) {
                        accessibilityHelper.vibratePulse(doublePulse = true)
                    }
                    onLogExerciseCompleted(ex)
                    sessionStatus = HumdamBannerTone.SUCCESS to if (isUrdu) {
                        "شاباش! \"${ex.title_ur}\" مکمل ہو گئی اور آج کے ریکارڈ میں محفوظ ہو گئی۔"
                    } else {
                        "Well done! \"${ex.title_en}\" completed and logged for today."
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = HumdamSpacing.lg,
            end = HumdamSpacing.lg,
            top = HumdamSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
    ) {
        item {
            LiquidGlassSectionHeader(
                title = if (isUrdu) "آسان اور محفوظ ورزشیں" else "Adaptive Wellness Exercises",
                subtitle = if (isUrdu) {
                    "${currentSlot.titleUr} کے لیے موزوں · بغیر دباؤ کی ہلکی مشقیں"
                } else {
                    "Tailored for ${currentSlot.titleEn} · Gentle, pain-free guided routines"
                },
                accentColor = accentPrimary,
                trailing = if (isHearingSpeech) {
                    {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = accentPrimary
                            )
                            UrduSafeText(
                                text = if (isUrdu) "بصری و وائبریشن" else "Visual + Haptics",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = accentPrimary
                            )
                        }
                    }
                } else null
            )
        }

        sessionStatus?.let { (tone, msg) ->
            item {
                LiquidGlassStatusBanner(
                    darkTheme = darkTheme,
                    tone = tone,
                    message = msg,
                    onDismiss = { sessionStatus = null }
                )
            }
        }

        item {
            LiquidGlassCard(
                darkTheme = darkTheme,
                contentPadding = PaddingValues(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    DisabilityCategory.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            pair.forEach { cat ->
                                LiquidGlassChip(
                                    label = if (isUrdu) cat.titleUr else cat.titleEn,
                                    selected = activeCategory == cat.id,
                                    onClick = { activeCategory = cat.id },
                                    darkTheme = darkTheme,
                                    accentPalette = prefs.accentPalette,
                                    modifier = Modifier.weight(1f),
                                    showCheck = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Guided Exercise Player (Zero auto-TTS — audio triggers ONLY on explicit Listen button)
        activeExercise?.let { current ->
            item {
                val total = current.duration_seconds.coerceAtLeast(1)
                val elapsed = (total - remainingSeconds).coerceIn(0, total)
                val progress = elapsed.toFloat() / total.toFloat()
                val steps = if (isUrdu) current.steps_ur else current.steps_en
                val activeStepIdx = if (steps.isEmpty()) -1
                else ((elapsed * steps.size) / total).coerceIn(0, steps.lastIndex)

                val safetyNote = if (isUrdu) {
                    current.safety_note_ur
                } else {
                    current.safety_note_en.ifBlank { current.safety_note_ur }
                }
                val catMeta = DisabilityCategory.fromId(current.disability_type)
                val cueText = if (isUrdu) {
                    current.accessibility_cue_ur
                } else {
                    current.accessibility_cue_en.ifBlank { current.accessibility_cue_ur }
                }
                val hasStarted = remainingSeconds < total || isRunning

                LiquidGlassCard(
                    darkTheme = darkTheme,
                    accentHighlight = accentPrimary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                        ) {
                            ExerciseVectorIcon(category = current.disability_type, tint = accentPrimary)
                            Column {
                                UrduSafeText(
                                    text = "${if (isUrdu) catMeta.titleUr else catMeta.titleEn} · $cueText",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentPrimary
                                )
                                UrduSafeText(
                                    text = if (isUrdu) current.title_ur else current.title_en,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                accessibilityHelper.speak(
                                    steps.joinToString(". "),
                                    preferUrdu = isUrdu
                                )
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isUrdu) "سنیں" else "Listen",
                                tint = accentPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.lg))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        LiquidGlassProgressRing(
                            progress = progress.coerceIn(0f, 1f),
                            color = if (remainingSeconds <= 10 && isRunning) {
                                if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
                            } else {
                                accentPrimary
                            },
                            darkTheme = darkTheme,
                            reducedMotion = prefs.reducedMotion,
                            size = 134.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                LtrIsolated {
                                    Text(
                                        text = "${remainingSeconds}s",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                UrduSafeText(
                                    text = when {
                                        remainingSeconds == 0 -> if (isUrdu) "مکمل" else "Completed"
                                        isRunning && remainingSeconds <= 10 -> if (isUrdu) "آخری لمحات" else "Almost complete"
                                        isRunning -> if (isUrdu) "آہستہ سانس لیں" else "Breathe steadily"
                                        hasStarted -> if (isUrdu) "توقف" else "Paused"
                                        else -> if (isUrdu) "شروع کے لیے تیار" else "Ready"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.lg))
                    Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xs)) {
                        steps.forEachIndexed { idx, stepText ->
                            val isStepActive = isRunning && idx == activeStepIdx
                            LiquidGlassInsetSurface(
                                darkTheme = darkTheme,
                                selected = isStepActive,
                                accentColor = accentPrimary,
                                cornerRadius = HumdamRadius.sm,
                                contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                UrduSafeText(
                                    text = "${idx + 1}. $stepText",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isStepActive) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isStepActive) accentPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.sm))
                    UrduSafeText(
                        text = safetyNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(HumdamSpacing.md))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        val primaryLabel = when {
                            isRunning -> if (isUrdu) "روکیں" else "Pause"
                            remainingSeconds in 1 until total -> if (isUrdu) "جاری رکھیں" else "Resume"
                            else -> if (isUrdu) "شروع کریں" else "Start"
                        }
                        LiquidGlassButton(
                            text = primaryLabel,
                            onClick = {
                                if (!isRunning && remainingSeconds == 0) {
                                    remainingSeconds = current.duration_seconds
                                }
                                isRunning = !isRunning
                                sessionStatus = null
                                if (isRunning && isHearingSpeech) {
                                    accessibilityHelper.vibratePulse(false)
                                }
                            },
                            accentPalette = prefs.accentPalette,
                            icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )

                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "ختم / اسٹاپ" else "Stop",
                            onClick = {
                                isRunning = false
                                accessibilityHelper.stopSpeaking()
                                remainingSeconds = current.duration_seconds
                                sessionStatus = HumdamBannerTone.INFO to if (isUrdu) {
                                    "مشق روک دی گئی۔ جب چاہیں دوبارہ شروع کر سکتے ہیں۔"
                                } else {
                                    "Session stopped cleanly. Ready whenever you want to begin again."
                                }
                            },
                            darkTheme = darkTheme,
                            enabled = isRunning || remainingSeconds < current.duration_seconds,
                            icon = Icons.Rounded.Stop,
                            contentColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Spacer(Modifier.height(HumdamSpacing.sm))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "دوبارہ سیٹ" else "Reset Timer",
                            onClick = {
                                isRunning = false
                                remainingSeconds = current.duration_seconds
                                sessionStatus = null
                            },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Refresh,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )

                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "بند کریں" else "Close Player",
                            onClick = {
                                isRunning = false
                                accessibilityHelper.stopSpeaking()
                                activeExercise = null
                            },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Close,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.AccessibilityNew,
                    title = if (isUrdu) "کوئی مشق دستیاب نہیں" else "No Exercises Found",
                    message = if (isUrdu) "براہ کرم اوپر سے کوئی اور کیٹیگری منتخب کریں۔" else "Select another support category above to view routines.",
                    accentColor = accentPrimary
                )
            }
        } else {
            items(filtered, key = { it.id }) { exercise ->
                val isRecommended = exercise.time_of_day == currentSlot.key
                val isCompletedToday = completedExerciseIdsToday.contains(exercise.id)
                val cueText = if (isUrdu) {
                    exercise.accessibility_cue_ur
                } else {
                    exercise.accessibility_cue_en.ifBlank { exercise.accessibility_cue_ur }
                }

                LiquidGlassCard(darkTheme = darkTheme) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md),
                            modifier = Modifier.weight(1f)
                        ) {
                            ExerciseVectorIcon(category = exercise.disability_type, tint = accentPrimary)
                            Column {
                                LtrIsolated {
                                    UrduSafeText(
                                        text = "${exercise.duration_seconds}s · ${exerciseTimeLabel(exercise.time_of_day, isUrdu)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isRecommended) accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isRecommended) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                                UrduSafeText(
                                    text = if (isUrdu) exercise.title_ur else exercise.title_en,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                            }
                        }
                        if (isCompletedToday) {
                            val doneTint = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = if (isUrdu) "مکمل" else "Done",
                                    tint = doneTint
                                )
                                UrduSafeText(
                                    text = if (isUrdu) "مکمل" else "Done",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = doneTint
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.sm))
                    UrduSafeText(
                        text = cueText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(HumdamSpacing.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassButton(
                            text = if (isUrdu) "مشق شروع کریں" else "Begin Guided Exercise",
                            onClick = {
                                activeExercise = exercise
                                remainingSeconds = exercise.duration_seconds
                                isRunning = true
                                sessionStatus = null
                                if (isHearingSpeech) accessibilityHelper.vibratePulse(false)
                            },
                            accentPalette = prefs.accentPalette,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassInsetSurface(
                            darkTheme = darkTheme,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(50.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val steps = if (isUrdu) exercise.steps_ur else exercise.steps_en
                                    accessibilityHelper.speak(
                                        steps.joinToString(". "),
                                        preferUrdu = isUrdu
                                    )
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isUrdu) "سنیں" else "Listen to steps",
                                    tint = accentPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(HumdamSpacing.navClearance)) }
    }
}
