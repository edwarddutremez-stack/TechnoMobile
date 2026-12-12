package com.gamevault.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/*
Questions qu'on peut poser à l'API RAWG
On décrit chaque questions avec des étiquettes (@GET / @QUERY / @PATH),
et Retrofit écrit lui même le code qui envoie la requête et reçoit la réponse.
 */

interface RawgApi {

    // Recherche des jeux : https://api.rawg.io/api/games?key=...&search=...&platform=...
    // Si search = null => tout les jeux, platforms = null => toutes les plateformes

    @GET("games")
    suspend fun searchGames(
        @Query("key") key: String,
        @Query("search") search: String?,
        @Query("platforms") platforms: Int?,
        // ordering = "-added" => les plus populaires (catalogue) , ordering = null => trie par pertinence (recherche)
        @Query("ordering") ordering: String?,
        @Query("search_precise") searchPrecise: Boolean,
        @Query("page_size") pageSize: Int
    ): RawgSearchResponse

    // Fiche détaillée d'un jeu : https://api.rawg.io/api/games/{id}?key=...
    // L'id remplit le trou {id} de l'adresse (@Path). Utilisée quand on clique sur un jeu du catalogue
    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Int,
        @Query("key") key: String
    ): RawgGameDetails
}