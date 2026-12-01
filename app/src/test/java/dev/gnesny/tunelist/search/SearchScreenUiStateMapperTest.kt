package dev.gnesny.tunelist.search

import dev.gnesny.tunelist.search.ui.SearchPlaceholder
import dev.gnesny.tunelist.search.ui.SearchScreenUiStateMapper
import dev.gnesny.tunelist.search.ui.model.SearchViewState
import dev.gnesny.tunelist.testing.track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchScreenUiStateMapperTest {

    private val mapper = SearchScreenUiStateMapper()

    @Test
    fun `default state shows nothing`() {
        val state = mapper.map(SearchViewState.Default)

        assertTrue(state.isIdle)
        assertNull(state.placeholder)
        assertTrue(state.tracks.isEmpty())
    }

    @Test
    fun `error state shows the connection placeholder`() {
        val state = mapper.map(SearchViewState.Error)

        assertEquals(SearchPlaceholder.NO_CONNECTION, state.placeholder)
    }

    @Test
    fun `empty result shows the nothing found placeholder`() {
        val state = mapper.map(SearchViewState.NoData(emptyList()))

        assertEquals(SearchPlaceholder.NOTHING_FOUND, state.placeholder)
    }

    @Test
    fun `history shows header and clear button`() {
        val tracks = listOf(track(1), track(2))

        val state = mapper.map(SearchViewState.HistoryContent(tracks))

        assertTrue(state.isHistory)
        assertEquals(tracks, state.tracks)
    }

    @Test
    fun `empty history falls back to the idle prompt`() {
        val state = mapper.map(SearchViewState.HistoryContent(emptyList()))

        assertTrue(state.isIdle)
        assertFalse(state.isHistory)
    }

    @Test
    fun `loading shows the shimmer`() {
        assertTrue(mapper.map(SearchViewState.Loading).isLoading)
    }

    @Test
    fun `search content only lists tracks`() {
        val tracks = listOf(track(1))

        val state = mapper.map(SearchViewState.SearchContent(tracks))

        assertFalse(state.isHistory)
        assertEquals(tracks, state.tracks)
    }
}
