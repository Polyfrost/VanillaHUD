package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.vanillahud.util.HudConfigMigrator
import org.polyfrost.vanillahud.util.ProfileStateFiles
import java.nio.file.Files

class StrandedBarsTest {
    @Test
    fun `unanchored bars are unmarked even when saved as player-moved`() {
        val folder = Files.createTempDirectory("vanillahud-bars")
        val huds = Files.createDirectories(folder.resolve("huds"))
        Files.writeString(huds.resolve("vanillahud-health.json"), """{ "anchorTargetId": "", "movedByPlayer": true }""")
        Files.writeString(huds.resolve("vanillahud-hunger.json"), """{ "anchorTargetId": "", "movedByPlayer": false }""")
        Files.writeString(huds.resolve("vanillahud-armor.json"), """{ "anchorTargetId": "huds/vanillahud-health.json" }""")
        Files.writeString(huds.resolve("vanillahud-air.json"), "{}")
        val customized = ProfileStateFiles.path(folder, ProfileStateFiles.CUSTOMIZED)
        Files.createDirectories(customized.parent)
        Files.write(
            customized,
            listOf(
                "vanillahud-health.json", "vanillahud-hunger.json", "vanillahud-armor.json", "vanillahud-air.json",
                "vanillahud-experience.json", "vanillahud-tab.json",
            ),
        )

        HudConfigMigrator.reseedStrandedBars(folder)

        assertEquals(listOf("vanillahud-armor.json", "vanillahud-tab.json"), Files.readAllLines(customized))
    }

    @Test
    fun `only docked bars are checked for others hanging from them`() {
        val folder = Files.createTempDirectory("vanillahud-bars")
        val huds = Files.createDirectories(folder.resolve("huds"))
        Files.writeString(huds.resolve("vanillahud-hotbar.json"), """{ "side": 2 }""")
        Files.writeString(huds.resolve("vanillahud-experience.json"), """{ "side": 0 }""")

        HudConfigMigrator.flagHangingBars(folder)

        assertTrue("leftBarsHanging" in Files.readString(huds.resolve("vanillahud-hotbar.json")))
        assertFalse("leftBarsHanging" in Files.readString(huds.resolve("vanillahud-experience.json")))
    }

    @Test
    fun `only HUDs listed as moved are checked for standing in their usual place`() {
        val folder = Files.createTempDirectory("vanillahud-listed")
        val huds = Files.createDirectories(folder.resolve("huds"))
        Files.writeString(huds.resolve("vanillahud-itemtooltip.json"), "{}")
        Files.writeString(huds.resolve("vanillahud-actionbar.json"), "{}")
        val customized = ProfileStateFiles.path(folder, ProfileStateFiles.CUSTOMIZED)
        Files.createDirectories(customized.parent)
        Files.write(customized, listOf("vanillahud-gone.json", "vanillahud-itemtooltip.json"))

        HudConfigMigrator.flagListedHuds(folder)

        assertTrue("listedByOldVersion" in Files.readString(huds.resolve("vanillahud-itemtooltip.json")))
        assertFalse("listedByOldVersion" in Files.readString(huds.resolve("vanillahud-actionbar.json")))
        assertFalse(Files.exists(huds.resolve("vanillahud-gone.json")))
    }
}
