package dev.gnesny.tunelist.settings.domain.api

interface SettingsRepository {
    fun isDarkThemeEnable(): Boolean
    fun setDarkTheme(enable: Boolean)
}
