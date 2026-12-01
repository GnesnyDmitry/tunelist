package dev.gnesny.tunelist

import dev.gnesny.tunelist.player.domain.model.PlaybackState
import kotlinx.coroutines.flow.StateFlow

interface MediaServiceController {
    val playbackState: StateFlow<PlaybackState>
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Int)
    fun prepareMediaPlayer(uri: String)
    fun showNotification(title: String, artist: String)
    fun hideNotification()
}
