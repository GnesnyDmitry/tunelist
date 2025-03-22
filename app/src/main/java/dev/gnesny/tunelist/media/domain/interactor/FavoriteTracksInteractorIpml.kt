package dev.gnesny.tunelist.media.domain.interactor

import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.media.domain.FavoriteTracksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FavoriteTracksInteractorIpml(
    private val favoriteTracksRepository: FavoriteTracksRepository
) : FavoriteTracksInteractor {

    override val trackFlow = favoriteTracksRepository.trackFlow
}