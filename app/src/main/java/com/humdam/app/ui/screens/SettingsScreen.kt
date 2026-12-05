package com.humdam.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.ConversationStyle
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.EnglishTypographyStyle
import com.humdam.app.data.FontSizeTier
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.ThemeMode
import com.humdam.app.data.UserPrefs
import com.humdam.app.ui.theme.ExerciseVectorIcon
import com.humdam.app.ui.theme.HumdamBannerTone
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassLoadingState
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassSectionHeader
import com.humdam.app.ui.theme.LiquidGlassStatusBanner
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LtrIsolated
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.ui.theme.accentSparkColor
import com.humdam.app.ui.theme.humdamDialogContainerColor
import com.humdam.app.ui.theme.humdamSwitchColors
import com.humdam.app.util.HumdamNotificationWorker
import com.humdam.app.util.PinSecurityHelper
import com.humdam.app.util.QuietHoursHelper
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    prefs: UserPrefs,
    biometricHardwareAvailable: Boolean = true,
    isBackupBusy: Boolean = false,
    conversationHistoryCount: Int = 0,
    onOpenConversationHistory: () -> Unit = {},
    onOpenLegalSection: (LegalSection) -> Unit = {},
    onUpdatePrefs: (UserPrefs) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onLockNow: () -> Unit,
    onResetOnboardingOnly: () -> Unit,
    onResetAppConfirmed: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isUrdu = prefs.languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(prefs.accentPalette)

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
    var nameDraft by remember(prefs.preferredName) { mutableStateOf(prefs.preferredName) }
    var pinDraft by remember { mutableStateOf("") }
    var questionDraft by remember(prefs.pinRecoveryQuestion) { mutableStateOf(prefs.pinRecoveryQuestion) }
    var answerDraft by remember { mutableStateOf("") }
    var generatedRecoveryKey by remember { mutableStateOf<String?>(null) }
    var privacyStatus by remember { mutableStateOf<Pair<HumdamBannerTone, String>?>(null) }

    var resetStep by remember { mutableIntStateOf(0) } // 1 = choice dialog, 2 = full wipe confirm
    var notifsActuallyEnabled by remember {
        mutableStateOf(HumdamNotificationWorker.areNotificationsActuallyEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifsActuallyEnabled = HumdamNotificationWorker.areNotificationsActuallyEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifsActuallyEnabled = HumdamNotificationWorker.areNotificationsActuallyEnabled(context)
        if (granted) {
            HumdamNotificationWorker.syncSchedules(context, prefs)
            Toast.makeText(
                context,
                if (isUrdu) "نوٹیفکیشن فعال ہو گئے" else "Notifications enabled",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                if (isUrdu) "براہ کرم اینڈرائیڈ سیٹنگز سے اجازت دیں" else "Permission denied — use Android Notification Settings below",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun copyToClipboard(label: String, text: String, toastMsg: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
    }

    fun openTimePicker(currentHHmm: String, fallbackH: Int, fallbackM: Int, onPicked: (String) -> Unit) {
        val current = QuietHoursHelper.parseHHmm(currentHHmm, fallbackH, fallbackM)
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onPicked(String.format(Locale.ENGLISH, "%02d:%02d", hourOfDay, minute))
            },
            current.hour,
            current.minute,
            false
        ).show()
    }

    fun sendPreviewOrAskPermission(type: String) {
        if (!HumdamNotificationWorker.areNotificationsActuallyEnabled(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    return
                }
            }
            runCatching {
                context.startActivity(HumdamNotificationWorker.openAppNotificationSettingsIntent(context))
            }
            return
        }
        HumdamNotificationWorker.showGentleNotification(
            context = context,
            type = type,
            isUrdu = isUrdu,
            prefs = prefs,
            forcePreview = true
        )
    }

    val currentFontTier = FontSizeTier.fromScale(prefs.fontScale)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = HumdamSpacing.lg, end = HumdamSpacing.lg, top = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.lg)
    ) {
        LiquidGlassSectionHeader(
            title = if (isUrdu) "ترتیبات اور تعارف" else "Settings & Preferences",
            subtitle = if (isUrdu) "ذاتی پسند، پرائیویسی اور آف لائن کنٹرول" else "Personalization, accessibility, privacy & offline backups",
            accentColor = accentPrimary
        )

        // 1. Profile Name & Language Mode (Strictly English & Urdu only)
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "نام اور زبان" else "Profile & Language",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = if (isUrdu) "پسندیدہ نام" else "Preferred Name",
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isUrdu) "محفوظ" else "Save",
                    onClick = {
                        onUpdatePrefs(prefs.copy(preferredName = nameDraft.trim()))
                        Toast.makeText(
                            context,
                            if (isUrdu) "نام محفوظ ہو گیا" else "Preferred name saved",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    accentPalette = prefs.accentPalette
                )
            }
            Spacer(Modifier.height(HumdamSpacing.md))
            UrduSafeText(
                text = if (isUrdu) "ایپ کی زبان" else "Display Language",
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                listOf(
                    LanguageMode.ENGLISH to "English",
                    LanguageMode.URDU to "اردو (RTL)"
                ).forEach { (mode, label) ->
                    LiquidGlassChip(
                        label = label,
                        selected = prefs.languageMode == mode,
                        onClick = { onUpdatePrefs(prefs.copy(languageMode = mode)) },
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        showCheck = true
                    )
                }
            }
        }

        // 2. Accent Color Picker (6 Custom Tri-Color Palettes)
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "رنگوں کا انتخاب (6 تھیمز)" else "App Theme Palettes (6 Options)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "ہر تھیم میں 3 منتخب رنگ شامل ہیں جو پوری ایپ کے بٹن، کارڈز اور بیک گراؤنڈ پر لاگو ہوتے ہیں۔"
                } else {
                    "Each tri-color palette transforms backgrounds, cards, buttons, and highlights across the app."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(HumdamSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                AccentPalette.entries.chunked(2).forEach { rowPalettes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        rowPalettes.forEach { palette ->
                            val selected = prefs.accentPalette == palette
                            val cardAccent = if (darkTheme) Color(palette.lightTintHex) else Color(palette.primaryHex)
                            val sparkCol = accentSparkColor(palette)
                            val swatchBorder = if (darkTheme) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.18f)
                            LiquidGlassInsetSurface(
                                darkTheme = darkTheme,
                                selected = selected,
                                accentColor = cardAccent,
                                cornerRadius = HumdamRadius.md,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                onClick = {
                                    onUpdatePrefs(prefs.copy(accentPalette = palette))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 82.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color(palette.baseHex))
                                                .border(1.2.dp, swatchBorder, CircleShape)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color(palette.secondaryHex))
                                                .border(1.2.dp, swatchBorder, CircleShape)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(sparkCol)
                                                .border(1.2.dp, swatchBorder, CircleShape)
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(cardAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = if (isUrdu) "منتخب" else "Selected",
                                                tint = if (darkTheme) Color(palette.darkBgHex) else Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                UrduSafeText(
                                    text = if (isUrdu) palette.titleUr else palette.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) cardAccent else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Theme Mode, Font Size, English Typography, High Contrast & Reduced Motion
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "تھیم، فونٹ اور سہولت" else "Theme, Font Size & Accessibility",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                listOf(
                    ThemeMode.LIGHT to (if (isUrdu) "لائٹ" else "Light"),
                    ThemeMode.DARK to (if (isUrdu) "ڈارک" else "Dark"),
                    ThemeMode.SYSTEM to (if (isUrdu) "سسٹم" else "System")
                ).forEach { (mode, label) ->
                    LiquidGlassChip(
                        label = label,
                        selected = prefs.themeMode == mode,
                        onClick = { onUpdatePrefs(prefs.copy(themeMode = mode)) },
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        showCheck = true
                    )
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))
            UrduSafeText(
                text = if (isUrdu) "تحریر کا سائز" else "Adjustable Font Size",
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                FontSizeTier.entries.forEach { tier ->
                    LiquidGlassChip(
                        label = if (isUrdu) tier.titleUr else tier.titleEn,
                        selected = currentFontTier == tier,
                        onClick = { onUpdatePrefs(prefs.copy(fontScale = tier.scale)) },
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        showCheck = true
                    )
                }
            }

            Spacer(Modifier.height(HumdamSpacing.md))
            UrduSafeText(
                text = if (isUrdu) "انگریزی فونٹ" else "English Font Style",
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                EnglishTypographyStyle.entries.forEach { styleOpt ->
                    LiquidGlassChip(
                        label = if (isUrdu) styleOpt.titleUr else styleOpt.titleEn,
                        selected = prefs.englishFont == styleOpt,
                        onClick = { onUpdatePrefs(prefs.copy(englishFont = styleOpt)) },
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        showCheck = true
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )

            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "واضح کنٹراسٹ موڈ (High Contrast)" else "High Contrast Borders & Text",
                checked = prefs.highContrast,
                onCheckedChange = { onUpdatePrefs(prefs.copy(highContrast = it)) }
            )

            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "حرکت میں کمی (Reduced Motion)" else "Reduce Animations & Motion",
                checked = prefs.reducedMotion,
                onCheckedChange = { onUpdatePrefs(prefs.copy(reducedMotion = it)) }
            )
        }

        // 4. Support Category Switcher
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "سہولت کی کیٹیگری" else "Support Categories",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                DisabilityCategory.entries.forEach { cat ->
                    val active = prefs.selectedDisabilities.contains(cat.id)
                    LiquidGlassInsetSurface(
                        darkTheme = darkTheme,
                        selected = active,
                        accentColor = accentPrimary,
                        contentPadding = PaddingValues(HumdamSpacing.md),
                        onClick = {
                            val current = prefs.selectedDisabilities
                            val next = if (active && current.size > 1) current - cat.id else current + cat.id
                            onUpdatePrefs(prefs.copy(selectedDisabilities = next))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                        ) {
                            ExerciseVectorIcon(category = cat.id, tint = accentPrimary)
                            Column(modifier = Modifier.weight(1f)) {
                                UrduSafeText(
                                    text = if (isUrdu) cat.titleUr else cat.titleEn,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                                UrduSafeText(
                                    text = if (isUrdu) cat.subtitleUr else cat.subtitleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (active) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = if (isUrdu) "فعال" else "Active",
                                    tint = accentPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Privacy Lock (Salted Hashed PIN + Biometric + PIN Recovery Question & Key)
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "پرائیویسی لاک اور پن" else "Privacy Lock & Biometrics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))

            privacyStatus?.let { (tone, msg) ->
                LiquidGlassStatusBanner(
                    darkTheme = darkTheme,
                    tone = tone,
                    message = msg,
                    onDismiss = { privacyStatus = null }
                )
                Spacer(Modifier.height(HumdamSpacing.sm))
            }

            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "4 ہندسوں کا حفاظتی پن فعال کریں" else "Enable 4-Digit Privacy PIN",
                checked = prefs.pinEnabled,
                onCheckedChange = { enabled ->
                    if (!enabled) {
                        onUpdatePrefs(prefs.copy(pinEnabled = false))
                        privacyStatus = HumdamBannerTone.INFO to if (isUrdu) "پن لاک عارضی طور پر بند کر دیا گیا" else "Privacy PIN lock disabled."
                    } else if (prefs.hasPinConfigured()) {
                        onUpdatePrefs(prefs.copy(pinEnabled = true))
                        privacyStatus = HumdamBannerTone.SUCCESS to if (isUrdu) "پن لاک فعال ہو گیا" else "Privacy PIN lock enabled."
                    } else if (pinDraft.length == 4) {
                        onUpdatePrefs(prefs.withHashedPin(pinDraft, enable = true))
                        pinDraft = ""
                        privacyStatus = HumdamBannerTone.SUCCESS to if (isUrdu) "پن محفوظ اور فعال ہو گیا" else "Privacy PIN hashed & enabled."
                    } else {
                        privacyStatus = HumdamBannerTone.WARNING to if (isUrdu) {
                            "براہ کرم نیچے 4 ہندسوں کا پن درج کر کے محفوظ کریں"
                        } else {
                            "Enter a 4-digit PIN below and tap Save PIN."
                        }
                    }
                }
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassTextField(
                    value = pinDraft,
                    onValueChange = { input -> pinDraft = input.filter { it.isDigit() }.take(4) },
                    label = if (prefs.hasPinConfigured()) {
                        if (isUrdu) "نیا 4 ہندسوں کا پن تبدیل کریں" else "Set New 4-Digit PIN"
                    } else {
                        if (isUrdu) "نیا 4 ہندسوں کا پن" else "Create 4-Digit PIN"
                    },
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isUrdu) "پن محفوظ" else "Save PIN",
                    onClick = {
                        if (pinDraft.length == 4) {
                            onUpdatePrefs(prefs.withHashedPin(pinDraft, enable = true))
                            pinDraft = ""
                            privacyStatus = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                "پرائیویسی پن انکرپٹ ہو کر محفوظ ہو گیا"
                            } else {
                                "Privacy PIN securely hashed & enabled."
                            }
                        }
                    },
                    accentPalette = prefs.accentPalette,
                    enabled = pinDraft.length == 4
                )
            }

            Spacer(Modifier.height(HumdamSpacing.sm))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = accentPrimary)
                    Column {
                        UrduSafeText(if (isUrdu) "فنگر پرنٹ / بائیومیٹرک ان لاک" else "Biometric Unlock")
                        if (!biometricHardwareAvailable) {
                            UrduSafeText(
                                text = if (isUrdu) "اس ڈیوائس پر بائیومیٹرک سیٹ اپ نہیں" else "Not enrolled on this device",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Switch(
                    checked = prefs.biometricEnabled,
                    enabled = biometricHardwareAvailable,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(biometricEnabled = it)) },
                    colors = humdamSwitchColors(darkTheme, prefs.accentPalette)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )

            // Offline PIN Recovery Setup (Security Question + 8-Char Recovery Key)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "پن بھول جانے کی صورت میں ریکوری" else "Offline PIN Recovery Setup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "مکمل آف لائن رہتے ہوئے پن بحال کرنے کے لیے سیکیورٹی سوال یا 8 حروف کی ریکوری کی محفوظ کریں۔"
                } else {
                    "Configure an offline Security Question or 8-char Recovery Key so you never lose access to your locked diary."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            LiquidGlassTextField(
                value = questionDraft,
                onValueChange = { questionDraft = it },
                label = if (isUrdu) "سیکیورٹی سوال (مثلاً: میرے بچپن کا پسندیدہ شہر؟)" else "Security Question (e.g., Favorite childhood city?)",
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassTextField(
                    value = answerDraft,
                    onValueChange = { answerDraft = it },
                    label = if (prefs.pinRecoveryAnswerHash.isNotBlank()) {
                        if (isUrdu) "نیا خفیہ جواب درج کریں" else "Update secret answer"
                    } else {
                        if (isUrdu) "خفیہ جواب لکھیں" else "Secret answer"
                    },
                    darkTheme = darkTheme,
                    accentPalette = prefs.accentPalette,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isUrdu) "سوال محفوظ" else "Save",
                    onClick = {
                        if (questionDraft.trim().isNotBlank() && answerDraft.trim().isNotBlank()) {
                            onUpdatePrefs(prefs.withRecoveryQuestion(questionDraft, answerDraft))
                            answerDraft = ""
                            privacyStatus = HumdamBannerTone.SUCCESS to if (isUrdu) {
                                "سیکیورٹی سوال اور خفیہ جواب انکرپٹ ہو کر محفوظ ہو گئے"
                            } else {
                                "Security question saved securely."
                            }
                        }
                    },
                    accentPalette = prefs.accentPalette,
                    enabled = questionDraft.trim().isNotBlank() && answerDraft.trim().isNotBlank()
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = if (prefs.pinRecoveryKeyHash.isNotBlank()) {
                        if (isUrdu) "نئی ریکوری کی بنائیں" else "Regenerate Recovery Key"
                    } else {
                        if (isUrdu) "8-حروف ریکوری کی بنائیں" else "Generate Recovery Key"
                    },
                    onClick = {
                        val rawKey = PinSecurityHelper.generateRecoveryKey()
                        onUpdatePrefs(prefs.withRecoveryKeyHash(rawKey))
                        generatedRecoveryKey = rawKey
                    },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Key,
                    modifier = Modifier.weight(1f)
                )
                if (prefs.isPinLockActive()) {
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) "ابھی لاک کریں" else "Lock App Now",
                        onClick = onLockNow,
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Lock,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5.5 Smart Companion Conversation Style & History
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Forum, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "ہمدم گفتگو کا انداز" else "Smart Companion Tone",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "منتخب کریں کہ ہمدم چیک ان اور نوٹیفکیشن میں کس انداز میں بات کرے۔"
                } else {
                    "Choose how Humdam responds to your offline daily check-ins and notification replies."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(HumdamSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                ConversationStyle.entries.forEach { styleOpt ->
                    val selected = prefs.conversationStyle == styleOpt
                    LiquidGlassInsetSurface(
                        darkTheme = darkTheme,
                        selected = selected,
                        accentColor = accentPrimary,
                        contentPadding = PaddingValues(HumdamSpacing.md),
                        onClick = { onUpdatePrefs(prefs.copy(conversationStyle = styleOpt)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                UrduSafeText(
                                    text = if (isUrdu) styleOpt.titleUr else styleOpt.titleEn,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                )
                                UrduSafeText(
                                    text = if (isUrdu) styleOpt.descUr else styleOpt.descEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = accentPrimary)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(HumdamSpacing.md))
            LiquidGlassOutlinedButton(
                text = if (isUrdu) {
                    "گفتگو کی ہسٹری دیکھیں ($conversationHistoryCount)"
                } else {
                    "View Conversation History ($conversationHistoryCount)"
                },
                onClick = onOpenConversationHistory,
                darkTheme = darkTheme,
                icon = Icons.Rounded.History,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 6. Smart Check-In Schedule, Quiet Hours & Offline Care Notifications
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "روزمرہ چیک ان اور یاددہانیاں" else "Check-In Schedule & Reminders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))

            val notifAccent = if (notifsActuallyEnabled) {
                if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
            } else {
                MaterialTheme.colorScheme.error
            }
            LiquidGlassInsetSurface(
                darkTheme = darkTheme,
                selected = notifsActuallyEnabled,
                accentColor = notifAccent,
                modifier = Modifier.fillMaxWidth()
            ) {
                UrduSafeText(
                    text = if (notifsActuallyEnabled) {
                        if (isUrdu) "نوٹیفکیشن کی اجازت فعال ہے" else "System Notifications: Enabled"
                    } else {
                        if (isUrdu) "نوٹیفکیشن کی اجازت ابھی بند ہے" else "System Notifications: Permission Needed"
                    },
                    fontWeight = FontWeight.Bold,
                    color = notifAccent
                )
                Spacer(Modifier.height(4.dp))
                UrduSafeText(
                    text = if (notifsActuallyEnabled) {
                        if (isUrdu) {
                            "ہمدم آپ کے مقرر کردہ اوقات پر آف لائن چیک ان اور خیال کی یاددہانیاں بھیج سکتا ہے۔"
                        } else {
                            "Humdam can deliver your scheduled offline check-ins and gentle care reminders."
                        }
                    } else {
                        if (isUrdu) {
                            "جب تک اینڈرائیڈ کی اجازت نہیں دی جاتی، یاددہانی نوٹیفکیشن ظاہر نہیں ہوں گے۔"
                        } else {
                            "Reminders will stay quiet until notification permission is enabled in Android."
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!notifsActuallyEnabled) {
                    Spacer(Modifier.height(HumdamSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            LiquidGlassButton(
                                text = if (isUrdu) "اجازت دیں" else "Grant Permission",
                                onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                accentPalette = prefs.accentPalette,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        LiquidGlassOutlinedButton(
                            text = if (isUrdu) "اینڈرائیڈ سیٹنگز" else "Open Settings",
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        HumdamNotificationWorker.openAppNotificationSettingsIntent(context)
                                    )
                                }
                            },
                            darkTheme = darkTheme,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(HumdamSpacing.sm))
            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "روزانہ 4 اوقات کے حال احوال" else "Daily Companion Check-Ins",
                checked = prefs.checkInsEnabled,
                onCheckedChange = {
                    val updated = prefs.copy(checkInsEnabled = it)
                    onUpdatePrefs(updated)
                    HumdamNotificationWorker.syncSchedules(context, updated)
                }
            )

            if (prefs.checkInsEnabled) {
                Spacer(Modifier.height(HumdamSpacing.xs))
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    CheckInTimeRow(
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        isUrdu = isUrdu,
                        label = if (isUrdu) "صبح کا چیک ان" else "Morning Check-In",
                        timeText = QuietHoursHelper.formatHHmm12h(prefs.morningCheckInTime, 9, 0, isUrdu),
                        enabled = prefs.morningCheckInEnabled,
                        onToggle = {
                            val updated = prefs.copy(morningCheckInEnabled = it)
                            onUpdatePrefs(updated)
                            HumdamNotificationWorker.syncSchedules(context, updated)
                        },
                        onPickTime = {
                            openTimePicker(prefs.morningCheckInTime, 9, 0) { hhmm ->
                                val updated = prefs.copy(morningCheckInTime = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        }
                    )
                    CheckInTimeRow(
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        isUrdu = isUrdu,
                        label = if (isUrdu) "دوپہر کا چیک ان" else "Afternoon Check-In",
                        timeText = QuietHoursHelper.formatHHmm12h(prefs.afternoonCheckInTime, 14, 0, isUrdu),
                        enabled = prefs.afternoonCheckInEnabled,
                        onToggle = {
                            val updated = prefs.copy(afternoonCheckInEnabled = it)
                            onUpdatePrefs(updated)
                            HumdamNotificationWorker.syncSchedules(context, updated)
                        },
                        onPickTime = {
                            openTimePicker(prefs.afternoonCheckInTime, 14, 0) { hhmm ->
                                val updated = prefs.copy(afternoonCheckInTime = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        }
                    )
                    CheckInTimeRow(
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        isUrdu = isUrdu,
                        label = if (isUrdu) "شام کا چیک ان" else "Evening Check-In",
                        timeText = QuietHoursHelper.formatHHmm12h(prefs.eveningCheckInTime, 18, 30, isUrdu),
                        enabled = prefs.eveningCheckInEnabled,
                        onToggle = {
                            val updated = prefs.copy(eveningCheckInEnabled = it)
                            onUpdatePrefs(updated)
                            HumdamNotificationWorker.syncSchedules(context, updated)
                        },
                        onPickTime = {
                            openTimePicker(prefs.eveningCheckInTime, 18, 30) { hhmm ->
                                val updated = prefs.copy(eveningCheckInTime = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        }
                    )
                    CheckInTimeRow(
                        darkTheme = darkTheme,
                        accentPalette = prefs.accentPalette,
                        isUrdu = isUrdu,
                        label = if (isUrdu) "رات کا چیک ان" else "Night Check-In",
                        timeText = QuietHoursHelper.formatHHmm12h(prefs.nightCheckInTime, 21, 30, isUrdu),
                        enabled = prefs.nightCheckInEnabled,
                        onToggle = {
                            val updated = prefs.copy(nightCheckInEnabled = it)
                            onUpdatePrefs(updated)
                            HumdamNotificationWorker.syncSchedules(context, updated)
                        },
                        onPickTime = {
                            openTimePicker(prefs.nightCheckInTime, 21, 30) { hhmm ->
                                val updated = prefs.copy(nightCheckInTime = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        }
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "خاموش اوقات (Quiet Hours)" else "Quiet Hours",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "آرام کے وقت معمول کے نوٹیفکیشن روکیں" else "Pause routine reminders during sleep hours",
                checked = prefs.quietHoursEnabled,
                onCheckedChange = {
                    val updated = prefs.copy(quietHoursEnabled = it)
                    onUpdatePrefs(updated)
                    HumdamNotificationWorker.syncSchedules(context, updated)
                }
            )
            if (prefs.quietHoursEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                ) {
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) {
                            "شروع: ${QuietHoursHelper.formatHHmm12h(prefs.quietHoursStart, 22, 30, true)}"
                        } else {
                            "Start: ${QuietHoursHelper.formatHHmm12h(prefs.quietHoursStart, 22, 30, false)}"
                        },
                        onClick = {
                            openTimePicker(prefs.quietHoursStart, 22, 30) { hhmm ->
                                val updated = prefs.copy(quietHoursStart = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) {
                            "اختتام: ${QuietHoursHelper.formatHHmm12h(prefs.quietHoursEnd, 7, 0, true)}"
                        } else {
                            "End: ${QuietHoursHelper.formatHHmm12h(prefs.quietHoursEnd, 7, 0, false)}"
                        },
                        onClick = {
                            openTimePicker(prefs.quietHoursEnd, 7, 0) { hhmm ->
                                val updated = prefs.copy(quietHoursEnd = hhmm)
                                onUpdatePrefs(updated)
                                HumdamNotificationWorker.syncSchedules(context, updated)
                            }
                        },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )

            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "پانی پینے کی یاددہانی" else "Water Sip Reminders",
                checked = prefs.waterRemindersEnabled,
                onCheckedChange = {
                    val updated = prefs.copy(waterRemindersEnabled = it)
                    onUpdatePrefs(updated)
                    HumdamNotificationWorker.syncSchedules(context, updated)
                }
            )
            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "خوراک کی یاددہانی" else "Meal Nourishment Reminders",
                checked = prefs.mealRemindersEnabled,
                onCheckedChange = {
                    val updated = prefs.copy(mealRemindersEnabled = it)
                    onUpdatePrefs(updated)
                    HumdamNotificationWorker.syncSchedules(context, updated)
                }
            )
            ReminderSwitchRow(
                darkTheme = darkTheme,
                accentPalette = prefs.accentPalette,
                label = if (isUrdu) "نرم ورزش کی یاددہانی" else "Gentle Stretch Reminders",
                checked = prefs.exerciseRemindersEnabled,
                onCheckedChange = {
                    val updated = prefs.copy(exerciseRemindersEnabled = it)
                    onUpdatePrefs(updated)
                    HumdamNotificationWorker.syncSchedules(context, updated)
                }
            )

            Spacer(Modifier.height(HumdamSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "نمونہ یاددہانی" else "Preview Water",
                    onClick = { sendPreviewOrAskPermission(HumdamNotificationWorker.TYPE_WATER) },
                    darkTheme = darkTheme,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = if (isUrdu) "نمونہ چیک ان" else "Preview Check-In",
                    onClick = { sendPreviewOrAskPermission(HumdamNotificationWorker.TYPE_CHECKIN_MORNING) },
                    accentPalette = prefs.accentPalette,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7. Offline Backup & Restore (with busy indicator + preview/merge support)
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "آف لائن بیک اپ اور بحالی" else "Offline Backup & Restore",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(HumdamSpacing.sm))
            UrduSafeText(
                text = if (isUrdu) {
                    "آپ کا تمام ڈیٹا (ڈائری، وائس نوٹس، خطوط اور ترتیبات) 100% آف لائن محفوظ ہے۔"
                } else {
                    "All diary entries, voice notes, capsules, and habits export strictly offline with safe Merge or Replace restore."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            if (isBackupBusy) {
                Spacer(Modifier.height(HumdamSpacing.sm))
                LiquidGlassLoadingState(
                    darkTheme = darkTheme,
                    message = if (isUrdu) "بیک اپ فائل پراسیس ہو رہی ہے..." else "Preparing backup package...",
                    accentPalette = prefs.accentPalette
                )
            }
            Spacer(Modifier.height(HumdamSpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassButton(
                    text = if (isUrdu) "بیک اپ" else "Export",
                    onClick = onExportBackup,
                    enabled = !isBackupBusy,
                    accentPalette = prefs.accentPalette,
                    icon = Icons.Rounded.Download,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "بحال کریں" else "Restore",
                    onClick = onImportBackup,
                    enabled = !isBackupBusy,
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Upload,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 8. About Hamdam Section
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "ہمدم کے بارے میں" else "About Hamdam",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "ہمدم ایک ہمہ جہت، 100 فیصد آف لائن ذاتی نگہداشت کا ساتھی اور پُرسکون ذاتی روزنامچہ ہے، جسے آپ کے جسم، ذہن اور روزمرہ معمولات کی خاموشی اور مکمل رازداری کے ساتھ دیکھ بھال کے لیے بنایا گیا ہے۔"
                } else {
                    "Humdam is an all-in-one, 100% offline personal wellness companion and private digital sanctuary designed to help you manage your body, mind, and daily routine in peace."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(HumdamSpacing.sm))
            UrduSafeText(
                text = if (isUrdu) {
                    "روزانہ چیک ان، پانی اور خوراک کی نگہداشت، آسان مشقیں، تحریری و صوتی ڈائری، مستقبل کے نام ٹائم کیپسول، موڈ ٹریکنگ، ہفتہ وار پی ڈی ایف رپورٹ اور قابلِ اعتماد رابطوں کو مکمل رازداری کے ساتھ صرف اپنے ڈیوائس پر محفوظ رکھیں۔"
                } else {
                    "Stay on top of hydration, meals, and daily check-ins, follow adaptive guided exercises, save private written and voice diary notes, seal Time Capsules, track moods and weekly reports, and keep trusted contacts close—completely offline."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = HumdamSpacing.md),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )
            LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UrduSafeText(
                        text = if (isUrdu) "تخلیق کار" else "Created by",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    UrduSafeText(
                        text = if (isUrdu) "محمد عالیان عمر" else "Muhammad Aliyaan Umar",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                }
                Spacer(Modifier.height(HumdamSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UrduSafeText(
                        text = if (isUrdu) "ایپ ورژن" else "App Version",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LtrIsolated {
                        UrduSafeText(
                            text = installedVersion,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 9. Legal, Privacy & Features Section
        LiquidGlassCard(darkTheme = darkTheme) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                modifier = Modifier.semantics { heading() }
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = accentPrimary)
                UrduSafeText(
                    text = if (isUrdu) "قانونی معلومات، پرائیویسی اور خصوصیات" else "Legal, Privacy & Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "شرائط و ضوابط، آف لائن پرائیویسی پالیسی اور تمام خصوصیات کی مکمل فہرست کسی بھی وقت پڑھیں۔"
                } else {
                    "Read clear terms, our zero-internet Privacy Policy, and the complete feature guide anytime."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(HumdamSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "شرائط و ضوابط (Terms & Conditions)" else "Terms & Conditions",
                    onClick = { onOpenLegalSection(LegalSection.TERMS) },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.Gavel,
                    modifier = Modifier.fillMaxWidth()
                )
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "پرائیویسی پالیسی (Privacy Policy)" else "Privacy Policy",
                    onClick = { onOpenLegalSection(LegalSection.PRIVACY) },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.PrivacyTip,
                    modifier = Modifier.fillMaxWidth()
                )
                LiquidGlassOutlinedButton(
                    text = if (isUrdu) "ایپ کی مکمل خصوصیات (App Features)" else "App Features",
                    onClick = { onOpenLegalSection(LegalSection.FEATURES) },
                    darkTheme = darkTheme,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 10. Reset App
        LiquidGlassCard(darkTheme = darkTheme) {
            UrduSafeText(
                text = if (isUrdu) "ایپ ری سیٹ کریں" else "Reset & Onboarding",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(4.dp))
            UrduSafeText(
                text = if (isUrdu) {
                    "چاہیں تو صرف ابتدائی تعارف دوبارہ دیکھیں یا تمام مقامی ڈیٹا صاف کریں۔"
                } else {
                    "Re-run setup onboarding without losing your diary, or wipe all local data cleanly."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(HumdamSpacing.md))
            LiquidGlassOutlinedButton(
                text = if (isUrdu) "ری سیٹ کے اختیارات" else "Reset Options",
                onClick = { resetStep = 1 },
                darkTheme = darkTheme,
                icon = Icons.Rounded.DeleteForever,
                contentColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }

    generatedRecoveryKey?.let { rawKey ->
        AlertDialog(
            onDismissRequest = { generatedRecoveryKey = null },
            containerColor = humdamDialogContainerColor(darkTheme),
            icon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = accentPrimary) },
            title = {
                UrduSafeText(
                    text = if (isUrdu) "آف لائن ریکوری کی محفوظ کریں" else "Save Your Recovery Key",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    UrduSafeText(
                        if (isUrdu) {
                            "اس کوڈ کو کسی محفوظ جگہ لکھ کر رکھ لیں۔ اگر آپ اپنا پن بھول جائیں تو یہ آف لائن پن بحال کرے گا:"
                        } else {
                            "Write down or copy this key safely. For your security it is stored hashed on-device and shown only once:"
                        }
                    )
                    LiquidGlassInsetSurface(
                        darkTheme = darkTheme,
                        selected = true,
                        accentColor = accentPrimary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rawKey,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) "ریکوری کی کاپی کریں" else "Copy Key",
                        onClick = {
                            copyToClipboard(
                                label = "Humdam Recovery Key",
                                text = rawKey,
                                toastMsg = if (isUrdu) "ریکوری کی کاپی ہو گئی" else "Recovery key copied"
                            )
                        },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.ContentCopy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { generatedRecoveryKey = null }) {
                    UrduSafeText(if (isUrdu) "محفوظ کر لیا" else "Done", color = Color.White)
                }
            }
        )
    }

    if (resetStep == 1) {
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "ری سیٹ کا انتخاب" else "Choose Reset Option") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                    UrduSafeText(
                        if (isUrdu) "آپ صرف سیٹ اپ دوبارہ چلانا چاہتے ہیں یا تمام مقامی ڈیٹا صاف کرنا چاہتے ہیں؟"
                        else "Would you like to re-run onboarding while keeping your records, or clear all local data?"
                    )
                    LiquidGlassOutlinedButton(
                        text = if (isUrdu) "صرف سیٹ اپ دوبارہ چلائیں" else "Reset Onboarding Only",
                        onClick = {
                            resetStep = 0
                            onResetOnboardingOnly()
                        },
                        darkTheme = darkTheme,
                        icon = Icons.Rounded.RestartAlt,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { resetStep = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "تمام ڈیٹا مٹائیں" else "Clear All Data", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetStep = 0 }) {
                    UrduSafeText(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    } else if (resetStep == 2) {
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            containerColor = humdamDialogContainerColor(darkTheme),
            title = { UrduSafeText(if (isUrdu) "آخری تصدیق" else "Final Confirmation") },
            text = {
                UrduSafeText(
                    if (isUrdu) "مٹایا گیا ڈیٹا واپس نہیں آئے گا۔ کیا آپ مکمل ری سیٹ کرنے کی تصدیق کرتے ہیں؟"
                    else "This action cannot be undone. Are you sure you want to delete all diary entries, capsules, and preferences?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        resetStep = 0
                        HumdamNotificationWorker.cancelAll(context)
                        onResetAppConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    UrduSafeText(if (isUrdu) "جی ہاں، ری سیٹ کریں" else "Yes, Clear Everything", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetStep = 0 }) {
                    UrduSafeText(if (isUrdu) "واپس" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ReminderSwitchRow(
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        UrduSafeText(label, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = humdamSwitchColors(darkTheme, accentPalette)
        )
    }
}

@Composable
private fun CheckInTimeRow(
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    isUrdu: Boolean,
    label: String,
    timeText: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    LiquidGlassInsetSurface(
        darkTheme = darkTheme,
        contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                UrduSafeText(label, fontWeight = FontWeight.SemiBold)
                UrduSafeText(
                    text = if (enabled) timeText else (if (isUrdu) "عارضی بند" else "Paused"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassOutlinedButton(
                    text = timeText,
                    onClick = onPickTime,
                    darkTheme = darkTheme,
                    enabled = enabled
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = humdamSwitchColors(darkTheme, accentPalette)
                )
            }
        }
    }
}
