package dev.gnesny.tunelist.search.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track

@Immutable
data class SearchScreenUiState(
    val isPlaceholderVisible: Boolean = false,
    val placeholder: Int = R.drawable.ic_placeholder_nothing_found,
    val isHistoryHeaderVisible: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val isHistoryButtonClearVisible: Boolean = false,
    @StringRes val placeholderText: Int = R.string.text_for_placeholder_nothing_found,
)
