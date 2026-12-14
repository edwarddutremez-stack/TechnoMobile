package com.gamevault.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RawgApi {

    @GET("games")
    suspend fun searchGames(
        @Query("key") key: String,
        @Query("search") search: String?,
        @Query("platforms") platforms: Int?,
        @Query("ordering") ordering: String?,
        @Query("search_precise") searchPrecise: Boolean,
        @Query("page_size") pageSize: Int
    ): RawgSearchResponse

    // Request games within a release date range.
    @GET("games")
    suspend fun getUpcomingGames(
        @Query("key") key: String,
        @Query("dates") dates: String,
        @Query("ordering") ordering: String = "released",
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 40
    ): RawgSearchResponse

    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Int,
        @Query("key") key: String
    ): RawgGameDetails
}