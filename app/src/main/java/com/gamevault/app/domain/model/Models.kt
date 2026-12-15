package com.gamevault.app.domain.model

data class Game(
    val id: Int,
    val name: String,
    val platform: String,
    val genre: String,
    val releaseYear: Int,
    val description: String,
    val rating: Double,
    val price: Double,
    val color: Long,
    val publisher: String,
    val edition: String = "Standard",
    val imageUrl: String? = null
)

enum class GameStatus(val label: String) {
    TO_PLAY("Not started"),
    IN_PROGRESS("In progress"),
    COMPLETED("Completed")
}

data class UpcomingGame(
    val id: Int,
    val name: String,
    val releaseDate: String,
    val platform: String,
    val publisher: String,
    val color: Long,
    val imageUrl: String? = null
)

// Represents a page of upcoming games.
data class UpcomingPage(
    val games: List<UpcomingGame>,
    val hasMore: Boolean
)