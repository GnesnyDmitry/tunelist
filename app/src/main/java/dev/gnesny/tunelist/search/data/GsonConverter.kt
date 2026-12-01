package dev.gnesny.tunelist.search.data

import com.google.gson.Gson
import dev.gnesny.tunelist.domain.models.Track

class GsonConverter(private val gson: Gson) {

    fun dataToJson(data: MutableList<Track>): String = gson.toJson(data)

    fun dataFromJson(json: String): MutableList<Track> =
        gson.fromJson(json, object : com.google.gson.reflect.TypeToken<MutableList<Track>>() {}.type)
}
