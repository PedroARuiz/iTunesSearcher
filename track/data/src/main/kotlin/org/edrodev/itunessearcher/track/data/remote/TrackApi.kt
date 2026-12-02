package org.edrodev.itunessearcher.track.data.remote

import org.edrodev.itunessearcher.track.data.remote.dto.LookupResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface TrackApi {

    @GET("lookup")
    suspend fun lookup(
        @Query("id") id: Long,
        @Query("entity") entity: String = "song",
    ): LookupResponseDto
}
