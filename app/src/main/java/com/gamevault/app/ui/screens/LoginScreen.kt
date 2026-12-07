package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Boolean,
    onSuccess: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit
) {
    var email by remember { mutableStateOf("") };
    var password by remember { mutableStateOf("") };
    var error by remember { mutableStateOf<String?>(null) }; Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp), verticalArrangement = Arrangement.Center
    ) {
        Text("GameVault", style = MaterialTheme.typography.headlineLarge); Text(
        "Connexion",
        style = MaterialTheme.typography.headlineMedium
    ); Spacer(Modifier.height(20.dp)); OutlinedTextField(
        email,
        { email = it; error = null },
        Modifier.fillMaxWidth(),
        label = { Text("Adresse e-mail") }); Spacer(Modifier.height(10.dp)); OutlinedTextField(
        password,
        { password = it; error = null },
        Modifier.fillMaxWidth(),
        label = { Text("Mot de passe") },
        visualTransformation = PasswordVisualTransformation()
    ); error?.let {
        Text(
            it,
            color = MaterialTheme.colorScheme.error
        )
    }; Spacer(Modifier.height(16.dp)); Button({
        error = when {
            !email.contains("@") -> "L'adresse e-mail doit contenir un @."; password.length < 6 -> "Le mot de passe doit contenir au moins 6 caractères."; !onLogin(
                email,
                password
            ) -> "Connexion impossible."; else -> {
                onSuccess(); null
            }
        }
    }, Modifier.fillMaxWidth()) { Text("Se connecter") }; TextButton(
        onRegister,
        Modifier.fillMaxWidth()
    ) { Text("Créer un compte") }; OutlinedButton(
        onGuest,
        Modifier.fillMaxWidth()
    ) { Text("Continuer comme invité") }
    }
}
