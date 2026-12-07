package com.gamevault.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun ProfileScreen(onLogout:()->Unit){Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text("Profil",style=MaterialTheme.typography.headlineMedium);Text("Compte local de démonstration");Button(onLogout,Modifier.fillMaxWidth()){Text("Se déconnecter")}}}
