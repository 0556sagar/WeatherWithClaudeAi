package com.weatherapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// Material3 ke darkColorScheme()/lightColorScheme() me "shadow" naam ka koi parameter hai hi
// nahi (M3 color roles me shadow ek defined slot nahi hai) — pehle yahan "shadow = ..." bhi
// pass ho raha tha, jo "Cannot find a parameter with this name: shadow" compile error deta tha.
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
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF0A0E17),
    inverseOnSurface = Color(0xFFE8ECF4),
    inversePrimary = Color(0xFF00D4FF),
)

// Pehle yahan "object Typography" aur "object Shapes" naam se custom helper objects the, jo
// isi file ke andar "androidx.compose.material3.Typography" aur "...Shapes" ke naam se clash
// kar rahe the. Neeche MaterialTheme() ko "typography = Typography" diya ja raha tha — Kotlin
// usi file ke custom object ko resolve kar leta hai (androidx wale type ki jagah), isliye type
// mismatch error aata tha. Ab seedhe asli androidx.compose.material3.Typography/Shapes instances
// bana rahe hain, taaki koi naam-takraav na ho.
private val AppTypography = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.material3.Typography().displayLarge.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W900,
        letterSpacing = (-1.5).sp
    ),
    displayMedium = androidx.compose.material3.Typography().displayMedium.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W800,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = androidx.compose.material3.Typography().headlineLarge.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700
    ),
    headlineMedium = androidx.compose.material3.Typography().headlineMedium.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600
    ),
    titleLarge = androidx.compose.material3.Typography().titleLarge.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600
    ),
    titleMedium = androidx.compose.material3.Typography().titleMedium.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500
    ),
    bodyLarge = androidx.compose.material3.Typography().bodyLarge.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400
    ),
    bodyMedium = androidx.compose.material3.Typography().bodyMedium.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400
    ),
    labelLarge = androidx.compose.material3.Typography().labelLarge.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600
    )
)

// androidx.compose.material3.Shapes me koi "full" slot nahi hota (sirf extraSmall..extraLarge),
// isliye purane "full = RoundedCornerShape(999.dp)" ko yahan nahi rakha — kahin use bhi nahi ho
// raha tha.
private val AppShapes = androidx.compose.material3.Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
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
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
