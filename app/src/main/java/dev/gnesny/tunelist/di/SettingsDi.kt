package dev.gnesny.tunelist.di

import dev.gnesny.tunelist.setting.data.SettingsRepositoryImpl
import dev.gnesny.tunelist.setting.data.ThemeSwitcher
import dev.gnesny.tunelist.setting.data.ThemeSwitcherImpl
import dev.gnesny.tunelist.setting.domain.SettingsInteractorImpl
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository
import dev.gnesny.tunelist.setting.presentation.SettingsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val settingModule = module {

    viewModel<SettingsViewModel> {
        SettingsViewModel(
            interactor = get()
        )
    }

    single<SettingsInteractor> {
        SettingsInteractorImpl(
            settingsRepository = get()
        )
    }

    single<SettingsRepository> {
        SettingsRepositoryImpl(
            themeSwitcher = get()
        )
    }

    factory<ThemeSwitcher> {
        ThemeSwitcherImpl(
            sharedPreferences = get()
        )
    }
}