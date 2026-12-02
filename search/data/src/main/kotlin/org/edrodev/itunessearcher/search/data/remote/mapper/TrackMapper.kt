package org.edrodev.itunessearcher.search.data.remote.mapper

import org.edrodev.itunessearcher.search.data.remote.dto.TrackDto
import org.edrodev.itunessearcher.track.domain.model.Track

fun TrackDto.toDomain(): Track = Track(
    id = trackId,
    name = trackName,
    artistName = artistName,
    collectionName = collectionName,
    artworkUrl = artworkUrl100,
    genre = primaryGenreName,
    releaseDate = releaseDate,
    durationMillis = trackTimeMillis,
    previewUrl = previewUrl,
)
