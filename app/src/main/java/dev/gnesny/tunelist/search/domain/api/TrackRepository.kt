package dev.gnesny.tunelist.search.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState
import kotlinx.coroutines.flow.Flow

interface TrackRepository {
    suspend fun searchTrack(expression: String): ResponseState
    fun getTracksFromLocalStorage(key: String): MutableList<Track>
    fun clearTrackLocalStorage(key: String)
    fun saveTrackToLocalStorage(key: String, list: MutableList<Track>)
}