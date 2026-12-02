package org.edrodev.itunessearcher.search.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TrackDto(
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String? = null,
    val artworkUrl100: String? = null,
    val primaryGenreName: String? = null,
    val releaseDate: String? = null,
    val trackTimeMillis: Long? = null,
    val previewUrl: String? = null,
)
