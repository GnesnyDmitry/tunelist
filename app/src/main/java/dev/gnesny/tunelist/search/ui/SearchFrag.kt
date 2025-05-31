package dev.gnesny.tunelist.search.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.search.presentation.SearchViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFrag : Fragment() {

    private val viewModel by viewModel<SearchViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                TunelistTheme { SearchScreen(viewModel)  }
            }
        }
    }

    companion object {
        const val TRACK_KEY = "track"
    }

}