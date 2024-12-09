package dev.gnesny.tunelist.setting.ui

import androidx.appcompat.app.AppCompatActivity

class SettingsRouter(private val view: AppCompatActivity) {
    fun goBack() { view.finish() }
}