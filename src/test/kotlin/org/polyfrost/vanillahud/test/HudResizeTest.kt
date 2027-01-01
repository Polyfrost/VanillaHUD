package org.polyfrost.vanillahud.test

import org.polyfrost.gradle.test.TestBootstrap
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudAnchor
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.hud.v1.Section
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.internal.ui.hud.resetAllHudProperties
import org.polyfrost.oneconfig.internal.ui.hud.resetHudPosition
import org.polyfrost.vanillahud.api.VanillaHudApi
import org.polyfrost.vanillahud.hud.AirHud
import org.polyfrost.vanillahud.hud.ActionBarHud
import org.polyfrost.vanillahud.hud.ArmorHud
import org.polyfrost.vanillahud.hud.ExperienceBarHud
import org.polyfrost.vanillahud.hud.ExperienceLevelHud
import org.polyfrost.vanillahud.hud.HealthHud
import org.polyfrost.vanillahud.hud.HeldItemTooltipHud
import org.polyfrost.vanillahud.hud.HotbarHud
import org.polyfrost.vanillahud.hud.HungerHud
import org.polyfrost.vanillahud.hud.StatRows
import org.polyfrost.vanillahud.hud.TitleHud
import org.polyfrost.vanillahud.hud.hungerShown
import org.polyfrost.vanillahud.hud.VanillaHud
import org.polyfrost.vanillahud.render.HudCapture
import org.polyfrost.vanillahud.render.HudTransform
import org.polyfrost.vanillahud.util.ForceDefaultPosition
import org.polyfrost.vanillahud.util.ProfileStateFiles
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.ceil

class HudResizeTest {
    companion object {
        private val SCREENS = listOf(320 to 240, 427 to 240, 504 to 317, 640 to 360, 641 to 361, 960 to 540, 1920 to 1080)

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
        StatRows.healthRowsOverride = null
        StatRows.mountRowsOverride = null
        HudTransform.resetFrame()
        Files.deleteIfExists(ProfileStateFiles.path(ConfigManager.active().folder, ProfileStateFiles.CUSTOMIZED))
        ForceDefaultPosition.invalidate()
    }

    private fun screen(w: Int, h: Int) {
        HudManager.guiScreenWidth = w.toFloat()
        HudManager.guiScreenHeight = h.toFloat()
        VanillaHud.refreshAll()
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
        HudTransform.resetFrame()
        return instance
    }

    private fun settled(hud: VanillaHud) {
        hud.queueForceDefault()
        VanillaHud.refreshAll()
    }

    private fun assertAt(hud: VanillaHud, x: Float, y: Float, w: Int, h: Int) {
        assertEquals(x, hud.x, 0.01f, "${hud.title} x on a ${w}x$h screen")
        assertEquals(y, hud.y, 0.01f, "${hud.title} y on a ${w}x$h screen")
    }

    private class Cluster {
        val hotbar = HotbarHud()
        val health = HealthHud()
        val armor = ArmorHud()
        val hunger = HungerHud()
        val air = AirHud()
        val xp = ExperienceBarHud()
        val level = ExperienceLevelHud()
    }

    private fun cluster(): List<VanillaHud> {
        val c = Cluster()
        return listOf(fresh(c.hotbar), fresh(c.health), fresh(c.armor), fresh(c.hunger), fresh(c.air), fresh(c.xp), fresh(c.level))
    }

    /** what drawing a frame does to a hud whose content changed size */
    private fun measured(huds: List<VanillaHud>) {
        screen(640, 360)
        huds.forEach { it.reseedDefaultForScreen() }
    }

    private fun vanillaLayout(w: Int, h: Int): List<Pair<Float, Float>> {
        val cx = w / 2f
        return listOf(
            cx - 91f to h - 22f,
            cx - 91f to h - 39f,
            cx - 91f to h - 49f,
            cx + 10f to h - 39f,
            cx + 10f to h - 49f,
            cx - 91f to h - 29f,
            cx - 9f to h - 35f,
        )
    }

