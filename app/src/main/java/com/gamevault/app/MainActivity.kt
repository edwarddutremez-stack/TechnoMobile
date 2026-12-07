package com.gamevault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.gamevault.app.ui.navigation.GameVaultApp
import com.gamevault.app.ui.theme.GameVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); setContent { GameVaultTheme { GameVaultApp() } }
    }
}
