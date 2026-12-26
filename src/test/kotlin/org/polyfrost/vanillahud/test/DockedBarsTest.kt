package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import org.polyfrost.oneconfig.api.hud.v1.HudAnchor
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.internal.ui.hud.resetAllHudProperties
import org.polyfrost.oneconfig.internal.ui.hud.resetHudPosition
import org.polyfrost.vanillahud.api.VanillaHudApi
import org.polyfrost.vanillahud.hud.AirHud
import org.polyfrost.vanillahud.hud.ArmorHud
import org.polyfrost.vanillahud.hud.ExperienceBarHud
import org.polyfrost.vanillahud.hud.ExperienceLevelHud
import org.polyfrost.vanillahud.hud.HealthHud
import org.polyfrost.vanillahud.hud.HeldItemTooltipHud
import org.polyfrost.vanillahud.hud.HotbarHud
import org.polyfrost.vanillahud.hud.HungerHud
import org.polyfrost.vanillahud.hud.RotatableHud
import org.polyfrost.vanillahud.hud.StatRows
import org.polyfrost.vanillahud.hud.VanillaHud
import org.polyfrost.vanillahud.render.ForeignPlacement
import org.polyfrost.vanillahud.render.HudTransform
import org.polyfrost.vanillahud.util.ForceDefaultPosition
import org.polyfrost.vanillahud.util.ProfileStateFiles
import java.nio.file.Files

class DockedBarsTest {
    companion object {
        private val SIDES = listOf(RotatableHud.LEFT, RotatableHud.TOP, RotatableHud.RIGHT)
        private val SCREENS = listOf(320 to 240, 427 to 240, 641 to 361, 1920 to 1080)

        @JvmStatic
        @BeforeAll
        fun boot() {
            TestBootstrap.run()
            TitlePositionTest.clearStoredTrees()
            ForceDefaultPosition.invalidate()
        }
    }

    private val made = ArrayList<VanillaHud>()

    @AfterEach
    fun release() {
        HudManager.activeInstances.removeAll(made)
        made.clear()
        editing(false)
        VanillaHudApi.clear()
        StatRows.healthRowsOverride = null
        StatRows.mountRowsOverride = null
        HudTransform.resetFrame()
        Files.deleteIfExists(ProfileStateFiles.path(ConfigManager.active().folder, ProfileStateFiles.CUSTOMIZED))
        ForceDefaultPosition.invalidate()
    }

    private fun <T : VanillaHud> fresh(hud: T): T {
        HudManager.activeInstances.removeAll { it::class == hud::class }
        ConfigManager.active().delete("huds/${hud.id}")
        // make() returns a new instance of the hud's own class
        @Suppress("UNCHECKED_CAST")
        val instance = hud.make() as T
        instance.useGuiScale = true
        instance.customScale = 1f
        HudManager.activeInstances.add(instance)
        made.add(instance)
        return instance
    }

    // reads the drop in creative from here, since there is no player to ask
    private class NameHud : HeldItemTooltipHud() {
        var drop = 0f
        override val vanillaDrop get() = drop
    }

    private inner class Cluster(w: Int = 640, h: Int = 360) {
        val hotbar = fresh(HotbarHud())
        val xp = fresh(ExperienceBarHud())
        val level = fresh(ExperienceLevelHud())
        val health = fresh(HealthHud())
        val armor = fresh(ArmorHud())
        val hunger = fresh(HungerHud())
        val air = fresh(AirHud())
        val name = fresh(NameHud())
        val bars: List<VanillaHud> = listOf(xp, level, health, armor, hunger, air, name)

        init {
            screen(w, h)
            (bars + hotbar).forEach { it.queueForceDefault() }
            repeat(2) { pass() }
        }

        fun places() = bars.map { it.x to it.y }
    }

    private fun screen(w: Int, h: Int) {
        HudManager.guiScreenWidth = w.toFloat()
        HudManager.guiScreenHeight = h.toFloat()
        pass()
    }

