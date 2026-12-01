package dev.gnesny.tunelist.search.data.network

import dev.gnesny.tunelist.search.data.dto.TrackResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ITunesSearchApi {
    @GET("/search?entity=song")
    suspend fun search(@Query("term") text: String): Response<TrackResponse>?
}
