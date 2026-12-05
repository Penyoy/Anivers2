package com.anivers.anime.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.anivers.anime.data.repository.FirestoreRepository
import com.anivers.anime.ui.theme.Accent
import com.anivers.anime.ui.theme.Hairline
import com.anivers.anime.ui.theme.SignalGreen
import com.anivers.anime.ui.theme.SurfacePanel
import com.anivers.anime.ui.theme.TextMuted

data class BottomItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun BottomBar(navController: NavController) {
    val context = LocalContext.current
    val fsRepo = remember { FirestoreRepository(context) }
    val bookmarks by fsRepo.bookmarksFlow().collectAsState(initial = emptyList())

    val items = listOf(
        BottomItem("home", "Home", Icons.Filled.Home),
        BottomItem("jadwal", "Jadwal", Icons.Filled.CalendarMonth),
        BottomItem("history", "Recent", Icons.Filled.History),
        BottomItem("bookmark", "Save", Icons.Filled.Bookmark),
        BottomItem("profile", "Profile", Icons.Filled.Person)
    )

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: "home"

    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(SurfacePanel.copy(alpha = 0.96f))
                .border(1.dp, Hairline, RoundedCornerShape(22.dp))
        ) {
            // neutral illuminated edge with a trace of green at the centre
            Box(
                Modifier.fillMaxWidth().height(1.dp).background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x14FFFFFF),
                            SignalGreen.copy(alpha = 0.22f),
                            Color(0x14FFFFFF),
                            Color.Transparent
                        )
                    )
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (item in items) {
                    val isSelected = when (item.route) {
                        "home" -> currentRoute.startsWith("home") || currentRoute.startsWith("anime/") || currentRoute.startsWith("watch/") || currentRoute.startsWith("genre/") || currentRoute.startsWith("explore") || currentRoute.startsWith("search")
                        "jadwal" -> currentRoute.startsWith("jadwal")
                        "history" -> currentRoute == "history"
                        "bookmark" -> currentRoute == "bookmark"
                        "profile" -> currentRoute == "profile" || currentRoute == "auth"
                        else -> currentRoute.startsWith(item.route)
                    }
                    BottomGlassItem(
                        item = item,
                        selected = isSelected,
                        badgeCount = if (item.route == "bookmark" && bookmarks.isNotEmpty()) bookmarks.size else null,
                        onClick = {
                            val isSameTab = currentRoute == item.route
                            navController.navigate(item.route) {
                                popUpTo("home") {
                                    saveState = true
                                    inclusive = isSameTab
                                }
                                launchSingleTop = true
                                restoreState = !isSameTab
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomGlassItem(
    item: BottomItem,
    selected: Boolean,
    badgeCount: Int?,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(targetValue = if (selected) 1.04f else 1f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow), label = "scale")
    val iconColor by animateColorAsState(targetValue = if (selected) Accent else TextMuted, label = "icon")
    val textColor by animateColorAsState(targetValue = if (selected) Accent else TextMuted, label = "text")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) Color(0x1AFFFFFF) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount != null && badgeCount > 0) {
                        Badge(
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White,
                            modifier = Modifier.offset(x = 4.dp, y = (-4).dp)
                        ) { Text(if (badgeCount > 9) "9+" else badgeCount.toString(), fontSize = 9.sp) }
                    }
                }
            ) {
                Icon(item.icon, contentDescription = item.label, tint = iconColor, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            item.label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = 0.2.sp
        )
        Spacer(Modifier.height(if (selected) 1.dp else 4.dp))
        // the only green in the navigation: a tiny selected-state dot
        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(if (selected) SignalGreen else Color.Transparent))
    }
}
