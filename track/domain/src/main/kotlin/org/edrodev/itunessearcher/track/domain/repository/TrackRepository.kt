package org.edrodev.itunessearcher.track.domain.repository

import org.edrodev.itunessearcher.track.domain.model.Track

interface TrackRepository {
    suspend fun getTrack(id: Long): Track?
}
