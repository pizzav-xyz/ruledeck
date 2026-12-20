package com.sysadmindoc.ruledeck.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceTest {
    @Test
    fun legacyOutlineColorsCannotEraseFilledButtonLabelsOnUpgradeOrImport() {
        for (scheme in listOf(expressiveLightColorScheme(), darkColorScheme())) {
            val original = ThemePrefs(scheme)
            val accent = scheme.primary.toArgb()
            val oldRoles = UiRoles.decode(
                "button_main_frame=ff5566cc;button_main_label=ff5566cc;button_frame=ff5566cc;button_label=ff5566cc"
            )
            val restored = original.copy(roleOverrides = oldRoles)
            for (role in listOf(UiRole.BUTTON_MAIN_LABEL, UiRole.BUTTON_MAIN_FRAME, UiRole.BUTTON_LABEL, UiRole.BUTTON_FRAME)) {
                assertEquals(accent, UiRoles.argb(role, original))
                assertEquals(0xff5566cc.toInt(), UiRoles.argb(role, restored))
            }
            assertEquals(scheme.primary.toArgb(), UiRoles.argb(UiRole.BUTTON_FILL, restored))
            assertEquals(scheme.onPrimary.toArgb(), UiRoles.argb(UiRole.BUTTON_ON_FILL, restored))
            assertEquals(scheme.secondaryContainer.toArgb(), UiRoles.argb(UiRole.BUTTON_TONAL, restored))
            assertEquals(scheme.onSecondaryContainer.toArgb(), UiRoles.argb(UiRole.BUTTON_ON_TONAL, restored))
        }
    }

    @Test
    fun storageStringsRoundTripEveryThemeMode() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(mode, ThemeMode.fromString(mode.toStorageString()))
        }
    }

    @Test
    fun materialColorsReachControlsAndOverlaysWithoutFlatteningSurfaceTones() {
        for (scheme in listOf(expressiveLightColorScheme(), darkColorScheme())) {
            val prefs = ThemePrefs(scheme)
            val colors = colorSchemeFrom(prefs)
            assertEquals(scheme.onPrimary, colors.onPrimary)
            assertEquals(scheme.primaryContainer, colors.primaryContainer)
            assertEquals(scheme.surfaceContainerLowest, colors.surfaceContainerLowest)
            assertEquals(scheme.surfaceContainerHighest, colors.surfaceContainerHighest)
            assertEquals(scheme.onSurfaceVariant.toArgb(), UiRoles.argb(UiRole.LIST_NOTE, prefs))
            assertEquals(scheme.primary.toArgb(), UiRoles.argb(UiRole.WIDGET_ICON, prefs))
            val custom = prefs.copy(roleOverrides = mapOf(UiRole.SCHEME_PRIMARY.key to Color.Black.toArgb()))
            assertEquals(Color.White, colorSchemeFrom(custom).onPrimary)
            assertEquals(scheme.secondary, colorSchemeFrom(custom).secondary)
        }
    }
}
