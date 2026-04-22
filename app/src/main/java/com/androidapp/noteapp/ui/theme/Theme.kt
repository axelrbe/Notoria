package com.androidapp.noteapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppTheme(val text: String, val color: Color) {
    SYSTEM("Système", Color(0xFF212121)), // Noir Charbon (Neutre & Moderne)
    DARK("Sombre", Color(0xFF121212)),   // Noir Profond (Standard Dark Mode)
    LIGHT("Lumière", Color(0xFFFFFFFF)),  // Blanc Pur (Standard Light Mode)
    OCEAN("Océan", Color(0xFF007AFF)),  // Bleu Tech (Style iOS / Messenger)
    GOLD("Or", Color(0xFFFFD700)),   // Or Élégant (Luxe & Sobriété)
    FOREST("Forêt", Color(0xFF2E7D32)), // Vert Profond (Nature & Calme)
    BERRY("Baie", Color(0xFFC2185B)),  // Framboise Intense (Vibrant mais chic)
    SLATE("Ardoise", Color(0xFF607D8B))   // Gris Bleu (Professionnel & Minimaliste)
}

// --- Default System Theme (Neutral Monochrome) ---
private val LightColors = lightColorScheme(
    primary = Color(0xFF212121),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E0E0),
    onPrimaryContainer = Color(0xFF121212),
    secondary = Color(0xFF757575),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEEEEEE),
    onSecondaryContainer = Color(0xFF424242),
    tertiary = Color(0xFF616161),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5F5F5),
    outline = Color(0xFFBDBDBD)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFEEEEEE),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF424242),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFBDBDBD),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF616161),
    onSecondaryContainer = Color(0xFFEEEEEE),
    tertiary = Color(0xFF9E9E9E),
    background = Color(0xFF121212),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E1E1E),
    outline = Color(0xFF757575)
)

val OceanLightColors = lightColorScheme(
    primary = Color(0xFF007AFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color(0xFF0D47A1),
    secondary = Color(0xFF00B0FF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1F5FE),
    onSecondaryContainer = Color(0xFF01579B),
    tertiary = Color(0xFF0288D1),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5F9FF),
    outline = Color(0xFF90CAF9)
)

val OceanDarkColors = darkColorScheme(
    primary = Color(0xFF448AFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1565C0),
    onPrimaryContainer = Color(0xFFE3F2FD),
    secondary = Color(0xFF40C4FF),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0277BD),
    onSecondaryContainer = Color(0xFFE1F5FE),
    tertiary = Color(0xFF29B6F6),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFFE6EDF3),
    onSurface = Color(0xFF161B22),
    outline = Color(0xFF30363D)
)

val GoldLightColors = lightColorScheme(
    primary = Color(0xFFC0A16B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7F2E8),
    onPrimaryContainer = Color(0xFF3E2723),
    secondary = Color(0xFFA67B5B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFEBE9),
    onSecondaryContainer = Color(0xFF4E342E),
    tertiary = Color(0xFF8D6E63),
    background = Color(0xFFFFFEFA),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFFDFCF5),
    outline = Color(0xFFD7CCC8)
)

val GoldDarkColors = darkColorScheme(
    primary = Color(0xFFFFD54F),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF5D4037),
    onPrimaryContainer = Color(0xFFFFECB3),
    secondary = Color(0xFFFFCA28),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4E342E),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFFFFB300),
    background = Color(0xFF121212),
    onBackground = Color(0xFFECEFF1),
    surface = Color(0xFFECEFF1),
    onSurface = Color(0xFF1F1B16),
    outline = Color(0xFF795548)
)

val ForestLightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F5E9),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF43A047),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F8E9),
    onSecondaryContainer = Color(0xFF33691E),
    tertiary = Color(0xFF1B5E20),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF1F8E9),
    outline = Color(0xFFA5D6A7)
)

val ForestDarkColors = darkColorScheme(
    primary = Color(0xFF66BB6A),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF0F5017),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFF81C784),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF33691E),
    onSecondaryContainer = Color(0xFFDCEDC8),
    tertiary = Color(0xFF4CAF50),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8F5E9),
    surface = Color(0xFFE8F5E9),
    onSurface = Color(0xFF141E14),
    outline = Color(0xFF2E7D32)
)

val SlateLightColors = lightColorScheme(
    primary = Color(0xFF455A64),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECEFF1),
    onPrimaryContainer = Color(0xFF263238),
    secondary = Color(0xFF607D8B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFD8DC),
    onSecondaryContainer = Color(0xFF37474F),
    tertiary = Color(0xFF546E7A),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF212121),
    surface = Color(0xFF212121),
    onSurface = Color(0xFFF5F5F5),
    outline = Color(0xFFB0BEC5)
)

val SlateDarkColors = darkColorScheme(
    primary = Color(0xFF90A4AE),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF37474F),
    onPrimaryContainer = Color(0xFFCFD8DC),
    secondary = Color(0xFFB0BEC5),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF455A64),
    onSecondaryContainer = Color(0xFFECEFF1),
    tertiary = Color(0xFF78909C),
    background = Color(0xFF121212),
    onBackground = Color(0xFFECEFF1),
    surface = Color(0xFFECEFF1),
    onSurface = Color(0xFF1C2226),
    outline = Color(0xFF546E7A)
)

val BerryLightColors = lightColorScheme(
    primary = Color(0xFFC2185B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE4EC),
    onPrimaryContainer = Color(0xFF880E4F),
    secondary = Color(0xFFD81B60),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8BBD0),
    onSecondaryContainer = Color(0xFFAD1457),
    tertiary = Color(0xFFE91E63),
    background = Color(0xFFFFF8FA),
    onBackground = Color(0xFF1F1A1C),
    surface = Color(0xFF1F1A1C),
    onSurface = Color(0xFFFFF0F5),
    outline = Color(0xFFF48FB1)
)

val BerryDarkColors = darkColorScheme(
    primary = Color(0xFFF48FB1),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF971F5D),
    onPrimaryContainer = Color(0xFFFCE4EC),
    secondary = Color(0xFFF06292),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFAD1457),
    onSecondaryContainer = Color(0xFFF8BBD0),
    tertiary = Color(0xFFEC407A),
    background = Color(0xFF1A1114),
    onBackground = Color(0xFFFCE4EC),
    surface = Color(0xFFFCE4EC),
    onSurface = Color(0xFF23171B),
    outline = Color(0xFFC2185B)
)

@Composable
fun NoteAppTheme(
    appTheme: AppTheme,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when (appTheme) {
        AppTheme.OCEAN -> if (darkTheme) OceanDarkColors else OceanLightColors
        AppTheme.GOLD -> if (darkTheme) GoldDarkColors else GoldLightColors
        AppTheme.FOREST -> if (darkTheme) ForestDarkColors else ForestLightColors
        AppTheme.SLATE -> if (darkTheme) SlateDarkColors else SlateLightColors
        AppTheme.BERRY -> if (darkTheme) BerryDarkColors else BerryLightColors
        AppTheme.DARK -> DarkColors
        AppTheme.LIGHT -> LightColors
        AppTheme.SYSTEM -> if (darkTheme) DarkColors else LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
