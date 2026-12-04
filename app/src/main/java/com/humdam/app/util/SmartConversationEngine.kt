package com.humdam.app.util

import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.ConversationStyle
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

enum class CheckInReplyCategory(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val mappedMoodId: String,
    val allowsOptionalNote: Boolean = false
) {
    VERY_GOOD(
        id = "very_good",
        labelEn = "Very Good",
        labelUr = "بہت اچھا",
        mappedMoodId = "hopeful"
    ),
    OKAY(
        id = "okay",
        labelEn = "I'm Okay",
        labelUr = "ٹھیک ہوں",
        mappedMoodId = "calm"
    ),
    NOT_GOOD(
        id = "not_good",
        labelEn = "Not Feeling Good Today",
        labelUr = "آج اچھا محسوس نہیں کر رہا",
        mappedMoodId = "tired"
    ),
    WORRIED(
        id = "worried",
        labelEn = "Feeling Worried / Anxious",
        labelUr = "پریشان ہوں",
        mappedMoodId = "heavy",
        allowsOptionalNote = true
    ),
    WANT_TO_TALK(
        id = "want_to_talk",
        labelEn = "Want to Talk",
        labelUr = "بات کرنا چاہتا ہوں",
        mappedMoodId = "calm",
        allowsOptionalNote = true
    ),
    NEED_HELP(
        id = "need_help",
        labelEn = "Need Help / Support",
        labelUr = "مدد چاہیے",
        mappedMoodId = "heavy",
        allowsOptionalNote = true
    );

    companion object {
        fun fromId(id: String?): CheckInReplyCategory =
            entries.firstOrNull { it.id == id } ?: OKAY
    }
}

data class CheckInPromptVariant(
    val id: String,
    val period: TimeOfDaySlot,
    val titleEn: String,
    val titleUr: String,
    val promptEn: String,
    val promptUr: String
)

data class SmartConversationResult(
    val messageId: String,
    val replyEn: String,
    val replyUr: String,
    val followUpSuggestionId: String, // "none", "exercise", "diary", "voice", "water"
    val followUpLabelEn: String,
    val followUpLabelUr: String
)

private data class ReplyTemplate(
    val id: String,
    val style: ConversationStyle,
    val category: CheckInReplyCategory,
    val en: String,
    val ur: String,
    val suggestionId: String = "none",
    val suggestionEn: String = "",
    val suggestionUr: String = ""
)

object QuietHoursHelper {

    fun parseHHmm(raw: String?, fallbackHour: Int, fallbackMinute: Int): LocalTime {
        val clean = raw?.trim().orEmpty()
        val parts = clean.split(":")
        if (parts.size == 2) {
            val h = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            if (h != null && m != null && h in 0..23 && m in 0..59) {
                return LocalTime.of(h, m)
            }
        }
        return LocalTime.of(fallbackHour.coerceIn(0, 23), fallbackMinute.coerceIn(0, 59))
    }

    fun formatHHmm12h(raw: String?, fallbackHour: Int, fallbackMinute: Int, isUrdu: Boolean): String {
        val time = parseHHmm(raw, fallbackHour, fallbackMinute)
        val hour24 = time.hour
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = String.format(Locale.ENGLISH, "%02d", time.minute)
        return if (isUrdu) {
            val suffix = when {
                hour24 < 12 -> "صبح"
                hour24 < 17 -> "دوپہر"
                hour24 < 20 -> "شام"
                else -> "رات"
            }
            "$hour12:$minStr $suffix"
        } else {
            val amPm = if (hour24 < 12) "AM" else "PM"
            String.format(Locale.ENGLISH, "%02d:%02d %s", hour12, time.minute, amPm)
        }
    }

    fun isTimeWithinQuietHours(
        now: LocalTime,
        startHHmm: String,
        endHHmm: String,
        enabled: Boolean
    ): Boolean {
        if (!enabled) return false
        val start = parseHHmm(startHHmm, 22, 30)
        val end = parseHHmm(endHHmm, 7, 0)
        if (start == end) return false
        return if (start.isBefore(end)) {
            !now.isBefore(start) && now.isBefore(end)
        } else {
            // Spans midnight (e.g., 22:30 -> 07:00)
            !now.isBefore(start) || now.isBefore(end)
        }
    }

    fun nextScheduledOccurrence(
        now: LocalDateTime,
        targetTimeHHmm: String,
        fallbackHour: Int,
        fallbackMinute: Int,
        quietEnabled: Boolean,
        quietStart: String,
        quietEnd: String
    ): LocalDateTime {
        val targetTime = parseHHmm(targetTimeHHmm, fallbackHour, fallbackMinute)
        var candidate = now.toLocalDate().atTime(targetTime)
        if (!candidate.isAfter(now.plusSeconds(20))) {
            candidate = candidate.plusDays(1)
        }
        if (isTimeWithinQuietHours(candidate.toLocalTime(), quietStart, quietEnd, quietEnabled)) {
            val end = parseHHmm(quietEnd, 7, 0)
            var adjusted = candidate.toLocalDate().atTime(end).plusMinutes(5)
            if (!adjusted.isAfter(now)) {
                adjusted = adjusted.plusDays(1)
            }
            return adjusted
        }
        return candidate
    }

