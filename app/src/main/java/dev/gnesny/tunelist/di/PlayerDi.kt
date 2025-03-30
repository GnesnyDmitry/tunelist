package dev.gnesny.tunelist.di

import android.media.MediaPlayer
import dev.gnesny.tunelist.db.TracksDataBase.TrackConverter
import dev.gnesny.tunelist.player.data.PlayerRepositoryImpl
import dev.gnesny.tunelist.player.domain.PlayerInteractorImpl
import dev.gnesny.tunelist.player.domain.api.PlayerInteractor
import dev.gnesny.tunelist.player.domain.api.PlayerRepository
import dev.gnesny.tunelist.player.presentation.PlayerViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val playerModule = module {

    viewModel<PlayerViewModel> {
        PlayerViewModel(
            playerInteractor = get(),
            playlistDbInteractor = get()
        )
    }

    single<PlayerInteractor> {
        PlayerInteractorImpl(
            playerRepository = get(),
        )
    }

    factory<PlayerRepository> {
        PlayerRepositoryImpl(
            mediaPlayer = get(),
            tracksDataBase = get(),
            trackConverter = TrackConverter()
        )
    }

    factory { MediaPlayer() }
}
