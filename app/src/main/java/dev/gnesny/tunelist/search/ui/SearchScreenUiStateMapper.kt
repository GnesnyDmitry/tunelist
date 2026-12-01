package dev.gnesny.tunelist.search.ui

import dev.gnesny.tunelist.search.ui.model.SearchViewState

class SearchScreenUiStateMapper {

    fun map(state: SearchViewState): SearchScreenUiState {
        return when (state) {
            is SearchViewState.Default -> SearchScreenUiState(isIdle = true)
            is SearchViewState.Error -> SearchScreenUiState(placeholder = SearchPlaceholder.NO_CONNECTION)
            is SearchViewState.HistoryContent -> if (state.list.isEmpty()) {
                SearchScreenUiState(isIdle = true)
            } else {
                SearchScreenUiState(isHistory = true, tracks = state.list)
            }
            is SearchViewState.Loading -> SearchScreenUiState(isLoading = true)
            is SearchViewState.NoData -> SearchScreenUiState(placeholder = SearchPlaceholder.NOTHING_FOUND)
            is SearchViewState.SearchContent -> SearchScreenUiState(tracks = state.list)
        }
    }
}
