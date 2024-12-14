package dev.gnesny.tunelist.search.ui.model

import dev.gnesny.tunelist.domain.models.Track

sealed interface SearchViewState {
    object Default: SearchViewState
    object Loading: SearchViewState
    data class SearchContent(val list: List<Track>): SearchViewState
    class NoData(val data: List<Track>): SearchViewState
    data class HistoryContent(val list: List<Track>): SearchViewState
    object Error: SearchViewState
    data class ClearBtn(val state: Enum<ClearBtnState>) : SearchViewState
}