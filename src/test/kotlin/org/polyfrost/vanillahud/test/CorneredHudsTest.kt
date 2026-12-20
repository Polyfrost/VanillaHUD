package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.vanillahud.util.HudConfigMigrator
import org.polyfrost.vanillahud.util.ProfileStateFiles
import java.nio.file.Files
import java.nio.file.Path

class CorneredHudsTest {
    private val folder: Path = Files.createTempDirectory("vanillahud-corner")
    private val huds = Files.createDirectories(folder.resolve("huds"))
    private val customized = ProfileStateFiles.path(folder, ProfileStateFiles.CUSTOMIZED)

    private fun place(name: String, section: String, x: Float, y: Float) {
        Files.writeString(
            huds.resolve("vanillahud-$name.json"),
            """{ "section": { "value": "$section" }, "relativeX": $x, "relativeY": $y }""",
        )
        Files.createDirectories(customized.parent)
        val known = if (Files.exists(customized)) Files.readAllLines(customized) else emptyList()
        Files.write(customized, known + "vanillahud-$name.json")
    }

    private fun hasPosition(name: String) = "section" in Files.readString(huds.resolve("vanillahud-$name.json"))

    @Test
    fun `huds piled up in the corner follow their defaults again`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, 0f)
        place("title", "TopLeft", 42f, 0f)
        place("health", "TopLeft", 0f, -17f)
        place("experience", "BottomCenter", 0f, 24f)
        place("tab", "TopCenter", 30f, 12f)

        HudConfigMigrator.reseedCorneredHuds(folder)

        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard", "title", "health")) assertFalse(hasPosition(name), name)
        assertTrue(hasPosition("tab"))
        assertEquals(listOf("vanillahud-tab.json"), Files.readAllLines(customized))
    }

    @Test
    fun `a few huds moved to the corner by hand stay there`() {
        for (name in listOf("scoreboard", "statuseffects")) place(name, "TopLeft", 0f, 0f)
        place("hotbar", "BottomCenter", 0f, 0f)

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertTrue(hasPosition("scoreboard"))
        assertEquals(3, Files.readAllLines(customized).size)
    }
}
