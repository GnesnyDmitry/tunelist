package dev.gnesny.tunelist

import android.app.Application
import dev.gnesny.tunelist.di.dataBaseModule
import dev.gnesny.tunelist.di.mediaModule
import dev.gnesny.tunelist.di.playerModule
import dev.gnesny.tunelist.di.playlistEditorModule
import dev.gnesny.tunelist.di.playlistModule
import dev.gnesny.tunelist.di.searchModule
import dev.gnesny.tunelist.di.settingModule
import dev.gnesny.tunelist.settings.data.ThemeSwitcherImpl
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {

    internal lateinit var themeSwitcher: ThemeSwitcherImpl

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(
                searchModule,
                playerModule,
                settingModule,
                mediaModule,
                dataBaseModule,
                playlistModule,
                playlistEditorModule,
            )
        }

        themeSwitcher = ThemeSwitcherImpl(getSharedPreferences("app_preference", MODE_PRIVATE))
    }
}
