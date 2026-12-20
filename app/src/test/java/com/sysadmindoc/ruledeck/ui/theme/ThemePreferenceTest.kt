package com.sysadmindoc.ruledeck.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceTest {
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
