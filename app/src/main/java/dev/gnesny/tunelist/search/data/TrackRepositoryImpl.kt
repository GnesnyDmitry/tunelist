package dev.gnesny.tunelist.search.data

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.data.dto.TrackSearchRequest
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.search.data.dto.TrackResponse
import dev.gnesny.tunelist.search.data.network.NetworkClient
import dev.gnesny.tunelist.search.domain.ResponseState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TrackRepositoryImpl(
    private val networkClient: NetworkClient,
    private val dtoTrackMapper: DtoTrackMapper,
    private val localTrackStorage: LocalTrackStorage,
) : TrackRepository {
    override fun searchTrack(expression: String): Flow<ResponseState> = flow {

        val response = networkClient.doRequest(TrackSearchRequest(expression))

        emit(when(response.resultCode) {
            in 200..300 -> dtoTrackMapper.map(response as TrackResponse)
            in 400..500-> ResponseState.Error
            in 500..600 -> ResponseState.NoConnect
            -1 -> ResponseState.NoConnect
            else -> ResponseState.NoData()
        })
    }

    override fun getTracksFromLocalStorage(key: String): MutableList<Track> {
        return localTrackStorage.readData(key)
    }

    override fun clearTrackLocalStorage(key: String) {
        localTrackStorage.clearSharedPreference(key)
    }

    override fun saveTrackToLocalStorage(key: String, list: MutableList<Track>) {
        localTrackStorage.writeData(key, list)
    }
}
