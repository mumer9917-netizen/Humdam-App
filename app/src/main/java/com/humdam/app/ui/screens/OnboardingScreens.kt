package com.humdam.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.LanguageMode
import com.humdam.app.data.ThemeMode
import com.humdam.app.data.UserPrefs
import com.humdam.app.ui.theme.HumdamLogoBadge
import com.humdam.app.ui.theme.HumdamRadius
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassButton
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.LiquidGlassTextField
import com.humdam.app.ui.theme.LocalizedText
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentDarkColor
import com.humdam.app.ui.theme.accentFillColor
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.util.HumdamAccessibilityHelper

@Composable
fun OnboardingScreens(
    darkTheme: Boolean,
    initialPrefs: UserPrefs,
    accessibilityHelper: HumdamAccessibilityHelper? = null,
    onLiveThemeChange: (ThemeMode) -> Unit,
    onLiveLanguageChange: (LanguageMode) -> Unit,
    onFinish: (UserPrefs) -> Unit
) {
    @Suppress("UNUSED_VARIABLE")
    val keepThemeHook = onLiveThemeChange

    var step by remember { mutableIntStateOf(1) }
    var selectedDisabilities by remember {
        mutableStateOf(
            initialPrefs.selectedDisabilities.ifEmpty { setOf(DisabilityCategory.WHEELCHAIR.id) }
        )
    }
    var preferredName by remember { mutableStateOf(initialPrefs.preferredName) }
    var languageMode by remember { mutableStateOf(initialPrefs.languageMode) }
    var agreed by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()
    val accentPrimary = accentPrimaryColor(initialPrefs.accentPalette)
    val accentFill = accentFillColor(initialPrefs.accentPalette)
    val accentDark = accentDarkColor(initialPrefs.accentPalette)
    val isUrdu = languageMode == LanguageMode.URDU

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scroll)
            .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.xl)
    ) {
        // Top Utility Strip (identical to OnboardingFlow.tsx)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            UrduSafeText(
                text = if (isUrdu) "مرحلہ $step / 3" else "Step $step of 3",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (darkTheme) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.60f))
                    .border(
                        1.dp,
                        if (darkTheme) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.78f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    LanguageMode.ENGLISH to "English",
                    LanguageMode.URDU to "اردو"
                ).forEach { (mode, label) ->
                    val selected = languageMode == mode
                    val segModifier = if (selected) {
                        Modifier.background(
                            Brush.linearGradient(listOf(accentFill, accentDark)),
                            RoundedCornerShape(10.dp)
                        )
                    } else {
                        Modifier
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .then(segModifier)
                            .clickable {
                                languageMode = mode
                                onLiveLanguageChange(mode)
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        UrduSafeText(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val duration = if (initialPrefs.reducedMotion) 0 else 240
                fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
            },
            label = "onboardingStep"
        ) { currentStep ->
            when (currentStep) {
                // SCREEN 1: Branded Logo Splash & Welcome
                1 -> {
                    LiquidGlassCard(
                        darkTheme = darkTheme,
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.lg)
                        ) {
                            HumdamLogoBadge(size = 112.dp)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                            ) {
                                UrduSafeText(
                                    text = if (isUrdu) "ہمدم" else "Humdam",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                LocalizedText(
                                    isUrdu = isUrdu,
                                    ur = "آپ کا پرسکون، 100% آف لائن ذاتی نگہداشت اور روزنامچے کا ساتھی—سادہ، باوقار اور بغیر کسی انٹرنیٹ کے۔",
                                    en = "Your calm, 100% offline personal care companion & daily diary—built with warmth, dignity, and zero clutter.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassButton(
                                    text = if (isUrdu) "آگے بڑھیں" else "Continue",
                                    onClick = { step = 2 },
                                    accentPalette = initialPrefs.accentPalette,
                                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                    modifier = Modifier.weight(1.35f)
                                )
                                if (accessibilityHelper != null) {
                                    LiquidGlassOutlinedButton(
                                        text = if (isUrdu) "سنیں" else "Listen",
                                        onClick = {
                                            val intro = if (isUrdu) {
                                                "ہمدم میں خوش آمدید۔ یہ آپ کا سو فیصد آف لائن ذاتی نگہداشت اور روزنامچے کا ساتھی ہے۔"
                                            } else {
                                                "Welcome to Humdam, your offline personal care and daily diary companion."
                                            }
                                            accessibilityHelper.speak(intro, preferUrdu = isUrdu)
                                        },
                                        darkTheme = darkTheme,
                                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentColor = accentPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // SCREEN 2: Privacy Promise & Companion Guidelines (3 boxes)
                2 -> {
                    LiquidGlassCard(darkTheme = darkTheme) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = accentPrimary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    LocalizedText(
                                        isUrdu = isUrdu,
                                        ur = "پرائیویسی کا وعدہ اور استعمال کے اصول",
                                        en = "Privacy Promise & Companion Guidelines",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    LocalizedText(
                                        isUrdu = isUrdu,
                                        ur = "اپنے ذاتی تجربے کے آغاز سے پہلے ان نکات کو پڑھ لیں۔",
                                        en = "Clear, honest terms before we personalize your space.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                                    )
                                }
                            }
                            if (accessibilityHelper != null) {
                                LiquidGlassOutlinedButton(
                                    text = if (isUrdu) "رہنما اصول سنیں" else "Listen to Guidelines",
                                    onClick = {
                                        val speech = if (isUrdu) {
                                            "ہمدم سو فیصد آف لائن ہے، اس میں کوئی انٹرنیٹ پرمیشن یا ڈیٹا کلیکشن نہیں۔ یہ طبی یا کلینیکل ایپ نہیں بلکہ آپ کی نگہداشت اور روزنامچے کا ساتھی ہے۔"
                                        } else {
                                            "Humdam is 100 percent offline with zero data collection and zero internet permission. It is a personal care companion and daily diary, not a medical or clinical app."
                                        }
                                        accessibilityHelper.speak(speech, preferUrdu = isUrdu)
                                    },
                                    darkTheme = darkTheme,
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentColor = accentPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(Modifier.height(HumdamSpacing.lg))

                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "1. مکمل آف لائن اور صفر ڈیٹا کلیکشن",
                                en = "1. 100% Offline & Zero Data Collection",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "ہمدم آپ کا کوئی ذاتی ڈیٹا جمع نہیں کرتا، اس میں انٹرنیٹ کی کوئی اجازت موجود نہیں، اور نہ کوئی سرور ہے۔ آپ کی ڈائری، آوازیں اور ترتیبات صرف آپ کے اپنے ڈیوائس میں رہتی ہیں۔",
                                en = "Humdam collects zero personal data, includes zero internet permissions, uses no external servers, and keeps every diary entry, voice note, and preference strictly on your device.",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)
                            )
                        }

                        Spacer(Modifier.height(HumdamSpacing.sm))

                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "2. غیر طبی ساتھی کی وضاحت (نگہداشت اور روزنامچہ)",
                                en = "2. Non-Medical Companion Disclaimer",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "ہمدم کوئی طبی یا کلینیکل ایپ نہیں ہے؛ یہ صرف نگہداشت اور روزنامچے کا ایک مخلص ساتھی ہے جو ایک اچھے دوست کی طرح آپ کا ساتھ دیتا ہے۔ طبی مشورے کے لیے ہمیشہ معالج سے رجوع کریں۔",
                                en = "Humdam is not a medical or clinical app. It is a warm personal care companion and daily diary designed to support your day like a caring best friend—not a replacement for licensed healthcare.",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)
                            )
                        }

                        Spacer(Modifier.height(HumdamSpacing.sm))

                        LiquidGlassInsetSurface(darkTheme = darkTheme, modifier = Modifier.fillMaxWidth()) {
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "3. باوقار اور محفوظ روزمرہ رہنمائی",
                                en = "3. Respectful Daily Care Guidelines",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            LocalizedText(
                                isUrdu = isUrdu,
                                ur = "ہر مشق اپنی آسانی اور آرام کے مطابق کریں۔ اگر کہیں بھی کھنچاؤ یا تکلیف محسوس ہو تو فوراً رک جائیں اور آرام کریں۔",
                                en = "Move gently at your own comfort pace. Pause immediately if any stretch feels uncomfortable, and hydrate or rest whenever your body asks.",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)
                            )
                        }

                        Spacer(Modifier.height(HumdamSpacing.md))

                        LiquidGlassInsetSurface(
                            darkTheme = darkTheme,
                            selected = agreed,
                            accentColor = accentPrimary,
                            contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
                            onClick = { agreed = !agreed },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                            ) {
                                Checkbox(checked = agreed, onCheckedChange = { agreed = it })
                                LocalizedText(
                                    isUrdu = isUrdu,
                                    ur = "میں متفق ہوں اور دستخط کرتا/کرتی ہوں — مکمل آف لائن پرائیویسی کے ساتھ آگے بڑھیں",
                                    en = "I Agree & Sign — Start with 100% Offline Privacy",
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(HumdamSpacing.lg))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                        ) {
                            LiquidGlassOutlinedButton(
                                text = if (isUrdu) "واپس" else "Back",
                                onClick = { step = 1 },
                                darkTheme = darkTheme,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            LiquidGlassButton(
                                text = if (isUrdu) "آگے بڑھیں" else "Continue",
                                onClick = { if (agreed) step = 3 },
                                accentPalette = initialPrefs.accentPalette,
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                enabled = agreed,
                                modifier = Modifier
                                    .weight(1.35f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                // SCREEN 3: Personalized Category Selection & Optional Name
                else -> {
                    LiquidGlassCard(darkTheme = darkTheme) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
                                        tint = accentPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    UrduSafeText(
                                        text = if (isUrdu) "آپ کے روزمرہ کے مطابق" else "Tailored to Your Routine",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentPrimary
                                    )
                                }
                                LocalizedText(
                                    isUrdu = isUrdu,
                                    ur = "ہمدم آپ کے لیے اپنا ڈیش بورڈ کس طرح ترتیب دے؟",
                                    en = "How would you like Humdam to tailor your space?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                LocalizedText(
                                    isUrdu = isUrdu,
                                    ur = "اپنا موزوں شعبہ منتخب کریں—ہر شعبے کے ساتھ مخصوص سہولیات اور مشقیں خودکار طور پر کھل جائیں گی۔",
                                    en = "Choose the profile that fits you best—each unlocks dedicated tools and exercises. You can switch anytime in Settings.",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                                )
                            }
                            if (accessibilityHelper != null) {
                                LiquidGlassOutlinedButton(
                                    text = if (isUrdu) "اختیارات سنیں" else "Listen to Options",
                                    onClick = {
                                        val speech = if (isUrdu) {
                                            "اپنا موزوں شعبہ منتخب کریں: بصری، سماعت و گویائی، جسمانی، یا وہیل چیئر یوزرز۔"
                                        } else {
                                            "Choose your personalized category: Visual, Hearing and Speech, Physical, or Wheelchair Users."
                                        }
                                        accessibilityHelper.speak(speech, preferUrdu = isUrdu)
                                    },
                                    darkTheme = darkTheme,
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentColor = accentPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(Modifier.height(HumdamSpacing.lg))

                        Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                            DisabilityCategory.entries.forEach { category ->
                                val isSelected = selectedDisabilities.contains(category.id)
                                LiquidGlassInsetSurface(
                                    darkTheme = darkTheme,
                                    cornerRadius = HumdamRadius.md,
                                    selected = isSelected,
                                    accentColor = accentPrimary,
                                    contentPadding = PaddingValues(HumdamSpacing.lg),
                                    onClick = {
                                        if (!isSelected && category == DisabilityCategory.HEARING_SPEECH) {
                                            accessibilityHelper?.vibratePulse(doublePulse = true)
                                        }
                                        selectedDisabilities = if (isSelected) {
                                            if (selectedDisabilities.size > 1) selectedDisabilities - category.id else selectedDisabilities
                                        } else {
                                            selectedDisabilities + category.id
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics {
                                            contentDescription = if (isUrdu) category.titleUr else category.titleEn
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            UrduSafeText(
                                                text = if (isUrdu) category.titleUr else category.titleEn,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            UrduSafeText(
                                                text = if (isUrdu) category.subtitleUr else category.subtitleEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(24.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSelected) {
                                                        Brush.linearGradient(listOf(accentFill, accentDark))
                                                    } else {
                                                        Brush.linearGradient(
                                                            listOf(
                                                                if (darkTheme) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.7f),
                                                                if (darkTheme) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.7f)
                                                            )
                                                        )
                                                    }
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) Color.White.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                                                    RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = if (isUrdu) "منتخب" else "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = HumdamSpacing.lg),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                        )

                        UrduSafeText(
                            text = if (isUrdu) {
                                "ہمدم آپ کو کس پیارے نام سے پکارے؟ (اختیاری)"
                            } else {
                                "What should Humdam call you? (Optional)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                        LiquidGlassTextField(
                            value = preferredName,
                            onValueChange = { preferredName = it },
                            label = if (isUrdu) "مثلاً: عالیان، سارہ یا دوست" else "e.g., Aliyaan, Sara, or Friend",
                            darkTheme = darkTheme,
                            accentPalette = initialPrefs.accentPalette
                        )

                        Spacer(Modifier.height(HumdamSpacing.lg))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
                        ) {
                            LiquidGlassOutlinedButton(
                                text = if (isUrdu) "واپس" else "Back",
                                onClick = { step = 2 },
                                darkTheme = darkTheme,
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                modifier = Modifier
                                    .weight(0.90f)
                                    .fillMaxHeight()
                            )
                            LiquidGlassButton(
                                text = if (isUrdu) "میرا ڈیش بورڈ کھولیں" else "Open My Dashboard",
                                onClick = {
                                    onFinish(
                                        initialPrefs.copy(
                                            isOnboardingCompleted = true,
                                            selectedDisabilities = selectedDisabilities,
                                            preferredName = preferredName.trim(),
                                            languageMode = languageMode,
                                            agreedToRules = true
                                        )
                                    )
                                },
                                accentPalette = initialPrefs.accentPalette,
                                icon = Icons.Rounded.AutoAwesome,
                                modifier = Modifier
                                    .weight(1.75f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(HumdamSpacing.lg))
    }
}
