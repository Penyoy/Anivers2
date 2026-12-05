package com.anivers.anime.ui.components

import androidx.compose.animation.core.EaseInOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Badge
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.AccentGlow
import com.anivers.anime.ui.theme.AccentLine
import com.anivers.anime.ui.theme.BgBlack
import com.anivers.anime.ui.theme.CardShimmer
import com.anivers.anime.ui.theme.ErrorRed
import com.anivers.anime.ui.theme.GlassBg
import com.anivers.anime.ui.theme.GlassBorder
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.TextMuted
import com.anivers.anime.ui.theme.TextPrimary
import com.anivers.anime.ui.theme.TextSecondary

/**
 * Cinematic canvas: black base, a soft emerald ambient glow, very subtle
 * volumetric light beams and a vignette. Everything is painted in one Canvas
 * behind the content - no per-frame animation and no blur, so it stays cheap
 * on low-end devices.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier = modifier.fillMaxSize().background(BgBlack)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val span = maxOf(w, h)

            // ambient light falling from above
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1400E58C), Color(0x0800E58C), Color.Transparent),
                    center = Offset(w * 0.5f, -h * 0.12f),
                    radius = span * 0.9f
                )
            )
            // faint volumetric beams
            val beams = listOf(
                -0.36f to -17f, -0.18f to -8f, 0.04f to 6f, 0.24f to 15f
            )
            for ((offset, angle) in beams) {
                rotate(degrees = angle, pivot = Offset(w * 0.5f, 0f)) {
                    drawRect(
                        topLeft = Offset(w * 0.5f + offset * w - 38f, -h * 0.08f),
                        size = Size(76f, h * 0.95f),
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x09FFFFFF), Color(0x0500E58C), Color.Transparent)
                        )
                    )
                }
            }
            // side ambient + vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x0600B872), Color.Transparent),
                    center = Offset(w * 1.05f, h * 0.75f),
                    radius = span * 0.7f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x66000000), Color(0xD9000000)),
                    center = Offset(w * 0.5f, h * 0.42f),
                    radius = span * 0.78f
                )
            )
        }
        content()
    }
}

/** Thin illuminated edge, used under headers. */
@Composable
fun CinematicDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(5.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, AccentGlow.copy(alpha = 0.18f)))
                )
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, AccentLine, Color(0x24FFFFFF), AccentLine, Color.Transparent)
                    )
                )
        )
    }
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
    val shape = RoundedCornerShape(corner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    bgColor: Color = SurfacePanel,
    borderColor: Color = Hairline,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape),
        content = content
    )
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
    Button(
        onClick = onClick,
        modifier = modifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) Accent else GlassBg,
            contentColor = if (isPrimary) BgBlack else TextPrimary,
            disabledContainerColor = if (isPrimary) Accent.copy(alpha = 0.35f) else GlassBg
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
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
        animationSpec = infiniteRepeatable(animation = tween(1100, easing = EaseInOut), repeatMode = androidx.compose.animation.core.RepeatMode.Reverse),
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
            CircularProgressIndicator(color = Accent, modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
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
            modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0x14FF6B6B)),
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
    icon: @Composable () -> Unit = { Icon(Icons.Filled.SearchOff, contentDescription = null, tint = Accent, modifier = Modifier.size(28.dp)) },
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(20.dp)).background(SurfacePanel).border(1.dp, Hairline, RoundedCornerShape(20.dp)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0x1400E58C)), contentAlignment = Alignment.Center) { icon() }
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(subtitle, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            GlassButton(text = actionText, onClick = onAction)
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
                    Box(modifier = Modifier.width(2.dp).height(17.dp).clip(RoundedCornerShape(50)).background(Accent))
                    Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                if (subtitle != null) Text(subtitle, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(start = 11.dp))
            }
            if (onMore != null) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(GlassBg).border(1.dp, Hairline, RoundedCornerShape(50)).clickable { onMore() }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) { Text(moreText, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
            }
        }
    }
}
