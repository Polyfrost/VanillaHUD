package org.polyfrost.vanillahud.test

//? if > 1.8.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.vanillahud.hud.VanillaHud
import org.polyfrost.vanillahud.render.HudCapture
import org.polyfrost.vanillahud.render.HudTransform
import sun.misc.Unsafe

class TabFirstFrameTest {
    private class ProbeTab(var squeezed: Boolean = false) : VanillaHud("vanillahud-tab-probe.json", "Probe Tab", Hud.Category.INFO) {
        override var width = MEASURED
        override val naturalWidth get() = width
        override val naturalHeight get() = 50f
        override val ownScale get() = if (squeezed) minOf(1f, SCREEN / width) else 1f
        override fun vanillaOriginX(screenWidth: Int, screenHeight: Int) = (screenWidth - width) / 2f
        override fun vanillaOriginY(screenWidth: Int, screenHeight: Int) = TOP
    }

    private fun graphics(): GuiGraphicsExtractor {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        val type = GuiGraphicsExtractor::class.java.getMethod("pose").returnType
        val pose = type.constructors.firstOrNull { it.parameterCount == 0 }?.newInstance()
            ?: type.getConstructor(Int::class.javaPrimitiveType).newInstance(16)
        return uninitialisedGraphics().also {
            unsafe.putObject(it, unsafe.objectFieldOffset(GuiGraphicsExtractor::class.java.declaredFields.first { f -> f.type == type }), pose)
        }
    }

    private fun move(g: GuiGraphicsExtractor, x: Float, y: Float) {
        //? if <=1.21.5 {
        /*g.pose().translate(x, y, 0f)
        *///?} else
        g.pose().translate(x, y)
    }

    private fun scale(g: GuiGraphicsExtractor, s: Float) {
        //? if <=1.21.5 {
        /*g.pose().scale(s, s, 1f)
        *///?} else
        g.pose().scale(s, s)
    }

    /**
     * Where the content sits in the HUD once the game drew [drawn] pixels in a place made for the measured width.
     * [gameWidth] is the screen width the game centres on, which a mod that scales the list changes.
     */
    private fun contentLeft(hud: ProbeTab, drawn: Float, gameWidth: Int = SCREEN.toInt()): Float {
        val g = graphics()
        val screen = SCREEN.toInt()
        val placedScale = hud.elementScale
        val frameX = (SCREEN - hud.boxWidth) / 2f
        val contentX = frameX + hud.contentOffsetX
        HudCapture.begin(hud)
        try {
            HudCapture.place(frameX, 0f, frameX, 0f, 1f, contentX, hud.contentOffsetY)
            move(g, contentX, hud.contentOffsetY)
            scale(g, placedScale)
            move(g, -hud.vanillaOriginX(screen, 0), -TOP)
            move(g, (screen - gameWidth) / 2f, 0f)
            hud.width = drawn
            HudTransform.resized(g, hud, hud.vanillaOriginX(gameWidth, 0), TOP, placedScale)
        } finally {
            HudCapture.end()
        }
        return HudCapture.contentLeft(hud)
    }

    @Test
    fun `padding stays around a list drawn wider or narrower than measured`() {
        for (drawn in listOf(140f, 60f)) {
            val hud = ProbeTab().apply { padLeft = 6f; padRight = 6f }
            assertEquals(6f, contentLeft(hud, drawn), DELTA)
        }
    }

    @Test
    fun `the names stay centred in a static width box`() {
        val hud = ProbeTab().apply { staticWidth = true; staticW = 300f }
        assertEquals(80f, contentLeft(hud, 140f), DELTA)
    }

    @Test
    fun `a list another mod scales keeps its padding`() {
        val hud = ProbeTab().apply { padLeft = 6f; padRight = 6f }
        assertEquals(6f, contentLeft(hud, 140f, gameWidth = 1280), DELTA)
    }

    @Test
    fun `a list shrunk to the screen shrinks with the width it is drawn at`() {
        val hud = ProbeTab(squeezed = true).apply { width = 800f; padLeft = 10f; padRight = 10f }
        assertEquals(6.4f, contentLeft(hud, 1000f), DELTA)
    }

    private companion object {
        const val SCREEN = 640f
        const val MEASURED = 100f
        const val TOP = 9f
        const val DELTA = 1e-2f
    }
}
//?}
