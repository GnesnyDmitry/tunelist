package dev.gnesny.tunelist.testing

import dev.gnesny.tunelist.domain.models.Track

fun track(id: Int, name: String = "Track $id") = Track(
    trackId = id.toLong(),
    trackName = name,
    artistName = "Artist",
    trackTimeMillis = 180_000,
    artworkUrl100 = "https://example.org/art/100x100bb.jpg",
    collectionName = "Album",
    releaseDate = "2020-01-01T00:00:00Z",
    primaryGenreName = "Rock",
    country = "USA",
    previewUrl = "https://example.org/preview.m4a",
)
