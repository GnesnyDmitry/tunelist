package dev.gnesny.tunelist.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand: warm "tangerine" accent on paper (light) or ink (dark) neutrals with a violet undertone.
private val Tangerine = Color(0xFFFF6A3D)
private val TangerineDeep = Color(0xFFC8431B)
private val Lilac = Color(0xFFB9A8FF)
private val Indigo = Color(0xFF5B48C9)
private val Mint = Color(0xFF6ED8B6)
private val Teal = Color(0xFF13806A)

internal val LightColors = lightColorScheme(
    primary = TangerineDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCCF),
    onPrimaryContainer = Color(0xFF3B0D00),
    secondary = Indigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6DEFF),
    onSecondaryContainer = Color(0xFF1B0B5E),
    tertiary = Teal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC5F3E3),
    onTertiaryContainer = Color(0xFF002118),
    background = Color(0xFFFBF7F2),
    onBackground = Color(0xFF1C1A21),
    surface = Color(0xFFFBF7F2),
    onSurface = Color(0xFF1C1A21),
    surfaceVariant = Color(0xFFEDE6DE),
    onSurfaceVariant = Color(0xFF5F5862),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F1EB),
    surfaceContainer = Color(0xFFF1EBE4),
    surfaceContainerHigh = Color(0xFFEBE4DC),
    surfaceContainerHighest = Color(0xFFE4DCD3),
    outline = Color(0xFF8E8690),
    outlineVariant = Color(0xFFD9D0C8),
    error = Color(0xFFBA1A1A),
    inverseSurface = Color(0xFF2B2830),
    inverseOnSurface = Color(0xFFF5EFF4),
    inversePrimary = Tangerine,
)

internal val DarkColors = darkColorScheme(
    primary = Tangerine,
    onPrimary = Color(0xFF2A0A00),
    primaryContainer = Color(0xFF7A2A0E),
    onPrimaryContainer = Color(0xFFFFDCCF),
    secondary = Lilac,
    onSecondary = Color(0xFF26136E),
    secondaryContainer = Color(0xFF3D2E8A),
    onSecondaryContainer = Color(0xFFE6DEFF),
    tertiary = Mint,
    onTertiary = Color(0xFF00382A),
    tertiaryContainer = Color(0xFF0F5243),
    onTertiaryContainer = Color(0xFFC5F3E3),
    background = Color(0xFF0F0E13),
    onBackground = Color(0xFFEDE7EE),
    surface = Color(0xFF0F0E13),
    onSurface = Color(0xFFEDE7EE),
    surfaceVariant = Color(0xFF2A2731),
    onSurfaceVariant = Color(0xFFB4ACB8),
    surfaceContainerLowest = Color(0xFF0A090D),
    surfaceContainerLow = Color(0xFF15131A),
    surfaceContainer = Color(0xFF1A1820),
    surfaceContainerHigh = Color(0xFF232029),
    surfaceContainerHighest = Color(0xFF2D2A34),
    outline = Color(0xFF7E7784),
    outlineVariant = Color(0xFF39353F),
    error = Color(0xFFFFB4AB),
    inverseSurface = Color(0xFFEDE7EE),
    inverseOnSurface = Color(0xFF2B2830),
    inversePrimary = TangerineDeep,
)
