package com.anivers.anime.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.anivers.anime.data.model.Anime
import com.anivers.anime.data.repository.FirestoreRepository
import com.anivers.anime.data.repository.PremiumRepository
import com.anivers.anime.ui.components.AnimeCard
import com.anivers.anime.ui.components.CinematicDivider
import com.anivers.anime.ui.components.EmptyState
import com.anivers.anime.ui.components.ErrorState
import com.anivers.anime.ui.components.CornerGlints
import com.anivers.anime.ui.components.GlassBackground
import com.anivers.anime.ui.components.LiquidGlassSurface
import com.anivers.anime.ui.components.SectionHeaderGlass
import com.anivers.anime.ui.components.ShimmerGridPlaceholder
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.BgBlack
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SignalGreen
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.SurfaceRaised
import com.anivers.anime.ui.theme.TextMuted
import com.anivers.anime.ui.theme.TextPrimary
import com.anivers.anime.ui.theme.TextSecondary
import com.anivers.anime.viewmodel.HomeViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

/**
 * Monochrome cinematic home: minimal header, full-bleed featured scene and
 * artwork-led poster rails. All data still comes from HomeViewModel.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateSearch: () -> Unit,
    onAnimeClick: (String) -> Unit,
    onMoreClick: (String) -> Unit,
    onGenreClick: (String) -> Unit,
    onProfileClick: () -> Unit = {},
    vm: HomeViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val fsRepo = remember { FirestoreRepository(context) }
    val keysCount by fsRepo.keysFlow().collectAsState(initial = 0)
    val continueWatching by fsRepo.watchProgressFlow().collectAsState(initial = emptyList())
    val authUser = remember { FirebaseAuth.getInstance().currentUser }
    val pagerScope = rememberCoroutineScope()
    var isPremium by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isPremium = try {
            PremiumRepository(context).isPremium()
        } catch (_: Exception) {
            false
        }
    }

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val wide = screenWidthDp >= 600
    val posterWidth = if (wide) 176.dp else 132.dp
    val heroHeight = if (wide) 360.dp else 280.dp

    val continueAnime = remember(continueWatching) {
        continueWatching
            .filter { it.seriesUrl.isNotBlank() && it.progress > 5 }
            .groupBy { it.seriesUrl }
            .map { (_, episodes) -> episodes.maxByOrNull { it.updatedAt } ?: episodes.first() }
            .sortedByDescending { it.updatedAt }
            .take(8)
    }

    val featured = remember(state.topAnime, state.rekomendasi, state.ongoing, state.baruUpload) {
        (state.topAnime + state.rekomendasi + state.ongoing + state.baruUpload)
            .distinctBy { it.url }
            .filter { it.url.isNotBlank() }
            .take(5)
    }

    val mostWatched = remember(state.baruUpload, state.movies, state.ongoing, state.rekomendasi) {
        (state.rekomendasi + state.baruUpload + state.movies + state.ongoing)
            .distinctBy { it.url }
            .filter { it.url.isNotBlank() && it.score.toDoubleOrNull() != null }
            .sortedByDescending { it.score.toDoubleOrNull() ?: 0.0 }
            .take(10)
    }

    GlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 92.dp)
        ) {
            // ---- minimal header ----
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfacePanel)
                        .border(1.dp, Hairline, CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    if (authUser?.photoUrl != null) {
                        AsyncImage(
                            model = authUser.photoUrl.toString(),
                            contentDescription = "Profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Text(
                            (authUser?.displayName?.take(1) ?: "A").uppercase(),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                LiquidGlassSurface(modifier = Modifier, corner = 50.dp) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // tiny status indicator - one of the few green pixels in the app
                        Box(Modifier.size(5.dp).clip(CircleShape).background(SignalGreen))
                        Text(
                            if (isPremium) "PREMIUM" else "LV.${(keysCount / 2).coerceIn(0, 5) + 1}",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                LiquidGlassSurface(
                    modifier = Modifier.size(40.dp).clickable { onNavigateSearch() },
                    corner = 50.dp
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Search, contentDescription = "Cari anime", tint = TextPrimary, modifier = Modifier.size(19.dp))
                    }
                }
            }
            CinematicDivider()
            Spacer(Modifier.height(16.dp))

            when {
                state.loading -> {
                    ShimmerGridPlaceholder()
                }
                state.error != null && state.ongoing.isEmpty() && state.rekomendasi.isEmpty() && state.baruUpload.isEmpty() -> {
                    ErrorState(
                        message = state.error ?: "Gagal memuat data",
                        onRetry = { vm.load() },
                        debugDetail = state.debugDetail
                    )
                }
                featured.isEmpty() -> {
                    EmptyState(
                        title = "Belum ada konten",
                        subtitle = "Data anime belum tersedia. Coba muat ulang.",
                        actionText = "Muat Ulang",
                        onAction = { vm.load() }
                    )
                }
                else -> {
                    val pagerState = rememberPagerState(pageCount = { featured.size })
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                        FeaturedSlide(
                            anime = featured[page],
                            height = heroHeight,
                            wide = wide,
                            onOpen = { onAnimeClick(featured[page].url) }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(featured.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                Modifier
                                    .padding(horizontal = 3.dp)
                                    .width(if (active) 18.dp else 6.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) TextPrimary else Color(0x33FFFFFF))
                                    .clickable {
                                        pagerScope.launch { pagerState.animateScrollToPage(index) }
                                    }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))

                    if (continueAnime.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Lanjutkan Nonton",
                            subtitle = "${continueAnime.size} anime dengan progres tersimpan",
                            onMore = { onMoreClick("history") },
                            moreText = "Riwayat"
                        )
                        ContinueRailing(items = continueAnime, cardWidth = posterWidth, onAnimeClick = onAnimeClick)
                    }

                    if (state.ongoing.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Sedang Tayang",
                            subtitle = "Update episode terbaru",
                            onMore = { onMoreClick("ongoing") }
                        )
                        PosterRail(items = state.ongoing.take(12), cardWidth = posterWidth, onAnimeClick = onAnimeClick)
                    }

                    if (state.rekomendasi.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Trending",
                            subtitle = "Pilihan populer dari server",
                            onMore = { onMoreClick("rekomendasi") }
                        )
                        PosterRail(items = state.rekomendasi.take(10), cardWidth = posterWidth, onAnimeClick = onAnimeClick, ranked = true)
                    }

                    if (mostWatched.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Most Watched",
                            subtitle = "Diurutkan dari rating & data API — tanpa angka palsu",
                            onMore = { onMoreClick("rekomendasi") }
                        )
                        PosterRail(items = mostWatched, cardWidth = posterWidth, onAnimeClick = onAnimeClick, ranked = true)
                    }

                    SectionHeaderGlass(title = "Jelajahi Genre", subtitle = "Temukan sesuai mood")
                    GenreExplorer(onGenreClick = onGenreClick)
                    Spacer(Modifier.height(10.dp))

                    val recommended = remember(state.rekomendasi, state.movies) {
                        (state.rekomendasi + state.movies).distinctBy { it.url }.take(10)
                    }
                    if (recommended.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Rekomendasi Untukmu",
                            subtitle = "Berbasis data rekomendasi server",
                            onMore = { onMoreClick("rekomendasi") }
                        )
                        PosterRail(items = recommended, cardWidth = posterWidth, onAnimeClick = onAnimeClick)
                    }

                    if (state.baruUpload.isNotEmpty()) {
                        SectionHeaderGlass(
                            title = "Baru Rilis",
                            subtitle = "Tambahan terbaru",
                            onMore = { onMoreClick("baruupload") }
                        )
                        PosterRail(items = state.baruUpload.take(12), cardWidth = posterWidth, onAnimeClick = onAnimeClick)
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/** Full-bleed cinematic scene: no frame, no radius, artwork stays dominant. */
@Composable
private fun FeaturedSlide(
    anime: Anime,
    height: Dp,
    wide: Boolean,
    onOpen: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(BgBlack)
    ) {
        AsyncImage(
            model = anime.cover,
            contentDescription = anime.judul,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize().clickable { onOpen() }
        )

        // broad ambient field derived from the artwork's approximate colour
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    colors = listOf(ambientColorFor(anime), Color.Transparent),
                    radius = 820f
                )
            )
        )
        // left-side readability wash only - the right side stays clean
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xE6050505),
                        Color(0xA6050505),
                        Color(0x38050505),
                        Color.Transparent
                    )
                )
            )
        )
        // gentle blend into the next section
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(110.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9050505))))
        )

        Box(
            Modifier.align(Alignment.TopStart).padding(16.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x99050505))
                .border(1.dp, Hairline, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) { Text("FEATURED", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Medium) }

        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth(0.92f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                anime.judul,
                color = TextPrimary,
                fontSize = if (wide) 26.sp else 20.sp,
                lineHeight = if (wide) 30.sp else 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (genre in anime.genre.take(3)) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(Color(0x14000000))
                            .border(1.dp, Hairline, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) { Text(genre, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Medium) }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (anime.score.isNotBlank() && anime.score != "0" && anime.score != "N/A") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(13.dp))
                        Text(anime.score, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (anime.status.isNotBlank()) Text(anime.status, color = TextSecondary, fontSize = 11.sp)
                if (anime.totalEpisode.isNotBlank()) Text("${anime.totalEpisode} eps", color = TextMuted, fontSize = 11.sp)
            }
            if (anime.sinopsis.isNotBlank()) {
                Text(
                    anime.sinopsis,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = if (wide) 3 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpen,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = BgBlack),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.Transparent),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Watch Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpen,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    border = BorderStroke(1.dp, Color(0x40FFFFFF)),
                    shape = RoundedCornerShape(50.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Details", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun PosterRail(
    items: List<Anime>,
    cardWidth: Dp,
    onAnimeClick: (String) -> Unit,
    ranked: Boolean = false
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items.size) { index ->
            val anime = items[index]
            Box(Modifier.width(cardWidth)) {
                AnimeCard(anime = anime, onClick = { onAnimeClick(anime.url) }, showBookmark = false)
                if (ranked) {
                    Box(
                        Modifier.align(Alignment.TopCenter).padding(top = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Accent)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) { Text("#${index + 1}", color = BgBlack, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ContinueRailing(
    items: List<com.anivers.anime.data.local.ProgressEntity>,
    cardWidth: Dp,
    onAnimeClick: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items.size) { index ->
            val item = items[index]
            Column(
                Modifier.width(cardWidth).clip(RoundedCornerShape(14.dp))
                    .background(SurfaceRaised)
                    .border(1.dp, Hairline, RoundedCornerShape(14.dp))
                    .clickable { onAnimeClick(item.seriesUrl) }
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(14.dp))) {
                    AsyncImage(
                        model = item.cover,
                        contentDescription = item.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp).background(Color(0x66000000))
                    ) {
                        Box(
                            Modifier.fillMaxHeight().fillMaxWidth((item.progress / 100f).coerceIn(0f, 1f)).background(Accent)
                        )
                    }
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(6.dp)
                            .clip(RoundedCornerShape(50)).background(Color(0x99050505))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) { Text("${item.progress}%", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                }
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.judul.ifBlank { item.seriesUrl }, color = TextPrimary, fontSize = 11.sp, maxLines = 2, lineHeight = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Episode ${item.episode}", color = TextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun GenreExplorer(onGenreClick: (String) -> Unit) {
    val genres = listOf(
        "action" to "Action", "adventure" to "Adventure", "fantasy" to "Fantasy",
        "romance" to "Romance", "comedy" to "Comedy", "drama" to "Drama",
        "sci-fi" to "Sci-Fi", "mystery" to "Mystery", "slice-of-life" to "Slice of Life"
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(genres.size) { index ->
            val (slug, label) = genres[index]
            Box(
                Modifier.size(132.dp, 78.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF151515), Color(0xFF0A0A0A))))
                    .border(1.dp, Hairline, RoundedCornerShape(18.dp))
                    .clickable { onGenreClick(slug) }
                    .padding(12.dp)
            ) {
                CornerGlints(Modifier.matchParentSize().clip(RoundedCornerShape(18.dp)), radius = 22f)
                Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    Modifier.align(Alignment.BottomStart).width(28.dp).height(2.dp)
                        .clip(RoundedCornerShape(50)).background(TextSecondary)
                )
            }
        }
    }
}

// Deterministic, muted ambient tint per anime. Kept very low opacity so the
// artwork stays the source of colour rather than the UI chrome.
private val AmbientPalette = listOf(
    Color(0x157A2F2F), // crimson
    Color(0x142A4A7A), // cool blue
    Color(0x164A2A7A), // violet
    Color(0x123F7A4A), // restrained green
    Color(0x157A5A2F)  // amber
)

private fun ambientColorFor(anime: Anime): Color {
    val slot = (anime.url.hashCode() and 0x7FFFFFFF) % AmbientPalette.size
    return AmbientPalette[slot]
}
