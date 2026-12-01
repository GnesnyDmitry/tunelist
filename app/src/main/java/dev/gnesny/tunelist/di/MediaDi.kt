package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.db.tracks.TrackConverter
import dev.gnesny.tunelist.media.data.FavoriteTracksRepositoryImpl
import dev.gnesny.tunelist.media.domain.FavoriteTracksRepository
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractor
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractorImpl
import dev.gnesny.tunelist.media.presentation.FavoriteTracksViewModel
import dev.gnesny.tunelist.media.presentation.PlaylistsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val mediaModule = module {

    factory<FavoriteTracksRepository> {
        FavoriteTracksRepositoryImpl(
            tracksDataBase = get(),
            trackConverter = TrackConverter(),
        )
    }

    single<FavoriteTracksInteractor> {
        FavoriteTracksInteractorImpl(
            favoriteTracksRepository = get(),
        )
    }

    viewModel { FavoriteTracksViewModel(interactor = get()) }

    viewModel { PlaylistsViewModel(playlistDbInteractor = get()) }
}
