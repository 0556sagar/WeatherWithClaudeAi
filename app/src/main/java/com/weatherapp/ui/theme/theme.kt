package com.weatherapp.ui.theme

import android.app.Activity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00D4FF),
    primaryContainer = Color(0xFF001F33),
    secondary = Color(0xFF00FFB3),
    secondaryContainer = Color(0xFF003326),
    tertiary = Color(0xFFFFD600),
    tertiaryContainer = Color(0xFF332B00),
    surface = Color(0xFF0A0E17),
    surfaceVariant = Color(0xFF141A2A),
    background = Color(0xFF05080F),
    onPrimary = Color(0xFF00101A),
    onPrimaryContainer = Color(0xFFB3E5FC),
    onSecondary = Color(0xFF002016),
    onSecondaryContainer = Color(0xFF69F0AE),
    onTertiary = Color(0xFF1F1A00),
    onTertiaryContainer = Color(0xFFFFEB3B),
    onSurface = Color(0xFFE8ECF4),
    onSurfaceVariant = Color(0xFFB0B8D0),
    outline = Color(0xFF2A344A),
    outlineVariant = Color(0xFF1E273A),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE8ECF4),
    inverseOnSurface = Color(0xFF0A0E17),
    inversePrimary = Color(0xFF006B8A),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006B8A),
    primaryContainer = Color(0xFFB3E5FC),
    secondary = Color(0xFF006D5B),
    secondaryContainer = Color(0xFF69F0AE),
    tertiary = Color(0xFF8C6D00),
    tertiaryContainer = Color(0xFFFFEB3B),
    surface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFFE0E7EF),
    background = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF002033),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF002016),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF2E2600),
    onSurface = Color(0xFF0A0E17),
    onSurfaceVariant = Color(0xFF3A4256),
    outline = Color(0xFF6F788C),
    outlineVariant = Color(0xFFB0B8D0),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF0A0E17),
    inverseOnSurface = Color(0xFFE8ECF4),
    inversePrimary = Color(0xFF00D4FF),
)

@Composable
fun WeatherAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    // "view.window" ki koi property nahi hoti — android.view.View ke paas window kabhi nahi hota,
    // Window sirf hosting Activity se milti hai, isliye view.context ko Activity me cast karte hain.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val windowInsetsController = WindowCompat.getInsetsController(window, view)
                windowInsetsController.isAppearanceLightStatusBars = !darkTheme
                windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

object Typography {
    val displayLarge = androidx.compose.material3.Typography().displayLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W900,
        letterSpacing = (-1.5).sp
    )
    val displayMedium = androidx.compose.material3.Typography().displayMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W800,
        letterSpacing = (-0.5).sp
    )
    val headlineLarge = androidx.compose.material3.Typography().headlineLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W700
    )
    val headlineMedium = androidx.compose.material3.Typography().headlineMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600
    )
    val titleLarge = androidx.compose.material3.Typography().titleLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600
    )
    val titleMedium = androidx.compose.material3.Typography().titleMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W500
    )
    val bodyLarge = androidx.compose.material3.Typography().bodyLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400
    )
    val bodyMedium = androidx.compose.material3.Typography().bodyMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W400
    )
    val labelLarge = androidx.compose.material3.Typography().labelLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.W600
    )
}

object Shapes {
    val extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    val small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    val medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    val large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    val extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
    val full = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
}
