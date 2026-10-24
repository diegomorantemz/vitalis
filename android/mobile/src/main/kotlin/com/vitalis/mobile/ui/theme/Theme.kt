package com.vitalis.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Sage = Color(0xFF4F7D6A)
private val SageContainer = Color(0xFFD4EADF)
private val Midnight = Color(0xFF1F3A4D)
private val Surface = Color(0xFFF6F8F7)
private val Alert = Color(0xFFB3261E)

private val VitalisColors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = Midnight,
    secondary = Midnight,
    onSecondary = Color.White,
    background = Surface,
    surface = Color.White,
    error = Alert,
)

@Composable
fun VitalisTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VitalisColors, content = content)
}
