package dev.gnesny.tunelist.media.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PlaylistsViewModel(playlistDbInteractor: PlaylistDbInteractor) : ViewModel() {

    val uiStateFlow: StateFlow<PlaylistsState> = playlistDbInteractor.getPlaylists()
        .map<_, PlaylistsState> { PlaylistsState.Content(it) }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), PlaylistsState.Loading)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
