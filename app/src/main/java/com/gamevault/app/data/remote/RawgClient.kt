package com.gamevault.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/*
- Client Retrofit : l'outil qui envoie les questions de RawgApi au serveur du RAWG.
- c'est un objet : il n'en existe qu'un exemplaire, partagé pour toute l'appli
 */
object RawgClient {

    // Adresse du serveur de RAWG. Retrofit y coll la page demandée dans @GET ("games", "games/{id}")
    // "/" obligatoire pour respecter la structure de l'url final
    private const val BASE_URL = "https://api.rawg.io/api/"

    // L'objet qu'on utilise pour poser les questions : rawgClient.api.searchGames(...)
    // lazy : fabriqué une seule fois, première fois qu'on l'utilise
    val api: RawgApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApi::class.java)
    }
}