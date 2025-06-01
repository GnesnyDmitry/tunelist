package dev.gnesny.tunelist.search.domain

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState.Content
import dev.gnesny.tunelist.search.domain.ResponseState.Error
import dev.gnesny.tunelist.search.domain.ResponseState.NoConnect
import dev.gnesny.tunelist.search.domain.ResponseState.NoData
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.search.ui.model.SearchViewState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import java.util.concurrent.Executors

class TrackInteractorImpl(private val repository: TrackRepository) : TrackInteractor {

    override suspend fun searchTracks(expression: String): ResponseState {
        return (repository.searchTrack(expression))
    }


    override fun getTracksFromLocalStorage(key: String): MutableList<Track> {
        return repository.getTracksFromLocalStorage(key)
    }

    override fun clearTrackLocalStorage(key: String) {
        repository.clearTrackLocalStorage(key)
    }

    override fun saveTrackToLocalStorage(key: String, list: MutableList<Track>, track: Track): MutableList<Track> {
        list.remove(track)
        list.add(0, track)
        if (list.size > maxSizeOfHistoryList) list.removeAt(9)
        repository.saveTrackToLocalStorage(key, list)
        return list
    }
    private companion object { const val maxSizeOfHistoryList = 10 }
}