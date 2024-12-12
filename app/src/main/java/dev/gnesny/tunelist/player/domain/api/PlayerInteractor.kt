package dev.gnesny.tunelist.player.domain.api

import dev.gnesny.tunelist.player.ui.model.MediaPlayerState

interface PlayerInteractor {
    fun prepareMediaPlayer(url: String)
    fun startTrack()
    fun getTime(): Int
    fun onTrackEnd(action: () -> Unit)
    fun stopTrack()
    fun stopMediaPlayer()
    fun getState(): MediaPlayerState
}