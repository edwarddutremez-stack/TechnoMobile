package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.components.GameCard
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun HomeScreen(vm: GameVaultViewModel, onOpen: (Int) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Catalogue local",
            style = MaterialTheme.typography.headlineMedium
        ); OutlinedTextField(
        vm.search,
        vm::updateSearch,
        Modifier.fillMaxWidth(),
        label = { Text("Rechercher un jeu, une plateforme ou un genre") },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                null
            )
        }); Spacer(Modifier.height(12.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(
            vm.filteredGames,
            key = { it.id }) { g -> GameCard(g) { onOpen(g.id) } }
    }
    }
}
