package dev.gnesny.tunelist.main

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.media.ui.LibraryScreen
import dev.gnesny.tunelist.player.ui.PlayerActivity
import dev.gnesny.tunelist.playlist.ui.PlaylistScreen
import dev.gnesny.tunelist.playlisteditor.ui.PlaylistEditorScreen
import dev.gnesny.tunelist.search.ui.SearchScreen
import dev.gnesny.tunelist.settings.ui.SettingsScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private enum class TopLevelDestination(val route: String, @StringRes val label: Int, val icon: ImageVector) {
    SEARCH("search", R.string.search, Icons.Rounded.Search),
    LIBRARY("library", R.string.media, Icons.Rounded.LibraryMusic),
    SETTINGS("settings", R.string.settings, Icons.Rounded.Settings),
}

private object Routes {
    const val PLAYLIST_ID = "playlistId"
    const val PLAYLIST = "playlist/{$PLAYLIST_ID}"
    const val NEW_PLAYLIST = "playlist_editor"
    const val EDIT_PLAYLIST = "playlist_editor/{$PLAYLIST_ID}"

    fun playlist(id: Long) = "playlist/$id"
    fun editPlaylist(id: Long) = "playlist_editor/$id"
}

private const val TRANSITION_MS = 320

@Composable
fun TunelistApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopLevelDestination.entries.any { it.route == currentDestination?.route }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { scope.launch { snackbarHostState.showSnackbar(it) } }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = isTopLevel || currentDestination == null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                BottomBar(navController, currentRoute = currentDestination)
            }
        },
    ) { padding ->
        TunelistNavHost(
            navController = navController,
            showMessage = showMessage,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        )
    }
}

@Composable
private fun BottomBar(navController: NavHostController, currentRoute: NavDestination?) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(stringResource(destination.label)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}

@Composable
private fun TunelistNavHost(
    navController: NavHostController,
    showMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val openTrack: (Track) -> Unit = { PlayerActivity.start(context, it) }

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.LIBRARY.route,
        modifier = modifier,
        enterTransition = { fadeIn(tween(TRANSITION_MS)) + slideInHorizontally(tween(TRANSITION_MS)) { it / 8 } },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_MS)) + slideOutHorizontally(tween(TRANSITION_MS)) { it / 8 } },
    ) {
        composable(TopLevelDestination.SEARCH.route) {
            TopLevelScreen { SearchScreen(onOpenTrack = openTrack) }
        }
        composable(TopLevelDestination.LIBRARY.route) {
            TopLevelScreen {
                LibraryScreen(
                    onOpenTrack = openTrack,
                    onOpenPlaylist = { navController.navigate(Routes.playlist(it)) },
                    onCreatePlaylist = { navController.navigate(Routes.NEW_PLAYLIST) },
                )
            }
        }
        composable(TopLevelDestination.SETTINGS.route) {
            TopLevelScreen { SettingsScreen() }
        }
        composable(
            route = Routes.PLAYLIST,
            arguments = listOf(navArgument(Routes.PLAYLIST_ID) { type = NavType.LongType }),
        ) { entry ->
            val playlistId = requireNotNull(entry.arguments).getLong(Routes.PLAYLIST_ID)
            PlaylistScreen(
                viewModel = koinViewModel { parametersOf(playlistId) },
                onBack = { navController.popBackStack() },
                onOpenTrack = openTrack,
                onEdit = { navController.navigate(Routes.editPlaylist(playlistId)) },
                onMessage = showMessage,
            )
        }
        composable(Routes.NEW_PLAYLIST) {
            PlaylistEditorRoute(playlistId = null, navController = navController, showMessage = showMessage)
        }
        composable(
            route = Routes.EDIT_PLAYLIST,
            arguments = listOf(navArgument(Routes.PLAYLIST_ID) { type = NavType.LongType }),
        ) { entry ->
            val playlistId = requireNotNull(entry.arguments).getLong(Routes.PLAYLIST_ID)
            PlaylistEditorRoute(playlistId = playlistId, navController = navController, showMessage = showMessage)
        }
    }
}

@Composable
private fun TopLevelScreen(content: @Composable () -> Unit) {
    Box(Modifier.statusBarsPadding()) { content() }
}

@Composable
private fun PlaylistEditorRoute(playlistId: Long?, navController: NavHostController, showMessage: (String) -> Unit) {
    val context = LocalContext.current
    PlaylistEditorScreen(
        viewModel = koinViewModel { parametersOf(playlistId) },
        onClose = { navController.popBackStack() },
        onSaved = { name ->
            if (playlistId == null) showMessage(context.getString(R.string.playlist_created, name))
            navController.popBackStack()
        },
    )
}
