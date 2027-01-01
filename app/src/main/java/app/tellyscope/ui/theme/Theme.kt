// SPDX-License-Identifier: GPL-3.0-only

package app.tellyscope.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Cathode design system: inspired by retro-modern CRT broadcast consoles and the Cathode logo —
 * obsidian bezel black (#0D0D10), crisp off-white chassis (#F4F4F6), and signal-orange phosphor
 * dot (#FF5430) accents.
 */
object CathodePalette {
    val Obsidian = Color(0xFF0D0D10)
    val Graphite = Color(0xFF15151A)
    val Slate = Color(0xFF1D1D24)
    val SlateHigh = Color(0xFF26262F)
    val SlateHighest = Color(0xFF30303B)
    val Hairline = Color(0xFF2E2E39)
    val OffWhite = Color(0xFFF4F4F6)
    val MutedInk = Color(0xFFA0A0B0)
    val SignalOrange = Color(0xFFFF5430)
    val SignalOrangeDark = Color(0xFFE03E1D)
    val Amber = Color(0xFFFFB547)
}

private val CathodeDark = darkColorScheme(
    primary = CathodePalette.SignalOrange,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF42180E),
    onPrimaryContainer = Color(0xFFFFD6CC),
    inversePrimary = CathodePalette.SignalOrangeDark,
    secondary = CathodePalette.OffWhite,
    onSecondary = CathodePalette.Obsidian,
    secondaryContainer = CathodePalette.SlateHigh,
    onSecondaryContainer = CathodePalette.OffWhite,
    tertiary = CathodePalette.Amber,
    onTertiary = Color(0xFF2B1900),
    tertiaryContainer = Color(0xFF3B280D),
    onTertiaryContainer = Color(0xFFFFE1B3),
    background = CathodePalette.Obsidian,
    onBackground = CathodePalette.OffWhite,
    surface = CathodePalette.Obsidian,
    onSurface = CathodePalette.OffWhite,
    surfaceVariant = CathodePalette.SlateHigh,
    onSurfaceVariant = CathodePalette.MutedInk,
    inverseSurface = CathodePalette.OffWhite,
    inverseOnSurface = CathodePalette.Obsidian,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2D0000),
    errorContainer = Color(0xFF4A1414),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF565666),
    outlineVariant = CathodePalette.Hairline,
    surfaceBright = CathodePalette.SlateHighest,
    surfaceContainer = CathodePalette.Graphite,
    surfaceContainerHigh = CathodePalette.Slate,
    surfaceContainerHighest = CathodePalette.SlateHigh,
    surfaceContainerLow = Color(0xFF111115),
    surfaceContainerLowest = Color(0xFF070709),
    surfaceDim = CathodePalette.Obsidian,
    primaryFixed = Color(0xFFFFD6CC),
    primaryFixedDim = CathodePalette.SignalOrange,
    onPrimaryFixed = Color(0xFF310D04),
    onPrimaryFixedVariant = Color(0xFFB32E12),
    secondaryFixed = CathodePalette.OffWhite,
    secondaryFixedDim = Color(0xFFD4D4DC),
    onSecondaryFixed = CathodePalette.Obsidian,
    onSecondaryFixedVariant = Color(0xFF3C3C48),
    tertiaryFixed = Color(0xFFFFE1B3),
    tertiaryFixedDim = CathodePalette.Amber,
    onTertiaryFixed = Color(0xFF261600),
    onTertiaryFixedVariant = Color(0xFF5A3B0D),
)

private val CathodeLight = lightColorScheme(
    primary = CathodePalette.SignalOrangeDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE3DC),
    onPrimaryContainer = Color(0xFF3B0E05),
    inversePrimary = CathodePalette.SignalOrange,
    secondary = Color(0xFF1A1A20),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E6EC),
    onSecondaryContainer = Color(0xFF18181E),
    tertiary = Color(0xFFB26A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE9C4),
    onTertiaryContainer = Color(0xFF301B00),
    background = Color(0xFFF6F6F8),
    onBackground = Color(0xFF121216),
    surface = Color(0xFFF6F6F8),
    onSurface = Color(0xFF121216),
    surfaceVariant = Color(0xFFE4E4EA),
    onSurfaceVariant = Color(0xFF535362),
    inverseSurface = Color(0xFF1B1B22),
    inverseOnSurface = Color(0xFFF4F4F6),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF8A8A9A),
    outlineVariant = Color(0xFFD8D8E0),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEEEF2),
    surfaceContainerHighest = Color(0xFFE4E4EA),
    surfaceContainerLow = Color(0xFFFAFAFC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE0E0E6),
    primaryFixed = Color(0xFFFFE3DC),
    primaryFixedDim = CathodePalette.SignalOrange,
    onPrimaryFixed = Color(0xFF3B0E05),
    onPrimaryFixedVariant = Color(0xFFAD2C10),
    secondaryFixed = Color(0xFFE6E6EC),
    secondaryFixedDim = Color(0xFFC8C8D2),
    onSecondaryFixed = Color(0xFF18181E),
    onSecondaryFixedVariant = Color(0xFF3A3A46),
    tertiaryFixed = Color(0xFFFFE9C4),
    tertiaryFixedDim = CathodePalette.Amber,
    onTertiaryFixed = Color(0xFF301B00),
    onTertiaryFixedVariant = Color(0xFF704200),
)

/** Crisp retro-modern geometric corners echoing the Cathode CRT chassis. */
private val CathodeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Bold geometric headings paired with tight, readable body text and tabular numbers. */
private val CathodeTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.1).sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
)

/** Numbers come first: tabular figures so telemetry values never jitter as they update. */
val StatNumber = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum")
val SmallNumber = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum")

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TellyscopeTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> CathodeDark
        else -> CathodeLight
    }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        shapes = CathodeShapes,
        typography = CathodeTypography,
        content = content,
    )
}
