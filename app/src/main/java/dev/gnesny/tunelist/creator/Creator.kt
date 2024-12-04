package dev.gnesny.tunelist.creator

import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import dev.gnesny.tunelist.App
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
import dev.gnesny.tunelist.setting.data.ThemeSwitcher
import dev.gnesny.tunelist.setting.data.ThemeSwitcherImpl
import dev.gnesny.tunelist.setting.domain.SettingsInteractorImpl
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository
import dev.gnesny.tunelist.setting.presentation.SettingsPresenter
import dev.gnesny.tunelist.setting.ui.SettingsRouter
import dev.gnesny.tunelist.setting.presentation.SettingsView

object Creator {

    private const val SHARED_PREFERENCE_THEME = "tracks_preferences"

    private val sharedPreferenceTheme = App.instance.getSharedPreferences(SHARED_PREFERENCE_THEME, MODE_PRIVATE)

    private val themeSwitcher = ThemeSwitcherImpl(sharedPreferenceTheme)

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

    private fun getThemeSwitcher(): ThemeSwitcher {
        return ThemeSwitcherImpl(sharedPreferenceTheme)
    }

    private fun getSettingsRepository(): SettingsRepository {
        return SettingsRepositoryImpl(getThemeSwitcher())
    }

    fun provideSettingsInteractor(): SettingsInteractor {
        return SettingsInteractorImpl(getSettingsRepository())
    }

    fun createSettingsPresenter(view: SettingsView, router: SettingsRouter): SettingsPresenter {
        return SettingsPresenter(
            view = view,
            router = router,
            interactor = provideSettingsInteractor()
        )
    }
}