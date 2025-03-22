package dev.gnesny.tunelist.media.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import dev.gnesny.tunelist.TrackAdapter
import dev.gnesny.tunelist.databinding.FragmentFavoriteTracksBinding
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.media.presentation.FavoriteTracksViewModel
import dev.gnesny.tunelist.search.ui.SearchRouter
import dev.gnesny.tunelist.tools.Debouncer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoriteTracksFragment : Fragment() {

    private val viewModel by viewModel<FavoriteTracksViewModel>()
    private lateinit var binding: FragmentFavoriteTracksBinding
    private val debouncer by lazy { Debouncer(viewLifecycleOwner.lifecycleScope) }
    private val trackAdapter by lazy { TrackAdapter(debouncer) }
    private val router by lazy { SearchRouter(this) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFavoriteTracksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        trackAdapter.action = null
        println("qqq destroy FavoriteFrag")

    }

    override fun onPause() {
        super.onPause()
        println("qqq pause FavoriteFrag")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        println("qqq create FavoriteFrag")
    }

    @SuppressLint("UnsafeRepeatOnLifecycleDetector")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        trackAdapter.action = ::openPlayerActivity

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = trackAdapter
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.trackFlow.collectLatest { list ->
                    if (list.isEmpty()) {
                        showEmptyList()
                    } else {
                        showFavoriteTracks(list)
                    }
                }
            }
        }

    }

    private fun openPlayerActivity(track: Track) {
        router.openPlayerActivity(track)
        println("qqq openplayer")
    }
    private fun showEmptyList() {
        binding.recyclerView.isVisible = false
        binding.placeholderNothingFound.isVisible = true
    }

    private fun showFavoriteTracks(list: List<Track>) {
        binding.placeholderNothingFound.isVisible = false
        binding.recyclerView.isVisible = true
        trackAdapter.trackList.clear()
        trackAdapter.trackList.addAll(list)
        trackAdapter.notifyDataSetChanged()
    }
    companion object {
        fun newInstance() = FavoriteTracksFragment()
    }
}