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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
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
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassEmptyState
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassProgressBar
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LtrIsolated
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.util.Phase2Analytics
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalDate
import java.util.Locale

private enum class VoiceRecState {
    IDLE, RECORDING, PAUSED, READY_TO_SAVE
}

private fun formatVoiceMmSs(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return String.format(Locale.ENGLISH, "%02d:%02d", safe / 60, safe % 60)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartVoiceDiaryScreen(
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    reducedMotion: Boolean,
    diaryEntries: List<DiaryEntryEntity>,
    onSaveVoiceEntry: (DiaryEntryEntity) -> Unit,
    onUpdateVoiceEntry: (DiaryEntryEntity) -> Unit,
    onDeleteVoiceEntry: (DiaryEntryEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette)
    val todayIso = remember { LocalDate.now().toString() }
    val yesterdayIso = remember { LocalDate.now().minusDays(1).toString() }

    val voiceEntries = remember(diaryEntries) {
        diaryEntries.filter { !it.voiceFilePath.isNullOrBlank() }
    }

    var recState by remember { mutableStateOf(VoiceRecState.IDLE) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var recordedFilePath by remember { mutableStateOf<String?>(null) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }

    var titleDraft by remember { mutableStateOf("") }
    var descDraft by remember { mutableStateOf("") }
    var transcriptDraft by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingEntryId by remember { mutableStateOf<Long?>(null) }
    var playingDraftPreview by remember { mutableStateOf(false) }
    var playPosSec by remember { mutableIntStateOf(0) }
    var playTotalSec by remember { mutableIntStateOf(0) }

    var showMicPermissionDialog by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<DiaryEntryEntity?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var editTranscript by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<DiaryEntryEntity?>(null) }
    var statusBanner by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    val pulse = rememberInfiniteTransition(label = "smartVoiceBars")
    val animHeight by pulse.animateFloat(
        initialValue = 8f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
        label = "smartVoiceBar"
    )
    val levelBarH = when {
        recState != VoiceRecState.RECORDING -> 6f
        reducedMotion -> 15f
        else -> animHeight
    }

    val latestMediaRecorder by rememberUpdatedState(mediaRecorder)
    val latestActivePlayer by rememberUpdatedState(activePlayer)
    val latestUnsavedVoicePath by rememberUpdatedState(recordedFilePath)

    DisposableEffect(Unit) {
        onDispose {
            runCatching { latestMediaRecorder?.stop() }
            runCatching { latestMediaRecorder?.release() }
            runCatching { latestActivePlayer?.stop() }
            runCatching { latestActivePlayer?.release() }
            latestUnsavedVoicePath?.let { orphanPath ->
                runCatching { File(orphanPath).delete() }
            }
        }
    }

    LaunchedEffect(recState) {
        while (recState == VoiceRecState.RECORDING) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    LaunchedEffect(playingEntryId, playingDraftPreview) {
        while (playingEntryId != null || playingDraftPreview) {
            activePlayer?.let { mp ->
                runCatching {
                    playPosSec = (mp.currentPosition / 1000).coerceAtLeast(0)
                    playTotalSec = (mp.duration / 1000).coerceAtLeast(1)
                }
            }
            delay(250L)
        }
        playPosSec = 0
        playTotalSec = 0
    }

    fun stopPlayback() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
        playingEntryId = null
        playingDraftPreview = false
        playPosSec = 0
        playTotalSec = 0
    }

    fun togglePlayback(filePath: String, entryId: Long?, isDraft: Boolean) {
        val alreadyPlayingThis = if (isDraft) playingDraftPreview else (playingEntryId == entryId && entryId != null)
        if (alreadyPlayingThis) {
            stopPlayback()
            return
        }
        stopPlayback()
        val f = File(filePath)
        if (!f.exists()) {
            statusBanner = HumdamBannerTone.WARNING to if (isUrdu) {
                "صوتی فائل ڈیوائس پر موجود نہیں ہے۔"
            } else {
                "Audio file could not be found on local storage."
            }
            return
        }
        runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(f.absolutePath)
                prepare()
                start()
                setOnCompletionListener {
                    stopPlayback()
                }
            }
            activePlayer = mp
            playingDraftPreview = isDraft
            playingEntryId = entryId
            playTotalSec = (mp.duration / 1000).coerceAtLeast(1)
        }.onFailure {
            stopPlayback()
            statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                "آواز چلانے میں مسئلہ پیش آیا۔"
            } else {
                "Unable to play this voice recording."
            }
        }
    }

    fun discardUnsavedVoice() {
        stopPlayback()
        runCatching { mediaRecorder?.stop() }
        runCatching { mediaRecorder?.release() }
        mediaRecorder = null
        recordedFilePath?.let { p -> runCatching { File(p).delete() } }
        recordedFilePath = null
        elapsedSec = 0
        titleDraft = ""
        descDraft = ""
        transcriptDraft = ""
        recState = VoiceRecState.IDLE
    }

    fun beginRecording() {
        stopPlayback()
        recordedFilePath?.let { runCatching { File(it).delete() } }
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
            mediaRecorder = mr
            recordedFilePath = file.absolutePath
            elapsedSec = 0
            recState = VoiceRecState.RECORDING
            statusBanner = null
        }.onFailure {
            runCatching { mediaRecorder?.release() }
            mediaRecorder = null
            recordedFilePath = null
            recState = VoiceRecState.IDLE
            statusBanner = HumdamBannerTone.ERROR to if (isUrdu) {
                "مائیکروفون شروع نہ ہو سکا۔ براہ کرم آڈیو اجازت چیک کریں۔"
            } else {
                "Unable to start microphone recording on this device."
            }
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginRecording()
        } else {
            val act = context as? Activity
            val canAsk = act?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
            } ?: true
            if (!canAsk) {
                showMicPermissionDialog = true
            } else {
                statusBanner = HumdamBannerTone.WARNING to if (isUrdu) {
                    "آواز ریکارڈ کرنے کے لیے مائیک کی اجازت درکار ہے۔"
                } else {
                    "Microphone permission is required for voice recording."
                }
            }
        }
    }

    val filteredVoiceEntries = remember(voiceEntries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) voiceEntries
        else voiceEntries.filter { e ->
            e.title.contains(q, ignoreCase = true) ||
                e.content.contains(q, ignoreCase = true) ||
                e.transcriptNote.contains(q, ignoreCase = true) ||
                Phase2Analytics.toLocalDateIso(e.createdAt).contains(q)
        }
    }

    val groupedByDate = remember(filteredVoiceEntries) {
        filteredVoiceEntries.groupBy { Phase2Analytics.toLocalDateIso(it.createdAt) }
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
                onClick = {
                    stopPlayback()
                    onBack()
                },
                darkTheme = darkTheme,
                icon = Icons.AutoMirrored.Rounded.ArrowBack
            )
            Column(modifier = Modifier.weight(1f)) {
                UrduSafeText(
                    text = if (isUrdu) "اسمارٹ وائس ڈائری" else "Smart Voice Diary",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = if (isUrdu) {
                        "ریکارڈ، وقفہ، بحالی، نام تبدیلی اور تاریخ وار ترتیب"
                    } else {
                        "Record, pause, resume, rename, search & organize by date"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Strict Local Audio & STT Disclosure
        LiquidGlassInsetSurface(
            darkTheme = darkTheme,
            selected = true,
            accentColor = accentPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) {
                        "100% مقامی رازداری: آپ کی آواز صرف آپ کے فون میں محفوظ رہتی ہے۔ ہمدم میں انٹرنیٹ کی کوئی اجازت نہیں ہے—کوئی ریکارڈنگ یا تحریری نوٹ کبھی اپ لوڈ نہیں ہوتا۔"
                    } else {
                        "100% On-Device Privacy: Recordings are saved locally inside private device storage with zero internet permission. Any transcript notes stay strictly local and are never uploaded."
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        statusBanner?.let { (tone, msg) ->
            LiquidGlassStatusBanner(
                darkTheme = darkTheme,
                tone = tone,
                message = msg,
                onDismiss = { statusBanner = null }
            )
        }

        // Voice Recorder Card with Pause / Resume / Stop / Preview / Transcript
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
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = accentPrimary)
                    UrduSafeText(
                        text = when (recState) {
                            VoiceRecState.IDLE -> if (isUrdu) "نیا صوتی نوٹ ریکارڈ کریں" else "Record Voice Entry"
                            VoiceRecState.RECORDING -> if (isUrdu) "ریکارڈنگ جاری ہے..." else "Recording Live..."
                            VoiceRecState.PAUSED -> if (isUrdu) "ریکارڈنگ رکی ہوئی ہے (Pause)" else "Recording Paused"
                            VoiceRecState.READY_TO_SAVE -> if (isUrdu) "ریکارڈنگ محفوظ کرنے کے لیے تیار" else "Ready to Save"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = formatVoiceMmSs(elapsedSec),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (recState == VoiceRecState.RECORDING) Color(0xFFEF4444) else accentPrimary
                )
            }

            if (recState == VoiceRecState.RECORDING || recState == VoiceRecState.PAUSED) {
                Spacer(Modifier.height(HumdamSpacing.sm))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0.7f, 1.0f, 0.85f, 1.15f, 0.9f).forEach { factor ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .width(6.dp)
                                .height((levelBarH * factor).dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (recState == VoiceRecState.PAUSED) Color(0xFFF59E0B) else accentPrimary)
                        )
                    }
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))

            when (recState) {
                VoiceRecState.IDLE -> {
                    LiquidGlassButton(
                        text = if (isUrdu) "ریکارڈنگ شروع کریں" else "Start Recording",
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) beginRecording() else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        accentPalette = accentPalette,
                        icon = Icons.Rounded.Mic,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                VoiceRecState.RECORDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "وقفہ (Pause)" else "Pause",
                            onClick = {
                                runCatching {
                                    mediaRecorder?.pause()
                                    recState = VoiceRecState.PAUSED
                                }.onFailure {
                                    statusBanner = HumdamBannerTone.WARNING to if (isUrdu) {
                                        "اس ڈیوائس پر وقفہ دستیاب نہیں"
                                    } else {
                                        "Pause is unsupported on this hardware"
                                    }
                                }
                            },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Pause,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = if (isUrdu) "مکمل کریں" else "Stop & Preview",
                            onClick = {
                                runCatching { mediaRecorder?.stop() }
                                runCatching { mediaRecorder?.release() }
                                mediaRecorder = null
                                recState = VoiceRecState.READY_TO_SAVE
                            },
                            accentPalette = accentPalette,
                            icon = Icons.Rounded.Stop,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                VoiceRecState.PAUSED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassButton(
                            text = if (isUrdu) "دوبارہ جاری رکھیں" else "Resume",
                            onClick = {
                                runCatching {
                                    mediaRecorder?.resume()
                                    recState = VoiceRecState.RECORDING
                                }
                            },
                            accentPalette = accentPalette,
                            icon = Icons.Rounded.PlayArrow,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "مکمل کریں" else "Finish",
                            onClick = {
                                runCatching { mediaRecorder?.stop() }
                                runCatching { mediaRecorder?.release() }
                                mediaRecorder = null
                                recState = VoiceRecState.READY_TO_SAVE
                            },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Stop,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                VoiceRecState.READY_TO_SAVE -> {
                    val path = recordedFilePath
                    if (!path.isNullOrBlank()) {
                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassOutlinedButton(
                                    text = if (playingDraftPreview) (if (isUrdu) "روکیں" else "Pause") else (if (isUrdu) "پریویو سنیں" else "Play Preview"),
                                    onClick = { togglePlayback(path, null, isDraft = true) },
                                    darkTheme = darkTheme,
                                    icon = if (playingDraftPreview) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                                )
                                Text(
                                    text = if (playingDraftPreview) {
                                        "${formatVoiceMmSs(playPosSec)} / ${formatVoiceMmSs(playTotalSec.coerceAtLeast(elapsedSec))}"
                                    } else {
                                        formatVoiceMmSs(elapsedSec)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (playingDraftPreview) {
                                Spacer(Modifier.height(6.dp))
                                val prog = (playPosSec.toFloat() / playTotalSec.coerceAtLeast(1)).coerceIn(0f, 1f)
                                LiquidGlassProgressBar(
                                    progress = prog,
                                    accentPalette = accentPalette,
                                    darkTheme = darkTheme,
                                    reducedMotion = reducedMotion
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        label = if (isUrdu) "صوتی نوٹ کا عنوان (اختیاری)" else "Title (optional)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = descDraft,
                        onValueChange = { descDraft = it },
                        label = if (isUrdu) "مختصر تفصیل (اختیاری)" else "Description / Context (optional)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    LiquidGlassTextField(
                        value = transcriptDraft,
                        onValueChange = { transcriptDraft = it },
                        label = if (isUrdu) "مقامی تحریری خلاصہ (صرف ڈیوائس پر، کوئی انٹرنیٹ نہیں)" else "Local Transcript Note (on-device only, optional)",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(Modifier.height(HumdamSpacing.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "ضائع کریں" else "Discard",
                            onClick = { discardUnsavedVoice() },
                            darkTheme = darkTheme,
                            icon = Icons.Rounded.Delete,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = if (isUrdu) "محفوظ کریں" else "Save Voice Diary",
                            onClick = {
                                val finalPath = recordedFilePath ?: return@LiquidGlassButton
                                onSaveVoiceEntry(
                                    DiaryEntryEntity(
                                        title = titleDraft.trim().ifBlank {
                                            if (isUrdu) "صوتی پیغام · $todayIso" else "Voice Note · $todayIso"
                                        },
                                        content = descDraft.trim(),
                                        mood = "calm",
                                        voiceFilePath = finalPath,
                                        durationSec = elapsedSec.coerceAtLeast(1),
                                        transcriptNote = transcriptDraft.trim()
                                    )
                                )
                                stopPlayback()
                                recordedFilePath = null
                                elapsedSec = 0
                                titleDraft = ""
                                descDraft = ""
                                transcriptDraft = ""
                                recState = VoiceRecState.IDLE
                                statusBanner = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                    "صوتی نوٹ محفوظ ہو گیا۔"
                                } else {
                                    "Voice note saved locally to your archive."
                                }
                            },
                            accentPalette = accentPalette,
                            icon = Icons.Rounded.Save,
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                }
            }
        }

        // Search Bar
        LiquidGlassTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = if (isUrdu) "عنوان، تفصیل، تاریخ یا خلاصے سے تلاش کریں..." else "Search recordings by title, date, or note...",
            darkTheme = darkTheme,
            accentPalette = accentPalette,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
        )

        // Date-grouped Voice Archive
        if (groupedByDate.isEmpty()) {
            LiquidGlassEmptyState(
                darkTheme = darkTheme,
                icon = Icons.Rounded.Mic,
                title = if (isUrdu) "ابھی تک کوئی صوتی نوٹ نہیں" else "No voice notes saved yet",
                message = if (isUrdu) {
                    "اوپر ریکارڈنگ شروع کریں۔ آپ وقفہ (Pause)، بحالی (Resume)، نام تبدیلی اور تلاش سب استعمال کر سکتے ہیں۔"
                } else {
                    "Start your first recording above. You can pause/resume live, add transcripts locally, and rename anytime."
                }
            )
        } else {
            groupedByDate.forEach { (dateIso, entriesForDate) ->
                val dateHeading = when (dateIso) {
                    todayIso -> if (isUrdu) "آج · $dateIso" else "Today · $dateIso"
                    yesterdayIso -> if (isUrdu) "گزشتہ کل · $dateIso" else "Yesterday · $dateIso"
                    else -> dateIso
                }

                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    UrduSafeText(
                        text = dateHeading,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )

                    entriesForDate.forEach { entry ->
                        val isPlaying = playingEntryId == entry.id
                        LiquidGlassCard(darkTheme = darkTheme) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    UrduSafeText(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${Phase2Analytics.formatEpochTime(entry.createdAt)} · ${formatVoiceMmSs(entry.durationSec)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingTarget = entry
                                            editTitle = entry.title
                                            editDesc = entry.content
                                            editTranscript = entry.transcriptNote
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = if (isUrdu) "نام یا تفصیل بدلیں" else "Rename / Edit", tint = accentPrimary)
                                    }
                                    IconButton(onClick = { deleteTarget = entry }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = if (isUrdu) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            if (entry.content.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                UrduSafeText(text = entry.content, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (entry.transcriptNote.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                                    UrduSafeText(
                                        text = if (isUrdu) "مقامی تحریر: ${entry.transcriptNote}" else "Local transcript: ${entry.transcriptNote}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(HumdamSpacing.sm))
                            val path = entry.voiceFilePath.orEmpty()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassButton(
                                    text = if (isPlaying) (if (isUrdu) "روکیں" else "Pause") else (if (isUrdu) "سنیں" else "Play"),
                                    onClick = { togglePlayback(path, entry.id, isDraft = false) },
                                    accentPalette = accentPalette,
                                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    val total = if (isPlaying) playTotalSec.coerceAtLeast(1) else entry.durationSec.coerceAtLeast(1)
                                    val pos = if (isPlaying) playPosSec else 0
                                    LiquidGlassProgressBar(
                                        progress = (pos.toFloat() / total).coerceIn(0f, 1f),
                                        accentPalette = accentPalette,
                                        darkTheme = darkTheme,
                                        reducedMotion = reducedMotion
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    LtrIsolated {
                                        Text(
                                            text = "${formatVoiceMmSs(pos)} / ${formatVoiceMmSs(total)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    editingTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "صوتی نوٹ کا نام اور تفصیل بدلیں" else "Rename & Edit Voice Note", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    LiquidGlassTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = if (isUrdu) "عنوان" else "Title",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette
                    )
                    LiquidGlassTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = if (isUrdu) "تفصیل" else "Description",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                    LiquidGlassTextField(
                        value = editTranscript,
                        onValueChange = { editTranscript = it },
                        label = if (isUrdu) "مقامی تحریری خلاصہ" else "Local Transcript Note",
                        darkTheme = darkTheme,
                        accentPalette = accentPalette,
                        singleLine = false,
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = editTitle.isNotBlank(),
                    onClick = {
                        onUpdateVoiceEntry(
                            target.copy(
                                title = editTitle.trim(),
                                content = editDesc.trim(),
                                transcriptNote = editTranscript.trim()
                            )
                        )
                        editingTarget = null
                    }
                ) {
                    UrduSafeText(if (isUrdu) "محفوظ" else "Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    deleteTarget?.let { victim ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "صوتی نوٹ حذف کریں؟" else "Delete Voice Recording?", fontWeight = FontWeight.Bold) },
            text = { UrduSafeText(victim.title) },
            confirmButton = {
                Button(
                    onClick = {
                        if (playingEntryId == victim.id) stopPlayback()
                        victim.voiceFilePath?.let { p -> runCatching { File(p).delete() } }
                        onDeleteVoiceEntry(victim)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "حذف کریں" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    if (showMicPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showMicPermissionDialog = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "مائیکروفون اجازت درکار ہے" else "Microphone Permission Needed", fontWeight = FontWeight.Bold) },
            text = {
                UrduSafeText(
                    if (isUrdu) {
                        "وائس ڈائری ریکارڈ کرنے کے لیے براہ کرم اینڈرائیڈ ایپ سیٹنگز سے مائیکروفون کی اجازت دیں۔"
                    } else {
                        "Please allow Microphone access in Android App Settings to record offline voice diary entries."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMicPermissionDialog = false
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            )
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
}
