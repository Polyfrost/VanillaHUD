package org.polyfrost.vanillahud.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.polyfrost.vanillahud.util.ProfileStateFiles
import java.nio.file.Files

class ProfileStateFilesTest {
    @Test
    fun `state kept at the profile root is copied under huds and left in place`() {
        val folder = Files.createTempDirectory("vanillahud-state")
        Files.writeString(folder.resolve("vanillahud-migration"), "18")
        Files.writeString(folder.resolve("vanillahud-customized"), "vanillahud-hotbar.json\n")

        ProfileStateFiles.adoptLegacy(folder)

        val state = folder.resolve("huds").resolve("vanillahud-state")
        assertEquals(state.resolve("vanillahud-migration"), ProfileStateFiles.path(folder, ProfileStateFiles.MIGRATION))
        assertEquals(state.resolve("vanillahud-customized"), ProfileStateFiles.path(folder, ProfileStateFiles.CUSTOMIZED))
        assertEquals("18", Files.readString(state.resolve("vanillahud-migration")))
        assertEquals(listOf("vanillahud-hotbar.json"), Files.readAllLines(state.resolve("vanillahud-customized")))
        assertEquals("18", Files.readString(folder.resolve("vanillahud-migration")))
        assertEquals(listOf("vanillahud-hotbar.json"), Files.readAllLines(folder.resolve("vanillahud-customized")))
        Files.list(folder).use { root ->
            assertEquals(setOf("huds", "vanillahud-migration", "vanillahud-customized"), root.map { it.fileName.toString() }.toList().toSet())
        }
        Files.list(state).use { assertEquals(2, it.count()) }
    }

    @Test
    fun `state already under huds is not replaced by the root copy`() {
        val folder = Files.createTempDirectory("vanillahud-state")
        Files.writeString(folder.resolve("vanillahud-customized"), "vanillahud-tab.json\n")
        val moved = ProfileStateFiles.path(folder, ProfileStateFiles.CUSTOMIZED)
        Files.createDirectories(moved.parent)
        Files.writeString(moved, "vanillahud-hotbar.json\n")

        ProfileStateFiles.adoptLegacy(folder)

        assertEquals(listOf("vanillahud-hotbar.json"), Files.readAllLines(moved))
        assertFalse(Files.exists(ProfileStateFiles.path(folder, ProfileStateFiles.MIGRATION)))
    }
}
