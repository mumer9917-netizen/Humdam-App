package com.humdam.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.DiaryEntryEntity
import com.humdam.app.data.LanguageMode
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressBar
import com.humdam.app.ui.theme.LiquidGlassSectionHeader
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DIARY_MOOD_OPTIONS = listOf(
    Triple("calm", "Calm", "پرسکون"),
    Triple("hopeful", "Hopeful", "پرامید"),
    Triple("tired", "Tired", "تھکا ہوا"),
    Triple("heavy", "Heavy", "بوجھل دل"),
    Triple("grateful", "Grateful", "شکرگزار")
)

private val JOURNAL_PROMPTS = listOf(
    "What small moment brought a tiny smile or relief to your day?" to "آج کون سی چھوٹی بات آپ کے چہرے پر ہلکی سی مسکراہٹ لائی؟",
    "If you were chatting with a close friend over tea right now, what would you share?" to "اگر آپ اپنے کسی اچھے دوست سے ابھی چائے پر بات کر رہے ہوتے تو کیا کہتے؟",
    "Which quiet moment from today would you like to remember?" to "آج کے دن کا کون سا لمحہ آپ پرسکون ہو کر یاد رکھنا چاہیں گے؟",
    "What is one kind, simple promise you can make to yourself for tomorrow?" to "کل کے لیے خود سے کوئی آسان اور پیارا سا وعدہ کریں۔"
)

private fun moodBadgeColors(mood: String, darkTheme: Boolean): Pair<Color, Color> = when (mood) {
    "hopeful" -> if (darkTheme) {
        HumdamColors.SageMint.copy(alpha = 0.22f) to HumdamColors.SageMint
    } else {
        HumdamColors.SageMint.copy(alpha = 0.28f) to HumdamColors.SageMintDeep
    }
    "tired" -> if (darkTheme) {
        Color(0xFFD49A42).copy(alpha = 0.22f) to Color(0xFFF3C677)
    } else {
        Color(0xFFD49A42).copy(alpha = 0.18f) to Color(0xFF8A580E)
    }
    "heavy" -> if (darkTheme) {
        HumdamColors.SoftLavender.copy(alpha = 0.22f) to HumdamColors.SoftLavender
    } else {
        HumdamColors.DeepPlum.copy(alpha = 0.14f) to HumdamColors.DeepPlum
    }
    "grateful" -> if (darkTheme) {
        Color(0xFFE07A96).copy(alpha = 0.22f) to Color(0xFFF6B2C5)
    } else {
        Color(0xFFB84A6A).copy(alpha = 0.16f) to Color(0xFF8E2A49)
    }
    else -> if (darkTheme) {
        HumdamColors.SoftLavender.copy(alpha = 0.18f) to HumdamColors.DarkTextPrimary
    } else {
        HumdamColors.SageMint.copy(alpha = 0.22f) to HumdamColors.DeepPlum
    }
}

