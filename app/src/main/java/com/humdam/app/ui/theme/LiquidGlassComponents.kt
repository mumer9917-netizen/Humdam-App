package com.humdam.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object HumdamColors {
    val AccentSlate = Color(0xFFC82B52)
    val AccentSlateHover = Color(0xFF9E1B3B)
    val AccentLightHighlight = Color(0xFFFF7A98)

    // Daylight Pearl Polarity
    val LightBg = Color(0xFFF2F2F6)
    val LightSurface = Color(0xCCFFFFFF)
    val LightSurfaceElev = Color(0xEAFFFFFF)
    val LightInset = Color(0x94FFFFFF)
    val LightInsetSelected = Color(0xD6FFFFFF)
    val LightBorder = Color(0x1C0E0E12)
    val LightBorderStrong = Color(0x300E0E12)
    val LightRimTop = Color(0xF5FFFFFF)
    val LightTextPrimary = Color(0xFF0E0E12)
    val LightTextSecondary = Color(0xFF525260)
    val LightDisabledBg = Color(0xFFCBD5E1)
    val LightDisabledText = Color(0xFF525260)

    // Obsidian Silk Polarity
    val DarkBg = Color(0xFF070608)
    val DarkSurface = Color(0xB814141A)
    val DarkSurfaceElev = Color(0xD41C1C24)
    val DarkSurfaceHigh = Color(0x18FFFFFF)
    val DarkInsetSelected = Color(0x24FFFFFF)
    val DarkDialogSurface = Color(0xFF16161E)
    val DarkBorder = Color(0x29FFFFFF)
    val DarkBorderStrong = Color(0x47FFFFFF)
    val DarkRimTop = Color(0x57FFFFFF)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0xB3FFFFFF)
    val DarkDisabledBg = Color(0xFF282834)
    val DarkDisabledText = Color(0x99FFFFFF)

    // Semantic status colors only (completion, warning, error)
    val SageMint = Color(0xFF4ADE80)
    val SageMintDeep = Color(0xFF15803D)
    val DeepPlum = AccentSlate
    val DeepPlumRich = AccentSlateHover
    val SoftLavender = AccentLightHighlight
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
    val xl = 16.dp
    val xxl = 24.dp
    // Clears FloatingGlassNavBar (~80dp) + LiquidGlassFab (bottom=104dp, height=48dp) with generous margin
    val navClearance = 196.dp
}

object HumdamRadius {
    val sm = 14.dp
    val md = 18.dp
    val lg = 24.dp
    val xl = 28.dp
}

object HumdamTouchTarget {
    val minHeight = 48.dp
    val chipMinHeight = 40.dp
}

val LocalHumdamHighContrast = staticCompositionLocalOf { false }
val LocalHumdamDarkTheme = staticCompositionLocalOf { false }
val LocalHumdamAccentPalette = staticCompositionLocalOf { AccentPalette.JET_CHERRY }

@Composable
fun humdamDialogContainerColor(
    darkTheme: Boolean,
    @Suppress("UNUSED_PARAMETER") palette: AccentPalette = LocalHumdamAccentPalette.current
): Color = if (darkTheme) HumdamColors.DarkDialogSurface else Color(0xFFF8F8FB)

val UrduNaskhFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold)
)

fun accentFillColor(palette: AccentPalette): Color = Color(palette.primaryHex)

fun accentDarkColor(palette: AccentPalette): Color = Color(palette.darkHex)

fun accentSparkColor(palette: AccentPalette): Color = Color(palette.sparkHex)

fun accentBaseColor(palette: AccentPalette): Color = Color(palette.baseHex)

fun accentSecondaryColor(palette: AccentPalette): Color = Color(palette.secondaryHex)

fun accentReadableSparkColor(
    palette: AccentPalette,
    darkTheme: Boolean
): Color = if (darkTheme) Color(palette.lightTintHex) else Color(palette.primaryHex)

