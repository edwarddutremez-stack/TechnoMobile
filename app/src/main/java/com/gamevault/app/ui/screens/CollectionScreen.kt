package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun CollectionScreen(vm: GameVaultViewModel) {
    val all by vm.collection.collectAsStateWithLifecycle();
    val shown = all.filter {
        vm.collectionSearch.isBlank() || it.gameName.contains(
            vm.collectionSearch,
            true
        ) || it.platform.contains(vm.collectionSearch, true)
    }; Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Ma collection",
            style = MaterialTheme.typography.headlineMedium
        ); OutlinedTextField(
        vm.collectionSearch,
        vm::updateCollectionSearch,
        Modifier.fillMaxWidth(),
        label = { Text("Filtrer par nom ou plateforme") }); Text(
        "${shown.size} jeu(x) • Total : ${
            "%.2f".format(
                shown.sumOf { it.purchasePrice })
        } €"
    ); LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            shown,
            key = { it.gameId }) { e ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp)) {
                    Column(
                        Modifier.weight(
                            1f
                        )
                    ) {
                        Text(
                            e.gameName,
                            style = MaterialTheme.typography.titleMedium
                        ); Text("${e.platform} • ${e.status}"); Text("${e.purchaseDate} • ${e.purchasePrice} €")
                    }; IconButton({ vm.remove(e.gameId) }) {
                    Icon(
                        Icons.Default.Delete,
                        "Supprimer"
                    )
                }
                }
            }
        }
    }
    }
}
