package com.humdam.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.humdam.app.data.BackupPreviewSummary
import com.humdam.app.data.ConversationHistoryEntity
import com.humdam.app.data.DailyHabitEntity
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.ExerciseLogEntity
import com.humdam.app.data.HumdamAssetsRepository
import com.humdam.app.data.HumdamDatabase
import com.humdam.app.data.HumdamPreferencesStore
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.MicroWinEntity
import com.humdam.app.data.QuoteProgressEntity
import com.humdam.app.data.ThemeMode
import com.humdam.app.data.UserPrefs
import com.humdam.app.data.clearAllLocalData
import com.humdam.app.ui.screens.ConversationHistorySheet
import com.humdam.app.ui.screens.DailyTimelineScreen
import com.humdam.app.ui.screens.DiaryScreen
import com.humdam.app.ui.screens.ExerciseScreen
import com.humdam.app.ui.screens.FutureLettersScreen
import com.humdam.app.ui.screens.HomeScreen
import com.humdam.app.ui.screens.LegalAndFeaturesScreen
import com.humdam.app.ui.screens.LegalSection
import com.humdam.app.ui.screens.MoodTrackerScreen
import com.humdam.app.ui.screens.OnboardingScreens
import com.humdam.app.ui.screens.SettingsScreen
import com.humdam.app.ui.screens.SmartVoiceDiaryScreen
import com.humdam.app.ui.screens.TrustedContactScreen
import com.humdam.app.ui.screens.WeeklyReportScreen
import com.humdam.app.ui.theme.FloatingGlassNavBar
import com.humdam.app.ui.theme.FloatingGlassTopBar
import com.humdam.app.ui.theme.FloatingNavItem
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamLogoBadge
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.HumdamTheme
import com.humdam.app.ui.theme.LiquidGlassBackground
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassFab
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LocalHumdamAccentPalette
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentButtonGradient
import com.humdam.app.ui.theme.accentDarkColor
import com.humdam.app.ui.theme.accentFillColor
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.accentReadableSparkColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.util.CheckInReplyCategory
import com.humdam.app.util.DeviceTimeManager
import com.humdam.app.util.HumdamAccessibilityHelper
import com.humdam.app.util.HumdamNotificationWorker
import com.humdam.app.util.Phase2Analytics
import com.humdam.app.util.SmartConversationEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.Locale

private enum class MainTab {
    HOME, EXERCISES, DIARY, CAPSULES
}

private enum class HubDestination {
    MOOD_TRACKER, DAILY_TIMELINE, SMART_VOICE_DIARY, WEEKLY_REPORT, TRUSTED_CONTACTS
}

class MainActivity : AppCompatActivity() {

    private var openTalkNonce by mutableIntStateOf(0)
    private var pendingTalkPeriodKey by mutableStateOf<String?>(null)

