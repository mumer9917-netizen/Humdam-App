package com.humdam.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.ConversationStyle
import com.humdam.app.data.DailyHabitEntity
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.ExerciseItem
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.MicroWinEntity
import com.humdam.app.data.QuoteItem
import com.humdam.app.data.QuoteProgressEntity
import com.humdam.app.data.UserPrefs
import com.humdam.app.ui.theme.ExerciseVectorIcon
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassBentoTile
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressBar
import com.humdam.app.ui.theme.LiquidGlassSectionHeader
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LocalizedText
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.util.CheckInReplyCategory
import com.humdam.app.util.DeviceTimeManager
import com.humdam.app.util.HumdamAccessibilityHelper
import com.humdam.app.util.SmartConversationEngine
import com.humdam.app.util.TimeOfDaySlot
import kotlinx.coroutines.delay
import java.util.Locale

private enum class ProgressTab {
    WATER, MEALS, EXERCISE, DIARY
}

private data class QuickExpressionItem(
    val id: String,
    val labelEn: String,
    val labelUr: String
)

private val QUICK_EXPRESSION_CARDS = listOf(
    QuickExpressionItem("calm_now", "Feeling calm today", "آج طبیعت پرسکون ہے"),
    QuickExpressionItem("need_water", "Need a water break", "پانی پینے کا وقفہ"),
    QuickExpressionItem("resting_quietly", "Taking quiet rest", "خاموشی سے آرام"),
    QuickExpressionItem("stretch_good", "Stretch felt refreshing", "اسٹریچ سے راحت ملی"),
    QuickExpressionItem("grateful_moment", "Grateful for right now", "اس لمحے پر شکرگزار"),
    QuickExpressionItem("low_energy", "Going slow & gentle", "آہستہ اور آرام سے")
)

private data class MoodOptionMeta(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val responseEn: String,
    val responseUr: String
)

private val HOME_MOOD_OPTIONS = listOf(
    MoodOptionMeta(
        id = "calm",
        labelEn = "Calm",
        labelUr = "پرسکون",
        responseEn = "That quiet steadiness feels good. Enjoy this calm rhythm without rushing.",
        responseUr = "ماشاءاللہ، یہ خاموش سکون بہت قیمتی ہے۔ آج اسی نرمی کے ساتھ چلیں۔"
    ),
    MoodOptionMeta(
        id = "hopeful",
        labelEn = "Hopeful",
        labelUr = "پرامید",
        responseEn = "A light spark of hope brightens the whole room—carry it gently today.",
        responseUr = "آپ کی یہ ہلکی سی مسکراہٹ اور امید دن کو خوبصورت بنا دیتی ہے۔"
    ),
    MoodOptionMeta(
        id = "tired",
        labelEn = "Tired",
        labelUr = "تھکا ہوا",
        responseEn = "Feeling tired is completely normal. Give yourself permission to slow down and recharge.",
        responseUr = "تھکن محسوس ہونا بالکل عام سی بات ہے۔ آج خود کو آرام کا پورا موقع دیں۔"
    ),
    MoodOptionMeta(
        id = "heavy",
        labelEn = "Heavy",
        labelUr = "بوجھل دل",
        responseEn = "Not every day feels light, and that is okay. Take one quiet hour at a time.",
        responseUr = "ہر دن ہلکا پھلکا نہیں ہوتا، اور یہ بالکل ٹھیک ہے۔ آپ کا دوست ہمدم یہیں ہے۔"
    ),
    MoodOptionMeta(
        id = "grateful",
        labelEn = "Grateful",
        labelUr = "شکرگزار",
        responseEn = "Gratitude keeps the heart warm. Save a quick note in your diary if you feel like it.",
        responseUr = "چھوٹی چھوٹی نعمتوں پر شکر دل کو تازگی دیتا ہے—چاہیں تو ڈائری میں لکھ لیں۔"
    )
)

private data class EnergyLevelOption(
    val level: Int,
    val labelEn: String,
    val labelUr: String
)

private val ENERGY_LEVEL_OPTIONS = listOf(
    EnergyLevelOption(1, "Resting Slowly", "آرام کا موڈ"),
    EnergyLevelOption(2, "Light & Easy", "ہلکی پھلکی رفتار"),
    EnergyLevelOption(3, "Steady Comfort", "متوازن اور پرسکون")
)

