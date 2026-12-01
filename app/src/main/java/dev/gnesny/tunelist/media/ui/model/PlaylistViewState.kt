package dev.gnesny.tunelist.media.ui.model

import dev.gnesny.tunelist.domain.models.Playlist

sealed interface PlaylistViewState {
    data class PlaylistSuccess(val playlists: List<Playlist>) : PlaylistViewState
    object Empty : PlaylistViewState
}
