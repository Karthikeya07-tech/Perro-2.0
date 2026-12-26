package com.example.perro20.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SirenaColorScheme = lightColorScheme(
    primary = SirenaMaroon,
    onPrimary = SirenaWhite,
    secondary = SirenaBlack,
    onSecondary = SirenaWhite,
    tertiary = SirenaRed,
    onTertiary = SirenaWhite,
    background = SirenaWhite,
    onBackground = SirenaInk,
    surface = SirenaWhite,
    onSurface = SirenaInk,
    surfaceVariant = Color(0xFFF4F4F4),
    onSurfaceVariant = SirenaMuted,
    outline = SirenaLine
)

@Composable
fun Perro20Theme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = SirenaColorScheme,
        typography = Typography,
        content = content
    )
}
