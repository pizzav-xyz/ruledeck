package com.sysadmindoc.ruledeck.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val BaseTypography = Typography()

/** Retain Material's tonal elevation levels unless the user picked a single panel color. */
fun colorSchemeFrom(prefs: ThemePrefs): ColorScheme {
    fun c(role: UiRole) = Color(UiRoles.argb(role, prefs))
    val scheme = prefs.scheme
    val container = prefs.roleOverrides[UiRole.SCHEME_CONTAINER.key]?.let { Color(it) }
    return scheme.copy(
        primary = c(UiRole.SCHEME_PRIMARY),
        onPrimary = c(UiRole.SCHEME_ON_PRIMARY),
        primaryContainer = c(UiRole.SCHEME_PRIMARY_CONTAINER),
        onPrimaryContainer = c(UiRole.SCHEME_ON_PRIMARY_CONTAINER),
        secondary = c(UiRole.SCHEME_SECONDARY),
        onSecondary = c(UiRole.SCHEME_ON_SECONDARY),
        secondaryContainer = c(UiRole.SCHEME_SECONDARY_CONTAINER),
        onSecondaryContainer = c(UiRole.SCHEME_ON_SECONDARY_CONTAINER),
        tertiary = c(UiRole.SCHEME_TERTIARY),
        onTertiary = c(UiRole.SCHEME_ON_TERTIARY),
        tertiaryContainer = c(UiRole.SCHEME_TERTIARY_CONTAINER),
        onTertiaryContainer = c(UiRole.SCHEME_ON_TERTIARY_CONTAINER),
        error = c(UiRole.SCHEME_ERROR),
        onError = c(UiRole.SCHEME_ON_ERROR),
        errorContainer = c(UiRole.SCHEME_ERROR_CONTAINER),
        onErrorContainer = c(UiRole.SCHEME_ON_ERROR_CONTAINER),
        background = Color(prefs.background),
        onBackground = c(UiRole.SCHEME_ON_BACKGROUND),
        surface = Color(prefs.surface),
        onSurface = c(UiRole.SCHEME_ON_SURFACE),
        surfaceVariant = c(UiRole.SCHEME_SURFACE_VARIANT),
        onSurfaceVariant = c(UiRole.SCHEME_ON_SURFACE_VARIANT),
        surfaceContainerLowest = container ?: scheme.surfaceContainerLowest,
        surfaceContainerLow = container ?: scheme.surfaceContainerLow,
        surfaceContainer = container ?: scheme.surfaceContainer,
        surfaceContainerHigh = container ?: scheme.surfaceContainerHigh,
        surfaceContainerHighest = container ?: scheme.surfaceContainerHighest,
        surfaceTint = c(UiRole.SCHEME_PRIMARY),
        inverseSurface = c(UiRole.SCHEME_INVERSE_SURFACE),
        inverseOnSurface = c(UiRole.SCHEME_INVERSE_ON_SURFACE),
        outline = c(UiRole.SCHEME_OUTLINE),
        outlineVariant = c(UiRole.SCHEME_OUTLINE_VARIANT),
        scrim = c(UiRole.SCHEME_SCRIM),
    )
}

/** Applies the chosen font family, optional uniform weight, and size scale to every text style. */
fun typographyFrom(prefs: ThemePrefs, fontFamily: FontFamily?): Typography {
    if (fontFamily == null && prefs.fontWeight == 0 && prefs.fontScalePct == 100) return BaseTypography
    val scale = prefs.fontScalePct / 100f
    val weight = if (prefs.fontWeight in 100..900) FontWeight(prefs.fontWeight) else null

    fun TextStyle.themed(): TextStyle = copy(
        fontFamily = fontFamily ?: this.fontFamily,
        fontWeight = weight ?: this.fontWeight,
        fontSize = if (fontSize.isSp) (fontSize.value * scale).sp else fontSize,
        lineHeight = if (lineHeight.isSp) (lineHeight.value * scale).sp else lineHeight,
    )

    val b = BaseTypography
    return Typography(
        displayLarge = b.displayLarge.themed(),
        displayMedium = b.displayMedium.themed(),
        displaySmall = b.displaySmall.themed(),
        headlineLarge = b.headlineLarge.themed(),
        headlineMedium = b.headlineMedium.themed(),
        headlineSmall = b.headlineSmall.themed(),
        titleLarge = b.titleLarge.themed(),
        titleMedium = b.titleMedium.themed(),
        titleSmall = b.titleSmall.themed(),
        bodyLarge = b.bodyLarge.themed(),
        bodyMedium = b.bodyMedium.themed(),
        bodySmall = b.bodySmall.themed(),
        labelLarge = b.labelLarge.themed(),
        labelMedium = b.labelMedium.themed(),
        labelSmall = b.labelSmall.themed(),
    )
}

@Composable
fun RuleDeckTheme(
    prefs: ThemePrefs = ThemePrefs.DEFAULT,
    content: @Composable () -> Unit,
) {
    val colors = remember(prefs) { colorSchemeFrom(prefs) }
    val fontFamily = remember(prefs.fontFileName) { ThemeStore.fontFamily(prefs.fontFileName) }
    val typography = remember(prefs, fontFamily) { typographyFrom(prefs, fontFamily) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // Only an Activity has a status bar to tint; in a scene overlay window the context is the
            // Application, so skip it (casting unconditionally would crash the overlay).
            // Under edge-to-edge (target SDK 35+) window.statusBarColor/navigationBarColor are
            // deprecated no-ops; only the appearance flags still control bar icon contrast.
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            // Only an opaque window is repainted: the dialog and over-lock-screen activities have a
            // see-through window on purpose, and painting it would black out what is behind them.
            val ground = window.decorView.background as? android.graphics.drawable.ColorDrawable
            if (ground != null && android.graphics.Color.alpha(ground.color) == 255 && ground.color != prefs.background) {
                window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(prefs.background))
            }
            val lightBg = colors.background.luminance() > 0.179f
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightBg
                isAppearanceLightNavigationBars = lightBg
            }
        }
    }
    val roles = remember(prefs) { RolePalette(prefs) }
    androidx.compose.runtime.CompositionLocalProvider(LocalRolePalette provides roles) {
        MaterialExpressiveTheme(
            colorScheme = colors,
            typography = typography,
            content = content,
        )
    }
}

@Composable
fun selectedContainerColor(): Color = MaterialTheme.colorScheme.secondaryContainer

