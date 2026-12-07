package com.gamevault.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
fun RegisterScreen(onCreated: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") };
    var email by remember { mutableStateOf("") };
    var password by remember { mutableStateOf("") };
    var error by remember { mutableStateOf<String?>(null) }; Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp), verticalArrangement = Arrangement.Center
    ) {
        Text("Créer un compte", style = MaterialTheme.typography.headlineMedium); OutlinedTextField(
        name,
        { name = it; error = null },
        Modifier.fillMaxWidth(),
        label = { Text("Nom d'utilisateur") }); OutlinedTextField(
        email,
        { email = it; error = null },
        Modifier.fillMaxWidth(),
        label = { Text("Adresse e-mail") }); OutlinedTextField(
        password,
        { password = it; error = null },
        Modifier.fillMaxWidth(),
        label = { Text("Mot de passe") },
        visualTransformation = PasswordVisualTransformation(),
        supportingText = { Text("6 caractères minimum") }); error?.let {
        Text(
            it,
            color = MaterialTheme.colorScheme.error
        )
    }; Button({
        error = when {
            name.isBlank() -> "Le nom d'utilisateur est obligatoire."; !email.contains("@") -> "L'adresse e-mail doit contenir un @."; password.length < 6 -> "Le mot de passe doit contenir au moins 6 caractères."; else -> {
                onCreated(); null
            }
        }
    }, Modifier.fillMaxWidth()) { Text("Créer mon compte") }; TextButton(
        onBack,
        Modifier.fillMaxWidth()
    ) { Text("Retour") }
    }
}
