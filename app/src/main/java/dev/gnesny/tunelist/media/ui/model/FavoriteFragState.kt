package dev.gnesny.tunelist.media.ui.model

import dev.gnesny.tunelist.domain.models.Track

sealed interface FavoriteFragState {
    data object Empty : FavoriteFragState
    data class Success(val list: List<Track>) : FavoriteFragState
}
