package com.gamevault.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collection_entries")
data class CollectionEntity(
    @PrimaryKey val gameId: Int,
    val gameName: String,
    val platform: String,
    val edition: String,
    val publisher: String,
    val purchaseDate: String,
    val purchasePrice: Double,
    val status: String,
    val personalRating: Int?,
    val comment: String,
    val color: Long
)
