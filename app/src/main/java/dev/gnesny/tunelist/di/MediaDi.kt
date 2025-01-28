package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.media.presentation.FavoriteTracksViewModel
import dev.gnesny.tunelist.media.presentation.MediaViewModel
import dev.gnesny.tunelist.media.presentation.PlaylistViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val mediaModule = module {
    viewModel { MediaViewModel() }

    viewModel { FavoriteTracksViewModel() }

    viewModel { PlaylistViewModel() }
}

