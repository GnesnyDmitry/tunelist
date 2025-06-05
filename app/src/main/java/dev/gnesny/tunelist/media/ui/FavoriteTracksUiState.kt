package dev.gnesny.tunelist.media.ui

import androidx.compose.runtime.Immutable
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track

@Immutable
data class FavoriteTracksUiState(
    val tracks: List<Track> = emptyList(),
    val isPlaceholderVisible: Boolean = false,
    val placeholder: Int = R.drawable.ic_placeholder_nothing_found,
    val placeholderText: String = ""
)
