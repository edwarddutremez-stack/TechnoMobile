package com.gamevault.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/*
- Retrofit client : the tool that sends RawgApi's request to the RAWG server.
- It is an object : only one instance exists, shared by the wole
 */
object RawgClient {

    // RAWG server address. Retrofit appends the path given in @GET ("games", "games/{id}").
    // The trailing "/" is required to build a valid final URL.
    private const val BASE_URL = "https://api.rawg.io/api/"

    // The object used to send requests: RawgClient.api.searchGames(...)
    // lazy: created only once, the first time it is used.
    val api: RawgApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApi::class.java)
    }
}