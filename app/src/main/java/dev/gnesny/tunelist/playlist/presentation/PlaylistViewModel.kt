package dev.gnesny.tunelist.playlist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PlaylistUiState {
    data object Loading : PlaylistUiState
    data class Content(val playlist: Playlist, val tracks: List<Track>) : PlaylistUiState {
        val totalTimeMillis: Int = tracks.sumOf { it.trackTimeMillis }
    }
}

class PlaylistViewModel(
    private val playlistId: Long,
    private val playlistDbInteractor: PlaylistDbInteractor,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val uiState = MutableStateFlow<PlaylistUiState>(PlaylistUiState.Loading)
    val uiStateFlow: StateFlow<PlaylistUiState> = uiState.asStateFlow()

    /** Reloads on every return to the screen, so edits made in the editor show up immediately. */
    fun loadPlaylist() {
        viewModelScope.launch(ioDispatcher) {
            val playlist = playlistDbInteractor.getPlaylist(playlistId)
            // Newest additions first.
            val tracks = playlistDbInteractor.getTracks(playlistId).asReversed()
            uiState.value = PlaylistUiState.Content(playlist, tracks)
        }
    }

    fun deletePlaylist() {
        viewModelScope.launch(ioDispatcher) {
            playlistDbInteractor.removePlaylist(playlistId)
        }
    }

    fun deleteTrack(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            playlistDbInteractor.removeTrack(playlistId, trackId)
            loadPlaylist()
        }
    }
}
