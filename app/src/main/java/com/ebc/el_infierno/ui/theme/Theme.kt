package com.ebc.el_infierno.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresElInfierno = darkColorScheme(
    primary = NaranjaInfierno,
    onPrimary = Color.White,
    secondary = NaranjaInfierno,
    background = FondoInfierno,
    onBackground = TextoInfierno,
    surface = SuperficieInfierno,
    onSurface = TextoInfierno,
    onSurfaceVariant = TextoSecundario
)

@Composable
fun ElInfiernoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColoresElInfierno,
        typography = Typography,
        content = content
    )
}
