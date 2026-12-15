package com.gamevault.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.gamevault.app.domain.model.Game

@Composable
fun GameCard(
    game: Game,
    onOpen: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Display the game cover retrieved from RAWG.
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(game.color)),
                contentAlignment = Alignment.Center
            ) {

                if (!game.imageUrl.isNullOrBlank()) {

                    SubcomposeAsyncImage(
                        model = game.imageUrl,
                        contentDescription = "Cover of ${game.name}",
                        modifier = Modifier.size(76.dp),
                        contentScale = ContentScale.Crop,
                        loading = {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        },
                        success = {
                            SubcomposeAsyncImageContent()
                        },
                        error = {
                            GamePlaceholder()
                        }
                    )

                } else {

                    GamePlaceholder()
                }
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column {

                // Game title.
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleMedium
                )

                // Game platforms and genres.
                Text(
                    text = "${game.platform} • ${game.genre}",
                    style = MaterialTheme.typography.bodyMedium
                )

                // RAWG rating.
                Text(
                    text = "RAWG note : ${game.rating}/5",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun GamePlaceholder() {

    Icon(
        imageVector = Icons.Default.SportsEsports,
        contentDescription = "Game image unavailable",
        modifier = Modifier.size(38.dp),
        tint = Color.White
    )
}