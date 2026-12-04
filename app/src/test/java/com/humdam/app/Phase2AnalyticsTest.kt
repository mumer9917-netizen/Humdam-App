package com.humdam.app

import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.DailyHabitEntity
import com.humdam.app.data.DiaryEntryEntity
import com.humdam.app.data.ExerciseItem
import com.humdam.app.data.ExerciseLogEntity
import com.humdam.app.data.MoodEntryEntity
import com.humdam.app.data.TimelineEventEntity
import com.humdam.app.util.Phase2Analytics
import com.humdam.app.util.Phase2MoodOption
import com.humdam.app.util.TimelineSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase2AnalyticsTest {

    private val testZone = ZoneId.of("UTC")

    @Test
    fun computeMoodTrends_calculatesWeeklyCountsAndAverageAccurately() {
        val today = LocalDate.of(2026, 12, 3)
        val entries = listOf(
            MoodEntryEntity(id = 1, dateIso = "2026-12-03", moodKey = "happy", note = "Good morning"),
            MoodEntryEntity(id = 2, dateIso = "2026-12-02", moodKey = "calm"),
            MoodEntryEntity(id = 3, dateIso = "2026-12-01", moodKey = "happy"),
            MoodEntryEntity(id = 4, dateIso = "2026-11-20", moodKey = "sad") // outside 7-day window
        )

        val summary = Phase2Analytics.computeMoodTrends(entries, referenceDate = today, daysBack = 7)

        assertEquals(3, summary.totalEntries)
        assertEquals(Phase2MoodOption.HAPPY, summary.dominantMood)
        assertEquals(7, summary.dailySeries.size)
        // Average of (5 + 4 + 5) / 3 = 4.6667f
        assertTrue(summary.averageScore > 4.6f && summary.averageScore < 4.7f)
        assertEquals(2, summary.countsByMood[Phase2MoodOption.HAPPY])
        assertEquals(1, summary.countsByMood[Phase2MoodOption.CALM])
    }

    @Test
    fun buildDailyTimeline_mergesExistingModulesChronologicallyWithoutDuplicates() {
        val dateIso = "2026-12-03"
        val morningTs = Phase2Analytics.combineDateAndTimeEpoch(dateIso, 8, 30, testZone)
        val noonTs = Phase2Analytics.combineDateAndTimeEpoch(dateIso, 12, 15, testZone)
        val afternoonTs = Phase2Analytics.combineDateAndTimeEpoch(dateIso, 15, 45, testZone)
        val eveningTs = Phase2Analytics.combineDateAndTimeEpoch(dateIso, 19, 10, testZone)

        val exercises = mapOf(
            7 to ExerciseItem(
                id = 7,
                disability_type = "wheelchair",
                disability_title_ur = "وہیل چیئر",
                time_of_day = "morning",
                title_ur = "کندھوں کا آرام",
                title_en = "Seated Shoulder Roll",
                duration_seconds = 90,
                steps_ur = listOf("آہستہ گھمائیں"),
                steps_en = listOf("Roll slowly"),
                accessibility_cue_ur = "",
                safety_note_ur = ""
            )
        )

        val items = Phase2Analytics.buildDailyTimeline(
            dateIso = dateIso,
            diaryEntries = listOf(
                DiaryEntryEntity(id = 10, title = "Voice Reflection", content = "Peaceful tea", voiceFilePath = "/tmp/a.m4a", durationSec = 14, createdAt = eveningTs),
                DiaryEntryEntity(id = 11, title = "Yesterday Note", content = "Should not appear", createdAt = morningTs - 86_400_000L)
            ),
            moodEntries = listOf(
                MoodEntryEntity(id = 1, dateIso = dateIso, timestamp = morningTs, moodKey = "calm", note = "Rested")
            ),
            exerciseLogs = listOf(
                ExerciseLogEntity(id = 3, exerciseId = 7, disabilityType = "wheelchair", completedAt = noonTs, dateIso = dateIso)
            ),
            conversationHistory = listOf(
                ConversationHistoryEntity(id = 4, dateIso = dateIso, timestamp = afternoonTs, periodKey = "afternoon", replyCategory = "okay", userChoiceEn = "Doing Okay", userChoiceUr = "ٹھیک ہوں", humdamReplyEn = "Glad to hear", humdamReplyUr = "خوشی ہوئی")
            ),
            customEvents = listOf(
                TimelineEventEntity(id = 9, dateIso = dateIso, timestamp = afternoonTs + 60_000L, title = "Family Call", description = "Caught up warmly", category = "important")
            ),
            exercisesById = exercises,
            zoneId = testZone
        )

        assertEquals(5, items.size)
        assertEquals(TimelineSourceType.MOOD, items[0].sourceType)
        assertEquals(TimelineSourceType.EXERCISE, items[1].sourceType)
        assertEquals(TimelineSourceType.CHECK_IN, items[2].sourceType)
        assertEquals(TimelineSourceType.IMPORTANT_EVENT, items[3].sourceType)
        assertEquals(TimelineSourceType.VOICE_NOTE, items[4].sourceType)
        assertEquals("Seated Shoulder Roll", items[1].titleEn)
    }

    @Test
    fun computeWeeklyReport_returnsEmptyStateWhenNoDataAndRealMetricsWhenPresent() {
        val weekStart = LocalDate.of(2026, 11, 30) // Monday
        val emptyReport = Phase2Analytics.computeWeeklyReport(
            weekStart = weekStart,
            diaryEntries = emptyList(),
            moodEntries = emptyList(),
            exerciseLogs = emptyList(),
            dailyHabits = emptyList(),
            conversationHistory = emptyList(),
            zoneId = testZone
        )

        assertFalse(emptyReport.hasSufficientData)
        assertEquals(0, emptyReport.totalSignals)
        assertNull(emptyReport.dominantMood)
        assertEquals(7, emptyReport.dailyBreakdown.size)

        val wedTs = Phase2Analytics.combineDateAndTimeEpoch("2026-12-02", 10, 0, testZone)
        val realReport = Phase2Analytics.computeWeeklyReport(
            weekStart = weekStart,
            diaryEntries = listOf(
                DiaryEntryEntity(id = 1, title = "Written", content = "Notes", createdAt = wedTs),
                DiaryEntryEntity(id = 2, title = "Voice", content = "", voiceFilePath = "/tmp/v.m4a", durationSec = 20, createdAt = wedTs)
            ),
            moodEntries = listOf(
                MoodEntryEntity(id = 1, dateIso = "2026-12-02", timestamp = wedTs, moodKey = "stressed"),
                MoodEntryEntity(id = 2, dateIso = "2026-12-03", timestamp = wedTs + 86_400_000L, moodKey = "calm")
            ),
            exerciseLogs = listOf(
                ExerciseLogEntity(id = 1, exerciseId = 2, disabilityType = "physical", completedAt = wedTs, dateIso = "2026-12-02")
            ),
            dailyHabits = listOf(
                DailyHabitEntity(dateIso = "2026-12-02", waterGlasses = 6, breakfastDone = true, lunchDone = true)
            ),
            conversationHistory = listOf(
                ConversationHistoryEntity(id = 1, dateIso = "2026-12-02", timestamp = wedTs, periodKey = "morning", replyCategory = "very_good", userChoiceEn = "Very Good", userChoiceUr = "بہت اچھا", humdamReplyEn = "Great", humdamReplyUr = "بہترین")
            ),
            zoneId = testZone
        )

        assertTrue(realReport.hasSufficientData)
        assertEquals(1, realReport.diaryTextCount)
        assertEquals(1, realReport.voiceNoteCount)
        assertEquals(1, realReport.exercisesCompletedCount)
        assertEquals(1, realReport.checkInsCount)
        assertEquals(2, realReport.moodEntriesCount)
        assertEquals(6.0f, realReport.averageWaterGlasses, 0.01f)
        assertEquals(2, realReport.mealsLoggedCount)
    }

    @Test
    fun trustedContactValidation_acceptsValidNumbersAndRejectsInvalidOnes() {
        assertTrue(Phase2Analytics.isValidTrustedPhone("03001234567"))
        assertTrue(Phase2Analytics.isValidTrustedPhone("+92 300 1234567"))
        assertTrue(Phase2Analytics.isValidTrustedPhone("1122"))
        assertFalse(Phase2Analytics.isValidTrustedPhone("12"))
        assertFalse(Phase2Analytics.isValidTrustedPhone("abc12345"))
        assertEquals("+923001234567", Phase2Analytics.normalizePhoneInput(" +92 300-1234567 "))
    }

    @Test
    fun moodTrends_returnsNeutralFallbackForEmptyWindowAndIncludesMonthEntries() {
        val today = LocalDate.of(2026, 12, 3)
        val emptySummary = Phase2Analytics.computeMoodTrends(
            entries = emptyList(),
            referenceDate = today,
            daysBack = 30
        )
        assertEquals(0, emptySummary.totalEntries)
        assertNull(emptySummary.dominantMood)
        assertEquals(0f, emptySummary.averageScore, 0.001f)
        assertEquals(30, emptySummary.dailySeries.size)

        val entries = listOf(
            MoodEntryEntity(id = 1, dateIso = "2026-11-10", moodKey = "tired"),
            MoodEntryEntity(id = 2, dateIso = "2026-12-03", moodKey = "normal")
        )
        val thirtyDaySummary = Phase2Analytics.computeMoodTrends(
            entries = entries,
            referenceDate = today,
            daysBack = 30
        )
        assertEquals(2, thirtyDaySummary.totalEntries)
        assertEquals(2.5f, thirtyDaySummary.averageScore, 0.01f)
    }

    @Test
    fun availableWeekStarts_andCombineDateAndTime_stayConsistentAcrossWeeks() {
        val ref = LocalDate.of(2026, 12, 3) // Thursday
        val weeks = Phase2Analytics.availableWeekStarts(ref, weeksCount = 4)
        assertEquals(4, weeks.size)
        assertEquals(LocalDate.of(2026, 11, 30), weeks[0]) // Monday of ref week
        assertEquals(LocalDate.of(2026, 11, 23), weeks[1])

        val epoch = Phase2Analytics.combineDateAndTimeEpoch("2026-12-03", 14, 5, testZone)
        val nextEpoch = Phase2Analytics.combineDateAndTimeEpoch("2026-12-03", 14, 15, testZone)
        assertEquals(600_000L, nextEpoch - epoch)
    }
}
