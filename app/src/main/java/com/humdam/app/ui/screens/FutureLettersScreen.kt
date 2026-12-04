package com.humdam.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.FutureLetterEntity
import com.humdam.app.data.LanguageMode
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
import com.humdam.app.ui.theme.LiquidGlassSectionHeader
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LtrIsolated
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale

private enum class CapsuleFilter {
    ALL, READY, SEALED
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FutureLettersScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    reducedMotion: Boolean = false,
    letters: List<FutureLetterEntity>,
    openComposerNonce: Int = 0,
    onSealLetter: (FutureLetterEntity) -> Unit,
    onMarkOpened: (FutureLetterEntity) -> Unit,
    onToggleReminder: (FutureLetterEntity, Boolean) -> Unit = { _, _ -> },
    onDeleteLetter: (FutureLetterEntity) -> Unit
) {
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette)
    val unlockedTone = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep

    val today = remember { LocalDate.now() }
    var showComposer by remember { mutableStateOf(letters.isEmpty() || openComposerNonce > 0) }
    var activeFilter by remember { mutableStateOf(CapsuleFilter.ALL) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedUnlockDate by remember { mutableStateOf(today.plusDays(30)) }
    var reminderOnSeal by remember { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }

    var openedLetter by remember { mutableStateOf<FutureLetterEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<FutureLetterEntity?>(null) }
    var statusBanner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(openComposerNonce) {
        if (openComposerNonce > 0) {
            showComposer = true
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            tick = System.currentTimeMillis()
        }
    }

    val nowDt = remember(tick) { LocalDateTime.now() }
    val readyLetters = remember(letters, nowDt, today) {
        letters.filter { letter ->
            val unlockAt = runCatching { LocalDate.parse(letter.unlockDateIso).atStartOfDay() }
                .getOrDefault(today.atStartOfDay())
            val duration = Duration.between(nowDt, unlockAt)
            duration.isZero || duration.isNegative
        }
    }
    val sealedLetters = remember(letters, readyLetters) {
        val readyIds = readyLetters.map { it.id }.toSet()
        letters.filterNot { readyIds.contains(it.id) }
    }

    val dateFormatter = remember(isUrdu) {
        SimpleDateFormat("dd MMM yyyy", if (isUrdu) Locale("ur") else Locale.ENGLISH)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                LiquidGlassSectionHeader(
                    title = if (isUrdu) "ٹائم کیپسول — مستقبل کے نام خطوط" else "Time Capsule — Future Letters",
                    subtitle = if (isUrdu) {
                        "آنے والے کل کے لیے پیار بھرے خطوط تاریخ مقرر کر کے مقفل کریں"
                    } else {
                        "Seal warm notes inside frosted capsules until your chosen day arrives."
                    },
                    accentColor = accentPrimary
                )
                LiquidGlassButton(
                    text = if (showComposer) {
                        if (isUrdu) "بند کریں" else "Close"
                    } else {
                        if (isUrdu) "نیا خط لکھیں" else "Write Future Letter"
                    },
                    onClick = { showComposer = !showComposer },
                    accentPalette = accentPalette,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        statusBanner?.let { (tone, msg) ->
            item {
                LiquidGlassStatusBanner(
                    darkTheme = darkTheme,
                    tone = tone,
                    message = msg,
                    onDismiss = { statusBanner = null }
                )
            }
        }

        if (showComposer) {
            item {
                LiquidGlassCard(darkTheme = darkTheme) {
                    LiquidGlassTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = if (isUrdu) "خط کا عنوان (مثلاً: اگلے موسم کے میرے نام)" else "Letter title (e.g., To me next season)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = if (isUrdu) "پیارے مستقبل کے میں، امید ہے آج تم مسکرا رہے ہو..." else "Dear future me, hope your day is calm and bright...",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 4
                    )
                    Spacer(Modifier.height(HumdamSpacing.md))

                    UrduSafeText(
                        text = if (isUrdu) "خط کھلنے کی تاریخ منتخب کریں: $selectedUnlockDate" else "Choose Unlock Date: $selectedUnlockDate",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accentPrimary
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        listOf(
                            7 to (if (isUrdu) "1 ہفتہ" else "1 Week"),
                            30 to (if (isUrdu) "1 ماہ" else "1 Month"),
                            90 to (if (isUrdu) "3 ماہ" else "3 Months"),
                            180 to (if (isUrdu) "6 ماہ" else "6 Months"),
                            365 to (if (isUrdu) "1 سال" else "1 Year")
                        ).forEach { (d, label) ->
                            val presetDate = today.plusDays(d.toLong())
                            LiquidGlassChip(
                                label = label,
                                selected = selectedUnlockDate == presetDate,
                                onClick = { selectedUnlockDate = presetDate },
                                darkTheme = darkTheme,
                                accentPalette = accentPalette,
                                showCheck = true
                            )
                        }
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "اپنی تاریخ" else "Custom Date",
                            onClick = { showDatePicker = true },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.CalendarMonth
                        )
                    }

                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassChip(
                        label = if (isUrdu) {
                            if (reminderOnSeal) "کھلنے پر یاددہانی: آن" else "کھلنے پر یاددہانی: بند"
                        } else {
                            if (reminderOnSeal) "Unlock Reminder: On" else "Unlock Reminder: Off"
                        },
                        selected = reminderOnSeal,
                        onClick = { reminderOnSeal = !reminderOnSeal },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        showCheck = true
                    )

                    Spacer(Modifier.height(HumdamSpacing.md))
                    LiquidGlassButton(
                        text = if (isUrdu) "ٹائم کیپسول مقفل کریں" else "Seal Time Capsule",
                        onClick = {
                            if (content.isBlank()) {
                                statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                                    "براہ کرم خط میں کچھ پیغام لکھیں"
                                } else {
                                    "Please write a message for your future self first."
                                }
                            } else if (!selectedUnlockDate.isAfter(today)) {
                                statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                                    "براہ کرم آنے والی کوئی تاریخ منتخب کریں"
                                } else {
                                    "Please pick a future unlock date starting tomorrow."
                                }
                            } else {
                                onSealLetter(
                                    FutureLetterEntity(
                                        title = title.ifBlank { if (isUrdu) "مستقبل کے اپنے نام ایک خط" else "A Letter to My Future Self" },
                                        content = content.trim(),
                                        unlockDateIso = selectedUnlockDate.toString(),
                                        reminderEnabled = reminderOnSeal
                                    )
                                )
                                statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                    "آپ کا ٹائم کیپسول $selectedUnlockDate تک محفوظ مقفل ہو گیا!"
                                } else {
                                    "Capsule sealed safely until $selectedUnlockDate."
                                }
                                title = ""
                                content = ""
                                selectedUnlockDate = today.plusDays(30)
                                showComposer = false
                            }
                        },
                        accentPalette = accentPalette,
                        icon = Icons.Rounded.Lock,
                        enabled = content.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (letters.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    LiquidGlassChip(
                        label = if (isUrdu) "تمام (${letters.size})" else "All (${letters.size})",
                        selected = activeFilter == CapsuleFilter.ALL,
                        onClick = { activeFilter = CapsuleFilter.ALL },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassChip(
                        label = if (isUrdu) "کھلنے کے قابل (${readyLetters.size})" else "Ready (${readyLetters.size})",
                        selected = activeFilter == CapsuleFilter.READY,
                        onClick = { activeFilter = CapsuleFilter.READY },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassChip(
                        label = if (isUrdu) "مقفل (${sealedLetters.size})" else "Sealed (${sealedLetters.size})",
                        selected = activeFilter == CapsuleFilter.SEALED,
                        onClick = { activeFilter = CapsuleFilter.SEALED },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        openedLetter?.let { letter ->
            item {
                LiquidGlassCard(
                    darkTheme = darkTheme,
                    accentHighlight = unlockedTone
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = unlockedTone,
                            modifier = Modifier.size(16.dp)
                        )
                        UrduSafeText(
                            text = if (isUrdu) "ٹائم کیپسول کھل گیا" else "Time Capsule Revealed",
                            color = unlockedTone,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    UrduSafeText(
                        text = letter.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    UrduSafeText(
                        text = "${if (isUrdu) "تحریر کی تاریخ" else "Written on"} ${dateFormatter.format(Date(letter.createdAt))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                        UrduSafeText(letter.content, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(HumdamSpacing.md))
                    LiquidGlassButton(
                        text = if (isUrdu) "بند کریں" else "Close",
                        onClick = { openedLetter = null },
                        accentPalette = accentPalette,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        val showReadySection = activeFilter == CapsuleFilter.ALL || activeFilter == CapsuleFilter.READY
        val showSealedSection = activeFilter == CapsuleFilter.ALL || activeFilter == CapsuleFilter.SEALED

        if (showReadySection && readyLetters.isNotEmpty()) {
            item {
                LiquidGlassSectionHeader(
                    title = if (isUrdu) "کھلنے کے لیے تیار خطوط" else "Unlocked Capsules",
                    accentColor = unlockedTone
                )
            }
            items(readyLetters, key = { "ready_${it.id}" }) { letter ->
                val statusText = if (letter.openedAt != null) {
                    if (isUrdu) "کھولا جا چکا" else "Opened"
                } else {
                    if (isUrdu) "کھلنے کے لیے تیار" else "Ready to Reveal"
                }
                CapsuleCard(
                    darkTheme = darkTheme,
                    isUrdu = isUrdu,
                    accentPalette = accentPalette,
                    accentPrimary = accentPrimary,
                    letter = letter,
                    canOpen = true,
                    countdownText = statusText,
                    writtenText = dateFormatter.format(Date(letter.createdAt)),
                    onOpen = {
                        if (letter.openedAt == null) onMarkOpened(letter)
                        openedLetter = letter
                    },
                    onToggleReminder = {},
                    onRequestDelete = { deleteCandidate = letter }
                )
            }
        } else if (activeFilter == CapsuleFilter.READY && readyLetters.isEmpty()) {
            item {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.MailOutline,
                    title = if (isUrdu) "ابھی کوئی خط کھلنے کے لیے تیار نہیں" else "No Unlocked Capsules Yet",
                    message = if (isUrdu) "مقفل خطوط اپنی مقررہ تاریخ پر یہاں ظاہر ہوں گے۔" else "Sealed letters will unlock here on their chosen date.",
                    accentColor = accentPrimary
                )
            }
        }

        if (showSealedSection) {
            item {
                LiquidGlassSectionHeader(
                    title = if (isUrdu) "مقفل ٹائم کیپسول" else "Sealed Time Capsules",
                    accentColor = accentPrimary
                )
            }

            if (sealedLetters.isEmpty()) {
                item {
                    LiquidGlassEmptyState(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.MailOutline,
                        title = if (isUrdu) "کوئی مقفل خط موجود نہیں" else "No Sealed Capsules Yet",
                        message = if (isUrdu) "کوئی مقفل خط موجود نہیں۔ مستقبل کے اپنے آپ کے لیے ایک خوشگوار خط لکھیں۔" else "No sealed capsules yet. Write a cheerful note to greet your future self.",
                        accentColor = accentPrimary
                    )
                }
            } else {
                items(sealedLetters, key = { "sealed_${it.id}" }) { letter ->
                    val unlockAt = runCatching { LocalDate.parse(letter.unlockDateIso).atStartOfDay() }
                        .getOrDefault(today.atStartOfDay())
                    val duration = Duration.between(nowDt, unlockAt)
                    val totalMins = duration.toMinutes().coerceAtLeast(0L)
                    val days = totalMins / (24 * 60)
                    val hours = (totalMins % (24 * 60)) / 60
                    val mins = totalMins % 60

                    CapsuleCard(
                        darkTheme = darkTheme,
                        isUrdu = isUrdu,
                        accentPalette = accentPalette,
                        accentPrimary = accentPrimary,
                        letter = letter,
                        canOpen = false,
                        countdownText = "${days}d : ${hours}h : ${mins}m",
                        writtenText = dateFormatter.format(Date(letter.createdAt)),
                        onOpen = {},
                        onToggleReminder = { enabled ->
                            onToggleReminder(letter, enabled)
                            statusBanner = HumdamBannerTone.INFO to if (enabled) {
                                if (isUrdu) "\"${letter.title}\" کی یاددہانی آن کر دی گئی" else "Unlock reminder enabled for \"${letter.title}\""
                            } else {
                                if (isUrdu) "\"${letter.title}\" کی یاددہانی بند کر دی گئی" else "Unlock reminder paused for \"${letter.title}\""
                            }
                        },
                        onRequestDelete = { deleteCandidate = letter }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(HumdamSpacing.navClearance)) }
    }

    if (showDatePicker) {
        val minUtcMillis = remember(today) {
            today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val initialUtcMillis = remember(selectedUnlockDate) {
            selectedUnlockDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= minUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            selectedUnlockDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    UrduSafeText(if (isUrdu) "منتخب کریں" else "Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "خط حذف کریں؟" else "Delete Future Letter?") },
            text = {
                UrduSafeText(
                    if (isUrdu) "کیا آپ واقعی \"${target.title}\" کو حذف کرنا چاہتے ہیں؟"
                    else "Are you sure you want to remove \"${target.title}\"?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (openedLetter?.id == target.id) openedLetter = null
                        onDeleteLetter(target)
                        deleteCandidate = null
                        statusBanner = HumdamBannerTone.INFO to if (isUrdu) "کیپسول حذف ہو گیا" else "Capsule deleted."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "حذف کریں" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapsuleCard(
    darkTheme: Boolean,
    isUrdu: Boolean,
    accentPalette: AccentPalette,
    accentPrimary: Color,
    letter: FutureLetterEntity,
    canOpen: Boolean,
    countdownText: String,
    writtenText: String,
    onOpen: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onRequestDelete: () -> Unit
) {
    val unlockedTone = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
    LiquidGlassCard(
        darkTheme = darkTheme,
        accentHighlight = if (canOpen) unlockedTone else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (canOpen) Icons.Rounded.MailOutline else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (canOpen) unlockedTone else accentPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    UrduSafeText(
                        text = if (canOpen) countdownText else (if (isUrdu) "مقفل لفافہ" else "Sealed Envelope"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (canOpen) unlockedTone else accentPrimary
                    )
                    UrduSafeText(letter.title, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (!canOpen) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(HumdamRadius.sm))
                                    .background(accentPrimary.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = accentPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                LtrIsolated {
                                    Text(
                                        text = countdownText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accentPrimary
                                    )
                                }
                            }
                            LtrIsolated {
                                Text(
                                    text = "${if (isUrdu) "تاریخ" else "Unlocks"}: ${letter.unlockDateIso}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = writtenText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!canOpen) {
                    IconButton(onClick = { onToggleReminder(!letter.reminderEnabled) }) {
                        Icon(
                            imageVector = if (letter.reminderEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.NotificationsOff
                            },
                            contentDescription = if (letter.reminderEnabled) {
                                if (isUrdu) "یاددہانی بند کریں" else "Disable reminder"
                            } else {
                                if (isUrdu) "یاددہانی آن کریں" else "Enable reminder"
                            },
                            tint = if (letter.reminderEnabled) accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LiquidGlassButton(
                        text = if (isUrdu) "کھولیں" else "Reveal",
                        onClick = onOpen,
                        accentPalette = accentPalette
                    )
                }
                IconButton(onClick = onRequestDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete")
                }
            }
        }
    }
}
