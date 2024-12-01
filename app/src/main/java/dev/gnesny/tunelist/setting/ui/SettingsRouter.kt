package dev.gnesny.tunelist.setting.ui

import androidx.appcompat.app.AppCompatActivity
import dev.gnesny.tunelist.setting.presentation.SettingsView

class SettingsRouter(private val view: AppCompatActivity) {
    fun goBack() { view.finish() }
}