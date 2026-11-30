package com.example.meuacervo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Verde80,
    onPrimary = Color(0xFF00391F),
    primaryContainer = VerdeEscuroContainer,
    onPrimaryContainer = VerdeClaroContainer,
    secondary = VerdeAcinzentado80,
    tertiary = Marrom80
)

private val LightColorScheme = lightColorScheme(
    primary = Verde40,
    primaryContainer = VerdeClaroContainer,
    onPrimaryContainer = VerdeEscuroContainer,
    secondary = VerdeAcinzentado40,
    tertiary = Marrom40
)

@Composable
fun MeuAcervoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
