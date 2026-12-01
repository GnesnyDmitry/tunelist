package dev.gnesny.tunelist.db.playlists

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.gnesny.tunelist.db.playlisttracks.TrackForPlaylistEntity
import dev.gnesny.tunelist.db.playlisttracks.TracksPlaylistCrossRef

@Database(
    version = 3,
    entities = [PlaylistEntity::class, TrackForPlaylistEntity::class, TracksPlaylistCrossRef::class],
)
@TypeConverters(PlaylistConverter::class)
abstract class PlaylistDataBase : RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao
}
