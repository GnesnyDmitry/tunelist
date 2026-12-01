package dev.gnesny.tunelist.media.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.media.presentation.FavoriteTracksState
import dev.gnesny.tunelist.media.presentation.FavoriteTracksViewModel
import dev.gnesny.tunelist.ui.components.EmptyState
import dev.gnesny.tunelist.ui.components.TrackRow
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoriteTracksTab(onOpenTrack: (Track) -> Unit, viewModel: FavoriteTracksViewModel = koinViewModel()) {
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()
    FavoriteTracksContent(state, onOpenTrack)
}

@Composable
fun FavoriteTracksContent(state: FavoriteTracksState, onOpenTrack: (Track) -> Unit) {
    when (state) {
        FavoriteTracksState.Loading -> Unit
        FavoriteTracksState.Empty -> EmptyState(
            icon = Icons.Rounded.FavoriteBorder,
            title = stringResource(R.string.empty_library),
            subtitle = stringResource(R.string.empty_library_hint),
            modifier = Modifier.padding(top = 48.dp),
        )
        is FavoriteTracksState.Content -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(state.tracks, key = { it.trackId }) { track ->
                TrackRow(track = track, onClick = onOpenTrack, modifier = Modifier.animateItem())
            }
        }
    }
}
