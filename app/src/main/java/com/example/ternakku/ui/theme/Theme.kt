package com.example.ternakku.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val TernakColorScheme = lightColorScheme(

    primary = TernakGreen,
    onPrimary = TernakWhite,

    primaryContainer = TernakLightGreen,
    onPrimaryContainer = TernakDarkGreen,

    secondary = TernakGreen,
    secondaryContainer = TernakLightGreen,

    background = TernakBackground,
    onBackground = TernakDarkGreen,

    surface = TernakWhite,
    onSurface = TernakDarkGreen,

    outline = TernakOutline,
    error = TernakError
)

@Composable
fun TernakKUTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = Typography,
        content = content
    )
}