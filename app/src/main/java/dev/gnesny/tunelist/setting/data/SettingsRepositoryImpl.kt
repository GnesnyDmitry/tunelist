package dev.gnesny.tunelist.setting.data

import android.content.SharedPreferences
import dev.gnesny.tunelist.setting.domain.api.SettingsRepository
import dev.gnesny.tunelist.tools.THEME_KEY

class SettingsRepositoryImpl(private val sharedPreferences: SharedPreferences) : SettingsRepository {

    override fun isDarkThemeEnable(): Boolean {
        return sharedPreferences.getBoolean(THEME_KEY, false)
    }

    override fun setDarkTheme(enable: Boolean) {
        sharedPreferences.edit().putBoolean(THEME_KEY, enable).apply()
    }

}