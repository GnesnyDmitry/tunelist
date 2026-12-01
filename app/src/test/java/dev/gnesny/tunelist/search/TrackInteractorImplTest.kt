package dev.gnesny.tunelist.search

import dev.gnesny.tunelist.search.domain.ResponseState
import dev.gnesny.tunelist.search.domain.TrackInteractorImpl
import dev.gnesny.tunelist.search.domain.api.TrackRepository
import dev.gnesny.tunelist.testing.track
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackInteractorImplTest {

    private val repository = mockk<TrackRepository>(relaxed = true)
    private val interactor = TrackInteractorImpl(repository)

    @Test
    fun `search delegates to repository`() = runTest {
        val expected = ResponseState.Content(listOf(track(1)))
        coEvery { repository.searchTrack("query") } returns expected

        assertEquals(expected, interactor.searchTracks("query"))
    }

    @Test
    fun `saving a track puts it first and removes the duplicate`() {
        val history = mutableListOf(track(1), track(2), track(3))

        val result = interactor.saveTrackToLocalStorage("key", history, track(3))

        assertEquals(listOf(3L, 1L, 2L), result.map { it.trackId })
        verify { repository.saveTrackToLocalStorage("key", result) }
    }

    @Test
    fun `history keeps only the ten most recent tracks`() {
        val history = (1..10).map { track(it) }.toMutableList()

        val result = interactor.saveTrackToLocalStorage("key", history, track(11))

        assertEquals(10, result.size)
        assertEquals(11, result.first().trackId)
        assertEquals(9, result.last().trackId)
    }
}
