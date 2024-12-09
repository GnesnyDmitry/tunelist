package dev.gnesny.tunelist

import android.app.Application
import dev.gnesny.tunelist.creator.Creator
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import com.google.gson.Gson


class App : Application() {

    internal val gson = Gson()
    internal lateinit var themeSwitcher: SettingsInteractor


    override fun onCreate() {
        super.onCreate()

        instance = this

        themeSwitcher = Creator.provideSettingsInteractor()
    }

    companion object {
        const val TRACKS_PREFERENCES = "tracks_preferences"
        lateinit var instance: App

    }
}