package com.gamevault.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun UpcomingScreen(
    vm: GameVaultViewModel
) {

    // Preserve the selected month when the screen is recreated.
    var monthOffset by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Calculate the selected month using Calendar.
    val selectedCalendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, monthOffset)
    }

    val selectedYear = selectedCalendar.get(Calendar.YEAR)
    val selectedMonth = selectedCalendar.get(Calendar.MONTH) + 1

    val monthLabel = SimpleDateFormat(
        "MMMM yyyy",
        Locale.FRENCH
    ).format(selectedCalendar.time)
        .replaceFirstChar {
            it.titlecase(Locale.FRENCH)
        }

    val uriHandler = LocalUriHandler.current

    // Reload upcoming games when the selected month changes.
    LaunchedEffect(selectedYear, selectedMonth) {
        vm.loadUpcoming(
            year = selectedYear,
            month = selectedMonth
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Prochaines sorties",
            style = MaterialTheme.typography.headlineMedium
        )

        // Month navigation.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            IconButton(
                onClick = {
                    monthOffset -= 1
                },
                enabled = monthOffset > 0
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Mois précédent"
                )
            }

            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    monthOffset += 1
                }
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Mois suivant"
                )
            }
        }

        Text(
            text = "Les dates de sortie peuvent changer.",
            style = MaterialTheme.typography.bodySmall
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // Display a loading indicator.
                vm.upcomingYear != selectedYear ||
                        vm.upcomingMonth != selectedMonth ||
                        (vm.isUpcomingLoading &&
                                vm.upcoming.isEmpty()) -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Display an error message.
                vm.upcomingError != null &&
                        vm.upcoming.isEmpty() -> {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = vm.upcomingError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = vm::retryUpcoming
                        ) {
                            Text("Réessayer")
                        }
                    }
                }

                // Display a message when no games are available.
                vm.upcoming.isEmpty() &&
                        !vm.hasMoreUpcoming -> {

                    Text(
                        text = "Aucune sortie annoncée pour cette période.",
                        modifier = Modifier.align(Alignment.Center),
                        textAlign = TextAlign.Center
                    )
                }

                else -> {

                    // Reset the scroll position when the month changes.
                    key(selectedYear, selectedMonth) {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            vm.upcoming
                                .groupBy { it.releaseDate }
                                .forEach { (date, games) ->

                                    item(key = "date_$date") {

                                        Text(
                                            text = formatReleaseDate(date),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    items(
                                        items = games,
                                        key = { it.id }
                                    ) { game ->

                                        UpcomingGameCard(
                                            game = game
                                        )
                                    }
                                }

                            item(key = "pagination") {

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    when {

                                        vm.isUpcomingLoading -> {
                                            CircularProgressIndicator()
                                        }

                                        vm.upcomingError != null -> {

                                            Text(
                                                text = vm.upcomingError.orEmpty(),
                                                color = MaterialTheme.colorScheme.error
                                            )

                                            Button(
                                                onClick = vm::retryUpcoming
                                            ) {
                                                Text("Réessayer")
                                            }
                                        }

                                        vm.hasMoreUpcoming -> {

                                            Button(
                                                onClick = vm::loadMoreUpcoming
                                            ) {
                                                Text("Afficher plus de jeux")
                                            }
                                        }

                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = {
                uriHandler.openUri("https://rawg.io/")
            }
        ) {
            Text("Source des données : RAWG")
        }
    }
}

// Display a non-clickable upcoming game card.
@Composable
private fun UpcomingGameCard(
    game: UpcomingGame
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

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

                        success = {
                            SubcomposeAsyncImageContent()
                        },

                        error = {
                            UpcomingImagePlaceholder()
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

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

@Composable
private fun UpcomingImagePlaceholder() {

    Icon(
        imageVector = Icons.Default.SportsEsports,
        contentDescription = "Image unavailable",
        modifier = Modifier.size(38.dp),
        tint = Color.White
    )
}

// Convert the API release date into a readable French date.
private fun formatReleaseDate(value: String): String {

    val inputFormatter = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).apply {
        isLenient = false
    }

    val outputFormatter = SimpleDateFormat(
        "EEEE d MMMM",
        Locale.FRENCH
    )

    return try {

        val date = inputFormatter.parse(value)

        if (date != null) {
            outputFormatter.format(date)
                .replaceFirstChar {
                    it.titlecase(Locale.FRENCH)
                }
        } else {
            value
        }

    } catch (exception: java.text.ParseException) {
        value
    }
}