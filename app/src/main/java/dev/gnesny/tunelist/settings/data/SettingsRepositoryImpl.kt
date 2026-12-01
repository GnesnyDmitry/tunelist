package dev.gnesny.tunelist.settings.data

import dev.gnesny.tunelist.settings.domain.api.SettingsRepository

class SettingsRepositoryImpl(
    private val themeSwitcher: ThemeSwitcher,
) : SettingsRepository {

    override fun isDarkThemeEnable(): Boolean {
        return themeSwitcher.getTheme()
    }

    override fun setDarkTheme(enable: Boolean) {
        themeSwitcher.setTheme(enable)
    }
}
