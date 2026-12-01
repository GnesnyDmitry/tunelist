package dev.gnesny.tunelist.media.domain.interactor

import dev.gnesny.tunelist.media.domain.FavoriteTracksRepository

class FavoriteTracksInteractorImpl(
    private val favoriteTracksRepository: FavoriteTracksRepository,
) : FavoriteTracksInteractor {

    override val trackFlow = favoriteTracksRepository.trackFlow
}
