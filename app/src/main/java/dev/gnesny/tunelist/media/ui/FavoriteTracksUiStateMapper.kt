package dev.gnesny.tunelist.media.ui

import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.media.ui.model.FavoriteFragState

class FavoriteTracksUiStateMapper {
    fun map(state: FavoriteFragState): FavoriteTracksUiState {
        return when (state) {
            is FavoriteFragState.Empty -> FavoriteTracksUiState(
                isPlaceholderVisible = true,
                placeholder = R.drawable.ic_placeholder_nothing_found,
                placeholderText = R.string.empty_library,
            )
            is FavoriteFragState.Success -> FavoriteTracksUiState(tracks = state.list)
        }
    }
}
