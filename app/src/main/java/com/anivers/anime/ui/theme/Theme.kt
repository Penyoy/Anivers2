package com.anivers.anime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.anivers.anime.R

// === MONOCHROME CINEMATIC PALETTE ===
// Declarations come first so MaterialTheme never reads an uninitialized value.
val Accent = Color(0xFFF5F5F5)          // neutral primary (kept name for compatibility)
val SignalGreen = Color(0xFF00E58C)     // tiny indicators only - less than 5% of UI
val AccentBright = Color(0xFFFFFFFF)
val AccentDim = Color(0xFFA1A1A1)
val AccentGlow = Color(0x0AFFFFFF)
val AccentLine = Color(0x14FFFFFF)
val AccentWash = Color(0x0AFFFFFF)
val AccentSoft = Color(0x99F5F5F5)
val AccentShadow = Color(0x33000000)

val BgBlack = Color(0xFF050505)
val BgNavy = Color(0xFF0A0A0A)
val BgDeep = Color(0xFF0A0A0A)
val SurfacePanel = Color(0xFF111111)
val SurfaceRaised = Color(0xFF151515)
val SurfaceGray = Color(0xFF0A0A0A)
val SurfaceDark = Color(0xFF050505)
val Hairline = Color(0x14FFFFFF)        // rgba(255,255,255,0.08)
val Highlight = Color(0x26FFFFFF)       // rgba(255,255,255,0.15)
val TextPrimary = Color(0xFFF5F5F5)
val TextSecondary = Color(0xFFA1A1A1)
val TextMuted = Color(0xFF666666)
val TextDim = Color(0xFF4A4A4A)
val DividerGray = Color(0xFF1F1F1F)
val ErrorRed = Color(0xFFFF6B6B)
val SuccessGreen = Color(0xFF6EE7A8)

val GlassBg = Color(0x10FFFFFF)
val GlassBgStrong = Color(0x18FFFFFF)
val GlassBorder = Color(0x1AFFFFFF)
val GlassBorderStrong = Color(0x2EFFFFFF)
val GlassHighlight = Color(0x14FFFFFF)
val GlassDark = Color(0xE6050505)
val GlassBlurOverlay = Color(0x99050505)
val GlassShadow = Color(0x66000000)

val BgGradient = Brush.verticalGradient(listOf(Color(0xFF0A0A0A), BgBlack, Color(0xFF050505)))
val BgGradientRadial = Brush.radialGradient(
    colors = listOf(Color(0x0AFFFFFF), Color.Transparent),
    radius = 900f
)
val GlassGradient = Brush.linearGradient(listOf(Color(0x0DFFFFFF), Color(0x05FFFFFF)))
val CardShimmer = Color(0xFF111111)
val CardShimmerHighlight = Color(0xFF1A1A1A)

val BestyFontFamily = FontFamily(Font(R.font.besty))

private val DarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = BgBlack,
    primaryContainer = SurfaceRaised,
    onPrimaryContainer = TextPrimary,
    secondary = AccentDim,
    onSecondary = BgBlack,
    background = BgBlack,
    onBackground = TextPrimary,
    surface = SurfacePanel,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceRaised,
    outline = Hairline,
    outlineVariant = Color(0x08FFFFFF),
    error = ErrorRed,
    onError = Color.White,
    scrim = Color(0xD9000000)
)

@Composable
fun AniVerseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(
            titleLarge = Typography().titleLarge.copy(
                fontFamily = BestyFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextPrimary
            ),
            titleMedium = Typography().titleMedium.copy(
                fontFamily = BestyFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            titleSmall = Typography().titleSmall.copy(
                fontFamily = BestyFontFamily,
                color = TextPrimary
            ),
            bodyMedium = Typography().bodyMedium.copy(
                color = TextSecondary,
                lineHeight = 18.sp
            ),
            labelSmall = Typography().labelSmall.copy(
                color = TextMuted,
                letterSpacing = 0.3.sp
            ),
            labelMedium = Typography().labelMedium.copy(
                fontFamily = BestyFontFamily,
                color = TextPrimary
            )
        ),
        content = content
    )
}
