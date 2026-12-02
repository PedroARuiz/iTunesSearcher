package org.edrodev.itunessearcher.track.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LookupResponseDto(
    val resultCount: Int,
    val results: List<TrackDto>,
)
