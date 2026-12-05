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

// === CORE PALETTE (declared before anything that reads them) ===
val Accent = Color(0xFF00E58C)          // primary emerald
val AccentBright = Color(0xFF6BFFB8)
val AccentDim = Color(0xFF00B872)
val AccentGlow = Color(0x3300E58C)
val AccentLine = Color(0x1A00E58C)
val AccentWash = Color(0x1400E58C)
val AccentSoft = Color(0x9900E58C)
val AccentShadow = Color(0x4000E58C)

val BgBlack = Color(0xFF050505)
val BgNavy = Color(0xFF070D0A)
val BgDeep = Color(0xFF070B09)
val SurfacePanel = Color(0xFF0B100D)
val SurfaceRaised = Color(0xFF121815)
val SurfaceGray = Color(0xFF101613)
val SurfaceDark = Color(0xFF0C0F0D)
val Hairline = Color(0x1AFFFFFF)
val TextPrimary = Color(0xFFF5F8F6)
val TextSecondary = Color(0xFFA9B4AE)
val TextMuted = Color(0xFF727D77)
val TextDim = Color(0xFF4E5853)
val DividerGray = Color(0xFF26302B)
val ErrorRed = Color(0xFFFF6B6B)
val SuccessGreen = Color(0xFF6EE7A8)

// === SURFACE TOKENS (low-opacity, used sparingly) ===
val GlassBg = Color(0x0AFFFFFF)
val GlassBgStrong = Color(0x14FFFFFF)
val GlassBorder = Color(0x12FFFFFF)
val GlassBorderStrong = Color(0x20FFFFFF)
val GlassHighlight = Color(0x08FFFFFF)
val GlassDark = Color(0xE6050505)
val GlassBlurOverlay = Color(0x99080B09)
val GlassShadow = Color(0x66000000)

val BgGradient = Brush.verticalGradient(
    listOf(Color(0xFF070D09), BgBlack, Color(0xFF060906))
)
val BgGradientRadial = Brush.radialGradient(
    colors = listOf(AccentGlow, Color.Transparent, Color(0x0600E58C)),
    radius = 800f
)
val GlassGradient = Brush.linearGradient(
    listOf(Color(0x0DFFFFFF), Color(0x05FFFFFF))
)
val CardShimmer = Color(0xFF121815)
val CardShimmerHighlight = Color(0xFF1B2620)

val BestyFontFamily = FontFamily(Font(R.font.besty))

/**
 * Cinematic dark design system: pure black canvas, emerald accent, restrained
 * alpha surfaces and hairline borders. Lighting is painted behind content in
 * [com.anivers.anime.ui.components.GlassBackground].
 */
private val DarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = BgBlack,
    primaryContainer = Color(0xFF0A2118),
    onPrimaryContainer = Color.White,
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
    outlineVariant = Color(0x0AFFFFFF),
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
                color = Accent
            )
        ),
        content = content
    )
}