    @Test
    fun `the hotbar cluster sits where vanilla draws it on every screen and stays there through resizes`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        repeat(3) {
            for ((w, h) in SCREENS + SCREENS.reversed()) {
                screen(w, h)
                huds.zip(vanillaLayout(w, h)).forEach { (hud, at) -> assertAt(hud, at.first, at.second, w, h) }
            }
        }
    }

    @Test
    fun `the status bars hang off the bar below them by default and follow the hotbar when it moves`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val hotbar = huds[0]
        val health = huds[1]
        val armor = huds[2]
        val hunger = huds[3]
        val air = huds[4]
        val xp = huds[5]
        val level = huds[6]
        val parents = listOf(health to xp, armor to health, hunger to xp, air to hunger, xp to hotbar, level to xp)
        for ((bar, parent) in parents) {
            assertSame(parent, bar.anchorParent, "${bar.title} should be anchored to ${parent.title}")
            assertTrue(bar.onDefaultAnchor, "${bar.title} should still count as unmoved")
        }

        hotbar.cancelForceDefault()
        hotbar.movedByUser = true
        hotbar.x = 20f
        hotbar.y = 50f
        val expected = vanillaLayout(640, 360)
        for ((i, bar) in huds.withIndex().drop(1)) {
            assertEquals(expected[i].first - expected[0].first + 20f, bar.x, 0.01f, "${bar.title} x")
            assertEquals(expected[i].second - expected[0].second + 50f, bar.y, 0.01f, "${bar.title} y")
        }
    }

    @Test
    fun `extra heart rows grow the health box and leave the armor hanging off it`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val health = huds[1]
        val armor = huds[2]
        val gap = health.y - armor.y
        val bottom = health.y + health.height

        StatRows.healthRowsOverride = 3
        measured(huds)
        // three rows of 9 apart, so two more than the first
        assertEquals(9f + 2 * 9f, health.height, 0.01f, "health height")
        assertEquals(bottom, health.y + health.height, 0.01f, "health keeps its bottom")
        assertEquals(gap, health.y - armor.y, 0.01f, "armor keeps hanging off the top of health")
        assertSame(health, armor.anchorParent)

        StatRows.healthRowsOverride = 1
        measured(huds)
        assertEquals(9f, health.height, 0.01f)
        assertEquals(gap, health.y - armor.y, 0.01f)
    }

    @Test
    fun `the item name and action bar go up with the rows that would cover them`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach(::settled)
        val armor = huds[2]
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false

        StatRows.healthRowsOverride = 1
        measured(all)
        assertEquals(0f, name.boxLift(), 0.01f, "one row leaves the item name alone")
        assertEquals(0f, bar.boxLift(), 0.01f, "one row leaves the action bar alone")

        for (rows in 2..4) {
            StatRows.healthRowsOverride = rows
            measured(all)
            val nameBottom = name.y + name.boxHeight - name.boxLift()
            val barBottom = bar.y + bar.boxHeight - bar.boxLift()
            assertEquals((rows - 1f) * StatRows.healthRowHeight(rows), name.boxLift(), 0.01f, "item name goes up as far as $rows rows do")
            assertTrue(nameBottom <= armor.y, "item name clears the armor over $rows rows")
            assertTrue(barBottom <= name.y - name.boxLift(), "action bar clears the item name over $rows rows")
        }

        name.y = 100f
        assertEquals(0f, name.boxLift(), 0.01f, "an item name placed away from the bars stays put")
    }

    @Test
    fun `the item name background goes up with its text`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val all = huds + name
        all.forEach(::settled)
        val armor = huds[2]
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false
        StatRows.healthRowsOverride = 3
        measured(all)
        val lift = name.boxLift()
        assertTrue(lift > 0f)
        val box = HudTransform.boxTop(name.y, lift)
        assertEquals(name.y - lift, box, 0.01f, "the box goes up as far as the text")
        assertTrue(box + name.boxHeight <= armor.y, "the background clears the armor")
    }

    @Test
    fun `the editor preview does not lift the item name or action bar`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach(::settled)
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false
        StatRows.healthRowsOverride = 3
        measured(all)
        assertTrue(name.boxLift() > 0f, "three rows lift the item name in game")
        editorOpen(true)
        try {
            assertEquals(0f, name.boxLift(), 0.01f, "item name stays put in the editor")
            assertEquals(0f, bar.boxLift(), 0.01f, "action bar stays put in the editor")
        } finally {
            editorOpen(false)
        }
    }

    @Test
    fun `the action bar still clears the rows when no item name is shown`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(NoItemNameHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach(::settled)
        val armor = huds[2]
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false
        for (rows in 1..4) {
            StatRows.healthRowsOverride = rows
            measured(all)
            assertTrue(bar.y + bar.boxHeight - bar.boxLift() <= armor.y, "action bar clears the armor over $rows rows")
        }
    }

    @Test
    fun `the item name clears armor hung off the middle of the hearts`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val all = huds + name
        all.forEach(::settled)
        val health = huds[1]
        val armor = huds[2]
        armor.anchorTo(health, HudAnchor.Left)
        StatRows.healthRowsOverride = 1
        measured(all)
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = armor.x
        name.y = armor.y - name.boxHeight
        name.movedByUser = false
        for (rows in 2..4) {
            StatRows.healthRowsOverride = rows
            measured(all)
            assertTrue(name.boxLift() > 0f, "armor on the middle of $rows rows lifts the item name")
            assertTrue(name.y + name.boxHeight - name.boxLift() <= armor.y + 0.01f, "item name clears the armor over $rows rows")
        }
    }

    @Test
    fun `an action bar moved away from the item name is not lifted with it`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach(::settled)
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false
        bar.cancelForceDefault()
        bar.clearAnchor()
        bar.movedByUser = true
        bar.x = 600f
        bar.y = name.y - 12f
        StatRows.healthRowsOverride = 3
        measured(all)
        assertEquals(0f, bar.boxLift(), 0.01f)
    }

    @Test
    fun `hearts drawn as vanilla give the text no lift`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach(::settled)
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 320f - name.boxWidth / 2f
        name.y = 360f - 59f
        name.movedByUser = false
        StatRows.healthRowsOverride = 3
        measured(all)
        VanillaHudApi.setDrawnAsVanilla(huds[1].hudId, true)
        try {
            assertEquals(0f, name.boxLift(), 0.01f, "item name stays put")
            assertEquals(0f, bar.boxLift(), 0.01f, "action bar stays put")
        } finally {
            VanillaHudApi.clear()
        }
    }

    private fun editorOpen(open: Boolean) {
        HudManager::class.java.getDeclaredField("isEditorOpen").apply { isAccessible = true }.setBoolean(null, open)
    }

    private class SizedNameHud : HeldItemTooltipHud() {
        var size = 70f
        var savedSize: Float? = null
        var drop = 0f
        override val naturalWidth get() = if (previewing) savedSize ?: size else size
        override val vanillaDrop get() = if (previewing) 0f else drop
    }

    private fun assertClears(name: VanillaHud, armor: VanillaHud) {
        for (rows in 2..6) {
            StatRows.healthRowsOverride = rows
            screen(640, 360)
            ForceDefaultPosition.tick()
            HudManager.activeInstances.filterIsInstance<VanillaHud>().forEach { it.reseedDefaultForScreen() }
            assertTrue(name.boxLift() > 0f, "$rows rows lift the item name")
            assertTrue(name.y + name.boxHeight - name.boxLift() <= armor.y, "item name clears the armor over $rows rows")
        }
    }

    private fun reloadProfile() {
        ForceDefaultPosition.invalidate()
        VanillaHud.forgetProfileStateAll()
        screen(640, 360)
        ForceDefaultPosition.tick()
        ForceDefaultPosition.repair()
    }

    private fun inEditor(edit: () -> Unit) {
        HudManager.isConfigUiOpen = true
        try {
            edit()
            ForceDefaultPosition.tick()
        } finally {
            HudManager.isConfigUiOpen = false
        }
    }

    @OptIn(ExperimentalOneConfigUiApi::class)
    private fun detach(hud: VanillaHud) {
        val x = hud.x
        val y = hud.y
        hud.withSystemPosition {
            hud.clearAnchor()
            hud.x = x
            hud.y = y
        }
    }

    private fun listAsMoved(hud: VanillaHud): Path {
        val list = ProfileStateFiles.path(ConfigManager.active().folder, ProfileStateFiles.CUSTOMIZED)
        Files.createDirectories(list.parent)
        Files.write(list, listOf(hud.hudId))
        hud.listedByOldVersion = true
        return list
    }

    private fun placeByHand(hud: VanillaHud, x: Float, y: Float) = inEditor {
        hud.clearAnchor()
        hud.x = x
        hud.y = y
    }

    @Test
    fun `text whose growth anchor was changed in the editor still goes up with the rows`() {
        for (anchored in listOf(true, false)) {
            for (size in listOf(77f, 78f)) {
                StatRows.healthRowsOverride = null
                screen(640, 360)
                val huds = cluster()
                val name = fresh(SizedNameHud())
                val bar = fresh(ActionBarHud())
                ForceDefaultPosition.tick()
                measured(huds + name + bar)
                name.size = size
                measured(huds + name + bar)
                if (!anchored) detach(name)
                inEditor {
                    name.setGrowthAnchorKeepingPosition(HudAnchor.TopLeft)
                    bar.setGrowthAnchorKeepingPosition(HudAnchor.TopLeft)
                }
                assertEquals(anchored, name.isAnchored)
                assertEquals(false, ForceDefaultPosition.customized(name))
                assertEquals(false, ForceDefaultPosition.customized(bar))
                name.size = 120f
                assertClears(name, huds[2])
            }
        }
    }

    @Test
    fun `an item name listed as moved in its usual place is taken off the list when the profile loads`() {
        for (size in listOf(77f, 78f)) {
            StatRows.healthRowsOverride = null
            screen(640, 360)
            val huds = cluster()
            val name = fresh(SizedNameHud())
            ForceDefaultPosition.tick()
            measured(huds + name)
            name.size = size
            measured(huds + name)
            val list = listAsMoved(name)
            reloadProfile()
            assertEquals(emptyList<String>(), Files.readAllLines(list), "$size wide")
            assertClears(name, huds[2])
        }
    }

    @Test
    fun `an item name saved by its side is taken off the list whatever its width is at the next start`() {
        for (side in listOf(HudAnchor.TopLeft, HudAnchor.Top, HudAnchor.TopRight)) {
            StatRows.healthRowsOverride = null
            screen(640, 360)
            val huds = cluster()
            val name = fresh(SizedNameHud())
            ForceDefaultPosition.tick()
            measured(huds + name)
            detach(name)
            inEditor { name.setGrowthAnchorKeepingPosition(side) }
            name.savedSize = name.width
            val list = listAsMoved(name)
            name.size = 110f
            reloadProfile()
            assertEquals(emptyList<String>(), Files.readAllLines(list), "growing from $side")
        }
    }

    @Test
    fun `an item name is taken off the list whichever game mode the first world has`() {
        for (anchored in listOf(true, false)) {
            for (drop in listOf(0f, 14f)) {
                StatRows.healthRowsOverride = null
                screen(640, 360)
                val huds = cluster()
                val name = fresh(SizedNameHud())
                ForceDefaultPosition.tick()
                measured(huds + name)
                if (!anchored) detach(name)
                val list = listAsMoved(name)
                ForceDefaultPosition.invalidate()
                VanillaHud.forgetProfileStateAll()
                name.drop = 14f
                ForceDefaultPosition.tick()
                name.drop = drop
                measured(huds + name)
                ForceDefaultPosition.tick()
                ForceDefaultPosition.repair()
                assertEquals(emptyList<String>(), Files.readAllLines(list), "anchored $anchored, $drop lower")
            }
        }
    }

    @Test
    fun `an item name left in vanilla's place while the hotbar moved stays there`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(SizedNameHud())
        ForceDefaultPosition.tick()
        measured(huds + name)
        val x = name.x + 0.5f
        val y = name.y
        placeByHand(huds[0], 20f, 40f)
        placeByHand(name, x, y)
        name.listedByOldVersion = true
        reloadProfile()
        ForceDefaultPosition.tick()
        measured(huds + name)
        assertEquals(true, ForceDefaultPosition.customized(name))
        assertEquals(x, name.x, 0.01f)
        assertEquals(y, name.y, 0.01f)
    }

    @Test
    fun `a HUD resized by a corner keeps its place at the next start`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(SizedNameHud())
        ForceDefaultPosition.tick()
        measured(huds + name)
        inEditor {
            name.pinCorner(HudAnchor.TopLeft)
            ForceDefaultPosition.tick()
            name.customScale = 2f
            measured(huds + name)
            name.unpinCorner()
            name.settlePin()
        }
        val x = name.x
        val y = name.y
        name.listedByOldVersion = true
        reloadProfile()
        ForceDefaultPosition.tick()
        measured(huds + name)
        assertEquals(true, ForceDefaultPosition.customized(name))
        assertEquals(x, name.x, 0.01f)
        assertEquals(y, name.y, 0.01f)
    }

    @Test
    fun `an item name placed by hand next to its usual place stays there`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(SizedNameHud())
        ForceDefaultPosition.tick()
        measured(huds + name)
        val usualX = name.x
        val usualY = name.y
        for ((x, y) in listOf(usualX + 2f to usualY, usualX to usualY - 0.5f, usualX to usualY + 20f)) {
            StatRows.healthRowsOverride = null
            placeByHand(name, x, y)
            name.listedByOldVersion = true
            reloadProfile()
            ForceDefaultPosition.tick()
            StatRows.healthRowsOverride = 4
            measured(huds + name)
            assertEquals(true, ForceDefaultPosition.customized(name), "at $x, $y")
            assertEquals(x, name.x, 0.01f)
            assertEquals(y, name.y, 0.01f)
            assertEquals(0f, name.boxLift(), 0.01f, "at $x, $y")
        }
    }

    @Test
    fun `an item name moved by half a pixel after the list was checked stays there`() {
        screen(640, 360)
        val huds = cluster()
        val name = fresh(SizedNameHud())
        ForceDefaultPosition.tick()
        measured(huds + name)
        listAsMoved(name)
        reloadProfile()
        ForceDefaultPosition.tick()
        measured(huds + name)
        assertEquals(false, ForceDefaultPosition.customized(name))
        val x = name.x + 0.5f
        val y = name.y
        placeByHand(name, x, y)
        reloadProfile()
        ForceDefaultPosition.tick()
        measured(huds + name)
        assertEquals(true, ForceDefaultPosition.customized(name))
        assertEquals(x, name.x, 0.01f)
        assertEquals(y, name.y, 0.01f)
    }

    private class NoItemNameHud : HeldItemTooltipHud() {
        override fun hasContent() = false
    }

    @Test
    fun `at a bigger scale extra rows never bring the armor closer to the text`() {
        screen(427, 240)
        val huds = cluster()
        val name = fresh(HeldItemTooltipHud())
        val bar = fresh(ActionBarHud())
        val all = huds + name + bar
        all.forEach { it.customScale = 1.5f }
        all.forEach(::settled)
        val armor = huds[2]
        name.cancelForceDefault()
        name.clearAnchor()
        name.movedByUser = true
        name.x = 213.5f - name.boxWidth * 0.75f
        name.y = 165f
        name.movedByUser = false

        val gaps = (1..4).map { rows ->
            StatRows.healthRowsOverride = rows
            screen(427, 240)
            all.forEach { it.reseedDefaultForScreen() }
            armor.y - (name.y - name.boxLift()) to armor.y - (bar.y - bar.boxLift())
        }
        for (gap in gaps) {
            assertEquals(gaps[0].first, gap.first, 0.01f, "item name keeps its distance from the armor")
            assertEquals(gaps[0].second, gap.second, 0.01f, "action bar keeps its distance from the armor")
        }
    }

    @Test
    fun `mount hearts grow the hunger box and leave the air hanging off it`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val hunger = huds[3]
        val air = huds[4]
        //? if > 1.8.9 {
        val gap = hunger.y - air.y
        //?}
        val bottom = hunger.y + hunger.height

        StatRows.mountRowsOverride = 2
        measured(huds)
        assertEquals(19f, hunger.height, 0.01f, "hunger height")
        assertEquals(bottom, hunger.y + hunger.height, 0.01f, "hunger keeps its bottom")
        // the game draws the mount's top row 10 up and the bubbles above it, and the box starts where the content does
        assertEquals(360f - 39f - 10f, hunger.vanillaOriginY(640, 360), 0.01f, "hunger content origin")
        //? if > 1.8.9 {
        assertEquals(gap, hunger.y - air.y, 0.01f, "air keeps hanging off the top of hunger")
        assertEquals(360f - 49f - 10f, air.vanillaOriginY(640, 360), 0.01f, "air content origin")
        //?} else
        //assertEquals(360f - 49f, air.vanillaOriginY(640, 360), 0.01f, "air stays on the armor row")
        assertEquals(hunger.vanillaOriginY(640, 360), hunger.y, 0.01f, "hunger box starts at its content")
    }

    //? if = 1.8.9 {
    /*@Test
    fun `extra heart rows lift the air bubbles with the armor on 1_8_9`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val hunger = huds[3]
        val air = huds[4]

        StatRows.healthRowsOverride = 3
        measured(huds)
        assertEquals(360f - 49f - 18f, air.vanillaOriginY(640, 360), 0.01f, "air content origin")
        assertSame(hunger, air.anchorParent)
        assertEquals(air.vanillaOriginY(640, 360), air.y, 0.01f, "air sits at its content")
    }
    *///?}

    @Test
    fun `hunger slot follows what the game draws on a mount`() {
        //? if > 1.8.9 {
        assertTrue(hungerShown(statusBarsShown = false, riding = true, ridingLiving = true, mountHeartRows = 2), "mount hearts draw in creative")
        assertFalse(hungerShown(statusBarsShown = true, riding = true, ridingLiving = true, mountHeartRows = 0), "dead mount")
        //?} else
        //assertFalse(hungerShown(statusBarsShown = true, riding = true, ridingLiving = false, mountHeartRows = 0), "boat draws neither")
    }

    @Test
    fun `vanilla's row counts`() {
        assertEquals(1, StatRows.healthRows(20f, 20f, 0f))
        assertEquals(2, StatRows.healthRows(20f, 20f, 1f))
        assertEquals(2, StatRows.healthRows(20f, 20f, 20f))
        assertEquals(3, StatRows.healthRows(40f, 40f, 1f))
        assertEquals(10, StatRows.healthRowHeight(2))
        assertEquals(9, StatRows.healthRowHeight(3))
        assertEquals(3, StatRows.healthRowHeight(20))
        assertEquals(1, StatRows.mountRows(10))
        assertEquals(2, StatRows.mountRows(11))
        assertEquals(3, StatRows.mountRows(99))
    }

    @Test
    fun `the level always paints after the experience bar`() {
        screen(640, 360)
        val level = fresh(ExperienceLevelHud())
        val bar = fresh(ExperienceBarHud())
        val huds = HudManager.activeInstances
        assertTrue(huds.indexOf(level) < huds.indexOf(bar), "this order is the case under test")
        VanillaHud.keepOverlapsOrdered()
        assertTrue(huds.indexOf(level) > huds.indexOf(bar))
    }

    private fun assertBackOnHotbar(hotbar: VanillaHud, bar: VanillaHud, parent: VanillaHud) {
        ForceDefaultPosition.tick()
        assertSame(parent, bar.anchorParent, "${bar.title} should be anchored to ${parent.title} again")
        assertEquals(hotbar.x, bar.x, 0.01f, "${bar.title} x")
        assertEquals(hotbar.y - 17f, bar.y, 0.01f, "${bar.title} y")
    }

    @Test
    fun `resetting a status bar puts it back on the hotbar`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val hotbar = huds[0]
        val health = huds[1]
        val xp = huds[5]

        health.movedByUser = true
        health.x = 12f
        health.y = 34f
        resetHudPosition(health)
        assertBackOnHotbar(hotbar, health, xp)

        health.clearAnchor()
        health.x = 12f
        health.y = 34f
        resetHudPosition(health)
        assertBackOnHotbar(hotbar, health, xp)

        resetAllHudProperties(health)
        assertBackOnHotbar(hotbar, health, xp)

        hotbar.movedByUser = true
        hotbar.x = 20f
        hotbar.y = 50f
        health.x = 12f
        resetHudPosition(health)
        assertBackOnHotbar(hotbar, health, xp)
    }

    @Test
    fun `a status bar the user placed elsewhere stays there`() {
        screen(640, 360)
        val huds = cluster()
        huds.forEach(::settled)
        val health = huds[1]
        health.movedByUser = true
        health.clearAnchor()
        health.x = 12f
        health.y = 34f
        ForceDefaultPosition.tick()
        assertEquals(null, health.anchorParent)
        assertEquals(12f, health.x, 0.5f)
    }

    @Test
    fun `a status bar added before its first frame lands on its own size, not a stand-in`() {
        screen(640, 360)
        val health = fresh(HealthHud())
        health.setAbsolutePosition(320f - 91f, 360f - 39f)
        health.reseedDefaultForScreen()
        assertEquals(320f - 91f, health.x, 0.5f)
        assertEquals(360f - 39f, health.y, 0.5f)
    }

    @Test
    fun `a status bar added before its first frame picks its section from its own size`() {
        screen(640, 360)
        val hunger = fresh(HungerHud())
        hunger.setAbsolutePosition(330f, 360f - 39f)
        assertEquals(Section.BottomCenter, hunger.section)
    }

    @Test
    fun `fill edges snap independently of their quad and a sub-pixel fill keeps one device pixel`() {
        assertEquals(4f / 3f, HudCapture.snapFar(0f, 1.3f, 1.5f, 0f), 1e-4f)
        assertEquals(4f / 3f, HudCapture.snapFar(-1f, 1.3f, 1.5f, 0f), 1e-4f)
        assertEquals(2.5f, HudCapture.snapFar(0f, 1f, 0.4f, 0f), 1e-4f)
        assertEquals(0f, HudCapture.snapFar(0f, 0f, 0.4f, 0f), 1e-4f)
    }

    @Test
    fun `a sprite on a half device pixel keeps its width`() {
        for (i in 0 until 10) {
            val x0 = 194.5f + 8f * i
            val near = HudCapture.snapFar(x0 - 1f, x0, 3f, 0f)
            val far = HudCapture.snapFar(x0, x0 + 9f, 3f, 0f)
            assertEquals(27f, (far - near) * 3f, 1e-3f)
        }
    }

    @Test
    fun `a sprite edge lands on the first device pixel the gpu covers for an item there`() {
        for (frac in floatArrayOf(0.25f, 0.49f, 0.5f, 0.51f, 0.75f)) {
            val device = 583f + frac
            val covered = ceil(device - 0.5f)
            assertEquals(covered, HudCapture.snapFar(0f, device / 3f, 3f, 0f) * 3f, 1e-3f, "at $device")
        }
    }

    @Test
    fun `a size measured while the hud is made gives way to the settings loaded after it`() {
        screen(640, 360)
        val hud = fresh(TitleHud())
        hud.textScale = 2f
        assertEquals(14f, hud.height, 0.01f)
    }

    @Test
    fun `an element the user placed keeps its place against its section through resizes`() {
        screen(640, 360)
        val hud = fresh(HeldItemTooltipHud())
        settled(hud)
        hud.cancelForceDefault()
        hud.movedByUser = true
        hud.x = 600f
        hud.y = 340f
        val fromCentre = hud.x - 320f
        val fromBottom = 360f - hud.y
        repeat(3) {
            for ((w, h) in SCREENS + SCREENS.reversed()) {
                screen(w, h)
                if (w < 640 || h < 360) continue
                assertEquals(w / 2f + fromCentre, hud.x, 1f, "x on a ${w}x$h screen")
                assertEquals(h - fromBottom, hud.y, 1f, "y on a ${w}x$h screen")
            }
        }
        screen(640, 360)
        assertEquals(600f, hud.x, 0.5f, "a resize round trip must not drift")
        assertEquals(340f, hud.y, 0.5f, "a resize round trip must not drift")
    }

    @Test
    fun `an element measured at no width stays put once the editor lays it out`() {
        screen(480, 270)
        val hud = fresh(NetZeroTextHud())
        settled(hud)
        val x = hud.x
        assertEquals(240f, x, 1f, "the element starts out on its vanilla origin")
        // what OneConfig's layout writes back from the node the element was laid out at
        hud.renderedW = hud.layoutWidth * hud.effectiveScale
        hud.renderedH = hud.layoutHeight * hud.effectiveScale
        assertEquals(x, hud.x, 0.01f)
    }

    /** text whose spacing glyphs cancel out, as servers send when they draw their own HUD into the action bar */
    private class NetZeroTextHud : VanillaHud("vanillahud-net-zero-probe.json", "Net Zero Probe", Hud.Category.INFO) {
        override val naturalWidth get() = 0f
        override val naturalHeight get() = 9f
        override fun measuredWidth() = -1f
        override fun vanillaOriginX(screenWidth: Int, screenHeight: Int) = screenWidth / 2f
        override fun vanillaOriginY(screenWidth: Int, screenHeight: Int) = screenHeight - 72f
        override val anchorX get() = 0.5f
        override val anchorY get() = 1f
    }
}