    // one client tick and the frame after it, in which OneConfig measures the sizes last, as on 1.8.9
    private fun pass() {
        ForceDefaultPosition.tick()
        VanillaHud.refreshAll()
        made.forEach { it.reseedDefaultForScreen() }
        nextFrame()
        made.forEach { it.frameMinimumSize() }
    }

    private fun nextFrame() {
        val frame = HudManager::class.java.getDeclaredField("frameId").apply { isAccessible = true }
        frame.setLong(null, frame.getLong(null) + 1)
    }

    private fun dock(hud: RotatableHud, side: Int) {
        // OneConfig may not have measured it yet in this frame
        nextFrame()
        checkNotNull(hud.tree).getProp("side").setAs(side)
    }

    // what a profile looks like that an earlier version saved: the bars still hang from the docked one
    private fun loadDocked(hud: RotatableHud, side: Int) {
        hud.side = side
        repeat(2) { pass() }
        hud.leftBarsHanging = true
    }

    private fun drag(hud: VanillaHud, dx: Float, dy: Float) {
        editing(true)
        val x = hud.x + dx
        val y = hud.y + dy
        hud.x = x
        hud.y = y
        pass()
        editing(false)
    }

    // previews like the editor does, which itself asks for the current world
    private fun editing(open: Boolean) {
        HudManager::class.java.getDeclaredField("isConfigUiOpen").apply { isAccessible = true }.setBoolean(null, open)
    }

    private fun assertPlaces(expected: List<Pair<Float, Float>>, cluster: Cluster, what: String) = assertPlaces(expected, cluster.bars, what)

    private fun assertPlaces(expected: List<Pair<Float, Float>>, bars: List<VanillaHud>, what: String) {
        for ((bar, at) in bars.zip(expected)) {
            // OneConfig rounds the place of a HUD without an anchor, which moves an odd size by half a pixel. The item
            // name also hangs from the hotbar with its shadow, a pixel above the place vanilla draws it at.
            val slack = if (bar is HeldItemTooltipHud) 1f else 0.5f
            assertEquals(at.first, bar.x, slack, "${bar.title} x $what")
            assertEquals(at.second, bar.y, slack, "${bar.title} y $what")
        }
    }

    @Test
    fun `the bars keep their usual place while the hotbar is docked to another side`() {
        val c = Cluster()
        for ((w, h) in SCREENS) {
            screen(w, h)
            val usual = c.places()
            for (side in SIDES) {
                dock(c.hotbar, side)
                assertPlaces(usual, c, "right after docking to side $side on ${w}x$h")
                repeat(3) { pass() }
                assertPlaces(usual, c, "docked to side $side on ${w}x$h")
                assertEquals(if (side == RotatableHud.RIGHT) w - 22f else if (side == RotatableHud.LEFT) 0f else w / 2 - 91f, c.hotbar.x, 0.5f)
                assertEquals(if (side == RotatableHud.TOP) 0f else h / 2 - 91f, c.hotbar.y, 0.5f)

                dock(c.hotbar, RotatableHud.BOTTOM)
                repeat(3) { pass() }
                assertPlaces(usual, c, "back from side $side on ${w}x$h")
                assertEquals(h - 22f, c.hotbar.y, 0.01f, "the hotbar is back at the bottom from side $side")
                assertSame(c.hotbar, c.xp.anchorParent)
                assertSame(c.hotbar, c.name.anchorParent)
                assertTrue(c.bars.all { it.onDefaultAnchor }, "every bar counts as unmoved again")
            }
        }
    }

    @Test
    fun `the bars follow the screen while the hotbar is docked`() {
        val c = Cluster()
        val usual = SCREENS.associateWith { (w, h) ->
            screen(w, h)
            c.places()
        }
        dock(c.hotbar, RotatableHud.TOP)
        for ((at, places) in usual) {
            screen(at.first, at.second)
            assertPlaces(places, c, "docked on ${at.first}x${at.second}")
        }
    }

