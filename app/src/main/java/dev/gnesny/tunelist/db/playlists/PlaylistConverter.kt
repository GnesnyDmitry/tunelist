package dev.gnesny.tunelist.db.playlists

import androidx.room.TypeConverter
import dev.gnesny.tunelist.db.playlisttracks.TrackForPlaylistEntity
import dev.gnesny.tunelist.db.playlisttracks.TracksPlaylistCrossRef
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track

class PlaylistConverter {

    fun playlistToEntity(playlist: Playlist): PlaylistEntity {
        return PlaylistEntity(
            id = playlist.id,
            uri = playlist.uri,
            name = playlist.name,
            description = playlist.description,
            trackCount = playlist.trackCount,
            date = System.currentTimeMillis(),
        )
    }

    fun playlistEntityToDomain(playlistEntity: PlaylistEntity, artworkUrls: List<String>): Playlist {
        return Playlist(
            id = playlistEntity.id,
            uri = playlistEntity.uri,
            name = playlistEntity.name,
            description = playlistEntity.description,
            trackCount = playlistEntity.trackCount,
            artworkUrls = artworkUrls,
        )
    }

    fun trackToEntity(track: Track): TrackForPlaylistEntity {
        return TrackForPlaylistEntity(
            id = track.trackId.toString(),
            trackName = track.trackName,
            artistName = track.artistName,
            trackTimeMillis = track.trackTimeMillis,
            artworkUrl100 = track.artworkUrl100,
            collectionName = track.collectionName,
            releaseDate = track.releaseDate,
            primaryGenreName = track.primaryGenreName,
            country = track.country,
            previewUrl = track.previewUrl,
            isFavorite = track.isFavorite,
        )
    }

    fun trackToDomain(trackForPlaylistEntity: TrackForPlaylistEntity): Track {
        return Track(
            trackId = trackForPlaylistEntity.id.toLong(),
            trackName = trackForPlaylistEntity.trackName,
            artistName = trackForPlaylistEntity.artistName,
            trackTimeMillis = trackForPlaylistEntity.trackTimeMillis,
            artworkUrl100 = trackForPlaylistEntity.artworkUrl100,
            collectionName = trackForPlaylistEntity.collectionName,
            releaseDate = trackForPlaylistEntity.releaseDate,
            primaryGenreName = trackForPlaylistEntity.primaryGenreName,
            country = trackForPlaylistEntity.country,
            previewUrl = trackForPlaylistEntity.previewUrl,
            isFavorite = trackForPlaylistEntity.isFavorite,
        )
    }

    fun fromEntityList(entities: List<TrackForPlaylistEntity>): List<Track> {
        return entities.map { trackToDomain(it) }
    }

    fun addRelationForTrack(trackId: Long, playlistId: Long): TracksPlaylistCrossRef {
        return TracksPlaylistCrossRef(
            playlistId = playlistId,
            trackId = trackId.toString(),
        )
    }

    @TypeConverter
    fun fromTrackIdsList(trackIds: List<String>): String {
        return trackIds.joinToString(",")
    }

    @TypeConverter
    fun toTrackIdsList(trackIdsString: String): List<String> {
        return trackIdsString.split(",")
    }
}
