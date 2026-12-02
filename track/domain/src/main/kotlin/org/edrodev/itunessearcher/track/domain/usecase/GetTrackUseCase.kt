package org.edrodev.itunessearcher.track.domain.usecase

import org.edrodev.itunessearcher.track.domain.model.Track
import org.edrodev.itunessearcher.track.domain.repository.TrackRepository

class GetTrackUseCase(
    private val repository: TrackRepository,
) {
    suspend operator fun invoke(id: Long): Track? = repository.getTrack(id)
}
