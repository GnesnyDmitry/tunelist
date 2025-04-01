package dev.gnesny.tunelist.media.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import dev.gnesny.tunelist.PlaylistsAdapter
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.databinding.FragmentPlaylistsBinding
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.media.presentation.PlaylistViewModel
import dev.gnesny.tunelist.media.ui.model.PlaylistViewState
import dev.gnesny.tunelist.playlist.ui.model.PlaylistFrag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class PlaylistsFragment : Fragment(R.layout.fragment_playlists) {

    private val viewModel by viewModel<PlaylistViewModel>()
    private lateinit var binding: FragmentPlaylistsBinding
    private val playlistsAdapter by lazy { PlaylistsAdapter() }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPlaylistsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.adapter = playlistsAdapter
//        binding.recyclerView.apply {
//            layoutManager = GridLayoutManager(requireContext(), 2)
//            adapter = playlistsAdapter
//        }

        playlistsAdapter.action = ::navigateToPlaylist

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main.immediate) {
            viewModel.uiStateFlow.collect { state ->
                when (state) {
                    is PlaylistViewState.Empty -> { showEmptyList() }
                    is PlaylistViewState.PlaylistSuccess -> { showPlaylists(state.state) }
                }
            }
        }

        binding.btnNewPlaylist.setOnClickListener {
            requireActivity().findNavController(R.id.container_view)
            .navigate(R.id.action_mediaFrag_to_albumFrag) }
    }

    private fun showPlaylists(list: List<Playlist>) {
        binding.recyclerView.isVisible = true
        binding.placeholderNothingFound.isVisible = false
        playlistsAdapter.items = list as MutableList<Playlist>
        playlistsAdapter.notifyDataSetChanged()

    }

    private fun showEmptyList() {
        binding.recyclerView.isVisible = false
        binding.placeholderNothingFound.isVisible = true
    }

    private fun navigateToPlaylist(item: Playlist) {
        findNavController().navigate(
            resId = R.id.action_mediaFrag_to_playlistFrag,
            args = bundleOf(PlaylistFrag.PLAYLIST_KEY to item.id)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        playlistsAdapter.action = null
    }

    companion object {

        @JvmStatic
        fun newInstance() = PlaylistsFragment()
    }
}