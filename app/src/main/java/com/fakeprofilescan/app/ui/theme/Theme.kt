package com.fakeprofilescan.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakeprofilescan.app.data.Band

private val Light = lightColorScheme(
    primary = Color(0xFF1F2A30), onPrimary = Color(0xFFFBF8F1),
    primaryContainer = Color(0xFFE8E0CD), onPrimaryContainer = Color(0xFF1F2A30),
    inversePrimary = Color(0xFFD9D2C1), secondary = Color(0xFF47555C),
    onSecondary = Color(0xFFFBF8F1), secondaryContainer = Color(0xFF2F3B42),
    onSecondaryContainer = Color(0xFFFBF8F1), tertiary = Color(0xFF884510),
    onTertiary = Color(0xFFFFFFFF), tertiaryContainer = Color(0xFFF3E2C4),
    onTertiaryContainer = Color(0xFF482806), background = Color(0xFFF6F2E9),
    onBackground = Color(0xFF1F2A30), surface = Color(0xFFF6F2E9),
    onSurface = Color(0xFF1F2A30), surfaceVariant = Color(0xFFEBE5D6),
    onSurfaceVariant = Color(0xFF535E63), surfaceTint = Color(0xFFF6F2E9),
    inverseSurface = Color(0xFF2E3438), inverseOnSurface = Color(0xFFF3EFE4),
    error = Color(0xFFA1222A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF8DCDB), onErrorContainer = Color(0xFF5C0B12),
    outline = Color(0xFF7A7466), outlineVariant = Color(0xFFD8D0BE),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFFFCFAF4),
    surfaceContainer = Color(0xFFF0EBDF), surfaceContainerHigh = Color(0xFFEAE4D5),
    surfaceContainerHighest = Color(0xFFE4DDCB), surfaceContainerLow = Color(0xFFF9F6EE),
    surfaceContainerLowest = Color(0xFFFFFDF8), surfaceDim = Color(0xFFE0D9C8),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFECE6D8), onPrimary = Color(0xFF1C1B17),
    primaryContainer = Color(0xFF3A362C), onPrimaryContainer = Color(0xFFF1EBDD),
    inversePrimary = Color(0xFF47555C), secondary = Color(0xFFCFC7B5),
    onSecondary = Color(0xFF2A271F), secondaryContainer = Color(0xFFD9D2C1),
    onSecondaryContainer = Color(0xFF1C1B17), tertiary = Color(0xFFE5A862),
    onTertiary = Color(0xFF2E1B04), tertiaryContainer = Color(0xFF4A3414),
    onTertiaryContainer = Color(0xFFFFE0BA), background = Color(0xFF171613),
    onBackground = Color(0xFFECE6D8), surface = Color(0xFF171613),
    onSurface = Color(0xFFECE6D8), surfaceVariant = Color(0xFF2A2822),
    onSurfaceVariant = Color(0xFFB5AE9F), surfaceTint = Color(0xFF171613),
    inverseSurface = Color(0xFFECE6D8), inverseOnSurface = Color(0xFF2E2B25),
    error = Color(0xFFFF9E99), onError = Color(0xFF4A090F),
    errorContainer = Color(0xFF621C22), onErrorContainer = Color(0xFFFFDAD8),
    outline = Color(0xFF8D8779), outlineVariant = Color(0xFF3B3830),
    scrim = Color(0xFF000000), surfaceBright = Color(0xFF3A372F),
    surfaceContainer = Color(0xFF211F1B), surfaceContainerHigh = Color(0xFF2C2A23),
    surfaceContainerHighest = Color(0xFF35322A), surfaceContainerLow = Color(0xFF1C1B17),
    surfaceContainerLowest = Color(0xFF100F0D), surfaceDim = Color(0xFF171613),
)

@Immutable
data class BandColors(val content: Color, val container: Color)

private val LocalDark = staticCompositionLocalOf { false }

@Composable
@ReadOnlyComposable
fun bandColors(band: Band): BandColors {
    val dark = LocalDark.current
    return when (band) {
        Band.LOW -> if (dark) BandColors(Color(0xFFD5CFC0), Color(0xFF2C2A24)) else BandColors(Color(0xFF46525A), Color(0xFFE9E5DA))
        Band.REVIEW -> if (dark) BandColors(Color(0xFFE6C26A), Color(0xFF372F16)) else BandColors(Color(0xFF6E5300), Color(0xFFF3E8C4))
        Band.ELEVATED -> if (dark) BandColors(Color(0xFFF0A35C), Color(0xFF402914)) else BandColors(Color(0xFF884300), Color(0xFFF5DFC6))
    }
}

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screen = 16.dp      // horizontal screen margin
    val touch = 48.dp       // minimum touch target
    val buttonMin = 44.dp   // visual height; Material keeps the 48 dp touch target
    val rowMin = 48.dp
}

/** Record stamp: handle, score, model version, date. */
val MonoStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp)

private fun serif(size: Int, line: Int) =
    TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = line.sp,
        lineBreak = LineBreak.Heading)

private fun sans(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, lineBreak = LineBreak.Paragraph)

private val AppTypography = Typography(
    displayLarge = serif(32, 40), displayMedium = serif(28, 34), displaySmall = serif(22, 28),
    headlineLarge = serif(24, 30), headlineMedium = serif(20, 26), headlineSmall = serif(18, 24),
    titleLarge = serif(17, 22), titleMedium = serif(15, 20), titleSmall = sans(14, 19, FontWeight.Medium),
    bodyLarge = sans(14, 20), bodyMedium = sans(13, 18), bodySmall = sans(12, 16),
    labelLarge = sans(13, 17, FontWeight.Medium), labelMedium = sans(12, 15, FontWeight.Medium),
    labelSmall = sans(11, 14, FontWeight.Medium),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),  // text fields
    small = RoundedCornerShape(6.dp),       // chips
    medium = RoundedCornerShape(12.dp),     // Panel, Notice
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(16.dp), // dialogs
)

@Composable
fun FakeProfileScanTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDark provides dark) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = AppTypography, shapes = AppShapes, content = content)
    }
}
