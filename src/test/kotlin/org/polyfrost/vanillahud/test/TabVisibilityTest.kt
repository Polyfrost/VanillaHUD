package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeyPressMode
import org.polyfrost.vanillahud.hud.TabListHud

class TabVisibilityTest {
    private fun tabList() = TabListHud().apply { animation = false }

    @Test
    fun `the player list key flips the hidden tab list to shown`() {
        val hud = tabList()
        assertTrue(hud.effectivelyHidden)

        assertTrue(hud.pollOpen(true))
        assertFalse(hud.effectivelyHidden)

        assertFalse(hud.pollOpen(false))
        assertTrue(hud.effectivelyHidden)
    }

    private fun inEditor(action: () -> Unit) {
        val open = HudManager::class.java.getDeclaredField("isEditorOpen").apply { isAccessible = true }
        open.setBoolean(null, true)
        try {
            action()
        } finally {
            open.setBoolean(null, false)
        }
    }

    private fun TabListHud.clickHudEye() {
        val hide = !effectivelyHidden
        resetVisibilityKey()
        hidden = hide
    }

    private fun TabListHud.clickEditorBarEye() {
        hidden = !hidden
    }

    private fun assertEyeTogglesOpen(click: TabListHud.() -> Unit) {
        val hud = tabList()
        inEditor {
            hud.click()
            assertTrue(hud.visibilityKeyActive)
            assertFalse(hud.effectivelyHidden, "the preview isn't faded")
        }
        assertTrue(hud.pollOpen(false), "the list stays open in game")

        inEditor {
            hud.click()
            assertFalse(hud.visibilityKeyActive)
            assertFalse(hud.effectivelyHidden, "the preview isn't faded")
        }
        assertFalse(hud.pollOpen(false))
    }

    @Test
    fun `the eye on the tab list keeps it open in game and a second click undoes it`() = assertEyeTogglesOpen { clickHudEye() }

    @Test
    fun `the eye in the editor's bar does the same`() = assertEyeTogglesOpen { clickEditorBarEye() }

    @Test
    fun `the player list key closes a list the editor left open`() {
        for (mode in KeyPressMode.entries) {
            val hud = tabList()
            hud.visibilityKeyMode = mode
            inEditor { hud.clickHudEye() }

            hud.pollOpen(true)
            assertFalse(hud.pollOpen(false), "$mode")
        }
    }

    @Test
    fun `resetting the settings in the editor closes the list`() {
        val hud = tabList().make(Tree.tree("huds/vanillahud-tab-visibility.json")) as TabListHud
        try {
            hud.setup()
            inEditor {
                val hidden = checkNotNull(hud.tree?.getProp("hidden"))
                hud.clickHudEye()
                hidden.setAs(hidden.getMetadata<Any?>("default"))
                assertFalse(hud.visibilityKeyActive)
            }
        } finally {
            HudManager.removeHud(hud, delete = true)
        }
    }

    @Test
    fun `the eye does nothing while the tab list is switched off`() {
        val hud = tabList()
        hud.hudEnabled = false
        inEditor { hud.clickHudEye() }

        assertFalse(hud.visibilityKeyActive)
    }

    @Test
    fun `switching the tab list off keeps the key from opening it`() {
        val hud = tabList()
        hud.hudEnabled = false

        assertFalse(hud.enabled)
        assertFalse(hud.pollOpen(true))
        assertTrue(hud.effectivelyHidden)
    }
}
