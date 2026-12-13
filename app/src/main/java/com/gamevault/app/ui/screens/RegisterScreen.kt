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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RegisterScreen(
    onCreated: () -> Unit,
    onBack: () -> Unit
) {

    // Save the username when the screen is recreated.
    var username by rememberSaveable {
        mutableStateOf("")
    }

    // Save the email address when the screen is recreated.
    var email by rememberSaveable {
        mutableStateOf("")
    }

    // Keep the password in memory only.
    var password by androidx.compose.runtime.remember {
        mutableStateOf("")
    }

    // Save the validation error message.
    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Créer un compte",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nom d'utilisateur")
            },
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Adresse e-mail")
            },
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Mot de passe")
            },
            visualTransformation = PasswordVisualTransformation(),
            supportingText = {
                Text("6 caractères minimum")
            },
            singleLine = true
        )

        errorMessage?.let { message ->

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {

                errorMessage = when {

                    username.isBlank() -> {
                        "Le nom d'utilisateur est obligatoire."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches() -> {
                        "Veuillez introduire une adresse e-mail valide."
                    }

                    password.length < 6 -> {
                        "Le mot de passe doit contenir au moins 6 caractères."
                    }

                    else -> {
                        onCreated()
                        null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Créer mon compte")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retour")
        }
    }
}