package com.humdam.app.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humdam.app.R
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.DisabilityCategory
import com.humdam.app.data.EnglishTypographyStyle

object HumdamColors {
    val DeepPlum = Color(0xFF493052)
    val DeepPlumRich = Color(0xFF331F3A)
    val SoftLavender = Color(0xFFB9A5D6)
    val SageMint = Color(0xFFA8C9B5)
    val SageMintDeep = Color(0xFF2E5E48)
    val DarkBg = Color(0xFF000000)
    val DarkSurface = Color(0xFF0D0B12)
    val DarkSurfaceHigh = Color(0xFF16131F)
    val DarkDialogSurface = Color(0xFF0E0C14)
    val LightBg = Color(0xFFF7F4F8)
    val LightSurface = Color(0xFFFFFFFF)
    val LightTextPrimary = Color(0xFF302538)
    val LightTextSecondary = Color(0xFF5C4F66)
    val DarkTextPrimary = Color(0xFFF5F0F7)
    val DarkTextSecondary = Color(0xFFCBC2D6)
}

@Composable
fun LtrIsolated(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)
}

object HumdamSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    // Clears FloatingGlassNavBar (~84dp) + LiquidGlassFab (bottom=106dp, height=56dp) cleanly
    val navClearance = 184.dp
}

object HumdamRadius {
    val sm = 12.dp
    val md = 16.dp
    val lg = 22.dp
    val xl = 28.dp
}

object HumdamTouchTarget {
    val minHeight = 50.dp
    val chipMinHeight = 44.dp
}

val LocalHumdamHighContrast = staticCompositionLocalOf { false }
val LocalHumdamDarkTheme = staticCompositionLocalOf { false }
val LocalHumdamAccentPalette = staticCompositionLocalOf { AccentPalette.COBALT_LIME }

@Composable
fun humdamDialogContainerColor(
    darkTheme: Boolean,
    palette: AccentPalette = LocalHumdamAccentPalette.current
): Color = if (darkTheme) Color(palette.darkSurfaceHex) else Color(palette.lightBgHex)

val UrduNaskhFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold)
)

fun accentFillColor(palette: AccentPalette): Color = Color(palette.primaryHex)

fun accentDarkColor(palette: AccentPalette): Color = Color(palette.darkHex)

fun accentSparkColor(palette: AccentPalette): Color = Color(palette.sparkHex)

fun accentBaseColor(palette: AccentPalette): Color = Color(palette.baseHex)

fun accentSecondaryColor(palette: AccentPalette): Color = Color(palette.secondaryHex)

fun accentReadableSparkColor(palette: AccentPalette, darkTheme: Boolean): Color {
    val spark = Color(palette.sparkHex)
    return if (darkTheme) {
        if (palette == AccentPalette.SAGE_BURGUNDY) Color(palette.secondaryHex) else spark
    } else {
        if (palette == AccentPalette.COBALT_LIME || palette == AccentPalette.EMERALD_TANGERINE) {
            Color(palette.primaryHex)
        } else {
            spark
        }
    }
}

fun accentButtonGradient(palette: AccentPalette, darkTheme: Boolean): List<Color> {
    return if (darkTheme) {
        when (palette) {
            AccentPalette.NAVY_CORAL -> listOf(Color(0xFF283A63), Color(0xFF141B2D))
            AccentPalette.ORCHID_EGGPLANT -> listOf(Color(0xFF6B1478), Color(0xFF400849))
            AccentPalette.SAGE_BURGUNDY -> listOf(Color(0xFF7D1310), Color(0xFF590907))
            AccentPalette.EMERALD_TANGERINE -> listOf(Color(0xFF168060), Color(0xFF0F5C45))
            else -> listOf(Color(palette.primaryHex), Color(palette.darkHex))
        }
    } else {
        listOf(Color(palette.primaryHex), Color(palette.darkHex))
    }
}

@Composable
fun accentPrimaryColor(
    palette: AccentPalette,
    darkTheme: Boolean = LocalHumdamDarkTheme.current
): Color = if (darkTheme) Color(palette.lightTintHex) else Color(palette.primaryHex)

@Composable
fun humdamSwitchColors(
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    highContrast: Boolean = LocalHumdamHighContrast.current
): SwitchColors {
    val fillPrimary = accentFillColor(accentPalette)
    val fillDark = accentDarkColor(accentPalette)
    val lightTint = Color(accentPalette.lightTintHex)
    val neutralTint = if (darkTheme) lightTint else Color(accentPalette.primaryHex)
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = if (darkTheme) fillPrimary else fillDark,
        checkedBorderColor = if (highContrast) Color.White else if (darkTheme) lightTint else fillDark,
        uncheckedThumbColor = if (darkTheme) HumdamColors.DarkTextSecondary else HumdamColors.LightTextSecondary,
        uncheckedTrackColor = if (darkTheme) Color(accentPalette.darkSurfaceHex).copy(alpha = 0.95f) else Color(accentPalette.primaryHex).copy(alpha = 0.12f),
        uncheckedBorderColor = neutralTint.copy(alpha = if (highContrast) 0.68f else 0.34f),
        disabledCheckedThumbColor = Color.White.copy(alpha = 0.65f),
        disabledCheckedTrackColor = fillPrimary.copy(alpha = 0.42f),
        disabledUncheckedThumbColor = if (darkTheme) Color(0xFF6B5F7A) else Color(0xFF9F92AB),
        disabledUncheckedTrackColor = if (darkTheme) Color(0xFF1D1824) else Color(0xFFF0ECF4)
    )
}

