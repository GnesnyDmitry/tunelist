package dev.gnesny.tunelist.player.domain.api

import dev.gnesny.tunelist.search.data.StateMedialPlayer

interface PlayerInteractor {
    fun prepareMediaPlayer(url: String)
    fun startTrack()
    fun getTime(): Int
    fun setStopListener(action: () -> Unit)
    fun stopTrack()
    fun stopMediaPlayer()
    fun getState(): StateMedialPlayer
}