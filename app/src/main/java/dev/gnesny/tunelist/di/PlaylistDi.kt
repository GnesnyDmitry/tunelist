package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.playlist.presentation.PlaylistViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val playlistModule = module {
    viewModel { (id: Long) ->
        PlaylistViewModel(
            playlistId = id,
            playlistDbInteractor = get(),
        )
    }
}
