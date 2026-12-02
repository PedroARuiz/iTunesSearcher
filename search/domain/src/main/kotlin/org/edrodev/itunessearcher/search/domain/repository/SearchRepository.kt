package org.edrodev.itunessearcher.search.domain.repository

import org.edrodev.itunessearcher.track.domain.model.Track

interface SearchRepository {
    suspend fun search(term: String): List<Track>
}
