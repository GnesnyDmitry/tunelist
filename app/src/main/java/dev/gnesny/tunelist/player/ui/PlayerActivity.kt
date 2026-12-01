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
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import dev.gnesny.tunelist.MediaService
import dev.gnesny.tunelist.MediaServiceController
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.adapters.PlaylistsBottomSheetAdapter
import dev.gnesny.tunelist.createplaylist.ui.CreatePlaylistFragment
import dev.gnesny.tunelist.databinding.ActivityAudioPlayerBinding
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.presentation.PlayerViewModel
import dev.gnesny.tunelist.player.ui.model.BottomSheetState
import dev.gnesny.tunelist.player.ui.model.PlayButtonState
import dev.gnesny.tunelist.player.ui.model.PlayerViewState
import dev.gnesny.tunelist.util.TRACK_KEY
import dev.gnesny.tunelist.util.getTimeFormat
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class PlayerActivity : AppCompatActivity() {

    private val binding by lazy { ActivityAudioPlayerBinding.inflate(layoutInflater) }
    private lateinit var btnPlay: PlaybackButtonView
    private val viewModel by viewModel<PlayerViewModel>()
    private val router = PlayerRouter(this)
    private val playlistAdapter by lazy { PlaylistsBottomSheetAdapter() }
    private val bottomSheetContainer by lazy { findViewById<ConstraintLayout>(R.id.bottom_sheet) }
    private val bottomSheetBehavior by lazy { BottomSheetBehavior.from(bottomSheetContainer) }
    private var serviceBound = false
    private var playerService: MediaServiceController? = null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MediaService.LocalBinder
            playerService = binder.getService()
            playerService.let { viewModel.bindService(it) }
            serviceBound = true

            getTrack().previewUrl?.let { viewModel.preparePlayer(it) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceBound = false
            playerService = null
        }
    }

    override fun onStop() {
        super.onStop()

        if (isFinishing) {
            viewModel.stopTrack()
            viewModel.hideNotification()
        } else {
            viewModel.showNotification(getTrack().artistName, getTrack().trackName)
            val serviceIntent = Intent(this, MediaService::class.java)
            ContextCompat.startForegroundService(this, serviceIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.hideNotification()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1,
                )
            }
        }

        val serviceIntent = Intent(this, MediaService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE)

        initBottomSheet()

        binding.toolbar.setNavigationOnClickListener { router.goBack() }

        btnPlay = binding.btnPlay

        val track = getTrack()

        playlistAdapter.action = { playlist -> viewModel.onClickedPlaylist(track, playlist) }

        track.let {
            viewModel.getFavoriteState(track.trackId)
            binding.apply {
                Glide.with(root)
                    .load(it.artworkUrl100.replaceAfterLast('/', "512x512bb.jpg"))
                    .placeholder(R.drawable.player_placeholder)
                    .transform(RoundedCorners(resources.getDimensionPixelSize(R.dimen.size_8dp)))
                    .into(trackPicture)

                trackName.text = it.trackName
                artistName.text = it.artistName
                currentTime.text = (it.trackTimeMillis.getTimeFormat())
                txtDurationRight.text = (it.trackTimeMillis.getTimeFormat())
                txtYearRight.text = it.releaseDate.substring(0, 4)
                txtAlbumRight.text = it.collectionName.takeIf { it.isNotEmpty() } ?: ""
                txtStyleRight.text = it.primaryGenreName
                txtCountryRight.text = it.country
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isFavorite.collect { isFavorite ->
                    binding.btnLike.setImageResource(
                        if (isFavorite) R.drawable.player_like else R.drawable.player_dislike,
                    )
                }
            }
        }

        binding.btnLike.setOnClickListener { viewModel.onClickBtnLike(track) }

        binding.btnAdd.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
            viewModel.onClickAddTrackInPlaylist()
        }

        btnPlay.addListener(viewModel::onClickedBtnPlay)

        binding.bottomSheet.newAlbum.setOnClickListener {
            hideBottomSheet()
            supportFragmentManager.beginTransaction()
                .replace(R.id.player_containerView, CreatePlaylistFragment.newInstance())
                .addToBackStack(null)
                .commit()
        }

        lifecycleScope.launch {
            viewModel.playerViewStateFlow.collect { state ->
                when (state) {
                    is PlayerViewState.PlayBtn -> {
                        when (state.state) {
                            PlayButtonState.PREPARED -> {
                                updateTrackTimer(0)
                                btnPlay.setPlayBtnState(false)
                            }

                            PlayButtonState.PLAY -> {
                                btnPlay.setPlayBtnState(true)
                            }

                            PlayButtonState.PAUSE -> {
                                btnPlay.setPlayBtnState(false)
                            }
                        }
                    }

                    is PlayerViewState.TrackTime -> {
                        updateTrackTimer(state.state)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.bottomSheetStateFlow.collect { state ->
                when (state) {
                    is BottomSheetState.Empty -> {
                        showPlaylists(emptyList())
                    }

                    is BottomSheetState.Playlists -> {
                        showPlaylists(state.playlists)
                    }

                    is BottomSheetState.TrackExistInPlaylist -> {
                        showSnackbar(getString(R.string.snack_track_already_added, state.playlistName))
                    }

                    is BottomSheetState.AddNewTrackInPlaylist -> {
                        showSnackbar(getString(R.string.snack_track_added, state.playlistName))
                        hideBottomSheet()
                    }
                }
            }
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar
            .make(this, binding.root, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.blue))
            .setTextColor(ContextCompat.getColor(this, R.color.white))
            .show()
    }

    private fun showPlaylists(playlists: List<Playlist>) {
        playlistAdapter.items = playlists
        binding.bottomSheet.recycler.adapter = playlistAdapter
        playlistAdapter.notifyDataSetChanged()
    }

    private fun hideBottomSheet() {
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
    }

    private fun initBottomSheet() {
        bottomSheetBehavior.apply {
            state = BottomSheetBehavior.STATE_HIDDEN
            bottomSheetBehavior.addBottomSheetCallback(object :
                BottomSheetBehavior.BottomSheetCallback() {
                override fun onSlide(bottomSheet: View, slideOffset: Float) { /* no-op */ }
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    when (newState) {
                        BottomSheetBehavior.STATE_HIDDEN -> {
                            binding.coordinator.setBackgroundColor(
                                ContextCompat.getColor(this@PlayerActivity, R.color.transparent),
                            )
                        }

                        else -> {
                            binding.coordinator.setBackgroundColor(
                                ContextCompat.getColor(this@PlayerActivity, R.color.background),
                            )
                        }
                    }
                }
            })
        }
    }

    private fun updateTrackTimer(time: Int) {
        binding.currentTime.text = time.getTimeFormat()
    }

    private fun getTrack(): Track {
        val track: Track? =
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(TRACK_KEY, Track::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(TRACK_KEY)
            }
        return requireNotNull(track)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }
    }

    companion object {
        fun start(context: Context, track: Track) {
            context.startActivity(
                Intent(context, PlayerActivity::class.java).putExtra(TRACK_KEY, track),
            )
        }
    }
}
