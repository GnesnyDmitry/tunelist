package dev.gnesny.tunelist.search

import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.search.ui.SearchScreenUiStateMapper
import dev.gnesny.tunelist.search.ui.model.SearchViewState
import dev.gnesny.tunelist.testing.track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchScreenUiStateMapperTest {

    private val mapper = SearchScreenUiStateMapper()

    @Test
    fun `default state shows nothing`() {
        val state = mapper.map(SearchViewState.Default)

        assertFalse(state.isPlaceholderVisible)
        assertTrue(state.tracks.isEmpty())
    }

    @Test
    fun `error state shows the connection placeholder`() {
        val state = mapper.map(SearchViewState.Error)

        assertTrue(state.isPlaceholderVisible)
        assertEquals(R.string.placeholder_connection_problem, state.placeholderText)
    }

    @Test
    fun `empty result shows the nothing found placeholder`() {
        val state = mapper.map(SearchViewState.NoData(emptyList()))

        assertTrue(state.isPlaceholderVisible)
        assertEquals(R.string.text_for_placeholder_nothing_found, state.placeholderText)
    }

    @Test
    fun `history shows header and clear button`() {
        val tracks = listOf(track(1), track(2))

        val state = mapper.map(SearchViewState.HistoryContent(tracks))

        assertTrue(state.isHistoryHeaderVisible)
        assertTrue(state.isHistoryButtonClearVisible)
        assertEquals(tracks, state.tracks)
    }

    @Test
    fun `search content only lists tracks`() {
        val tracks = listOf(track(1))

        val state = mapper.map(SearchViewState.SearchContent(tracks))

        assertFalse(state.isHistoryHeaderVisible)
        assertEquals(tracks, state.tracks)
    }
}
