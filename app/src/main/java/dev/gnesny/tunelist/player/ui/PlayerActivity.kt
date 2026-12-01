package dev.gnesny.tunelist.player.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dev.gnesny.tunelist.MediaService
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.presentation.PlayerViewModel
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.util.TRACK_KEY
import org.koin.androidx.viewmodel.ext.android.viewModel

class PlayerActivity : AppCompatActivity() {

    private val viewModel by viewModel<PlayerViewModel>()
    private val track by lazy { readTrack() }
    private var serviceBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val controller = (service as MediaService.LocalBinder).getService()
            viewModel.bindService(controller)
            serviceBound = true
            track.previewUrl?.let(viewModel::preparePlayer)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestNotificationPermission()

        bindService(Intent(this, MediaService::class.java), serviceConnection, Context.BIND_AUTO_CREATE)

        viewModel.loadFavoriteState(track.trackId)

        setContent {
            TunelistTheme {
                PlayerRoute(track = track, viewModel = viewModel, onBack = ::finish)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.hideNotification()
    }

    override fun onStop() {
        super.onStop()
        if (isFinishing) {
            viewModel.pause()
            viewModel.hideNotification()
        } else if (viewModel.playbackState.value.isPlaying) {
            // Promote to a foreground service only while audio keeps playing in the background.
            ContextCompat.startForegroundService(this, Intent(this, MediaService::class.java))
            viewModel.showNotification(track.artistName, track.trackName)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    private fun readTrack(): Track {
        val track: Track? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(TRACK_KEY, Track::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(TRACK_KEY)
        }
        return requireNotNull(track)
    }

    companion object {
        fun start(context: Context, track: Track) {
            context.startActivity(Intent(context, PlayerActivity::class.java).putExtra(TRACK_KEY, track))
        }
    }
}
