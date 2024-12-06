package dev.gnesny.tunelist.setting.domain.api

interface SettingsRepository {
    fun isDarkThemeEnable(): Boolean
    fun setDarkTheme(enable: Boolean)
}