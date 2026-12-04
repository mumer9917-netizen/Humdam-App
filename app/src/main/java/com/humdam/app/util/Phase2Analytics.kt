package com.humdam.app.util

import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.DailyHabitEntity
import com.humdam.app.data.DiaryEntryEntity
import com.humdam.app.data.ExerciseItem
import com.humdam.app.data.ExerciseLogEntity
import com.humdam.app.data.MoodEntryEntity
import com.humdam.app.data.TimelineEventEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class Phase2MoodOption(
    val key: String,
    val labelEn: String,
    val labelUr: String,
    val wellnessScore: Int,
    val colorHex: Long
) {
    HAPPY("happy", "Happy", "خوش", 5, 0xFF3E8E6E),
    CALM("calm", "Calm", "پُرسکون", 4, 0xFF7BA891),
    NORMAL("normal", "Normal", "معمول کے مطابق", 3, 0xFF8A7A99),
    TIRED("tired", "Tired", "تھکا ہوا", 2, 0xFFD49A42),
    STRESSED("stressed", "Stressed", "دباؤ / پریشانی", 2, 0xFFCA6652),
    SAD("sad", "Sad", "اداس", 1, 0xFF957EB8);

    companion object {
        fun fromKey(raw: String?): Phase2MoodOption = when (raw?.lowercase()?.trim()) {
            "happy", "hopeful", "grateful", "very_good" -> HAPPY
            "calm" -> CALM
            "normal", "okay" -> NORMAL
            "tired" -> TIRED
            "stressed", "worried" -> STRESSED
            "sad", "heavy", "not_good" -> SAD
            else -> NORMAL
        }
    }
}

data class DailyMoodPoint(
    val dateIso: String,
    val shortLabel: String,
    val averageScore: Float, // 0f when no entries that day
    val entryCount: Int,
    val dominantMood: Phase2MoodOption?
)

data class MoodTrendSummary(
    val totalEntries: Int,
    val averageScore: Float,
    val dominantMood: Phase2MoodOption?,
    val countsByMood: Map<Phase2MoodOption, Int>,
    val dailySeries: List<DailyMoodPoint>
)

enum class TimelineSourceType {
    MOOD,
    DIARY,
    VOICE_NOTE,
    EXERCISE,
    CHECK_IN,
    IMPORTANT_EVENT,
    CUSTOM_EVENT
}

data class DailyTimelineItem(
    val uniqueKey: String,
    val sourceType: TimelineSourceType,
    val timestamp: Long,
    val dateIso: String,
    val titleEn: String,
    val titleUr: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val editableEvent: TimelineEventEntity? = null,
    val editableMood: MoodEntryEntity? = null
)

data class WeeklyDaySummary(
    val dateIso: String,
    val dayShortEn: String,
    val dayShortUr: String,
    val moodAvg: Float,
    val exercisesCount: Int,
    val diaryAndVoiceCount: Int,
    val checkInsCount: Int,
    val waterGlasses: Int
) {
    val totalActivities: Int
        get() = exercisesCount + diaryAndVoiceCount + checkInsCount
}

data class WeeklyProgressReportData(
    val weekStartIso: String,
    val weekEndIso: String,
    val hasSufficientData: Boolean,
    val totalSignals: Int,
    val moodEntriesCount: Int,
    val averageMoodScore: Float,
    val dominantMood: Phase2MoodOption?,
    val moodDistribution: Map<Phase2MoodOption, Int>,
    val diaryTextCount: Int,
    val voiceNoteCount: Int,
    val exercisesCompletedCount: Int,
    val checkInsCount: Int,
    val habitDaysLogged: Int,
    val averageWaterGlasses: Float,
    val mealsLoggedCount: Int,
    val dailyBreakdown: List<WeeklyDaySummary>
)

data class OfficialEmergencyGuidance(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val number: String,
    val descEn: String,
    val descUr: String
)

object Phase2Analytics {

    val OFFICIAL_EMERGENCY_SERVICES: List<OfficialEmergencyGuidance> = listOf(
        OfficialEmergencyGuidance(
            id = "rescue_1122",
            titleEn = "Rescue Emergency Helpline",
            titleUr = "ریسکیو ہنگامی ہیلپ لائن",
            number = "1122",
            descEn = "Official ambulance, medical & rescue emergency service (Pakistan).",
            descUr = "سرکاری ایمبولینس اور فوری طبی مدد کی ہنگامی سروس (پاکستان)۔"
        ),
        OfficialEmergencyGuidance(
            id = "police_15",
            titleEn = "Emergency Police",
            titleUr = "ہنگامی پولیس مدد",
            number = "15",
            descEn = "Official local emergency police helpline.",
            descUr = "مقامی ہنگامی پولیس ہیلپ لائن۔"
        ),
        OfficialEmergencyGuidance(
            id = "edhi_115",
            titleEn = "Edhi Emergency Helpline",
            titleUr = "ایدھی ہنگامی مدد",
            number = "115",
            descEn = "24/7 charitable ambulance & urgent community support.",
            descUr = "24 گھنٹے ایمبولینس اور فوری سماجی امداد۔"
        )
    )

