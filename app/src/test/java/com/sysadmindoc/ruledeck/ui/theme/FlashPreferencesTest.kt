package com.sysadmindoc.ruledeck.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.ui.graphics.toArgb
import com.sysadmindoc.ruledeck.ui.charts.PaletteCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashPreferencesTest {
    private val schemes = listOf(expressiveLightColorScheme(), darkColorScheme())
    private val colors = listOf(ThemePrefs.BLACK, 0xFFFFFFFF.toInt(), 0xFF757575.toInt(), 0xFF777777.toInt())

    @Test
    fun eitherSingleOverrideStaysReadableAcrossEditsAndPaletteChanges() {
        for (scheme in schemes) {
            val defaults = ThemePrefs(scheme)
            assertEquals(scheme.inverseSurface.toArgb(), defaults.flashBackground)
            assertEquals(scheme.inverseOnSurface.toArgb(), defaults.flashText)
            for (color in colors) {
                val backgroundOnly = defaults.copy(flashBackgroundOverride = color).copy(flashTextSizeSp = 20)
                assertEquals(color, backgroundOnly.flashBackground)
                assertNull(backgroundOnly.flashTextOverride)
                assertTrue(PaletteCheck.contrast(color, backgroundOnly.flashText) >= 4.5)

                val textOnly = defaults.copy(flashTextOverride = color).copy(flashCornerRadiusDp = 4)
                assertEquals(color, textOnly.flashText)
                assertNull(textOnly.flashBackgroundOverride)
                assertTrue(PaletteCheck.contrast(color, textOnly.flashBackground) >= 4.5)
            }
        }
        val dark = ThemePrefs(schemes.last(), flashBackgroundOverride = ThemePrefs.BLACK)
        val light = dark.copy(scheme = schemes.first())
        assertEquals(schemes.first().inverseOnSurface.toArgb(), light.flashText)
        assertEquals(schemes.first().inverseSurface.toArgb(), light.copy(flashBackgroundOverride = null).flashBackground)
    }

    @Test
    fun explicitPairsRemainUntouchedUntilOneSideIsReset() {
        val defaults = ThemePrefs()
        val chosen = defaults.flashText
        val pair = defaults.copy(flashBackgroundOverride = chosen, flashTextOverride = chosen)
        assertEquals(chosen, pair.flashBackground)
        assertEquals(chosen, pair.flashText)
        val reset = pair.copy(flashTextOverride = null)
        assertTrue(PaletteCheck.contrast(reset.flashBackground, reset.flashText) >= 4.5)
    }

    @Test
    fun singleActionColorReplacesAnIncompatibleInheritedColorButNotAnExplicitPartner() {
        for (scheme in schemes) {
            val prefs = ThemePrefs(scheme)
            for (inherited in listOf(prefs.flashText, prefs.flashBackground)) {
                val resolved = flashColor(chosen = null, opposite = inherited, inherited = inherited)
                assertTrue(PaletteCheck.contrast(inherited, resolved) >= 4.5)
                assertEquals(inherited, flashColor(chosen = inherited, opposite = inherited, inherited = resolved))
            }
        }
    }

    @Test
    fun actionBorderDistinguishesUnsetWidthFromExplicitZeroEvenAfterOtherEdits() {
        val prefs = ThemePrefs().copy(flashTextSizeSp = 18)
        assertEquals(0, prefs.flashBorderWidthDp)
        assertEquals(0, prefs.flashActionBorderWidthDp(null))
        assertTrue(prefs.flashActionBorderWidthDp(prefs.flashBorder) > 0)
        val disabled = prefs.copy(flashBorderWidthOverrideDp = 0).copy(flashFontWeight = 400)
        assertEquals(0, disabled.flashActionBorderWidthDp(prefs.flashBorder))
        val wide = prefs.copy(flashBorderWidthOverrideDp = 4)
        assertEquals(4, wide.flashActionBorderWidthDp(prefs.flashBorder))
        assertEquals(4, wide.flashActionBorderWidthDp(null))
    }
}
