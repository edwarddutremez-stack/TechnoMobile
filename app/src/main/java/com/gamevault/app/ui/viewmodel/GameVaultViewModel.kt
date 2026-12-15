package com.gamevault.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gamevault.app.GameVaultApplication
import com.gamevault.app.data.local.CollectionEntity
import com.gamevault.app.data.remote.GameRepository
import com.gamevault.app.domain.model.Game
import com.gamevault.app.domain.model.UpcomingGame
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameVaultViewModel(
    app: Application
) : AndroidViewModel(app) {

    private val dao =
        (app as GameVaultApplication).database.collectionDao()

    private val repository = GameRepository()

    // Games retrieved from RAWG.
    var games by mutableStateOf<List<Game>>(emptyList())
        private set

    var upcoming by mutableStateOf<List<UpcomingGame>>(emptyList())
        private set

    var upcomingYear by mutableStateOf(0)
        private set

    var upcomingMonth by mutableStateOf(0)
        private set

    var isUpcomingLoading by mutableStateOf(false)
        private set

    var upcomingError by mutableStateOf<String?>(null)
        private set

    var hasMoreUpcoming by mutableStateOf(false)
        private set

    private var upcomingPage = 1
    private var upcomingRequestId = 0
    private var upcomingJob: Job? = null

    // Keep the collection updated across all screens.
    val collection = dao.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    var search by mutableStateOf("")
        private set

    var collectionSearch by mutableStateOf("")
        private set

    var loggedIn by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var scanResults by mutableStateOf<List<Game>>(emptyList())
        private set

    var isScanLoading by mutableStateOf(false)
        private set

    var scanError by mutableStateOf<String?>(null)
        private set

    var selectedGame by mutableStateOf<Game?>(null)
        private set

    var isDetailsLoading by mutableStateOf(false)
        private set

    var detailsError by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null
    private var detailsJob: Job? = null

    init {
        searchJob = viewModelScope.launch {
            loadGames("")
        }
    }

    val filteredGames: List<Game>
        get() = games

    fun updateSearch(value: String) {
        search = value

        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(500)
            loadGames(value)
        }
    }

    fun updateCollectionSearch(value: String) {
        collectionSearch = value
    }

    fun getGame(id: Int): Game? {
        if(selectedGame?.id == id)
            return selectedGame
        return games.firstOrNull { game ->
            game.id == id
        }
    }

    // Check whether a game is already in the collection.
    fun isGameInCollection(gameId: Int): Boolean {
        return collection.value.any { entry ->
            entry.gameId == gameId
        }
    }

    fun login(
        email: String,
        password: String
    ): Boolean {
        loggedIn = email.contains("@") &&
                password.length >= 6

        return loggedIn
    }

    fun logout() {
        loggedIn = false
    }

    // Save a game in the local collection.
    fun save(entry: CollectionEntity) {
        viewModelScope.launch {
            dao.insert(entry)
        }
    }

    fun remove(id: Int) {
        viewModelScope.launch {
            dao.delete(id)
        }
    }

    private suspend fun loadGames(query: String) {
        isLoading = true
        errorMessage = null

        try {
            games = repository.searchGames(query)

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            errorMessage =
                "Unable to load games. Check your internet connection."

        } finally {
            isLoading = false
        }
    }

    fun loadDetails(id: Int) {
        if (selectedGame?.id == id && detailsError == null) {
            return
        }

        detailsJob?.cancel()

        selectedGame = null
        detailsError = null
        isDetailsLoading = true

        detailsJob = viewModelScope.launch {
            try {
                selectedGame = repository.getGameDetails(id)

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                detailsError =
                    "Unable to load game details. Please try again."

            } finally {
                isDetailsLoading = false
            }
        }
    }

    fun retryDetails(id: Int) {
        selectedGame = null
        detailsError = null

        loadDetails(id)
    }

    // Load upcoming games for the selected year and month.
    fun loadUpcoming(
        year: Int,
        month: Int
    ) {
        if (upcomingYear == year && upcomingMonth == month) {
            return
        }

        upcomingRequestId += 1
        upcomingJob?.cancel()

        upcomingYear = year
        upcomingMonth = month

        upcoming = emptyList()
        upcomingPage = 1
        hasMoreUpcoming = false
        upcomingError = null
        isUpcomingLoading = false

        loadUpcomingPage(year, month)
    }

    // Load the next page of upcoming games.
    fun loadMoreUpcoming() {
        if (hasMoreUpcoming && !isUpcomingLoading) {
            loadUpcomingPage(
                year = upcomingYear,
                month = upcomingMonth
            )
        }
    }

    // Retry the last failed request.
    fun retryUpcoming() {
        if (
            !isUpcomingLoading &&
            upcomingYear > 0 &&
            upcomingMonth in 1..12
        ) {
            loadUpcomingPage(
                year = upcomingYear,
                month = upcomingMonth
            )
        }
    }

    private fun loadUpcomingPage(
        year: Int,
        month: Int
    ) {
        val requestId = ++upcomingRequestId
        val page = upcomingPage

        isUpcomingLoading = true
        upcomingError = null

        upcomingJob = viewModelScope.launch {
            try {
                val result = repository.getUpcomingGames(
                    year = year,
                    month = month,
                    page = page
                )

                // Ignore responses from an outdated request.
                if (upcomingRequestId == requestId) {

                    upcoming = (upcoming + result.games)
                        .distinctBy { it.id }
                        .sortedBy { it.releaseDate }

                    hasMoreUpcoming = result.hasMore
                    upcomingPage = page + 1
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                if (upcomingRequestId == requestId) {
                    upcomingError =
                        "Unable to load upcoming releases. Please try again."
                }

            } finally {

                if (upcomingRequestId == requestId) {
                    isUpcomingLoading = false
                }
            }
        }
    }

    fun searchByBarcode(code: String) {
        scanError = null
        isScanLoading = true

        viewModelScope.launch {
            try {
                scanResults = repository.searchByCode(code)

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                scanError =
                    "Unable to load game with scan. Please retry."

            } finally {
                isScanLoading = false
            }
        }
    }
}