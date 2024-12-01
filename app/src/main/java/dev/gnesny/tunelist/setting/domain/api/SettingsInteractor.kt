package dev.gnesny.tunelist.setting.domain.api

interface SettingsInteractor {
    fun getCurrentThemeState(): Boolean
    fun updateThemeState(isDarkTheme: Boolean)
    fun setThemeForApp()
}