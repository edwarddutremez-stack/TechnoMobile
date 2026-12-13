package com.gamevault.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gamevault.app.GameVaultApplication
import com.gamevault.app.data.LocalData
import com.gamevault.app.data.local.CollectionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.gamevault.app.data.remote.GameRepository
import com.gamevault.app.domain.model.Game
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class GameVaultViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as GameVaultApplication).database.collectionDao()

    private val repository = GameRepository()

    // Les jeux du catalogues, reçus de RAWG (remplacés à chaque recherche)
    var games by mutableStateOf(listOf<Game>()); private set
    val upcoming = LocalData.upcoming
    val collection =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var search by mutableStateOf(""); private set
    var collectionSearch by mutableStateOf(""); private set
    var loggedIn by mutableStateOf(false); private set

    // true pendant qu'on attend la réponse de RAWG -> l'écran affiche "Chargement en cours"
    var isLoading by mutableStateOf(false); private set

    // Message à afficher si le chargement des jeux a échoué, null si tout va bien
    var errorMessage by mutableStateOf<String?>(null); private set

    // Recherche en arrière-plan gardé pour pouvoir l'annuler
    private var searchJob: Job? = null

    // Jeu de la fiche ouverte
    var selectedGame by mutableStateOf<Game?>(null); private set

    // Message d'erreur à afficher si le chargement de la fiche a échoué
    var detailsError by mutableStateOf<String?>(null); private set

    // Au démarrage de ViewModel : on charge les jeux populaires
    init {
        searchJob = viewModelScope.launch { loadGames("") }
    }
    val filteredGames
        get() = games

    // appelé à chaque fois qu'une lettre est tapé
    fun updateSearch(v: String) {
        search = v
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(0.5.seconds)
            loadGames(v)
        }
    }
    fun updateCollectionSearch(v: String) {
        collectionSearch = v
    }

    fun getGame(id: Int) = games.firstOrNull { it.id == id }
    fun login(email: String, password: String): Boolean {
        loggedIn = email.contains("@") && password.length >= 6; return loggedIn
    }

    fun logout() {
        loggedIn = false
    }

    fun save(e: CollectionEntity) = viewModelScope.launch { dao.insert(e) }
    fun remove(id: Int) = viewModelScope.launch { dao.delete(id) }

    // Demande des jeux au repository et met à jour games, isLoading et errorMessage
    // suspend : elle est appelé depuis une tâche en arrière-plan (init et updatedSearch)
    private suspend fun loadGames(texte: String){
        isLoading = true
        errorMessage = null
        try {
            games = repository.searchGames(texte)
        }
        catch(e : CancellationException) {
            throw e // Une annulation n'est pas une erreur donc on la laisse passer
        } catch(e : Exception) {
            errorMessage = "Impossible de charger les jeux. Vérifiez votre connexion."
        }
        isLoading = false
    }

    fun loadDetails(id: Int) {

        if (selectedGame?.id == id) return
        selectedGame = null
        detailsError = null
        viewModelScope.launch {
            try {
                selectedGame = repository.getGameDetails(id)
            }
            catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                detailsError = "Impossible de charger les détails du jeu n°${id}"
            }
        }
    }
}
