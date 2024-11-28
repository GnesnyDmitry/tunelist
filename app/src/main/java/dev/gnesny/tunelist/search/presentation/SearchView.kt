package dev.gnesny.tunelist.search.presentation

import dev.gnesny.tunelist.domain.models.Track

interface SearchView {
    fun showPlaceholderNoConnection()
    fun showPlaceholderNothingFound()
    fun hideAllPlaceholders()
    fun hideHeaderAndFooter()
    fun showLoadingTrackList()
    fun setTrackList(bodyResponse: List<Track>)
    fun showTrackList()
}