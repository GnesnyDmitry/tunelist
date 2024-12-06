package dev.gnesny.tunelist.search.data.network

import dev.gnesny.tunelist.search.data.dto.Response

interface NetworkClient {
    fun doRequest(dto: Any): Response
}