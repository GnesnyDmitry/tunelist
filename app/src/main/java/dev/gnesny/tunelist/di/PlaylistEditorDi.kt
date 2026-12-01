package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val playlistEditorModule = module {
    viewModel { (playlistId: Long?) ->
        PlaylistEditorViewModel(
            playlistId = playlistId,
            interactor = get(),
        )
    }
}
