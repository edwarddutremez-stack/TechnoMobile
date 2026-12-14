package com.gamevault.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import java.text.NumberFormat
import java.util.Locale

private enum class PlatformFamily(
    val label: String,
    val color: Color
) {
    PLAYSTATION("PlayStation", Color(0xFF0070D1)),
    XBOX("Xbox", Color(0xFF107C10)),
    NINTENDO("Nintendo", Color(0xFFE60012)),
    PC("PC", Color(0xFF90949F)),
    OTHER("Autres", Color(0xFFF39C12)),
    UNKNOWN("Inconnu", Color(0xFF9C6ADE))
}

@Composable
fun ProfileScreen(
    vm: GameVaultViewModel,
    onLogout: () -> Unit
) {
    val collection by vm.collection.collectAsStateWithLifecycle()

    val totalGames = collection.size
    val totalSpent = collection.sumOf { it.purchasePrice }

    val averagePrice = if (totalGames > 0) {
        totalSpent / totalGames
    } else {
        0.0
    }

    // Count each platform family once per game.
    val platformStats = remember(collection) {
        collection
            .flatMap { getPlatformFamilies(it.platform) }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Mon profil",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Compte local de démonstration",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = "Mes statistiques",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStatCard(
                title = "Jeux possédés",
                value = totalGames.toString(),
                icon = Icons.Default.SportsEsports,
                modifier = Modifier.weight(1f)
            )

            ProfileStatCard(
                title = "Total dépensé",
                value = formatPrice(totalSpent),
                icon = Icons.Default.AccountBalanceWallet,
                modifier = Modifier.weight(1f)
            )
        }

        ProfileStatCard(
            title = "Prix moyen par jeu",
            value = formatPrice(averagePrice),
            icon = Icons.Default.BarChart,
            modifier = Modifier.fillMaxWidth()
        )

        PlatformChart(
            platformStats = platformStats,
            totalGames = totalGames
        )

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Se déconnecter")
        }
    }
}

// Display a reusable profile statistic card.
@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Display the platform family distribution.
@Composable
private fun PlatformChart(
    platformStats: Map<PlatformFamily, Int>,
    totalGames: Int
) {
    val totalAssociations = platformStats.values.sum()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Répartition par plateforme",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth()
            )

            if (totalAssociations == 0) {
                Text(
                    text = "Aucun jeu dans votre collection.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 32.dp.toPx()
                        var startAngle = -90f

                        platformStats.forEach { (family, count) ->
                            val sweepAngle =
                                count.toFloat() / totalAssociations * 360f

                            drawArc(
                                color = family.color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                topLeft = Offset(
                                    strokeWidth / 2,
                                    strokeWidth / 2
                                ),
                                size = Size(
                                    size.width - strokeWidth,
                                    size.height - strokeWidth
                                ),
                                style = Stroke(width = strokeWidth)
                            )

                            startAngle += sweepAngle
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = totalGames.toString(),
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            text = "Jeux possédés",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                platformStats.forEach { (family, count) ->
                    PlatformLegendItem(
                        family = family,
                        count = count,
                        percentage = count.toDouble() /
                                totalAssociations * 100
                    )
                }

                Text(
                    text = "Un jeu peut appartenir à plusieurs familles de plateformes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Display a platform family, game count and percentage.
@Composable
private fun PlatformLegendItem(
    family: PlatformFamily,
    count: Int,
    percentage: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(family.color, CircleShape)
        )

        Text(
            text = family.label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = if (count == 1) "1 jeu" else "$count jeux",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = String.format(
                Locale.FRENCH,
                "%.1f%%",
                percentage
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Extract all distinct platform families from a game.
private fun getPlatformFamilies(
    platforms: String
): Set<PlatformFamily> {
    val families = platforms
        .split(",")
        .map { it.trim().lowercase(Locale.ROOT) }
        .filter { it.isNotBlank() }
        .map { classifyPlatform(it) }
        .toSet()

    val knownFamilies = families - PlatformFamily.UNKNOWN

    return knownFamilies.ifEmpty {
        setOf(PlatformFamily.UNKNOWN)
    }
}

// Identify the family of an individual platform.
private fun classifyPlatform(platform: String): PlatformFamily {
    return when {
        platform.startsWith("playstation") ||
                platform in setOf(
            "ps1", "ps2", "ps3", "ps4", "ps5",
            "psp", "ps vita", "ps one"
        ) -> PlatformFamily.PLAYSTATION

        platform.startsWith("xbox") ->
            PlatformFamily.XBOX

        platform.startsWith("nintendo") ||
                platform.startsWith("game boy") ||
                platform.startsWith("gameboy") ||
                platform in setOf(
            "switch", "switch 2",
            "wii", "wii u",
            "gamecube", "game cube",
            "nes", "snes",
            "n64", "ds", "dsi", "3ds", "2ds",
            "game & watch", "virtual boy"
        ) -> PlatformFamily.NINTENDO

        platform.startsWith("windows") ||
                platform in setOf(
            "pc", "linux", "mac",
            "macos", "mac os",
            "mac os x", "os x", "dos",
            "steam deck"
        ) -> PlatformFamily.PC

        platform in setOf(
            "inconnu", "unknown", "non renseigné",
            "unknown platform", "n/a"
        ) -> PlatformFamily.UNKNOWN

        else -> PlatformFamily.OTHER
    }
}

// Format a price using the Belgian currency format.
private fun formatPrice(price: Double): String {
    return NumberFormat
        .getCurrencyInstance(Locale("fr", "BE"))
        .format(price)
}