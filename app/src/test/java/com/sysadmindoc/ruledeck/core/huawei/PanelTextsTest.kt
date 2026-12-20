package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A change of the app's language reaches the texts the satellite panels were given before it
 * (白い熊, 2026-12-15: the English page kept the Japanese alert of the last build).
 */
class PanelTextsTest {

    private val before: Locale = Locale.getDefault()

    @After
    fun followTheMachineAgain() = Locale.setDefault(before)

    @Test
    fun `a text shown in Japanese is found again and given in English`() {
        Locale.setDefault(Locale.JAPAN)
        val alert = Loc("NOT HANDED OVER — until 12:00", "未転送 — 12:00 まで", "NEPŘEDÁNO — do 12:00")
        assertEquals(alert.en, PanelSay.shown(alert))
        assertEquals(alert.en, PanelTexts.translate(alert.ja, BandLanguage.EN))
        assertEquals(alert.en, PanelTexts.translate(alert.cs, BandLanguage.EN))
        assertNull(PanelTexts.translate(alert.en, BandLanguage.EN))
    }

    @Test
    fun `each part of a joined line is translated, an unknown part is kept`() {
        val gps = Loc("gps 0 d/38 km", "gps 0 日/38 km", "gps 0 d/38 km")
        val gal = Loc("galileo 3 d/52 km", "galileo 3 日/52 km", "galileo 3 d/52 km")
        PanelTexts.remember(gps)
        PanelTexts.remember(gal)
        val line = listOf(gps.ja, gal.ja, "glonass 1").joinToString(" · ")
        assertEquals("gps 0 d/38 km · galileo 3 d/52 km · glonass 1", PanelTexts.translate(line, BandLanguage.EN))
    }

    @Test
    fun `a stored panel phase is translated to English on a Japanese phone`() {
        Locale.setDefault(Locale.JAPAN)
        PanelTexts.remember(Loc("Waiting for the watch", "時計を待っています", "Čeká se na hodinky"))
        assertEquals("Waiting for the watch", PanelTexts.translate("時計を待っています", PanelSay.language()))
        assertEquals("Waiting for the watch", PanelTexts.translate("Čeká se na hodinky", PanelSay.language()))
    }

    @Test
    fun `only the panels' variables are rewritten`() {
        assertTrue(PanelTexts.isPanelVariable("HUAWEI_PgnssAlertShown"))
        assertTrue(PanelTexts.isPanelVariable("HUAWEI_GnssPhase"))
        assertTrue(!PanelTexts.isPanelVariable("Huawei_Language"))
    }
}
