package dev.gnesny.tunelist.search.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState

interface TrackInteractor {
    fun searchTracks(expression: String, action: (ResponseState) -> Unit)
}