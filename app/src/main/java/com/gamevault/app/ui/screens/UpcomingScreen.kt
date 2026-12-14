package com.gamevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.gamevault.app.domain.model.UpcomingGame
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun UpcomingScreen(vm: GameVaultViewModel) {

    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, monthOffset)
    }

    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1

    val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
        .format(calendar.time)
        .replaceFirstChar { it.titlecase(Locale.FRENCH) }

    val uriHandler = LocalUriHandler.current

    // Reload games when the selected month changes.
    LaunchedEffect(year, month) {
        vm.loadUpcoming(year, month)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prochaines sorties",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = { uriHandler.openUri("https://rawg.io/") }) {
                Text("RAWG")
            }
        }

        // Month navigation.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { monthOffset -= 1 },
                enabled = monthOffset > 0
            ) {
                Icon(Icons.Default.KeyboardArrowLeft, "Mois précédent")
            }

            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = { monthOffset += 1 }) {
                Icon(Icons.Default.KeyboardArrowRight, "Mois suivant")
            }
        }

        Text(
            text = "Les dates de sortie peuvent changer.",
            style = MaterialTheme.typography.bodySmall
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                vm.upcomingYear != year ||
                        vm.upcomingMonth != month ||
                        (vm.isUpcomingLoading && vm.upcoming.isEmpty()) -> {
                    CircularProgressIndicator()
                }

                vm.upcomingError != null && vm.upcoming.isEmpty() -> {
                    UpcomingError(
                        message = vm.upcomingError.orEmpty(),
                        onRetry = vm::retryUpcoming
                    )
                }

                vm.upcoming.isEmpty() && !vm.hasMoreUpcoming -> {
                    Text(
                        text = "Aucune sortie annoncée pour cette période.",
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    key(year, month) {
                        UpcomingGameList(vm)
                    }
                }
            }
        }
    }
}

// Display games grouped by release date.
@Composable
private fun UpcomingGameList(vm: GameVaultViewModel) {

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        vm.upcoming.groupBy { it.releaseDate }.forEach { (date, games) ->

            item(key = "date_$date") {
                Text(
                    text = formatReleaseDate(date),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(games, key = { it.id }) { game ->
                UpcomingGameCard(game)
            }
        }

        item(key = "pagination") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    vm.isUpcomingLoading -> {
                        CircularProgressIndicator()
                    }

                    vm.upcomingError != null -> {
                        UpcomingError(
                            message = vm.upcomingError.orEmpty(),
                            onRetry = vm::retryUpcoming
                        )
                    }

                    vm.hasMoreUpcoming -> {
                        Button(onClick = vm::loadMoreUpcoming) {
                            Text("Afficher plus de jeux")
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

// Display a non-clickable game card.
@Composable
private fun UpcomingGameCard(game: UpcomingGame) {

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(game.color)),
                contentAlignment = Alignment.Center
            ) {
                if (game.imageUrl.isNullOrBlank()) {
                    UpcomingImagePlaceholder()
                } else {
                    SubcomposeAsyncImage(
                        model = game.imageUrl,
                        contentDescription = "Cover of ${game.name}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        },
                        success = { SubcomposeAsyncImageContent() },
                        error = { UpcomingImagePlaceholder() }
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = game.platform,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// Display a placeholder when the game image is unavailable.
@Composable
private fun UpcomingImagePlaceholder() {
    Icon(
        imageVector = Icons.Default.SportsEsports,
        contentDescription = "Image unavailable",
        modifier = Modifier.size(38.dp),
        tint = Color.White
    )
}

// Reusable error message with a retry button.
@Composable
private fun UpcomingError(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )

        Button(onClick = onRetry) {
            Text("Réessayer")
        }
    }
}

// Format the release date for the French interface.
private fun formatReleaseDate(value: String): String {

    val inputFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val outputFormatter = SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)

    inputFormatter.isLenient = false

    return try {
        inputFormatter.parse(value)?.let {
            outputFormatter.format(it)
                .replaceFirstChar { char -> char.titlecase(Locale.FRENCH) }
        } ?: value
    } catch (exception: java.text.ParseException) {
        value
    }
}