    @Test
    fun `bars go to their usual place when the hotbar was moved before it was docked`() {
        val c = Cluster()
        val usual = c.places()
        drag(c.hotbar, -100f, -200f)
        val moved = c.places()
        assertEquals(usual[0].second - 200f, moved[0].second, 0.01f)

        dock(c.hotbar, RotatableHud.LEFT)
        repeat(2) { pass() }
        assertPlaces(usual, c, "docked")

        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertPlaces(moved, c, "undocked")
    }

    @Test
    fun `moving the hotbar to an edge by hand never lets go of the bars`() {
        val c = Cluster()
        val usual = c.places()
        val startX = c.hotbar.x
        val startY = c.hotbar.y
        for ((x, y) in listOf(0f to 0f, 1f to 0f, 0f to 3f, 458f to 0f, 229f to 1f, 0f to 338f, 229f to 170f)) {
            drag(c.hotbar, x - c.hotbar.x, y - c.hotbar.y)
            repeat(2) { pass() }
            assertPlaces(usual.map { it.first + x - startX to it.second + y - startY }, c, "with the hotbar at $x, $y")
            assertSame(c.hotbar, c.xp.anchorParent)
        }
    }

    @Test
    fun `a bar the player moved stays where it is and hangs from the hotbar again afterwards`() {
        val c = Cluster()
        drag(c.xp, 12f, -30f)
        drag(c.name, -40f, -50f)
        val moved = c.places()
        val offsets = listOf(c.xp, c.name).map { it.anchorOffsetX to it.anchorOffsetY }

        for (side in SIDES) {
            dock(c.hotbar, side)
            assertPlaces(moved, c, "right after docking to side $side")
            repeat(3) { pass() }
            assertPlaces(moved, c, "docked to side $side")

            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertPlaces(moved, c, "back from side $side")
            assertSame(c.hotbar, c.xp.anchorParent)
            assertEquals(offsets, listOf(c.xp, c.name).map { it.anchorOffsetX to it.anchorOffsetY })
        }

        drag(c.hotbar, 5f, -7f)
        assertPlaces(moved.map { it.first + 5f to it.second - 7f }, c, "after moving the hotbar")
    }

    @Test
    fun `a moved bar keeps its offset even when that puts it on its usual place`() {
        val c = Cluster()
        val usual = c.places()
        drag(c.xp, 30f, 0f)
        drag(c.hotbar, -30f, 0f)
        assertEquals(usual[0].first, c.xp.x, 0.01f)
        val offset = c.xp.anchorOffsetX

        repeat(2) {
            dock(c.hotbar, RotatableHud.TOP)
            repeat(3) { pass() }
            assertEquals(usual[0].first, c.xp.x, 0.01f)
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertEquals(usual[0].first, c.xp.x, 0.01f)
            assertEquals(offset, c.xp.anchorOffsetX, 0.01f)
        }
        drag(c.hotbar, 10f, 0f)
        assertEquals(usual[0].first + 10f, c.xp.x, 0.01f, "it still hangs from the hotbar")
        drag(c.hotbar, -10f, 0f)

        dock(c.hotbar, RotatableHud.TOP)
        pass()
        screen(427, 240)
        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        screen(640, 360)
        repeat(2) { pass() }
        assertEquals(usual[0].first, c.xp.x, 0.5f, "after a resize")
        assertEquals(offset, c.xp.anchorOffsetX, 0.01f, "after a resize")
    }

    @Test
    fun `moved bars further up stay as well when the ones below go back to their usual place`() {
        val c = Cluster()
        val usual = c.places()
        drag(c.hotbar, 0f, -60f)
        drag(c.health, 12f, -30f)
        val moved = c.places()
        // the armor hangs from the hearts
        val stays = setOf<VanillaHud>(c.health, c.armor)

        for (side in SIDES) {
            dock(c.hotbar, side)
            repeat(3) { pass() }
            assertPlaces(c.bars.indices.map { if (c.bars[it] in stays) moved[it] else usual[it] }, c, "docked to side $side")
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertPlaces(moved, c, "back from side $side")
            assertSame(c.xp, c.health.anchorParent)
        }
    }

