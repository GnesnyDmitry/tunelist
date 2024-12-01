package dev.gnesny.tunelist.creator

import android.content.SharedPreferences
import dev.gnesny.tunelist.player.domain.api.PlayerInteractor
import dev.gnesny.tunelist.player.domain.PlayerInteractorImpl
import dev.gnesny.tunelist.player.domain.api.PlayerRepository
import dev.gnesny.tunelist.player.presentation.PlayerPresenter
import dev.gnesny.tunelist.player.ui.PlayerRouter
import dev.gnesny.tunelist.player.presentation.PlayerView
import dev.gnesny.tunelist.player.data.PlayerRepositoryImpl
import dev.gnesny.tunelist.search.data.DtoTrackMapper
import dev.gnesny.tunelist.search.data.TrackRepositoryImpl
import dev.gnesny.tunelist.search.data.network.RetrofitNetworkClient
import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.search.domain.TrackInteractorImpl
import dev.gnesny.tunelist.search.presentation.SearchPresenter
import dev.gnesny.tunelist.search.ui.SearchRouter
import dev.gnesny.tunelist.search.presentation.SearchView
import dev.gnesny.tunelist.setting.data.SettingsRepositoryImpl
import dev.gnesny.tunelist.setting.domain.SettingsInteractorImpl
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository
import dev.gnesny.tunelist.setting.presentation.SettingsPresenter
import dev.gnesny.tunelist.setting.ui.SettingsRouter
import dev.gnesny.tunelist.setting.presentation.SettingsView

object Creator {

    private fun getTracksRepository(): TrackRepository {
        return TrackRepositoryImpl(RetrofitNetworkClient(), DtoTrackMapper())
    }

    private fun provideTracksInteractor(): TrackInteractor {
        return TrackInteractorImpl(getTracksRepository())
    }

    fun createSearchPresenter(searchView: SearchView, router: SearchRouter): SearchPresenter {
        return SearchPresenter(
            view = searchView,
            router = router,
            searchInteractor = provideTracksInteractor()
        )
    }

    private fun getPlayerRepository(): PlayerRepository {
        return PlayerRepositoryImpl()
    }

    private fun providePlayerInteractor(): PlayerInteractor {
        return PlayerInteractorImpl(getPlayerRepository())
    }

    fun createPlayerPresenter(view: PlayerView, router: PlayerRouter): PlayerPresenter {
        return PlayerPresenter(
            view = view,
            router = router,
            interactor = providePlayerInteractor()
        )
    }

    private fun getSettingsRepository(sharedPreferences: SharedPreferences): SettingsRepository {
        return SettingsRepositoryImpl(sharedPreferences)
    }

    private fun provideSettingsInteractor(sharedPreferences: SharedPreferences): SettingsInteractor {
        return SettingsInteractorImpl(getSettingsRepository(sharedPreferences))
    }

    fun createSettingsPresenter(view: SettingsView, router: SettingsRouter, sharedPreferences: SharedPreferences): SettingsPresenter {
        return SettingsPresenter(
            view = view,
            router = router,
            interactor = provideSettingsInteractor(sharedPreferences)
        )
    }
}