    fun toLocalDateIso(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMs).atZone(zoneId).toLocalDate().toString()
    }

    fun formatEpochTime(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val dt = Instant.ofEpochMilli(epochMs).atZone(zoneId).toLocalTime()
        val hour12 = when {
            dt.hour == 0 -> 12
            dt.hour > 12 -> dt.hour - 12
            else -> dt.hour
        }
        val amPm = if (dt.hour < 12) "AM" else "PM"
        return String.format(Locale.ENGLISH, "%d:%02d %s", hour12, dt.minute, amPm)
    }

    fun combineDateAndTimeEpoch(
        dateIso: String,
        hour: Int,
        minute: Int,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val date = runCatching { LocalDate.parse(dateIso) }.getOrElse { LocalDate.now(zoneId) }
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
    }

    fun computeMoodTrends(
        entries: List<MoodEntryEntity>,
        referenceDate: LocalDate = LocalDate.now(),
        daysBack: Int = 7
    ): MoodTrendSummary {
        val safeDays = daysBack.coerceAtLeast(1)
        val startDate = referenceDate.minusDays((safeDays - 1).toLong())
        val startIso = startDate.toString()
        val endIso = referenceDate.toString()

        val windowEntries = entries.filter { it.dateIso in startIso..endIso }
        val counts = LinkedHashMap<Phase2MoodOption, Int>().apply {
            Phase2MoodOption.entries.forEach { put(it, 0) }
        }
        windowEntries.forEach { e ->
            val opt = Phase2MoodOption.fromKey(e.moodKey)
            counts[opt] = (counts[opt] ?: 0) + 1
        }

        val byDate = windowEntries.groupBy { it.dateIso }
        val series = (0 until safeDays).map { offset ->
            val d = startDate.plusDays(offset.toLong())
            val iso = d.toString()
            val dayList = byDate[iso].orEmpty()
            val avg = if (dayList.isEmpty()) 0f else {
                dayList.map { Phase2MoodOption.fromKey(it.moodKey).wellnessScore }.average().toFloat()
            }
            val dom = dayList.groupingBy { Phase2MoodOption.fromKey(it.moodKey) }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
            val shortLbl = if (safeDays <= 7) {
                d.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            } else {
                String.format(Locale.ENGLISH, "%d/%d", d.monthValue, d.dayOfMonth)
            }
            DailyMoodPoint(
                dateIso = iso,
                shortLabel = shortLbl,
                averageScore = avg,
                entryCount = dayList.size,
                dominantMood = dom
            )
        }

        val avgAll = if (windowEntries.isEmpty()) 0f else {
            windowEntries.map { Phase2MoodOption.fromKey(it.moodKey).wellnessScore }.average().toFloat()
        }
        val domAll = counts.filterValues { it > 0 }.maxByOrNull { it.value }?.key

        return MoodTrendSummary(
            totalEntries = windowEntries.size,
            averageScore = avgAll,
            dominantMood = domAll,
            countsByMood = counts,
            dailySeries = series
        )
    }

    fun buildDailyTimeline(
        dateIso: String,
        diaryEntries: List<DiaryEntryEntity>,
        moodEntries: List<MoodEntryEntity>,
        exerciseLogs: List<ExerciseLogEntity>,
        conversationHistory: List<ConversationHistoryEntity>,
        customEvents: List<TimelineEventEntity>,
        exercisesById: Map<Int, ExerciseItem>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<DailyTimelineItem> {
        val items = mutableListOf<DailyTimelineItem>()

        moodEntries.filter { it.dateIso == dateIso }.forEach { mood ->
            val opt = Phase2MoodOption.fromKey(mood.moodKey)
            items += DailyTimelineItem(
                uniqueKey = "mood_${mood.id}_${mood.timestamp}",
                sourceType = TimelineSourceType.MOOD,
                timestamp = mood.timestamp,
                dateIso = mood.dateIso,
                titleEn = "Mood: ${opt.labelEn}",
                titleUr = "کیفیت: ${opt.labelUr}",
                descriptionEn = mood.note.ifBlank { "Mood check-in recorded" },
                descriptionUr = mood.note.ifBlank { "روزانہ کیفیت محفوظ کی گئی" },
                editableMood = mood
            )
        }

        diaryEntries.filter { toLocalDateIso(it.createdAt, zoneId) == dateIso }.forEach { entry ->
            val isVoice = !entry.voiceFilePath.isNullOrBlank()
            items += DailyTimelineItem(
                uniqueKey = "diary_${entry.id}_${entry.createdAt}",
                sourceType = if (isVoice) TimelineSourceType.VOICE_NOTE else TimelineSourceType.DIARY,
                timestamp = entry.createdAt,
                dateIso = dateIso,
                titleEn = entry.title.ifBlank {
                    if (isVoice) "Voice Diary Note" else "Diary Entry"
                },
                titleUr = entry.title.ifBlank {
                    if (isVoice) "صوتی ڈائری نوٹ" else "ذاتی ڈائری تحریر"
                },
                descriptionEn = buildString {
                    if (isVoice) append("Voice note (${entry.durationSec}s)")
                    if (entry.content.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(entry.content)
                    } else if (entry.transcriptNote.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(entry.transcriptNote)
                    }
                    if (isEmpty()) append("Saved privately on device")
                },
                descriptionUr = buildString {
                    if (isVoice) append("صوتی پیغام (${entry.durationSec} سیکنڈ)")
                    if (entry.content.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(entry.content)
                    } else if (entry.transcriptNote.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(entry.transcriptNote)
                    }
                    if (isEmpty()) append("ڈیوائس پر محفوظ")
                }
            )
        }

        exerciseLogs.filter { it.dateIso == dateIso }.forEach { log ->
            val ex = exercisesById[log.exerciseId]
            items += DailyTimelineItem(
                uniqueKey = "ex_${log.id}_${log.completedAt}",
                sourceType = TimelineSourceType.EXERCISE,
                timestamp = log.completedAt,
                dateIso = log.dateIso,
                titleEn = ex?.title_en ?: "Completed Adaptive Exercise",
                titleUr = ex?.title_ur ?: "مکمل شدہ آسان مشق",
                descriptionEn = ex?.let { "${it.duration_seconds}s gentle movement completed" }
                    ?: "Routine marked complete",
                descriptionUr = ex?.let { "${it.duration_seconds} سیکنڈ کی مشق مکمل ہوئی" }
                    ?: "ورزش مکمل درج ہوئی"
            )
        }

        conversationHistory.filter { it.dateIso == dateIso }.forEach { conv ->
            items += DailyTimelineItem(
                uniqueKey = "conv_${conv.id}_${conv.timestamp}",
                sourceType = TimelineSourceType.CHECK_IN,
                timestamp = conv.timestamp,
                dateIso = conv.dateIso,
                titleEn = "Check-In · ${conv.userChoiceEn}",
                titleUr = "حال احوال · ${conv.userChoiceUr}",
                descriptionEn = conv.userNote.ifBlank { conv.humdamReplyEn },
                descriptionUr = conv.userNote.ifBlank { conv.humdamReplyUr }
            )
        }

        customEvents.filter { it.dateIso == dateIso }.forEach { ev ->
            val isImportant = ev.category.equals("important", ignoreCase = true)
            items += DailyTimelineItem(
                uniqueKey = "event_${ev.id}_${ev.timestamp}",
                sourceType = if (isImportant) TimelineSourceType.IMPORTANT_EVENT else TimelineSourceType.CUSTOM_EVENT,
                timestamp = ev.timestamp,
                dateIso = ev.dateIso,
                titleEn = ev.title,
                titleUr = ev.title,
                descriptionEn = ev.description.ifBlank {
                    if (isImportant) "Important personal milestone" else "Personal timeline note"
                },
                descriptionUr = ev.description.ifBlank {
                    if (isImportant) "اہم ذاتی واقعہ" else "ذاتی ٹائم لائن سرگرمی"
                },
                editableEvent = ev
            )
        }

        return items.sortedBy { it.timestamp }
    }

    fun startOfWeekMonday(date: LocalDate): LocalDate {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    fun availableWeekStarts(referenceDate: LocalDate = LocalDate.now(), weeksCount: Int = 8): List<LocalDate> {
        val currentWeek = startOfWeekMonday(referenceDate)
        return (0 until weeksCount.coerceAtLeast(1)).map { w ->
            currentWeek.minusWeeks(w.toLong())
        }
    }

    fun computeWeeklyReport(
        weekStart: LocalDate,
        diaryEntries: List<DiaryEntryEntity>,
        moodEntries: List<MoodEntryEntity>,
        exerciseLogs: List<ExerciseLogEntity>,
        dailyHabits: List<DailyHabitEntity>,
        conversationHistory: List<ConversationHistoryEntity>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WeeklyProgressReportData {
        val weekEnd = weekStart.plusDays(6)
        val startIso = weekStart.toString()
        val endIso = weekEnd.toString()

        val weekMoods = moodEntries.filter { it.dateIso in startIso..endIso }
        val weekDiary = diaryEntries.filter { toLocalDateIso(it.createdAt, zoneId) in startIso..endIso }
        val weekExercises = exerciseLogs.filter { it.dateIso in startIso..endIso }
        val weekHabits = dailyHabits.filter { it.dateIso in startIso..endIso }
        val weekCheckIns = conversationHistory.filter { it.dateIso in startIso..endIso }

        val moodCounts = LinkedHashMap<Phase2MoodOption, Int>().apply {
            Phase2MoodOption.entries.forEach { put(it, 0) }
        }
        weekMoods.forEach { entry ->
            val opt = Phase2MoodOption.fromKey(entry.moodKey)
            moodCounts[opt] = (moodCounts[opt] ?: 0) + 1
        }
        val dominantMood = moodCounts.filterValues { it > 0 }.maxByOrNull { it.value }?.key
        val avgMoodScore = if (weekMoods.isEmpty()) 0f else {
            weekMoods.map { Phase2MoodOption.fromKey(it.moodKey).wellnessScore }.average().toFloat()
        }

        val voiceCount = weekDiary.count { !it.voiceFilePath.isNullOrBlank() }
        val textDiaryCount = weekDiary.size - voiceCount

        val habitsWithActivity = weekHabits.filter {
            it.waterGlasses > 0 || it.breakfastDone || it.lunchDone || it.dinnerDone || it.postureRefreshes > 0
        }
        val avgWater = if (habitsWithActivity.isEmpty()) 0f else {
            habitsWithActivity.map { it.waterGlasses }.average().toFloat()
        }
        val mealsTotal = weekHabits.sumOf {
            (if (it.breakfastDone) 1 else 0) +
                (if (it.lunchDone) 1 else 0) +
                (if (it.dinnerDone) 1 else 0)
        }

        val habitsByDate = weekHabits.associateBy { it.dateIso }
        val moodsByDate = weekMoods.groupBy { it.dateIso }
        val exByDate = weekExercises.groupBy { it.dateIso }
        val diaryByDate = weekDiary.groupBy { toLocalDateIso(it.createdAt, zoneId) }
        val checkInsByDate = weekCheckIns.groupBy { it.dateIso }

        val dayLabelsUr = mapOf(
            DayOfWeek.MONDAY to "پیر",
            DayOfWeek.TUESDAY to "منگل",
            DayOfWeek.WEDNESDAY to "بدھ",
            DayOfWeek.THURSDAY to "جمعرات",
            DayOfWeek.FRIDAY to "جمعہ",
            DayOfWeek.SATURDAY to "ہفتہ",
            DayOfWeek.SUNDAY to "اتوار"
        )

        val breakdown = (0..6).map { offset ->
            val d = weekStart.plusDays(offset.toLong())
            val iso = d.toString()
            val dMoods = moodsByDate[iso].orEmpty()
            val avgD = if (dMoods.isEmpty()) 0f else {
                dMoods.map { Phase2MoodOption.fromKey(it.moodKey).wellnessScore }.average().toFloat()
            }
            WeeklyDaySummary(
                dateIso = iso,
                dayShortEn = d.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
                dayShortUr = dayLabelsUr[d.dayOfWeek] ?: d.dayOfWeek.name.take(3),
                moodAvg = avgD,
                exercisesCount = exByDate[iso].orEmpty().size,
                diaryAndVoiceCount = diaryByDate[iso].orEmpty().size,
                checkInsCount = checkInsByDate[iso].orEmpty().size,
                waterGlasses = habitsByDate[iso]?.waterGlasses ?: 0
            )
        }

        val totalSignals = weekMoods.size +
            weekDiary.size +
            weekExercises.size +
            weekCheckIns.size +
            habitsWithActivity.size

        return WeeklyProgressReportData(
            weekStartIso = startIso,
            weekEndIso = endIso,
            hasSufficientData = totalSignals > 0,
            totalSignals = totalSignals,
            moodEntriesCount = weekMoods.size,
            averageMoodScore = avgMoodScore,
            dominantMood = dominantMood,
            moodDistribution = moodCounts,
            diaryTextCount = textDiaryCount,
            voiceNoteCount = voiceCount,
            exercisesCompletedCount = weekExercises.size,
            checkInsCount = weekCheckIns.size,
            habitDaysLogged = habitsWithActivity.size,
            averageWaterGlasses = avgWater,
            mealsLoggedCount = mealsTotal,
            dailyBreakdown = breakdown
        )
    }

    fun normalizePhoneInput(raw: String): String {
        val trimmed = raw.trim()
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasPlus && digits.isNotEmpty()) "+$digits" else digits
    }

    fun isValidTrustedPhone(raw: String): Boolean {
        val digitsCount = raw.count { it.isDigit() }
        return digitsCount in 3..16 && raw.trim().all { it.isDigit() || it in "+-() " }
    }
}
