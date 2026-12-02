package org.edrodev.itunessearcher.search.data.repository

import org.edrodev.itunessearcher.search.data.cache.SearchCache
import org.edrodev.itunessearcher.search.data.remote.SearchApi
import org.edrodev.itunessearcher.search.data.remote.mapper.toDomain
import org.edrodev.itunessearcher.search.domain.repository.SearchRepository
import org.edrodev.itunessearcher.track.domain.model.Track

class SearchRepositoryImpl(
    private val api: SearchApi,
    private val cache: SearchCache,
) : SearchRepository {

    override suspend fun search(term: String): List<Track> {
        val key = term.trim().lowercase()
        cache.get(key)?.let { return it }
        val tracks = api.search(key).results.map { it.toDomain() }
        cache.put(key, tracks)
        return tracks
    }
}
