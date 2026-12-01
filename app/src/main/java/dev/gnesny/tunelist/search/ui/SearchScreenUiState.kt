package dev.gnesny.tunelist.search.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track

enum class SearchPlaceholder(@StringRes val title: Int, @StringRes val subtitle: Int) {
    NOTHING_FOUND(R.string.text_for_placeholder_nothing_found, R.string.placeholder_nothing_found_hint),
    NO_CONNECTION(R.string.placeholder_connection_problem, R.string.placeholder_connection_hint),
}

@Immutable
data class SearchScreenUiState(
    val isIdle: Boolean = false,
    val isLoading: Boolean = false,
    val placeholder: SearchPlaceholder? = null,
    val isHistory: Boolean = false,
    val tracks: List<Track> = emptyList(),
)
