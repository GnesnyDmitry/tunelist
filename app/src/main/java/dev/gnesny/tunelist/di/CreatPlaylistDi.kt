package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.createplaylist.presentation.CreatePlaylistViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val createPlaylistModule = module {

    viewModel {
        CreatePlaylistViewModel(
            interactor = get(),
        )
    }
}
