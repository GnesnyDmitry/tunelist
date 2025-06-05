package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.db.TracksDataBase.TrackConverter
import dev.gnesny.tunelist.media.data.FavoriteTracksRepositoryImpl
import dev.gnesny.tunelist.media.domain.FavoriteTracksRepository
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractor
import dev.gnesny.tunelist.media.domain.interactor.FavoriteTracksInteractorIpml
import dev.gnesny.tunelist.media.presentation.FavoriteTracksViewModel
import dev.gnesny.tunelist.media.presentation.MediaViewModel
import dev.gnesny.tunelist.media.presentation.PlaylistsViewModel
import dev.gnesny.tunelist.media.ui.FavoriteTracksUiStateMapper
import dev.gnesny.tunelist.media.ui.PlaylistScreenUiStateMapper
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val mediaModule = module {

    factory<FavoriteTracksRepository> {
        FavoriteTracksRepositoryImpl(
            tracksDataBase = get(),
            trackConverter = TrackConverter()
        )
    }

    single<FavoriteTracksInteractor> {
        FavoriteTracksInteractorIpml(
            favoriteTracksRepository = get()
        )
    }

    viewModel { MediaViewModel() }

    viewModel {
        FavoriteTracksViewModel(
            interactor = get(),
            favoriteTracksUiStateMapper = FavoriteTracksUiStateMapper()
        )
    }

    viewModel {
        PlaylistsViewModel(
            playlistDbInteractor = get(),
            playlistScreenUiStateMapper = PlaylistScreenUiStateMapper()
        )
    }
}

