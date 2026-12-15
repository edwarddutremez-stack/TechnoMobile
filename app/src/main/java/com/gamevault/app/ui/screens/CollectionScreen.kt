package com.gamevault.app.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamevault.app.domain.model.GameStatus
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import java.util.Locale

@Composable
fun CollectionScreen(vm: GameVaultViewModel) {

    val all by vm.collection.collectAsStateWithLifecycle()

    var selectedGameId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val selectedGame = all.firstOrNull {
        it.gameId == selectedGameId
    }

    val shown = all.filter {
        vm.collectionSearch.isBlank() ||
                it.gameName.contains(vm.collectionSearch, true) ||
                it.platform.contains(vm.collectionSearch, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "My collection",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = vm.collectionSearch,
            onValueChange = vm::updateCollectionSearch,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Filter by name or platform")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (vm.collectionSearch.isNotEmpty()) {
                    IconButton(
                        onClick = { vm.updateCollectionSearch("") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true
        )

        Text(
            text = "${shown.size} game(s) • Total: ${
                String.format(
                    Locale.FRENCH,
                    "%.2f",
                    shown.sumOf { it.purchasePrice }
                )
            } €"
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.gameId }) { game ->

                Card(modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeOutSpec = tween(600),
                            placementSpec = tween(600)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.gameName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("${game.platform} • ${GameStatus.entries.firstOrNull{ it.name == game.status}?.label ?: game.status}")

                            Text(
                                "${game.purchaseDate} • ${
                                    String.format(
                                        Locale.FRENCH,
                                        "%.2f",
                                        game.purchasePrice
                                    )
                                } €"
                            )
                        }

                        IconButton(
                            onClick = {
                                selectedGameId = game.gameId
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete ${game.gameName}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Request confirmation before deleting a game.
    selectedGame?.let { game ->
        AlertDialog(
            onDismissRequest = {
                selectedGameId = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Delete this game?")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Do you really want to remove "+
                                "${game.gameName} from your collection?"
                    )

                    Text(
                        text = "This action cannot be undone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.remove(game.gameId)
                        selectedGameId = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedGameId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}