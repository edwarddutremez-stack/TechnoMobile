package com.gamevault.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gamevault.app.data.local.CollectionEntity
import com.gamevault.app.domain.model.GameStatus
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    // Extract the available platforms returned by RAWG.
    val availablePlatforms = remember(game.platform) {
        game.platform.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .sorted()
            .ifEmpty { listOf("Unknown") }
    }

    var selectedPlatform by rememberSaveable(id) {
        mutableStateOf(
            availablePlatforms.singleOrNull().orEmpty()
        )
    }

    var purchaseDate by rememberSaveable {
        mutableStateOf("")
    }

    var purchaseDateInMilliseconds by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var purchasePrice by rememberSaveable {
        mutableStateOf("")
    }

    var personalRating by rememberSaveable {
        mutableStateOf("5")
    }

    var comment by rememberSaveable {
        mutableStateOf("")
    }

    var selectedStatus by rememberSaveable {
        mutableStateOf(GameStatus.TO_PLAY)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var showConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    fun openDatePicker() {
        val currentDate = Calendar.getInstance()

        purchaseDateInMilliseconds?.let {
            currentDate.timeInMillis = it
        }

        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->

                val selectedDate = Calendar.getInstance().apply {
                    clear()
                    set(year, month, dayOfMonth)
                }

                purchaseDateInMilliseconds = selectedDate.timeInMillis
                purchaseDate = dateFormatter.format(selectedDate.time)
                errorMessage = null
            },
            currentDate.get(Calendar.YEAR),
            currentDate.get(Calendar.MONTH),
            currentDate.get(Calendar.DAY_OF_MONTH)
        )

        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Add to collection",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = game.name,
            style = MaterialTheme.typography.titleLarge
        )

        Text("Edition: ${game.edition}")
        Text("Publisher: ${game.publisher}")

        // Select the platform on which the game is owned.
        SelectionMenu(
            label = "Platform",
            selectedValue = selectedPlatform,
            options = availablePlatforms,
            onSelect = {
                selectedPlatform = it
                errorMessage = null
            }
        )

        OutlinedButton(
            onClick = { openDatePicker() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (purchaseDate.isBlank()) {
                    "Choose the purchase date"
                } else {
                    "Purchase date: $purchaseDate"
                }
            )
        }

        Text(
            text = "The purchase date cannot be after today.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = purchasePrice,
            onValueChange = { value ->
                val filtered = value.filter {
                    it.isDigit() || it == ',' || it == '.'
                }

                if (filtered.count { it == ',' || it == '.' } <= 1) {
                    purchasePrice = filtered
                }

                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Price paid") },
            suffix = { Text("€") },
            supportingText = {
                Text("The price must be 0 € or more.")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true
        )

        SelectionMenu(
            label = "Status",
            selectedValue = selectedStatus.label,
            options = GameStatus.entries.map { it.label },
            onSelect = { value ->
                selectedStatus = GameStatus.entries.first {
                    it.label == value
                }
            }
        )

        OutlinedTextField(
            value = personalRating,
            onValueChange = { value ->
                val filtered = value.filter { it.isDigit() }

                if (filtered.length <= 1) {
                    personalRating = filtered
                }

                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Personal rating") },
            supportingText = {
                Text("The rating must be between 1 and 5.")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        OutlinedTextField(
            value = comment,
            onValueChange = {
                if (it.length <= 500) {
                    comment = it
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Optional comment") },
            supportingText = {
                Text("${comment.length}/500 characters")
            },
            minLines = 3,
            maxLines = 6
        )

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Validate the form before opening the confirmation dialog.
        Button(
            onClick = {
                val parsedPrice = purchasePrice
                    .replace(',', '.')
                    .toDoubleOrNull()

                val parsedRating = personalRating.toIntOrNull()

                val todayAtMidnight = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                errorMessage = when {
                    selectedPlatform !in availablePlatforms ->
                        "Please select a platform."

                    purchaseDateInMilliseconds == null ->
                        "Please choose a purchase date."

                    purchaseDateInMilliseconds!! > todayAtMidnight ->
                        "The purchase date cannot be in the future."

                    purchasePrice.isBlank() ->
                        "Please enter the price paid."

                    parsedPrice == null || !parsedPrice.isFinite() ->
                        "The price entered is not valid."

                    parsedPrice < 0.0 ->
                        "The price cannot be negative."

                    parsedPrice > 100_000.0 ->
                        "The price entered is too high."

                    parsedRating == null || parsedRating !in 1..5 ->
                        "The rating must be between 1 and 5."

                    else -> null
                }

                if (errorMessage == null) {
                    showConfirmation = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save to my collection")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }

    if (showConfirmation) {
        val parsedPrice = purchasePrice
            .replace(',', '.')
            .toDoubleOrNull()

        val parsedRating = personalRating.toIntOrNull()

        if (
            parsedPrice != null &&
            parsedRating != null &&
            selectedPlatform in availablePlatforms
        ) {
            val entry = CollectionEntity(
                gameId = game.id,
                gameName = game.name,
                platform = selectedPlatform,
                edition = game.edition,
                publisher = game.publisher,
                purchaseDate = purchaseDate,
                purchasePrice = parsedPrice,
                status = selectedStatus.name,
                personalRating = parsedRating,
                comment = comment.trim(),
                color = game.color
            )

            AddConfirmationDialog(
                entry = entry,
                statusLabel = selectedStatus.label,
                onDismiss = {
                    showConfirmation = false
                },
                onConfirm = {
                    showConfirmation = false
                    vm.save(entry)
                    onSaved()
                }
            )
        }
    }
}

// Reusable dropdown menu for selecting a form value.
@Composable
private fun SelectionMenu(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (selectedValue.isBlank()) {
                    "Choose a platform"
                } else {
                    "$label: $selectedValue"
                },
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Display the game information before saving it.
@Composable
private fun AddConfirmationDialog(
    entry: CollectionEntity,
    statusLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val formattedPrice = NumberFormat
        .getCurrencyInstance(Locale("fr", "BE"))
        .format(entry.purchasePrice)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.VideoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Confirm")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = entry.gameName,
                    style = MaterialTheme.typography.titleLarge
                )

                Text("Please check the information before confirming.")

                HorizontalDivider()

                SummaryItem("Platform", entry.platform)
                SummaryItem("Edition", entry.edition)
                SummaryItem("Publisher", entry.publisher)
                SummaryItem("Purchase date", entry.purchaseDate)
                SummaryItem("Price paid", formattedPrice)
                SummaryItem("Status", statusLabel)
                SummaryItem("Personal rating", "${entry.personalRating}/5")

                SummaryItem(
                    "Comment",
                    entry.comment.ifBlank { "No comment" }
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Edit")
            }
        }
    )
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}