package com.malubifrost.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B63E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF083E8C),
    secondary = Color(0xFF7C5CF6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7DEFF),
    tertiary = Color(0xFF00A896),
    onTertiary = Color.White,
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    onSurfaceVariant = Color(0xFF5B616E),
    surfaceVariant = Color(0xFFE8EDF6),
    outline = Color(0xFFB8C2D4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EC5FF),
    onPrimary = Color(0xFF083E8C),
    primaryContainer = Color(0xFF0B4A9E),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = Color(0xFFC4B0FF),
    onSecondary = Color(0xFF37218A),
    secondaryContainer = Color(0xFF2E2370),
    tertiary = Color(0xFF7BD9CB),
    onTertiary = Color(0xFF003833),
    background = Color(0xFF0E1218),
    onBackground = Color(0xFFE3E7EE),
    surface = Color(0xFF161B23),
    onSurface = Color(0xFFE3E7EE),
    onSurfaceVariant = Color(0xFFA9B2C0),
    surfaceVariant = Color(0xFF262D38),
    outline = Color(0xFF4A5568)
)

private val MaluShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MaluTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = MaluShapes,
        content = content
    )
}
