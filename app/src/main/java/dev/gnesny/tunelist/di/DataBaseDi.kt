package dev.gnesny.tunelist.di

import androidx.room.Room
import dev.gnesny.tunelist.db.playlists.PlaylistConverter
import dev.gnesny.tunelist.db.playlists.PlaylistDataBase
import dev.gnesny.tunelist.db.playlists.PlaylistRepositoryImpl
import dev.gnesny.tunelist.db.tracks.TracksDataBase
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractorImpl
import dev.gnesny.tunelist.domain.repository.PlaylistRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataBaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), TracksDataBase::class.java, "tracks_database.db")
            .build()
    }

    single {
        Room.databaseBuilder(androidContext(), PlaylistDataBase::class.java, "playlists_tracks_database.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    factory<PlaylistRepository> {
        PlaylistRepositoryImpl(
            playlistConverter = PlaylistConverter(),
            dataBase = get(),
        )
    }

    single<PlaylistDbInteractor> {
        PlaylistDbInteractorImpl(
            playlistRepository = get(),
        )
    }
}
