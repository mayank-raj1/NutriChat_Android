package week11.st991708434.finalproject.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = NutriGreenDarkTheme,
    onPrimary = Color.Black,
    primaryContainer = NutriGreenDark,
    onPrimaryContainer = NutriGreenLight,
    secondary = NutriGrayLight,
    onSecondary = Color.Black,
    secondaryContainer = NutriGrayDark,
    onSecondaryContainer = NutriGrayLight,
    background = NutriBackgroundDark,
    onBackground = NutriOnBackgroundDark,
    surface = NutriSurfaceDark,
    onSurface = NutriOnBackgroundDark,
    error = NutriError,
    errorContainer = NutriErrorContainer,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NutriGreen,
    onPrimary = NutriOnPrimary,
    primaryContainer = NutriGreenContainer,
    onPrimaryContainer = NutriGreenDark,
    secondary = NutriGray,
    onSecondary = Color.White,
    secondaryContainer = NutriGrayLight,
    onSecondaryContainer = NutriGrayDark,
    background = NutriBackground,
    onBackground = NutriOnBackground,
    surface = NutriSurface,
    onSurface = NutriOnSurface,
    error = NutriError,
    errorContainer = NutriErrorContainer,
    onError = Color.White
)

@Composable
fun NutriChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
