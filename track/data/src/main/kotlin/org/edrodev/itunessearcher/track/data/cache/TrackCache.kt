package org.edrodev.itunessearcher.track.data.cache

import org.edrodev.itunessearcher.track.domain.model.Track
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class TrackCache(
    private val clock: Clock,
) {
    private data class Entry(val track: Track, val expiresAt: Instant)

    private val entries = ConcurrentHashMap<Long, Entry>()

    fun get(id: Long): Track? {
        val entry = entries[id] ?: return null
        if (!clock.instant().isBefore(entry.expiresAt)) {
            entries.remove(id)
            return null
        }
        return entry.track
    }

    fun put(id: Long, track: Track) {
        entries[id] = Entry(track, clock.instant().plus(TTL))
    }

    private companion object {
        val TTL: Duration = Duration.ofMinutes(3)
    }
}
