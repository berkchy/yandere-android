package app.yande.re.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color.White,
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F)
)

/**
 * Metrolist-inspired deep warm dark neutrals: near-black warm background
 * with layered tonal containers above it, so cards/header/nav separate by
 * tone instead of borders or elevation. Applied to the non-dynamic dark
 * scheme and overlaid on dynamic dark schemes (primary/secondary hues from
 * Material You are kept, only the neutral surfaces are deepened).
 */
private val DarkBackground = Color(0xFF100E0C)
private val DarkContainerLowest = Color(0xFF0B0908)
private val DarkContainerLow = Color(0xFF171412)
private val DarkContainer = Color(0xFF1D1A17)
private val DarkContainerHighTone = Color(0xFF26221E)
private val DarkContainerHighestTone = Color(0xFF332E29)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    background = DarkBackground,
    onBackground = Color(0xFFE6E1E5),
    surface = DarkBackground,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = DarkContainerHighestTone,
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = DarkContainerLowest,
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHighTone,
    surfaceContainerHighest = DarkContainerHighestTone
)

@Composable
fun YandereTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    // Deepen only the neutral surfaces of dynamic dark schemes; the
    // Material You primary/secondary/tertiary hues stay untouched.
    val colorScheme = if (darkTheme) {
        baseScheme.copy(
            background = DarkBackground,
            surface = DarkBackground,
            surfaceVariant = DarkContainerHighestTone,
            surfaceContainerLowest = DarkContainerLowest,
            surfaceContainerLow = DarkContainerLow,
            surfaceContainer = DarkContainer,
            surfaceContainerHigh = DarkContainerHighTone,
            surfaceContainerHighest = DarkContainerHighestTone
        )
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
