package dev.gnesny.tunelist.settings.domain

import dev.gnesny.tunelist.settings.domain.api.SettingsInteractor
import dev.gnesny.tunelist.settings.domain.api.SettingsRepository

class SettingsInteractorImpl(private val settingsRepository: SettingsRepository) : SettingsInteractor {
    override fun getCurrentThemeState(): Boolean {
        return settingsRepository.isDarkThemeEnable()
    }

    override fun updateThemeState(isDarkTheme: Boolean) {
        settingsRepository.setDarkTheme(isDarkTheme)
    }
}