    private fun handleDeepLinkIntent(incoming: Intent?) {
        if (incoming?.getBooleanExtra(HumdamNotificationWorker.EXTRA_OPEN_TALK_CHECKIN, false) == true) {
            pendingTalkPeriodKey = incoming.getStringExtra(HumdamNotificationWorker.EXTRA_PERIOD_KEY)
            openTalkNonce += 1
            incoming.removeExtra(HumdamNotificationWorker.EXTRA_OPEN_TALK_CHECKIN)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)

        val db = HumdamDatabase.getInstance(this)
        val prefsStore = HumdamPreferencesStore(this)
        val assetsRepo = HumdamAssetsRepository(this)
        val accessibilityHelper = HumdamAccessibilityHelper(this)

        setContent {
            val loadedPrefs by prefsStore.prefsFlow.collectAsState(initial = null)
            val quotes = remember { assetsRepo.loadQuotes100() }
            val quotes365 = remember { assetsRepo.loadQuotes365() }
            val exercises = remember { assetsRepo.loadExercises() }

            var liveThemeOverride by remember { mutableStateOf<ThemeMode?>(null) }
            var liveLangOverride by remember { mutableStateOf<LanguageMode?>(null) }
            var biometricFeedback by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                prefsStore.migrateLegacyPinIfNeeded()
            }

            val prefs = loadedPrefs ?: UserPrefs()
            val effectiveTheme = liveThemeOverride ?: prefs.themeMode
            val effectiveLang = liveLangOverride ?: prefs.languageMode

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (effectiveTheme) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }
            val isRtl = effectiveLang == LanguageMode.URDU
            val biometricAvailable = remember { checkBiometricReady() }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window
                    if (window != null) {
                        val insetsController = WindowCompat.getInsetsController(window, view)
                        insetsController.isAppearanceLightStatusBars = !darkTheme
                        insetsController.isAppearanceLightNavigationBars = !darkTheme
                    }
                }
            }

            DisposableEffect(Unit) {
                accessibilityHelper.initTts(preferUrdu = isRtl)
                onDispose { accessibilityHelper.shutdown() }
            }

            HumdamTheme(
                darkTheme = darkTheme,
                isRtl = isRtl,
                accentPalette = prefs.accentPalette,
                englishFont = prefs.englishFont,
                fontScale = prefs.fontScale,
                highContrast = prefs.highContrast
            ) {
                LiquidGlassBackground(
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette
                ) {
                    if (loadedPrefs == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                            ) {
                                HumdamLogoBadge(size = 88.dp)
                                UrduSafeText(
                                    text = if (isRtl) "ہمدم" else "Humdam",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    } else {
                        val scope = rememberCoroutineScope()

                        var unlocked by remember(prefs.isOnboardingCompleted, prefs.pinEnabled) {
                            mutableStateOf(!(prefs.isOnboardingCompleted && prefs.isPinLockActive()))
                        }

                        if (!prefs.isOnboardingCompleted) {
                            OnboardingScreens(
                                darkTheme = darkTheme,
                                initialPrefs = prefs,
                                accessibilityHelper = accessibilityHelper,
                                onLiveThemeChange = { liveThemeOverride = it },
                                onLiveLanguageChange = { liveLangOverride = it },
                                onFinish = { completed ->
                                    scope.launch {
                                        prefsStore.savePrefs(completed)
                                        HumdamNotificationWorker.syncSchedules(this@MainActivity, completed)
                                        liveThemeOverride = null
                                        liveLangOverride = null
                                        unlocked = true
                                    }
                                }
                            )
                        } else if (!unlocked) {
                            PinUnlockGate(
                                darkTheme = darkTheme,
                                prefs = prefs,
                                biometricAvailable = biometricAvailable,
                                biometricFeedback = biometricFeedback,
                                onClearBiometricFeedback = { biometricFeedback = null },
                                onUnlock = {
                                    biometricFeedback = null
                                    unlocked = true
                                },
                                onRecoverPin = { newPin ->
                                    scope.launch {
                                        prefsStore.savePrefs(prefs.withHashedPin(newPin, enable = true))
                                        biometricFeedback = null
                                        unlocked = true
                                    }
                                },
                                onRequestBiometric = {
                                    if (prefs.biometricEnabled && biometricAvailable) {
                                        showBiometricPrompt(
                                            isUrdu = isRtl,
                                            onSuccess = {
                                                biometricFeedback = null
                                                unlocked = true
                                            },
                                            onFeedback = { msg -> biometricFeedback = msg }
                                        )
                                    } else {
                                        biometricFeedback = if (isRtl) {
                                            "اس ڈیوائس پر بائیومیٹرک فعال نہیں ہے، براہ کرم پن استعمال کریں"
                                        } else {
                                            "Biometric unlock unavailable on this device. Please use your PIN."
                                        }
                                    }
                                }
                            )
                        } else {
                            MainHumdamApp(
                                darkTheme = darkTheme,
                                prefs = prefs,
                                biometricAvailable = biometricAvailable,
                                quotes = quotes,
                                quotes365 = quotes365,
                                exercises = exercises,
                                db = db,
                                prefsStore = prefsStore,
                                assetsRepo = assetsRepo,
                                accessibilityHelper = accessibilityHelper,
                                openTalkNonce = openTalkNonce,
                                openTalkPeriodKey = pendingTalkPeriodKey,
                                onLockNow = {
                                    if (prefs.isPinLockActive()) {
                                        unlocked = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkBiometricReady(): Boolean {
        val manager = BiometricManager.from(this)
        val result = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun showBiometricPrompt(
        isUrdu: Boolean,
        onSuccess: () -> Unit,
        onFeedback: (String) -> Unit
    ) {
        if (!checkBiometricReady()) {
            onFeedback(
                if (isUrdu) "بائیومیٹرک سیٹ اپ موجود نہیں، براہ کرم پن درج کریں"
                else "Biometric hardware not ready. Please enter your PIN."
            )
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        onFeedback(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onFeedback(
                        if (isUrdu) "بائیومیٹرک تصدیق نہیں ہو سکی" else "Biometric did not match. Try again or use PIN."
                    )
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(if (isUrdu) "ہمدم" else "Humdam")
            .setSubtitle(
                if (isUrdu) "اپنی ذاتی ڈائری اور خطوط کھولیں"
                else "Unlock your private diary and future letters"
            )
            .setNegativeButtonText(if (isUrdu) "پن استعمال کریں" else "Use PIN")
            .build()
        runCatching { prompt.authenticate(info) }.onFailure {
            onFeedback(
                if (isUrdu) "بائیومیٹرک دستیاب نہیں، پن استعمال کریں"
                else "Unable to open biometric prompt. Please use your PIN."
            )
        }
    }
}

@Composable
private fun PinUnlockGate(
    darkTheme: Boolean,
    prefs: UserPrefs,
    biometricAvailable: Boolean,
    biometricFeedback: String?,
    onClearBiometricFeedback: () -> Unit,
    onUnlock: () -> Unit,
    onRecoverPin: (String) -> Unit,
    onRequestBiometric: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var lockoutRemainingSec by remember { mutableIntStateOf(0) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val isUrdu = prefs.languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(prefs.accentPalette)

    LaunchedEffect(lockoutRemainingSec) {
        if (lockoutRemainingSec > 0) {
            delay(1000L)
            lockoutRemainingSec -= 1
        }
    }

    LaunchedEffect(entered) {
        if (entered.length == 4 && lockoutRemainingSec == 0) {
            if (prefs.verifyPin(entered)) {
                failedAttempts = 0
                onUnlock()
            } else {
                delay(160L)
                error = true
                entered = ""
                val nextAttempts = failedAttempts + 1
                if (nextAttempts >= 5) {
                    failedAttempts = 0
                    lockoutRemainingSec = 30
                } else {
                    failedAttempts = nextAttempts
                }
            }
        }
    }

    fun pushDigit(digit: String) {
        if (lockoutRemainingSec > 0) return
        if (entered.length < 4) {
            error = false
            onClearBiometricFeedback()
            entered += digit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(HumdamSpacing.xl),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            darkTheme = darkTheme,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                HumdamLogoBadge(size = 78.dp)
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    UrduSafeText(
                        text = if (isUrdu) "ہمدم" else "Humdam",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                UrduSafeText(
                    text = if (isUrdu) {
                        if (prefs.preferredName.isNotBlank()) "خوش آمدید، ${prefs.preferredName}" else "ذاتی پن کوڈ درج کریں"
                    } else {
                        if (prefs.preferredName.isNotBlank()) "Welcome back, ${prefs.preferredName}" else "Enter your private PIN"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                UrduSafeText(
                    text = if (isUrdu) "آپ کی ڈائری اور مستقبل کے خطوط محفوظ ہیں" else "Your diary and future letters stay locked locally",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.padding(vertical = HumdamSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < entered.length
                            val dotColor = when {
                                error -> Color(0xFFF43F5E).copy(alpha = 0.45f)
                                filled -> accentPrimary
                                else -> Color.Transparent
                            }
                            val borderColor = when {
                                error -> Color(0xFFF43F5E)
                                filled -> accentPrimary
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(1.5.dp, borderColor, CircleShape)
                            )
                        }
                    }

                    if (lockoutRemainingSec > 0) {
                        LiquidGlassStatusBanner(
                            darkTheme = darkTheme,
                            tone = HumdamBannerTone.WARNING,
                            message = if (isUrdu) {
                                "زیادہ غلط کوششیں۔ براہ کرم $lockoutRemainingSec سیکنڈ انتظار کریں"
                            } else {
                                "Too many attempts. Please wait ${lockoutRemainingSec}s before trying again."
                            }
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                    } else if (error) {
                        UrduSafeText(
                            text = if (isUrdu) {
                                "پن کوڈ درست نہیں (${5 - failedAttempts} مواقع باقی)"
                            } else {
                                "Incorrect PIN (${5 - failedAttempts} attempts remaining)"
                            },
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                    }

                    if (!biometricFeedback.isNullOrBlank()) {
                        LiquidGlassStatusBanner(
                            darkTheme = darkTheme,
                            tone = HumdamBannerTone.INFO,
                            message = biometricFeedback,
                            onDismiss = onClearBiometricFeedback
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                    }

                    Column(
                        modifier = Modifier.widthIn(max = 264.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9")
                        )
                        rows.forEach { rowDigits ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowDigits.forEach { d ->
                                    PinPadKey(
                                        darkTheme = darkTheme,
                                        enabled = lockoutRemainingSec == 0,
                                        modifier = Modifier.weight(1f),
                                        onClick = { pushDigit(d) }
                                    ) {
                                        Text(
                                            text = d,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (prefs.biometricEnabled && biometricAvailable) {
                                PinPadKey(
                                    darkTheme = darkTheme,
                                    enabled = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = onRequestBiometric
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = if (isUrdu) "بائیومیٹرک ان لاک" else "Biometric Unlock",
                                        tint = accentPrimary
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }

                            PinPadKey(
                                darkTheme = darkTheme,
                                enabled = lockoutRemainingSec == 0,
                                modifier = Modifier.weight(1f),
                                onClick = { pushDigit("0") }
                            ) {
                                Text(
                                    text = "0",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            PinPadKey(
                                darkTheme = darkTheme,
                                subtle = true,
                                enabled = lockoutRemainingSec == 0,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    error = false
                                    if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = if (isUrdu) "حذف کریں" else "Delete digit",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(HumdamSpacing.sm))
                TextButton(
                    onClick = { showRecoveryDialog = true },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    UrduSafeText(
                        text = if (isUrdu) "پن بھول گئے؟ ریکوری استعمال کریں" else "Forgot PIN? Recover Locally",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentPrimary
                    )
                }
            }
        }
    }

    if (showRecoveryDialog) {
        PinRecoveryDialog(
            darkTheme = darkTheme,
            prefs = prefs,
            isUrdu = isUrdu,
            onDismiss = { showRecoveryDialog = false },
            onPinRecovered = { newPin ->
                showRecoveryDialog = false
                failedAttempts = 0
                lockoutRemainingSec = 0
                onRecoverPin(newPin)
            }
        )
    }
}

@Composable
private fun PinRecoveryDialog(
    darkTheme: Boolean,
    prefs: UserPrefs,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onPinRecovered: (String) -> Unit
) {
    val hasQuestion = prefs.pinRecoveryQuestion.isNotBlank() && prefs.pinRecoveryAnswerHash.isNotBlank()
    val hasKey = prefs.pinRecoveryKeyHash.isNotBlank()
    var useKeyMode by remember { mutableStateOf(!hasQuestion && hasKey) }
    var secretInput by remember { mutableStateOf("") }
    var verified by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = humdamDialogContainerColor(darkTheme),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = accentPrimaryColor(prefs.accentPalette)
            )
        },
        title = {
            UrduSafeText(
                text = if (isUrdu) "آف لائن پن ریکوری" else "Offline PIN Recovery",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                if (!hasQuestion && !hasKey) {
                    UrduSafeText(
                        text = if (isUrdu) {
                            "ابھی تک کوئی سیکیورٹی سوال یا ریکوری کی سیٹ نہیں کی گئی۔ ان لاک کرنے کے بعد ترتیبات -> پرائیویسی لاک میں جا کر ریکوری ضرور سیٹ کریں۔"
                        } else {
                            "No offline Security Question or Recovery Key has been configured yet. Once unlocked (with biometric or PIN), set up PIN recovery inside Settings -> Privacy Lock."
                        }
                    )
                } else if (!verified) {
                    if (hasQuestion && hasKey) {
                        Row(horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                            LiquidGlassChip(
                                label = if (isUrdu) "سیکیورٹی سوال" else "Question",
                                selected = !useKeyMode,
                                onClick = {
                                    useKeyMode = false
                                    secretInput = ""
                                    errorMsg = null
                                },
                                darkTheme = darkTheme,
                                accentPalette = prefs.accentPalette,
                                modifier = Modifier.weight(1f)
                            )
                            LiquidGlassChip(
                                label = if (isUrdu) "ریکوری کی" else "Recovery Key",
                                selected = useKeyMode,
                                onClick = {
                                    useKeyMode = true
                                    secretInput = ""
                                    errorMsg = null
                                },
                                darkTheme = darkTheme,
                                accentPalette = prefs.accentPalette,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (!useKeyMode && hasQuestion) {
                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            UrduSafeText(
                                text = prefs.pinRecoveryQuestion,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LiquidGlassTextField(
                            value = secretInput,
                            onValueChange = {
                                secretInput = it
                                errorMsg = null
                            },
                            label = if (isUrdu) "اپنا خفیہ جواب لکھیں" else "Your secret answer",
                            darkTheme = darkTheme,
                            accentPalette = prefs.accentPalette
                        )
                    } else {
                        LiquidGlassTextField(
                            value = secretInput,
                            onValueChange = {
                                secretInput = it.uppercase()
                                errorMsg = null
                            },
                            label = if (isUrdu) "8 حروف کی ریکوری کی (XXXX-XXXX)" else "8-Char Recovery Key (XXXX-XXXX)",
                            darkTheme = darkTheme,
                            accentPalette = prefs.accentPalette
                        )
                    }
                } else {
                    UrduSafeText(
                        text = if (isUrdu) "تصدیق مکمل! نیا 4 ہندسوں کا پن منتخب کریں۔" else "Verified! Choose a new 4-digit PIN.",
                        color = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                    LiquidGlassTextField(
                        value = newPin,
                        onValueChange = {
                            newPin = it.filter { c -> c.isDigit() }.take(4)
                            errorMsg = null
                        },
                        label = if (isUrdu) "نیا 4 ہندسوں کا پن" else "New 4-Digit PIN",
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    LiquidGlassTextField(
                        value = confirmPin,
                        onValueChange = {
                            confirmPin = it.filter { c -> c.isDigit() }.take(4)
                            errorMsg = null
                        },
                        label = if (isUrdu) "پن کی تصدیق کریں" else "Confirm 4-Digit PIN",
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    UrduSafeText(
                        text = errorMsg ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        },
        confirmButton = {
            if (!hasQuestion && !hasKey) {
                TextButton(onClick = onDismiss) {
                    UrduSafeText(if (isUrdu) "سمجھ گیا" else "Got It")
                }
            } else if (!verified) {
                Button(
                    onClick = {
                        val ok = if (!useKeyMode && hasQuestion) {
                            prefs.verifyRecoveryAnswer(secretInput)
                        } else {
                            prefs.verifyRecoveryKey(secretInput)
                        }
                        if (ok) {
                            verified = true
                            errorMsg = null
                        } else {
                            errorMsg = if (isUrdu) "درج کردہ معلومات درست نہیں ہیں" else "Verification failed. Please check carefully."
                        }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "تصدیق کریں" else "Verify", color = Color.White)
                }
            } else {
                Button(
                    onClick = {
                        if (newPin.length != 4) {
                            errorMsg = if (isUrdu) "4 ہندسوں کا پن درج کریں" else "Enter a 4-digit PIN."
                        } else if (newPin != confirmPin) {
                            errorMsg = if (isUrdu) "دونوں پن مماثل نہیں ہیں" else "PINs do not match."
                        } else {
                            onPinRecovered(newPin)
                        }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "نیا پن محفوظ کریں" else "Reset & Unlock", color = Color.White)
                }
            }
        },
        dismissButton = {
            if (hasQuestion || hasKey) {
                TextButton(onClick = onDismiss) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        }
    )
}

@Composable
private fun PinPadKey(
    darkTheme: Boolean,
    subtle: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = when {
        !enabled && darkTheme -> Color.White.copy(alpha = 0.03f)
        !enabled -> Color.White.copy(alpha = 0.30f)
        subtle && darkTheme -> Color.White.copy(alpha = 0.05f)
        subtle -> Color.White.copy(alpha = 0.42f)
        darkTheme -> Color.White.copy(alpha = 0.11f)
        else -> Color.White.copy(alpha = 0.72f)
    }
    val activePalette = LocalHumdamAccentPalette.current
    val primaryTint = accentPrimaryColor(activePalette, darkTheme)
    val border = primaryTint.copy(alpha = if (darkTheme) 0.30f else 0.22f)
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainHumdamApp(
    darkTheme: Boolean,
    prefs: UserPrefs,
    biometricAvailable: Boolean,
    quotes: List<com.humdam.app.data.QuoteItem>,
    quotes365: List<com.humdam.app.data.Quote365Item>,
    exercises: List<com.humdam.app.data.ExerciseItem>,
    db: HumdamDatabase,
    prefsStore: HumdamPreferencesStore,
    assetsRepo: HumdamAssetsRepository,
    accessibilityHelper: HumdamAccessibilityHelper,
    openTalkNonce: Int,
    openTalkPeriodKey: String?,
    onLockNow: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var activeHub by remember { mutableStateOf<HubDestination?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var activeLegalSection by remember { mutableStateOf<LegalSection?>(null) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showNotifExplainer by remember { mutableStateOf(false) }
    var showNotifDeniedDialog by remember { mutableStateOf(false) }

    val installedVersion = remember(context) {
        runCatching {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val versionName = pkgInfo.versionName ?: "1.0"
            val versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo)
            "$versionName ($versionCode)"
        }.getOrElse { "1.0" }
    }

    var isBackupBusy by remember { mutableStateOf(false) }
    var pendingRestorePreview by remember { mutableStateOf<Pair<String, BackupPreviewSummary>?>(null) }

    var selectedExerciseId by remember { mutableStateOf<Int?>(null) }
    var exerciseSelectNonce by remember { mutableIntStateOf(0) }
    var diaryFabAction by remember { mutableStateOf<String?>(null) }
    var diaryFabNonce by remember { mutableIntStateOf(0) }
    var capsuleComposerNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(openTalkNonce) {
        if (openTalkNonce > 0) {
            activeLegalSection = null
            showSettings = false
            activeHub = null
            activeTab = MainTab.HOME
        }
    }

    BackHandler(enabled = activeLegalSection != null || showSettings || activeHub != null) {
        when {
            activeLegalSection != null -> activeLegalSection = null
            showSettings -> showSettings = false
            else -> activeHub = null
        }
    }

    var currentDate by remember { mutableStateOf(LocalDate.now()) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val now = LocalDate.now()
                if (now != currentDate) {
                    currentDate = now
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val todayIso = currentDate.toString()
    val dayOfYear = currentDate.dayOfYear
    val slot = DeviceTimeManager.currentSlot()
    val isUrdu = prefs.languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(prefs.accentPalette)
    val accentFill = accentFillColor(prefs.accentPalette)
    val accentDark = accentDarkColor(prefs.accentPalette)

    val diaryEntries by db.diaryDao().observeAll().collectAsState(initial = emptyList())
    val futureLetters by db.futureLetterDao().observeAll().collectAsState(initial = emptyList())
    val microWins by db.microWinDao().observeByDate(todayIso).collectAsState(initial = emptyList())
    val exerciseLogs by db.exerciseLogDao().observeAll().collectAsState(initial = emptyList())
    val quoteProgress by db.quoteProgressDao().observeAll().collectAsState(initial = emptyList())
    val allDailyHabits by db.dailyHabitDao().observeAll().collectAsState(initial = emptyList())
    val todayHabitRow by db.dailyHabitDao().observeByDate(todayIso).collectAsState(initial = null)
    val todayMoodId by prefsStore.observeMoodForDate(todayIso).collectAsState(initial = null)
    val conversationHistory by db.conversationHistoryDao().observeAll().collectAsState(initial = emptyList())
    val moodEntries by db.moodEntryDao().observeAll().collectAsState(initial = emptyList())
    val timelineEvents by db.timelineEventDao().observeAll().collectAsState(initial = emptyList())
    val trustedContacts by db.trustedContactDao().observeAll().collectAsState(initial = emptyList())
    val todayHabit = todayHabitRow ?: DailyHabitEntity(dateIso = todayIso)

    val progressMap = remember(quoteProgress) { quoteProgress.associateBy { it.quoteId } }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        HumdamNotificationWorker.syncSchedules(context, prefs)
        if (!granted) {
            showNotifDeniedDialog = true
        }
    }

    LaunchedEffect(prefs.notifPermissionPromptShown) {
        if (!prefs.notifPermissionPromptShown && !HumdamNotificationWorker.areNotificationsActuallyEnabled(context)) {
            showNotifExplainer = true
        }
    }

    LaunchedEffect(todayIso, microWins.isEmpty()) {
        if (microWins.isEmpty()) {
            db.microWinDao().insertAll(
                listOf(
                    MicroWinEntity(dateIso = todayIso, titleUr = "ایک گلاس تازہ پانی پیا", titleEn = "Drank a glass of fresh water"),
                    MicroWinEntity(dateIso = todayIso, titleUr = "تین گہرے اور پرسکون سانس لیے", titleEn = "Took three slow, calming breaths"),
                    MicroWinEntity(dateIso = todayIso, titleUr = "بغیر کسی دباؤ کے آرام کیا", titleEn = "Rested gently without guilt"),
                    MicroWinEntity(dateIso = todayIso, titleUr = "آج ایک چھوٹا قدم اٹھایا", titleEn = "Took one small step today")
                )
            )
        }
    }

    LaunchedEffect(
        prefs.checkInsEnabled,
        prefs.morningCheckInEnabled,
        prefs.afternoonCheckInEnabled,
        prefs.eveningCheckInEnabled,
        prefs.nightCheckInEnabled,
        prefs.morningCheckInTime,
        prefs.afternoonCheckInTime,
        prefs.eveningCheckInTime,
        prefs.nightCheckInTime,
        prefs.quietHoursEnabled,
        prefs.quietHoursStart,
        prefs.quietHoursEnd,
        prefs.waterRemindersEnabled,
        prefs.mealRemindersEnabled,
        prefs.exerciseRemindersEnabled,
        prefs.languageMode
    ) {
        HumdamNotificationWorker.syncSchedules(context, prefs)
    }

    val dailyQuote = remember(quotes, quotes365, dayOfYear, slot) {
        val mapped = quotes365.firstOrNull { it.day_of_year == dayOfYear }
        val timePreferred = quotes.filter { it.category == slot.recommendedQuoteCategory }
        timePreferred.firstOrNull { it.id == mapped?.quote_id }
            ?: timePreferred.getOrNull(dayOfYear % timePreferred.size.coerceAtLeast(1))
            ?: quotes.firstOrNull { it.id == mapped?.quote_id }
            ?: quotes.first()
    }

    val recommendedExercises = remember(exercises, prefs.selectedDisabilities, slot) {
        val primary = prefs.selectedDisabilities.firstOrNull() ?: DisabilityCategory.WHEELCHAIR.id
        val matching = exercises.filter { prefs.selectedDisabilities.contains(it.disability_type) }
            .ifEmpty { exercises.filter { it.disability_type == primary } }
        matching.sortedByDescending { it.time_of_day == slot.key }
    }

    val completedExerciseIdsToday = remember(exerciseLogs, todayIso) {
        exerciseLogs.filter { it.dateIso == todayIso }.map { it.exerciseId }.toSet()
    }

    val voiceDiaryCount = remember(diaryEntries) {
        diaryEntries.count { !it.voiceFilePath.isNullOrBlank() }
    }

    val todayTimelineCount = remember(todayIso, diaryEntries, moodEntries, exerciseLogs, conversationHistory, timelineEvents) {
        moodEntries.count { it.dateIso == todayIso } +
            diaryEntries.count { Phase2Analytics.toLocalDateIso(it.createdAt) == todayIso } +
            exerciseLogs.count { it.dateIso == todayIso } +
            conversationHistory.count { it.dateIso == todayIso } +
            timelineEvents.count { it.dateIso == todayIso }
    }

    val readyLettersCount = remember(futureLetters, currentDate) {
        val nowDt = LocalDateTime.now()
        futureLetters.count { letter ->
            letter.openedAt == null && run {
                val unlockAt = runCatching { LocalDate.parse(letter.unlockDateIso).atStartOfDay() }
                    .getOrDefault(currentDate.atStartOfDay())
                val dur = Duration.between(nowDt, unlockAt)
                dur.isZero || dur.isNegative
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isBackupBusy = true
                runCatching {
                    val json = assetsRepo.exportOfflineBackupJson(db, prefsStore)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray())
                    } ?: error("Output stream unavailable")
                }.onSuccess {
                    Toast.makeText(
                        context,
                        if (isUrdu) "آف لائن بیک اپ (بشمول وائس نوٹس) محفوظ ہو گیا" else "Offline backup saved locally",
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(
                        context,
                        if (isUrdu) "بیک اپ محفوظ کرنے میں خرابی" else "Could not write backup file",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                isBackupBusy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isBackupBusy = true
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                        ?: throw IllegalArgumentException("Empty file")
                    val summary = assetsRepo.parseBackupPreview(text)
                    pendingRestorePreview = text to summary
                }.onFailure {
                    Toast.makeText(
                        context,
                        if (isUrdu) "بیک اپ فائل درست نہیں" else "Invalid Humdam backup file",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                isBackupBusy = false
            }
        }
    }

    val navItems = remember(isUrdu) {
        listOf(
            FloatingNavItem(MainTab.HOME, if (isUrdu) "گھر" else "Home", Icons.Rounded.Home),
            FloatingNavItem(MainTab.EXERCISES, if (isUrdu) "مشقیں" else "Exercise", Icons.Rounded.AccessibilityNew),
            FloatingNavItem(MainTab.DIARY, if (isUrdu) "ڈائری" else "Diary", Icons.Rounded.Book),
            FloatingNavItem(MainTab.CAPSULES, if (isUrdu) "کیپسول" else "Capsule", Icons.Rounded.MailOutline)
        )
    }

    val pillContainerBg = if (darkTheme) Color(prefs.accentPalette.darkSurfaceHex).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.84f)
    val pillContainerBorder = accentPrimary.copy(alpha = if (darkTheme) 0.32f else 0.24f)
    val activePillGradient = accentButtonGradient(prefs.accentPalette, darkTheme)

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            FloatingGlassTopBar(
                darkTheme = darkTheme,
                leadingContent = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                activeLegalSection = null
                                showSettings = false
                                activeHub = null
                                activeTab = MainTab.HOME
                            }
                            .padding(vertical = 2.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HumdamLogoBadge(size = 34.dp)
                        UrduSafeText(
                            text = if (isUrdu) "ہمدم" else "Humdam",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                trailingContent = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(pillContainerBg)
                            .border(1.dp, pillContainerBorder, RoundedCornerShape(50))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            LanguageMode.ENGLISH to "EN",
                            LanguageMode.URDU to "اردو"
                        ).forEach { (mode, label) ->
                            val selected = prefs.languageMode == mode
                            val pillMod = if (selected) {
                                Modifier.background(
                                    Brush.linearGradient(activePillGradient),
                                    RoundedCornerShape(50)
                                )
                            } else {
                                Modifier
                            }
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .clip(RoundedCornerShape(50))
                                    .then(pillMod)
                                    .clickable {
                                        scope.launch {
                                            prefsStore.savePrefs(prefs.copy(languageMode = mode))
                                        }
                                    }
                                    .padding(horizontal = 7.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UrduSafeText(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(pillContainerBg)
                            .border(1.dp, pillContainerBorder, RoundedCornerShape(50))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val lightSelected = !darkTheme
                        Box(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (lightSelected) Modifier.background(
                                        Brush.linearGradient(activePillGradient),
                                        RoundedCornerShape(50)
                                    ) else Modifier
                                )
                                .semantics { contentDescription = "Light theme" }
                                .clickable {
                                    scope.launch { prefsStore.savePrefs(prefs.copy(themeMode = ThemeMode.LIGHT)) }
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = if (lightSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (!lightSelected) Modifier.background(
                                        Brush.linearGradient(activePillGradient),
                                        RoundedCornerShape(50)
                                    ) else Modifier
                                )
                                .semantics { contentDescription = "Dark theme" }
                                .clickable {
                                    scope.launch { prefsStore.savePrefs(prefs.copy(themeMode = ThemeMode.DARK)) }
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = if (!lightSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .then(
                                if (showSettings && activeLegalSection == null) {
                                    Modifier.background(
                                        Brush.linearGradient(activePillGradient),
                                        RoundedCornerShape(13.dp)
                                    )
                                } else {
                                    Modifier
                                        .background(pillContainerBg, RoundedCornerShape(13.dp))
                                        .border(1.dp, pillContainerBorder, RoundedCornerShape(13.dp))
                                }
                            )
                            .semantics { contentDescription = if (isUrdu) "ترتیبات" else "Settings" }
                            .clickable {
                                if (activeLegalSection != null) {
                                    activeLegalSection = null
                                    showSettings = true
                                } else {
                                    showSettings = !showSettings
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = if (showSettings && activeLegalSection == null) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            val animDuration = if (prefs.reducedMotion) 0 else 200
            AnimatedContent(
                targetState = Triple(activeLegalSection to showSettings, activeHub, activeTab),
                transitionSpec = {
                    fadeIn(tween(animDuration)) togetherWith fadeOut(tween(animDuration))
                },
                label = "humdamScreenTransition"
            ) { (topState, hubDest, currentTab) ->
                val (legalSection, settingsOpen) = topState
                if (legalSection != null) {
                    LegalAndFeaturesScreen(
                        initialSection = legalSection,
                        darkTheme = darkTheme,
                        languageMode = prefs.languageMode,
                        accentPalette = prefs.accentPalette,
                        installedVersion = installedVersion,
                        accessibilityHelper = accessibilityHelper,
                        onBack = { activeLegalSection = null }
                    )
                } else if (settingsOpen) {
                    SettingsScreen(
                        darkTheme = darkTheme,
                        prefs = prefs,
                        biometricHardwareAvailable = biometricAvailable,
                        isBackupBusy = isBackupBusy,
                        conversationHistoryCount = conversationHistory.size,
                        onOpenConversationHistory = { showHistorySheet = true },
                        onOpenLegalSection = { section -> activeLegalSection = section },
                        onUpdatePrefs = { updated ->
                            scope.launch { prefsStore.savePrefs(updated) }
                        },
                        onExportBackup = {
                            exportLauncher.launch("humdam_backup_$todayIso.json")
                        },
                        onImportBackup = {
                            importLauncher.launch(arrayOf("application/json"))
                        },
                        onLockNow = {
                            showSettings = false
                            onLockNow()
                        },
                        onResetOnboardingOnly = {
                            scope.launch {
                                accessibilityHelper.stopSpeaking()
                                prefsStore.savePrefs(prefs.copy(isOnboardingCompleted = false, agreedToRules = false))
                                showSettings = false
                                activeTab = MainTab.HOME
                            }
                        },
                        onResetAppConfirmed = {
                            scope.launch {
                                accessibilityHelper.stopSpeaking()
                                runCatching { File(context.filesDir, "voice_notes").deleteRecursively() }
                                clearAllLocalData(db, prefsStore)
                                showSettings = false
                                activeTab = MainTab.HOME
                            }
                        }
                    )
                } else if (hubDest != null) {
                    when (hubDest) {
                        HubDestination.MOOD_TRACKER -> MoodTrackerScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            reducedMotion = prefs.reducedMotion,
                            moodEntries = moodEntries,
                            onSaveMoodEntry = { entry ->
                                scope.launch {
                                    db.moodEntryDao().insert(entry)
                                    if (entry.dateIso == todayIso) {
                                        prefsStore.saveMoodForDate(todayIso, entry.moodKey)
                                    }
                                }
                            },
                            onUpdateMoodEntry = { entry ->
                                scope.launch { db.moodEntryDao().update(entry) }
                            },
                            onDeleteMoodEntry = { entry ->
                                scope.launch { db.moodEntryDao().delete(entry) }
                            },
                            onBack = { activeHub = null }
                        )

                        HubDestination.DAILY_TIMELINE -> DailyTimelineScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            diaryEntries = diaryEntries,
                            moodEntries = moodEntries,
                            exerciseLogs = exerciseLogs,
                            conversationHistory = conversationHistory,
                            customEvents = timelineEvents,
                            exercises = exercises,
                            onSaveCustomEvent = { ev ->
                                scope.launch { db.timelineEventDao().insert(ev) }
                            },
                            onUpdateCustomEvent = { ev ->
                                scope.launch { db.timelineEventDao().update(ev) }
                            },
                            onDeleteCustomEvent = { ev ->
                                scope.launch { db.timelineEventDao().delete(ev) }
                            },
                            onDeleteMoodEntry = { entry ->
                                scope.launch { db.moodEntryDao().delete(entry) }
                            },
                            onBack = { activeHub = null }
                        )

                        HubDestination.SMART_VOICE_DIARY -> SmartVoiceDiaryScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            reducedMotion = prefs.reducedMotion,
                            diaryEntries = diaryEntries,
                            onSaveVoiceEntry = { entry ->
                                scope.launch { db.diaryDao().insert(entry) }
                            },
                            onUpdateVoiceEntry = { entry ->
                                scope.launch { db.diaryDao().update(entry) }
                            },
                            onDeleteVoiceEntry = { entry ->
                                scope.launch { db.diaryDao().delete(entry) }
                            },
                            onBack = { activeHub = null }
                        )

                        HubDestination.WEEKLY_REPORT -> WeeklyReportScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            reducedMotion = prefs.reducedMotion,
                            diaryEntries = diaryEntries,
                            moodEntries = moodEntries,
                            exerciseLogs = exerciseLogs,
                            dailyHabits = allDailyHabits,
                            conversationHistory = conversationHistory,
                            onBack = { activeHub = null }
                        )

                        HubDestination.TRUSTED_CONTACTS -> TrustedContactScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            contacts = trustedContacts,
                            onSaveContact = { contact ->
                                scope.launch {
                                    if (contact.isPrimary) {
                                        db.trustedContactDao().clearPrimaryFlag()
                                    }
                                    db.trustedContactDao().insert(contact)
                                }
                            },
                            onUpdateContact = { contact ->
                                scope.launch {
                                    if (contact.isPrimary) {
                                        db.trustedContactDao().clearPrimaryFlag()
                                    }
                                    db.trustedContactDao().update(contact)
                                }
                            },
                            onDeleteContact = { contact ->
                                scope.launch { db.trustedContactDao().delete(contact) }
                            },
                            onBack = { activeHub = null }
                        )
                    }
                } else {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            darkTheme = darkTheme,
                            prefs = prefs,
                            dailyQuote = dailyQuote,
                            allQuotes = quotes,
                            progressMap = progressMap,
                            recommendedExercises = recommendedExercises,
                            microWins = microWins,
                            todayHabit = todayHabit,
                            completedExerciseIdsToday = completedExerciseIdsToday,
                            totalDiaryCount = diaryEntries.size,
                            todayMoodId = todayMoodId,
                            readyLettersCount = readyLettersCount,
                            totalLettersCount = futureLetters.size,
                            conversationHistory = conversationHistory,
                            moodEntriesCount = moodEntries.size,
                            todayTimelineCount = todayTimelineCount,
                            voiceDiaryCount = voiceDiaryCount,
                            trustedContactsCount = trustedContacts.size,
                            openTalkNonce = openTalkNonce,
                            initialTalkPeriodKey = openTalkPeriodKey,
                            accessibilityHelper = accessibilityHelper,
                            onUpdateHabit = { updated ->
                                scope.launch { db.dailyHabitDao().upsert(updated) }
                            },
                            onSelectMood = { moodId ->
                                scope.launch { prefsStore.saveMoodForDate(todayIso, moodId) }
                            },
                            onRecordCheckIn = { period, category, userNote ->
                                scope.launch {
                                    val prev = db.conversationHistoryDao().getLatest()
                                    val recentMsgIds = db.conversationHistoryDao().getRecentMessageIds(20)
                                    val result = SmartConversationEngine.generateReply(
                                        period = period,
                                        category = category,
                                        style = prefs.conversationStyle,
                                        preferredName = prefs.preferredName,
                                        userNote = userNote,
                                        previousCheckIn = prev,
                                        recentMessageIds = recentMsgIds
                                    )
                                    db.conversationHistoryDao().insert(
                                        ConversationHistoryEntity(
                                            dateIso = todayIso,
                                            timestamp = System.currentTimeMillis(),
                                            periodKey = period.key,
                                            replyCategory = category.id,
                                            userChoiceEn = category.labelEn,
                                            userChoiceUr = category.labelUr,
                                            userNote = userNote,
                                            humdamReplyEn = result.replyEn,
                                            humdamReplyUr = result.replyUr,
                                            styleId = prefs.conversationStyle.id,
                                            messageId = result.messageId,
                                            source = "dashboard"
                                        )
                                    )
                                    prefsStore.saveMoodForDate(todayIso, category.mappedMoodId)
                                }
                            },
                            onPromptShown = { promptId ->
                                scope.launch { prefsStore.recordPromptShown(promptId) }
                            },
                            onOpenConversationHistory = { showHistorySheet = true },
                            onToggleFavoriteQuote = { qId ->
                                scope.launch {
                                    val current = progressMap[qId]
                                    db.quoteProgressDao().upsert(
                                        QuoteProgressEntity(
                                            quoteId = qId,
                                            isFavorite = !(current?.isFavorite ?: false),
                                            isRead = current?.isRead ?: false
                                        )
                                    )
                                }
                            },
                            onMarkQuoteRead = { qId ->
                                scope.launch {
                                    val current = progressMap[qId]
                                    db.quoteProgressDao().upsert(
                                        QuoteProgressEntity(
                                            quoteId = qId,
                                            isFavorite = current?.isFavorite ?: false,
                                            isRead = true
                                        )
                                    )
                                }
                            },
                            onToggleMicroWin = { win ->
                                scope.launch { db.microWinDao().setCompleted(win.id, !win.completed) }
                            },
                            onStartRecommendedExercise = { exerciseId ->
                                if (exerciseId != null) {
                                    selectedExerciseId = exerciseId
                                    exerciseSelectNonce += 1
                                }
                                activeTab = MainTab.EXERCISES
                            },
                            onOpenDiary = {
                                diaryFabAction = "write"
                                diaryFabNonce += 1
                                activeTab = MainTab.DIARY
                            },
                            onOpenVoiceDiary = {
                                diaryFabAction = "voice"
                                diaryFabNonce += 1
                                activeTab = MainTab.DIARY
                            },
                            onOpenCapsules = {
                                activeHub = null
                                activeTab = MainTab.CAPSULES
                            },
                            onOpenMoodTracker = {
                                showSettings = false
                                activeHub = HubDestination.MOOD_TRACKER
                            },
                            onOpenDailyTimeline = {
                                showSettings = false
                                activeHub = HubDestination.DAILY_TIMELINE
                            },
                            onOpenSmartVoiceDiary = {
                                showSettings = false
                                activeHub = HubDestination.SMART_VOICE_DIARY
                            },
                            onOpenWeeklyReport = {
                                showSettings = false
                                activeHub = HubDestination.WEEKLY_REPORT
                            },
                            onOpenTrustedContacts = {
                                showSettings = false
                                activeHub = HubDestination.TRUSTED_CONTACTS
                            }
                        )

                        MainTab.EXERCISES -> ExerciseScreen(
                            darkTheme = darkTheme,
                            prefs = prefs,
                            exercises = exercises,
                            completedExerciseIdsToday = completedExerciseIdsToday,
                            accessibilityHelper = accessibilityHelper,
                            selectedExerciseId = selectedExerciseId,
                            selectionNonce = exerciseSelectNonce,
                            onLogExerciseCompleted = { ex ->
                                scope.launch {
                                    db.exerciseLogDao().insert(
                                        ExerciseLogEntity(
                                            exerciseId = ex.id,
                                            disabilityType = ex.disability_type,
                                            dateIso = todayIso
                                        )
                                    )
                                }
                            }
                        )

                        MainTab.DIARY -> DiaryScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            reducedMotion = prefs.reducedMotion,
                            entries = diaryEntries,
                            fabAction = diaryFabAction,
                            fabNonce = diaryFabNonce,
                            onSaveEntry = { entry ->
                                scope.launch { db.diaryDao().insert(entry) }
                            },
                            onUpdateEntry = { entry ->
                                scope.launch { db.diaryDao().update(entry) }
                            },
                            onDeleteEntry = { entry ->
                                scope.launch { db.diaryDao().delete(entry) }
                            }
                        )

                        MainTab.CAPSULES -> FutureLettersScreen(
                            darkTheme = darkTheme,
                            languageMode = prefs.languageMode,
                            accentPalette = prefs.accentPalette,
                            reducedMotion = prefs.reducedMotion,
                            letters = futureLetters,
                            openComposerNonce = capsuleComposerNonce,
                            onSealLetter = { letter ->
                                scope.launch {
                                    db.futureLetterDao().insert(letter)
                                    if (letter.reminderEnabled) {
                                        HumdamNotificationWorker.scheduleCapsuleUnlock(
                                            context = context,
                                            title = letter.title,
                                            unlockDateIso = letter.unlockDateIso,
                                            isUrdu = isUrdu
                                        )
                                    }
                                }
                            },
                            onMarkOpened = { letter ->
                                scope.launch {
                                    db.futureLetterDao().markOpened(letter.id, System.currentTimeMillis())
                                }
                            },
                            onToggleReminder = { letter, enabled ->
                                scope.launch {
                                    db.futureLetterDao().setReminderEnabled(letter.id, enabled)
                                    if (enabled) {
                                        HumdamNotificationWorker.scheduleCapsuleUnlock(
                                            context = context,
                                            title = letter.title,
                                            unlockDateIso = letter.unlockDateIso,
                                            isUrdu = isUrdu
                                        )
                                    } else {
                                        HumdamNotificationWorker.cancelCapsuleUnlock(
                                            context = context,
                                            title = letter.title,
                                            unlockDateIso = letter.unlockDateIso
                                        )
                                    }
                                }
                            },
                            onDeleteLetter = { letter ->
                                scope.launch {
                                    HumdamNotificationWorker.cancelCapsuleUnlock(
                                        context = context,
                                        title = letter.title,
                                        unlockDateIso = letter.unlockDateIso
                                    )
                                    db.futureLetterDao().delete(letter)
                                }
                            }
                        )
                    }
                }
            }

            if (!showSettings && activeLegalSection == null) {
                LiquidGlassFab(
                    onClick = { showQuickActions = true },
                    contentDescription = if (isUrdu) "فوری عمل" else "Quick Actions",
                    accentPalette = prefs.accentPalette,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(end = HumdamSpacing.md, bottom = 104.dp)
                )
            }

            FloatingGlassNavBar(
                items = navItems,
                selectedRoute = activeTab,
                onSelect = { tab ->
                    activeLegalSection = null
                    showSettings = false
                    activeHub = null
                    activeTab = tab
                },
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                reducedMotion = prefs.reducedMotion,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    pendingRestorePreview?.let { (rawJson, summary) ->
        val dateStr = remember(summary.exportedAt, isUrdu) {
            SimpleDateFormat("dd MMM yyyy · hh:mm a", if (isUrdu) Locale("ur") else Locale.ENGLISH)
                .format(Date(summary.exportedAt))
        }
        AlertDialog(
            onDismissRequest = { pendingRestorePreview = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(
                    text = if (isUrdu) "بیک اپ بحال کرنے کا خلاصہ" else "Restore Backup Preview",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    UrduSafeText(
                        text = if (isUrdu) {
                            "فائل ورژن v${summary.version} · $dateStr"
                        } else {
                            "Backup v${summary.version} · $dateStr"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = accentPrimary
                    )
                    LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                        UrduSafeText(
                            if (isUrdu) {
                                "ڈائری تحریریں: ${summary.diaryCount}\nصوتی نوٹس: ${summary.voiceNotesCount}\nٹائم کیپسولز: ${summary.capsuleCount}\nگفتگو ہسٹری: ${summary.historyCount}\nموڈ ریکارڈز: ${summary.moodEntriesCount}\nٹائم لائن واقعات: ${summary.timelineEventsCount}\nبااعتماد رابطے: ${summary.trustedContactsCount}"
                            } else {
                                "Diary Entries: ${summary.diaryCount}\nVoice Notes: ${summary.voiceNotesCount}\nTime Capsules: ${summary.capsuleCount}\nConversation History: ${summary.historyCount}\nMood Check-Ins: ${summary.moodEntriesCount}\nTimeline Events: ${summary.timelineEventsCount}\nTrusted Contacts: ${summary.trustedContactsCount}"
                            }
                        )
                    }
                    UrduSafeText(
                        text = if (isUrdu) {
                            "آیا موجودہ ڈیٹا کے ساتھ ضم (Merge) کرنا چاہتے ہیں یا پرانے ڈیٹا کو بدل کر بحال کریں؟"
                        } else {
                            "Merge with existing device records or replace current data completely?"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LiquidGlassButton(
                        text = if (isUrdu) "موجودہ ڈیٹا میں ضم کریں (محفوظ)" else "Merge with Existing (Recommended)",
                        onClick = {
                            pendingRestorePreview = null
                            scope.launch {
                                isBackupBusy = true
                                runCatching {
                                    assetsRepo.importOfflineBackupJson(rawJson, db, prefsStore, mergeWithExisting = true)
                                }.onSuccess {
                                    Toast.makeText(
                                        context,
                                        if (isUrdu) "بیک اپ کامیابی سے ضم ہو گیا" else "Backup merged safely",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        if (isUrdu) "بیک اپ بحال کرنے میں خرابی" else "Restore failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                isBackupBusy = false
                            }
                        },
                        accentPalette = prefs.accentPalette,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingRestorePreview = null
                        scope.launch {
                            isBackupBusy = true
                            runCatching {
                                assetsRepo.importOfflineBackupJson(rawJson, db, prefsStore, mergeWithExisting = false)
                            }.onSuccess {
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "بیک اپ مکمل بحال ہو گیا" else "Backup restored completely",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "بیک اپ بحال کرنے میں خرابی" else "Restore failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            isBackupBusy = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "پورا ڈیٹا بدلیں" else "Replace All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestorePreview = null }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }

    if (showQuickActions) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val mintTint = accentReadableSparkColor(prefs.accentPalette, darkTheme)
        val lavenderTint = accentPrimary
        ModalBottomSheet(
            onDismissRequest = { showQuickActions = false },
            sheetState = sheetState,
            containerColor = humdamDialogContainerColor(darkTheme),
            contentColor = if (darkTheme) HumdamColors.DarkTextPrimary else HumdamColors.LightTextPrimary,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .size(width = 44.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentPrimary.copy(alpha = if (darkTheme) 0.45f else 0.24f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    HumdamLogoBadge(size = 34.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        UrduSafeText(
                            text = if (isUrdu) "فوری انتخاب" else "Quick Actions",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        UrduSafeText(
                            text = if (isUrdu) "ایک ٹیپ میں کسی بھی آف لائن سہولت تک پہنچیں" else "Jump to any private offline tool in one tap",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.AccessibilityNew,
                        title = if (isUrdu) "آسان مشق" else "Start Exercise",
                        subtitle = if (isUrdu) "محفوظ رُوٹین" else "Guided care",
                        accentColor = mintTint,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            recommendedExercises.firstOrNull()?.id?.let { id ->
                                selectedExerciseId = id
                                exerciseSelectNonce += 1
                            }
                            activeTab = MainTab.EXERCISES
                        }
                    )
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.EditNote,
                        title = if (isUrdu) "ڈائری لکھیں" else "Write Diary",
                        subtitle = if (isUrdu) "ذاتی تحریر" else "Private entry",
                        accentColor = lavenderTint,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            diaryFabAction = "write"
                            diaryFabNonce += 1
                            activeTab = MainTab.DIARY
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Mic,
                        title = if (isUrdu) "صوتی نوٹ" else "Voice Note",
                        subtitle = if (isUrdu) "آواز میں محفوظ" else "Record audio",
                        accentColor = accentPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            diaryFabAction = "voice"
                            diaryFabNonce += 1
                            activeTab = MainTab.DIARY
                        }
                    )
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.MailOutline,
                        title = if (isUrdu) "مستقبل کا خط" else "Future Letter",
                        subtitle = if (isUrdu) "ٹائم کیپسول" else "Time capsule",
                        accentColor = mintTint,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            activeHub = null
                            capsuleComposerNonce += 1
                            activeTab = MainTab.CAPSULES
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Mood,
                        title = if (isUrdu) "موڈ ٹریکر" else "Log Mood",
                        subtitle = if (isUrdu) "کیفیت و رجحان" else "Check-in log",
                        accentColor = lavenderTint,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            activeHub = HubDestination.MOOD_TRACKER
                        }
                    )
                    QuickActionTile(
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Timeline,
                        title = if (isUrdu) "روزانہ ٹائم لائن" else "Daily Timeline",
                        subtitle = if (isUrdu) "دن کی ترتیب" else "Day activity",
                        accentColor = accentPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showQuickActions = false
                            showSettings = false
                            activeHub = HubDestination.DAILY_TIMELINE
                        }
                    )
                }
                QuickActionRow(
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Call,
                    title = if (isUrdu) "بااعتماد رابطے" else "Trusted Contacts",
                    subtitle = if (isUrdu) "ذاتی سپورٹ رابطے اور فوری ڈائلر" else "Personal support contacts & helpline info",
                    accentColor = mintTint,
                    onClick = {
                        showQuickActions = false
                        showSettings = false
                        activeHub = HubDestination.TRUSTED_CONTACTS
                    }
                )
                Spacer(Modifier.height(HumdamSpacing.lg))
            }
        }
    }

    ConversationHistorySheet(
        isOpen = showHistorySheet,
        darkTheme = darkTheme,
        isUrdu = isUrdu,
        accentPalette = prefs.accentPalette,
        entries = conversationHistory,
        accessibilityHelper = accessibilityHelper,
        onDeleteEntry = { entryId ->
            scope.launch { db.conversationHistoryDao().deleteById(entryId) }
        },
        onClearAll = {
            scope.launch { db.conversationHistoryDao().deleteAll() }
        },
        onDismiss = { showHistorySheet = false }
    )

    if (showNotifExplainer) {
        AlertDialog(
            onDismissRequest = {
                showNotifExplainer = false
                scope.launch { prefsStore.savePrefs(prefs.copy(notifPermissionPromptShown = true)) }
            },
            containerColor = humdamDialogContainerColor(darkTheme),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = accentPrimary
                )
            },
            title = {
                UrduSafeText(
                    text = if (isUrdu) "ہمدم کی پیاری یاددہانیاں" else "Gentle Companion Check-Ins",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                UrduSafeText(
                    if (isUrdu) {
                        "ہمدم صبح، دوپہر، شام اور رات کو آپ کا حال پوچھنے اور پانی، خوراک و آرام کی یاد دلانے کے لیے آف لائن نوٹیفکیشن بھیج سکتا ہے۔ کوئی انٹرنیٹ یا اشتہار شامل نہیں۔"
                    } else {
                        "Humdam can send warm, 100% offline morning, afternoon, evening, and night check-ins plus gentle water and meal reminders. You stay in complete control with Quiet Hours anytime."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotifExplainer = false
                        scope.launch { prefsStore.savePrefs(prefs.copy(notifPermissionPromptShown = true)) }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                HumdamNotificationWorker.syncSchedules(context, prefs)
                            }
                        } else {
                            HumdamNotificationWorker.syncSchedules(context, prefs)
                        }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "اجازت دیں" else "Enable Notifications", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNotifExplainer = false
                        scope.launch { prefsStore.savePrefs(prefs.copy(notifPermissionPromptShown = true)) }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "ابھی نہیں" else "Not Now")
                }
            }
        )
    }

    if (showNotifDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showNotifDeniedDialog = false },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = {
                UrduSafeText(if (isUrdu) "نوٹیفکیشن اجازت بند ہے" else "Notifications Are Currently Off")
            },
            text = {
                UrduSafeText(
                    if (isUrdu) {
                        "کوئی بات نہیں—آپ ہوم اسکرین پر تمام فیچرز استعمال کر سکتے ہیں، یا جب چاہیں اینڈرائیڈ سیٹنگز سے نوٹیفکیشن آن کر سکتے ہیں۔"
                    } else {
                        "No problem—you can use every feature inside Humdam right away, or turn notifications on later from Android Notification Settings."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotifDeniedDialog = false
                        runCatching {
                            context.startActivity(
                                HumdamNotificationWorker.openAppNotificationSettingsIntent(context)
                            )
                        }
                    }
                ) {
                    UrduSafeText(if (isUrdu) "سیٹنگز کھولیں" else "Open Android Settings", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotifDeniedDialog = false }) {
                    UrduSafeText(if (isUrdu) "بند کریں" else "Close")
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    darkTheme: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassInsetSurface(
        darkTheme = darkTheme,
        cornerRadius = HumdamRadius.md,
        accentColor = accentColor,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = if (darkTheme) 0.22f else 0.14f))
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(10.dp))
        UrduSafeText(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        UrduSafeText(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickActionRow(
    darkTheme: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    LiquidGlassInsetSurface(
        darkTheme = darkTheme,
        cornerRadius = HumdamRadius.md,
        accentColor = accentColor,
        contentPadding = PaddingValues(HumdamSpacing.md),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = if (darkTheme) 0.22f else 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                UrduSafeText(title, fontWeight = FontWeight.SemiBold)
                UrduSafeText(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
