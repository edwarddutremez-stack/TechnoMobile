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

class GameVaultViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as GameVaultApplication).database.collectionDao()
    val games = LocalData.games;
    val upcoming = LocalData.upcoming
    val collection =
        dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var search by mutableStateOf(""); private set
    var collectionSearch by mutableStateOf(""); private set
    var loggedIn by mutableStateOf(false); private set
    val filteredGames
        get() = games.filter {
            search.isBlank() || it.name.contains(
                search,
                true
            ) || it.platform.contains(search, true) || it.genre.contains(search, true)
        }

    fun updateSearch(v: String) {
        search = v
    };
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
}
