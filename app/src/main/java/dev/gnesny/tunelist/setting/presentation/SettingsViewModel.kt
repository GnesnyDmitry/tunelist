package dev.gnesny.tunelist.setting.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dev.gnesny.tunelist.setting.domain.api.SettingsInteractor
import dev.gnesny.tunelist.tools.SingleLiveEvent

class SettingsViewModel(private val interactor: SettingsInteractor) : ViewModel() {

    private val themeState = SingleLiveEvent<Boolean>()

    fun themeStateLiveData(): LiveData<Boolean> = themeState

    init {
        themeState.value = interactor.getCurrentThemeState()
    }

    fun changeTheme(theme: Boolean) {
        if (theme == themeState.value) return
        interactor.updateThemeState(theme)
        themeState.postValue(theme)
    }
}