    fun minutesUntilNextOccurrence(
        now: LocalDateTime,
        targetTimeHHmm: String,
        fallbackHour: Int,
        fallbackMinute: Int,
        quietEnabled: Boolean,
        quietStart: String,
        quietEnd: String
    ): Long {
        val next = nextScheduledOccurrence(
            now = now,
            targetTimeHHmm = targetTimeHHmm,
            fallbackHour = fallbackHour,
            fallbackMinute = fallbackMinute,
            quietEnabled = quietEnabled,
            quietStart = quietStart,
            quietEnd = quietEnd
        )
        return Duration.between(now, next).toMinutes().coerceAtLeast(1L)
    }
}

object SmartConversationEngine {

    private val PROMPT_VARIANTS = listOf(
        // Morning
        CheckInPromptVariant(
            id = "pm_m1",
            period = TimeOfDaySlot.MORNING,
            titleEn = "Morning Check-In",
            titleUr = "صبح کا حال احوال",
            promptEn = "Assalam-o-Alaikum {name}! How is your morning feeling as the day begins?",
            promptUr = "السلام علیکم {name}! نئی صبح کا آغاز آپ کے لیے کیسا محسوس ہو رہا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_m2",
            period = TimeOfDaySlot.MORNING,
            titleEn = "Gentle Morning Greeting",
            titleUr = "صبح کی پیاری بات",
            promptEn = "Good morning, {name}. Before any rush starts, how is your heart and energy today?",
            promptUr = "صبح بخیر {name}۔ دن کی مصروفیات سے پہلے، آج آپ کا دل اور طبیعت کیسی ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_m3",
            period = TimeOfDaySlot.MORNING,
            titleEn = "Fresh Start Check-In",
            titleUr = "نئے دن کی دستک",
            promptEn = "A quiet hello for your morning, {name}—take a sip of water and tell me how you woke up.",
            promptUr = "{name}، صبح کا پُرسکون سلام! ایک گھونٹ پانی پی لیں اور بتائیں آج صبح کیسا لگ رہا ہے؟"
        ),
        // Afternoon
        CheckInPromptVariant(
            id = "pm_a1",
            period = TimeOfDaySlot.AFTERNOON,
            titleEn = "Afternoon Check-In",
            titleUr = "دوپہر کی خبر گیری",
            promptEn = "Checking in gently this afternoon, {name}—how is the middle of your day treating you?",
            promptUr = "دوپہر بخیر {name}—آج دن کا یہ درمیانی حصہ آپ کے ساتھ کیسا گزر رہا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_a2",
            period = TimeOfDaySlot.AFTERNOON,
            titleEn = "Midday Pause",
            titleUr = "دوپہر کا مختصر وقفہ",
            promptEn = "Pause for ten calm seconds, {name}. Are your shoulders relaxed, and how do you feel right now?",
            promptUr = "{name}، ذرا دس سیکنڈ کے لیے سانس سیدھی کریں—ابھی آپ کی طبیعت کیسی ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_a3",
            period = TimeOfDaySlot.AFTERNOON,
            titleEn = "Midday Companion Note",
            titleUr = "دوپہر کا ساتھ",
            promptEn = "Your friend Humdam is right here, {name}. How is your comfort and energy this afternoon?",
            promptUr = "آپ کا دوست ہمدم یہیں ہے، {name}۔ دوپہر کے اس وقت آپ خود کو کیسا محسوس کر رہے ہیں؟"
        ),
        // Evening
        CheckInPromptVariant(
            id = "pm_e1",
            period = TimeOfDaySlot.EVENING,
            titleEn = "Evening Check-In",
            titleUr = "شام کا سکون",
            promptEn = "As daylight softens this evening, {name}, how are you feeling inside?",
            promptUr = "شام کے اس دھیمے وقت میں، {name}، ابھی آپ کا دل اور ذہن کیسا محسوس کر رہا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_e2",
            period = TimeOfDaySlot.EVENING,
            titleEn = "Unwind Together",
            titleUr = "شام کی ہلکی بات چیت",
            promptEn = "Good evening, {name}. You carried today step by step—how does your mind feel now?",
            promptUr = "شام بخیر {name}۔ آپ نے آج کا دن اپنے حوصلے سے نبھایا—اب اس وقت کیسا لگ رہا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_e3",
            period = TimeOfDaySlot.EVENING,
            titleEn = "Evening Reflection Check",
            titleUr = "شام کا پیارا حال",
            promptEn = "Stopping by before dinner settles in, {name}. Would you like a quiet chat or just a check-in?",
            promptUr = "شام کا سلام {name}۔ بس یہ پوچھنا تھا کہ ابھی آپ کی طبیعت کیسی ہے؟"
        ),
        // Night
        CheckInPromptVariant(
            id = "pm_n1",
            period = TimeOfDaySlot.NIGHT,
            titleEn = "Night Check-In",
            titleUr = "رات کا آرام دہ سلام",
            promptEn = "The day is winding down, {name}. How is your heart before you rest tonight?",
            promptUr = "رات کا پُرسکون وقت آ گیا ہے، {name}۔ سونے سے پہلے آج کا دل کیسا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_n2",
            period = TimeOfDaySlot.NIGHT,
            titleEn = "Quiet Night Greeting",
            titleUr = "شب بخیر کی بات",
            promptEn = "Good night ahead, {name}. You did enough today—how do you feel as night settles?",
            promptUr = "شب بخیر {name}۔ آج آپ نے جتنا کیا وہ کافی ہے—اب رات کے وقت کیسا محسوس ہو رہا ہے؟"
        ),
        CheckInPromptVariant(
            id = "pm_n3",
            period = TimeOfDaySlot.NIGHT,
            titleEn = "Bedtime Peace Check",
            titleUr = "آرام سے پہلے حال احوال",
            promptEn = "Before closing your eyes for rest, {name}, want to share one honest feeling with me?",
            promptUr = "آرام کرنے سے پہلے، {name}، آج کے دن کا ایک سچا احساس ہمدم کے ساتھ بانٹنا چاہیں گے؟"
        )
    )

