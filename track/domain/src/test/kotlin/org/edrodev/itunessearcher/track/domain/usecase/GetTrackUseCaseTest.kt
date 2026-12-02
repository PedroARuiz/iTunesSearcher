package org.edrodev.itunessearcher.track.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.track.domain.model.Track
import org.edrodev.itunessearcher.track.domain.repository.TrackRepository
import org.junit.Test

class GetTrackUseCaseTest {

    private val repository = mockk<TrackRepository>()
    private val useCase = GetTrackUseCase(repository)

    private val track = Track(
        id = 1L,
        name = "Song",
        artistName = "Artist",
        collectionName = null,
        artworkUrl = null,
        genre = null,
        releaseDate = null,
        durationMillis = null,
        previewUrl = null,
    )

    @Test
    fun `returns the track from the repository`() = runTest {
        coEvery { repository.getTrack(1L) } returns track

        val result = useCase(1L)

        assertThat(result).isEqualTo(track)
        coVerify(exactly = 1) { repository.getTrack(1L) }
    }

    @Test
    fun `returns null when the repository has no track`() = runTest {
        coEvery { repository.getTrack(1L) } returns null

        assertThat(useCase(1L)).isNull()
    }
}
