package com.gamevault.app.data.remote

import com.gamevault.app.domain.model.Game

import com.gamevault.app.BuildConfig

/*
Repository : point d'accès unique aux jeux vidéos de RAWG.
Il pose les questions à l'API
puis convertit les réponses RAWG en Game,
pour que le reste de l'appli n'ait jamais à s'occuper de RAWG
 */

/*
Couleur utilisées quand un jeu n'a pas de jaquette (mêmes que les jeux de LocalData)
un jeu = une couleur
 */
private val palette = listOf(
    0xFF315C7A,
    0xFF7A312F,
    0xFF367A52,
    0xFF5A6070,
    0xFF6D2638,
    0xFF51377A
)

// Convertis un jeu de la recherche RAWG en Game
private fun RawgGame.toGame(): Game = Game(
    id = id,
    name = name,
    platform = platforms.orEmpty().joinToString(", ") {it.platform.name}.ifBlank {  "Inconnu"},
    genre = genres.orEmpty().joinToString(", ") { it.name }.ifBlank { "Inconnu" },
    releaseYear = released?.take(4)?.toIntOrNull() ?: 0,
    description = "",
    rating = rating,
    price = 0.0,
    color = palette[id % palette.size],
    publisher = "Editeur inconnu",
    imageUrl = backgroundImage
)

// Convertis la fiche détaillée RAWG en Game
private fun RawgGameDetails.toGame() : Game = Game(
    id = id,
    name = name,
    platform = platforms.orEmpty().joinToString(", ") {it.platform.name}.ifBlank { "Inconnu" },
    genre = genres.orEmpty().joinToString(", ") { it.name }.ifBlank { "Inconnu" },
    releaseYear = released?.take(4)?.toIntOrNull() ?: 0,
    description = descriptionRaw ?: "",
    rating = rating,
    price = 0.0,
    color = palette[id % palette.size],
    publisher = publishers?.firstOrNull()?.name ?: "Editeur inconnu",
    imageUrl = backgroundImage
)

// Classe que le viewModel utilisera pour obtenir des jeux
class GameRepository{

    // cherches des jeux et les renvoient sous forme de Game.
    suspend fun searchGames(texte: String): List<Game> {

        val recherche = texte.ifBlank { null }
        val response = RawgClient.api.searchGames(
            key = BuildConfig.RAWG_API_KEY,
            search = recherche,
            platforms = null,
            ordering = if(recherche == null) "-added" else null,
            searchPrecise = true,
            pageSize = 20
        )
        return response.results.map { it.toGame() }
    }

    suspend fun getGameDetails(id: Int): Game{

        val response = RawgClient.api.getGameDetails(
            id = id,
            key = BuildConfig.RAWG_API_KEY
        )

        return response.toGame()

    }

    suspend fun searchByCode(code: String): List<Game>{

        val title = UpcClient.api.searchTitle(code).items?.firstOrNull()?.title ?: return emptyList()
        val cleanedTitle = cleanTitle(title)
        if (cleanedTitle.isBlank())
            return emptyList()
        return searchGames(cleanedTitle)
    }

    private fun cleanTitle(title: String): String =
         title
                .substringBefore(" - ")
                .substringBefore(" (")
                .substringBefore(" [")
                .trim()
}