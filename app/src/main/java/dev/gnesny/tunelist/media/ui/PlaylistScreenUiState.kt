package dev.gnesny.tunelist.media.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Playlist

@Immutable
data class PlaylistScreenUiState(
    val playlists: List<Playlist> = emptyList(),
    val placeholder: Int = R.drawable.ic_placeholder_nothing_found,
    @StringRes val placeholderText: Int = R.string.text_for_placeholder_nothing_found,
    val isPlaceholderVisible: Boolean = false,
)
