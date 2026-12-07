package com.gamevault.app.data

import com.gamevault.app.domain.model.Game
import com.gamevault.app.domain.model.UpcomingGame

object LocalData {
    val games = listOf(
        Game(
            1,
            "Aventure du Nord",
            "PC",
            "Aventure",
            2024,
            "Explore un monde nordique et ses ruines.",
            4.6,
            39.99,
            0xFF315C7A,
            "North Studio"
        ),
        Game(
            2,
            "Circuit Ultime",
            "PlayStation 5",
            "Course",
            2023,
            "Participe à des courses urbaines rapides.",
            4.2,
            29.99,
            0xFF7A312F,
            "Velocity Games"
        ),
        Game(
            3,
            "Royaumes Oubliés",
            "Xbox Series",
            "RPG",
            2025,
            "Forme une équipe et influence le royaume.",
            4.8,
            59.99,
            0xFF51377A,
            "Mythic Forge"
        ),
        Game(
            4,
            "Ferme Tranquille",
            "Nintendo Switch",
            "Simulation",
            2022,
            "Développe une ferme et organise les récoltes.",
            4.1,
            24.99,
            0xFF367A52,
            "Green Pixel"
        ),
        Game(
            5,
            "Station Zéro",
            "PC",
            "Stratégie",
            2025,
            "Gère une station spatiale aux ressources limitées.",
            4.4,
            34.99,
            0xFF5A6070,
            "Orbital Works"
        ),
        Game(
            6,
            "Ombres de Minuit",
            "PlayStation 5",
            "Action",
            2024,
            "Infiltre des quartiers surveillés.",
            4.5,
            49.99,
            0xFF6D2638,
            "Night Studio"
        )
    )
    val upcoming = listOf(
        UpcomingGame(
            101,
            "Frontières Stellaires",
            "16/01/2027",
            "PC",
            "Orbital Works",
            0xFF345A78
        ),
        UpcomingGame(
            102,
            "Légendes du Rivage",
            "05/02/2027",
            "PlayStation 5",
            "Blue Harbor",
            0xFF2E6B61
        ),
        UpcomingGame(
            103,
            "Championnat Turbo",
            "19/02/2027",
            "Xbox Series",
            "Velocity Games",
            0xFF8A3B35
        )
    )
}
