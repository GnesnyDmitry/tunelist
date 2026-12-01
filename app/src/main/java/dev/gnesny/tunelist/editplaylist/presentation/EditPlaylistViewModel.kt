package dev.gnesny.tunelist.editplaylist.presentation

import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.createplaylist.presentation.CreatePlaylistViewModel
import dev.gnesny.tunelist.createplaylist.ui.model.CreatePlaylistViewState
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.models.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EditPlaylistViewModel(
    private val interactor: PlaylistDbInteractor,
) : CreatePlaylistViewModel(interactor) {

    override fun onGoBack() {
        viewModelScope.launch {
            if (playlist.name.isNotEmpty()) {
                uiState.emit(CreatePlaylistViewState.GoBack)
            }
        }
    }

    override fun createPlaylist(data: Playlist?) {
        viewModelScope.launch(Dispatchers.IO) {
            if (data != null && data.name.isNotEmpty()) {
                val updatePlaylist = data.copy(
                    name = playlist.name,
                    description = playlist.description,
                    uri = if (playlist.uri.isEmpty()) data.uri else playlist.uri,
                )
                interactor.updatePlaylist(
                    id = data.id,
                    uri = updatePlaylist.uri,
                    name = updatePlaylist.name,
                    description = updatePlaylist.description,
                )
                uiState.emit(CreatePlaylistViewState.SavePlaylist(playlist.name))
            }
        }
    }
}
