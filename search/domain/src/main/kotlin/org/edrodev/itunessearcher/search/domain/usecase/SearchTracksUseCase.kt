package org.edrodev.itunessearcher.search.domain.usecase

import org.edrodev.itunessearcher.search.domain.repository.SearchRepository
import org.edrodev.itunessearcher.track.domain.model.Track

class SearchTracksUseCase(
    private val repository: SearchRepository,
) {
    suspend operator fun invoke(term: String): List<Track> = repository.search(term)
}
