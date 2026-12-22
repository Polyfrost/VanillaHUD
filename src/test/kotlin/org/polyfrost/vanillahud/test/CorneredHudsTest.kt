package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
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

    private fun snapshot(): Map<Path, ByteArray> = Files.walk(folder).use { paths ->
        paths.filter { Files.isRegularFile(it) && it != customized }.toList().associateWith { Files.readAllBytes(it) }
    }

    private fun assertUnchanged(before: Map<Path, ByteArray>) {
        assertEquals(before.keys, snapshot().keys)
        for ((path, bytes) in before) assertArrayEquals(bytes, Files.readAllBytes(path), path.toString())
    }

    @Test
    fun `huds piled up in the corner follow their defaults again`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, 0f)
        place("title", "TopLeft", 42f, 0f)
        place("health", "TopLeft", 0f, -17f)
        place("experience", "TopLeft", 6f, 24f)
        place("tab", "TopCenter", 30f, 12f)
        Files.writeString(huds.resolve("othermod-hud.json"), """{ "section": { "value": "TopLeft" }, "relativeX": 0, "relativeY": 0 }""")
        val before = snapshot()

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertUnchanged(before)
        assertEquals(listOf("vanillahud-title.json", "vanillahud-experience.json", "vanillahud-tab.json"), Files.readAllLines(customized))
    }

    @Test
    fun `a few huds moved to the corner by hand stay there`() {
        for (name in listOf("scoreboard", "statuseffects")) place(name, "TopLeft", 0f, 0f)
        place("hotbar", "BottomCenter", 0f, 0f)
        val before = snapshot()

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertUnchanged(before)
        assertEquals(3, Files.readAllLines(customized).size)
    }

    @Test
    fun `a malformed witness does not stop the repair`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, 0f)
        Files.writeString(huds.resolve("vanillahud-statuseffects.json"), """{ "section": { "value": "TopLeft" }, "relativeX": "left", "relativeY": [] }""")

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertEquals(emptyList<String>(), Files.readAllLines(customized))
    }

    @Test
    fun `three corner huds and one with malformed coordinates change nothing`() {
        for (name in listOf("hotbar", "actionbar", "bossbar")) place(name, "TopLeft", 0f, 0f)
        place("scoreboard", "TopLeft", 0f, 0f)
        Files.writeString(huds.resolve("vanillahud-scoreboard.json"), """{ "section": { "value": "TopLeft" }, "relativeX": 0, "relativeY": [] }""")
        val before = snapshot()

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertUnchanged(before)
        assertEquals(4, Files.readAllLines(customized).size)
    }

    @Test
    fun `a negative y alone is not a corner witness`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, -5f)

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertEquals(4, Files.readAllLines(customized).size)
    }

    @Test
    fun `a null section in one hud does not block the repair`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, 0f)
        Files.writeString(huds.resolve("vanillahud-statuseffects.json"), """{ "section": null, "relativeX": 0, "relativeY": 0 }""")

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertEquals(emptyList<String>(), Files.readAllLines(customized))
    }

    @Test
    fun `a file that is not valid text does not block the repair`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "scoreboard")) place(name, "TopLeft", 0f, 0f)
        Files.write(huds.resolve("vanillahud-statuseffects.json"), byteArrayOf(0x7b, 0xC3.toByte(), 0x28, 0x7d))

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertEquals(emptyList<String>(), Files.readAllLines(customized))
    }

    @Test
    fun `a scoreboard moved just above the corner stays customized`() {
        for (name in listOf("hotbar", "actionbar", "bossbar", "statuseffects")) place(name, "TopLeft", 0f, 0f)
        place("scoreboard", "TopLeft", 0f, -2f)

        HudConfigMigrator.reseedCorneredHuds(folder)

        assertEquals(listOf("vanillahud-scoreboard.json"), Files.readAllLines(customized))
    }
}
