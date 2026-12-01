package dev.gnesny.tunelist.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState
import dev.gnesny.tunelist.search.domain.ResponseState.Content
import dev.gnesny.tunelist.search.domain.ResponseState.Error
import dev.gnesny.tunelist.search.domain.ResponseState.NoConnect
import dev.gnesny.tunelist.search.domain.ResponseState.NoData
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.ui.SearchScreenUiStateMapper
import dev.gnesny.tunelist.search.ui.model.SearchViewState
import dev.gnesny.tunelist.util.DELAY1000L
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    private val searchInteractor: TrackInteractor,
    val searchScreenUiStateMapper: SearchScreenUiStateMapper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val trackListHistory = mutableListOf<Track>()

    private val queryFlow = MutableSharedFlow<String>(
        replay = 1,
        extraBufferCapacity = 0,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val searchViewState = MutableStateFlow<SearchViewState>(SearchViewState.Default)

    @OptIn(FlowPreview::class)
    val searchViewStateFlow: Flow<SearchViewState> = queryFlow
        .debounce(DELAY1000L)
        .distinctUntilChanged()
        .map(::mapToSearchViewState)
        .flowOn(ioDispatcher)

    val resultFlow: Flow<SearchViewState> = merge(
        searchViewState,
        searchViewStateFlow,
    )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchViewState.Default,
        )

    private suspend fun mapToSearchViewState(query: String): SearchViewState {
        return if (query.isEmpty()) {
            SearchViewState.HistoryContent(
                searchInteractor.getTracksFromLocalStorage(HISTORY_KEY),
            )
        } else {
            getViewState(searchInteractor.searchTracks(query))
        }
    }

    private fun getViewState(state: ResponseState): SearchViewState {
        return when (state) {
            is NoConnect -> SearchViewState.Error
            is Error -> SearchViewState.Error
            is NoData -> SearchViewState.NoData(state.data)
            is Content -> SearchViewState.SearchContent(state.data)
        }
    }

    init {
        trackListHistory.addAll(searchInteractor.getTracksFromLocalStorage(HISTORY_KEY))
    }

    fun onClickedTrack(track: Track) {
        viewModelScope.launch(ioDispatcher) {
            searchInteractor.saveTrackToLocalStorage(HISTORY_KEY, trackListHistory, track)
        }
    }

    fun onClickedBtnClearHistory() {
        searchViewState.tryEmit(SearchViewState.Default)
        searchInteractor.clearTrackLocalStorage(HISTORY_KEY)
    }

    fun onTextChange(text: String) {
        queryFlow.tryEmit(text)
    }

    fun showHistoryContent() {
        searchViewState.tryEmit(SearchViewState.Loading)
        searchViewState.tryEmit(
            SearchViewState.HistoryContent(
                searchInteractor.getTracksFromLocalStorage(HISTORY_KEY),
            ),
        )
    }

    fun hideHistory() {
        searchViewState.tryEmit(SearchViewState.Default)
    }

    companion object {
        private const val HISTORY_KEY = "history_tracks"
    }
}
