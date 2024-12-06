package dev.gnesny.tunelist.setting.data

interface ThemeSwitcher {
    fun getTheme(): Boolean
    fun setTheme(isDarkTheme: Boolean)
}