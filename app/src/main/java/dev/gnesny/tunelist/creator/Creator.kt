package dev.gnesny.tunelist.creator

import android.content.Context.MODE_PRIVATE
import dev.gnesny.tunelist.App
import dev.gnesny.tunelist.player.domain.api.PlayerInteractor
import dev.gnesny.tunelist.player.domain.PlayerInteractorImpl
import dev.gnesny.tunelist.player.domain.api.PlayerRepository
import dev.gnesny.tunelist.player.data.PlayerRepositoryImpl
import dev.gnesny.tunelist.search.data.DtoTrackMapper
import dev.gnesny.tunelist.search.data.GsonConverter
import dev.gnesny.tunelist.search.data.LocalTrackStorage
import dev.gnesny.tunelist.search.data.TrackRepositoryImpl
import dev.gnesny.tunelist.search.data.network.RetrofitNetworkClient
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.search.domain.TrackInteractorImpl
import dev.gnesny.tunelist.setting.data.SettingsRepositoryImpl
import dev.gnesny.tunelist.setting.data.ThemeSwitcher
import dev.gnesny.tunelist.setting.data.ThemeSwitcherImpl
import dev.gnesny.tunelist.setting.domain.SettingsInteractorImpl
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository

//object Creator {
//
//
//
//    private val sharedPreference = App.instance.getSharedPreferences(APP_PREFERENCES, MODE_PRIVATE)
//
//    private fun getGsonConverter(): GsonConverter {
//        return GsonConverter(App.instance.gson)
//    }
//
//    private fun getLocalTrackStorage(): LocalTrackStorage {
//        return LocalTrackStorage(getGsonConverter(), sharedPreference)
//    }
//
//    private fun getTracksRepository(): TrackRepository {
//        return TrackRepositoryImpl(RetrofitNetworkClient(), DtoTrackMapper(), getLocalTrackStorage())
//    }
//
//    fun provideTracksInteractor(): TrackInteractor {
//        return TrackInteractorImpl(getTracksRepository())
//    }
//
//    private fun getPlayerRepository(): PlayerRepository {
//        return PlayerRepositoryImpl()
//    }
//
//    fun providePlayerInteractor(): PlayerInteractor {
//        return PlayerInteractorImpl(getPlayerRepository())
//    }
//
//    private fun getThemeSwitcher(): ThemeSwitcher {
//        return ThemeSwitcherImpl(sharedPreference)
//    }
//
//    private fun getSettingsRepository(): SettingsRepository {
//        return SettingsRepositoryImpl(getThemeSwitcher())
//    }
//
//    fun provideSettingsInteractor(): SettingsInteractor {
//        return SettingsInteractorImpl(getSettingsRepository())
//    }
//
//}