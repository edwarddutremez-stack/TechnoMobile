package com.gamevault.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = darkColorScheme(
    primary = Color(0xFFE53935),
    secondary = Color(0xFFFF6B6B),
    background = Color(0xFF0B0B0F),
    surface = Color(0xFF18181F),
    surfaceVariant = Color(0xFF302D35)
)

@Composable
fun GameVaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}
