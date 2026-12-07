package com.gamevault.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.viewmodel.GameVaultViewModel

@Composable
fun DetailScreen(id: Int, vm: GameVaultViewModel, onBack: () -> Unit, onAdd: (Int) -> Unit) {
    val g = vm.getGame(id) ?: return; Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(g.color), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.SportsEsports, null, Modifier.size(88.dp)) }; Text(
        g.name,
        style = MaterialTheme.typography.headlineLarge
    ); Text("${g.platform} • ${g.genre} • ${g.releaseYear}"); Text(g.description); Text("Éditeur : ${g.publisher}"); Button(
        { onAdd(g.id) },
        Modifier.fillMaxWidth()
    ) { Text("Ajouter à ma collection") }; OutlinedButton(
        onBack,
        Modifier.fillMaxWidth()
    ) { Text("Retour") }
    }
}
