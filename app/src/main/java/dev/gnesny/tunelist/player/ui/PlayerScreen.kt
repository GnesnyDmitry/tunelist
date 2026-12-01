package dev.gnesny.tunelist.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.domain.model.PlaybackState
import dev.gnesny.tunelist.player.presentation.PlayerMessage
import dev.gnesny.tunelist.player.presentation.PlayerViewModel
import dev.gnesny.tunelist.playlisteditor.ui.PlaylistEditorScreen
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.Artwork
import dev.gnesny.tunelist.util.getTimeFormat
import dev.gnesny.tunelist.util.withArtworkSize
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private const val PLAYER_ARTWORK_PX = 600
private const val PAUSED_ARTWORK_SCALE = 0.9f
private const val BACKDROP_ALPHA = 0.55f
private const val COLOR_ANIMATION_MS = 700

@Composable
fun PlayerRoute(track: Track, viewModel: PlayerViewModel, onBack: () -> Unit) {
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isSheetVisible by rememberSaveable { mutableStateOf(false) }
    // Each opening of the editor gets a fresh ViewModel instead of the previous, already saved one.
    var editorSession by rememberSaveable { mutableIntStateOf(0) }
    var isEditorVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                is PlayerMessage.AddedToPlaylist -> {
                    isSheetVisible = false
                    context.getString(R.string.snack_track_added, message.playlistName)
                }
                is PlayerMessage.AlreadyInPlaylist ->
                    context.getString(R.string.snack_track_already_added, message.playlistName)
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    Box(Modifier.fillMaxSize()) {
        PlayerContent(
            track = track,
            playback = playback,
            isFavorite = isFavorite,
            onBack = onBack,
            onPlayPause = viewModel::onClickedPlayPause,
            onSeek = viewModel::onSeek,
            onFavorite = { viewModel.onClickedFavorite(track) },
            onAddToPlaylist = { isSheetVisible = true },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
        AnimatedVisibility(
            visible = isEditorVisible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            Surface(Modifier.fillMaxSize()) {
                PlaylistEditorScreen(
                    viewModel = koinViewModel(key = "playlist_editor_$editorSession") { parametersOf(null) },
                    onClose = { isEditorVisible = false },
                    onSaved = { name ->
                        isEditorVisible = false
                        val text = context.getString(R.string.playlist_created, name)
                        scope.launch { snackbarHostState.showSnackbar(text) }
                    },
                )
            }
        }
    }

    if (isSheetVisible) {
        AddToPlaylistSheet(
            playlists = playlists,
            onDismiss = { isSheetVisible = false },
            onNewPlaylist = {
                isSheetVisible = false
                editorSession++
                isEditorVisible = true
            },
            onSelect = { viewModel.onClickedPlaylist(track, it) },
        )
    }
}

@Composable
fun PlayerContent(
    track: Track,
    playback: PlaybackState,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val artworkUrl = track.artworkUrl100.withArtworkSize(PLAYER_ARTWORK_PX)
    val background = MaterialTheme.colorScheme.background
    val extractedAccent = rememberArtworkAccent(artworkUrl, isSystemInDarkTheme())
    val accent by animateColorAsState(
        targetValue = extractedAccent ?: MaterialTheme.colorScheme.primary,
        animationSpec = tween(COLOR_ANIMATION_MS),
        label = "playerAccent",
    )
    val backdrop = accent.copy(alpha = BACKDROP_ALPHA).compositeOver(background)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to backdrop, 0.65f to background))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PlayerTopBar(album = track.collectionName, onBack = onBack)
        val artworkScale by animateFloatAsState(
            targetValue = if (playback.isPlaying) 1f else PAUSED_ARTWORK_SCALE,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "artworkScale",
        )
        Artwork(
            url = artworkUrl,
            contentDescription = track.collectionName,
            shape = MaterialTheme.shapes.large,
            iconSize = 72.dp,
            modifier = Modifier
                .padding(horizontal = 28.dp, vertical = 12.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .scale(artworkScale)
                .shadow(32.dp, MaterialTheme.shapes.large, ambientColor = accent, spotColor = accent),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = track.trackName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .basicMarquee(),
        )
        Text(
            text = track.artistName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
        )
        SeekBar(playback = playback, accent = accent, onSeek = onSeek)
        PlayerControls(
            playback = playback,
            isFavorite = isFavorite,
            accent = accent,
            onPlayPause = onPlayPause,
            onFavorite = onFavorite,
            onAddToPlaylist = onAddToPlaylist,
        )
        TrackDetails(track)
    }
}

