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
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.components.GameCard
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun ScanScreen(
    vm: GameVaultViewModel,
    onOpen: (Int) -> Unit
){
    var code by remember { mutableStateOf("") }
    var hasSearched by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Scanner un jeu",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = code,
            onValueChange = {code = it},
            modifier = Modifier.fillMaxWidth(),
            label = {Text("Code-barres (12 ou 13 chiffres)")},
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
            Text("Recherche jeu")
        }

        Spacer(modifier = Modifier.height(10.dp))

        when{
            !hasSearched -> {
                Text("Scannez ou entrez un code-barre")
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
                    text = vm.scanError?: "Erreur lors du chargement de votre jeu. Veuillez réessayer ultérieurement",
                    color = MaterialTheme.colorScheme.error
                )
            }
            vm.scanResults.isEmpty() -> {
                Text(
                    text = "Aucun jeu trouvé pour ce code barre ($code)",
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