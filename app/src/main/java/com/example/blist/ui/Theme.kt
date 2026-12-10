package com.example.blist.ui

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.blist.R

private val GoogleSansFontFamily = FontFamily(
    Font(
        R.font.google_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.google_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.google_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        R.font.google_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

private fun TextStyle.withGoogleSans() = copy(fontFamily = GoogleSansFontFamily)

private val GoogleSansTypography = Typography().let { typography ->
    typography.copy(
        displayLarge = typography.displayLarge.withGoogleSans(),
        displayMedium = typography.displayMedium.withGoogleSans(),
        displaySmall = typography.displaySmall.withGoogleSans(),
        headlineLarge = typography.headlineLarge.withGoogleSans(),
        headlineMedium = typography.headlineMedium.withGoogleSans(),
        headlineSmall = typography.headlineSmall.withGoogleSans(),
        titleLarge = typography.titleLarge.withGoogleSans(),
        titleMedium = typography.titleMedium.withGoogleSans(),
        titleSmall = typography.titleSmall.withGoogleSans(),
        bodyLarge = typography.bodyLarge.withGoogleSans(),
        bodyMedium = typography.bodyMedium.withGoogleSans(),
        bodySmall = typography.bodySmall.withGoogleSans(),
        labelLarge = typography.labelLarge.withGoogleSans(),
        labelMedium = typography.labelMedium.withGoogleSans(),
        labelSmall = typography.labelSmall.withGoogleSans(),
        displayLargeEmphasized = typography.displayLargeEmphasized.withGoogleSans(),
        displayMediumEmphasized = typography.displayMediumEmphasized.withGoogleSans(),
        displaySmallEmphasized = typography.displaySmallEmphasized.withGoogleSans(),
        headlineLargeEmphasized = typography.headlineLargeEmphasized.withGoogleSans(),
        headlineMediumEmphasized = typography.headlineMediumEmphasized.withGoogleSans(),
        headlineSmallEmphasized = typography.headlineSmallEmphasized.withGoogleSans(),
        titleLargeEmphasized = typography.titleLargeEmphasized.withGoogleSans(),
        titleMediumEmphasized = typography.titleMediumEmphasized.withGoogleSans(),
        titleSmallEmphasized = typography.titleSmallEmphasized.withGoogleSans(),
        bodyLargeEmphasized = typography.bodyLargeEmphasized.withGoogleSans(),
        bodyMediumEmphasized = typography.bodyMediumEmphasized.withGoogleSans(),
        bodySmallEmphasized = typography.bodySmallEmphasized.withGoogleSans(),
        labelLargeEmphasized = typography.labelLargeEmphasized.withGoogleSans(),
        labelMediumEmphasized = typography.labelMediumEmphasized.withGoogleSans(),
        labelSmallEmphasized = typography.labelSmallEmphasized.withGoogleSans(),
    )
}

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun BListTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }

    if (!view.isInEditMode) {
        val window = (view.context as Activity).window
        SideEffect {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        typography = GoogleSansTypography,
        content = content,
    )
}
