package com.gamevault.app.data.remote

import com.google.gson.annotations.SerializedName

// Paginated response from the RAWG games endpoint.
data class RawgSearchResponse(
    val results: List<RawgGame>,
    val next: String? = null
)

data class RawgGame(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image")
    val backgroundImage: String?,
    val rating: Double,
    val genres: List<RawgNamed>?,
    val platforms: List<RawgPlatformEntry>?
)

data class RawgGameDetails(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image")
    val backgroundImage: String?,
    val rating: Double,
    @SerializedName("description_raw")
    val descriptionRaw: String?,
    val genres: List<RawgNamed>?,
    val platforms: List<RawgPlatformEntry>?,
    val publishers: List<RawgNamed>?
)

data class RawgNamed(
    val id: Int,
    val name: String
)

data class RawgPlatformEntry(
    val platform: RawgNamed
)