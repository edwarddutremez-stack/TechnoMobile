package com.gamevault.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun ProtectedScreen(onLogin:()->Unit){Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center){Text("Connexion requise",style=MaterialTheme.typography.headlineMedium);Text("Connecte-toi pour utiliser ta collection ou ton profil.");Spacer(Modifier.height(16.dp));Button(onLogin,Modifier.fillMaxWidth()){Text("Se connecter")}}}
