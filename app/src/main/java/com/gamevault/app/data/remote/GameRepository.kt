package com.gamevault.app.data.remote

import com.gamevault.app.BuildConfig
import com.gamevault.app.domain.model.Game
import com.gamevault.app.domain.model.UpcomingGame
import com.gamevault.app.domain.model.UpcomingPage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val palette = listOf(
    0xFF315C7A,
    0xFF7A312F,
    0xFF367A52,
    0xFF5A6070,
    0xFF6D2638,
    0xFF51377A
)

private val platformWords = listOf(
    " PS4",
    " PS5",
    " Playstation",
    " Xbox",
    " Nintendo",
    " Switch",
    " PC"
)

private fun RawgGame.toGame(): Game = Game(
    id = id,
    name = name,
    platform = platforms.orEmpty()
        .joinToString(", ") { it.platform.name }
        .ifBlank { "Unknown" },
    genre = genres.orEmpty()
        .joinToString(", ") { it.name }
        .ifBlank { "Unknown" },
    releaseYear = released?.take(4)?.toIntOrNull() ?: 0,
    description = "",
    rating = rating,
    price = 0.0,
    color = palette[id % palette.size],
    publisher = "Unknown publisher",
    imageUrl = backgroundImage
)

private fun RawgGameDetails.toGame(): Game = Game(
    id = id,
    name = name,
    platform = platforms.orEmpty()
        .joinToString(", ") { it.platform.name }
        .ifBlank { "Unknown" },
    genre = genres.orEmpty()
        .joinToString(", ") { it.name }
        .ifBlank { "Unknown" },
    releaseYear = released?.take(4)?.toIntOrNull() ?: 0,
    description = descriptionRaw ?: "",
    rating = rating,
    price = 0.0,
    color = palette[id % palette.size],
    publisher = publishers?.firstOrNull()?.name
        ?: "Unknown publisher",
    imageUrl = backgroundImage
)

class GameRepository {

    suspend fun searchGames(text: String): List<Game> {
        val query = text.ifBlank { null }

        val response = RawgClient.api.searchGames(
            key = BuildConfig.RAWG_API_KEY,
            search = query,
            platforms = null,
            ordering = if (query == null) "-added" else null,
            searchPrecise = true,
            pageSize = 20
        )

        return response.results.map { it.toGame() }
    }

    suspend fun getGameDetails(id: Int): Game {
        val response = RawgClient.api.getGameDetails(
            id = id,
            key = BuildConfig.RAWG_API_KEY
        )

        return response.toGame()
    }

    suspend fun getUpcomingGames(
        year: Int,
        month: Int,
        page: Int = 1
    ): UpcomingPage {

        val dateFormatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        val today = Calendar.getInstance()

        // Calculate the first day of the selected month.
        val startCalendar = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
        }

        // Calculate the last day of the selected month.
        val endCalendar = startCalendar.clone() as Calendar

        endCalendar.set(
            Calendar.DAY_OF_MONTH,
            endCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        )

        val todayDate = dateFormatter.format(today.time)

        val firstDay = dateFormatter.format(startCalendar.time)

        val startDate = maxOf(firstDay, todayDate)

        val endDate = dateFormatter.format(endCalendar.time)

        if (startDate > endDate) {
            return UpcomingPage(
                games = emptyList(),
                hasMore = false
            )
        }

        // Retrieve games released within the selected period.
        val response = RawgClient.api.getUpcomingGames(
            key = BuildConfig.RAWG_API_KEY,
            dates = "$startDate,$endDate",
            page = page
        )

        val games = response.results.mapNotNull { game ->

            val releaseDate = game.released
                ?: return@mapNotNull null

            if (!isValidDate(releaseDate)) {
                return@mapNotNull null
            }

            if (releaseDate !in startDate..endDate) {
                return@mapNotNull null
            }

            UpcomingGame(
                id = game.id,
                name = game.name,
                releaseDate = releaseDate,
                platform = game.platforms.orEmpty()
                    .joinToString(", ") { it.platform.name }
                    .ifBlank { "Unknown" },
                publisher = "Unknown publisher",
                color = palette[game.id % palette.size],
                imageUrl = game.backgroundImage
            )
        }

        return UpcomingPage(
            games = games
                .distinctBy { it.id }
                .sortedBy { it.releaseDate },
            hasMore = !response.next.isNullOrBlank()
        )
    }

    // Validate the date returned by the API.
    private fun isValidDate(value: String): Boolean {
        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        return try {
            val date = formatter.parse(value)

            date != null && formatter.format(date) == value
        } catch (exception: java.text.ParseException) {
            false
        }
    }

    suspend fun searchByCode(code: String): List<Game> {
        val item = UpcClient.api.searchTitle(code)
            .items?.firstOrNull()
            ?: return emptyList()

        val title = item.title?: return emptyList()

        val cleanedTitle = cleanTitle(title, item.brand)

        if (cleanedTitle.isBlank()) {
            return emptyList()
        }

        return searchGames(cleanedTitle)
    }

    private fun cleanTitle(title: String, brand: String?): String{

        var result = title
        // 1. Remove the brand at the start
        if(!brand.isNullOrBlank() && result.startsWith(brand, ignoreCase = true)){
            val withoutBrand = result.substring(brand.length).trim()
            if(withoutBrand.isNotBlank())
                result = withoutBrand
        }

        // 2. Cut at the usual separators
        result = result
            .substringBefore(" - ")
            .substringBefore(" (")
            .substringBefore(" [")

        // 3. Cut before the first platform
        for(word in platformWords){
            val index = result.indexOf(word, ignoreCase = true)
            if (index > 0)
                result = result.substring(0, index)
        }

        return result.trim()
    }
}
