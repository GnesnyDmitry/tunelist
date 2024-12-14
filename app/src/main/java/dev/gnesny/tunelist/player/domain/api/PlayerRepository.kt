package dev.gnesny.tunelist.player.domain.api

import dev.gnesny.tunelist.player.ui.model.MediaPlayerState

interface PlayerRepository {

    var state: MediaPlayerState

    fun prepareMediaPlayer(url: String)
    fun startTrack()
    fun getTime(): Int
    fun setStopListener(action: () -> Unit)
    fun stopTrack()
    fun stopMediaPlayer()
}