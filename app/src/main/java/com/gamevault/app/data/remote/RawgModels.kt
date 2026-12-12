package com.gamevault.app.data.remote

import com.google.gson.annotations.SerializedName

/*
 Modèles qui reçoivent les réponses JSON de l'API RAWG.
 Ils ont la même forme que le JSON : Gson range chaque valeur dans la propriété
 du même nom, et ignore les champs du JSON qu'on n'a pas déclarés.
 Les champs avec un "?" peuvent être absents (null) chez RAWG.
 */

// Réponse de la recherche (/games?search=...) : une enveloppe qui contizent la liste des jeux.
data class RawgSearchResponse(
    val results: List<RawgGame>
)

// Un jeu, tel qu'il apparaît dans les résultats de la recherche
data class RawgGame(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    val rating: Double,
    val genres: List<RawgNamed>?,
    val platforms: List<RawgPlatformEntry>?
)

// Réponse de la foche détaillée (/games/{id}) : un seul jeu, avec la description et les editeurs en plus
// Uilisée quand on clique sur un jeu du Catalogue : on demande sa fiche à RAWG grâce à son id
data class RawgGameDetails(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    val rating: Double,
    @SerializedName("description_raw") val descriptionRaw: String?,
    val genres: List<RawgNamed>?,
    val platforms: List<RawgPlatformEntry>?,
    val publishers: List<RawgNamed>?
)

// Un objet {id, name} : sert pour un genre, un éditeur ou une plateforme.
data class RawgNamed(
    val id: Int,
    val name: String
)

// Enveloppe autour d'une plateforme : dans le JSON, chaque plateforme est rangé dans un objet "platform"
data class RawgPlatformEntry(
    val platform: RawgNamed
)