@Composable
fun HumdamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = false,
    accentPalette: AccentPalette = AccentPalette.COBALT_LIME,
    englishFont: EnglishTypographyStyle = EnglishTypographyStyle.MODERN,
    fontScale: Float = 1.0f,
    highContrast: Boolean = false,
    largeTextBoost: Boolean = false,
    content: @Composable () -> Unit
) {
    val fillPrimary = accentFillColor(accentPalette)
    val lightTint = Color(accentPalette.lightTintHex)
    val spark = accentSparkColor(accentPalette)
    val scale = (if (largeTextBoost && fontScale == 1.0f) 1.15f else fontScale).coerceIn(0.88f, 1.35f)

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = lightTint,
            onPrimary = Color(accentPalette.darkBgHex),
            primaryContainer = fillPrimary,
            onPrimaryContainer = HumdamColors.DarkTextPrimary,
            secondary = spark,
            onSecondary = Color(accentPalette.darkBgHex),
            background = Color(accentPalette.darkBgHex),
            surface = if (highContrast) Color(accentPalette.darkBgHex) else Color(accentPalette.darkSurfaceHex),
            onBackground = if (highContrast) Color.White else if (accentPalette == AccentPalette.NAVY_CORAL) Color(0xFFF4F1EA) else HumdamColors.DarkTextPrimary,
            onSurface = if (highContrast) Color.White else if (accentPalette == AccentPalette.NAVY_CORAL) Color(0xFFF4F1EA) else HumdamColors.DarkTextPrimary,
            surfaceVariant = Color(accentPalette.darkSurfaceHex),
            onSurfaceVariant = if (highContrast) HumdamColors.DarkTextPrimary else HumdamColors.DarkTextSecondary,
            outline = lightTint.copy(alpha = if (highContrast) 0.68f else 0.34f),
            error = Color(0xFFF28B82)
        )
    } else {
        lightColorScheme(
            primary = fillPrimary,
            onPrimary = Color.White,
            primaryContainer = fillPrimary.copy(alpha = 0.12f),
            onPrimaryContainer = HumdamColors.LightTextPrimary,
            secondary = spark,
            onSecondary = Color.White,
            background = if (highContrast) Color(0xFFFAF9FC) else Color(accentPalette.lightBgHex),
            surface = if (highContrast) Color(0xFAFFFFFF) else Color(0xEBFFFFFF),
            onBackground = if (highContrast) Color(0xFF141218) else HumdamColors.LightTextPrimary,
            onSurface = if (highContrast) Color(0xFF141218) else HumdamColors.LightTextPrimary,
            surfaceVariant = fillPrimary.copy(alpha = 0.08f),
            onSurfaceVariant = if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightTextSecondary,
            outline = fillPrimary.copy(alpha = if (highContrast) 0.58f else 0.22f),
            error = Color(0xFFB91C1C)
        )
    }

    val activeFontFamily = if (isRtl) {
        UrduNaskhFontFamily
    } else {
        when (englishFont) {
            EnglishTypographyStyle.MODERN -> FontFamily.SansSerif
            EnglishTypographyStyle.ROUNDED -> FontFamily.SansSerif
            EnglishTypographyStyle.EDITORIAL -> FontFamily.Serif
        }
    }

    val platformStyle = PlatformTextStyle(includeFontPadding = true)

    val typography = Typography(
        headlineMedium = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = ((if (isRtl) 24.5f else 22.5f) * scale).sp,
            lineHeight = ((if (isRtl) 43f else 30f) * scale).sp,
            platformStyle = platformStyle
        ),
        titleLarge = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = ((if (isRtl) 20f else 18.5f) * scale).sp,
            lineHeight = ((if (isRtl) 35f else 26f) * scale).sp,
            platformStyle = platformStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = ((if (isRtl) 17f else 15.5f) * scale).sp,
            lineHeight = ((if (isRtl) 31f else 24f) * scale).sp,
            platformStyle = platformStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = ((if (isRtl) 15.5f else 14f) * scale).sp,
            lineHeight = ((if (isRtl) 28f else 21f) * scale).sp,
            platformStyle = platformStyle
        ),
        labelLarge = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = ((if (isRtl) 14.5f else 13.5f) * scale).sp,
            lineHeight = ((if (isRtl) 25f else 19f) * scale).sp,
            platformStyle = platformStyle
        ),
        labelSmall = TextStyle(
            fontFamily = activeFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = ((if (isRtl) 12.5f else 11.5f) * scale).sp,
            lineHeight = ((if (isRtl) 21f else 16f) * scale).sp,
            platformStyle = platformStyle
        )
    )

    val direction = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalTextStyle provides typography.bodyMedium,
        LocalHumdamHighContrast provides highContrast,
        LocalHumdamDarkTheme provides darkTheme,
        LocalHumdamAccentPalette provides accentPalette,
        LocalContentColor provides colors.onBackground
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colors.onBackground,
                content = content
            )
        }
    }
}

