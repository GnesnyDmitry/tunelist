package dev.gnesny.tunelist.setting.presentation

interface SettingsView {
    fun onThemeSwitchChanged(): Boolean
    fun setThemeSwitcher(isChecked: Boolean)
}