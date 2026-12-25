package com.gidaktavuk.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FarmCream = Color(0xFFFFF8E7)
val FarmAmber = Color(0xFFF59E0B)
val FarmAmberDark = Color(0xFFD97706)
val BarnRed = Color(0xFFC62828)
val MeadowGreen = Color(0xFF4CAF50)
val WoodBrown = Color(0xFF5D4037)
val SoftWhite = Color(0xFFFFFDF9)

private val FarmColorScheme = lightColorScheme(
    primary = FarmAmberDark,
    onPrimary = Color.White,
    secondary = BarnRed,
    onSecondary = Color.White,
    tertiary = MeadowGreen,
    background = FarmCream,
    onBackground = WoodBrown,
    surface = SoftWhite,
    onSurface = WoodBrown
)

@Composable
fun GidakTavukTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FarmColorScheme,
        content = content
    )
}
