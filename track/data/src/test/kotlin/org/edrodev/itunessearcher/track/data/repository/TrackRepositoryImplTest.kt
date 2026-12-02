package org.edrodev.itunessearcher.track.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.edrodev.itunessearcher.track.data.cache.TrackCache
import org.edrodev.itunessearcher.track.data.remote.TrackApi
import org.edrodev.itunessearcher.track.data.remote.dto.LookupResponseDto
import org.edrodev.itunessearcher.track.data.remote.dto.TrackDto
import org.edrodev.itunessearcher.track.data.remote.mapper.toDomain
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class TrackRepositoryImplTest {

    private val api = mockk<TrackApi>()
    private val clock = MutableClock(Instant.parse("2024-01-01T00:00:00Z"))
    private val cache = TrackCache(clock)
    private val repository = TrackRepositoryImpl(api, cache)

    private val dto = TrackDto(trackId = 1L, trackName = "Song", artistName = "Artist")
    private val response = LookupResponseDto(resultCount = 1, results = listOf(dto))

    @Test
    fun `returns cached track within TTL without hitting the network`() = runTest {
        coEvery { api.lookup(1L, any()) } returns response

        val first = repository.getTrack(1L)
        val second = repository.getTrack(1L)

        assertThat(first).isEqualTo(dto.toDomain())
        assertThat(second).isEqualTo(first)
        coVerify(exactly = 1) { api.lookup(1L, any()) }
    }

    @Test
    fun `fetches from network again when the cache entry expired`() = runTest {
        coEvery { api.lookup(1L, any()) } returns response

        repository.getTrack(1L)
        clock.now = clock.now.plus(Duration.ofMinutes(4))
        repository.getTrack(1L)

        coVerify(exactly = 2) { api.lookup(1L, any()) }
    }

    @Test
    fun `returns null when the lookup has no results`() = runTest {
        coEvery { api.lookup(1L, any()) } returns LookupResponseDto(resultCount = 0, results = emptyList())

        val result = repository.getTrack(1L)

        assertThat(result).isNull()
    }
}

private class MutableClock(var now: Instant) : Clock() {
    override fun instant(): Instant = now
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId): Clock = this
}
