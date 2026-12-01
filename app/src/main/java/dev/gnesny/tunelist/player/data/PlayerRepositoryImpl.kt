package dev.gnesny.tunelist.player.data

import android.media.MediaPlayer
import dev.gnesny.tunelist.db.tracks.TrackConverter
import dev.gnesny.tunelist.db.tracks.TracksDataBase
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.domain.api.PlayerRepository
import dev.gnesny.tunelist.player.domain.model.MediaPlayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PlayerRepositoryImpl(
    private val mediaPlayer: MediaPlayer,
    private val tracksDataBase: TracksDataBase,
    private val trackConverter: TrackConverter,
) : PlayerRepository {

    override var state = MediaPlayerState.DEFAULT

    override suspend fun addToFavorites(track: Track) {
        val entity = trackConverter.trackToEntity(track).copy(isFavorite = true)
        tracksDataBase.trackDao().insertTrack(entity)
    }

    override suspend fun removeFromFavorites(track: Track) {
        tracksDataBase.trackDao().deleteTrackEntity(trackConverter.trackToEntity(track).copy(isFavorite = false))
    }

    override fun isFavorite(id: Long): Flow<Boolean> = flow {
        emit(tracksDataBase.trackDao().isFavorite(id))
    }

    override fun prepareMediaPlayer(url: String) {
        mediaPlayer.apply {
            reset()
            setDataSource(url)
            prepare()
            state = MediaPlayerState.PREPARED
        }
    }

    override fun startTrack() {
        state = MediaPlayerState.PLAYING
        mediaPlayer.start()
    }

    override fun getTime(): Int {
        return mediaPlayer.currentPosition
    }

    override fun getDuration(): Int {
        return mediaPlayer.duration
    }

    override fun seekTo(positionMs: Int) {
        mediaPlayer.seekTo(positionMs)
    }

    override fun setStopListener(action: () -> Unit) {
        mediaPlayer.setOnCompletionListener {
            state = MediaPlayerState.PREPARED
            action.invoke()
        }
    }

    override fun stopTrack() {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.pause()
            state = MediaPlayerState.PAUSED
        }
    }

    override fun stopMediaPlayer() {
        if (state == MediaPlayerState.PAUSED) {
            mediaPlayer.stop()
        }
        mediaPlayer.reset()
        state = MediaPlayerState.DEFAULT
    }
}
