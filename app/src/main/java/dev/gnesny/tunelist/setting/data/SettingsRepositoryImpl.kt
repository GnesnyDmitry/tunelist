package dev.gnesny.tunelist.setting.data

import android.content.SharedPreferences
import android.content.res.Resources.Theme
import dev.gnesny.tunelist.App
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository
import dev.gnesny.tunelist.tools.THEME_KEY

class SettingsRepositoryImpl() : SettingsRepository {

    private val themeSwitcher = App.instance.themeSwitcher

    override fun isDarkThemeEnable(): Boolean {
        return themeSwitcher.getTheme()
    }

    override fun setDarkTheme(enable: Boolean) {
        themeSwitcher.setTheme(enable)
    }

}