@Composable
private fun PlayerTopBar(album: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(R.string.back),
                modifier = Modifier.size(32.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.now_playing).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = album,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
        }
        Spacer(Modifier.size(48.dp))
    }
}

@Composable
private fun SeekBar(playback: PlaybackState, accent: Color, onSeek: (Int) -> Unit) {
    var dragPosition by remember { mutableFloatStateOf(-1f) }
    val duration = playback.durationMs.coerceAtLeast(1).toFloat()
    val position = if (dragPosition >= 0f) dragPosition else playback.positionMs.toFloat()

    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Slider(
            value = position.coerceIn(0f, duration),
            onValueChange = { dragPosition = it },
            onValueChangeFinished = {
                onSeek(dragPosition.toInt())
                dragPosition = -1f
            },
            valueRange = 0f..duration,
            enabled = playback.isReady,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            ),
        )
        Row(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = position.toInt().getTimeFormat(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = playback.durationMs.getTimeFormat(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlayerControls(
    playback: PlaybackState,
    isFavorite: Boolean,
    accent: Color,
    onPlayPause: () -> Unit,
    onFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val sideButtonColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(onClick = onAddToPlaylist, colors = sideButtonColors, modifier = Modifier.size(56.dp)) {
            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = stringResource(R.string.add_to_playlist))
        }
        PlayPauseButton(
            isPlaying = playback.isPlaying,
            isReady = playback.isReady,
            color = accent,
            onClick = onPlayPause,
            contentDescription = stringResource(if (playback.isPlaying) R.string.pause else R.string.play),
        )
        FilledTonalIconButton(onClick = onFavorite, colors = sideButtonColors, modifier = Modifier.size(56.dp)) {
            AnimatedContent(
                targetState = isFavorite,
                transitionSpec = {
                    scaleIn(spring(dampingRatio = Spring.DampingRatioHighBouncy)) togetherWith scaleOut()
                },
                label = "favoriteIcon",
            ) { favorite ->
                Icon(
                    imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(
                        if (favorite) R.string.remove_from_favorites else R.string.add_to_favorites,
                    ),
                    tint = if (favorite) accent else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun TrackDetails(track: Track) {
    val details = listOfNotNull(
        R.string.album to track.collectionName.takeIf { it.isNotBlank() },
        R.string.year to track.releaseDate.take(4).takeIf { it.isNotBlank() },
        R.string.genre to track.primaryGenreName,
        R.string.country to track.country,
        R.string.duration to track.trackTimeMillis.getTimeFormat(),
    ).mapNotNull { (label, value) -> value?.let { label to it } }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.about_track).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 6.dp),
            )
            details.forEach { (label, value) ->
                Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(2f),
                    )
                }
            }
        }
    }
}

@Preview(heightDp = 900)
@Composable
private fun PlayerContentPreview() {
    TunelistTheme(darkTheme = true) {
        Surface {
            PlayerContent(
                track = Track(
                    trackId = 1L,
                    trackName = "Kerala",
                    artistName = "Bonobo",
                    trackTimeMillis = 228_000,
                    artworkUrl100 = "",
                    collectionName = "Migration",
                    releaseDate = "2017-01-13T08:00:00Z",
                    primaryGenreName = "Electronic",
                    country = "USA",
                    previewUrl = null,
                ),
                playback = PlaybackState(isReady = true, isPlaying = true, positionMs = 12_000, durationMs = 30_000),
                isFavorite = true,
                onBack = {},
                onPlayPause = {},
                onSeek = {},
                onFavorite = {},
                onAddToPlaylist = {},
            )
        }
    }
}
