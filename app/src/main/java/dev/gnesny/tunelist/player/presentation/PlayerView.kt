package dev.gnesny.tunelist.player.presentation

import dev.gnesny.tunelist.domain.models.Track

interface PlayerView {
    fun changeImageForPlayButton(image: Int)
    fun updateTrackTimer(time: Int)
    fun getTrack(): Track
}