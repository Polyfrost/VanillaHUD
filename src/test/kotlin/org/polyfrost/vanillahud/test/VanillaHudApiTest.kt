package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.vanillahud.api.VanillaHudApi
import org.polyfrost.vanillahud.hud.HotbarHud

class VanillaHudApiTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun boot() {
            TestBootstrap.run()
        }
    }

    @AfterEach
    fun reset() = VanillaHudApi.clear()

    @Test
    fun `an ID from the element list sets the matching HUD to vanilla`() {
        val hotbar = HotbarHud()
        val id = VanillaHudApi.elements().single { "$it.json" == hotbar.hudId }

        VanillaHudApi.setDrawnAsVanilla(id, true)
        assertTrue(hotbar.isDrawnAsVanilla)

        VanillaHudApi.setDrawnAsVanilla(id, false)
        assertFalse(hotbar.isDrawnAsVanilla)
    }

    @Test
    fun `the editor keeps the look of a HUD set to vanilla`() {
        val hotbar = HotbarHud()
        VanillaHudApi.setDrawnAsVanilla(hotbar.hudId.removeSuffix(".json"), true)
        assertTrue(hotbar.isDrawnAsVanilla)

        setEditorOpen(true)
        try {
            assertFalse(hotbar.isDrawnAsVanilla)
        } finally {
            setEditorOpen(false)
        }
    }

    // opening it for real posts an event, which needs a running game
    private fun setEditorOpen(open: Boolean) {
        HudManager::class.java.getDeclaredField("isEditorOpen").apply { isAccessible = true }.setBoolean(HudManager, open)
    }
}
