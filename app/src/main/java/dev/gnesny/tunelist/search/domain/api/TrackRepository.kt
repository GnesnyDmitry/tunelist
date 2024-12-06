package dev.gnesny.tunelist.search.domain.api

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.domain.ResponseState

interface TrackRepository {
    fun searchTrack(expression: String): ResponseState
}