package dev.gnesny.tunelist.media.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractor
import dev.gnesny.tunelist.media.ui.FavoriteTracksUiStateMapper
import dev.gnesny.tunelist.media.ui.model.FavoriteFragState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoriteTracksViewModel(
    private val interactor: FavoriteTracksInteractor,
    val favoriteTracksUiStateMapper: FavoriteTracksUiStateMapper,
) : ViewModel() {

    private val uiState = MutableStateFlow<FavoriteFragState>(FavoriteFragState.Empty)
    val uiStateFlow: StateFlow<FavoriteFragState> = uiState

    init {
        observeTracks()
    }

    private fun observeTracks() {
        viewModelScope.launch {
            interactor.trackFlow.collect { trackList ->
                if (trackList.isEmpty()) {
                    uiState.value = FavoriteFragState.Empty
                } else {
                    uiState.value = FavoriteFragState.Success(list = trackList)
                }
            }
        }
    }
}
