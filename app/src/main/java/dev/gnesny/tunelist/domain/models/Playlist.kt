package dev.gnesny.tunelist.domain.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Playlist(
    val id: Long = 0L,
    val uri: String = "",
    val name: String = "",
    val description: String = "",
    val artworkUrls: List<String> = emptyList(),
    val trackCount: Int = 0,
) : Parcelable
