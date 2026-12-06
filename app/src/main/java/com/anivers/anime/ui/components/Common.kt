package com.anivers.anime.ui.components

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.BgBlack
import com.anivers.anime.ui.theme.CardShimmer
import com.anivers.anime.ui.theme.ErrorRed
import com.anivers.anime.ui.theme.GlassBg
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SignalGreen
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.TextMuted
import com.anivers.anime.ui.theme.TextPrimary
import com.anivers.anime.ui.theme.TextSecondary

/**
 * Atmospheric monochrome canvas.
 *
 * Several broad, overlapping radial fields create soft volumetric depth. No
 * straight beams, no rotation, no blur filters - just large diffused gradients
 * painted once behind the content. Static by design: it stays cheap on
 * low-end devices and never competes with artwork.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier = modifier.fillMaxSize().background(BgBlack)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val span = maxOf(w, h)

            // broad light fields with no visible edges
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x0CFFFFFF), Color(0x06FFFFFF), Color.Transparent),
                    center = Offset(w * 0.14f, -h * 0.06f),
                    radius = span * 0.95f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x08FFFFFF), Color(0x03FFFFFF), Color.Transparent),
                    center = Offset(w * 0.64f, h * 0.10f),
                    radius = span * 0.74f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x06FFFFFF), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.84f),
                    radius = span * 0.62f
                )
            )
            // faint light caught in the lower corners
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x06FFFFFF), Color.Transparent),
                    center = Offset(-w * 0.06f, h * 1.04f),
                    radius = span * 0.5f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x05FFFFFF), Color.Transparent),
                    center = Offset(w * 1.06f, -h * 0.04f),
                    radius = span * 0.45f
                )
            )
            // vignette keeps the majority of the canvas almost black
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x4D000000), Color(0xCC000000)),
                    center = Offset(w * 0.5f, h * 0.40f),
                    radius = span * 0.82f
                )
            )
        }
        content()
    }
}

/** Thin neutral illuminated edge with a trace of green at its centre. */
@Composable
fun CinematicDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(4.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x08FFFFFF))))
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Hairline,
                            SignalGreen.copy(alpha = 0.20f),
                            Hairline,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Thin light caught at every rounded corner of a glass surface. Very low
 * alpha and a small radius - it reads as refraction, not a neon outline.
 */
@Composable
fun CornerGlints(
    modifier: Modifier = Modifier,
    color: Color = Color(0x12FFFFFF),
    radius: Float = 30f
) {
    Canvas(modifier = modifier) {
        val corners = listOf(
            Offset(0f, 0f),
            Offset(size.width, 0f),
            Offset(0f, size.height),
            Offset(size.width, size.height)
        )
        for (point in corners) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = point,
                    radius = radius
                ),
                center = point,
                radius = radius
            )
        }
    }
}

/**
 * Liquid-glass panel: gradient edge highlight, translucent body and subtle
 * corner refraction. Reused by cards, chips and bars so the finish is
 * consistent across the app.
 */
