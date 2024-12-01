package dev.gnesny.tunelist

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import dev.gnesny.tunelist.search.data.TrackStorage
import dev.gnesny.tunelist.tools.SHARED_PREFERENCE_THEME
import dev.gnesny.tunelist.tools.THEME_KEY
import com.google.gson.Gson

class App : Application() {

    internal lateinit var trackStorage: TrackStorage
    internal val gson = Gson()

    override fun onCreate() {
        super.onCreate()

        instance = this
        trackStorage =
            TrackStorage(getSharedPreferences(TRACKS_PREFERENCES, MODE_PRIVATE), gson)

        val sharedPrefs = getSharedPreferences(SHARED_PREFERENCE_THEME, MODE_PRIVATE)

        switchTheme(sharedPrefs.getBoolean(THEME_KEY, false))
    }

    fun switchTheme(darkThemeEnabled: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (darkThemeEnabled) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        )
    }
    companion object {
        const val TRACKS_PREFERENCES = "tracks_preferences"
        lateinit var instance: App
    }
}