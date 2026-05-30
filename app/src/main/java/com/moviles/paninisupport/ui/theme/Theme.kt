package com.moviles.paninisupport.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colorScheme = lightColorScheme(
    primary = PaniniRed,
    onPrimary = Color.White,
    secondary = PaniniYellow,
    onSecondary = Ink,
    background = SurfaceSoft,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink
)

@Composable
fun PaniniSupportTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
