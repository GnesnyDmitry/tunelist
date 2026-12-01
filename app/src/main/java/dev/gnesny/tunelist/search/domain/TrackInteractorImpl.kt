package dev.gnesny.tunelist.search.domain

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.domain.api.TrackRepository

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
        if (list.size > MAX_HISTORY_SIZE) list.removeAt(list.lastIndex)
        repository.saveTrackToLocalStorage(key, list)
        return list
    }
    private companion object {
        const val MAX_HISTORY_SIZE = 10
    }
}
