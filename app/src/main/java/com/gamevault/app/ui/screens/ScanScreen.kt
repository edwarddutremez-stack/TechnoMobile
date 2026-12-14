package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.components.GameCard
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

@Composable
fun ScanScreen(
    vm: GameVaultViewModel,
    onOpen: (Int) -> Unit
){
    var code by remember { mutableStateOf("") }
    var hasSearched by remember { mutableStateOf(false) }
    val contexte = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Scan a game",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = code,
            onValueChange = {code = it},
            modifier = Modifier.fillMaxWidth(),
            label = {Text("Barcode (12 or 13 digits)")},
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (code.isNotEmpty()){
                    IconButton(
                        onClick = {code = ""}
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null
                        )
                    }
                }
            }
        )


        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                vm.searchByBarcode(code.filter { it.isDigit() })
                hasSearched = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = code.isNotEmpty()
        ) {
            Text("Search")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val scanner = GmsBarcodeScanning.getClient(contexte) // get scanner
                scanner.startScan() // open camera
                    .addOnSuccessListener { barcode ->
                        val scanned = barcode.rawValue
                        if (scanned != null){
                            code = scanned
                            hasSearched = true
                            vm.searchByBarcode(code)
                        }
                    }
            }
        ) {
            Text("Scan a barcode")
        }

        Spacer(modifier = Modifier.height(10.dp))

        when{
            !hasSearched -> {
                Text("Scan or enter a barcode")
            }
            vm.isScanLoading ->{
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ){
                    CircularProgressIndicator()
                }
            }
            !vm.scanError.isNullOrEmpty() -> {
                Text(
                    text = vm.scanError?: "Error while loading the game. Please try again later.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            vm.scanResults.isEmpty() -> {
                Text(
                    text = "No game found for this barcode ($code)",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = vm.scanResults,
                        key = {it.id}
                    ){ game ->
                        GameCard(game) {
                            onOpen(game.id)
                        }

                    }
                }
            }

        }

    }
}