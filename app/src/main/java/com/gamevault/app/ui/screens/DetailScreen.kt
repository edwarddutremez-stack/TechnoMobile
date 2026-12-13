package com.gamevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun DetailScreen(
    id: Int,
    vm: GameVaultViewModel,
    onBack: () -> Unit,
    onAdd: (Int) -> Unit
) {

    LaunchedEffect(id) {
        vm.loadDetails(id)
    }

    val game = vm.selectedGame?.takeIf {
        it.id == id
    }

    val isLoading = vm.isDetailsLoading
    val errorMessage = vm.detailsError

    // Check whether the selected game is already owned.
    val alreadyOwned = vm.isGameInCollection(id)

    when {

        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        errorMessage != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Impossible de charger les détails du jeu.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Button(
                    onClick = {
                        vm.retryDetails(id)
                    }
                ) {
                    Text("Réessayer")
                }

                OutlinedButton(
                    onClick = onBack
                ) {
                    Text("Retour")
                }
            }
        }

        game != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(game.color)),
                    contentAlignment = Alignment.Center
                ) {

                    if (!game.imageUrl.isNullOrBlank()) {
                        SubcomposeAsyncImage(
                            model = game.imageUrl,
                            contentDescription = "Cover of ${game.name}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            },
                            success = {
                                SubcomposeAsyncImageContent()
                            },
                            error = {
                                Icon(
                                    imageVector = Icons.Default.SportsEsports,
                                    contentDescription = "Image unavailable",
                                    modifier = Modifier.size(88.dp)
                                )
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Image unavailable",
                            modifier = Modifier.size(88.dp)
                        )
                    }
                }

                Text(
                    text = game.name,
                    style = MaterialTheme.typography.headlineLarge
                )

                Text("Plateformes : ${game.platform}")

                Text("Genres : ${game.genre}")

                Text(
                    if (game.releaseYear > 0) {
                        "Année de sortie : ${game.releaseYear}"
                    } else {
                        "Date de sortie inconnue"
                    }
                )

                Text("Éditeur : ${game.publisher}")

                Text(
                    text = "Note RAWG : ${game.rating}/5",
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = game.description.ifBlank {
                        "Aucune description disponible."
                    }
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                // Disable the button when the game is already owned.
                Button(
                    onClick = {
                        onAdd(game.id)
                    },
                    enabled = !alreadyOwned,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (alreadyOwned) {
                            "Déjà dans ma collection"
                        } else {
                            "Ajouter à ma collection"
                        }
                    )
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retour")
                }
            }
        }

        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}