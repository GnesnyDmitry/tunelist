package dev.gnesny.tunelist.domain.interactor

import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistDbInteractor {

    suspend fun createPlaylist(playlist: Playlist)
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun addToPlaylist(track: Track, playlist: Playlist)
    suspend fun getPlaylist(id: Long): Playlist
    suspend fun removeTrack(playlistId: Long, trackId: Long)
    suspend fun removePlaylist(playlistId: Long)
    suspend fun updatePlaylist(id: Long, uri: String, name: String, description: String)
    suspend fun getTracks(playlistId: Long): List<Track>
    suspend fun isTrackAlreadyInPlaylist(playlistId: Long, trackId: Long): Boolean
}
