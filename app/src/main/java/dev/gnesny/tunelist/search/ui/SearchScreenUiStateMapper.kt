package dev.gnesny.tunelist.search.ui

import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.search.ui.model.SearchViewState

class SearchScreenUiStateMapper {

    fun map(state: SearchViewState): SearchScreenUiState {
        return when (state) {
            is SearchViewState.Default -> SearchScreenUiState(tracks = emptyList())
            is SearchViewState.Error -> SearchScreenUiState(
                isPlaceholderVisible = true,
                placeholder = R.drawable.ic_placeholder_no_connection,
                placeholderText = R.string.placeholder_connection_problem,
            )
            is SearchViewState.HistoryContent -> SearchScreenUiState(
                isHistoryHeaderVisible = true,
                tracks = state.list,
                isHistoryButtonClearVisible = true,
            )
            is SearchViewState.Loading -> SearchScreenUiState()
            is SearchViewState.NoData -> SearchScreenUiState(
                isPlaceholderVisible = true,
                placeholder = R.drawable.ic_placeholder_nothing_found,
                placeholderText = R.string.text_for_placeholder_nothing_found,
            )
            is SearchViewState.SearchContent -> SearchScreenUiState(tracks = state.list)
        }
    }
}
