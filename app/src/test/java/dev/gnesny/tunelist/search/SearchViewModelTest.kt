package dev.gnesny.tunelist.search

import dev.gnesny.tunelist.search.domain.api.TrackInteractor
import dev.gnesny.tunelist.search.presentation.SearchViewModel
import dev.gnesny.tunelist.search.ui.SearchScreenUiStateMapper
import dev.gnesny.tunelist.search.ui.model.SearchViewState
import dev.gnesny.tunelist.testing.MainDispatcherRule
import dev.gnesny.tunelist.testing.track
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val history = listOf(track(1), track(2))
    private val interactor = mockk<TrackInteractor>(relaxed = true) {
        every { getTracksFromLocalStorage(any()) } returns history
    }

    // Created lazily: JUnit builds the test instance before the main-dispatcher rule runs.
    private val viewModel by lazy {
        SearchViewModel(interactor, SearchScreenUiStateMapper(), mainDispatcherRule.dispatcher)
    }

    @Test
    fun `focusing the field shows the history`() = runTest {
        val states = mutableListOf<SearchViewState>()
        backgroundScope.launch { viewModel.resultFlow.toList(states) }
        advanceUntilIdle()

        viewModel.showHistoryContent()
        advanceUntilIdle()

        assertEquals(SearchViewState.HistoryContent(history), states.last())
    }

    @Test
    fun `clearing the history wipes storage`() {
        viewModel.onClickedBtnClearHistory()

        verify { interactor.clearTrackLocalStorage(any()) }
    }
}
