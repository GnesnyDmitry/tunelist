package dev.gnesny.tunelist.search.ui.model

import dev.gnesny.tunelist.domain.models.Track

sealed interface SearchViewState {
    data object Default : SearchViewState
    data object Loading : SearchViewState
    data class SearchContent(val list: List<Track>) : SearchViewState
    data class NoData(val data: List<Track>) : SearchViewState
    data class HistoryContent(val list: List<Track>) : SearchViewState
    data object Error : SearchViewState
}
