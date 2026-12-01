package dev.gnesny.tunelist.createplaylist.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.snackbar.Snackbar
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.createplaylist.presentation.CreatePlaylistViewModel
import dev.gnesny.tunelist.createplaylist.ui.model.CreatePlaylistViewState
import dev.gnesny.tunelist.databinding.FragmentCreatePlaylistBinding
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.main.MainActivity
import dev.gnesny.tunelist.util.TRACK_KEY
import dev.gnesny.tunelist.util.getParcelableFromBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

open class CreatePlaylistFragment : Fragment(R.layout.fragment_create_playlist) {

    protected lateinit var binding: FragmentCreatePlaylistBinding
    protected open val viewModel by viewModel<CreatePlaylistViewModel>()
    protected val playlist by lazy { arguments?.getParcelableFromBundle(TRACK_KEY, Playlist::class.java) }
    private var dialogGoBack: AlertDialog? = null

    val pickMediaForPlaylist =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                Glide.with(this)
                    .load(it)
                    .transform(RoundedCorners(8))
                    .into(binding.addImage)
                viewModel.doOnPhotoChange(uri.toString())
            }
        }

    private val onBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            viewModel.onGoBack()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentCreatePlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prepareDialogGoBack()

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            onBackPressedCallback,
        )

        binding.toolbar.setNavigationOnClickListener {
            viewModel.onGoBack()
        }

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
            viewModel.uiStateFlow.collect { state ->
                when (state) {
                    is CreatePlaylistViewState.SavePlaylist -> {
                        savePlaylist(state.name)
                    }
                    is CreatePlaylistViewState.Default -> { }
                    is CreatePlaylistViewState.GoBack -> {
                        goBack()
                    }
                    is CreatePlaylistViewState.ShowDialog -> {
                        dialogGoBack?.show()
                    }
                }
            }
        }

        binding.createPlaylist.setOnClickListener {
            viewModel.createPlaylist(playlist)
        }

        binding.addImage.setOnClickListener {
            pickMediaForPlaylist.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        }

        binding.name.doOnTextChanged { text, _, _, _ ->
            binding.createPlaylist.isEnabled = !text.isNullOrBlank()
            viewModel.doOnNameTextChange(text.toString())
        }

        binding.description.doOnTextChanged { text, _, _, _ ->
            viewModel.doOnDescriptionTextChange(text.toString())
        }
    }

    private fun savePlaylist(playlist: String) {
        Snackbar
            .make(requireContext(), binding.root, getString(R.string.playlist_created, playlist), Snackbar.LENGTH_SHORT)
            .setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.blue))
            .setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            .show()
        goBack()
    }

    private fun goBack() {
        if (requireActivity() is MainActivity) {
            findNavController().navigateUp()
        } else {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun prepareDialogGoBack() {
        dialogGoBack = AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_cancel_creation_title))
            .setMessage(getString(R.string.dialog_cancel_creation_message))
            .setNegativeButton(getString(R.string.dialog_no)) { _, _ -> viewModel.hideDialogGoBack() }
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ -> findNavController().navigateUp() }
            .create()
        dialogGoBack?.setCanceledOnTouchOutside(false)
        dialogGoBack?.setCancelable(false)
    }

    companion object {
        fun newInstance() = CreatePlaylistFragment()
    }
}
