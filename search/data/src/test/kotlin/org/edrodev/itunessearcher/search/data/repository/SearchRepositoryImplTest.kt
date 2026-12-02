package org.edrodev.itunessearcher.search.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.search.data.cache.SearchCache
import org.edrodev.itunessearcher.search.data.remote.SearchApi
import org.edrodev.itunessearcher.search.data.remote.dto.SearchResponseDto
import org.edrodev.itunessearcher.search.data.remote.dto.TrackDto
import org.edrodev.itunessearcher.search.data.remote.mapper.toDomain
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class SearchRepositoryImplTest {

    private val api = mockk<SearchApi>()
    private val clock = MutableClock(Instant.parse("2024-01-01T00:00:00Z"))
    private val cache = SearchCache(clock)
    private val repository = SearchRepositoryImpl(api, cache)

    private val dto = TrackDto(trackId = 1L, trackName = "Song", artistName = "Artist")
    private val response = SearchResponseDto(resultCount = 1, results = listOf(dto))

    @Test
    fun `returns cached results within TTL without hitting the network`() = runTest {
        coEvery { api.search("beatles", any(), any(), any()) } returns response

        val first = repository.search("beatles")
        val second = repository.search("beatles")

        assertThat(first).containsExactly(dto.toDomain())
        assertThat(second).isEqualTo(first)
        coVerify(exactly = 1) { api.search("beatles", any(), any(), any()) }
    }

    @Test
    fun `fetches from network again when the cache entry expired`() = runTest {
        coEvery { api.search("beatles", any(), any(), any()) } returns response

        repository.search("beatles")
        clock.now = clock.now.plus(Duration.ofMinutes(4))
        repository.search("beatles")

        coVerify(exactly = 2) { api.search("beatles", any(), any(), any()) }
    }

    @Test
    fun `normalizes the query so different casing shares the cache`() = runTest {
        coEvery { api.search("beatles", any(), any(), any()) } returns response

        repository.search("Beatles")
        repository.search("  beatles  ")

        coVerify(exactly = 1) { api.search("beatles", any(), any(), any()) }
    }
}

private class MutableClock(var now: Instant) : Clock() {
    override fun instant(): Instant = now
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId): Clock = this
}
