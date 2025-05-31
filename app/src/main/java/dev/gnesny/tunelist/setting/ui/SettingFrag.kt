package dev.gnesny.tunelist.setting.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.setting.presentation.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class SettingFrag : Fragment() {

    private val viewModel by viewModel<SettingsViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                TunelistTheme { SettingScreen(viewModel)  }
            }
        }
    }
}