private fun formatDurationMmSs(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.ENGLISH, "%02d:%02d", m, s)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    reducedMotion: Boolean = false,
    entries: List<DiaryEntryEntity>,
    fabAction: String? = null,
    fabNonce: Int = 0,
    onSaveEntry: (DiaryEntryEntity) -> Unit,
    onUpdateEntry: (DiaryEntryEntity) -> Unit,
    onDeleteEntry: (DiaryEntryEntity) -> Unit
) {
    val context = LocalContext.current
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette)

    var showComposer by remember { mutableStateOf(entries.isEmpty() || fabNonce > 0) }
    var promptIdx by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("calm") }
    var editingEntry by remember { mutableStateOf<DiaryEntryEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<DiaryEntryEntity?>(null) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showMicPermissionDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var moodFilter by remember { mutableStateOf("all") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingElapsedSec by remember { mutableIntStateOf(0) }
    var recordedPath by remember { mutableStateOf<String?>(null) }
    var recordStartMs by remember { mutableLongStateOf(0L) }
    var recordedDurationSec by remember { mutableIntStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }

    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingEntryId by remember { mutableStateOf<Long?>(null) }
    var playingUnsavedPreview by remember { mutableStateOf(false) }
    var playbackPosSec by remember { mutableIntStateOf(0) }
    var playbackTotalSec by remember { mutableIntStateOf(0) }

    val pulse = rememberInfiniteTransition(label = "voiceBars")
    val animatedBarHeight by pulse.animateFloat(
        initialValue = 8f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "barAnim"
    )
    val barHeight = if (reducedMotion) 14f else animatedBarHeight

    val latestRecorder by rememberUpdatedState(recorder)
    val latestActivePlayer by rememberUpdatedState(activePlayer)
    val latestUnsavedPath by rememberUpdatedState(recordedPath)

    DisposableEffect(Unit) {
        onDispose {
            runCatching { latestRecorder?.stop() }
            runCatching { latestRecorder?.release() }
            runCatching { latestActivePlayer?.stop() }
            runCatching { latestActivePlayer?.release() }
            latestUnsavedPath?.let { orphanPath ->
                runCatching { File(orphanPath).delete() }
            }
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingElapsedSec = 0
            while (isRecording) {
                delay(1000L)
                recordingElapsedSec += 1
            }
        } else {
            recordingElapsedSec = 0
        }
    }

    LaunchedEffect(playingEntryId, playingUnsavedPreview) {
        while (playingEntryId != null || playingUnsavedPreview) {
            val mp = activePlayer
            if (mp != null) {
                runCatching {
                    playbackPosSec = (mp.currentPosition / 1000).coerceAtLeast(0)
                    playbackTotalSec = (mp.duration / 1000).coerceAtLeast(1)
                }
            }
            delay(250L)
        }
        playbackPosSec = 0
        playbackTotalSec = 0
    }

    fun stopActivePlayback() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
        playingEntryId = null
        playingUnsavedPreview = false
        playbackPosSec = 0
        playbackTotalSec = 0
    }

    fun cleanupUnsavedVoice() {
        if (playingUnsavedPreview) stopActivePlayback()
        recordedPath?.let { path ->
            runCatching { File(path).delete() }
        }
        recordedPath = null
        recordStartMs = 0L
        recordedDurationSec = 0
    }

    fun resetComposerClean() {
        if (isRecording) {
            runCatching { recorder?.stop() }
            runCatching { recorder?.release() }
            recorder = null
            isRecording = false
        }
        cleanupUnsavedVoice()
        editingEntry = null
        title = ""
        content = ""
        selectedMood = "calm"
        showComposer = false
    }

    val hasUnsavedDraft = if (editingEntry != null) {
        title != editingEntry?.title || content != editingEntry?.content || selectedMood != editingEntry?.mood
    } else {
        title.isNotBlank() || content.isNotBlank() || recordedPath != null || isRecording
    }

    fun beginRecording() {
        stopActivePlayback()
        cleanupUnsavedVoice()
        runCatching {
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "humdam_voice_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            recordedPath = file.absolutePath
            recordStartMs = System.currentTimeMillis()
            recordedDurationSec = 0
            isRecording = true
            statusBanner = null
        }.onFailure {
            runCatching { recorder?.release() }
            recorder = null
            recordedPath = null
            isRecording = false
            statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                "مائیکروفون دستیاب نہیں ہے۔ براہ کرم آڈیو کی اجازت چیک کریں۔"
            } else {
                "Unable to start voice recording on this device."
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginRecording()
        } else {
            val activity = context as? Activity
            val canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
            } ?: true
            if (!canAskAgain) {
                showMicPermissionDialog = true
            } else {
                statusBanner = HumdamBannerTone.WARNING to if (isUrdu) {
                    "آواز ریکارڈ کرنے کے لیے مائیک کی اجازت درکار ہے"
                } else {
                    "Microphone permission is needed to record voice notes."
                }
            }
        }
    }

    LaunchedEffect(fabNonce) {
        if (fabNonce > 0) {
            showComposer = true
            if (fabAction == "voice" && editingEntry == null && !isRecording) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) beginRecording()
                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val filteredEntries = remember(entries, searchQuery, moodFilter) {
        entries.filter { e ->
            val moodOk = moodFilter == "all" || e.mood.equals(moodFilter, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                e.title.contains(searchQuery, ignoreCase = true) ||
                e.content.contains(searchQuery, ignoreCase = true)
            moodOk && queryOk
        }
    }

    val dateFormatter = remember(isUrdu) {
        SimpleDateFormat("dd MMM yyyy · hh:mm a", if (isUrdu) Locale("ur") else Locale.ENGLISH)
    }

    val currentPrompt = JOURNAL_PROMPTS[promptIdx % JOURNAL_PROMPTS.size]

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
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                LiquidGlassSectionHeader(
                    title = if (isUrdu) "ذاتی روزنامچہ اور صوتی یادداشتیں" else "Personal Diary & Voice Notes",
                    subtitle = if (isUrdu) {
                        "آپ کے خیالات اور آواز صرف آپ کے اپنے ڈیوائس میں محفوظ رہتے ہیں"
                    } else {
                        "A calm, private timeline stored strictly on your device."
                    },
                    accentColor = accentPrimary
                )
                LiquidGlassButton(
                    text = if (showComposer) {
                        if (isUrdu) "بند کریں" else "Close Editor"
                    } else {
                        if (isUrdu) "نئی تحریر لکھیں" else "New Reflection"
                    },
                    onClick = {
                        if (showComposer) {
                            if (hasUnsavedDraft) showDiscardConfirm = true
                            else resetComposerClean()
                        } else {
                            showComposer = true
                        }
                    },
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
                LiquidGlassCard(
                    darkTheme = darkTheme,
                    accentHighlight = if (editingEntry != null) accentPrimary else null
                ) {
                    if (editingEntry != null) {
                        LiquidGlassInsetSurface(
                            darkTheme = darkTheme,
                            selected = true,
                            accentColor = accentPrimary,
                            contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) "تحریر میں ترمیم جاری ہے" else "Editing saved entry",
                                    fontWeight = FontWeight.Bold,
                                    color = accentPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (hasUnsavedDraft) showDiscardConfirm = true
                                        else resetComposerClean()
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = if (isUrdu) "ترمیم منسوخ کریں" else "Cancel Edit",
                                        tint = accentPrimary
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(HumdamSpacing.sm))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UrduSafeText(
                            text = if (isUrdu) currentPrompt.second else currentPrompt.first,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(HumdamSpacing.sm))
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "نیا خیال" else "Another Prompt",
                            onClick = { promptIdx += 1 },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.AutoAwesome,
                            contentColor = accentPrimary
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = HumdamSpacing.md),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    )

                    LiquidGlassTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = if (isUrdu) "اختیاری عنوان..." else "Entry title (optional)...",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = if (isUrdu) "اپنے دل کی بات بے جھجک لکھیں..." else "Share what's on your heart...",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 4
                    )
                    Spacer(Modifier.height(HumdamSpacing.md))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        DIARY_MOOD_OPTIONS.forEach { (id, labelEn, labelUr) ->
                            LiquidGlassChip(
                                label = if (isUrdu) labelUr else labelEn,
                                selected = selectedMood == id,
                                onClick = { selectedMood = id },
                                darkTheme = darkTheme,
                                accentPalette = accentPalette,
                                showCheck = true
                            )
                        }
                    }

                    if (isRecording) {
                        Spacer(Modifier.height(HumdamSpacing.md))
                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    repeat(5) { idx ->
                                        val factor = if (idx % 2 == 0) 1f else 0.65f
                                        Box(
                                            modifier = Modifier
                                                .width(5.dp)
                                                .height((barHeight * factor).dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(accentPrimary)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    UrduSafeText(
                                        text = if (isUrdu) "آواز ریکارڈ ہو رہی ہے..." else "Recording voice note...",
                                        color = accentPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = formatDurationMmSs(recordingElapsedSec),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentPrimary
                                )
                            }
                        }
                    } else if (recordedPath != null && editingEntry == null) {
                        Spacer(Modifier.height(HumdamSpacing.md))
                        LiquidGlassInsetSurface(
                            darkTheme = darkTheme,
                            selected = true,
                            accentColor = accentPrimary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) {
                                        "وائس نوٹ تیار ہے (${formatDurationMmSs(recordedDurationSec)})"
                                    } else {
                                        "Voice note ready (${formatDurationMmSs(recordedDurationSec)})"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (playingUnsavedPreview) {
                                            stopActivePlayback()
                                        } else {
                                            val file = recordedPath?.let { File(it) }
                                            if (file != null && file.exists()) {
                                                runCatching {
                                                    stopActivePlayback()
                                                    val player = MediaPlayer().apply {
                                                        setDataSource(file.absolutePath)
                                                        setOnCompletionListener {
                                                            playingUnsavedPreview = false
                                                            playbackPosSec = 0
                                                            runCatching { release() }
                                                            activePlayer = null
                                                        }
                                                        prepare()
                                                        start()
                                                    }
                                                    activePlayer = player
                                                    playingUnsavedPreview = true
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (playingUnsavedPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isUrdu) "آواز سنیں" else "Preview Voice",
                                        tint = accentPrimary
                                    )
                                }
                                IconButton(onClick = { cleanupUnsavedVoice() }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (isUrdu) "ریکارڈنگ حذف کریں" else "Discard Recording",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (playingUnsavedPreview) {
                                val total = playbackTotalSec.coerceAtLeast(recordedDurationSec.coerceAtLeast(1))
                                Spacer(Modifier.height(HumdamSpacing.xs))
                                LiquidGlassProgressBar(
                                    progress = playbackPosSec.toFloat() / total.toFloat(),
                                    accentPalette = accentPalette,
                                    darkTheme = darkTheme,
                                    reducedMotion = reducedMotion
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.md))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editingEntry == null) {
                            LiquidGlassOutlinedButton(
                                text = when {
                                    isRecording -> if (isUrdu) "روکیں" else "Stop"
                                    recordedPath != null -> if (isUrdu) "دوبارہ" else "Re-record"
                                    else -> if (isUrdu) "وائس نوٹ" else "Record Voice"
                                },
                                onClick = {
                                    if (isRecording) {
                                        runCatching { recorder?.stop() }
                                        runCatching { recorder?.release() }
                                        recorder = null
                                        recordedDurationSec = if (recordStartMs > 0L) {
                                            ((System.currentTimeMillis() - recordStartMs) / 1000L).toInt().coerceAtLeast(1)
                                        } else recordingElapsedSec.coerceAtLeast(1)
                                        isRecording = false
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) beginRecording()
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                darkTheme = darkTheme,
                                icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        } else {
                            LiquidGlassOutlinedButton(
                                text = if (isUrdu) "منسوخ" else "Cancel",
                                onClick = {
                                    if (hasUnsavedDraft) showDiscardConfirm = true
                                    else resetComposerClean()
                                },
                                darkTheme = darkTheme,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        LiquidGlassButton(
                            text = if (editingEntry != null) {
                                if (isUrdu) "اپ ڈیٹ کریں" else "Update Entry"
                            } else {
                                if (isUrdu) "محفوظ کریں" else "Save Privately"
                            },
                            onClick = {
                                val currentEdit = editingEntry
                                if (currentEdit != null) {
                                    if (content.isNotBlank() || !currentEdit.voiceFilePath.isNullOrBlank()) {
                                        onUpdateEntry(
                                            currentEdit.copy(
                                                title = title.ifBlank { if (isUrdu) "ذاتی تحریر" else "Personal Reflection" },
                                                content = content.trim(),
                                                mood = selectedMood
                                            )
                                        )
                                        editingEntry = null
                                        title = ""
                                        content = ""
                                        selectedMood = "calm"
                                        showComposer = false
                                        statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                            "ڈائری تحریر اپ ڈیٹ ہو گئی"
                                        } else {
                                            "Diary entry updated safely."
                                        }
                                    }
                                } else if (content.isNotBlank() || recordedPath != null) {
                                    stopActivePlayback()
                                    val durationSec = if (recordedPath != null) {
                                        recordedDurationSec.coerceAtLeast(1)
                                    } else 0

                                    onSaveEntry(
                                        DiaryEntryEntity(
                                            title = title.ifBlank { if (isUrdu) "ذاتی تحریر" else "Personal Reflection" },
                                            content = content.trim(),
                                            mood = selectedMood,
                                            voiceFilePath = recordedPath,
                                            durationSec = durationSec
                                        )
                                    )
                                    title = ""
                                    content = ""
                                    recordedPath = null
                                    recordStartMs = 0L
                                    recordedDurationSec = 0
                                    showComposer = false
                                    statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                        "آپ کی تحریر محفوظ ہو گئی"
                                    } else {
                                        "Reflection saved privately on your device."
                                    }
                                }
                            },
                            accentPalette = accentPalette,
                            icon = Icons.Rounded.Save,
                            enabled = !isRecording && (
                                content.isNotBlank() ||
                                    recordedPath != null ||
                                    !(editingEntry?.voiceFilePath.isNullOrBlank())
                                ),
                            modifier = Modifier
                                .weight(1.25f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        if (entries.isNotEmpty()) {
            item {
                LiquidGlassCard(darkTheme = darkTheme) {
                    LiquidGlassTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = if (isUrdu) "اپنی ڈائری میں تلاش کریں..." else "Search your diary timeline...",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassChip(
                            label = if (isUrdu) "تمام کیفیات" else "All Moods",
                            selected = moodFilter == "all",
                            onClick = { moodFilter = "all" },
                            darkTheme = darkTheme,
                            accentPalette = accentPalette
                        )
                        DIARY_MOOD_OPTIONS.forEach { (id, labelEn, labelUr) ->
                            LiquidGlassChip(
                                label = if (isUrdu) labelUr else labelEn,
                                selected = moodFilter == id,
                                onClick = { moodFilter = id },
                                darkTheme = darkTheme,
                                accentPalette = accentPalette
                            )
                        }
                    }
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            item {
                LiquidGlassEmptyState(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Book,
                    title = if (isUrdu) "کوئی ڈائری تحریر نہیں ملی" else "Your Diary Awaits",
                    message = if (entries.isEmpty()) {
                        if (isUrdu) "ابھی تک کوئی تحریر محفوظ نہیں۔ اوپر سے نئی تحریر یا صوتی نوٹ شروع کریں۔"
                        else "No entries yet. Use the editor above whenever you feel ready to write or record."
                    } else {
                        if (isUrdu) "تلاش کے مطابق کوئی تحریر نہیں ملی۔"
                        else "No entries match your search or mood filter."
                    },
                    accentColor = accentPrimary
                )
            }
        } else {
            items(filteredEntries, key = { it.id }) { entry ->
                val formattedDate = dateFormatter.format(Date(entry.createdAt))
                val moodPair = DIARY_MOOD_OPTIONS.firstOrNull { it.first == entry.mood } ?: DIARY_MOOD_OPTIONS.first()
                val (badgeBg, badgeTxt) = moodBadgeColors(entry.mood, darkTheme)
                val isThisPlaying = playingEntryId == entry.id

                LiquidGlassCard(darkTheme = darkTheme) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                UrduSafeText(
                                    text = entry.title,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeBg)
                                        .border(1.dp, badgeTxt.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    UrduSafeText(
                                        text = if (isUrdu) moodPair.third else moodPair.second,
                                        color = badgeTxt,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    cleanupUnsavedVoice()
                                    editingEntry = entry
                                    title = entry.title
                                    content = entry.content
                                    selectedMood = entry.mood
                                    showComposer = true
                                }
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = if (isUrdu) "ترمیم" else "Edit")
                            }
                            IconButton(onClick = { deleteCandidate = entry }) {
                                Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete")
                            }
                        }
                    }

                    if (entry.content.isNotBlank()) {
                        Spacer(Modifier.height(HumdamSpacing.sm))
                        UrduSafeText(entry.content, style = MaterialTheme.typography.bodyMedium)
                    }

                    if (!entry.voiceFilePath.isNullOrBlank()) {
                        Spacer(Modifier.height(HumdamSpacing.md))
                        val durationLabel = formatDurationMmSs(entry.durationSec)
                        val activeLabel = if (isThisPlaying) {
                            "${formatDurationMmSs(playbackPosSec)} / ${formatDurationMmSs(playbackTotalSec.coerceAtLeast(entry.durationSec.coerceAtLeast(1)))}"
                        } else {
                            durationLabel
                        }
                        LiquidGlassOutlinedButton(
                            text = if (isThisPlaying) {
                                if (isUrdu) "روکیں ($activeLabel)" else "Stop ($activeLabel)"
                            } else {
                                if (isUrdu) "آواز سنیں ($durationLabel)" else "Play Voice Note ($durationLabel)"
                            },
                            onClick = {
                                if (isThisPlaying) {
                                    stopActivePlayback()
                                } else {
                                    val audioFile = File(entry.voiceFilePath)
                                    if (!audioFile.exists()) {
                                        statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                                            "صوتی فائل اس ڈیوائس پر موجود نہیں"
                                        } else {
                                            "Voice recording file is missing on this device."
                                        }
                                    } else {
                                        runCatching {
                                            stopActivePlayback()
                                            val player = MediaPlayer().apply {
                                                setDataSource(audioFile.absolutePath)
                                                setOnCompletionListener {
                                                    playingEntryId = null
                                                    playbackPosSec = 0
                                                    runCatching { release() }
                                                    activePlayer = null
                                                }
                                                prepare()
                                                start()
                                            }
                                            activePlayer = player
                                            playingEntryId = entry.id
                                            statusBanner = null
                                        }.onFailure {
                                            playingEntryId = null
                                            statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                                                "وائس نوٹ چلانے میں خرابی"
                                            } else {
                                                "Could not play voice note."
                                            }
                                        }
                                    }
                                }
                            },
                            darkTheme = darkTheme,
                            icon = if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow
                        )
                        if (isThisPlaying) {
                            val total = playbackTotalSec.coerceAtLeast(entry.durationSec.coerceAtLeast(1))
                            Spacer(Modifier.height(HumdamSpacing.sm))
                            LiquidGlassProgressBar(
                                progress = playbackPosSec.toFloat() / total.toFloat(),
                                accentPalette = accentPalette,
                                darkTheme = darkTheme,
                                reducedMotion = reducedMotion
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(HumdamSpacing.navClearance)) }
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "بغیر محفوظ تحریر بند کریں؟" else "Discard Unsaved Reflection?") },
            text = {
                UrduSafeText(
                    if (isUrdu) "ایڈیٹر بند کرنے سے آپ کا لکھا ہوا مسودہ یا وائس نوٹ ضائع ہو جائے گا۔"
                    else "Closing the editor will discard your unsaved draft or voice recording."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirm = false
                        resetComposerClean()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "ضائع کریں" else "Discard", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    UrduSafeText(if (isUrdu) "لکھتے رہیں" else "Keep Writing")
                }
            }
        )
    }

    if (showMicPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showMicPermissionDialog = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "مائیکروفون کی اجازت بند ہے" else "Microphone Permission Required") },
            text = {
                UrduSafeText(
                    if (isUrdu) "صوتی ڈائری ریکارڈ کرنے کے لیے براہ کرم ایپ سیٹنگز میں مائیکروفون کی اجازت آن کریں۔"
                    else "To record voice notes, please enable Microphone access in Android App Settings."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMicPermissionDialog = false
                        runCatching {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "سیٹنگز کھولیں" else "Open Settings", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMicPermissionDialog = false }) {
                    UrduSafeText(if (isUrdu) "بند کریں" else "Close")
                }
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "تحریر حذف کریں؟" else "Delete Diary Entry?") },
            text = {
                UrduSafeText(
                    if (isUrdu) "کیا آپ واقعی \"${target.title}\" کو مستقل طور پر مٹانا چاہتے ہیں؟"
                    else "Are you sure you want to permanently remove \"${target.title}\"?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (playingEntryId == target.id) stopActivePlayback()
                        if (editingEntry?.id == target.id) {
                            editingEntry = null
                            title = ""
                            content = ""
                        }
                        runCatching { target.voiceFilePath?.let { File(it).delete() } }
                        onDeleteEntry(target)
                        deleteCandidate = null
                        statusBanner = HumdamBannerTone.INFO to if (isUrdu) "تحریر حذف ہو گئی" else "Entry deleted."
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
