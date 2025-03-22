package dev.gnesny.tunelist.di

import androidx.room.Room
import dev.gnesny.tunelist.db.TracksDataBase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataBaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), TracksDataBase::class.java, "tracks_database.db")
            .build()
    }
}