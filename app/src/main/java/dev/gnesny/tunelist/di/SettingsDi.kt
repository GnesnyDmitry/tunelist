package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.settings.data.SettingsRepositoryImpl
import dev.gnesny.tunelist.settings.data.ThemeSwitcher
import dev.gnesny.tunelist.settings.data.ThemeSwitcherImpl
import dev.gnesny.tunelist.settings.domain.SettingsInteractorImpl
import dev.gnesny.tunelist.settings.domain.api.SettingsInteractor
import dev.gnesny.tunelist.settings.domain.api.SettingsRepository
import dev.gnesny.tunelist.settings.presentation.SettingsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val settingModule = module {

    viewModel<SettingsViewModel> {
        SettingsViewModel(
            interactor = get(),
        )
    }

    single<SettingsInteractor> {
        SettingsInteractorImpl(
            settingsRepository = get(),
        )
    }

    single<SettingsRepository> {
        SettingsRepositoryImpl(
            themeSwitcher = get(),
        )
    }

    factory<ThemeSwitcher> {
        ThemeSwitcherImpl(
            sharedPreferences = get(),
        )
    }
}
