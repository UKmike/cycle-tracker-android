package com.example.cycletracker.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.example.cycletracker.R

/**
 * Bundled open-source Google Sans Flex font family (strictly offline, zero network calls).
 */
val MayaFontFamily = FontFamily(
    Font(R.font.google_sans_flex_regular, FontWeight.Normal),
    Font(R.font.google_sans_flex_medium, FontWeight.Medium),
    Font(R.font.google_sans_flex_semibold, FontWeight.SemiBold),
    Font(R.font.google_sans_flex_bold, FontWeight.Bold),
    Font(R.font.google_sans_flex_extrabold, FontWeight.ExtraBold)
)

/**
 * Google AI-Era expressive typography built on Google Sans Flex with tabular numerals
 * for countdowns, calendar grids, and trend metrics.
 */
val MayaTypography: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.04).em,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = base.displayMedium.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.035).em,
            fontFeatureSettings = "tnum"
        ),
        displaySmall = base.displaySmall.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.03).em,
            fontFeatureSettings = "tnum"
        ),
        headlineLarge = base.headlineLarge.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.025).em
        ),
        headlineMedium = base.headlineMedium.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.03).em,
            fontFeatureSettings = "tnum"
        ),
        headlineSmall = base.headlineSmall.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.02).em
        ),
        titleLarge = base.titleLarge.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.025).em
        ),
        titleMedium = base.titleMedium.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.02).em
        ),
        titleSmall = base.titleSmall.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.015).em
        ),
        bodyLarge = base.bodyLarge.copy(fontFamily = MayaFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = MayaFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = MayaFontFamily),
        labelLarge = base.labelLarge.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.SemiBold
        ),
        labelMedium = base.labelMedium.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Medium
        ),
        labelSmall = base.labelSmall.copy(
            fontFamily = MayaFontFamily,
            fontWeight = FontWeight.Medium
        )
    )
}

// Radical Simplicity muted surface foundations so luminous cycle energy stands out cleanly
private val MayaDarkBackground = Color(0xFF0C0E13)
private val MayaDarkSurface = Color(0xFF0C0E13)
private val MayaDarkSurfaceContainerLow = Color(0xFF141821)
private val MayaDarkSurfaceContainer = Color(0xFF1A1F2B)
private val MayaDarkSurfaceContainerHigh = Color(0xFF232938)
private val MayaDarkOnSurface = Color(0xFFF3F5FA)
private val MayaDarkOnSurfaceVariant = Color(0xFFA0A9BC)
private val MayaDarkOutlineVariant = Color(0xFF283042)

private val MayaLightBackground = Color(0xFFF5F7FB)
private val MayaLightSurface = Color(0xFFF5F7FB)
private val MayaLightSurfaceContainerLow = Color(0xFFFFFFFF)
private val MayaLightSurfaceContainer = Color(0xFFF0F3F9)
private val MayaLightSurfaceContainerHigh = Color(0xFFE6EBF4)
private val MayaLightOnSurface = Color(0xFF11141B)
private val MayaLightOnSurfaceVariant = Color(0xFF5A6376)
private val MayaLightOutlineVariant = Color(0xFFDCE2EE)

@Composable
fun MayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(darkTheme) {
        val base = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> darkColorScheme(
                primary = CyclePalette.RedLuminous,
                onPrimary = Color(0xFF3E0515),
                secondary = CyclePalette.GreenLuminous,
                tertiary = CyclePalette.BlueLuminous
            )
            else -> lightColorScheme(
                primary = CyclePalette.RedPeriod,
                onPrimary = Color.White,
                secondary = CyclePalette.GreenFertile,
                tertiary = CyclePalette.BlueDeep
            )
        }
        // Keep dynamic primary/accent harmony while anchoring surfaces to our calm,
        // Radical Simplicity neutral canvas so luminous phase energy shines clearly.
        if (darkTheme) {
            base.copy(
                background = MayaDarkBackground,
                surface = MayaDarkSurface,
                surfaceVariant = MayaDarkSurfaceContainer,
                surfaceContainerLowest = Color(0xFF080A0E),
                surfaceContainerLow = MayaDarkSurfaceContainerLow,
                surfaceContainer = MayaDarkSurfaceContainer,
                surfaceContainerHigh = MayaDarkSurfaceContainerHigh,
                onBackground = MayaDarkOnSurface,
                onSurface = MayaDarkOnSurface,
                onSurfaceVariant = MayaDarkOnSurfaceVariant,
                outlineVariant = MayaDarkOutlineVariant
            )
        } else {
            base.copy(
                background = MayaLightBackground,
                surface = MayaLightSurface,
                surfaceVariant = MayaLightSurfaceContainer,
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = MayaLightSurfaceContainerLow,
                surfaceContainer = MayaLightSurfaceContainer,
                surfaceContainerHigh = MayaLightSurfaceContainerHigh,
                onBackground = MayaLightOnSurface,
                onSurface = MayaLightOnSurface,
                onSurfaceVariant = MayaLightOnSurfaceVariant,
                outlineVariant = MayaLightOutlineVariant
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MayaTypography,
        content = content
    )
}
