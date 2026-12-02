package org.edrodev.itunessearcher.search.data.cache

import org.edrodev.itunessearcher.track.domain.model.Track
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class SearchCache(
    private val clock: Clock,
) {
    private data class Entry(val tracks: List<Track>, val expiresAt: Instant)

    private val entries = ConcurrentHashMap<String, Entry>()

    fun get(key: String): List<Track>? {
        val entry = entries[key] ?: return null
        if (!clock.instant().isBefore(entry.expiresAt)) {
            entries.remove(key)
            return null
        }
        return entry.tracks
    }

    fun put(key: String, tracks: List<Track>) {
        entries[key] = Entry(tracks, clock.instant().plus(TTL))
    }

    private companion object {
        val TTL: Duration = Duration.ofMinutes(3)
    }
}
