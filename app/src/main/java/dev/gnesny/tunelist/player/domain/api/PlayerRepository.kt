package dev.gnesny.tunelist.player.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.domain.model.MediaPlayerState
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {

    var state: MediaPlayerState

    suspend fun addToFavorites(track: Track)
    suspend fun removeFromFavorites(track: Track)
    fun isFavorite(id: Long): Flow<Boolean>
    fun prepareMediaPlayer(url: String)
    fun startTrack()
    fun getTime(): Int
    fun getDuration(): Int
    fun seekTo(positionMs: Int)
    fun setStopListener(action: () -> Unit)
    fun stopTrack()
    fun stopMediaPlayer()
}
