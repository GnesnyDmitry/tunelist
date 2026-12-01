package dev.gnesny.tunelist.playlisteditor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.models.Playlist
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaylistEditorUiState(
    val name: String = "",
    val description: String = "",
    val coverUri: String = "",
    val isEditing: Boolean = false,
    val isDiscardDialogVisible: Boolean = false,
) {
    val canSave: Boolean get() = name.isNotBlank()
}

sealed interface PlaylistEditorEvent {
    data class Saved(val name: String) : PlaylistEditorEvent
    data object Closed : PlaylistEditorEvent
}

/** Creates a playlist when [playlistId] is null, otherwise edits the existing one. */
class PlaylistEditorViewModel(
    private val playlistId: Long?,
    private val interactor: PlaylistDbInteractor,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val uiState = MutableStateFlow(PlaylistEditorUiState(isEditing = playlistId != null))
    val uiStateFlow: StateFlow<PlaylistEditorUiState> = uiState.asStateFlow()

    private val eventChannel = Channel<PlaylistEditorEvent>(Channel.BUFFERED)
    val events: Flow<PlaylistEditorEvent> = eventChannel.receiveAsFlow()

    private var savedState = uiState.value

    init {
        if (playlistId != null) {
            viewModelScope.launch(ioDispatcher) {
                val playlist = interactor.getPlaylist(playlistId)
                uiState.update {
                    it.copy(name = playlist.name, description = playlist.description, coverUri = playlist.uri)
                }
                savedState = uiState.value
            }
        }
    }

    fun onNameChange(name: String) = uiState.update { it.copy(name = name) }

    fun onDescriptionChange(description: String) = uiState.update { it.copy(description = description) }

    fun onCoverPicked(uri: String) = uiState.update { it.copy(coverUri = uri) }

    fun onClickSave() {
        val state = uiState.value
        if (!state.canSave) return
        viewModelScope.launch(ioDispatcher) {
            val name = state.name.trim()
            val description = state.description.trim()
            if (playlistId == null) {
                interactor.createPlaylist(Playlist(name = name, description = description, uri = state.coverUri))
            } else {
                interactor.updatePlaylist(id = playlistId, uri = state.coverUri, name = name, description = description)
            }
            eventChannel.send(PlaylistEditorEvent.Saved(name))
        }
    }

    fun onClickBack() {
        val state = uiState.value
        val hasChanges = state.copy(isDiscardDialogVisible = false) != savedState
        if (hasChanges) {
            uiState.update { it.copy(isDiscardDialogVisible = true) }
        } else {
            eventChannel.trySend(PlaylistEditorEvent.Closed)
        }
    }

    fun onDiscardConfirmed() {
        uiState.update { it.copy(isDiscardDialogVisible = false) }
        eventChannel.trySend(PlaylistEditorEvent.Closed)
    }

    fun onDiscardDismissed() = uiState.update { it.copy(isDiscardDialogVisible = false) }
}
