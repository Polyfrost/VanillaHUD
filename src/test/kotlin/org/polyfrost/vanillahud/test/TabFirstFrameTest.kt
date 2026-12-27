package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.vanillahud.hud.VanillaHud
import org.polyfrost.vanillahud.render.HudTransform

class TabFirstFrameTest {
    private class ProbeTab(override var width: Float = MEASURED) : VanillaHud("vanillahud-tab-probe.json", "Probe Tab", Hud.Category.INFO) {
        override val naturalWidth get() = width
        override val naturalHeight get() = 50f
        override fun vanillaOriginX(screenWidth: Int, screenHeight: Int) = CENTRE - width / 2f
        override fun vanillaOriginY(screenWidth: Int, screenHeight: Int) = 9f
    }

    /** the box's left edge after the game drew [DRAWN] pixels in a box placed for [MEASURED] at [frameX] */
    private fun drawnBox(hud: ProbeTab, frameX: Float): Float {
        val placed = HudTransform.Placement().apply {
            gx = frameX
            ox = hud.vanillaOriginX(0, 0)
            offX = hud.contentOffsetX
        }
        hud.width = DRAWN
        return placed.contentX(hud.vanillaOriginX(0, 0)) - hud.contentOffsetX
    }

    @Test
    fun `a centred list ends up in the box its drawn width gives it`() {
        val hud = ProbeTab()
        assertEquals(CENTRE - DRAWN / 2f, drawnBox(hud, CENTRE - MEASURED / 2f))
    }

    @Test
    fun `padding stays around the drawn width`() {
        val hud = ProbeTab().apply { padLeft = 6f; padRight = 6f }
        assertEquals(CENTRE - DRAWN / 2f - 6f, drawnBox(hud, CENTRE - MEASURED / 2f - 6f))
    }

    @Test
    fun `a static width box stays where it is while the names move inside it`() {
        val hud = ProbeTab().apply { staticWidth = true; staticW = STATIC }
        assertEquals(CENTRE - STATIC / 2f, drawnBox(hud, CENTRE - STATIC / 2f))
    }

    private companion object {
        const val CENTRE = 320f
        const val MEASURED = 100f
        const val DRAWN = 140f
        const val STATIC = 300f
    }
}