    private val REPLY_TEMPLATES = listOf(
        // VERY GOOD
        ReplyTemplate("vg_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.VERY_GOOD,
            "Hearing that makes me genuinely smile, {name}! Hold onto this bright energy and celebrate even the tiniest good moment today.",
            "یہ سن کر دل بہت خوش ہوا، {name}! اس خوشگوار احساس کو سنبھال کر رکھیں اور آج کے چھوٹے لمحوں کا مزہ لیں۔",
            "diary", "Save a happy line", "خوشی کی بات لکھیں"),
        ReplyTemplate("vg_fr_2", ConversationStyle.FRIENDLY, CheckInReplyCategory.VERY_GOOD,
            "That is wonderful news, {name}! May this light, cheerful rhythm stay with you through the rest of your {periodEn}.",
            "ماشاءاللہ، بہت عمدہ بات ہے {name}! دعا ہے یہ ہلکا پھلکا اور پیارا احساس باقی {periodUr} میں بھی برقرار رہے۔"),
        ReplyTemplate("vg_ca_1", ConversationStyle.CARING, CheckInReplyCategory.VERY_GOOD,
            "I am so glad you are feeling well, {name}. Remember to still take gentle water breaks so your comfort stays steady.",
            "یہ جان کر دل کو بہت تسلی ملی، {name}۔ اپنی اس اچھی حالت میں بھی تھوڑا پانی اور آرام ساتھ رکھیے گا۔",
            "water", "Log Water Sip", "پانی کا گلاس درج کریں"),
        ReplyTemplate("vg_ca_2", ConversationStyle.CARING, CheckInReplyCategory.VERY_GOOD,
            "Warmest wishes to you, {name}. On days that feel light like this, your quiet gratitude becomes a gift for tomorrow.",
            "بہت پیاری خبر ہے، {name}۔ ایسے ہلکے پھلکے اور اچھے لمحوں کی خوشبو آنے والے کل کو بھی سنوار دیتی ہے۔"),
        ReplyTemplate("vg_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.VERY_GOOD,
            "That steady spirit suits you, {name}! Let this good momentum carry one gentle goal or stretch today.",
            "یہ مضبوط اور خوشگوار جذبہ آپ پر خوب جچتا ہے، {name}! آج اسی اعتماد کے ساتھ ایک چھوٹی سی مشق یا قدم ضرور آزمائیں۔",
            "exercise", "Try a Gentle Routine", "ہلکی مشق کریں"),
        ReplyTemplate("vg_mo_2", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.VERY_GOOD,
            "Shine softly and steadily, {name}. Moments like this prove how resilient your spirit truly is.",
            "بہت خوب، {name}۔ آپ کا یہ اچھا موڈ بتاتا ہے کہ آپ کے اندر کتنی ہمت اور تازگی موجود ہے۔"),
        ReplyTemplate("vg_cm_1", ConversationStyle.CALM, CheckInReplyCategory.VERY_GOOD,
            "What a peaceful blessing, {name}. Breathe slowly, savor this ease without hurrying, and let the {periodEn} unfold softly.",
            "کتنی پُرسکون نعمت ہے، {name}۔ بغیر کسی جلدی کے ایک آرام دہ سانس لیں اور اس راحت کو محسوس کریں۔"),
        ReplyTemplate("vg_cm_2", ConversationStyle.CALM, CheckInReplyCategory.VERY_GOOD,
            "Quiet joy is the finest kind, {name}. Keep your pace unhurried and thank your heart for carrying you well.",
            "خاموش مسرت سب سے پیاری ہوتی ہے، {name}۔ آج بھی رفتار نرم رکھیں اور خود پر مہربان رہیں۔"),

        // OKAY
        ReplyTemplate("ok_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.OKAY,
            "Okay is completely honest and welcome, {name}! Even steady, ordinary days count as real progress.",
            "ٹھیک ہونا بھی ایک سچی اور اچھی بات ہے، {name}! عام اور متوازن دن بھی زندگی کا خوبصورت حصہ ہوتے ہیں۔"),
        ReplyTemplate("ok_fr_2", ConversationStyle.FRIENDLY, CheckInReplyCategory.OKAY,
            "Thanks for checking in, {name}. Want a fresh glass of water or a quick light stretch to freshen up your {periodEn}?",
            "بتانے کا شکریہ، {name}۔ اگر چاہیں تو ایک گلاس تازہ پانی پی لیں یا دو منٹ کندھوں کو ہلکا سا آرام دیں۔",
            "exercise", "2-Min Refresh", "2 منٹ کی تازگی"),
        ReplyTemplate("ok_ca_1", ConversationStyle.CARING, CheckInReplyCategory.OKAY,
            "I hear you, {name}. You do not have to feel sparkling every hour—steady and gentle is more than enough.",
            "میں سمجھتا ہوں، {name}۔ ہر وقت غیر معمولی محسوس کرنا ضروری نہیں—آپ کا متوازن اور پُرسکون رہنا ہی کافی ہے۔"),
        ReplyTemplate("ok_ca_2", ConversationStyle.CARING, CheckInReplyCategory.OKAY,
            "I am right beside you on ordinary hours too, {name}. Be kind to your body and take things one step at a time.",
            "عام اور خاموش گھڑیوں میں بھی ہمدم آپ کے ساتھ ہے، {name}۔ اپنے جسم پر نرمی رکھیں اور آرام سے چلیں۔"),
        ReplyTemplate("ok_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.OKAY,
            "Steady footing is how strong journeys happen, {name}. One small win today can gently lift your spirits.",
            "متوازن قدم ہی آگے کا راستہ بناتے ہیں، {name}۔ آج کی ایک چھوٹی سی کامیابی آپ کے دن میں نیا رنگ بھر سکتی ہے۔"),
        ReplyTemplate("ok_mo_2", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.OKAY,
            "Showing up honestly matters, {name}. Stay consistent in small comforts—water, breath, and kindness to yourself.",
            "سچائی سے حال بیان کرنا بھی ہمت ہے، {name}۔ چھوٹی چھوٹی اچھی عادتیں—پانی، گہرا سانس اور خود سے نرمی—ساتھ رکھیں۔"),
        ReplyTemplate("ok_cm_1", ConversationStyle.CALM, CheckInReplyCategory.OKAY,
            "Quietly steady is a peaceful place to rest, {name}. Unclench your jaw, drop your shoulders, and just breathe.",
            "یہ پُرسکون ٹھہراؤ بھی اچھی جگہ ہے، {name}۔ کندھوں کو ڈھیلا چھوڑیں اور ایک لمبا، نرم سانس لیں۔"),
        ReplyTemplate("ok_cm_2", ConversationStyle.CALM, CheckInReplyCategory.OKAY,
            "No pressure this {periodEn}, {name}. Move slowly, keep silence cozy, and take whatever comfort you need.",
            "اس {periodUr} میں خود پر کوئی بوجھ نہ ڈالیں، {name}۔ دھیمے چلیں اور سکون کو ترجیح دیں۔"),

        // NOT FEELING GOOD TODAY
        ReplyTemplate("ng_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.NOT_GOOD,
            "I am sorry today feels rough, {name}. On heavy hours like this, zero expectations—just rest and sip a little water.",
            "یہ سن کر افسوس ہوا کہ آج طبیعت اچھی نہیں لگ رہی، {name}۔ ایسے دن میں خود سے کوئی سخت امید نہ رکھیں—بس آرام کریں۔",
            "water", "Gentle Hydration", "پانی کا وقفہ"),
        ReplyTemplate("ng_fr_2", ConversationStyle.FRIENDLY, CheckInReplyCategory.NOT_GOOD,
            "Thank you for telling me honestly, {name}. Bad days happen to everyone, and you do not have to pretend otherwise here.",
            "سچ بتانے کا شکریہ، {name}۔ مشکل دن سب پر آتے ہیں، اور یہاں آپ کو خوش دکھائی دینے کا کوئی تکلف نہیں کرنا۔"),
        ReplyTemplate("ng_ca_1", ConversationStyle.CARING, CheckInReplyCategory.NOT_GOOD,
            "Oh {name}, please wrap yourself in comfort right now. Let your body rest slowly; your only task right now is to be gentle with yourself.",
            "پیارے {name}، ابھی خود کو پورا آرام دیں۔ اس وقت آپ کی واحد ذمہ داری صرف اپنی راحت اور نرمی کا خیال رکھنا ہے۔"),
        ReplyTemplate("ng_ca_2", ConversationStyle.CARING, CheckInReplyCategory.NOT_GOOD,
            "I am sitting quietly with you, {name}. If words feel tiring today, you can stay silent or leave a short voice note whenever ready.",
            "ہمدم خاموشی سے آپ کے پاس بیٹھا ہے، {name}۔ اگر لکھنے کی ہمت نہ ہو تو بس آرام کریں یا جب دل چاہے مختصر آواز محفوظ کر لیں۔",
            "voice", "Leave a Voice Note", "آواز محفوظ کریں"),
        ReplyTemplate("ng_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.NOT_GOOD,
            "Even low-battery days eventually pass, {name}. Surviving a tiring hour with patience is a quiet victory on its own.",
            "کمزوری اور تھکن کے یہ لمحے بھی گزر جائیں گے، {name}۔ مشکل گھڑی کو صبر سے کاٹ لینا بھی اپنے آپ میں ایک بڑی جیت ہے۔"),
        ReplyTemplate("ng_mo_2", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.NOT_GOOD,
            "You do not need to conquer the whole week today, {name}—only this next peaceful ten minutes.",
            "آپ کو آج پورا ہفتہ جیتنے کی ضرورت نہیں، {name}—بس اگلے دس منٹ پُرسکون انداز میں گزار لیں۔"),
        ReplyTemplate("ng_cm_1", ConversationStyle.CALM, CheckInReplyCategory.NOT_GOOD,
            "Close your eyes for a few slow breaths, {name}. Imagine setting down anything heavy beside your chair for a little while.",
            "چند لمحوں کے لیے آنکھیں بند کر کے آہستہ سانس لیں، {name}۔ تصور کریں کہ ہر بوجھ تھوڑی دیر کے لیے نیچے رکھ دیا ہے۔",
            "exercise", "Calm Breathing", "پرسکون سانس کی مشق"),
        ReplyTemplate("ng_cm_2", ConversationStyle.CALM, CheckInReplyCategory.NOT_GOOD,
            "Soften the pace right down, {name}. Quiet warmth, gentle breath, and unhurried rest are all you need right now.",
            "رفتار بالکل دھیمی کر لیں، {name}۔ اس وقت آپ کو صرف ہلکی گرمائش، نرم سانس اور بے فکر آرام کی ضرورت ہے۔"),

        // WORRIED / ANXIOUS
        ReplyTemplate("wr_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.WORRIED,
            "Worry feels loud in our heads, {name}, especially when we carry it alone. Want to write what is bothering you in your offline diary?",
            "پریشانی اکیلے بیٹھ کر اور زیادہ بڑی لگتی ہے، {name}۔ کیا آپ دل کی بات آف لائن ڈائری میں اتارنا چاہیں گے؟",
            "diary", "Open Private Diary", "ذاتی ڈائری کھولیں"),
        ReplyTemplate("wr_fr_2", ConversationStyle.FRIENDLY, CheckInReplyCategory.WORRIED,
            "Hey {name}, pause right with me for one breath. We only have to figure out this single moment—not every worry at once.",
            "ارے {name}، ذرا میرے ساتھ ایک گہرا سانس لیں۔ ہمیں ابھی تمام فکریں ایک ساتھ حل نہیں کرنی، بس اسی لمحے کو سنبھالنا ہے۔"),
        ReplyTemplate("wr_ca_1", ConversationStyle.CARING, CheckInReplyCategory.WORRIED,
            "I wish I could lift that weight right off your chest, {name}. You are safe right here; take three slow breaths and let your shoulders drop.",
            "کاش آپ کے دل کا یہ بوجھ فوراً ہلکا ہو جائے، {name}۔ آپ محفوظ ہیں؛ تین آہستہ سانسیں لیں اور کندھوں کو نیچے چھوڑ دیں۔",
            "exercise", "Slow Breathing Relief", "سانس کا سکون"),
        ReplyTemplate("wr_ca_2", ConversationStyle.CARING, CheckInReplyCategory.WORRIED,
            "Anxiety makes tomorrow look scary, {name}, but right now in this quiet room you only need warmth, water, and a gentle pause.",
            "گھبراہٹ آنے والے وقت کو مشکل دکھاتی ہے، {name}، مگر ابھی اس لمحے میں آپ کو صرف پانی، سکون اور نرمی کی ضرورت ہے۔"),
        ReplyTemplate("wr_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.WORRIED,
            "You have weathered worried nights and hard mornings before, {name}, and you are still here. Step by step, calm returns.",
            "آپ پہلے بھی مشکل اور پریشان لمحوں سے گزر کر یہاں تک آئے ہیں، {name}۔ آہستہ آہستہ اطمینان ضرور لوٹ آئے گا۔"),
        ReplyTemplate("wr_mo_2", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.WORRIED,
            "Name just one tiny thing inside your control right now, {name}—even a glass of water—and release the rest for an hour.",
            "ابھی صرف ایک چھوٹی سی چیز پر توجہ دیں جو آپ کے بس میں ہے، {name}—چاہے وہ پانی پینا ہی ہو—اور باقی فکر ایک گھنٹے کے لیے چھوڑ دیں۔"),
        ReplyTemplate("wr_cm_1", ConversationStyle.CALM, CheckInReplyCategory.WORRIED,
            "Inhale gently for four counts, hold softly, and exhale slowly for six, {name}. Let the breath quiet the storm inside.",
            "چار گن کر آہستہ سانس اندر لیں، ہلکا سا روکیں، اور چھ گن کر باہر نکالیں، {name}۔ سانس کے ساتھ ذہن کا شور تھمے گا۔",
            "exercise", "Breathing Exercise", "سانس کی مشق شروع کریں"),
        ReplyTemplate("wr_cm_2", ConversationStyle.CALM, CheckInReplyCategory.WORRIED,
            "Feel the support beneath your back or chair, {name}. Notice three calm objects near you and let your pulse settle slowly.",
            "اپنے نیچے کرسی یا بستر کے سہارے کو محسوس کریں، {name}۔ اپنے آس پاس تین پُرسکون چیزیں دیکھیں اور دل کو ٹھہرنے دیں۔"),

        // WANT TO TALK
        ReplyTemplate("tk_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.WANT_TO_TALK,
            "I am all ears, {name}! Write whatever is on your heart below or pour it into your private offline diary—nobody else ever sees it.",
            "میں پوری توجہ سے سن رہا ہوں، {name}! جو دل میں ہے نیچے لکھیں یا اپنی خفیہ آف لائن ڈائری میں محفوظ کریں—یہ صرف آپ کے پاس رہے گا۔",
            "diary", "Write in Diary", "ڈائری میں لکھیں"),
        ReplyTemplate("tk_fr_2", ConversationStyle.FRIENDLY, CheckInReplyCategory.WANT_TO_TALK,
            "Pull up a chair, {name}—I have all the time in the world for you. Saying things out loud or writing them clears half the fog.",
            "آرام سے بیٹھ جائیں، {name}—ہمدم کے پاس آپ کے لیے پورا وقت ہے۔ دل کی بات کہہ دینے یا لکھ دینے سے آدھا بوجھ اتر جاتا ہے۔"),
        ReplyTemplate("tk_ca_1", ConversationStyle.CARING, CheckInReplyCategory.WANT_TO_TALK,
            "You never have to hold everything silently inside, {name}. Share a few words here, or record your voice gently in your diary.",
            "آپ کو ہر بات دل میں دبا کر رکھنے کی ضرورت نہیں، {name}۔ چاہیں تو یہاں چند الفاظ لکھیں یا اپنی آواز میں بات محفوظ کر لیں۔",
            "voice", "Record Voice Note", "آواز میں بات ریکارڈ کریں"),
        ReplyTemplate("tk_ca_2", ConversationStyle.CARING, CheckInReplyCategory.WANT_TO_TALK,
            "Sometimes we do not need advice—we just need a safe place to express how we feel, {name}. Speak freely at your own pace.",
            "کبھی ہمیں مشورے کی نہیں، بس دل ہلکا کرنے کی ایک محفوظ جگہ کی ضرورت ہوتی ہے، {name}۔ اپنے انداز میں جو چاہیں بیان کریں۔"),
        ReplyTemplate("tk_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.WANT_TO_TALK,
            "Putting thoughts into honest words takes real clarity, {name}. Write it down gently so your mind does not have to carry it all night.",
            "احساسات کو الفاظ میں ڈھالنا بھی خود اعتمادی ہے، {name}۔ بات لکھ لیں تاکہ ذہن کو سارا بوجھ اکیلے نہ اٹھانا پڑے۔"),
        ReplyTemplate("tk_cm_1", ConversationStyle.CALM, CheckInReplyCategory.WANT_TO_TALK,
            "Take an unhurried breath, {name}, and speak or write slowly—there is no rush and no judgment anywhere here.",
            "بغیر کسی جلدی کے سانس لیں، {name}، اور آہستہ آہستہ جو کہنا چاہتے ہیں لکھیں یا ڈائری میں اتار دیں۔"),

        // NEED HELP / SUPPORT
        ReplyTemplate("hp_fr_1", ConversationStyle.FRIENDLY, CheckInReplyCategory.NEED_HELP,
            "You reached out instead of staying stuck alone—that really matters, {name}. Let us try a calming breath first, or talk to someone you trust nearby.",
            "آپ نے اکیلے رہنے کے بجائے بات کی، یہ بہت اچھا قدم ہے، {name}۔ پہلے آرام سے سانس لیں، اور اگر ضرورت ہو تو گھر یا کسی قریبی قابلِ اعتماد فرد سے ضرور بات کریں۔",
            "exercise", "Start Calm Breathing", "پرسکون سانس کی مشق"),
        ReplyTemplate("hp_ca_1", ConversationStyle.CARING, CheckInReplyCategory.NEED_HELP,
            "I hear that things feel overwhelming right now, {name}. Humdam stays right with you offline—if you feel unwell physically or deeply distressed, please call a loved one or healthcare helper too.",
            "میں محسوس کر سکتا ہوں کہ ابھی حالات بھاری لگ رہے ہیں، {name}۔ ہمدم ہمیشہ آپ کے ساتھ ہے، مگر اگر جسمانی تکلیف یا شدید گھبراہٹ ہو تو اپنے کسی پیارے یا ڈاکٹر سے فوراً مدد ضرور لیں۔",
            "diary", "Put Thoughts in Diary", "دل کی بات ڈائری میں لکھیں"),
        ReplyTemplate("hp_ca_2", ConversationStyle.CARING, CheckInReplyCategory.NEED_HELP,
            "Please do not carry heavy moments by yourself, {name}. Drink a little water, sit comfortably, and let someone close know you need a hand today.",
            "مشکل وقت اکیلے نہ گزاریں، {name}۔ تھوڑا پانی پیئں، آرام سے بیٹھیں اور کسی قریبی فرد کو بتائیں کہ آج آپ کو سہارے کی ضرورت ہے۔"),
        ReplyTemplate("hp_mo_1", ConversationStyle.MOTIVATIONAL, CheckInReplyCategory.NEED_HELP,
            "Asking for help is genuine strength, not weakness, {name}. Start with one grounding minute right here, then lean on your support circle.",
            "مدد مانگنا کمزوری نہیں بلکہ سمجھداری اور طاقت کی علامت ہے، {name}۔ ایک منٹ پُرسکون سانس لیں اور پھر اپنے قریبی لوگوں کا ساتھ لیں۔"),
        ReplyTemplate("hp_cm_1", ConversationStyle.CALM, CheckInReplyCategory.NEED_HELP,
            "Pause everything else, {name}. Slow down your breathing, soften your shoulders, and take comfort one gentle minute at a time.",
            "باقی سب کام ابھی روک دیں، {name}۔ سانس دھیمی کریں، کندھوں کو آرام دیں، اور صرف ایک ایک منٹ سکون سے گزاریں۔",
            "exercise", "Open Gentle Exercise", "آسان مشق کھولیں")
    )

