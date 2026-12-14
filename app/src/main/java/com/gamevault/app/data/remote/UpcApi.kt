package com.gamevault.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface UpcApi {

    @GET("lookup")
    suspend fun searchTitle(
        @Query("upc") upc: String
    ): UpcSearchResponse
}