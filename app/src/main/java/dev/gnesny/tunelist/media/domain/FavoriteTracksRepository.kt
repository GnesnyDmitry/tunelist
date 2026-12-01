package dev.gnesny.tunelist.media.domain

import dev.gnesny.tunelist.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface FavoriteTracksRepository {
    val trackFlow: Flow<List<Track>>
}
