package dev.gnesny.tunelist.editplaylist.ui

import android.os.Bundle
import android.view.View
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.createplaylist.ui.CreatePlaylistFragment
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.editplaylist.presentation.EditPlaylistViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class EditPlaylistFragment : CreatePlaylistFragment() {

    override val viewModel by viewModel<EditPlaylistViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        drawScreen(playlist!!)
    }

    private fun drawScreen(playlist: Playlist) {
        with(binding) {
            name.setText(playlist.name)
            description.setText(playlist.description)
            createPlaylist.text = getString(R.string.save)
            toolbar.title = getString(R.string.edit)
        }

        Glide.with(this)
            .load(playlist.uri)
            .placeholder(R.drawable.placeholder_for_edit_frag)
            .transform(RoundedCorners(8))
            .into(binding.addImage)
    }
}
