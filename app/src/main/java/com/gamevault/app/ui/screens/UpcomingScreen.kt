package com.gamevault.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
@Composable fun UpcomingScreen(vm:GameVaultViewModel){Column(Modifier.fillMaxSize().padding(16.dp)){Text("Prochaines sorties",style=MaterialTheme.typography.headlineMedium);LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){items(vm.upcoming,key={it.id}){g->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(14.dp)){Text(g.name,style=MaterialTheme.typography.titleMedium);Text(g.releaseDate);Text("${g.platform} • ${g.publisher}")}}}}}}
