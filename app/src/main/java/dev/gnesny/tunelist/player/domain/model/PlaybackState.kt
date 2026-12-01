package dev.gnesny.tunelist.player.domain.model

data class PlaybackState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
)
