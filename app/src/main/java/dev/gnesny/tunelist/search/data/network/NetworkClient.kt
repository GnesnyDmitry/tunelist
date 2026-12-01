package dev.gnesny.tunelist.search.data.network

import dev.gnesny.tunelist.search.data.dto.Response

interface NetworkClient {
    suspend fun doRequest(dto: Any): Response
}
