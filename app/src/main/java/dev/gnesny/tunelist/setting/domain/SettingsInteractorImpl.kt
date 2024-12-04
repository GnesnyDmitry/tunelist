package dev.gnesny.tunelist.setting.domain

import androidx.appcompat.app.AppCompatDelegate
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository

class SettingsInteractorImpl (private val settingsRepository: SettingsRepository) : SettingsInteractor {
    override fun getCurrentThemeState(): Boolean {
        return settingsRepository.isDarkThemeEnable()
    }

    override fun updateThemeState(isDarkTheme: Boolean) {
        settingsRepository.setDarkTheme(isDarkTheme)
    }
}