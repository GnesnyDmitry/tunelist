package dev.gnesny.tunelist.media.domain.interactor

import dev.gnesny.tunelist.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface FavoriteTracksInteractor {
    val trackFlow: Flow<List<Track>>
}
