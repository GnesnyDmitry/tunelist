package dev.gnesny.tunelist.player.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.MediaServiceController
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.domain.api.PlayerInteractor
import dev.gnesny.tunelist.player.domain.model.PlaybackState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PlayerMessage {
    data class AddedToPlaylist(val playlistName: String) : PlayerMessage
    data class AlreadyInPlaylist(val playlistName: String) : PlayerMessage
}

class PlayerViewModel(
    private val playerInteractor: PlayerInteractor,
    private val playlistDbInteractor: PlaylistDbInteractor,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val playback = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = playback.asStateFlow()

    private val favorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = favorite.asStateFlow()

    val playlists: StateFlow<List<Playlist>> = playlistDbInteractor.getPlaylists()
        .flowOn(ioDispatcher)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val messageChannel = Channel<PlayerMessage>(Channel.BUFFERED)
    val messages: Flow<PlayerMessage> = messageChannel.receiveAsFlow()

    private var mediaServiceController: MediaServiceController? = null
    private var playbackJob: Job? = null

    override fun onCleared() {
        super.onCleared()
        mediaServiceController?.stop()
        mediaServiceController = null
    }

    fun bindService(controller: MediaServiceController) {
        mediaServiceController = controller
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            controller.playbackState.collect { playback.value = it }
        }
    }

    fun loadFavoriteState(trackId: Long) {
        viewModelScope.launch(ioDispatcher) {
            favorite.value = playerInteractor.isFavorite(trackId).first()
        }
    }

    fun onClickedFavorite(track: Track) {
        viewModelScope.launch(ioDispatcher) {
            val isFavorite = playerInteractor.isFavorite(track.trackId).first()
            if (isFavorite) {
                playerInteractor.removeFromFavorites(track)
            } else {
                playerInteractor.handleFavoritesTrack(track)
            }
            favorite.value = !isFavorite
        }
    }

    fun onClickedPlaylist(track: Track, playlist: Playlist) {
        viewModelScope.launch(ioDispatcher) {
            val message = if (playlistDbInteractor.isTrackAlreadyInPlaylist(playlist.id, track.trackId)) {
                PlayerMessage.AlreadyInPlaylist(playlist.name)
            } else {
                playlistDbInteractor.addToPlaylist(track, playlist)
                PlayerMessage.AddedToPlaylist(playlist.name)
            }
            messageChannel.send(message)
        }
    }

    fun onClickedPlayPause() {
        val controller = mediaServiceController ?: return
        if (playback.value.isPlaying) controller.pause() else controller.play()
    }

    fun onSeek(positionMs: Int) {
        mediaServiceController?.seekTo(positionMs)
    }

    fun preparePlayer(url: String) {
        mediaServiceController?.prepareMediaPlayer(url)
    }

    fun pause() {
        mediaServiceController?.pause()
    }

    fun showNotification(title: String, artist: String) {
        mediaServiceController?.showNotification(title, artist)
    }

    fun hideNotification() {
        mediaServiceController?.hideNotification()
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
