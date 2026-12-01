package dev.gnesny.tunelist.settings.domain.api

interface SettingsInteractor {
    fun getCurrentThemeState(): Boolean
    fun updateThemeState(isDarkTheme: Boolean)
}
