package org.edrodev.itunessearcher.track.domain.model

data class Track(
    val id: Long,
    val name: String,
    val artistName: String,
    val collectionName: String?,
    val artworkUrl: String?,
    val genre: String?,
    val releaseDate: String?,
    val durationMillis: Long?,
    val previewUrl: String?,
)
