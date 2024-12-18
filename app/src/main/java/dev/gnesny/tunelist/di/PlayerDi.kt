package dev.gnesny.tunelist.di

import android.media.MediaPlayer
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
            interactor = get()
        )
    }

    single<PlayerInteractor> {
        PlayerInteractorImpl(
            medialPlayer = get()
        )
    }

    factory<PlayerRepository> {
        PlayerRepositoryImpl(
            mediaPlayer = get()
        )
    }

    factory { MediaPlayer() }
}
