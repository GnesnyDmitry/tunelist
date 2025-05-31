package dev.gnesny.tunelist.media.presentation

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractor
import dev.gnesny.tunelist.media.ui.FavoriteTracksUiStateMapper
import dev.gnesny.tunelist.media.ui.model.FavoriteFragState
import dev.gnesny.tunelist.player.ui.PlayerActivity
import dev.gnesny.tunelist.tools.TRACK_KEY
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoriteTracksViewModel(
    private val interactor: FavoriteTracksInteractor,
    val favoriteTracksUiStateMapper: FavoriteTracksUiStateMapper
) : ViewModel() {

    private val uiState = MutableStateFlow<FavoriteFragState>(FavoriteFragState.Empty)
    val uiStateFlow: StateFlow<FavoriteFragState> = uiState

    init {
        observeTracks()
    }

    private fun observeTracks() {
        viewModelScope.launch {
            interactor.trackFlow.collect { trackList ->
                if(trackList.isEmpty()) {
                    uiState.value = FavoriteFragState.Empty
                } else {
                    uiState.value = FavoriteFragState.Success(list = trackList)
                }
            }
        }
    }

    fun openPlayerActivity(context: Context, track: Track) {
        val intent = Intent(context, PlayerActivity::class.java)
        intent.putExtra(TRACK_KEY, track)
        context.startActivity(intent)
    }
}