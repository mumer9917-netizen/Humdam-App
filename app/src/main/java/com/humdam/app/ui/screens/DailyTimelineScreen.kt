package com.humdam.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.DiaryEntryEntity
import com.humdam.app.data.ExerciseItem
import com.humdam.app.data.ExerciseLogEntity
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.MoodEntryEntity
import com.humdam.app.data.TimelineEventEntity
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.util.Phase2Analytics
import com.humdam.app.util.TimelineSourceType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

private enum class TimelineFilter {
    ALL, MOOD, DIARY_VOICE, EXERCISES, CHECKINS, EVENTS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTimelineScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    diaryEntries: List<DiaryEntryEntity>,
    moodEntries: List<MoodEntryEntity>,
    exerciseLogs: List<ExerciseLogEntity>,
    conversationHistory: List<ConversationHistoryEntity>,
    customEvents: List<TimelineEventEntity>,
    exercises: List<ExerciseItem>,
    onSaveCustomEvent: (TimelineEventEntity) -> Unit,
    onUpdateCustomEvent: (TimelineEventEntity) -> Unit,
    onDeleteCustomEvent: (TimelineEventEntity) -> Unit,
    onDeleteMoodEntry: (MoodEntryEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette)
    val today = remember { LocalDate.now() }

    var selectedDate by remember { mutableStateOf(today) }
    var activeFilter by remember { mutableStateOf(TimelineFilter.ALL) }
    var banner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    var showEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<TimelineEventEntity?>(null) }
    var titleDraft by remember { mutableStateOf("") }
    var descDraft by remember { mutableStateOf("") }
    var categoryDraft by remember { mutableStateOf("custom") } // "custom" | "important"
    var eventHour by remember { mutableIntStateOf(LocalTime.now().hour) }
    var eventMinute by remember { mutableIntStateOf(LocalTime.now().minute) }

    var deleteEventTarget by remember { mutableStateOf<TimelineEventEntity?>(null) }
    var deleteMoodTarget by remember { mutableStateOf<MoodEntryEntity?>(null) }

    val exercisesById = remember(exercises) { exercises.associateBy { it.id } }

    val allItemsForDay = remember(
        selectedDate,
        diaryEntries,
        moodEntries,
        exerciseLogs,
        conversationHistory,
        customEvents,
        exercisesById
    ) {
        Phase2Analytics.buildDailyTimeline(
            dateIso = selectedDate.toString(),
            diaryEntries = diaryEntries,
            moodEntries = moodEntries,
            exerciseLogs = exerciseLogs,
            conversationHistory = conversationHistory,
            customEvents = customEvents,
            exercisesById = exercisesById
        )
    }

    val filteredItems = remember(allItemsForDay, activeFilter) {
        allItemsForDay.filter { item ->
            when (activeFilter) {
                TimelineFilter.ALL -> true
                TimelineFilter.MOOD -> item.sourceType == TimelineSourceType.MOOD
                TimelineFilter.DIARY_VOICE -> item.sourceType == TimelineSourceType.DIARY || item.sourceType == TimelineSourceType.VOICE_NOTE
                TimelineFilter.EXERCISES -> item.sourceType == TimelineSourceType.EXERCISE
                TimelineFilter.CHECKINS -> item.sourceType == TimelineSourceType.CHECK_IN
                TimelineFilter.EVENTS -> item.sourceType == TimelineSourceType.CUSTOM_EVENT || item.sourceType == TimelineSourceType.IMPORTANT_EVENT
            }
        }
    }

    fun openAddEventDialog(eventToEdit: TimelineEventEntity? = null) {
        editingEvent = eventToEdit
        if (eventToEdit != null) {
            titleDraft = eventToEdit.title
            descDraft = eventToEdit.description
            categoryDraft = eventToEdit.category
            val lt = Instant.ofEpochMilli(eventToEdit.timestamp).atZone(ZoneId.systemDefault()).toLocalTime()
            eventHour = lt.hour
            eventMinute = lt.minute
        } else {
            titleDraft = ""
            descDraft = ""
            categoryDraft = "custom"
            val nowTime = LocalTime.now()
            eventHour = nowTime.hour
            eventMinute = nowTime.minute
        }
        showEventDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.lg)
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
                    text = if (isUrdu) "روزانہ ٹائم لائن" else "Daily Timeline",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "ڈائری، موڈ، ورزش، چیک ان اور اہم ذاتی واقعات ایک جگہ"
                    } else {
                        "Chronological view unifying diary, mood, exercises & custom events"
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

        // Date Navigation & Add Event Bar
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = if (isUrdu) "پچھلا دن" else "Previous day")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    UrduSafeText(
                        text = when (selectedDate) {
                            today -> if (isUrdu) "آج · ${selectedDate}" else "Today · $selectedDate"
                            today.minusDays(1) -> if (isUrdu) "گزشتہ کل · $selectedDate" else "Yesterday · $selectedDate"
                            else -> selectedDate.toString()
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    UrduSafeText(
                        text = if (isUrdu) "${allItemsForDay.size} سرگرمیاں" else "${allItemsForDay.size} activities logged",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentPrimary
                    )
                }
                IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = if (isUrdu) "اگلا دن" else "Next day")
                }
            }

            Spacer(Modifier.height(HumdamSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "تاریخ منتخب کریں" else "Pick Date",
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> selectedDate = LocalDate.of(y, m + 1, d) },
                            selectedDate.year,
                            selectedDate.monthValue - 1,
                            selectedDate.dayOfMonth
                        ).show()
                    },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.CalendarMonth,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isUrdu) "نیا واقعہ شامل کریں" else "Add Event",
                    onClick = { openAddEventDialog(null) },
                    accentPalette = accentPalette,
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xs)
            ) {
                listOf(
                    TimelineFilter.ALL to (if (isUrdu) "سب" else "All"),
                    TimelineFilter.MOOD to (if (isUrdu) "موڈ" else "Mood"),
                    TimelineFilter.DIARY_VOICE to (if (isUrdu) "ڈائری" else "Diary & Voice"),
                    TimelineFilter.EXERCISES to (if (isUrdu) "ورزش" else "Exercise"),
                    TimelineFilter.CHECKINS to (if (isUrdu) "چیک ان" else "Check-Ins"),
                    TimelineFilter.EVENTS to (if (isUrdu) "ذاتی واقعات" else "Events")
                ).forEach { (flt, lbl) ->
                    LiquidGlassChip(
                        label = lbl,
                        selected = activeFilter == flt,
                        onClick = { activeFilter = flt },
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                }
            }
        }

        // Chronological Feed
        if (filteredItems.isEmpty()) {
            LiquidGlassEmptyState(
                darkTheme = darkTheme,
                icon = Icons.Rounded.Timeline,
                title = if (isUrdu) "اس تاریخ کے لیے کوئی سرگرمی نہیں" else "Quiet day on your timeline",
                message = if (isUrdu) {
                    "اس دن کی کوئی اہم بات، ملاقات یا ذاتی سرگرمی شامل کرنے کے لیے نیچے بٹن دبائیں۔"
                } else {
                    "Nothing matched this date filter yet. Add an important or custom event to track your day."
                }
            )
            LiquidGlassButton(
                text = if (isUrdu) "اس دن کا نیا واقعہ شامل کریں" else "Add Custom or Important Event",
                onClick = { openAddEventDialog(null) },
                accentPalette = accentPalette,
                icon = Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)) {
                filteredItems.forEach { item ->
                    val (badgeColor, badgeIcon, badgeLabel) = when (item.sourceType) {
                        TimelineSourceType.MOOD -> Triple(if (darkTheme) HumdamColors.SoftLavender else HumdamColors.DeepPlum, Icons.Rounded.Mood, if (isUrdu) "موڈ" else "Mood")
                        TimelineSourceType.DIARY -> Triple(Color(0xFF9B82C4), Icons.Rounded.Book, if (isUrdu) "ڈائری" else "Diary")
                        TimelineSourceType.VOICE_NOTE -> Triple(Color(0xFFD66D92), Icons.Rounded.Mic, if (isUrdu) "صوتی نوٹ" else "Voice Note")
                        TimelineSourceType.EXERCISE -> Triple(if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep, Icons.Rounded.AccessibilityNew, if (isUrdu) "ورزش" else "Exercise")
                        TimelineSourceType.CHECK_IN -> Triple(accentPrimary, Icons.Rounded.Forum, if (isUrdu) "چیک ان" else "Check-In")
                        TimelineSourceType.IMPORTANT_EVENT -> Triple(Color(0xFFD99A3B), Icons.Rounded.Star, if (isUrdu) "اہم واقعہ" else "Important")
                        TimelineSourceType.CUSTOM_EVENT -> Triple(if (darkTheme) HumdamColors.SageMint else Color(0xFF3C7A68), Icons.Rounded.Event, if (isUrdu) "ذاتی واقعہ" else "Custom Event")
                    }

                    LiquidGlassCard(darkTheme = darkTheme) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(badgeColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(20.dp))
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = Phase2Analytics.formatEpochTime(item.timestamp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(badgeColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            UrduSafeText(
                                                text = badgeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = badgeColor
                                            )
                                        }
                                    }

                                    item.editableEvent?.let { ev ->
                                        Row {
                                            IconButton(
                                                onClick = { openAddEventDialog(ev) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Edit, contentDescription = if (isUrdu) "ترمیم" else "Edit", tint = accentPrimary, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(
                                                onClick = { deleteEventTarget = ev },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    } ?: item.editableMood?.let { moodRow ->
                                        IconButton(
                                            onClick = { deleteMoodTarget = moodRow },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                UrduSafeText(
                                    text = if (isUrdu) item.titleUr else item.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                UrduSafeText(
                                    text = if (isUrdu) item.descriptionUr else item.descriptionEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    if (showEventDialog) {
        AlertDialog(
            onDismissRequest = { showEventDialog = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(
                    text = if (editingEvent != null) {
                        if (isUrdu) "واقعہ میں ترمیم" else "Edit Timeline Event"
                    } else {
                        if (isUrdu) "نیا واقعہ شامل کریں" else "Add Timeline Event"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                        LiquidGlassChip(
                            label = if (isUrdu) "ذاتی سرگرمی" else "Custom Event",
                            selected = categoryDraft == "custom",
                            onClick = { categoryDraft = "custom" },
                            darkTheme = darkTheme,
                            accentPalette = accentPalette
                        )
                        LiquidGlassChip(
                            label = if (isUrdu) "اہم واقعہ" else "Important Event",
                            selected = categoryDraft == "important",
                            onClick = { categoryDraft = "important" },
                            darkTheme = darkTheme,
                            accentPalette = accentPalette
                        )
                    }
                    LiquidGlassTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        label = if (isUrdu) "عنوان (مثلاً: ڈاکٹر سے ملاقات / فیملی کال)" else "Title (e.g., Doctor visit, Family call)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    LiquidGlassTextField(
                        value = descDraft,
                        onValueChange = { descDraft = it },
                        label = if (isUrdu) "تفصیل (اختیاری)" else "Description (optional)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    LiquidGlassOutlinedButton(
                        text = String.format(
                            Locale.ENGLISH,
                            "%s: %d:%02d %s",
                            if (isUrdu) "وقت" else "Time",
                            if (eventHour % 12 == 0) 12 else eventHour % 12,
                            eventMinute,
                            if (eventHour < 12) "AM" else "PM"
                        ),
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min ->
                                    eventHour = h
                                    eventMinute = min
                                },
                                eventHour,
                                eventMinute,
                                false
                            ).show()
                        },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = titleDraft.isNotBlank(),
                    onClick = {
                        val ts = Phase2Analytics.combineDateAndTimeEpoch(
                            dateIso = selectedDate.toString(),
                            hour = eventHour,
                            minute = eventMinute
                        )
                        val existing = editingEvent
                        if (existing != null) {
                            onUpdateCustomEvent(
                                existing.copy(
                                    title = titleDraft.trim(),
                                    description = descDraft.trim(),
                                    category = categoryDraft,
                                    timestamp = ts
                                )
                            )
                            banner = HumdamBannerTone.SUCCESS to if (isUrdu) "واقعہ اپ ڈیٹ ہو گیا۔" else "Timeline event updated."
                        } else {
                            onSaveCustomEvent(
                                TimelineEventEntity(
                                    dateIso = selectedDate.toString(),
                                    timestamp = ts,
                                    title = titleDraft.trim(),
                                    description = descDraft.trim(),
                                    category = categoryDraft
                                )
                            )
                            banner = HumdamBannerTone.SUCCESS to if (isUrdu) "واقعہ ٹائم لائن میں شامل ہو گیا۔" else "Event added to your daily timeline."
                        }
                        showEventDialog = false
                    }
                ) {
                    UrduSafeText(if (isUrdu) "محفوظ" else "Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEventDialog = false }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    deleteEventTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteEventTarget = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "واقعہ حذف کریں؟" else "Delete Timeline Event?", fontWeight = FontWeight.Bold) },
            text = { UrduSafeText(target.title) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCustomEvent(target)
                        deleteEventTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "حذف کریں" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteEventTarget = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    deleteMoodTarget?.let { moodRow ->
        AlertDialog(
            onDismissRequest = { deleteMoodTarget = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "موڈ اندراج حذف کریں؟" else "Delete Mood Check-In?", fontWeight = FontWeight.Bold) },
            text = { UrduSafeText(if (isUrdu) "یہ موڈ ریکارڈ ٹائم لائن اور ہسٹری سے ہٹ جائے گا۔" else "Remove this mood check-in from timeline and history?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMoodEntry(moodRow)
                        deleteMoodTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "حذف کریں" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMoodTarget = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}