private fun localizedTimeOfDay(key: String, isUrdu: Boolean): String = when (key.lowercase()) {
    "morning" -> if (isUrdu) "صبح" else "Morning"
    "afternoon" -> if (isUrdu) "دوپہر" else "Afternoon"
    "evening" -> if (isUrdu) "شام" else "Evening"
    "night" -> if (isUrdu) "رات" else "Night"
    else -> if (isUrdu) "کسی بھی وقت" else "Anytime"
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    darkTheme: Boolean,
    prefs: UserPrefs,
    dailyQuote: QuoteItem,
    allQuotes: List<QuoteItem>,
    progressMap: Map<Int, QuoteProgressEntity>,
    recommendedExercises: List<ExerciseItem>,
    microWins: List<MicroWinEntity>,
    todayHabit: DailyHabitEntity,
    completedExerciseIdsToday: Set<Int>,
    totalDiaryCount: Int,
    todayMoodId: String?,
    readyLettersCount: Int,
    totalLettersCount: Int,
    conversationHistory: List<ConversationHistoryEntity> = emptyList(),
    moodEntriesCount: Int = 0,
    todayTimelineCount: Int = 0,
    voiceDiaryCount: Int = 0,
    trustedContactsCount: Int = 0,
    openTalkNonce: Int = 0,
    initialTalkPeriodKey: String? = null,
    accessibilityHelper: HumdamAccessibilityHelper,
    onUpdateHabit: (DailyHabitEntity) -> Unit,
    onSelectMood: (String) -> Unit,
    onRecordCheckIn: (TimeOfDaySlot, CheckInReplyCategory, String) -> Unit = { _, _, _ -> },
    onPromptShown: (String) -> Unit = {},
    onOpenConversationHistory: () -> Unit = {},
    onToggleFavoriteQuote: (Int) -> Unit,
    onMarkQuoteRead: (Int) -> Unit,
    onToggleMicroWin: (MicroWinEntity) -> Unit,
    onStartRecommendedExercise: (Int?) -> Unit,
    onOpenDiary: () -> Unit,
    onOpenVoiceDiary: () -> Unit,
    onOpenCapsules: () -> Unit,
    onOpenMoodTracker: () -> Unit = {},
    onOpenDailyTimeline: () -> Unit = {},
    onOpenSmartVoiceDiary: () -> Unit = {},
    onOpenWeeklyReport: () -> Unit = {},
    onOpenTrustedContacts: () -> Unit = {}
) {
    val slot = DeviceTimeManager.currentSlot()
    val activeCheckInPeriod = remember(slot, initialTalkPeriodKey, openTalkNonce) {
        if (openTalkNonce > 0 && !initialTalkPeriodKey.isNullOrBlank()) {
            TimeOfDaySlot.entries.firstOrNull { it.key == initialTalkPeriodKey } ?: slot
        } else {
            slot
        }
    }
    val clockText = DeviceTimeManager.formattedClock()
    val isUrdu = prefs.languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(prefs.accentPalette)

    var pendingNoteCategory by remember { mutableStateOf<CheckInReplyCategory?>(null) }
    var checkInNoteDraft by remember { mutableStateOf("") }

    LaunchedEffect(openTalkNonce) {
        if (openTalkNonce > 0) {
            pendingNoteCategory = CheckInReplyCategory.WANT_TO_TALK
        }
    }

    val displayedPrompt = remember(activeCheckInPeriod, todayHabit.dateIso, prefs.preferredName) {
        SmartConversationEngine.formatPromptForDisplay(
            period = activeCheckInPeriod,
            preferredName = prefs.preferredName,
            recentPromptIds = prefs.recentPromptIds
        )
    }

    LaunchedEffect(displayedPrompt.id) {
        onPromptShown(displayedPrompt.id)
    }

    val latestTodayCheckIn = remember(conversationHistory, todayHabit.dateIso) {
        conversationHistory.firstOrNull { it.dateIso == todayHabit.dateIso }
    }

    val activeCategories = remember(prefs.selectedDisabilities) {
        prefs.selectedDisabilities.map { DisabilityCategory.fromId(it) }.ifEmpty {
            listOf(DisabilityCategory.WHEELCHAIR)
        }
    }
    val primaryDisability = activeCategories.first()
    val isVisual = activeCategories.contains(DisabilityCategory.VISUAL)
    val isWheelchair = activeCategories.contains(DisabilityCategory.WHEELCHAIR)
    val isHearingSpeech = activeCategories.contains(DisabilityCategory.HEARING_SPEECH)
    val isPhysical = activeCategories.contains(DisabilityCategory.PHYSICAL)

    var activeProgressTab by remember { mutableStateOf(ProgressTab.WATER) }
    var showSavedQuotesSheet by remember { mutableStateOf(false) }
    var quoteOffset by remember { mutableIntStateOf(0) }

    val displayedQuote = remember(dailyQuote, allQuotes, quoteOffset) {
        if (quoteOffset == 0 || allQuotes.isEmpty()) {
            dailyQuote
        } else {
            val baseIndex = allQuotes.indexOfFirst { it.id == dailyQuote.id }.coerceAtLeast(0)
            allQuotes[(baseIndex + quoteOffset) % allQuotes.size]
        }
    }

    var postureTimerSeconds by remember { mutableIntStateOf(30 * 60) }
    var postureTimerRunning by remember { mutableStateOf(false) }
    var flashHighlight by remember { mutableStateOf(false) }

    LaunchedEffect(postureTimerRunning) {
        while (postureTimerRunning && postureTimerSeconds > 0) {
            delay(1000L)
            postureTimerSeconds -= 1
            if (postureTimerSeconds == 0) {
                postureTimerRunning = false
                postureTimerSeconds = 30 * 60
                accessibilityHelper.vibratePulse(doublePulse = true)
            }
        }
    }

    LaunchedEffect(flashHighlight) {
        if (flashHighlight) {
            delay(550L)
            flashHighlight = false
        }
    }

    val greeting = if (isUrdu) {
        DeviceTimeManager.greetingUr(prefs.preferredName, slot)
    } else {
        DeviceTimeManager.greetingEn(prefs.preferredName, slot)
    }

    val mealsDoneCount = listOf(
        todayHabit.breakfastDone,
        todayHabit.lunchDone,
        todayHabit.dinnerDone
    ).count { it }
    val waterGoal = todayHabit.waterGoal.coerceAtLeast(1)
    val waterRatio = (todayHabit.waterGlasses.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)
    val mealsRatio = (mealsDoneCount.toFloat() / 3f).coerceIn(0f, 1f)
    val exerciseGoal = recommendedExercises.size.coerceAtLeast(1)
    val exerciseRatio = (completedExerciseIdsToday.size.toFloat() / exerciseGoal.toFloat()).coerceIn(0f, 1f)
    val activeMoodMeta = HOME_MOOD_OPTIONS.firstOrNull { it.id == todayMoodId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = HumdamSpacing.lg, end = HumdamSpacing.lg, top = HumdamSpacing.md)
            .then(
                if (flashHighlight) {
                    val flashBorder = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
                    Modifier.border(2.dp, flashBorder, RoundedCornerShape(HumdamRadius.lg))
                } else {
                    Modifier
                }
            ),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xxl)
    ) {
        // 0. Unboxed Greeting & Active Profile Strip (identical to Web HomeDashboard.tsx)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HumdamSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            UrduSafeText(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.Center
            ) {
                UrduSafeText(
                    text = if (isUrdu) slot.titleUr else slot.titleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                )
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                )
                UrduSafeText(
                    text = if (isUrdu) primaryDisability.titleUr else primaryDisability.titleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentPrimary
                )
            }
        }

        // 0.5 SMART COMPANION CHECK-IN CARD (100% OFFLINE CONVERSATION ENGINE)
        LiquidGlassCard(
            darkTheme = darkTheme
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        tint = accentPrimary
                    )
                    Column {
                        UrduSafeText(
                            text = if (isUrdu) displayedPrompt.titleUr else displayedPrompt.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) {
                                "${activeCheckInPeriod.titleUr} · ${prefs.conversationStyle.titleUr} انداز"
                            } else {
                                "${activeCheckInPeriod.titleEn} · ${prefs.conversationStyle.titleEn} Style"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accentPrimary
                        )
                    }
                }
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "ہسٹری (${conversationHistory.size})" else "History (${conversationHistory.size})",
                    onClick = onOpenConversationHistory,
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.History
                )
            }

            Spacer(Modifier.height(HumdamSpacing.sm))
            UrduSafeText(
                text = if (isUrdu) displayedPrompt.promptUr else displayedPrompt.promptEn,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(HumdamSpacing.md))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                CheckInReplyCategory.entries.forEach { category ->
                    val isSelected = pendingNoteCategory == category ||
                        (pendingNoteCategory == null && latestTodayCheckIn?.replyCategory == category.id)
                    LiquidGlassChip(
                        label = if (isUrdu) category.labelUr else category.labelEn,
                        selected = isSelected,
                        onClick = {
                            if (category.allowsOptionalNote) {
                                pendingNoteCategory = category
                            } else {
                                pendingNoteCategory = null
                                checkInNoteDraft = ""
                                onRecordCheckIn(activeCheckInPeriod, category, "")
                            }
                        },
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        showCheck = true
                    )
                }
            }

            val pendingCat = pendingNoteCategory
            if (pendingCat != null) {
                Spacer(Modifier.height(HumdamSpacing.md))
                LiquidGlassInsetSurface(
                    darkTheme = darkTheme,
                    selected = true,
                    accentColor = accentPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UrduSafeText(
                        text = if (isUrdu) {
                            "${pendingCat.labelUr} — اگر چاہیں تو مختصر بات لکھیں (اختیاری)"
                        } else {
                            "${pendingCat.labelEn} — Add a short private note (optional)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accentPrimary
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = checkInNoteDraft,
                        onValueChange = { checkInNoteDraft = it },
                        label = if (isUrdu) "آج دل میں کیا بات ہے؟" else "What is on your mind right now?",
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "بغیر نوٹ کے درج کریں" else "Quick Check-In",
                            onClick = {
                                val chosen = pendingCat
                                pendingNoteCategory = null
                                checkInNoteDraft = ""
                                onRecordCheckIn(activeCheckInPeriod, chosen, "")
                            },
                            darkTheme = darkTheme,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        LiquidGlassButton(
                            text = if (isUrdu) "ہمدم کو بتائیں" else "Send Reply",
                            onClick = {
                                val chosen = pendingCat
                                val note = checkInNoteDraft.trim()
                                pendingNoteCategory = null
                                checkInNoteDraft = ""
                                onRecordCheckIn(activeCheckInPeriod, chosen, note)
                            },
                            accentPalette = prefs.accentPalette,
                            icon = Icons.Rounded.Send,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            if (latestTodayCheckIn != null) {
                Spacer(Modifier.height(HumdamSpacing.md))
                val (followId, followEn, followUr) = remember(latestTodayCheckIn.messageId) {
                    SmartConversationEngine.followUpForTemplateId(latestTodayCheckIn.messageId)
                }
                LiquidGlassInsetSurface(
                    darkTheme = darkTheme,
                    cornerRadius = HumdamRadius.md,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UrduSafeText(
                            text = if (isUrdu) {
                                "ہمدم کا جواب · ${latestTodayCheckIn.userChoiceUr}"
                            } else {
                                "Humdam Replied · ${latestTodayCheckIn.userChoiceEn}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        UrduSafeText(
                            text = if (latestTodayCheckIn.source == "notification") {
                                if (isUrdu) "نوٹیفکیشن سے" else "Via Notification"
                            } else {
                                if (isUrdu) "آج درج ہوا" else "Checked In Today"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (latestTodayCheckIn.userNote.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        UrduSafeText(
                            text = "\"${latestTodayCheckIn.userNote}\"",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    UrduSafeText(
                        text = if (isUrdu) latestTodayCheckIn.humdamReplyUr else latestTodayCheckIn.humdamReplyEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "سنیں" else "Listen",
                            onClick = {
                                val text = if (isUrdu) latestTodayCheckIn.humdamReplyUr else latestTodayCheckIn.humdamReplyEn
                                accessibilityHelper.speak(text, preferUrdu = isUrdu)
                            },
                            darkTheme = darkTheme,
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentColor = accentPrimary
                        )
                        if (followId != "none") {
                            LiquidGlassButton(
                                text = if (isUrdu) followUr else followEn,
                                onClick = {
                                    when (followId) {
                                        "exercise" -> onStartRecommendedExercise(null)
                                        "diary" -> onOpenDiary()
                                        "voice" -> onOpenVoiceDiary()
                                        "water" -> onUpdateHabit(
                                            todayHabit.copy(
                                                waterGlasses = (todayHabit.waterGlasses + 1).coerceAtMost(16)
                                            )
                                        )
                                    }
                                },
                                accentPalette = prefs.accentPalette
                            )
                        }
                    }
                }
            }
        }

        // 1. DAILY CARE & PROGRESS (Tabs + 2x2 Bento Tiles + Active Inset Panel)
        LiquidGlassCard(darkTheme = darkTheme) {
            UrduSafeText(
                text = if (isUrdu) "آج کی روزمرہ نگہداشت" else "Daily Care & Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(HumdamSpacing.sm))

            LiquidGlassInsetSurface(
                darkTheme = darkTheme,
                cornerRadius = HumdamRadius.sm,
                contentPadding = PaddingValues(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val tabItems = listOf(
                        Triple(
                            ProgressTab.WATER,
                            Triple(if (isUrdu) "پانی" else "Water", Icons.Rounded.WaterDrop, if (isUrdu) 1f else 0.94f),
                            Unit
                        ),
                        Triple(
                            ProgressTab.MEALS,
                            Triple(if (isUrdu) "کھانا" else "Meals", Icons.Rounded.Restaurant, if (isUrdu) 1f else 0.94f),
                            Unit
                        ),
                        Triple(
                            ProgressTab.EXERCISE,
                            Triple(if (isUrdu) "ورزش" else "Exercise", Icons.Rounded.AccessibilityNew, if (isUrdu) 1f else 1.24f),
                            Unit
                        ),
                        Triple(
                            ProgressTab.DIARY,
                            Triple(if (isUrdu) "ڈائری" else "Diary", Icons.Rounded.Book, if (isUrdu) 1f else 0.88f),
                            Unit
                        )
                    )
                    tabItems.forEach { (tab, meta, _) ->
                        val (label, tabIcon, colWeight) = meta
                        LiquidGlassChip(
                            label = label,
                            selected = activeProgressTab == tab,
                            onClick = { activeProgressTab = tab },
                            darkTheme = darkTheme,
                            accentPalette = prefs.accentPalette,
                            modifier = Modifier
                                .weight(colWeight)
                                .fillMaxHeight(),
                            showCheck = false,
                            icon = tabIcon,
                            iconSize = 13.dp,
                            iconSpacing = 3.dp,
                            showBorder = false,
                            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 8.dp),
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassBentoTile(
                    title = if (isUrdu) "پانی کے گلاس" else "Water Intake",
                    value = "${todayHabit.waterGlasses}/${todayHabit.waterGoal}",
                    icon = Icons.Rounded.WaterDrop,
                    selected = activeProgressTab == ProgressTab.WATER,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = { activeProgressTab = ProgressTab.WATER },
                    progress = waterRatio,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                LiquidGlassBentoTile(
                    title = if (isUrdu) "کھانے کی ترتیب" else "Meals Check-in",
                    value = "$mealsDoneCount/3",
                    icon = Icons.Rounded.Restaurant,
                    selected = activeProgressTab == ProgressTab.MEALS,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = { activeProgressTab = ProgressTab.MEALS },
                    progress = mealsRatio,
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
                LiquidGlassBentoTile(
                    title = if (isUrdu) "آج کی ورزش" else "Routines Today",
                    value = "${completedExerciseIdsToday.size}/${recommendedExercises.size}",
                    icon = Icons.Rounded.AccessibilityNew,
                    selected = activeProgressTab == ProgressTab.EXERCISE,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = { activeProgressTab = ProgressTab.EXERCISE },
                    progress = exerciseRatio,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                LiquidGlassBentoTile(
                    title = if (isUrdu) "ذاتی ڈائری" else "Daily Reflection",
                    value = "$totalDiaryCount",
                    subtitle = activeMoodMeta?.let {
                        if (isUrdu) it.labelUr else it.labelEn
                    } ?: if (isUrdu) "احساس درج کریں" else "Check in gently",
                    icon = Icons.Rounded.Book,
                    selected = activeProgressTab == ProgressTab.DIARY,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = { activeProgressTab = ProgressTab.DIARY },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                when (activeProgressTab) {
                    ProgressTab.WATER -> {
                        UrduSafeText(
                            text = if (isUrdu) {
                                "آج ${todayHabit.waterGlasses} از ${todayHabit.waterGoal} گلاس پانی"
                            } else {
                                "${todayHabit.waterGlasses} of ${todayHabit.waterGoal} glasses today"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) "جب بھی پانی پیئں، +1 گلاس دبائیں۔" else "Tap +1 Glass each time you hydrate.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        )
                        Spacer(Modifier.height(HumdamSpacing.md))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            LiquidGlassOutlinedButton(
                                text = "-1",
                                onClick = {
                                    if (todayHabit.waterGlasses > 0) {
                                        if (isHearingSpeech) flashHighlight = true
                                        accessibilityHelper.vibratePulse(false)
                                        onUpdateHabit(todayHabit.copy(waterGlasses = todayHabit.waterGlasses - 1))
                                    }
                                },
                                darkTheme = darkTheme,
                                icon = Icons.Rounded.Remove,
                                enabled = todayHabit.waterGlasses > 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            LiquidGlassButton(
                                text = if (isUrdu) "+1 گلاس" else "+1 Glass",
                                onClick = {
                                    if (isHearingSpeech) flashHighlight = true
                                    accessibilityHelper.vibratePulse(false)
                                    onUpdateHabit(todayHabit.copy(waterGlasses = (todayHabit.waterGlasses + 1).coerceAtMost(16)))
                                },
                                accentPalette = prefs.accentPalette,
                                icon = Icons.Rounded.Add,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    ProgressTab.MEALS -> {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            listOf(
                                Triple(todayHabit.breakfastDone, if (isUrdu) "ناشتہ" else "Breakfast", "breakfast"),
                                Triple(todayHabit.lunchDone, if (isUrdu) "دوپہر کا کھانا" else "Lunch", "lunch"),
                                Triple(todayHabit.dinnerDone, if (isUrdu) "رات کا کھانا" else "Dinner", "dinner")
                            ).forEach { (done, label, key) ->
                                LiquidGlassChip(
                                    label = label,
                                    selected = done,
                                    onClick = {
                                        if (isHearingSpeech) flashHighlight = true
                                        accessibilityHelper.vibratePulse(false)
                                        onUpdateHabit(
                                            when (key) {
                                                "breakfast" -> todayHabit.copy(breakfastDone = !todayHabit.breakfastDone)
                                                "lunch" -> todayHabit.copy(lunchDone = !todayHabit.lunchDone)
                                                else -> todayHabit.copy(dinnerDone = !todayHabit.dinnerDone)
                                            }
                                        )
                                    },
                                    darkTheme = darkTheme,
                                    accentPalette = prefs.accentPalette,
                                    showCheck = true
                                )
                            }
                        }
                    }

                    ProgressTab.EXERCISE -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            UrduSafeText(
                                text = if (isUrdu) {
                                    "آج ${completedExerciseIdsToday.size} آسان مشقیں مکمل ہو چکی ہیں۔"
                                } else {
                                    "Completed ${completedExerciseIdsToday.size} adaptive routines today."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LiquidGlassButton(
                                text = if (isUrdu) "تمام مشقیں دیکھیں" else "Open Exercises",
                                onClick = { onStartRecommendedExercise(null) },
                                accentPalette = prefs.accentPalette,
                                icon = Icons.Rounded.AccessibilityNew,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    ProgressTab.DIARY -> {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            HOME_MOOD_OPTIONS.forEach { mood ->
                                LiquidGlassChip(
                                    label = if (isUrdu) mood.labelUr else mood.labelEn,
                                    selected = todayMoodId == mood.id,
                                    onClick = { onSelectMood(mood.id) },
                                    darkTheme = darkTheme,
                                    accentPalette = prefs.accentPalette,
                                    showCheck = true
                                )
                            }
                        }
                        if (activeMoodMeta != null) {
                            Spacer(Modifier.height(HumdamSpacing.sm))
                            UrduSafeText(
                                text = if (isUrdu) activeMoodMeta.responseUr else activeMoodMeta.responseEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }
        }

        // 2. CATEGORY-SPECIFIC TAILORED WIDGETS
        if (isWheelchair) {
            val mins = postureTimerSeconds / 60
            val secs = postureTimerSeconds % 60
            val timerProgress = ((1800 - postureTimerSeconds).toFloat() / 1800f).coerceIn(0f, 1f)
            LiquidGlassCard(darkTheme = darkTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = accentPrimary)
                        Column {
                            UrduSafeText(
                                text = if (isUrdu) "پوزیشن اور اسٹریچ ریفریش" else "Posture & Stretch Refresh",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            UrduSafeText(
                                text = if (isUrdu) {
                                    "ہر 30 منٹ بعد کندھوں اور بیٹھنے کی پوزیشن تازہ کرنے کا ٹائمر"
                                } else {
                                    "Gentle 30-minute seated shoulder & pressure-relief reminder"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                        }
                    }
                    UrduSafeText(
                        text = if (isUrdu) "${todayHabit.postureRefreshes} بار ریفریش" else "${todayHabit.postureRefreshes} refreshes today",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                }

                Spacer(Modifier.height(HumdamSpacing.md))
                LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        Text(
                            text = String.format(Locale.ENGLISH, "%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.xs)) {
                            LiquidGlassOutlinedButton(
                                text = if (postureTimerRunning) (if (isUrdu) "روکیں" else "Pause") else (if (isUrdu) "30 منٹ" else "Start 30m"),
                                onClick = { postureTimerRunning = !postureTimerRunning },
                                darkTheme = darkTheme,
                                icon = if (postureTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                            )
                            LiquidGlassOutlinedButton(
                                text = if (isUrdu) "دوبارہ" else "Reset",
                                onClick = {
                                    postureTimerRunning = false
                                    postureTimerSeconds = 1800
                                },
                                darkTheme = darkTheme
                            )
                        }
                    }
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassButton(
                        text = if (isUrdu) "پوزیشن ریفریش ہو گئی" else "Posture Refreshed",
                        onClick = {
                            postureTimerRunning = false
                            postureTimerSeconds = 1800
                            onUpdateHabit(todayHabit.copy(postureRefreshes = todayHabit.postureRefreshes + 1))
                        },
                        accentPalette = prefs.accentPalette,
                        icon = Icons.Rounded.Check,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassProgressBar(
                        progress = timerProgress,
                        accentPalette = prefs.accentPalette,
                        darkTheme = darkTheme,
                        reducedMotion = prefs.reducedMotion
                    )
                }
            }
        }

        if (isVisual) {
            LiquidGlassCard(darkTheme = darkTheme) {
                UrduSafeText(
                    text = if (isUrdu) "آواز میں ڈائری" else "One-Tap Voice Diary",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                UrduSafeText(
                    text = if (isUrdu) {
                        "بغیر ٹائپ کیے ایک کلک میں اپنی آواز میں ذاتی بات محفوظ کریں۔"
                    } else {
                        "Large high-contrast button to record your thoughts offline without typing."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                )
                Spacer(Modifier.height(HumdamSpacing.md))
                LiquidGlassButton(
                    text = if (isUrdu) "آواز ریکارڈ کریں" else "Record Voice Diary",
                    onClick = onOpenVoiceDiary,
                    accentPalette = prefs.accentPalette,
                    icon = Icons.Rounded.Mic,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isHearingSpeech) {
            LiquidGlassCard(darkTheme = darkTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Message, contentDescription = null, tint = accentPrimary)
                        Column {
                            UrduSafeText(
                                text = if (isUrdu) "فوری اظہار کارڈز" else "Quick Expression Cards",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            UrduSafeText(
                                text = if (isUrdu) {
                                    "بغیر بولے ایک ٹیپ میں اپنا احساس یا ضرورت درج کریں"
                                } else {
                                    "Tap a card to log or flash your current feeling with gentle haptic feedback"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        UrduSafeText(
                            text = if (isUrdu) "بصری و وائبریشن" else "Visual + Haptics",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accentPrimary
                        )
                    }
                }

                Spacer(Modifier.height(HumdamSpacing.md))

                QUICK_EXPRESSION_CARDS.chunked(2).forEachIndexed { rowIdx, rowCards ->
                    if (rowIdx > 0) Spacer(Modifier.height(HumdamSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        rowCards.forEach { card ->
                            val isSelected = todayHabit.latestExpressionEn == card.labelEn
                            LiquidGlassInsetSurface(
                                darkTheme = darkTheme,
                                cornerRadius = HumdamRadius.md,
                                selected = isSelected,
                                accentColor = accentPrimary,
                                contentPadding = PaddingValues(12.dp),
                                onClick = {
                                    flashHighlight = true
                                    accessibilityHelper.vibratePulse(doublePulse = false)
                                    onUpdateHabit(
                                        todayHabit.copy(
                                            latestExpressionEn = card.labelEn,
                                            latestExpressionUr = card.labelUr
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) card.labelUr else card.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (todayHabit.latestExpressionEn.isNotBlank()) {
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    UrduSafeText(
                        text = if (isUrdu) {
                            "تازہ ترین اظہار: ${todayHabit.latestExpressionUr}"
                        } else {
                            "Latest logged: ${todayHabit.latestExpressionEn}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                }
            }
        }

        if (isPhysical) {
            val selectedComfortLevel = when {
                todayHabit.energyLevel <= 1 -> 1
                todayHabit.energyLevel == 2 -> 2
                else -> 3
            }
            LiquidGlassCard(darkTheme = darkTheme) {
                LiquidGlassSectionHeader(
                    title = if (isUrdu) "آرام دہ توانائی ٹریکر" else "Gentle Energy & Comfort Pacing",
                    subtitle = if (isUrdu) {
                        "اپنی آج کی توانائی منتخب کریں تاکہ ہر کام آپ کے آرام کے مطابق رہے۔"
                    } else {
                        "Pick today's natural energy level so there is never any pressure to overdo things."
                    },
                    accentColor = accentPrimary
                )
                Spacer(Modifier.height(HumdamSpacing.md))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    ENERGY_LEVEL_OPTIONS.forEach { opt ->
                        LiquidGlassChip(
                            label = if (isUrdu) opt.labelUr else opt.labelEn,
                            selected = selectedComfortLevel == opt.level,
                            onClick = { onUpdateHabit(todayHabit.copy(energyLevel = opt.level)) },
                            darkTheme = darkTheme,
                            accentPalette = prefs.accentPalette,
                            showCheck = false
                        )
                    }
                }
            }
        }

        // 3. TODAY'S DAILY QUOTE (ڈیلی کوٹ) — ZERO AUTO-PLAY TTS + SAVED QUOTES SHEET
        val quoteProg = progressMap[displayedQuote.id]
        val isFav = quoteProg?.isFavorite == true
        val isRead = quoteProg?.isRead == true
        LiquidGlassCard(darkTheme = darkTheme) {
            UrduSafeText(
                text = if (isUrdu) "ڈیلی کوٹ · ${displayedQuote.category_title_ur}" else "Daily Quote · ${displayedQuote.category_title_en}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accentPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "سنیں" else "Listen",
                    onClick = {
                        val speech = if (isUrdu) {
                            "${displayedQuote.quote_ur}. ${displayedQuote.humdam_comment_ur}"
                        } else {
                            "${displayedQuote.quote_en}. ${displayedQuote.humdam_comment_en}"
                        }
                        accessibilityHelper.speak(speech, preferUrdu = isUrdu)
                    },
                    darkTheme = darkTheme,
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentColor = accentPrimary
                )
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) (if (isFav) "محفوظ" else "پسندیدہ") else (if (isFav) "Saved" else "Save"),
                    onClick = { onToggleFavoriteQuote(displayedQuote.id) },
                    darkTheme = darkTheme,
                    icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentColor = if (isFav) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface
                )
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "اگلا" else "Next",
                    onClick = { quoteOffset += 1 },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Refresh
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))
            UrduSafeText(
                text = if (isUrdu) displayedQuote.quote_ur else displayedQuote.quote_en,
                style = if (isVisual) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )

            UrduSafeText(
                text = if (isUrdu) "آپ کے دوست ہمدم کی بات" else "From your friend Humdam",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accentPrimary
            )
            Spacer(Modifier.height(2.dp))
            UrduSafeText(
                text = if (isUrdu) displayedQuote.humdam_comment_ur else displayedQuote.humdam_comment_en,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(HumdamSpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "محفوظ اقوال" else "Saved / Past Quotes",
                    onClick = { showSavedQuotesSheet = true },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Bookmarks,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isRead) (if (isUrdu) "پڑھ لیا" else "Read Today") else (if (isUrdu) "مکمل کریں" else "Mark Read"),
                    onClick = { onMarkQuoteRead(displayedQuote.id) },
                    accentPalette = prefs.accentPalette,
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. TODAY'S EXERCISES SECTION (Up to 4 items matching Web HomeDashboard.tsx)
        if (recommendedExercises.isNotEmpty()) {
            LiquidGlassCard(darkTheme = darkTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        UrduSafeText(
                            text = if (isUrdu) "آج کی ورزش · ${primaryDisability.titleUr}" else "Today's Exercises · ${primaryDisability.titleEn}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) {
                                "${slot.titleUr} کے مطابق محفوظ اور آسان مشقیں"
                            } else {
                                "Matched to ${slot.titleEn} on your device clock"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                        )
                    }
                    UrduSafeText(
                        text = if (isUrdu) "سب دیکھیں" else "View All",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accentPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onStartRecommendedExercise(null) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(HumdamSpacing.md))

                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    recommendedExercises.take(4).forEachIndexed { idx, ex ->
                        val done = completedExerciseIdsToday.contains(ex.id)
                        if (idx > 0) {
                            HorizontalDivider(
                                color = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HumdamRadius.sm))
                                .clickable { onStartRecommendedExercise(ex.id) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                        ) {
                            ExerciseVectorIcon(category = ex.disability_type, tint = accentPrimary)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) ex.title_ur else ex.title_en,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                val meta = buildString {
                                    append("${ex.duration_seconds}s · ${localizedTimeOfDay(ex.time_of_day, isUrdu)}")
                                    if (done) {
                                        append(" · ")
                                        append(if (isUrdu) "مکمل" else "Done")
                                    }
                                }
                                UrduSafeText(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) {
                                        if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            LiquidGlassButton(
                                text = if (isUrdu) "شروع" else "Start",
                                onClick = { onStartRecommendedExercise(ex.id) },
                                accentPalette = prefs.accentPalette,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 5. BOTTOM QUICK ROW: SMALL WINS + PERSONAL DIARY & TIME CAPSULE CARDS
        LiquidGlassCard(darkTheme = darkTheme) {
            val doneCount = microWins.count { it.completed }
            LiquidGlassSectionHeader(
                title = if (isUrdu) "آج کی چھوٹی کامیابیاں" else "Small Wins Today",
                accentColor = accentPrimary,
                trailing = {
                    UrduSafeText(
                        text = "$doneCount/${microWins.size}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                }
            )
            Spacer(Modifier.height(HumdamSpacing.md))

            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                microWins.take(4).forEach { win ->
                    LiquidGlassInsetSurface(
                        darkTheme = darkTheme,
                        selected = win.completed,
                        accentColor = accentPrimary,
                        contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
                        onClick = { onToggleMicroWin(win) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            Icon(
                                imageVector = if (win.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (win.completed) accentPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f)
                            )
                            UrduSafeText(
                                text = if (isUrdu) win.titleUr else win.titleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (win.completed) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (win.completed) 0.62f else 1f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassInsetSurface(
                    darkTheme = darkTheme,
                    cornerRadius = HumdamRadius.md,
                    onClick = onOpenDiary,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 82.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Book, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "$totalDiaryCount",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    UrduSafeText(
                        text = if (isUrdu) "ذاتی روزنامچہ" else "Personal Diary",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LiquidGlassInsetSurface(
                    darkTheme = darkTheme,
                    cornerRadius = HumdamRadius.md,
                    onClick = onOpenCapsules,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 82.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "$totalLettersCount",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    UrduSafeText(
                        text = when {
                            readyLettersCount > 0 && isUrdu -> "$readyLettersCount خط تیار"
                            readyLettersCount > 0 -> "$readyLettersCount Ready"
                            isUrdu -> "ٹائم کیپسول"
                            else -> "Time Capsule"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 6. HUMDAM WELLNESS & SUPPORT HUB (Phase 2 Modules)
        LiquidGlassCard(darkTheme = darkTheme) {
            LiquidGlassSectionHeader(
                title = if (isUrdu) "ہمدم ویلنس ہب" else "Wellness & Support Hub",
                subtitle = if (isUrdu) {
                    "موڈ ٹریکر، روزانہ ٹائم لائن، اسمارٹ وائس ڈائری، ہفتہ وار رپورٹ اور بااعتماد رابطے"
                } else {
                    "Mood tracker, daily timeline, smart voice diary, weekly report & trusted contacts"
                },
                accentColor = accentPrimary
            )
            Spacer(Modifier.height(HumdamSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassBentoTile(
                    title = if (isUrdu) "موڈ ٹریکر" else "Mood Tracker",
                    value = "$moodEntriesCount",
                    subtitle = if (isUrdu) "کیلنڈر اور رجحانات" else "Calendar & Trends",
                    icon = Icons.Rounded.Mood,
                    selected = false,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = onOpenMoodTracker,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassBentoTile(
                    title = if (isUrdu) "روزانہ ٹائم لائن" else "Daily Timeline",
                    value = "$todayTimelineCount",
                    subtitle = if (isUrdu) "آج کی سرگرمیاں" else "Today's flow",
                    icon = Icons.Rounded.Timeline,
                    selected = false,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = onOpenDailyTimeline,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(HumdamSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassBentoTile(
                    title = if (isUrdu) "اسمارٹ وائس ڈائری" else "Smart Voice",
                    value = "$voiceDiaryCount",
                    subtitle = if (isUrdu) "وقفہ، تلاش و محفوظ" else "Pause, Resume & Search",
                    icon = Icons.Rounded.GraphicEq,
                    selected = false,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = onOpenSmartVoiceDiary,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassBentoTile(
                    title = if (isUrdu) "ہفتہ وار رپورٹ" else "Weekly Report",
                    value = "7d",
                    subtitle = if (isUrdu) "اعدادوشمار اور PDF" else "Charts & PDF Export",
                    icon = Icons.Rounded.Insights,
                    selected = false,
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    onClick = onOpenWeeklyReport,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(HumdamSpacing.sm))

            LiquidGlassInsetSurface(
                darkTheme = darkTheme,
                cornerRadius = HumdamRadius.md,
                onClick = onOpenTrustedContacts,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp)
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
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = accentPrimary)
                        Column {
                            UrduSafeText(
                                text = if (isUrdu) "بااعتماد رابطے اور ہنگامی مدد" else "Trusted Contacts & Support",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            UrduSafeText(
                                text = if (isUrdu) {
                                    "ذاتی رابطوں کے فوری شارٹ کٹس اور سرکاری ہیلپ لائن رہنمائی"
                                } else {
                                    "Personal contacts with Dial/SMS shortcuts & separate helpline info"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "$trustedContactsCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    // Saved & Past Quotes Modal Sheet matching SavedQuotesDrawer.tsx
    if (showSavedQuotesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        var filterKey by remember { mutableStateOf("favorites") }

        val favCount = remember(allQuotes, progressMap) {
            allQuotes.count { progressMap[it.id]?.isFavorite == true }
        }
        val readCount = remember(allQuotes, progressMap) {
            allQuotes.count { progressMap[it.id]?.isRead == true }
        }

        val filteredQuotes = remember(allQuotes, query, filterKey, progressMap) {
            allQuotes.filter { q ->
                val catOk = when (filterKey) {
                    "all" -> true
                    "favorites" -> progressMap[q.id]?.isFavorite == true
                    "past" -> progressMap[q.id]?.isRead == true
                    else -> q.category == filterKey
                }
                val qOk = query.isBlank() ||
                    q.quote_en.contains(query, ignoreCase = true) ||
                    q.quote_ur.contains(query) ||
                    q.humdam_comment_en.contains(query, ignoreCase = true) ||
                    q.humdam_comment_ur.contains(query)
                catOk && qOk
            }
        }

        val filterTabs = listOf(
            "favorites" to (if (isUrdu) "محفوظ ($favCount)" else "Saved ($favCount)"),
            "past" to (if (isUrdu) "پڑھے ہوئے ($readCount)" else "Past Read ($readCount)"),
            "all" to (if (isUrdu) "تمام اقوال" else "All Quotes"),
            "morning" to (if (isUrdu) "صبح کا آغاز" else "Morning Start"),
            "self-belief" to (if (isUrdu) "خود اعتمادی" else "Self-Belief"),
            "comfort" to (if (isUrdu) "سکون اور راحت" else "Comfort"),
            "micro-wins" to (if (isUrdu) "چھوٹی کامیابیاں" else "Small Steps"),
            "humdam-reflections" to (if (isUrdu) "ہمدم کی باتیں" else "Friend Notes")
        )

        ModalBottomSheet(
            onDismissRequest = { showSavedQuotesSheet = false },
            sheetState = sheetState,
            containerColor = if (darkTheme) HumdamColors.DarkDialogSurface else HumdamColors.LightSurface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(topStart = HumdamRadius.lg, topEnd = HumdamRadius.lg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
            ) {
                UrduSafeText(
                    text = if (isUrdu) "محفوظ اور پچھلے اقوال" else "Saved & Past Quotes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LiquidGlassTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = if (isUrdu) "اقوال میں تلاش کریں..." else "Search quotes...",
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    items(filterTabs) { (key, label) ->
                        LiquidGlassChip(
                            label = label,
                            selected = filterKey == key,
                            onClick = { filterKey = key },
                            darkTheme = darkTheme,
                            accentPalette = prefs.accentPalette
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                ) {
                    if (filteredQuotes.isEmpty()) {
                        item {
                            LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                                LocalizedText(
                                    isUrdu = isUrdu,
                                    ur = "اس فہرست میں ابھی کوئی قول موجود نہیں۔ ڈیلی کوٹ پر دل کے نشان کو دبا کر یہاں محفوظ کریں۔",
                                    en = "No quotes in this view yet. Tap Save on any Daily Quote to keep it here."
                                )
                            }
                        }
                    } else {
                        items(filteredQuotes, key = { it.id }) { q ->
                            val fav = progressMap[q.id]?.isFavorite == true
                            LiquidGlassCard(darkTheme = darkTheme) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UrduSafeText(
                                        text = "${if (isUrdu) q.category_title_ur else q.category_title_en} · #${q.id}",
                                        color = accentPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(
                                            onClick = {
                                                val speech = if (isUrdu) "${q.quote_ur}. ${q.humdam_comment_ur}" else "${q.quote_en}. ${q.humdam_comment_en}"
                                                accessibilityHelper.speak(speech, preferUrdu = isUrdu)
                                            }
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = if (isUrdu) "سنیں" else "Listen"
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavoriteQuote(q.id) }) {
                                            Icon(
                                                imageVector = if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = if (isUrdu) "محفوظ کریں" else "Save",
                                                tint = if (fav) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                UrduSafeText(
                                    text = if (isUrdu) q.quote_ur else q.quote_en,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = HumdamSpacing.sm),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                )
                                UrduSafeText(
                                    text = if (isUrdu) q.humdam_comment_ur else q.humdam_comment_en,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(HumdamSpacing.lg)) }
                }
            }
        }
    }
}
