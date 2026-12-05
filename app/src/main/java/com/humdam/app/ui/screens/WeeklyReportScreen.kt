package com.humdam.app.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.DailyHabitEntity
import com.humdam.app.data.DiaryEntryEntity
import com.humdam.app.data.ExerciseLogEntity
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.MoodEntryEntity
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassBentoTile
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressBar
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.util.Phase2Analytics
import com.humdam.app.util.Phase2MoodOption
import com.humdam.app.util.WeeklyProgressReportData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale

@Composable
fun WeeklyReportScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    reducedMotion: Boolean,
    diaryEntries: List<DiaryEntryEntity>,
    moodEntries: List<MoodEntryEntity>,
    exerciseLogs: List<ExerciseLogEntity>,
    dailyHabits: List<DailyHabitEntity>,
    conversationHistory: List<ConversationHistoryEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)
    val today = remember { LocalDate.now() }
    val weekStarts = remember(today) { Phase2Analytics.availableWeekStarts(today, weeksCount = 12) }

    var weekIndex by remember { mutableIntStateOf(0) } // 0 = current week, higher = older weeks
    val activeWeekStart = weekStarts[weekIndex.coerceIn(0, weekStarts.lastIndex)]
    var banner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    val report = remember(
        activeWeekStart,
        diaryEntries,
        moodEntries,
        exerciseLogs,
        dailyHabits,
        conversationHistory
    ) {
        Phase2Analytics.computeWeeklyReport(
            weekStart = activeWeekStart,
            diaryEntries = diaryEntries,
            moodEntries = moodEntries,
            exerciseLogs = exerciseLogs,
            dailyHabits = dailyHabits,
            conversationHistory = conversationHistory
        )
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        val bytes = buildWeeklySummaryPdfBytes(report)
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                        } ?: error("PDF output stream unavailable")
                    }
                }.onSuccess {
                    banner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                        "ہفتہ وار PDF رپورٹ محفوظ کر لی گئی۔"
                    } else {
                        "Weekly PDF report saved cleanly on your device."
                    }
                }.onFailure {
                    Toast.makeText(
                        context,
                        if (isUrdu) "PDF محفوظ کرنے میں خرابی" else "Could not export PDF report",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = HumdamSpacing.lg, end = HumdamSpacing.lg, top = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xxl)
    ) {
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
                    text = if (isUrdu) "ہفتہ وار پیش رفت رپورٹ" else "Weekly Progress Report",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "آپ کے اصل محفوظ ڈیٹا پر مبنی ہفتہ وار خلاصہ"
                    } else {
                        "Truthful weekly wellness summary from your stored records"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        banner?.let { (tone, msg) ->
            LiquidGlassStatusBanner(
                darkTheme = darkTheme,
                tone = tone,
                message = msg,
                onDismiss = { banner = null }
            )
        }

        // Week Navigation & Previous Reports Picker
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    enabled = weekIndex < weekStarts.lastIndex,
                    onClick = { weekIndex = (weekIndex + 1).coerceAtMost(weekStarts.lastIndex) }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = if (isUrdu) "پچھلا ہفتہ" else "Previous week")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    UrduSafeText(
                        text = when (weekIndex) {
                            0 -> if (isUrdu) "موجودہ ہفتہ" else "This Week"
                            1 -> if (isUrdu) "گزشتہ ہفتہ" else "Last Week"
                            else -> if (isUrdu) "$weekIndex ہفتے پہلے" else "$weekIndex Weeks Ago"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                    Text(
                        text = "${report.weekStartIso}  –  ${report.weekEndIso}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    enabled = weekIndex > 0,
                    onClick = { weekIndex = (weekIndex - 1).coerceAtLeast(0) }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = if (isUrdu) "اگلا ہفتہ" else "Next week")
                }
            }

            Spacer(Modifier.height(HumdamSpacing.sm))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.xs)) {
                items(weekStarts.indices.toList()) { idx ->
                    val startIso = weekStarts[idx].toString()
                    val label = when (idx) {
                        0 -> if (isUrdu) "اس ہفتے" else "Current"
                        1 -> if (isUrdu) "پچھلا ہفتہ" else "Last Wk"
                        else -> startIso.substring(5) // MM-DD
                    }
                    LiquidGlassChip(
                        label = label,
                        selected = weekIndex == idx,
                        onClick = { weekIndex = idx },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                }
            }
        }

        if (!report.hasSufficientData) {
            LiquidGlassEmptyState(
                darkTheme = darkTheme,
                icon = Icons.Rounded.Insights,
                title = if (isUrdu) "اس ہفتے کے لیے ابھی کوئی ڈیٹا موجود نہیں" else "Not enough data recorded for this week",
                message = if (isUrdu) {
                    "ہمدم کبھی جعلی یا فرضی اعدادوشمار نہیں دکھاتا۔ جب آپ اس ہفتے موڈ، ڈائری، ورزش یا روزمرہ نگہداشت درج کریں گے تو اصل رپورٹ یہاں تیار ہو جائے گی۔"
                } else {
                    "Humdam never invents fake statistics. Log a mood check-in, diary or voice entry, exercise, or hydration habit during this week to generate your real summary."
                }
            )
        } else {
            // Bento Summary Metrics inside unified surface
            LiquidGlassCard(darkTheme = darkTheme) {
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassBentoTile(
                            title = if (isUrdu) "غالب موڈ" else "Dominant Mood",
                            value = report.dominantMood?.let {
                                if (isUrdu) it.labelUr else it.labelEn
                            } ?: (if (isUrdu) "${report.moodEntriesCount} بار" else "—"),
                            subtitle = if (isUrdu) "${report.moodEntriesCount} موڈ اندراج" else "${report.moodEntriesCount} mood logs",
                            icon = Icons.Rounded.Mood,
                            selected = false,
                            darkTheme = darkTheme,
                            accentPalette = accentPalette,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassBentoTile(
                            title = if (isUrdu) "ڈائری و آواز" else "Diary & Voice",
                            value = "${report.diaryTextCount + report.voiceNoteCount}",
                            subtitle = if (isUrdu) "${report.diaryTextCount} تحریر · ${report.voiceNoteCount} آواز" else "${report.diaryTextCount} text · ${report.voiceNoteCount} voice",
                            icon = Icons.Rounded.Book,
                            selected = false,
                            darkTheme = darkTheme,
                            accentPalette = accentPalette,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassBentoTile(
                            title = if (isUrdu) "مکمل ورزشیں" else "Exercises Done",
                            value = "${report.exercisesCompletedCount}",
                            subtitle = if (isUrdu) "آسان و محفوظ سیشن" else "Adaptive sessions",
                            icon = Icons.Rounded.AccessibilityNew,
                            selected = false,
                            darkTheme = darkTheme,
                            accentPalette = accentPalette,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassBentoTile(
                            title = if (isUrdu) "چیک ان و پانی" else "Check-Ins & Water",
                            value = "${report.checkInsCount}",
                            subtitle = if (isUrdu) {
                                String.format(Locale.ENGLISH, "%.1f گلاس اوسط", report.averageWaterGlasses)
                            } else {
                                String.format(Locale.ENGLISH, "%.1f glasses avg/day", report.averageWaterGlasses)
                            },
                            icon = Icons.Rounded.WaterDrop,
                            selected = false,
                            darkTheme = darkTheme,
                            accentPalette = accentPalette,
                            onClick = {},
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Daily Activity & Mood Chart Card
            LiquidGlassCard(darkTheme = darkTheme) {
                UrduSafeText(
                    text = if (isUrdu) "7 دنوں کی سرگرمی کا چارٹ" else "7-Day Activity Overview",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "ہر دن کی مکمل ورزشیں، ڈائری اندراج اور چیک ان"
                    } else {
                        "Combined exercises, diary/voice notes & companion check-ins per day"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(HumdamSpacing.md))

                val maxActs = (report.dailyBreakdown.maxOfOrNull { it.totalActivities } ?: 1).coerceAtLeast(1)
                val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val gap = 10.dp.toPx()
                    val radiusPx = 4.dp.toPx()
                    val count = report.dailyBreakdown.size.coerceAtLeast(1)
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(6f)
                    report.dailyBreakdown.forEachIndexed { idx, day ->
                        val x = idx * (barW + gap)
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(x, 0f),
                            size = Size(barW, size.height),
                            cornerRadius = CornerRadius(radiusPx, radiusPx)
                        )
                        if (day.totalActivities > 0) {
                            val h = (size.height * (day.totalActivities.toFloat() / maxActs)).coerceAtLeast(16f)
                            drawRoundRect(
                                color = accentPrimary,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(radiusPx, radiusPx)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    report.dailyBreakdown.forEach { day ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            UrduSafeText(
                                text = if (isUrdu) day.dayShortUr else day.dayShortEn,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${day.totalActivities}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (day.totalActivities > 0) accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Mood Breakdown Card
            if (report.moodEntriesCount > 0) {
                LiquidGlassCard(darkTheme = darkTheme) {
                    UrduSafeText(
                        text = if (isUrdu) "ہفتہ وار موڈ کا تناسب" else "Weekly Mood Statistics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                        Phase2MoodOption.entries.forEach { opt ->
                            val cnt = report.moodDistribution[opt] ?: 0
                            if (cnt > 0) {
                                val pct = cnt.toFloat() / report.moodEntriesCount.coerceAtLeast(1)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    UrduSafeText(
                                        text = if (isUrdu) opt.labelUr else opt.labelEn,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$cnt (${(pct * 100).toInt()}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LiquidGlassProgressBar(
                                    progress = pct,
                                    accentPalette = accentPalette,
                                    darkTheme = darkTheme,
                                    reducedMotion = reducedMotion
                                )
                            }
                        }
                    }
                }
            }

            // Export Optional Offline PDF Report
            LiquidGlassCard(darkTheme = darkTheme) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = accentPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        UrduSafeText(
                            text = if (isUrdu) "مکمل ہفتہ وار PDF رپورٹ محفوظ کریں" else "Export Offline Weekly PDF",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) {
                                "ذاتی ریکارڈ کے لیے صاف PDF رپورٹ براہ راست اپنے فون میں محفوظ کریں (صفر انٹرنیٹ)۔"
                            } else {
                                "Generate a clean offline PDF summary on your device for personal reflection."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = HumdamSpacing.sm),
                    color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
                )
                LiquidGlassButton(
                    text = if (isUrdu) "PDF رپورٹ محفوظ کریں" else "Export Weekly PDF",
                    onClick = { pdfExportLauncher.launch("humdam_weekly_report_${report.weekStartIso}.pdf") },
                    accentPalette = accentPalette,
                    icon = Icons.Rounded.PictureAsPdf,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }
}

private fun buildWeeklySummaryPdfBytes(report: WeeklyProgressReportData): ByteArray {
    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = doc.startPage(pageInfo)
    val canvas = page.canvas

    val titlePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#0F172A")
        textSize = 20f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headingPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#1E293B")
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#334155")
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    val notePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#475569")
        textSize = 10f
    }

    var y = 60f
    canvas.drawText("Humdam — Weekly Wellness Progress Report", 48f, y, titlePaint)
    y += 24f
    canvas.drawText("Week Range: ${report.weekStartIso} to ${report.weekEndIso}", 48f, y, bodyPaint)
    y += 32f

    canvas.drawText("Activity Summary", 48f, y, headingPaint)
    y += 22f
    val summaryLines = listOf(
        "Mood Check-Ins Logged: ${report.moodEntriesCount}",
        "Most Frequent Mood: ${report.dominantMood?.labelEn ?: "Not enough logs"}",
        "Written Diary Entries: ${report.diaryTextCount}",
        "Smart Voice Diary Notes: ${report.voiceNoteCount}",
        "Exercises Completed: ${report.exercisesCompletedCount}",
        "Companion Daily Check-Ins: ${report.checkInsCount}",
        "Average Water Intake: ${String.format(Locale.ENGLISH, "%.1f", report.averageWaterGlasses)} glasses / day",
        "Meals Logged Across Week: ${report.mealsLoggedCount}"
    )
    summaryLines.forEach { line ->
        canvas.drawText("• $line", 56f, y, bodyPaint)
        y += 20f
    }

    y += 16f
    canvas.drawText("Mood Distribution", 48f, y, headingPaint)
    y += 22f
    Phase2MoodOption.entries.forEach { opt ->
        val count = report.moodDistribution[opt] ?: 0
        canvas.drawText("${opt.labelEn}: $count", 56f, y, bodyPaint)
        y += 18f
    }

    y += 16f
    canvas.drawText("Daily Breakdown", 48f, y, headingPaint)
    y += 22f
    report.dailyBreakdown.forEach { day ->
        canvas.drawText(
            "${day.dateIso} (${day.dayShortEn}): ${day.totalActivities} activities · ${day.waterGlasses} glasses water",
            56f,
            y,
            bodyPaint
        )
        y += 18f
    }

    y += 26f
    canvas.drawText(
        "Privacy & Care Note: Generated 100% offline on device. Non-medical personal wellness reflection.",
        48f,
        y,
        notePaint
    )

    doc.finishPage(page)
    val stream = java.io.ByteArrayOutputStream()
    doc.writeTo(stream)
    doc.close()
    return stream.toByteArray()
}
