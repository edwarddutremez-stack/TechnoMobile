package com.gamevault.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gamevault.app.data.local.CollectionEntity
import com.gamevault.app.domain.model.GameStatus
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCollectionScreen(
    id: Int,
    vm: GameVaultViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val game = vm.getGame(id) ?: return
    val context = LocalContext.current

    val dateFormatter = remember {
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )
    }

    var purchaseDate by remember {
        mutableStateOf("")
    }

    var purchaseDateInMilliseconds by remember {
        mutableStateOf<Long?>(null)
    }

    var purchasePrice by remember {
        mutableStateOf("")
    }

    var personalRating by remember {
        mutableStateOf("5")
    }

    var comment by remember {
        mutableStateOf("")
    }

    var selectedStatus by remember {
        mutableStateOf(GameStatus.TO_PLAY)
    }

    var statusMenuExpanded by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val currentDate = remember {
        Calendar.getInstance()
    }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                purchaseDateInMilliseconds = selectedDate.timeInMillis
                purchaseDate = dateFormatter.format(selectedDate.time)
                errorMessage = null
            },
            currentDate.get(Calendar.YEAR),
            currentDate.get(Calendar.MONTH),
            currentDate.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ajouter à la collection",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = game.name,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "${game.platform} • ${game.edition}"
        )

        Text(
            text = "Éditeur : ${game.publisher}"
        )

        OutlinedButton(
            onClick = {
                datePickerDialog.show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (purchaseDate.isBlank()) {
                    "Choisir la date d'achat"
                } else {
                    "Date d'achat : $purchaseDate"
                }
            )
        }

        Text(
            text = "La date d'achat ne peut pas dépasser la date du jour.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = purchasePrice,
            onValueChange = { newValue ->
                val filteredValue = newValue.filter { character ->
                    character.isDigit() ||
                            character == ',' ||
                            character == '.'
                }

                val separatorCount = filteredValue.count { character ->
                    character == ',' || character == '.'
                }

                if (separatorCount <= 1) {
                    purchasePrice = filteredValue
                }

                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = "Prix payé")
            },
            suffix = {
                Text(text = "€")
            },
            supportingText = {
                Text(text = "Le prix doit être supérieur ou égal à 0 €.")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    statusMenuExpanded = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Statut : ${selectedStatus.label}"
                )
            }

            DropdownMenu(
                expanded = statusMenuExpanded,
                onDismissRequest = {
                    statusMenuExpanded = false
                }
            ) {
                GameStatus.entries.forEach { status ->
                    DropdownMenuItem(
                        text = {
                            Text(text = status.label)
                        },
                        onClick = {
                            selectedStatus = status
                            statusMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = personalRating,
            onValueChange = { newValue ->
                val filteredValue = newValue.filter { character ->
                    character.isDigit()
                }

                if (filteredValue.length <= 1) {
                    personalRating = filteredValue
                }

                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = "Note personnelle")
            },
            supportingText = {
                Text(text = "La note doit être comprise entre 1 et 5.")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = comment,
            onValueChange = { newValue ->
                if (newValue.length <= 500) {
                    comment = newValue
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = "Commentaire facultatif")
            },
            supportingText = {
                Text(text = "${comment.length}/500 caractères")
            },
            minLines = 3,
            maxLines = 6
        )

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                val normalizedPrice = purchasePrice.replace(',', '.')
                val parsedPrice = normalizedPrice.toDoubleOrNull()
                val parsedRating = personalRating.toIntOrNull()

                val todayAtMidnight = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                errorMessage = when {
                    purchaseDateInMilliseconds == null -> {
                        "Veuillez choisir une date d'achat."
                    }

                    purchaseDateInMilliseconds!! > todayAtMidnight -> {
                        "La date d'achat ne peut pas être dans le futur."
                    }

                    purchasePrice.isBlank() -> {
                        "Veuillez introduire le prix payé."
                    }

                    parsedPrice == null -> {
                        "Le prix introduit n'est pas valide."
                    }

                    parsedPrice < 0.0 -> {
                        "Le prix ne peut pas être négatif."
                    }

                    parsedPrice > 100_000.0 -> {
                        "Le prix introduit est trop élevé."
                    }

                    parsedRating == null -> {
                        "Veuillez introduire une note."
                    }

                    parsedRating !in 1..5 -> {
                        "La note doit être comprise entre 1 et 5."
                    }

                    else -> {
                        null
                    }
                }

                if (
                    errorMessage == null &&
                    parsedPrice != null &&
                    parsedRating != null
                ) {
                    vm.save(
                        CollectionEntity(
                            gameId = game.id,
                            gameName = game.name,
                            platform = game.platform,
                            edition = game.edition,
                            publisher = game.publisher,
                            purchaseDate = purchaseDate,
                            purchasePrice = parsedPrice,
                            status = selectedStatus.name,
                            personalRating = parsedRating,
                            comment = comment.trim(),
                            color = game.color
                        )
                    )

                    onSaved()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Enregistrer dans ma collection")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Annuler")
        }
    }

}