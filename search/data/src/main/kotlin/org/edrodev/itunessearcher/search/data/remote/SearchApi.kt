package org.edrodev.itunessearcher.search.data.remote

import org.edrodev.itunessearcher.search.data.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface SearchApi {

    @GET("search")
    suspend fun search(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 50,
    ): SearchResponseDto
}