@Composable
fun UrduSafeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true
) {
    val containsUrdu = text.any { it in '\u0600'..'\u06FF' }
    val resolvedStyle = if (containsUrdu) {
        val rawSize = if (style.fontSize.value > 0f) style.fontSize.value else 16f
        val alreadyNaskh = style.fontFamily == UrduNaskhFontFamily
        val adjustedSize = if (alreadyNaskh) rawSize else (rawSize * 1.08f)
        val minSafeLineHeight = adjustedSize * 1.76f
        val effectiveLineHeight = if (style.lineHeight.value > minSafeLineHeight) {
            style.lineHeight.value
        } else {
            minSafeLineHeight
        }
        style.copy(
            fontFamily = UrduNaskhFontFamily,
            fontSize = adjustedSize.sp,
            lineHeight = effectiveLineHeight.sp,
            platformStyle = PlatformTextStyle(includeFontPadding = true)
        )
    } else {
        style.copy(platformStyle = PlatformTextStyle(includeFontPadding = true))
    }

    val safeColor = if (color == Color.Unspecified) LocalContentColor.current else color

    Text(
        text = text,
        modifier = if (containsUrdu) modifier.padding(vertical = 1.dp) else modifier,
        style = resolvedStyle,
        color = safeColor,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun LocalizedText(
    isUrdu: Boolean,
    ur: String,
    en: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    UrduSafeText(
        text = if (isUrdu) ur else en,
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines
    )
}

fun accentGlowColor(palette: AccentPalette): Color = Color(palette.secondaryHex).copy(alpha = 0.30f)

@Composable
fun LiquidGlassBackground(
    darkTheme: Boolean,
    accentPalette: AccentPalette = AccentPalette.COBALT_LIME,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val fillPrimary = accentFillColor(accentPalette)
    val secondaryTone = accentSecondaryColor(accentPalette)
    val sparkTone = accentSparkColor(accentPalette)
    val lightBg = Color(accentPalette.lightBgHex)
    val darkBg = Color(accentPalette.darkBgHex)
    val darkSurface = Color(accentPalette.darkSurfaceHex)

    val bgBrush = if (darkTheme) {
        Brush.verticalGradient(
            colors = if (highContrast) {
                listOf(darkBg, darkBg, darkBg)
            } else {
                listOf(darkBg, darkSurface.copy(alpha = 0.65f), darkBg)
            }
        )
    } else {
        Brush.linearGradient(
            colors = if (highContrast) {
                listOf(Color.White, lightBg, Color.White)
            } else {
                listOf(
                    lightBg,
                    Color(
                        red = (lightBg.red * 0.96f + secondaryTone.red * 0.04f).coerceIn(0f, 1f),
                        green = (lightBg.green * 0.96f + secondaryTone.green * 0.04f).coerceIn(0f, 1f),
                        blue = (lightBg.blue * 0.96f + secondaryTone.blue * 0.04f).coerceIn(0f, 1f)
                    ),
                    Color(
                        red = (lightBg.red * 0.97f + sparkTone.red * 0.03f).coerceIn(0f, 1f),
                        green = (lightBg.green * 0.97f + sparkTone.green * 0.03f).coerceIn(0f, 1f),
                        blue = (lightBg.blue * 0.97f + sparkTone.blue * 0.03f).coerceIn(0f, 1f)
                    )
                )
            }
        )
    }

    val haloModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect
                .createBlurEffect(48f, 48f, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(haloModifier)
        ) {
            val w = size.width
            val h = size.height
            val baseRadius = maxOf(w, h) * 0.56f
            val orbScale = if (highContrast) 0.35f else 1.0f

            // Orb 1: Primary theme aura (top-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        fillPrimary.copy(alpha = (if (darkTheme) 0.34f else 0.16f) * orbScale),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.14f, h * 0.16f),
                    radius = baseRadius
                ),
                center = Offset(w * 0.14f, h * 0.16f),
                radius = baseRadius
            )

            // Orb 2: Secondary theme aura (top-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryTone.copy(alpha = (if (darkTheme) 0.16f else 0.22f) * orbScale),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.14f),
                    radius = baseRadius * 0.95f
                ),
                center = Offset(w * 0.86f, h * 0.14f),
                radius = baseRadius * 0.95f
            )

            // Orb 3: Spark highlight aura (bottom-right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        sparkTone.copy(alpha = (if (darkTheme) 0.13f else 0.14f) * orbScale),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.80f, h * 0.82f),
                    radius = baseRadius
                ),
                center = Offset(w * 0.80f, h * 0.82f),
                radius = baseRadius
            )

            // Orb 4: Base/light-tint ambient veil (bottom-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(accentPalette.lightTintHex).copy(alpha = (if (darkTheme) 0.14f else 0.20f) * orbScale),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.86f),
                    radius = baseRadius * 1.04f
                ),
                center = Offset(w * 0.18f, h * 0.86f),
                radius = baseRadius * 1.04f
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HumdamRadius.lg,
    contentPadding: PaddingValues = PaddingValues(HumdamSpacing.xl),
    accentHighlight: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val palette = LocalHumdamAccentPalette.current
    val lightBg = Color(palette.lightBgHex)
    val darkSurface = Color(palette.darkSurfaceHex)
    val darkBg = Color(palette.darkBgHex)
    val lightTint = Color(palette.lightTintHex)
    val primaryCol = Color(palette.primaryHex)
    val sparkCol = Color(palette.sparkHex)
    val shape = RoundedCornerShape(cornerRadius)

    val surfaceBrush = if (darkTheme) {
        Brush.verticalGradient(
            colors = if (highContrast) {
                listOf(darkSurface.copy(alpha = 0.98f), darkBg.copy(alpha = 0.98f))
            } else {
                listOf(darkSurface.copy(alpha = 0.92f), darkBg.copy(alpha = 0.90f))
            }
        )
    } else {
        Brush.verticalGradient(
            colors = if (highContrast) {
                listOf(Color.White.copy(alpha = 0.98f), lightBg.copy(alpha = 0.96f))
            } else {
                listOf(Color.White.copy(alpha = 0.89f), lightBg.copy(alpha = 0.78f))
            }
        )
    }

    val borderBrush = if (accentHighlight != null) {
        Brush.linearGradient(
            colors = listOf(
                accentHighlight.copy(alpha = if (highContrast) 0.94f else 0.44f),
                accentHighlight.copy(alpha = if (highContrast) 0.58f else 0.18f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = if (darkTheme) {
                listOf(
                    lightTint.copy(alpha = if (highContrast) 0.62f else 0.28f),
                    sparkCol.copy(alpha = if (highContrast) 0.42f else 0.14f)
                )
            } else {
                listOf(
                    if (highContrast) primaryCol.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.95f),
                    if (highContrast) primaryCol.copy(alpha = 0.32f) else primaryCol.copy(alpha = 0.12f)
                )
            }
        )
    }

    val specularSheen = Brush.horizontalGradient(
        colors = listOf(
            Color.Transparent,
            if (darkTheme) lightTint.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.92f),
            Color.Transparent
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (darkTheme) 12.dp else 10.dp,
                shape = shape,
                ambientColor = if (darkTheme) lightTint.copy(alpha = 0.14f) else primaryCol.copy(alpha = 0.11f),
                spotColor = (accentHighlight ?: primaryCol).copy(alpha = if (darkTheme) 0.22f else 0.08f)
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(width = if (highContrast) 1.6.dp else 1.25.dp, brush = borderBrush, shape = shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .background(specularSheen)
                .align(Alignment.TopCenter)
        )
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}

@Composable
fun LiquidGlassInsetSurface(
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HumdamRadius.md,
    selected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    contentPadding: PaddingValues = PaddingValues(HumdamSpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val palette = LocalHumdamAccentPalette.current
    val darkSurface = Color(palette.darkSurfaceHex)
    val lightTint = Color(palette.lightTintHex)
    val primaryCol = Color(palette.primaryHex)
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = when {
        selected -> accentColor.copy(alpha = if (darkTheme) 0.22f else 0.12f)
        darkTheme -> darkSurface.copy(alpha = if (highContrast) 0.96f else 0.88f)
        else -> Color.White.copy(alpha = if (highContrast) 0.92f else 0.72f)
    }
    val borderColor = when {
        selected -> accentColor.copy(alpha = if (highContrast) 0.92f else 0.40f)
        darkTheme -> lightTint.copy(alpha = if (highContrast) 0.48f else 0.20f)
        else -> if (highContrast) primaryCol.copy(alpha = 0.45f) else primaryCol.copy(alpha = 0.10f)
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier
                .clip(shape)
                .background(bgColor)
                .border(if (highContrast) 1.4.dp else 1.dp, borderColor, shape)
                .then(clickableMod)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun LiquidGlassBentoTile(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    selected: Boolean,
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)
    LiquidGlassInsetSurface(
        darkTheme = darkTheme,
        cornerRadius = HumdamRadius.md,
        selected = selected,
        accentColor = accentPrimary,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier.heightIn(min = HumdamTouchTarget.minHeight)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(8.dp))
        UrduSafeText(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
        Spacer(Modifier.weight(1f, fill = true))
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (progress != null) {
                val animatedRatio by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 360),
                    label = "bentoTileProgress"
                )
                val sparkCol = Color(accentPalette.sparkHex)
                val fillBrush = Brush.horizontalGradient(
                    colors = listOf(
                        if (darkTheme) Color(accentPalette.lightTintHex) else accentPrimary,
                        sparkCol
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (darkTheme) Color.White.copy(alpha = 0.15f)
                            else Color(accentPalette.primaryHex).copy(alpha = 0.11f)
                        )
                ) {
                    if (animatedRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio)
                                .clip(RoundedCornerShape(50))
                                .background(fillBrush)
                        )
                    }
                }
            } else if (!subtitle.isNullOrBlank()) {
                UrduSafeText(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun LiquidGlassSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            UrduSafeText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                UrduSafeText(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(HumdamSpacing.sm))
            trailing()
        }
    }
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    accentPalette: AccentPalette,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val highContrast = LocalHumdamHighContrast.current
    val darkTheme = LocalHumdamDarkTheme.current
    val shape = RoundedCornerShape(HumdamRadius.md)
    val btnColors = accentButtonGradient(accentPalette, darkTheme)
    val accentDark = accentDarkColor(accentPalette)
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            btnColors[0].copy(alpha = if (enabled) 1f else 0.42f),
            btnColors[1].copy(alpha = if (enabled) 1f else 0.42f)
        )
    )
    val borderTint = if (darkTheme) {
        Color(accentPalette.sparkHex).copy(alpha = if (enabled) (if (highContrast) 0.90f else 0.56f) else 0.22f)
    } else {
        Color.White.copy(alpha = if (enabled) (if (highContrast) 0.92f else 0.65f) else 0.25f)
    }

    Box(
        modifier = modifier
            .heightIn(min = HumdamTouchTarget.minHeight)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = shape,
                ambientColor = accentDark.copy(alpha = 0.35f),
                spotColor = accentDark.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(bgBrush)
            .border(
                if (highContrast) 1.5.dp else 1.1.dp,
                borderTint,
                shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (enabled) 1f else 0.72f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            UrduSafeText(
                text = text,
                color = Color.White.copy(alpha = if (enabled) 1f else 0.78f),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun LiquidGlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val highContrast = LocalHumdamHighContrast.current
    val palette = LocalHumdamAccentPalette.current
    val lightTint = Color(palette.lightTintHex)
    val primaryCol = Color(palette.primaryHex)
    val darkSurface = Color(palette.darkSurfaceHex)
    val effectiveBorder = if (enabled) {
        if (darkTheme) lightTint.copy(alpha = if (highContrast) 0.58f else 0.28f)
        else primaryCol.copy(alpha = if (highContrast) 0.56f else 0.16f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(HumdamRadius.md),
        modifier = modifier.heightIn(min = HumdamTouchTarget.minHeight),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        border = BorderStroke(
            width = if (highContrast) 1.5.dp else 1.dp,
            color = effectiveBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (darkTheme) {
                darkSurface.copy(alpha = if (highContrast) 0.96f else 0.84f)
            } else {
                Color.White.copy(alpha = if (highContrast) 0.92f else 0.72f)
            },
            contentColor = contentColor,
            disabledContainerColor = if (darkTheme) darkSurface.copy(alpha = 0.60f) else Color(palette.lightBgHex).copy(alpha = 0.70f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) contentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        UrduSafeText(
            text = text,
            color = if (enabled) contentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    modifier: Modifier = Modifier,
    showCheck: Boolean = false,
    icon: ImageVector? = null,
    iconSize: Dp = 14.dp,
    iconSpacing: Dp = 4.dp,
    showBorder: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    maxLines: Int = 2,
    softWrap: Boolean = true
) {
    val highContrast = LocalHumdamHighContrast.current
    val btnColors = accentButtonGradient(accentPalette, darkTheme)
    val accentFill = accentFillColor(accentPalette)
    val lightTint = Color(accentPalette.lightTintHex)
    val bgColor = when {
        selected -> if (darkTheme) btnColors[0] else accentFill
        !showBorder -> Color.Transparent
        darkTheme -> Color.White.copy(alpha = if (highContrast) 0.14f else 0.09f)
        else -> Color.White.copy(alpha = if (highContrast) 0.94f else 0.78f)
    }
    val borderStroke = when {
        !showBorder && !selected && !highContrast -> null
        selected -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            if (darkTheme) Color(accentPalette.sparkHex).copy(alpha = 0.72f) else accentFill.copy(alpha = if (highContrast) 1f else 0.75f)
        )
        darkTheme -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            lightTint.copy(alpha = if (highContrast) 0.48f else 0.22f)
        )
        else -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            accentFill.copy(alpha = if (highContrast) 0.56f else 0.18f)
        )
    }
    val txtColor = if (selected) {
        Color.White
    } else if (!showBorder) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = if (highContrast) 0.96f else 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .heightIn(min = HumdamTouchTarget.chipMinHeight)
            .clip(RoundedCornerShape(HumdamRadius.sm))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(HumdamRadius.sm),
        color = bgColor,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (icon != null) iconSpacing else 6.dp, Alignment.CenterHorizontally)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = txtColor,
                        modifier = Modifier.size(iconSize)
                    )
                } else if (selected && showCheck) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                UrduSafeText(
                    text = label,
                    color = txtColor,
                    style = textStyle,
                    textAlign = TextAlign.Center,
                    maxLines = maxLines,
                    softWrap = softWrap
                )
            }
        }
    }
}

