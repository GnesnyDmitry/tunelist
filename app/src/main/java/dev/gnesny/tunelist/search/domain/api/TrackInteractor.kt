package dev.gnesny.tunelist.search.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState
import kotlinx.coroutines.flow.Flow

interface TrackInteractor {
    fun searchTracks(expression: String): Flow<ResponseState>
    fun getTracksFromLocalStorage(key: String): List<Track>
    fun clearTrackLocalStorage(key: String)
    fun saveTrackToLocalStorage(key: String, tracList: MutableList<Track>, track: Track): MutableList<Track>
}