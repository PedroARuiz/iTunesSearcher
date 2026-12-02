package org.edrodev.itunessearcher.search.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.search.domain.repository.SearchRepository
import org.edrodev.itunessearcher.track.domain.model.Track
import org.junit.Test

class SearchTracksUseCaseTest {

    private val repository = mockk<SearchRepository>()
    private val useCase = SearchTracksUseCase(repository)

    private val tracks = listOf(
        Track(
            id = 1L,
            name = "Song",
            artistName = "Artist",
            collectionName = null,
            artworkUrl = null,
            genre = null,
            releaseDate = null,
            durationMillis = null,
            previewUrl = null,
        ),
    )

    @Test
    fun `returns the tracks from the repository`() = runTest {
        coEvery { repository.search("queen") } returns tracks

        val result = useCase("queen")

        assertThat(result).isEqualTo(tracks)
        coVerify(exactly = 1) { repository.search("queen") }
    }

    @Test
    fun `returns an empty list when the repository finds nothing`() = runTest {
        coEvery { repository.search("zzz") } returns emptyList()

        assertThat(useCase("zzz")).isEmpty()
    }
}
