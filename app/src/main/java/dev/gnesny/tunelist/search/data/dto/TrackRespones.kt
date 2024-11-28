package dev.gnesny.tunelist.search.data.dto

import dev.gnesny.tunelist.domain.models.Track

class TrackResponse (val results: List<TrackDto>): Response()