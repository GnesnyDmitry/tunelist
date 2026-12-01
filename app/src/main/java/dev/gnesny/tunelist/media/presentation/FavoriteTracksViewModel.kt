package dev.gnesny.tunelist.media.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FavoriteTracksViewModel(interactor: FavoriteTracksInteractor) : ViewModel() {

    val uiStateFlow: StateFlow<FavoriteTracksState> = interactor.trackFlow
        .map { tracks -> if (tracks.isEmpty()) FavoriteTracksState.Empty else FavoriteTracksState.Content(tracks) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), FavoriteTracksState.Loading)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
