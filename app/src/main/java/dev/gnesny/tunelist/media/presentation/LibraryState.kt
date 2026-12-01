package dev.gnesny.tunelist.media.presentation

import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track

sealed interface FavoriteTracksState {
    data object Loading : FavoriteTracksState
    data object Empty : FavoriteTracksState
    data class Content(val tracks: List<Track>) : FavoriteTracksState
}

sealed interface PlaylistsState {
    data object Loading : PlaylistsState
    data class Content(val playlists: List<Playlist>) : PlaylistsState
}
