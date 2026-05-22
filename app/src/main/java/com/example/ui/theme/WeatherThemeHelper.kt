package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.model.WeatherCondition

object WeatherThemeColors {
    // 1. Clear: Warm Clay & Sand tones
    val ClearLight = lightColorScheme(
        primary = Color(0xFF7E5700),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDDB0),
        onPrimaryContainer = Color(0xFF281800),
        secondary = Color(0xFF6E5D49),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF9E0C4),
        background = Color(0xFFFAF8F5),
        onBackground = Color(0xFF1E1B18),
        surface = Color(0xFFFDFBF7),
        onSurface = Color(0xFF1E1B18),
        surfaceVariant = Color(0xFFEDE1D4),
        onSurfaceVariant = Color(0xFF4D453E)
    )

    val ClearDark = darkColorScheme(
        primary = Color(0xFFFDB94E),
        onPrimary = Color(0xFF422C00),
        primaryContainer = Color(0xFF5F4000),
        onPrimaryContainer = Color(0xFFFFDDB0),
        secondary = Color(0xFFDCC4A9),
        onSecondary = Color(0xFF3C2E1D),
        secondaryContainer = Color(0xFF544533),
        background = Color(0xFF161310),
        onBackground = Color(0xFFECE0D8),
        surface = Color(0xFF1C1814),
        onSurface = Color(0xFFECE0D8),
        surfaceVariant = Color(0xFF4D453E),
        onSurfaceVariant = Color(0xFFD0C4B8)
    )

    // 2. Cloudy: Fog Grey / Soft Ash tones
    val CloudyLight = lightColorScheme(
        primary = Color(0xFF4A626A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCEE7F0),
        onPrimaryContainer = Color(0xFF051E25),
        secondary = Color(0xFF5B6063),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE0E5E8),
        background = Color(0xFFF5F7F8),
        onBackground = Color(0xFF191C1E),
        surface = Color(0xFFFAFBFB),
        onSurface = Color(0xFF191C1E),
        surfaceVariant = Color(0xFFDBE4E7),
        onSurfaceVariant = Color(0xFF40484B)
    )

    val CloudyDark = darkColorScheme(
        primary = Color(0xFFA2CCD8),
        onPrimary = Color(0xFF1C343B),
        primaryContainer = Color(0xFF334B52),
        onPrimaryContainer = Color(0xFFCEE7F0),
        secondary = Color(0xFFC3C7CA),
        onSecondary = Color(0xFF2D3133),
        secondaryContainer = Color(0xFF43484A),
        background = Color(0xFF121416),
        onBackground = Color(0xFFE2E2E4),
        surface = Color(0xFF181A1C),
        onSurface = Color(0xFFE2E2E4),
        surfaceVariant = Color(0xFF40484B),
        onSurfaceVariant = Color(0xFFBFC8CB)
    )

    // 3. Rainy & Stormy: Deep Ocean Mist / Dark Indigo
    val RainyLight = lightColorScheme(
        primary = Color(0xFF006684),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBEE9FF),
        onPrimaryContainer = Color(0xFF001F2A),
        secondary = Color(0xFF4D616C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD0E6F3),
        background = Color(0xFFF4F6F9),
        onBackground = Color(0xFF1A1C1E),
        surface = Color(0xFFF9FAFC),
        onSurface = Color(0xFF1A1C1E),
        surfaceVariant = Color(0xFFDDE3EA),
        onSurfaceVariant = Color(0xFF41474D)
    )

    val RainyDark = darkColorScheme(
        primary = Color(0xFF66CFFF),
        onPrimary = Color(0xFF003547),
        primaryContainer = Color(0xFF004D65),
        onPrimaryContainer = Color(0xFFBEE9FF),
        secondary = Color(0xFFB5CAD6),
        onSecondary = Color(0xFF1F333C),
        secondaryContainer = Color(0xFF354A53),
        background = Color(0xFF0D1216),
        onBackground = Color(0xFFE1E2E5),
        surface = Color(0xFF13181C),
        onSurface = Color(0xFFE1E2E5),
        surfaceVariant = Color(0xFF41474D),
        onSurfaceVariant = Color(0xFFC1C7CE)
    )

    // 4. Snowy: Silent Polar Mint & Off-white
    val SnowyLight = lightColorScheme(
        primary = Color(0xFF006B70),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF90F2F7),
        onPrimaryContainer = Color(0xFF002022),
        secondary = Color(0xFF4A6364),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCCE8EA),
        background = Color(0xFFF3F8F8),
        onBackground = Color(0xFF181E1E),
        surface = Color(0xFFF8FCFC),
        onSurface = Color(0xFF181E1E),
        surfaceVariant = Color(0xFFDAE4E5),
        onSurfaceVariant = Color(0xFF3F4849)
    )

    val SnowyDark = darkColorScheme(
        primary = Color(0xFF71D5DB),
        onPrimary = Color(0xFF00373A),
        primaryContainer = Color(0xFF005054),
        onPrimaryContainer = Color(0xFF90F2F7),
        secondary = Color(0xFFB0CDCE),
        onSecondary = Color(0xFF1B3436),
        secondaryContainer = Color(0xFF324B4C),
        background = Color(0xFF0E1415),
        onBackground = Color(0xFFE0E3E3),
        surface = Color(0xFF141A1B),
        onSurface = Color(0xFFE0E3E3),
        surfaceVariant = Color(0xFF3F4849),
        onSurfaceVariant = Color(0xFFBEC8C9)
    )

    // 5. Windy: Cool Sage & Forest Slate
    val WindyLight = lightColorScheme(
        primary = Color(0xFF2B6B2F),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFADF4A7),
        onPrimaryContainer = Color(0xFF002204),
        secondary = Color(0xFF526350),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD5E8CE),
        background = Color(0xFFF5F7F3),
        onBackground = Color(0xFF1A1C19),
        surface = Color(0xFFF9FAF6),
        onSurface = Color(0xFF1A1C19),
        surfaceVariant = Color(0xFFDFE4DC),
        onSurfaceVariant = Color(0xFF434842)
    )

    val WindyDark = darkColorScheme(
        primary = Color(0xFF92D78D),
        onPrimary = Color(0xFF00390B),
        primaryContainer = Color(0xFF0F5219),
        onPrimaryContainer = Color(0xFFADF4A7),
        secondary = Color(0xFFB9CBB4),
        onSecondary = Color(0xFF253424),
        secondaryContainer = Color(0xFF3B4B39),
        background = Color(0xFF101310),
        onBackground = Color(0xFFE2E3DF),
        surface = Color(0xFF161915),
        onSurface = Color(0xFFE2E3DF),
        surfaceVariant = Color(0xFF434842),
        onSurfaceVariant = Color(0xFFC3C8C0)
    )

    fun getColorScheme(condition: WeatherCondition, darkTheme: Boolean): ColorScheme {
        return when (condition) {
            WeatherCondition.CLEAR -> if (darkTheme) ClearDark else ClearLight
            WeatherCondition.CLOUDY -> if (darkTheme) CloudyDark else CloudyLight
            WeatherCondition.RAINY -> if (darkTheme) RainyDark else RainyLight
            WeatherCondition.SNOWY -> if (darkTheme) SnowyDark else SnowyLight
            WeatherCondition.STORMY -> if (darkTheme) RainyDark else RainyLight // storms pair with rainy scheme
            WeatherCondition.WINDY -> if (darkTheme) WindyDark else WindyLight
        }
    }

    // Dynamic gradient backgrounds for full-screen atmospheric immersion
    val ClearGradientDark = listOf(Color(0xFF161310), Color(0xFF281C10))
    val ClearGradientLight = listOf(Color(0xFFFFF7EA), Color(0xFFFEDCAD))

    val CloudyGradientDark = listOf(Color(0xFF121416), Color(0xFF1E2124))
    val CloudyGradientLight = listOf(Color(0xFFF0F3F5), Color(0xFFDBE1E5))

    val RainyGradientDark = listOf(Color(0xFF0D1216), Color(0xFF16212B))
    val RainyGradientLight = listOf(Color(0xFFECF0F4), Color(0xFFC7D3E0))

    val SnowyGradientDark = listOf(Color(0xFF0E1415), Color(0xFF1B2729))
    val SnowyGradientLight = listOf(Color(0xFFF1F6F7), Color(0xFFD1E3E5))

    val WindyGradientDark = listOf(Color(0xFF101310), Color(0xFF1A261A))
    val WindyGradientLight = listOf(Color(0xFFF2F6F1), Color(0xFFD6E3D1))

    fun getBackgroundGradient(condition: WeatherCondition, darkTheme: Boolean): List<Color> {
        return when (condition) {
            WeatherCondition.CLEAR -> if (darkTheme) ClearGradientDark else ClearGradientLight
            WeatherCondition.CLOUDY -> if (darkTheme) CloudyGradientDark else CloudyGradientLight
            WeatherCondition.RAINY -> if (darkTheme) RainyGradientDark else RainyGradientLight
            WeatherCondition.SNOWY -> if (darkTheme) SnowyGradientDark else SnowyGradientLight
            WeatherCondition.STORMY -> if (darkTheme) RainyGradientDark else RainyGradientLight
            WeatherCondition.WINDY -> if (darkTheme) WindyGradientDark else WindyGradientLight
        }
    }
}
