package com.humdam.app

import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.ConversationStyle
import com.humdam.app.util.CheckInReplyCategory
import com.humdam.app.util.SmartConversationEngine
import com.humdam.app.util.TimeOfDaySlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartConversationEngineTest {

    @Test
    fun generateReplyCoversAllPeriodsCategoriesAndStyles() {
        for (period in TimeOfDaySlot.entries) {
            for (category in CheckInReplyCategory.entries) {
                for (style in ConversationStyle.entries) {
                    val result = SmartConversationEngine.generateReply(
                        period = period,
                        category = category,
                        style = style,
                        preferredName = "Aliyaan"
                    )
                    assertTrue(
                        "Empty English reply for $period / $category / $style",
                        result.replyEn.isNotBlank()
                    )
                    assertTrue(
                        "Empty Urdu reply for $period / $category / $style",
                        result.replyUr.isNotBlank()
                    )
                    assertTrue(
                        "Expected name substitution in English reply",
                        result.replyEn.contains("Aliyaan")
                    )
                    assertTrue(
                        "Expected name substitution in Urdu reply",
                        result.replyUr.contains("Aliyaan")
                    )
                }
            }
        }
    }

    @Test
    fun formatPromptRotatesAwayFromRecentPromptIds() {
        val firstPrompt = SmartConversationEngine.formatPromptForDisplay(
            period = TimeOfDaySlot.MORNING,
            preferredName = "",
            recentPromptIds = emptySet()
        )
        assertTrue(firstPrompt.promptEn.contains("friend"))
        assertTrue(firstPrompt.promptUr.contains("دوست"))

        val secondPrompt = SmartConversationEngine.formatPromptForDisplay(
            period = TimeOfDaySlot.MORNING,
            preferredName = "",
            recentPromptIds = setOf(firstPrompt.id)
        )
        assertNotEquals(firstPrompt.id, secondPrompt.id)
    }

    @Test
    fun generateReplyAvoidsRecentMessageIdsWhenAlternativeExists() {
        val first = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.MORNING,
            category = CheckInReplyCategory.VERY_GOOD,
            style = ConversationStyle.FRIENDLY,
            preferredName = "Sara",
            recentMessageIds = emptyList()
        )
        val second = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.MORNING,
            category = CheckInReplyCategory.VERY_GOOD,
            style = ConversationStyle.FRIENDLY,
            preferredName = "Sara",
            recentMessageIds = listOf(first.messageId)
        )
        assertNotEquals(first.messageId, second.messageId)
    }

    @Test
    fun continuityAwarenessDetectsRecoveryFromEarlierHardCheckIn() {
        val earlierHard = ConversationHistoryEntity(
            dateIso = "2026-12-01",
            periodKey = TimeOfDaySlot.MORNING.key,
            replyCategory = CheckInReplyCategory.WORRIED.id,
            userChoiceEn = CheckInReplyCategory.WORRIED.labelEn,
            userChoiceUr = CheckInReplyCategory.WORRIED.labelUr,
            humdamReplyEn = "Previous reply",
            humdamReplyUr = "پچھلا جواب"
        )

        val recovery = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.EVENING,
            category = CheckInReplyCategory.VERY_GOOD,
            style = ConversationStyle.CARING,
            preferredName = "Zaid",
            previousCheckIn = earlierHard
        )

        assertTrue(recovery.replyEn.contains("earlier felt heavier"))
        assertTrue(recovery.replyUr.contains("پہلے وقت تھوڑا بھاری تھا"))
    }

    @Test
    fun noteKeywordMatchingHandlesEnglishAndUrduKeywords() {
        val tiredResult = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.AFTERNOON,
            category = CheckInReplyCategory.NOT_GOOD,
            style = ConversationStyle.FRIENDLY,
            preferredName = "Ayesha",
            userNote = "Feeling very tired after physiotherapy"
        )
        assertTrue(tiredResult.replyEn.contains("tiredness"))
        assertTrue(tiredResult.replyUr.contains("تھکن"))

        val painResult = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.NIGHT,
            category = CheckInReplyCategory.NEED_HELP,
            style = ConversationStyle.CALM,
            preferredName = "Bilal",
            userNote = "کمر میں ہلکا سا درد ہے"
        )
        assertTrue(painResult.replyEn.contains("aching"))
        assertTrue(painResult.replyUr.contains("درد"))

        val lonelyResult = SmartConversationEngine.generateReply(
            period = TimeOfDaySlot.EVENING,
            category = CheckInReplyCategory.WANT_TO_TALK,
            style = ConversationStyle.CARING,
            preferredName = "Noor",
            userNote = "Feeling quite lonely tonight"
        )
        assertTrue(lonelyResult.replyEn.contains("alone"))
        assertTrue(lonelyResult.replyUr.contains("تنہائی"))
    }

    @Test
    fun notificationContentAndFollowUpHelperAreConsistent() {
        val (titleUr, bodyUr) = SmartConversationEngine.buildNotificationContent(
            period = TimeOfDaySlot.NIGHT,
            preferredName = "Hamza",
            isUrdu = true,
            recentPromptIds = emptySet()
        )
        assertTrue(titleUr.contains("ہمدم"))
        assertTrue(bodyUr.contains("Hamza"))

        val (followId, labelEn, labelUr) = SmartConversationEngine.followUpForTemplateId("vg_fr_1")
        assertEquals("diary", followId)
        assertFalse(labelEn.isBlank())
        assertFalse(labelUr.isBlank())

        val (unknownId, _, _) = SmartConversationEngine.followUpForTemplateId("non_existent_id")
        assertEquals("none", unknownId)
    }
}
