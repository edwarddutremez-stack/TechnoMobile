package com.gamevault.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UpcClient {

    private const val BASE_URL = "https://api.upcitemdb.com/prod/trial/"

    val api : UpcApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UpcApi::class.java)
    }
}