private fun Modifier.liquidCorners(
    color: Color = Color(0x12FFFFFF),
    radius: Float = 30f
) = drawBehind {
    for (point in listOf(
        Offset(0f, 0f),
        Offset(size.width, 0f),
        Offset(0f, size.height),
        Offset(size.width, size.height)
    )) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, Color.Transparent),
                center = point,
                radius = radius
            ),
            center = point,
            radius = radius
        )
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    // All visual layers are modifiers on the Box itself. Using overlay children
    // with fillMaxSize() would expand a wrap-content panel to full height
    // (which pushed the bottom bar to the top of the screen).
    Box(
        modifier
            .shadow(14.dp, shape, ambientColor = Color(0x0AFFFFFF), spotColor = Color(0x33000000))
            .clip(shape)
            // gradient edge - brighter at top-left, dimmer at bottom-right
            .background(
                Brush.linearGradient(
                    listOf(Color(0x2EFFFFFF), Color(0x0AFFFFFF), Color(0x1F000000), Color(0x24FFFFFF))
                )
            )
            .padding(1.dp)
            .clip(shape)
            // inner body
            .background(
                Brush.linearGradient(
                    listOf(Color(0x141414), Color(0x0B0B0B), Color(0x111111))
                )
            )
            .liquidCorners(),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    borderColor: Color = Hairline,
    bgColor: Color = SurfacePanel,
    blurEnabled: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassSurface(modifier = modifier, corner = corner) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    bgColor: Color = SurfacePanel,
    borderColor: Color = Hairline,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassSurface(modifier = modifier, corner = corner, content = content)
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
    isPrimary: Boolean = true,
    enabled: Boolean = true,
    fullWidth: Boolean = false
) {
    val shape = RoundedCornerShape(50.dp)
    val base = modifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
    Button(
        onClick = onClick,
        modifier = if (isPrimary) {
            base.shadow(8.dp, shape, ambientColor = Color(0x12FFFFFF), spotColor = Color(0x2E000000))
        } else base,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) Accent else Color(0x0A000000),
            contentColor = if (isPrimary) BgBlack else TextPrimary,
            disabledContainerColor = if (isPrimary) Accent.copy(alpha = 0.35f) else Color(0x0A000000)
        ),
        border = if (isPrimary) null else BorderStroke(1.dp, Hairline),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(1.dp, Hairline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun GlassBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0x99050505))
            .border(1.dp, Hairline, CircleShape)
            .clickable { onBack() },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            if (onBack != null) GlassBackButton(onBack = onBack)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
                if (subtitle != null) Text(subtitle, color = TextMuted, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { actions() }
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier, corner: Dp = 12.dp) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(animation = tween(1100, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "shimmerAlpha"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(CardShimmer.copy(alpha = alpha))
    )
}

@Composable
fun ShimmerGridPlaceholder(modifier: Modifier = Modifier, columns: Int = 3) {
    Column(modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(220.dp), corner = 24.dp)
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(columns) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f), corner = 16.dp)
                        ShimmerBox(modifier = Modifier.fillMaxWidth().height(12.dp), corner = 6.dp)
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.7f).height(10.dp), corner = 6.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun ShimmerListPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(5) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ShimmerBox(modifier = Modifier.size(64.dp, 80.dp), corner = 12.dp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.8f).height(14.dp))
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.5f).height(11.dp))
                }
            }
        }
    }
}

@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = TextPrimary, modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
            Text("Memuat...", color = TextMuted, fontSize = 13.sp)
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, debugDetail: String? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0x12FFFFFF)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(28.dp)) }
        Text("Gagal memuat", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(message, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
        if (!debugDetail.isNullOrBlank()) {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfacePanel).border(1.dp, Hairline, RoundedCornerShape(12.dp)).padding(10.dp)
            ) {
                Column {
                    Text("Detail:", color = ErrorRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(debugDetail.take(400), color = TextSecondary, fontSize = 10.sp, lineHeight = 12.sp)
                }
            }
        }
        GlassButton(text = "Coba Lagi", onClick = onRetry, icon = { Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) })
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit = { Icon(Icons.Filled.SearchOff, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(28.dp)) },
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    GlassSurface(modifier = Modifier.fillMaxWidth().padding(24.dp), corner = 20.dp) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0x0AFFFFFF)), contentAlignment = Alignment.Center) { icon() }
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(subtitle, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                GlassButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun SectionHeaderGlass(
    title: String,
    subtitle: String? = null,
    onMore: (() -> Unit)? = null,
    moreText: String = "Lihat Semua"
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(modifier = Modifier.width(2.dp).height(17.dp).clip(RoundedCornerShape(50)).background(TextPrimary))
                    Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (subtitle != null) Text(subtitle, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(start = 11.dp))
            }
            if (onMore != null) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(GlassBg).border(1.dp, Hairline, RoundedCornerShape(50)).clickable { onMore() }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) { Text(moreText, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
            }
        }
    }
}
