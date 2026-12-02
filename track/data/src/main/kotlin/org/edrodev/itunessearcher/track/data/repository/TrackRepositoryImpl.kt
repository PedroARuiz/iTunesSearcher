package org.edrodev.itunessearcher.track.data.repository

import org.edrodev.itunessearcher.track.data.cache.TrackCache
import org.edrodev.itunessearcher.track.data.remote.TrackApi
import org.edrodev.itunessearcher.track.data.remote.mapper.toDomain
import org.edrodev.itunessearcher.track.domain.model.Track
import org.edrodev.itunessearcher.track.domain.repository.TrackRepository

class TrackRepositoryImpl(
    private val api: TrackApi,
    private val cache: TrackCache,
) : TrackRepository {

    override suspend fun getTrack(id: Long): Track? {
        cache.get(id)?.let { return it }
        val track = api.lookup(id).results.firstOrNull()?.toDomain() ?: return null
        cache.put(id, track)
        return track
    }
}
