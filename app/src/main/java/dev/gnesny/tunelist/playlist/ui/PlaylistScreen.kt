package dev.gnesny.tunelist.playlist.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.playlist.presentation.PlaylistUiState
import dev.gnesny.tunelist.playlist.presentation.PlaylistViewModel
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.EmptyState
import dev.gnesny.tunelist.ui.components.PlaylistCover
import dev.gnesny.tunelist.ui.components.TrackRow
import dev.gnesny.tunelist.util.getTimeFormat
import java.util.concurrent.TimeUnit

@Composable
fun PlaylistScreen(
    viewModel: PlaylistViewModel,
    onBack: () -> Unit,
    onOpenTrack: (Track) -> Unit,
    onEdit: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var trackToDelete by remember { mutableStateOf<Track?>(null) }
    var isDeletePlaylistDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) { viewModel.loadPlaylist() }

    val content = state as? PlaylistUiState.Content ?: return
    PlaylistContent(
        state = content,
        onBack = onBack,
        onOpenTrack = onOpenTrack,
        onLongClickTrack = { trackToDelete = it },
        onShare = {
            if (content.tracks.isEmpty()) {
                onMessage(context.getString(R.string.snack_nothing_to_share))
            } else {
                sharePlaylist(context, content)
            }
        },
        onEdit = onEdit,
        onDelete = { isDeletePlaylistDialogVisible = true },
    )

    trackToDelete?.let { track ->
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_track_title),
            onConfirm = {
                viewModel.deleteTrack(track.trackId)
                trackToDelete = null
            },
            onDismiss = { trackToDelete = null },
        )
    }
    if (isDeletePlaylistDialogVisible) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_playlist_title),
            onConfirm = {
                viewModel.deletePlaylist()
                onBack()
            },
            onDismiss = { isDeletePlaylistDialogVisible = false },
        )
    }
}

@Composable
fun PlaylistContent(
    state: PlaylistUiState.Content,
    onBack: () -> Unit,
    onOpenTrack: (Track) -> Unit,
    onLongClickTrack: (Track) -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "header") { PlaylistHeader(state, onBack, onShare, onEdit, onDelete) }
        if (state.tracks.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Rounded.LibraryMusic,
                    title = stringResource(R.string.snack_playlist_empty),
                    subtitle = stringResource(R.string.playlist_empty_hint),
                )
            }
        }
        items(state.tracks, key = { it.trackId }) { track ->
            TrackRow(
                track = track,
                onClick = onOpenTrack,
                onLongClick = onLongClickTrack,
                modifier = Modifier.animateItem(),
            )
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
private fun PlaylistHeader(
    state: PlaylistUiState.Content,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val playlist = state.playlist
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background),
                ),
            )
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val buttonColors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            )
            FilledTonalIconButton(onClick = onBack, colors = buttonColors) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Box {
                var expanded by remember { mutableStateOf(false) }
                FilledTonalIconButton(onClick = { expanded = true }, colors = buttonColors) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.more))
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_playlist)) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                        onClick = {
                            expanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
        PlaylistCover(
            coverUri = playlist.uri,
            artworkUrls = playlist.artworkUrls,
            shape = MaterialTheme.shapes.large,
            iconSize = 64.dp,
            modifier = Modifier
                .size(220.dp)
                .shadow(24.dp, MaterialTheme.shapes.large),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        if (playlist.description.isNotBlank()) {
            Text(
                text = playlist.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
        }
        Text(
            text = playlistMeta(playlist.trackCount, state.totalTimeMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.share))
            }
            FilledTonalButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.edit))
            }
        }
    }
}

@Composable
private fun playlistMeta(trackCount: Int, totalTimeMillis: Int): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(totalTimeMillis.toLong()).toInt()
    val tracks = pluralStringResource(R.plurals.track_count, trackCount, trackCount)
    val duration = pluralStringResource(R.plurals.minutes_count, minutes, minutes)
    return "$tracks  ·  $duration".uppercase()
}

@Composable
private fun ConfirmDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.dialog_yes)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_no)) } },
    )
}

private fun sharePlaylist(context: Context, state: PlaylistUiState.Content) {
    val resources = context.resources
    val playlist = state.playlist
    val text = buildString {
        appendLine(playlist.name)
        if (playlist.description.isNotBlank()) appendLine(playlist.description)
        appendLine(resources.getQuantityString(R.plurals.track_count, playlist.trackCount, playlist.trackCount))
        appendLine()
        state.tracks.forEachIndexed { index, track ->
            val duration = track.trackTimeMillis.getTimeFormat()
            appendLine("${index + 1}. ${track.artistName} - ${track.trackName} ($duration)")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
}

@Preview
@Composable
private fun PlaylistContentPreview() {
    TunelistTheme {
        Surface {
            PlaylistContent(
                state = PlaylistUiState.Content(
                    playlist = Playlist(id = 1, name = "Late night drive", description = "Synths and rain"),
                    tracks = emptyList(),
                ),
                onBack = {},
                onOpenTrack = {},
                onLongClickTrack = {},
                onShare = {},
                onEdit = {},
                onDelete = {},
            )
        }
    }
}