fun accentButtonGradient(
    palette: AccentPalette,
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean
): List<Color> = listOf(Color(palette.primaryHex), Color(palette.darkHex))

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
    val fill = accentFillColor(accentPalette)
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = fill,
        checkedBorderColor = if (highContrast) Color.White else fill,
        uncheckedThumbColor = if (darkTheme) HumdamColors.DarkTextSecondary else HumdamColors.LightTextSecondary,
        uncheckedTrackColor = if (darkTheme) Color(0xFF23232E) else Color(0xFFE2E2EA),
        uncheckedBorderColor = if (darkTheme) {
            if (highContrast) Color.White else HumdamColors.DarkBorderStrong
        } else {
            if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightBorderStrong
        },
        disabledCheckedThumbColor = Color.White.copy(alpha = 0.65f),
        disabledCheckedTrackColor = if (darkTheme) HumdamColors.DarkDisabledBg else HumdamColors.LightDisabledBg,
        disabledUncheckedThumbColor = if (darkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
        disabledUncheckedTrackColor = if (darkTheme) Color(0xFF14141A) else HumdamColors.LightBg
    )
}

@Composable
fun HumdamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isRtl: Boolean = false,
    accentPalette: AccentPalette = AccentPalette.JET_CHERRY,
    englishFont: EnglishTypographyStyle = EnglishTypographyStyle.MODERN,
    fontScale: Float = 1.0f,
    highContrast: Boolean = false,
    largeTextBoost: Boolean = false,
    content: @Composable () -> Unit
) {
    val scale = (if (largeTextBoost && fontScale == 1.0f) 1.15f else fontScale).coerceIn(0.88f, 1.35f)
    val accentFill = accentFillColor(accentPalette)
    val accentDark = accentDarkColor(accentPalette)
    val accentLight = Color(accentPalette.lightTintHex)

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = accentLight,
            onPrimary = accentDark,
            primaryContainer = accentFill,
            onPrimaryContainer = Color.White,
            secondary = HumdamColors.DarkTextSecondary,
            onSecondary = HumdamColors.DarkBg,
            background = HumdamColors.DarkBg,
            surface = Color(0xFF14141A),
            onBackground = if (highContrast) Color.White else HumdamColors.DarkTextPrimary,
            onSurface = if (highContrast) Color.White else HumdamColors.DarkTextPrimary,
            surfaceVariant = Color(0xFF1E1E28),
            onSurfaceVariant = if (highContrast) HumdamColors.DarkTextPrimary else HumdamColors.DarkTextSecondary,
            outline = if (highContrast) HumdamColors.DarkTextSecondary else HumdamColors.DarkBorder,
            error = Color(0xFFF87171)
        )
    } else {
        lightColorScheme(
            primary = accentFill,
            onPrimary = Color.White,
            primaryContainer = accentFill.copy(alpha = 0.14f),
            onPrimaryContainer = HumdamColors.LightTextPrimary,
            secondary = HumdamColors.LightTextSecondary,
            onSecondary = Color.White,
            background = HumdamColors.LightBg,
            surface = Color.White,
            onBackground = if (highContrast) Color(0xFF000000) else HumdamColors.LightTextPrimary,
            onSurface = if (highContrast) Color(0xFF000000) else HumdamColors.LightTextPrimary,
            surfaceVariant = Color(0xFFF6F6FA),
            onSurfaceVariant = if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightTextSecondary,
            outline = if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightBorder,
            error = Color(0xFFDC2626)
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

fun accentGlowColor(palette: AccentPalette): Color = Color(palette.primaryHex).copy(alpha = 0.24f)

@Composable
fun LiquidGlassBackground(
    darkTheme: Boolean,
    accentPalette: AccentPalette = AccentPalette.JET_CHERRY,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val accentFill = accentFillColor(accentPalette)
    val accentDark = accentDarkColor(accentPalette)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (highContrast) {
                    if (darkTheme) Color(0xFF050508) else Color(0xFFF4F5F8)
                } else {
                    if (darkTheme) HumdamColors.DarkBg else HumdamColors.LightBg
                }
            )
    ) {
        if (!highContrast) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f

                if (darkTheme) {
                    // Liquid Glass v3.0 — Obsidian Silk Aura
                    val silkPaths = listOf(
                        Triple(
                            Brush.horizontalGradient(
                                listOf(
                                    accentDark.copy(alpha = 0.62f),
                                    accentFill.copy(alpha = 0.72f),
                                    accentDark.copy(alpha = 0.58f)
                                )
                            ),
                            h * 0.30f,
                            (h * 0.16f).coerceAtMost(240f)
                        ),
                        Triple(
                            Brush.horizontalGradient(
                                listOf(
                                    accentDark.copy(alpha = 0.48f),
                                    accentFill.copy(alpha = 0.44f),
                                    accentDark.copy(alpha = 0.42f)
                                )
                            ),
                            h * 0.62f,
                            (h * 0.18f).coerceAtMost(280f)
                        )
                    )

                    silkPaths.forEachIndexed { idx, (brush, yBase, strokeW) ->
                        val path = Path()
                        val amp = (h * (if (idx == 0) 0.08f else 0.10f)).coerceAtMost(140f)
                        val freq = if (idx == 0) 0.0036f else 0.0029f
                        var first = true
                        var x = -40f
                        while (x <= w + 40f) {
                            val y = yBase +
                                sin((x * freq + idx * 1.4f).toDouble()).toFloat() * amp +
                                cos((x * freq * 1.55f - idx).toDouble()).toFloat() * (amp * 0.32f)
                            if (first) {
                                path.moveTo(x, y)
                                first = false
                            } else {
                                path.lineTo(x, y)
                            }
                            x += 28f
                        }
                        drawPath(
                            path = path,
                            brush = brush,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }

                    // Specular white silk ribbon
                    val highlightPath = Path()
                    val hBase = h * 0.46f
                    val hAmp = (h * 0.06f).coerceAtMost(95f)
                    var fx = -40f
                    var started = false
                    while (fx <= w + 40f) {
                        val fy = hBase + sin((fx * 0.0044f + 0.8f).toDouble()).toFloat() * hAmp
                        if (!started) {
                            highlightPath.moveTo(fx, fy)
                            started = true
                        } else {
                            highlightPath.lineTo(fx, fy)
                        }
                        fx += 28f
                    }
                    drawPath(
                        path = highlightPath,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFFD2D2E0).copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.22f),
                                Color(0xFFD2D2E0).copy(alpha = 0.14f)
                            )
                        ),
                        style = Stroke(width = 36f, cap = StrokeCap.Round)
                    )

                    // Subtle diffusion vignette so foreground glass cards remain legible
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF070608).copy(alpha = 0.14f),
                                Color(0xFF040406).copy(alpha = 0.62f)
                            ),
                            center = Offset(cx, h * 0.45f),
                            radius = maxOf(w, h) * 0.82f
                        )
                    )
                } else {
                    // Liquid Glass v3.0 — Daylight Pearl
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentFill.copy(alpha = 0.16f),
                                Color(0x00F2F2F6)
                            ),
                            center = Offset(cx - w * 0.18f, h * 0.28f),
                            radius = maxOf(w, h) * 0.56f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF12121C).copy(alpha = 0.09f),
                                Color(0x00F2F2F6)
                            ),
                            center = Offset(cx + w * 0.22f, h * 0.72f),
                            radius = maxOf(w, h) * 0.48f
                        )
                    )
                    // Delicate architectural hairline grid
                    val step = 48.dp.toPx()
                    val gridColor = Color(0xFF0E0E12).copy(alpha = 0.045f)
                    var gx = ((cx % step) + step) % step
                    while (gx < w) {
                        drawLine(
                            color = gridColor,
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1.dp.toPx()
                        )
                        gx += step
                    }
                    var gy = (h % step) * 0.5f
                    while (gy < h) {
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                        gy += step
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HumdamRadius.lg,
    contentPadding: PaddingValues = PaddingValues(HumdamSpacing.lg),
    accentHighlight: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val shape = RoundedCornerShape(cornerRadius)
    val glassBrush = if (highContrast) {
        val solid = if (darkTheme) Color(0xFF0D0D12) else Color.White
        Brush.verticalGradient(listOf(solid, solid))
    } else if (darkTheme) {
        Brush.verticalGradient(listOf(HumdamColors.DarkSurfaceElev, HumdamColors.DarkSurface))
    } else {
        Brush.verticalGradient(listOf(HumdamColors.LightSurfaceElev, HumdamColors.LightSurface))
    }

    val borderColor = when {
        accentHighlight != null -> accentHighlight.copy(alpha = if (highContrast) 0.90f else 0.52f)
        highContrast -> if (darkTheme) Color(0xFFE2E8F0) else Color(0xFF0E0E12)
        darkTheme -> HumdamColors.DarkBorder
        else -> HumdamColors.LightBorder
    }
    val rimColor = when {
        highContrast -> borderColor
        darkTheme -> HumdamColors.DarkRimTop
        else -> HumdamColors.LightRimTop
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (darkTheme) 10.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (darkTheme) 0.45f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (darkTheme) 0.45f else 0.08f)
            )
            .clip(shape)
            .background(glassBrush)
            .border(
                width = if (highContrast) 1.8.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(rimColor, borderColor)),
                shape = shape
            )
    ) {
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
    @Suppress("UNUSED_PARAMETER") showBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val highContrast = LocalHumdamHighContrast.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = when {
        selected -> accentColor.copy(alpha = if (darkTheme) 0.18f else 0.11f)
        highContrast -> if (darkTheme) Color(0xFF171720) else Color(0xFFF1F5F9)
        darkTheme -> Color(0x12FFFFFF)
        else -> HumdamColors.LightInset
    }
    val borderColor = when {
        selected -> accentColor.copy(alpha = if (highContrast) 0.92f else 0.55f)
        darkTheme -> if (highContrast) Color(0xFF94A3B8) else HumdamColors.DarkBorder
        else -> if (highContrast) Color(0xFF0E0E12) else HumdamColors.LightBorder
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
                .border(if (highContrast) 1.5.dp else 1.dp, borderColor, shape)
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
        cornerRadius = HumdamRadius.sm,
        selected = selected,
        accentColor = accentPrimary,
        showBorder = false,
        contentPadding = PaddingValues(12.dp),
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
        Spacer(Modifier.height(4.dp))
        UrduSafeText(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
        Spacer(Modifier.weight(1f, fill = true))
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (progress != null) {
                val animatedRatio by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    label = "bentoTileProgress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (darkTheme) HumdamColors.DarkBorder
                            else HumdamColors.LightBorder
                        )
                ) {
                    if (animatedRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accentPrimary)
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
    @Suppress("UNUSED_PARAMETER") accentColor: Color = MaterialTheme.colorScheme.primary,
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
    enabled: Boolean = true,
    maxLines: Int = 2
) {
    val highContrast = LocalHumdamHighContrast.current
    val darkTheme = LocalHumdamDarkTheme.current
    val shape = RoundedCornerShape(50)
    val fillBrush = if (enabled) {
        Brush.verticalGradient(accentButtonGradient(accentPalette, darkTheme))
    } else {
        val disabled = if (darkTheme) HumdamColors.DarkDisabledBg else HumdamColors.LightDisabledBg
        Brush.verticalGradient(listOf(disabled, disabled))
    }
    val txtColor = when {
        enabled -> Color.White
        darkTheme -> HumdamColors.DarkDisabledText
        else -> HumdamColors.LightDisabledText
    }
    val borderColor = when {
        highContrast -> if (enabled) Color.White else txtColor
        enabled -> Color.White.copy(alpha = 0.30f)
        darkTheme -> HumdamColors.DarkBorderStrong
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .heightIn(min = HumdamTouchTarget.minHeight)
            .clip(shape)
            .background(fillBrush)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(if (highContrast) 1.5.dp else 1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    tint = txtColor,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            UrduSafeText(
                text = text,
                color = txtColor,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 17.sp),
                textAlign = TextAlign.Center,
                maxLines = maxLines,
                softWrap = maxLines > 1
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
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 2
) {
    val highContrast = LocalHumdamHighContrast.current
    val effectiveBorder = if (enabled) {
        if (highContrast) {
            if (darkTheme) Color.White else HumdamColors.LightTextPrimary
        } else {
            if (darkTheme) HumdamColors.DarkBorderStrong else HumdamColors.LightBorderStrong
        }
    } else {
        if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        modifier = modifier.heightIn(min = HumdamTouchTarget.minHeight),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        border = BorderStroke(
            width = if (highContrast) 1.5.dp else 1.dp,
            color = effectiveBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (darkTheme) Color(0x14FFFFFF) else Color(0xA6FFFFFF),
            contentColor = contentColor,
            disabledContainerColor = if (darkTheme) Color(0x0AFFFFFF) else Color(0x66FFFFFF),
            disabledContentColor = if (darkTheme) HumdamColors.DarkDisabledText else HumdamColors.LightDisabledText
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) contentColor else if (darkTheme) HumdamColors.DarkDisabledText else HumdamColors.LightDisabledText,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        UrduSafeText(
            text = text,
            color = if (enabled) contentColor else if (darkTheme) HumdamColors.DarkDisabledText else HumdamColors.LightDisabledText,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 17.sp),
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            softWrap = maxLines > 1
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
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    maxLines: Int = 2,
    softWrap: Boolean = true
) {
    val highContrast = LocalHumdamHighContrast.current
    val shape = RoundedCornerShape(50)
    val bgBrush = when {
        selected -> Brush.verticalGradient(accentButtonGradient(accentPalette, darkTheme))
        !showBorder -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        darkTheme -> Brush.verticalGradient(listOf(Color(0x16FFFFFF), Color(0x0EFFFFFF)))
        else -> Brush.verticalGradient(listOf(Color(0xB8FFFFFF), Color(0x8FFFFFFF)))
    }
    val borderStroke = when {
        !showBorder && !selected && !highContrast -> null
        selected -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            Color.White.copy(alpha = 0.30f)
        )
        darkTheme -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            if (highContrast) Color.White else HumdamColors.DarkBorder
        )
        else -> BorderStroke(
            if (highContrast) 1.4.dp else 1.dp,
            if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightBorder
        )
    }
    val txtColor = if (selected) {
        Color.White
    } else if (!showBorder) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .heightIn(min = HumdamTouchTarget.chipMinHeight)
            .clip(shape)
            .background(bgBrush)
            .then(
                if (borderStroke != null) {
                    Modifier.border(borderStroke, shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(contentPadding),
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
            focusedContainerColor = if (darkTheme) Color(0x16FFFFFF) else Color(0xB8FFFFFF),
            unfocusedContainerColor = if (darkTheme) Color(0x10FFFFFF) else Color(0x8FFFFFFF),
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = accentPrimary,
            unfocusedBorderColor = if (darkTheme) {
                if (highContrast) Color.White else HumdamColors.DarkBorder
            } else {
                if (highContrast) HumdamColors.LightTextPrimary else HumdamColors.LightBorder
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
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 200, easing = FastOutSlowInEasing),
        label = "glassProgress"
    )
    val fillColor = accentPrimaryColor(accentPalette, darkTheme)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animated)
                    .clip(RoundedCornerShape(4.dp))
                    .background(fillColor)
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
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing),
        label = "glassRing"
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * 0.84f)
                .clip(RoundedCornerShape(50))
                .background(if (darkTheme) HumdamColors.DarkSurfaceHigh else HumdamColors.LightInset)
        )
        CircularProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
            color = color,
            trackColor = if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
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
        HumdamBannerTone.WARNING -> if (darkTheme) Color(0xFFFBBF24) else Color(0xFFB45309)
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
        cornerRadius = HumdamRadius.sm,
        showBorder = true,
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
                modifier = Modifier.size(18.dp)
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
                    modifier = Modifier.size(40.dp)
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
                modifier = Modifier.size(24.dp),
                color = accentPrimaryColor(accentPalette, darkTheme),
                strokeWidth = 2.5.dp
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
                modifier = Modifier.size(28.dp)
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
    modifier: Modifier = Modifier,
    inCard: Boolean = false
) {
    val inner: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = HumdamSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(HumdamRadius.sm))
                    .background(if (darkTheme) HumdamColors.DarkSurfaceHigh else HumdamColors.LightInsetSelected),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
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
    if (inCard) {
        Box(modifier = modifier.fillMaxWidth()) { inner() }
    } else {
        LiquidGlassCard(darkTheme = darkTheme, modifier = modifier.fillMaxWidth()) { inner() }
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
    val shape = RoundedCornerShape(HumdamRadius.lg)
    val glassBrush = if (highContrast) {
        val solid = if (darkTheme) Color(0xFF0D0D12) else Color.White
        Brush.verticalGradient(listOf(solid, solid))
    } else if (darkTheme) {
        Brush.verticalGradient(listOf(HumdamColors.DarkSurfaceElev, HumdamColors.DarkSurface))
    } else {
        Brush.verticalGradient(listOf(HumdamColors.LightSurfaceElev, HumdamColors.LightSurface))
    }
    val borderColor = if (highContrast) {
        if (darkTheme) Color.White else HumdamColors.LightTextPrimary
    } else {
        if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
    }
    val rimColor = if (highContrast) borderColor else if (darkTheme) HumdamColors.DarkRimTop else HumdamColors.LightRimTop

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.xs)
            .shadow(
                elevation = if (darkTheme) 10.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (darkTheme) 0.45f else 0.10f)
            )
            .clip(shape)
            .background(glassBrush)
            .border(
                width = if (highContrast) 1.5.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(rimColor, borderColor)),
                shape = shape
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = HumdamSpacing.sm, vertical = 8.dp),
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
    val glassBrush = if (highContrast) {
        val solid = if (darkTheme) Color(0xFF0D0D12) else Color.White
        Brush.verticalGradient(listOf(solid, solid))
    } else if (darkTheme) {
        Brush.verticalGradient(listOf(HumdamColors.DarkSurfaceElev, HumdamColors.DarkSurface))
    } else {
        Brush.verticalGradient(listOf(HumdamColors.LightSurfaceElev, HumdamColors.LightSurface))
    }
    val borderColor = if (highContrast) {
        if (darkTheme) Color.White else HumdamColors.LightTextPrimary
    } else {
        if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder
    }
    val rimColor = if (highContrast) borderColor else if (darkTheme) HumdamColors.DarkRimTop else HumdamColors.LightRimTop
    val accentFill = accentFillColor(accentPalette)
    val accentDark = accentDarkColor(accentPalette)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = HumdamSpacing.md, vertical = HumdamSpacing.sm)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (darkTheme) 14.dp else 10.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (darkTheme) 0.55f else 0.14f)
                    )
                    .clip(shape)
                    .background(glassBrush)
                    .border(
                        width = if (highContrast) 1.5.dp else 1.dp,
                        brush = Brush.verticalGradient(listOf(rimColor, borderColor)),
                        shape = shape
                    )
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    val animDuration = if (reducedMotion) 0 else 180
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
                        label = "navTint"
                    )

                    val itemShape = RoundedCornerShape(50)
                    val itemModifier = if (selected) {
                        Modifier
                            .background(
                                Brush.verticalGradient(listOf(accentFill.copy(alpha = 0.94f), accentDark)),
                                itemShape
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.36f), itemShape)
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .clip(itemShape)
                            .then(itemModifier)
                            .semantics { contentDescription = item.label }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(item.route) }
                            )
                    ) {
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
                                modifier = Modifier.size(19.dp)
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
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(accentFillColor(palette), accentDarkColor(palette))))
            .border(1.dp, Color.White.copy(alpha = 0.35f), shape)
            .padding(size * 0.12f),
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
    val darkTheme = LocalHumdamDarkTheme.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (darkTheme) Color(0x16FFFFFF) else Color(0xB8FFFFFF))
            .border(1.dp, if (darkTheme) HumdamColors.DarkBorder else HumdamColors.LightBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val strokeW = w * 0.095f
            val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)

            when (category) {
                DisabilityCategory.WHEELCHAIR.id -> {
                    drawCircle(color = tint, radius = w * 0.12f, center = Offset(w * 0.42f, h * 0.22f))
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.42f, h * 0.37f),
                        end = Offset(w * 0.42f, h * 0.62f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.42f, h * 0.62f),
                        end = Offset(w * 0.72f, h * 0.62f),
                        strokeWidth = strokeW,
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
                        radius = w * 0.11f,
                        center = Offset(w * 0.50f, h * 0.50f)
                    )
                }

                DisabilityCategory.HEARING_SPEECH.id -> {
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.22f, h * 0.36f),
                        end = Offset(w * 0.22f, h * 0.64f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.50f, h * 0.20f),
                        end = Offset(w * 0.50f, h * 0.80f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.78f, h * 0.36f),
                        end = Offset(w * 0.78f, h * 0.64f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }

                else -> {
                    drawCircle(color = tint, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.24f))
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.50f, h * 0.40f),
                        end = Offset(w * 0.50f, h * 0.82f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.20f, h * 0.44f),
                        end = Offset(w * 0.50f, h * 0.54f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(w * 0.80f, h * 0.44f),
                        end = Offset(w * 0.50f, h * 0.54f),
                        strokeWidth = strokeW,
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
    accentPalette: AccentPalette = AccentPalette.JET_CHERRY,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
) {
    val fill = accentFillColor(accentPalette)
    val dark = accentDarkColor(accentPalette)
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp, pressedElevation = 12.dp),
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(fill, dark)))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.42f)), CircleShape)
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