@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isError: Boolean = false,
    supportingText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val highContrast = LocalHumdamHighContrast.current
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { UrduSafeText(label, maxLines = if (singleLine) 1 else 2) },
        singleLine = singleLine,
        minLines = minLines,
        isError = isError,
        supportingText = supportingText?.let { msg ->
            {
                UrduSafeText(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        shape = RoundedCornerShape(HumdamRadius.md),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (darkTheme) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.88f),
            unfocusedContainerColor = if (darkTheme) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.72f),
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = accentPrimary,
            unfocusedBorderColor = if (darkTheme) {
                Color(accentPalette.lightTintHex).copy(alpha = if (highContrast) 0.50f else 0.26f)
            } else {
                Color(accentPalette.primaryHex).copy(alpha = if (highContrast) 0.56f else 0.26f)
            },
            focusedLabelColor = accentPrimary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = accentPrimary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LiquidGlassProgressBar(
    progress: Float,
    accentPalette: AccentPalette,
    darkTheme: Boolean,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val target = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(if (reducedMotion) 0 else 420),
        label = "glassProgress"
    )
    val fillBrush = Brush.horizontalGradient(
        colors = listOf(
            accentPrimaryColor(accentPalette, darkTheme),
            Color(accentPalette.sparkHex)
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (darkTheme) Color.White.copy(alpha = 0.15f)
                else Color(accentPalette.primaryHex).copy(alpha = 0.11f)
            )
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animated)
                    .clip(RoundedCornerShape(50))
                    .background(fillBrush)
            )
        }
    }
}

