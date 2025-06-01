package dev.gnesny.tunelist.media.ui

import androidx.compose.runtime.Immutable
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Playlist

@Immutable
data class PlaylistScreenUiState(
    val playlists: List<Playlist> = emptyList(),
    val placeholder: Int = R.drawable.ic_placeholder_nothing_found,
    val placeholderText: String = "",
    val isPlaceholderVisible: Boolean = false
)
