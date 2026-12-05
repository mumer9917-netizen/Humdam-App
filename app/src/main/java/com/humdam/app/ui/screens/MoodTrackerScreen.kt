package com.humdam.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.MoodEntryEntity
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassBentoTile
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressBar
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.util.Phase2Analytics
import com.humdam.app.util.Phase2MoodOption
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodTrackerScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    reducedMotion: Boolean,
    moodEntries: List<MoodEntryEntity>,
    onSaveMoodEntry: (MoodEntryEntity) -> Unit,
    onUpdateMoodEntry: (MoodEntryEntity) -> Unit,
    onDeleteMoodEntry: (MoodEntryEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette)
    val today = remember { LocalDate.now() }

    var selectedMood by remember { mutableStateOf(Phase2MoodOption.CALM) }
    var noteDraft by remember { mutableStateOf("") }
    var logDate by remember { mutableStateOf(today) }
    var logHour by remember { mutableIntStateOf(LocalTime.now().hour) }
    var logMinute by remember { mutableIntStateOf(LocalTime.now().minute) }

    var trendWindowDays by remember { mutableIntStateOf(7) }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedCalendarDate by remember { mutableStateOf<LocalDate?>(null) }

    var editingEntry by remember { mutableStateOf<MoodEntryEntity?>(null) }
    var editMood by remember { mutableStateOf(Phase2MoodOption.CALM) }
    var editNote by remember { mutableStateOf("") }
    var deleteCandidate by remember { mutableStateOf<MoodEntryEntity?>(null) }
    var banner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    val trendSummary = remember(moodEntries, today, trendWindowDays) {
        Phase2Analytics.computeMoodTrends(
            entries = moodEntries,
            referenceDate = today,
            daysBack = trendWindowDays
        )
    }

    val entriesByDate = remember(moodEntries) {
        moodEntries.groupBy { it.dateIso }
    }

    val historyList = remember(moodEntries, selectedCalendarDate) {
        if (selectedCalendarDate == null) {
            moodEntries
        } else {
            val iso = selectedCalendarDate.toString()
            moodEntries.filter { it.dateIso == iso }
        }
    }

    val monthLabel = remember(displayedMonth, isUrdu) {
        val fmt = DateTimeFormatter.ofPattern("MMMM yyyy", if (isUrdu) Locale("ur") else Locale.ENGLISH)
        displayedMonth.atDay(1).format(fmt)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = HumdamSpacing.lg, end = HumdamSpacing.lg, top = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xxl)
    ) {
        // Header with Back Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            LiquidGlassOutlinedButton(
                text = if (isUrdu) "واپس" else "Back",
                onClick = onBack,
                darkTheme = darkTheme,
                icon = Icons.AutoMirrored.Rounded.ArrowBack
            )
            Column(modifier = Modifier.weight(1f)) {
                UrduSafeText(
                    text = if (isUrdu) "موڈ ٹریکر اور کیفیات" else "Mood Tracker",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "روزانہ احساسات، کلینڈر اور ہفتہ وار رجحانات"
                    } else {
                        "Daily feelings, history calendar & personal trends"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Strict Non-Medical Disclaimer
        LiquidGlassStatusBanner(
            darkTheme = darkTheme,
            tone = HumdamBannerTone.INFO,
            message = if (isUrdu) {
                "وضاحت: موڈ ٹریکر صرف ذاتی آگاہی اور روزانہ کیفیات سمجھنے کے لیے ہے۔ یہ کسی طبی تشخیص یا علاج کا متبادل نہیں ہے۔"
            } else {
                "Note: Mood tracking is for personal self-reflection only and does not provide medical diagnosis or clinical assessment."
            }
        )

        banner?.let { (tone, msg) ->
            LiquidGlassStatusBanner(
                darkTheme = darkTheme,
                tone = tone,
                message = msg,
                onDismiss = { banner = null }
            )
        }

        // 1. Daily Mood Log Card
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.Mood, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "آج کی کیفیت درج کریں" else "Log Your Mood",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Phase2MoodOption.entries.forEach { opt ->
                    val active = selectedMood == opt
                    val moodColor = Color(opt.colorHex)
                    LiquidGlassInsetSurface(
                        darkTheme = darkTheme,
                        selected = active,
                        accentColor = moodColor,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = { selectedMood = opt }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(moodColor)
                            )
                            UrduSafeText(
                                text = if (isUrdu) opt.labelUr else opt.labelEn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) moodColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = logDate.toString(),
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = LocalDate.of(y, m + 1, d)
                                if (!picked.isAfter(today)) {
                                    logDate = picked
                                }
                            },
                            logDate.year,
                            logDate.monthValue - 1,
                            logDate.dayOfMonth
                        ).apply {
                            datePicker.maxDate = System.currentTimeMillis()
                        }.show()
                    },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.CalendarMonth,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = String.format(
                        Locale.ENGLISH,
                        "%d:%02d %s",
                        if (logHour % 12 == 0) 12 else logHour % 12,
                        logMinute,
                        if (logHour < 12) "AM" else "PM"
                    ),
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, min ->
                                logHour = h
                                logMinute = min
                            },
                            logHour,
                            logMinute,
                            false
                        ).show()
                    },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Schedule,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            LiquidGlassTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = if (isUrdu) "اختیاری ذاتی نوٹ (آج کیسا محسوس ہو رہا ہے؟)" else "Optional personal note (what is shaping today's mood?)",
                darkTheme = darkTheme,
                accentPalette = accentPalette,
                singleLine = false,
                minLines = 2
            )

            Spacer(Modifier.height(HumdamSpacing.md))

            LiquidGlassButton(
                text = if (isUrdu) "موڈ محفوظ کریں" else "Save Mood Check-In",
                onClick = {
                    val ts = Phase2Analytics.combineDateAndTimeEpoch(logDate.toString(), logHour, logMinute)
                    onSaveMoodEntry(
                        MoodEntryEntity(
                            dateIso = logDate.toString(),
                            timestamp = ts,
                            moodKey = selectedMood.key,
                            note = noteDraft.trim()
                        )
                    )
                    noteDraft = ""
                    banner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                        "آپ کی کیفیت محفوظ کر لی گئی ہے۔"
                    } else {
                        "Mood entry saved privately on your device."
                    }
                },
                accentPalette = accentPalette,
                icon = Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Weekly & Monthly Trends + Chart Card
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    Icon(Icons.Rounded.Insights, contentDescription = null, tint = accentPrimary)
                    UrduSafeText(
                        text = if (isUrdu) "موڈ رجحانات اور چارٹ" else "Trends & Chart",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(HumdamSpacing.sm))

            Row(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                LiquidGlassChip(
                    label = if (isUrdu) "ہفتہ وار (7 دن)" else "Weekly (7d)",
                    selected = trendWindowDays == 7,
                    onClick = { trendWindowDays = 7 },
                    darkTheme = darkTheme,
                    accentPalette = accentPalette
                )
                LiquidGlassChip(
                    label = if (isUrdu) "ماہانہ (30 دن)" else "Monthly (30d)",
                    selected = trendWindowDays == 30,
                    onClick = { trendWindowDays = 30 },
                    darkTheme = darkTheme,
                    accentPalette = accentPalette
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            if (trendSummary.totalEntries == 0) {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Insights,
                    title = if (isUrdu) "اس مدت میں کوئی ریکارڈ نہیں" else "No mood entries in this range yet",
                    message = if (isUrdu) {
                        "اوپر سے آج کی کیفیت درج کریں تاکہ ہفتہ وار اور ماہانہ رجحان نظر آسکے۔"
                    } else {
                        "Log your first check-in above to unlock your personal mood trend chart."
                    },
                    inCard = true
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    LiquidGlassBentoTile(
                        title = if (isUrdu) "کل اندراج" else "Check-Ins",
                        value = "${trendSummary.totalEntries}",
                        icon = Icons.Rounded.Mood,
                        selected = false,
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassBentoTile(
                        title = if (isUrdu) "غالب کیفیت" else "Top Mood",
                        value = trendSummary.dominantMood?.let {
                            if (isUrdu) it.labelUr else it.labelEn
                        } ?: "—",
                        icon = Icons.Rounded.Insights,
                        selected = true,
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(HumdamSpacing.md))

                // Mood Score Trend Bar Chart
                LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                    UrduSafeText(
                        text = if (isUrdu) {
                            "روزانہ ذہنی سکون اسکور (1 تا 5)"
                        } else {
                            "Daily Mood Score Timeline (1–5)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    val series = trendSummary.dailySeries
                    val trackBg = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                    ) {
                        val n = series.size.coerceAtLeast(1)
                        val gap = if (n > 10) 3.dp.toPx() else 8.dp.toPx()
                        val totalGap = gap * (n - 1)
                        val barW = ((size.width - totalGap) / n).coerceAtLeast(3f)
                        series.forEachIndexed { idx, point ->
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = trackBg,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                            if (point.entryCount > 0) {
                                val fraction = (point.averageScore / 5f).coerceIn(0.15f, 1f)
                                val barH = size.height * fraction
                                val barColor = point.dominantMood?.let { Color(it.colorHex) } ?: accentPrimary
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(x, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                                )
                            }
                        }
                    }
                    if (trendWindowDays <= 7) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            series.forEach { pt ->
                                Text(
                                    text = pt.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(HumdamSpacing.md))

                // Distribution per mood option
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    Phase2MoodOption.entries.forEach { opt ->
                        val count = trendSummary.countsByMood[opt] ?: 0
                        if (count > 0) {
                            val ratio = count.toFloat() / trendSummary.totalEntries.coerceAtLeast(1)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    UrduSafeText(
                                        text = if (isUrdu) opt.labelUr else opt.labelEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$count (${(ratio * 100).toInt()}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LiquidGlassProgressBar(
                                    progress = ratio,
                                    accentPalette = accentPalette,
                                    darkTheme = darkTheme,
                                    reducedMotion = reducedMotion
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Monthly Calendar View
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accentPrimary)
                    UrduSafeText(
                        text = if (isUrdu) "موڈ کیلنڈر" else "Mood Calendar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (selectedCalendarDate != null) {
                    TextButton(onClick = { selectedCalendarDate = null }) {
                        UrduSafeText(if (isUrdu) "سب دکھائیں" else "Clear Day")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = if (isUrdu) "پچھلا مہینہ" else "Previous month")
                }
                UrduSafeText(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = if (isUrdu) "اگلا مہینہ" else "Next month")
                }
            }

            Spacer(Modifier.height(HumdamSpacing.xs))

            val dayHeaders = if (isUrdu) {
                listOf("پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ", "اتوار")
            } else {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { hdr ->
                    UrduSafeText(
                        text = hdr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            val firstDay = displayedMonth.atDay(1)
            val leadingOffset = firstDay.dayOfWeek.value - 1 // Monday = 0 .. Sunday = 6
            val daysInMonth = displayedMonth.lengthOfMonth()
            val totalCells = ((leadingOffset + daysInMonth + 6) / 7) * 7

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (rowIdx in 0 until (totalCells / 7)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (colIdx in 0..6) {
                            val cellIdx = rowIdx * 7 + colIdx
                            val dayNum = cellIdx - leadingOffset + 1
                            if (dayNum !in 1..daysInMonth) {
                                Spacer(Modifier.weight(1f))
                            } else {
                                val cellDate = displayedMonth.atDay(dayNum)
                                val iso = cellDate.toString()
                                val dayEntries = entriesByDate[iso].orEmpty()
                                val latestDayMood = dayEntries.firstOrNull()?.let { Phase2MoodOption.fromKey(it.moodKey) }
                                val isSelectedDay = selectedCalendarDate == cellDate
                                val isTodayCell = cellDate == today

                                val cellBg = when {
                                    isSelectedDay -> if (darkTheme) HumdamColors.DarkInsetSelected else HumdamColors.LightInsetSelected
                                    latestDayMood != null -> Color(latestDayMood.colorHex).copy(alpha = 0.14f)
                                    darkTheme -> HumdamColors.DarkSurfaceHigh
                                    else -> HumdamColors.LightInset
                                }
                                val cellBorder = when {
                                    isSelectedDay -> accentPrimary
                                    isTodayCell -> accentPrimary.copy(alpha = 0.65f)
                                    darkTheme -> HumdamColors.DarkBorder
                                    else -> HumdamColors.LightBorder
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(HumdamRadius.sm))
                                        .background(cellBg)
                                        .border(if (isSelectedDay) 1.5.dp else 1.dp, cellBorder, RoundedCornerShape(HumdamRadius.sm))
                                        .clickable {
                                            selectedCalendarDate = if (isSelectedDay) null else cellDate
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isTodayCell || isSelectedDay) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (latestDayMood != null) {
                                            Spacer(Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(latestDayMood.colorHex))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Mood History List with Edit & Delete
        LiquidGlassCard(darkTheme = darkTheme) {
            UrduSafeText(
                text = selectedCalendarDate?.let {
                    if (isUrdu) "${it} کی کیفیات" else "Mood History · $it"
                } ?: if (isUrdu) "تمام محفوظ کیفیات" else "Recent Mood History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(HumdamSpacing.md))

            if (historyList.isEmpty()) {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Mood,
                    title = if (isUrdu) "کوئی ریکارڈ نہیں ملا" else "No mood entries for this filter",
                    message = if (isUrdu) {
                        "اوپر سے نیا موڈ درج کریں یا کیلنڈر سے دوسرا دن منتخب کریں۔"
                    } else {
                        "Save a check-in above or tap another day on the calendar."
                    },
                    inCard = true
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    historyList.forEach { entry ->
                        val opt = Phase2MoodOption.fromKey(entry.moodKey)
                        val optColor = Color(opt.colorHex)
                        LiquidGlassInsetSurface(
                            darkTheme = darkTheme,
                            cornerRadius = HumdamRadius.sm,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(optColor)
                                    )
                                    Column {
                                        UrduSafeText(
                                            text = if (isUrdu) opt.labelUr else opt.labelEn,
                                            fontWeight = FontWeight.Bold,
                                            color = optColor
                                        )
                                        Text(
                                            text = "${entry.dateIso} · ${Phase2Analytics.formatEpochTime(entry.timestamp)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEntry = entry
                                            editMood = opt
                                            editNote = entry.note
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = if (isUrdu) "ترمیم" else "Edit", tint = accentPrimary)
                                    }
                                    IconButton(onClick = { deleteCandidate = entry }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (entry.note.isNotBlank()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                                )
                                UrduSafeText(
                                    text = entry.note,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    editingEntry?.let { current ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "کیفیت میں ترمیم کریں" else "Edit Mood Check-In", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xs)
                    ) {
                        Phase2MoodOption.entries.forEach { opt ->
                            LiquidGlassChip(
                                label = if (isUrdu) opt.labelUr else opt.labelEn,
                                selected = editMood == opt,
                                onClick = { editMood = opt },
                                darkTheme = darkTheme,
                                accentPalette = accentPalette
                            )
                        }
                    }
                    LiquidGlassTextField(
                        value = editNote,
                        onValueChange = { editNote = it },
                        label = if (isUrdu) "ذاتی نوٹ" else "Personal Note",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMoodEntry(current.copy(moodKey = editMood.key, note = editNote.trim()))
                        editingEntry = null
                        banner = HumdamBannerTone.SUCCESS to if (isUrdu) "کیفیت اپ ڈیٹ ہو گئی۔" else "Mood entry updated."
                    }
                ) {
                    UrduSafeText(if (isUrdu) "محفوظ" else "Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    deleteCandidate?.let { victim ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "کیفیت حذف کریں؟" else "Delete Mood Entry?", fontWeight = FontWeight.Bold) },
            text = {
                UrduSafeText(
                    if (isUrdu) {
                        "یہ ریکارڈ آپ کے مقامی ڈیٹا بیس سے ہٹا دیا جائے گا۔"
                    } else {
                        "Remove this mood log from your local device?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMoodEntry(victim)
                        deleteCandidate = null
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
