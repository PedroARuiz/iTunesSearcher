package org.edrodev.itunessearcher.search.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val resultCount: Int,
    val results: List<TrackDto>,
)
