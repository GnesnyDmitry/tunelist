package dev.gnesny.tunelist.player.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.ui.model.MediaPlayerState
import kotlinx.coroutines.flow.Flow

interface PlayerInteractor {
    fun isFavorite(id: Int): Flow<Boolean>
    suspend fun handleFavoritesTrack(track: Track)
    suspend fun removeFromFavorites(track: Track)
    fun prepareMediaPlayer(url: String)
    fun startTrack()
    fun getTime(): Int
    fun onTrackEnd(action: () -> Unit)
    fun stopTrack()
    fun stopMediaPlayer()
    fun getState(): MediaPlayerState
}