@Composable
fun LiquidGlassProgressRing(
    progress: Float,
    color: Color,
    darkTheme: Boolean,
    reducedMotion: Boolean = false,
    size: Dp = 132.dp,
    strokeWidth: Dp = 10.dp,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val palette = LocalHumdamAccentPalette.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(if (reducedMotion) 0 else 450),
        label = "glassRing"
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * 0.86f)
                .clip(RoundedCornerShape(50))
                .background(color.copy(alpha = if (darkTheme) 0.12f else 0.08f))
        )
        CircularProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
            color = color,
            trackColor = if (darkTheme) Color.White.copy(alpha = 0.16f) else Color(palette.primaryHex).copy(alpha = 0.12f)
        )
        centerContent()
    }
}

enum class HumdamBannerTone {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

@Composable
fun LiquidGlassStatusBanner(
    darkTheme: Boolean,
    tone: HumdamBannerTone,
    message: String,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    val activePalette = LocalHumdamAccentPalette.current
    val accent = when (tone) {
        HumdamBannerTone.INFO -> accentPrimaryColor(activePalette, darkTheme)
        HumdamBannerTone.SUCCESS -> if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
        HumdamBannerTone.WARNING -> if (darkTheme) Color(0xFFF3C677) else Color(0xFFB45309)
        HumdamBannerTone.ERROR -> MaterialTheme.colorScheme.error
    }
    val icon = when (tone) {
        HumdamBannerTone.INFO -> Icons.Rounded.Info
        HumdamBannerTone.SUCCESS -> Icons.Rounded.CheckCircle
        HumdamBannerTone.WARNING -> Icons.Rounded.WarningAmber
        HumdamBannerTone.ERROR -> Icons.Rounded.ErrorOutline
    }
    LiquidGlassInsetSurface(
        darkTheme = darkTheme,
        selected = true,
        accentColor = accent,
        cornerRadius = HumdamRadius.md,
        contentPadding = PaddingValues(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            UrduSafeText(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassLoadingState(
    darkTheme: Boolean,
    message: String,
    accentPalette: AccentPalette,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(darkTheme = darkTheme, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = HumdamSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = accentPrimaryColor(accentPalette, darkTheme),
                strokeWidth = 3.dp
            )
            UrduSafeText(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LiquidGlassErrorState(
    darkTheme: Boolean,
    title: String,
    message: String,
    accentPalette: AccentPalette,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onRetry: (() -> Unit)? = null
) {
    val errColor = MaterialTheme.colorScheme.error
    LiquidGlassCard(
        darkTheme = darkTheme,
        accentHighlight = errColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = errColor,
                modifier = Modifier.size(30.dp)
            )
            UrduSafeText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            UrduSafeText(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onRetry != null) {
                LiquidGlassButton(
                    text = actionLabel,
                    onClick = onRetry,
                    accentPalette = accentPalette
                )
            }
        }
    }
}

@Composable
fun LiquidGlassEmptyState(
    darkTheme: Boolean,
    icon: ImageVector,
    title: String,
    message: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(darkTheme = darkTheme, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = HumdamSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
            }
            UrduSafeText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            UrduSafeText(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FloatingGlassTopBar(
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    leadingContent: @Composable RowScope.() -> Unit,
    trailingContent: @Composable RowScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val palette = LocalHumdamAccentPalette.current
    val darkSurface = Color(palette.darkSurfaceHex)
    val lightTint = Color(palette.lightTintHex)
    val primaryCol = Color(palette.primaryHex)
    val sparkCol = Color(palette.sparkHex)
    val shape = RoundedCornerShape(HumdamRadius.lg)
    val bgColor = if (darkTheme) {
        if (highContrast) darkSurface.copy(alpha = 0.98f) else darkSurface.copy(alpha = 0.94f)
    } else {
        if (highContrast) Color(0xFAFFFFFF) else Color(0xECFFFFFF)
    }
    val borderBrush = Brush.linearGradient(
        colors = if (darkTheme) {
            listOf(
                lightTint.copy(alpha = if (highContrast) 0.62f else 0.34f),
                sparkCol.copy(alpha = if (highContrast) 0.42f else 0.18f)
            )
        } else {
            listOf(
                if (highContrast) primaryCol.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.96f),
                if (highContrast) primaryCol.copy(alpha = 0.36f) else primaryCol.copy(alpha = 0.14f)
            )
        }
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.xs)
            .shadow(
                elevation = if (darkTheme) 14.dp else 10.dp,
                shape = shape,
                ambientColor = if (darkTheme) lightTint.copy(alpha = 0.16f) else primaryCol.copy(alpha = 0.14f)
            )
            .border(if (highContrast) 1.5.dp else 1.25.dp, borderBrush, shape),
        shape = shape,
        color = bgColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = HumdamSpacing.sm, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = leadingContent
                )
                Spacer(Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    content = trailingContent
                )
            }
        }
    }
}

data class FloatingNavItem<T>(
    val route: T,
    val label: String,
    val icon: ImageVector
)

@Composable
fun <T> FloatingGlassNavBar(
    items: List<FloatingNavItem<T>>,
    selectedRoute: T,
    onSelect: (T) -> Unit,
    darkTheme: Boolean,
    accentPalette: AccentPalette,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val highContrast = LocalHumdamHighContrast.current
    val shape = RoundedCornerShape(HumdamRadius.xl)
    val btnColors = accentButtonGradient(accentPalette, darkTheme)
    val accentFill = btnColors[0]
    val accentDark = accentDarkColor(accentPalette)
    val lightTint = Color(accentPalette.lightTintHex)
    val sparkCol = Color(accentPalette.sparkHex)
    val darkBg = Color(accentPalette.darkBgHex)
    val darkSurface = Color(accentPalette.darkSurfaceHex)
    val lightBg = Color(accentPalette.lightBgHex)
    val primaryCol = Color(accentPalette.primaryHex)

    val containerBrush = if (darkTheme) {
        Brush.verticalGradient(
            colors = if (highContrast) {
                listOf(darkSurface, darkBg)
            } else {
                listOf(darkSurface.copy(alpha = 0.96f), darkBg.copy(alpha = 0.95f))
            }
        )
    } else {
        Brush.verticalGradient(
            colors = if (highContrast) {
                listOf(Color.White.copy(alpha = 0.98f), lightBg.copy(alpha = 0.96f))
            } else {
                listOf(Color.White.copy(alpha = 0.95f), lightBg.copy(alpha = 0.90f))
            }
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = if (darkTheme) {
            listOf(
                lightTint.copy(alpha = if (highContrast) 0.56f else 0.28f),
                sparkCol.copy(alpha = if (highContrast) 0.40f else 0.16f)
            )
        } else {
            listOf(
                if (highContrast) primaryCol.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.96f),
                if (highContrast) primaryCol.copy(alpha = 0.35f) else primaryCol.copy(alpha = 0.14f)
            )
        }
    )

    val bottomFadeBg = if (darkTheme) darkBg else lightBg
    val bottomFadeBrush = Brush.verticalGradient(
        0.0f to bottomFadeBg.copy(alpha = 0f),
        0.28f to bottomFadeBg.copy(alpha = 0f),
        0.65f to bottomFadeBg.copy(alpha = 0.78f),
        1.0f to bottomFadeBg.copy(alpha = 0.96f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bottomFadeBrush)
            .navigationBarsPadding()
            .padding(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (darkTheme) 22.dp else 16.dp,
                        shape = shape,
                        ambientColor = primaryCol.copy(alpha = if (darkTheme) 0.46f else 0.16f),
                        spotColor = accentDark.copy(alpha = 0.20f)
                    )
                    .clip(shape)
                    .background(containerBrush)
                    .border(if (highContrast) 1.6.dp else 1.25.dp, borderBrush, shape)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    val pillColor by animateColorAsState(
                        targetValue = when {
                            !selected -> Color.Transparent
                            darkTheme -> accentFill.copy(alpha = if (highContrast) 0.85f else 0.65f)
                            else -> primaryCol.copy(alpha = if (highContrast) 0.20f else 0.12f)
                        },
                        animationSpec = tween(if (reducedMotion) 0 else 180),
                        label = "navPillBg"
                    )
                    val pillBorderColor = when {
                        !selected -> Color.Transparent
                        darkTheme -> lightTint.copy(alpha = if (highContrast) 0.88f else 0.52f)
                        else -> primaryCol.copy(alpha = if (highContrast) 0.85f else 0.34f)
                    }
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) {
                            if (darkTheme) Color.White else primaryCol
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = if (highContrast) 0.88f else 0.72f)
                        },
                        animationSpec = tween(if (reducedMotion) 0 else 180),
                        label = "navTint"
                    )