    @Test
    fun `moved bars stay even if the hotbar was only moved by a pixel`() {
        val c = Cluster()
        drag(c.hotbar, 0f, -1f)
        drag(c.level, 20f, -30f)
        val y = c.level.y
        dock(c.hotbar, RotatableHud.TOP)
        repeat(3) { pass() }
        assertEquals(y, c.level.y, 0.5f)
    }

    @Test
    fun `bars moved by half a pixel or partly off the screen stay as well`() {
        for ((bar, hotbar) in listOf((0f to -0.5f) to (-130f to -65f), (40f to -30f) to (200f to 50f))) {
            val c = Cluster()
            drag(c.xp, bar.first, bar.second)
            drag(c.hotbar, hotbar.first, hotbar.second)
            val at = c.xp.x to c.xp.y
            dock(c.hotbar, RotatableHud.TOP)
            repeat(3) { pass() }
            assertEquals(at.first, c.xp.x, 0.5f)
            assertEquals(at.second, c.xp.y, 0.5f)
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertEquals(at, c.xp.x to c.xp.y)
        }
    }

    @Test
    fun `picking another growth anchor for a held bar doesn't let go of it`() {
        // the second one leaves the experience bar on its usual place
        for ((dx, dy, hotbarX) in listOf(Triple(12f, -30f, 0f), Triple(30f, 0f, -30f))) {
            val c = Cluster()
            drag(c.xp, dx, dy)
            drag(c.hotbar, hotbarX, 0f)
            val at = c.xp.x to c.xp.y
            dock(c.hotbar, RotatableHud.TOP)
            pass()
            editing(true)
            c.xp.setGrowthAnchorKeepingPosition(HudAnchor.BottomLeft)
            pass()
            editing(false)
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(2) { pass() }
            assertEquals(at, c.xp.x to c.xp.y)
            assertSame(c.hotbar, c.xp.anchorParent)
        }
    }

    @Test
    fun `an item name the player put below a docked hotbar stays there in creative`() {
        val c = Cluster()
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        editing(true)
        c.name.anchorTo(c.hotbar, HudAnchor.Bottom, HudAnchor.Top)
        editing(false)
        drag(c.name, 0f, 24f - c.name.y)
        c.name.drop = 14f
        repeat(2) { pass() }
        assertEquals(24f, c.name.y, 0.01f)
    }

    @Test
    fun `a hotbar anchored to a held bar keeps that anchor`() {
        val c = Cluster()
        drag(c.xp, 12f, -30f)
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        val y = c.xp.y
        editing(true)
        c.hotbar.anchorTo(c.xp, HudAnchor.Top, HudAnchor.Bottom)
        editing(false)
        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(3) { pass() }
        assertSame(c.xp, c.hotbar.anchorParent)
        assertNull(c.xp.anchorParent)
        assertEquals(y, c.xp.y, 0.5f)
    }

