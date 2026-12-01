package dev.gnesny.tunelist.settings.data

interface ThemeSwitcher {
    fun getTheme(): Boolean
    fun setTheme(isDarkTheme: Boolean)
}