                    val itemShape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .clip(itemShape)
                            .background(pillColor)
                            .border(1.dp, pillBorderColor, itemShape)
                            .semantics { contentDescription = item.label }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(item.route) }
                            )
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 4.dp)
                                    .width(26.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(sparkCol)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentTint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            UrduSafeText(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentTint,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HumdamLogoBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalHumdamAccentPalette.current
    val shape = RoundedCornerShape(size * 0.28f)
    val badgeBrush = Brush.linearGradient(
        colors = listOf(Color(palette.primaryHex), Color(palette.darkHex))
    )
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(badgeBrush)
            .border(1.25.dp, Color(palette.sparkHex).copy(alpha = 0.75f), shape)
            .padding(size * 0.08f),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.humdam_logo),
            contentDescription = "Humdam Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ExerciseVectorIcon(
    category: String,
    tint: Color,
    modifier: Modifier = Modifier.size(38.dp)
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round)

            when (category) {
                DisabilityCategory.WHEELCHAIR.id -> {
                    drawCircle(color = tint, radius = w * 0.13f, center = Offset(w * 0.42f, h * 0.22f))
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.42f, h * 0.37f),
                        end = Offset(w * 0.42f, h * 0.62f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.42f, h * 0.62f),
                        end = Offset(w * 0.72f, h * 0.62f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = tint,
                        radius = w * 0.22f,
                        center = Offset(w * 0.42f, h * 0.72f),
                        style = stroke
                    )
                }

                DisabilityCategory.VISUAL.id -> {
                    drawCircle(
                        color = tint,
                        radius = w * 0.34f,
                        center = Offset(w * 0.50f, h * 0.50f),
                        style = stroke
                    )
                    drawCircle(
                        color = tint,
                        radius = w * 0.12f,
                        center = Offset(w * 0.50f, h * 0.50f)
                    )
                }

                DisabilityCategory.HEARING_SPEECH.id -> {
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.22f, h * 0.36f),
                        end = Offset(w * 0.22f, h * 0.64f),
                        strokeWidth = w * 0.12f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.50f, h * 0.20f),
                        end = Offset(w * 0.50f, h * 0.80f),
                        strokeWidth = w * 0.12f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.78f, h * 0.36f),
                        end = Offset(w * 0.78f, h * 0.64f),
                        strokeWidth = w * 0.12f,
                        cap = StrokeCap.Round
                    )
                }

                else -> {
                    drawCircle(color = tint, radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.24f))
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.50f, h * 0.40f),
                        end = Offset(w * 0.50f, h * 0.82f),
                        strokeWidth = w * 0.12f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.20f, h * 0.44f),
                        end = Offset(w * 0.50f, h * 0.54f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.80f, h * 0.44f),
                        end = Offset(w * 0.50f, h * 0.54f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    contentDescription: String,
    accentPalette: AccentPalette = AccentPalette.COBALT_LIME,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(23.dp)
        )
    }
) {
    val darkTheme = LocalHumdamDarkTheme.current
    val fabBrush = Brush.linearGradient(
        colors = accentButtonGradient(accentPalette, darkTheme)
    )
    val fabBorder = if (darkTheme) {
        Color(accentPalette.sparkHex).copy(alpha = 0.78f)
    } else {
        Color.White.copy(alpha = 0.90f)
    }

    FloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        containerColor = Color.Transparent,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
        modifier = modifier
            .size(48.dp)
            .shadow(10.dp, RoundedCornerShape(15.dp))
            .background(fabBrush, RoundedCornerShape(15.dp))
            .border(BorderStroke(1.35.dp, fabBorder), RoundedCornerShape(15.dp))
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