    fun formatPromptForDisplay(
        period: TimeOfDaySlot,
        preferredName: String,
        recentPromptIds: Set<String>
    ): CheckInPromptVariant {
        val candidates = PROMPT_VARIANTS.filter { it.period == period }
        val nonRecent = candidates.filterNot { recentPromptIds.contains(it.id) }
        val chosen = nonRecent.firstOrNull() ?: candidates.first()
        val enName = if (preferredName.isBlank()) "friend" else preferredName.trim()
        val urName = if (preferredName.isBlank()) "دوست" else preferredName.trim()
        return chosen.copy(
            promptEn = chosen.promptEn.replace("{name}", enName),
            promptUr = chosen.promptUr.replace("{name}", urName)
        )
    }

    fun generateReply(
        period: TimeOfDaySlot,
        category: CheckInReplyCategory,
        style: ConversationStyle,
        preferredName: String,
        userNote: String = "",
        previousCheckIn: ConversationHistoryEntity? = null,
        recentMessageIds: List<String> = emptyList()
    ): SmartConversationResult {
        val enName = if (preferredName.isBlank()) "friend" else preferredName.trim()
        val urName = if (preferredName.isBlank()) "دوست" else preferredName.trim()

        // Match exact style + category, or fall back gently to category variants
        val exactPool = REPLY_TEMPLATES.filter { it.category == category && it.style == style }
        val fallbackPool = REPLY_TEMPLATES.filter { it.category == category }
        val pool = exactPool.ifEmpty { fallbackPool }

        val nonRepeated = pool.filterNot { recentMessageIds.contains(it.id) }
        val selected = nonRepeated.firstOrNull()
            ?: pool[(recentMessageIds.size) % pool.size]

        var replyEn = selected.en
            .replace("{name}", enName)
            .replace("{periodEn}", period.titleEn.lowercase(Locale.ENGLISH))
        var replyUr = selected.ur
            .replace("{name}", urName)
            .replace("{periodUr}", period.titleUr.replace(" کا وقت", ""))

        // Previous check-in continuity awareness
        if (previousCheckIn != null) {
            val prevCat = CheckInReplyCategory.fromId(previousCheckIn.replyCategory)
            val prevHard = prevCat == CheckInReplyCategory.NOT_GOOD ||
                prevCat == CheckInReplyCategory.WORRIED ||
                prevCat == CheckInReplyCategory.NEED_HELP
            val nowBetter = category == CheckInReplyCategory.VERY_GOOD || category == CheckInReplyCategory.OKAY

            if (prevHard && nowBetter) {
                replyEn += " I remember earlier felt heavier for you—seeing you steady now brings real relief."
                replyUr += " مجھے یاد ہے پہلے وقت تھوڑا بھاری تھا—اب آپ کو بہتر دیکھ کر واقعی اطمینان ہوا۔"
            } else if (prevHard && (category == CheckInReplyCategory.NOT_GOOD || category == CheckInReplyCategory.WORRIED)) {
                replyEn += " Since earlier felt tough too, please give yourself extra rest right now without guilt."
                replyUr += " چونکہ پہلے بھی طبیعت بوجھل تھی، اس لیے ابھی خود کو معمول سے زیادہ آرام دیں۔"
            }
        }

        // Personal note keyword awareness (100% offline rule matching)
        val trimmedNote = userNote.trim()
        if (trimmedNote.isNotEmpty()) {
            val lower = trimmedNote.lowercase(Locale.ENGLISH)
            val mentionsRest = lower.contains("tired") || lower.contains("sleep") ||
                lower.contains("exhaust") || trimmedNote.contains("تھک") || trimmedNote.contains("نیند")
            val mentionsPain = lower.contains("pain") || lower.contains("ache") ||
                trimmedNote.contains("درد") || trimmedNote.contains("تکلیف")
            val mentionsLonely = lower.contains("alone") || lower.contains("lonely") ||
                trimmedNote.contains("تنہا") || trimmedNote.contains("اکیل")

            when {
                mentionsPain -> {
                    replyEn += " If your body is aching, please pause any strain, change posture gently, and ask someone close if discomfort grows."
                    replyUr += " اگر جسم میں درد یا کھنچاؤ ہے تو بالکل زور نہ ڈالیں، پوزیشن ہلکی بدلیں اور ضرورت ہو تو کسی قریبی فرد کو بتائیں۔"
                }
                mentionsRest -> {
                    replyEn += " Sounds like real tiredness—rest your eyes, sip water, and let chores wait."
                    replyUr += " آپ کے الفاظ سے گہری تھکن لگ رہی ہے—ابھی آنکھوں اور جسم کو آرام دیں، باقی کام بعد میں ہو جائیں گے۔"
                }
                mentionsLonely -> {
                    replyEn += " Feeling alone hurts—remember your words matter here, and reaching out with one message to a loved one can help."
                    replyUr += " تنہائی دل کو اداس کرتی ہے—آپ کی بات قیمتی ہے، اور چاہیں تو کسی پیارے کو ایک مختصر پیغام یا کال کر کے دل ہلکا کریں۔"
                }
                else -> {
                    replyEn += " Thank you for trusting me with your note—your feelings are heard and safely saved here on your device."
                    replyUr += " اپنے دل کی بات بانٹنے کا شکریہ—آپ کا یہ پیغام محفوظ اور عزت کے ساتھ صرف آپ کے اپنے موبائل میں محفوظ ہے۔"
                }
            }
        }

        return SmartConversationResult(
            messageId = selected.id,
            replyEn = replyEn,
            replyUr = replyUr,
            followUpSuggestionId = selected.suggestionId,
            followUpLabelEn = selected.suggestionEn,
            followUpLabelUr = selected.suggestionUr
        )
    }

    fun buildNotificationContent(
        period: TimeOfDaySlot,
        preferredName: String,
        isUrdu: Boolean,
        recentPromptIds: Set<String>
    ): Pair<String, String> {
        val prompt = formatPromptForDisplay(period, preferredName, recentPromptIds)
        val title = if (isUrdu) "${prompt.titleUr} — ہمدم" else "${prompt.titleEn} — Humdam"
        val body = if (isUrdu) prompt.promptUr else prompt.promptEn
        return title to body
    }

    fun followUpForTemplateId(messageId: String): Triple<String, String, String> {
        val found = REPLY_TEMPLATES.firstOrNull { it.id == messageId }
        return if (found != null) {
            Triple(found.suggestionId, found.suggestionEn, found.suggestionUr)
        } else {
            Triple("none", "", "")
        }
    }

    fun todayIso(): String = LocalDate.now().toString()
}
