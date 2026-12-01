package dev.gnesny.tunelist.playlisteditor

import dev.gnesny.tunelist.domain.interactor.PlaylistDbInteractor
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorEvent
import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorViewModel
import dev.gnesny.tunelist.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val interactor = mockk<PlaylistDbInteractor>(relaxed = true)

    private fun viewModel(playlistId: Long? = null) =
        PlaylistEditorViewModel(playlistId, interactor, mainDispatcherRule.dispatcher)

    @Test
    fun `save is disabled until the name is filled`() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiStateFlow.value.canSave)

        viewModel.onNameChange("Focus")

        assertTrue(viewModel.uiStateFlow.value.canSave)
    }

    @Test
    fun `saving a new playlist creates it with trimmed fields`() = runTest {
        val viewModel = viewModel()
        viewModel.onNameChange("  Focus ")
        viewModel.onDescriptionChange("Deep work")

        viewModel.onClickSave()
        advanceUntilIdle()

        coVerify { interactor.createPlaylist(Playlist(name = "Focus", description = "Deep work")) }
        assertEquals(PlaylistEditorEvent.Saved("Focus"), viewModel.events.first())
    }

    @Test
    fun `editing loads the playlist and updates it on save`() = runTest {
        coEvery { interactor.getPlaylist(7) } returns Playlist(id = 7, name = "Old", description = "", uri = "cover")
        val viewModel = viewModel(playlistId = 7)
        advanceUntilIdle()
        assertEquals("Old", viewModel.uiStateFlow.value.name)

        viewModel.onNameChange("New")
        viewModel.onClickSave()
        advanceUntilIdle()

        coVerify { interactor.updatePlaylist(id = 7, uri = "cover", name = "New", description = "") }
    }

    @Test
    fun `leaving with unsaved input asks for confirmation`() = runTest {
        val viewModel = viewModel()
        viewModel.onNameChange("Draft")

        viewModel.onClickBack()

        assertTrue(viewModel.uiStateFlow.value.isDiscardDialogVisible)
    }

    @Test
    fun `leaving an untouched form closes right away`() = runTest {
        val viewModel = viewModel()

        viewModel.onClickBack()

        assertEquals(PlaylistEditorEvent.Closed, viewModel.events.first())
    }
}
