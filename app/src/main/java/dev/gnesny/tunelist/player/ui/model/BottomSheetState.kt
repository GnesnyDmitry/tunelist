package dev.gnesny.tunelist.player.ui.model

import dev.gnesny.tunelist.domain.models.Playlist

sealed interface BottomSheetState {
    data class Playlists(val playlists: List<Playlist>) : BottomSheetState
    data class AddNewTrackInPlaylist(val playlistName: String) : BottomSheetState
    data class TrackExistInPlaylist(val playlistName: String) : BottomSheetState
    object Empty : BottomSheetState
}
