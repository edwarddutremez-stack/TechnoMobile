package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.components.GameCard
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun HomeScreen(
    vm: GameVaultViewModel,
    onOpen: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Catalogue",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = vm.search,
            onValueChange = vm::updateSearch,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Rechercher un jeu, une plateforme ou un genre")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (vm.search.isNotEmpty()) {
                    IconButton(
                        onClick = { vm.updateSearch("") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Effacer la recherche"
                        )
                    }
                }
            },
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        when {
            vm.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            vm.errorMessage != null -> {
                Text(
                    text = vm.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                val title = when (vm.filteredGames.size) {
                    0 -> "Aucun jeu trouvé à partir de votre recherche"
                    1 -> "Jeu du catalogue RAWG :"
                    else -> "Jeux du catalogue RAWG :"
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = vm.filteredGames,
                        key = { it.id }
                    ) { game ->
                        GameCard(game) {
                            onOpen(game.id)
                        }
                    }
                }
            }
        }
    }
}