package dev.gnesny.tunelist.media.presentation

import androidx.core.os.bundleOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.findNavController
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.main.MainActivity
import dev.gnesny.tunelist.media.ui.PlaylistScreenUiStateMapper
import dev.gnesny.tunelist.media.ui.model.PlaylistViewState
import dev.gnesny.tunelist.playlist.ui.PlaylistFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val playlistDbInteractor: PlaylistDbInteractor,
    val playlistScreenUiStateMapper: PlaylistScreenUiStateMapper,
) : ViewModel() {

    private val uiState = MutableStateFlow<PlaylistViewState>(PlaylistViewState.Empty)
    val uiStateFlow: StateFlow<PlaylistViewState> = uiState.asStateFlow()

    init {
        getPlaylists()
    }

    private fun getPlaylists() {
        viewModelScope.launch(Dispatchers.IO) {
            playlistDbInteractor.getPlaylists().collect { list ->
                if (list.isEmpty()) {
                    uiState.emit(PlaylistViewState.Empty)
                } else {
                    uiState.emit(PlaylistViewState.PlaylistSuccess(list))
                }
            }
        }
    }

    fun goToCreatePlaylist(context: MainActivity) {
        context.findNavController(R.id.container_view).navigate(
            resId = R.id.action_mediaFrag_to_albumFrag,
        )
    }

    fun goToPlaylist(context: MainActivity, id: Long) {
        context.findNavController(R.id.container_view).navigate(
            resId = R.id.action_mediaFrag_to_playlistFrag,
            args = bundleOf(PlaylistFragment.PLAYLIST_KEY to id),
        )
    }
}
