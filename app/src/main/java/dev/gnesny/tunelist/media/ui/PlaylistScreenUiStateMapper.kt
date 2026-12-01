package dev.gnesny.tunelist.media.ui

import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.media.ui.model.PlaylistViewState

class PlaylistScreenUiStateMapper {
    fun map(state: PlaylistViewState): PlaylistScreenUiState {
        return when (state) {
            is PlaylistViewState.Empty -> PlaylistScreenUiState(
                placeholder = R.drawable.ic_placeholder_nothing_found,
                placeholderText = R.string.empty_playlist,
                isPlaceholderVisible = true,
            )
            is PlaylistViewState.PlaylistSuccess -> PlaylistScreenUiState(playlists = state.playlists)
        }
    }
}
