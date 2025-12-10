package com.boris.mozzart.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val DarkSurface = Color(0xFF16181A)

val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF16181A),
    surface = DarkSurface,
    secondaryContainer = Color(0xFF111314),
    primaryContainer = Color(0xFFFFC500),
    onPrimaryContainer = Color.Black,
    surfaceVariant = Color(0xFF282D2F),
    onBackground = Color.White,
    onSurface = Color.White,
)

val LightColorScheme = lightColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    secondaryContainer = Color(0xFF111314),
    background = Color(0xFF16181A),
    surface = DarkSurface,
    primaryContainer = Color(0xFFFFC500),
    onPrimaryContainer = Color.Black,
    surfaceVariant = Color(0xFF282D2F),
    onBackground = Color.White,
    onSurface = Color.White,
)


/* Other default colors to override
background = Color(0xFFFFFBFE),
surface = Color(0xFFFFFBFE),
onPrimary = Color.White,
onSecondary = Color.White,
onTertiary = Color.White,
onBackground = Color(0xFF1C1B1F),
onSurface = Color(0xFF1C1B1F),
*/