    @Test
    fun `an item name hanging from another bar doesn't take on the drop in creative while held`() {
        val c = Cluster()
        editing(true)
        c.name.anchorTo(c.xp, HudAnchor.Top, HudAnchor.Bottom)
        editing(false)
        drag(c.name, 0f, -50f)
        val y = c.name.y
        dock(c.xp, RotatableHud.TOP)
        c.name.drop = 14f
        repeat(2) { pass() }
        dock(c.xp, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertEquals(y, c.name.y, 0.01f)
    }

    @Test
    fun `a bar the player put back exactly counts as unmoved`() {
        // OneConfig rounds the stored place on an odd width, so only the offset tells
        val c = Cluster(427, 240)
        val usual = c.places()
        drag(c.xp, 20f, -40f)
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        dock(c.hotbar, RotatableHud.BOTTOM)
        pass()
        drag(c.xp, -20f, 40f)
        drag(c.hotbar, 0f, -60f)
        dock(c.hotbar, RotatableHud.TOP)
        repeat(3) { pass() }
        assertPlaces(usual, c, "docked")
    }

    @Test
    fun `hearts the player anchored to the hotbar itself stay and hang from it again afterwards`() {
        val c = Cluster()
        editing(true)
        c.health.anchorTo(c.hotbar, HudAnchor.TopLeft, HudAnchor.BottomLeft)
        editing(false)
        drag(c.health, 0f, -5f)
        val moved = c.places()
        for (side in SIDES) {
            dock(c.hotbar, side)
            repeat(3) { pass() }
            assertPlaces(moved, c, "docked to side $side")
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertPlaces(moved, c, "back from side $side")
            assertSame(c.hotbar, c.health.anchorParent)
        }
    }

    @Test
    fun `resetting the settings of a moved bar while the hotbar is docked keeps its anchor`() {
        val c = Cluster()
        drag(c.xp, 12f, -30f)
        val moved = c.places()
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        resetAllHudProperties(c.xp)
        repeat(2) { pass() }
        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertPlaces(moved, c, "undocked")
        assertSame(c.hotbar, c.xp.anchorParent)
    }

    @Test
    fun `moved bars stay on odd screen widths too`() {
        val c = Cluster(427, 240)
        editing(true)
        c.hotbar.setAbsolutePosition(c.hotbar.x - 1f, c.hotbar.y)
        editing(false)
        pass()
        drag(c.health, 12f, -30f)
        val x = c.health.x
        dock(c.hotbar, RotatableHud.TOP)
        repeat(3) { pass() }
        assertEquals(x, c.health.x, 0.5f)
    }

    @Test
    fun `bars another mod scales can be docked too`() {
        val c = Cluster()
        for (hud in listOf(c.hotbar, c.xp)) {
            hud.foreignOuter = ForeignPlacement(2f, 0f, 0f, 320, 180, 0f, 0f)
            hud.foreignUpdated()
        }
        repeat(3) { pass() }
        val x = c.xp.x
        val y = c.xp.y
        dock(c.xp, RotatableHud.TOP)
        repeat(3) { pass() }
        assertEquals(48f, c.xp.y, 0.01f)
        dock(c.xp, RotatableHud.BOTTOM)
        repeat(3) { pass() }
        assertEquals(x to y, c.xp.x to c.xp.y)
    }

    @Test
    fun `a bar moved while the hotbar is docked stays there afterwards`() {
        val c = Cluster()
        drag(c.xp, 12f, -30f)
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        drag(c.xp, 7f, -11f)
        val moved = c.places()

        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertPlaces(moved, c, "undocked")
    }

    @Test
    fun `a moved bar reset while the hotbar is docked goes back to hanging from it as usual`() {
        val c = Cluster()
        val usual = c.places()
        drag(c.xp, 12f, -30f)
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        resetHudPosition(c.xp)
        repeat(2) { pass() }
        assertPlaces(usual, c, "reset while docked")

        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertPlaces(usual, c, "undocked")
        assertTrue(c.xp.onDefaultAnchor)
    }

    @Test
    fun `an item name reset while the hotbar is docked drops in creative again`() {
        val c = Cluster()
        drag(c.name, 30f, -40f)
        dock(c.hotbar, RotatableHud.TOP)
        pass()
        resetHudPosition(c.name)
        repeat(2) { pass() }
        val y = c.name.y
        c.name.drop = 14f
        repeat(2) { pass() }
        assertEquals(y + 14f, c.name.y, 0.01f)
    }

    @Test
    fun `bars an earlier version left hanging from a docked hotbar are put back`() {
        val c = Cluster()
        val usual = c.places()
        val customized = ProfileStateFiles.path(ConfigManager.active().folder, ProfileStateFiles.CUSTOMIZED)
        Files.createDirectories(customized.parent)
        for (drop in listOf(0f, 14f)) {
            Files.write(customized, listOf("vanillahud-experience.json", "vanillahud-itemtooltip.json"))
            ForceDefaultPosition.invalidate()
            loadDocked(c.hotbar, RotatableHud.TOP)
            // the profile may have been saved in the other game mode
            c.name.drop = drop

            repeat(3) { pass() }
            assertPlaces(usual.dropLast(1) + (usual.last().first to usual.last().second + drop), c, "after the update")
            assertEquals(emptyList<String>(), Files.readAllLines(customized), "they don't count as moved by the player")

            dock(c.hotbar, RotatableHud.BOTTOM)
            c.name.drop = 0f
            repeat(3) { pass() }
        }
    }

    @Test
    fun `moved bars an earlier version took along come back`() {
        for (side in SIDES) {
            val c = Cluster()
            drag(c.xp, 120f, -30f)
            drag(c.name, 30f, -40f)
            val moved = c.places()
            loadDocked(c.hotbar, side)
            repeat(3) { pass() }
            assertPlaces(moved, c, "docked to side $side")
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertPlaces(moved, c, "back from side $side")
            assertSame(c.hotbar, c.xp.anchorParent)
        }
    }

    @Test
    fun `an item name an earlier version left hanging keeps its offset in the other game mode`() {
        for (offset in listOf(-40f, -14f, 14f)) for (saved in listOf(0f, 14f)) {
            val c = Cluster()
            c.name.drop = saved
            repeat(2) { pass() }
            drag(c.name, 0f, offset)
            val y = c.name.y
            loadDocked(c.hotbar, RotatableHud.TOP)
            c.name.drop = 14f - saved
            repeat(3) { pass() }
            c.name.drop = saved
            repeat(2) { pass() }
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(3) { pass() }
            assertEquals(y, c.name.y, 0.01f, "moved by $offset with a drop of $saved")
        }
    }

    @Test
    fun `moved bars further up stay as well when an earlier version left the ones below hanging`() {
        val c = Cluster()
        drag(c.hotbar, 0f, -60f)
        drag(c.health, 12f, -30f)
        val x = c.health.x
        val y = c.health.y
        loadDocked(c.hotbar, RotatableHud.TOP)
        repeat(3) { pass() }
        assertEquals(x, c.health.x, 0.5f)
        assertEquals(y, c.health.y, 0.5f)
        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(3) { pass() }
        assertEquals(x to y, c.health.x to c.health.y)
    }

    @Test
    fun `a moved experience bar keeps its anchor when it is docked itself`() {
        val c = Cluster()
        drag(c.xp, 0f, 140f - c.xp.y)
        val at = c.xp.x to c.xp.y
        dock(c.xp, RotatableHud.LEFT)
        repeat(3) { pass() }
        assertSame(c.hotbar, c.xp.anchorParent)
        dock(c.xp, RotatableHud.BOTTOM)
        repeat(3) { pass() }
        assertEquals(at, c.xp.x to c.xp.y)
    }

    @Test
    fun `a bar the player placed next to a docked hotbar stays when that goes to another side`() {
        val c = Cluster()
        dock(c.hotbar, RotatableHud.LEFT)
        repeat(3) { pass() }
        editing(true)
        c.xp.anchorTo(c.hotbar, HudAnchor.Right, HudAnchor.Left)
        editing(false)
        drag(c.xp, 24f - c.xp.x, 0f)
        repeat(2) { pass() }
        val x = c.xp.x
        dock(c.hotbar, RotatableHud.TOP)
        repeat(3) { pass() }
        assertEquals(x, c.xp.x, 0.5f)
    }

    @Test
    fun `a bar the player placed next to a docked hotbar stays there`() {
        val c = Cluster()
        dock(c.hotbar, RotatableHud.TOP)
        repeat(2) { pass() }
        editing(true)
        c.xp.anchorTo(c.hotbar, HudAnchor.Bottom, HudAnchor.Top)
        repeat(2) { pass() }
        assertSame(c.hotbar, c.xp.anchorParent, "picking the hotbar as the anchor is the player's choice")
        screen(700, 400)
        screen(640, 360)
        assertSame(c.hotbar, c.xp.anchorParent, "also after a resize")
        editing(false)
        drag(c.xp, 0f, 24f - c.xp.y)
        repeat(2) { pass() }
        assertSame(c.hotbar, c.xp.anchorParent)
        assertEquals(24f, c.xp.y, 0.01f)
        assertEquals(24f - 10f, c.health.y, 0.01f, "the hearts follow the experience bar")

        drag(c.hotbar, 3f, 40f)
        screen(800, 450)
        assertSame(c.hotbar, c.xp.anchorParent)
        assertEquals(64f, c.xp.y, 0.01f, "and it still follows the hotbar")

        drag(c.xp, 150f, 0f)
        screen(320, 240)
        screen(800, 450)
        assertSame(c.hotbar, c.xp.anchorParent, "also after it didn't fit the screen")
    }

    @Test
    fun `docking the experience bar on its own leaves the bars above it at the bottom`() {
        val c = Cluster()
        val usual = c.places()
        for (side in SIDES) {
            dock(c.xp, side)
            repeat(2) { pass() }
            assertPlaces(usual.drop(1), c.bars.drop(1), "with the experience bar on side $side")
            // as far from that edge as it usually is from the bottom, past the place of the hotbar
            when (side) {
                RotatableHud.LEFT -> assertEquals(24f, c.xp.x, 0.01f)
                RotatableHud.TOP -> assertEquals(24f, c.xp.y, 0.01f)
                RotatableHud.RIGHT -> assertEquals(640f - 24f - 5f, c.xp.x, 0.01f)
            }
            dock(c.xp, RotatableHud.BOTTOM)
            repeat(2) { pass() }
            assertPlaces(usual, c, "back from side $side")
        }
    }

    @Test
    fun `a bar can be docked next to the docked hotbar in either order`() {
        val c = Cluster()
        dock(c.hotbar, RotatableHud.TOP)
        dock(c.xp, RotatableHud.TOP)
        repeat(2) { pass() }
        assertEquals(24f, c.xp.y, 0.01f, "hotbar first")

        dock(c.hotbar, RotatableHud.BOTTOM)
        dock(c.xp, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        dock(c.xp, RotatableHud.TOP)
        dock(c.hotbar, RotatableHud.TOP)
        repeat(2) { pass() }
        assertEquals(24f, c.xp.y, 0.01f, "experience bar first")
    }

    @Test
    fun `extra rows still stack upwards from the usual place`() {
        val c = Cluster()
        StatRows.healthRowsOverride = 3
        StatRows.mountRowsOverride = 2
        repeat(2) { pass() }
        val usual = c.places()
        dock(c.hotbar, RotatableHud.TOP)
        repeat(2) { pass() }
        assertPlaces(usual, c, "with extra rows")
        StatRows.healthRowsOverride = 1
        StatRows.mountRowsOverride = 1
        repeat(2) { pass() }
        val single = c.places()
        dock(c.hotbar, RotatableHud.BOTTOM)
        repeat(2) { pass() }
        assertPlaces(single, c, "undocked with single rows")
    }

    @Test
    fun `the item name still drops in creative`() {
        val c = Cluster()
        for (moved in listOf(false, true)) {
            if (moved) drag(c.name, 30f, -40f)
            val survival = c.places()
            c.name.drop = 14f
            repeat(2) { pass() }
            val creative = c.places()
            assertEquals(survival.last().second + 14f, creative.last().second, 0.01f)

            dock(c.hotbar, RotatableHud.TOP)
            repeat(2) { pass() }
            assertPlaces(creative, c, "docked in creative")
            c.name.drop = 0f
            repeat(2) { pass() }
            if (!moved) assertPlaces(survival, c, "docked in survival")
            dock(c.hotbar, RotatableHud.BOTTOM)
            repeat(2) { pass() }
            assertPlaces(survival, c, "undocked in survival")
        }
    }

    @Test
    fun `previews and elements drawn as vanilla change nothing about the places`() {
        val c = Cluster()
        val usual = c.places()
        dock(c.hotbar, RotatableHud.LEFT)
        pass()
        editing(true)
        repeat(2) { pass() }
        assertPlaces(usual, c, "in a preview")
        editing(false)
        for (hud in listOf(c.hotbar, c.xp)) {
            VanillaHudApi.setDrawnAsVanilla(hud.hudId, true)
            repeat(2) { pass() }
            assertPlaces(usual, c, "with ${hud.title} drawn as vanilla")
            VanillaHudApi.clear()
        }
        repeat(2) { pass() }
        assertPlaces(usual, c, "afterwards")
    }
}
