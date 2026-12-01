package dev.gnesny.tunelist

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dev.gnesny.tunelist.player.domain.api.PlayerInteractor
import dev.gnesny.tunelist.player.domain.model.MediaPlayerState
import dev.gnesny.tunelist.player.domain.model.PlaybackState
import dev.gnesny.tunelist.util.PLAYBACK_TIMER_TICK_MS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.core.component.KoinComponent

class MediaService : Service(), MediaServiceController, KoinComponent {

    private val binder = LocalBinder()
    private val interactor: PlayerInteractor by inject()

    private val playerState = MutableStateFlow(PlaybackState())
    override val playbackState: StateFlow<PlaybackState> = playerState.asStateFlow()

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var timerJob: Job? = null

    private val notificationId = 1
    private val notificationChannelId = "audio_channel"

    inner class LocalBinder : Binder() {
        fun getService(): MediaService = this@MediaService
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun prepareMediaPlayer(uri: String) {
        playerState.value = PlaybackState()
        // MediaPlayer.prepare() blocks on the network, so keep it off the main thread.
        coroutineScope.launch {
            // A failed preview download leaves the player in the not-ready state; the play button stays disabled.
            runCatching { interactor.prepareMediaPlayer(uri) }.onSuccess {
                interactor.onTrackEnd {
                    timerJob?.cancel()
                    hideNotification()
                    playerState.update { it.copy(isPlaying = false, positionMs = 0) }
                }
                playerState.value = PlaybackState(isReady = true, durationMs = interactor.getDuration())
            }
        }
    }

    override fun play() {
        if (!playerState.value.isReady) return
        interactor.startTrack()
        playerState.update { it.copy(isPlaying = true) }
        trackTimer()
    }

    override fun pause() {
        interactor.stopTrack()
        timerJob?.cancel()
        playerState.update { it.copy(isPlaying = false, positionMs = interactor.getTime()) }
    }

    override fun stop() {
        interactor.stopMediaPlayer()
        timerJob?.cancel()
        playerState.value = PlaybackState()
        hideNotification()
    }

    override fun seekTo(positionMs: Int) {
        if (!playerState.value.isReady) return
        interactor.seekTo(positionMs)
        playerState.update { it.copy(positionMs = positionMs) }
    }

    private fun trackTimer() {
        timerJob?.cancel()
        timerJob = coroutineScope.launch {
            while (interactor.getState() == MediaPlayerState.PLAYING) {
                playerState.update { it.copy(positionMs = interactor.getTime()) }
                delay(PLAYBACK_TIMER_TICK_MS)
            }
        }
    }

    private fun buildNotification(title: String, artist: String): Notification {
        val notificationBuilder = NotificationCompat.Builder(this, notificationChannelId)
            .setContentTitle(title)
            .setContentText(artist)
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        return notificationBuilder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                notificationChannelId,
                "Audio Playback",
                NotificationManager.IMPORTANCE_LOW,
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun showNotification(title: String, artist: String) {
        val notification = buildNotification(title, artist)
        startForeground(notificationId, notification)
    }

    override fun hideNotification() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }
}
