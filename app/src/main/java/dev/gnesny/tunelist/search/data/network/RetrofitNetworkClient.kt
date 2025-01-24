package dev.gnesny.tunelist.search.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dev.gnesny.tunelist.App
import dev.gnesny.tunelist.search.data.dto.Response
import dev.gnesny.tunelist.search.data.dto.TrackSearchRequest
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitNetworkClient(
    private val imdbService: ITunesSearchApi,
    private val context: Context,
) : NetworkClient {

    override fun doRequest(dto: Any): Response {

        if (!isConnected()) return Response().apply { resultCode = -1 }

        if (dto is TrackSearchRequest) {
            println("qqq $imdbService $context")
            val resp = imdbService
                .search(dto.expression)
                .execute()

            val body = resp.body() ?: Response()

            return body.apply { resultCode = resp.code() }
        } else {
            return Response().apply { resultCode = 400 }
        }
    }

    private fun isConnected(): Boolean {
        val connectivityManager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)

        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> return true
            }
        }
        return false
    }
}

