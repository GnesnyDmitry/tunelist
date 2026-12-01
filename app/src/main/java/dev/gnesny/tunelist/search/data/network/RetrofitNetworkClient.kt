package dev.gnesny.tunelist.search.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.gson.JsonParseException
import dev.gnesny.tunelist.search.data.dto.Response
import dev.gnesny.tunelist.search.data.dto.TrackSearchRequest
import java.io.IOException

class RetrofitNetworkClient(
    private val imdbService: ITunesSearchApi,
    private val context: Context,
) : NetworkClient {

    override suspend fun doRequest(dto: Any): Response = when {
        !isConnected() -> Response().apply { resultCode = -1 }
        dto !is TrackSearchRequest -> Response().apply { resultCode = BAD_PAYLOAD_CODE }
        else -> search(dto.expression)
    }

    // Timeouts and malformed payloads surface as the error state instead of crashing the app.
    private suspend fun search(expression: String): Response = try {
        val response = imdbService.search(expression)
        response?.body()?.apply { resultCode = response.code() }
            ?: Response().apply { resultCode = response?.code() ?: BAD_PAYLOAD_CODE }
    } catch (e: IOException) {
        Log.w(TAG, "iTunes search failed", e)
        Response().apply { resultCode = NETWORK_FAILURE_CODE }
    } catch (e: JsonParseException) {
        Log.w(TAG, "Unexpected iTunes payload", e)
        Response().apply { resultCode = BAD_PAYLOAD_CODE }
    }

    private fun isConnected(): Boolean {
        val connectivityManager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE,
        ) as ConnectivityManager
        val capabilities =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)

        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> return true
            }
        }
        return false
    }

    private companion object {
        const val TAG = "RetrofitNetworkClient"
        const val NETWORK_FAILURE_CODE = 503
        const val BAD_PAYLOAD_CODE = 400
    }
}
