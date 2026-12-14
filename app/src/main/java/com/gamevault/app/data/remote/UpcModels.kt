package com.gamevault.app.data.remote

data class UpcSearchResponse(
    val items : List<UpcItem>?
)

data class UpcItem(
    val title: String?,
    val brand: String?
)