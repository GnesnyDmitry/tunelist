package dev.gnesny.tunelist.media.ui

import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Playlist

data class PlaylistScreenUiState(
    val playlists: List<Playlist> = emptyList(),
    val placeholder: Int = R.drawable.ic_placeholder_nothing_found,
    val placeholderText: String = "",
    val isPlaceholderVisible: Boolean = false
)
