package com.anivers.anime.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anivers.anime.data.model.Anime
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.BgBlack
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.TextMuted
import com.anivers.anime.ui.theme.TextPrimary
import com.anivers.anime.ui.theme.TextSecondary
import com.anivers.anime.utils.Constants

/** Poster-first card with restrained metadata and a press-only play affordance. */
@Composable
fun AnimeCard(
    anime: Anime,
    onClick: () -> Unit,
    onBookmark: (() -> Unit)? = null,
    isBookmarked: Boolean = false,
    showBookmark: Boolean = true,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, label = "cardScale")

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4.2f)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfacePanel)
                .border(1.dp, Hairline, RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = anime.cover.ifEmpty { Constants.FALLBACK_COVER },
                contentDescription = anime.judul,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Brush.verticalGradient(listOf(Color(0x73000000), Color.Transparent)))
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(88.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6050505))))
            )

            if (anime.lastch.isNotBlank()) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xB3050505))
                        .border(1.dp, Hairline, RoundedCornerShape(7.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(anime.lastch, color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            if (anime.score.isNotBlank() && anime.score != "0" && anime.score != "N/A") {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xB3050505))
                        .border(1.dp, Hairline, RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Accent, modifier = Modifier.size(10.dp))
                        Text(anime.score, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isPressed) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Accent.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = BgBlack, modifier = Modifier.size(26.dp))
                }
            }

            if (showBookmark && onBookmark != null) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x99050505))
                        .border(1.dp, Hairline, CircleShape)
                        .clickable { onBookmark() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Hapus bookmark" else "Tambah bookmark",
                        tint = if (isBookmarked) Accent else TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            val meta = anime.type.ifBlank { anime.status }
            if (meta.isNotBlank()) {
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x80050505))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) { Text(meta, color = TextSecondary, fontSize = 9.sp, maxLines = 1) }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = anime.judul,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        val genreLine = anime.genre.take(2).joinToString(" • ")
        if (genreLine.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                genreLine,
                color = TextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, onMore: (() -> Unit)? = null) {
    SectionHeaderGlass(title = title, onMore = onMore)
}

@Composable
fun AnimeCardHorizontal(
    anime: Anime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfacePanel)
            .border(1.dp, Hairline, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = anime.cover.ifEmpty { Constants.FALLBACK_COVER },
            contentDescription = anime.judul,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(62.dp, 84.dp).clip(RoundedCornerShape(11.dp)).background(SurfacePanel)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(anime.judul, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, lineHeight = 15.sp)
            if (anime.lastch.isNotBlank()) Text(anime.lastch, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            if (anime.genre.isNotEmpty()) Text(anime.genre.take(2).joinToString(" • "), color = TextMuted, fontSize = 11.sp, maxLines = 1)
        }
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x1400E58C)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Accent, modifier = Modifier.size(16.dp))
        }
    }
}
