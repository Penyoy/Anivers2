package com.anivers.anime.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.anivers.anime.ui.screens.*

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val EXPLORE = "explore?type={type}"
    const val SEARCH = "search?q={q}"
    const val GENRE = "genre/{slug}"
    const val DETAIL = "anime/{slug}"
    const val WATCH = "watch/{seriesUrl}/{episode}"
    const val HISTORY = "history"
    const val RECENT = "history" // alias
    const val BOOKMARK = "bookmark"
    const val PROFILE = "profile"
    const val PREMIUM = "premium"
    const val JADWAL = "jadwal"
    const val AUTH = "auth"

    // Slugs may contain '/' (very common for -sub-indo entries). A literal '/'
    // breaks path navigation, so encode it with a reversible sentinel. We must
    // NOT drop it: upstream keys those slugs with a trailing slash.
    private const val SLASH = "__sl__"

    fun decodeArg(value: String): String = value.replace(SLASH, "/")

    private fun pathArg(value: String): String =
        value.trim().replace("/", SLASH).replace("\\", SLASH).take(200).ifEmpty { "unknown" }

    fun explore(type: String? = null) = if (type != null) "explore?type=$type" else "explore"
    fun search(q: String) = "search?q=${java.net.URLEncoder.encode(q, "UTF-8")}"
    fun genre(slug: String) = "genre/${pathArg(slug)}"
    fun detail(slug: String) = "anime/${pathArg(slug)}"
    fun watch(seriesUrl: String, episode: String) = "watch/${pathArg(seriesUrl)}/${pathArg(episode)}"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onLoggedIn = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNotLoggedIn = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onLoginClick = { navController.navigate(Routes.AUTH) },
                onGuestClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.AUTH) {
            ProfileScreen(onAuthSuccess = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.WELCOME) { inclusive = true }
                }
            }, onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateSearch = { navController.navigate(Routes.SEARCH.replace("{q}", "")) },
                onAnimeClick = { slug -> navController.navigate(Routes.detail(slug)) },
                onMoreClick = { type -> navController.navigate(Routes.explore(type)) },
                onGenreClick = { slug -> navController.navigate(Routes.genre(slug)) },
                onProfileClick = { navController.navigate(Routes.PROFILE) }
            )
        }
        composable(
            route = Routes.EXPLORE,
            arguments = listOf(navArgument("type") { type = NavType.StringType; defaultValue = ""; nullable = true })
        ) { backStack ->
            val type = backStack.arguments?.getString("type") ?: ""
            ExploreScreen(
                initialType = type,
                onAnimeClick = { slug -> navController.navigate(Routes.detail(slug)) },
                onGenreClick = { slug -> navController.navigate(Routes.genre(slug)) }
            )
        }
        composable(
            route = Routes.SEARCH,
            arguments = listOf(navArgument("q") { type = NavType.StringType; defaultValue = ""; nullable = true })
        ) { backStack ->
            val q = backStack.arguments?.getString("q") ?: ""
            SearchScreen(
                initialQuery = q,
                onAnimeClick = { slug -> navController.navigate(Routes.detail(slug)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.GENRE,
            arguments = listOf(navArgument("slug") { type = NavType.StringType })
        ) { backStack ->
            val slug = Routes.decodeArg(backStack.arguments?.getString("slug") ?: "")
            GenreScreen(slug = slug, onAnimeClick = { s -> navController.navigate(Routes.detail(s)) }, onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("slug") { type = NavType.StringType })
        ) { backStack ->
            val slug = Routes.decodeArg(backStack.arguments?.getString("slug") ?: "")
            DetailScreen(
                slug = slug,
                onEpisodeClick = { seriesUrl, epUrl -> navController.navigate(Routes.watch(seriesUrl, epUrl)) },
                onGenreClick = { g -> navController.navigate(Routes.genre(g)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.WATCH,
            arguments = listOf(
                navArgument("seriesUrl") { type = NavType.StringType },
                navArgument("episode") { type = NavType.StringType }
            )
        ) { backStack ->
            val seriesUrl = Routes.decodeArg(backStack.arguments?.getString("seriesUrl") ?: "")
            val episode = Routes.decodeArg(backStack.arguments?.getString("episode") ?: "")
            WatchScreen(
                seriesUrl = seriesUrl,
                episode = episode,
                onBack = { navController.popBackStack() },
                onEpisodeClick = { s, e -> navController.navigate(Routes.watch(s, e)) }
            )
        }
        composable(Routes.HISTORY) { HistoryScreen(onWatchClick = { s, e -> navController.navigate(Routes.watch(s, e)) }) }
        composable(Routes.BOOKMARK) { BookmarkScreen(onAnimeClick = { slug -> navController.navigate(Routes.detail(slug)) }) }
        composable(Routes.PROFILE) { ProfileScreen(onNavigate = { route -> navController.navigate(route) }) }
        composable(Routes.PREMIUM) { PremiumScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.JADWAL) { JadwalScreen(onAnimeClick = { slug -> navController.navigate(Routes.detail(slug)) }) }
    }
}
