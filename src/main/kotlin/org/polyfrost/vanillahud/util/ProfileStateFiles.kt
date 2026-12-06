package org.polyfrost.vanillahud.util

import java.nio.file.Files
import java.nio.file.Path

internal object ProfileStateFiles {
    const val MIGRATION = "vanillahud-migration"
    const val CUSTOMIZED = "vanillahud-customized"

    fun path(folder: Path, name: String): Path = folder.resolve("huds").resolve("vanillahud-state").resolve(name)

    fun source(folder: Path, name: String): Path {
        val target = path(folder, name)
        val legacy = folder.resolve(name)
        return if (!Files.isRegularFile(target) && Files.isRegularFile(legacy)) legacy else target
    }

    fun adoptLegacy(folder: Path) {
        for (name in arrayOf(MIGRATION, CUSTOMIZED)) {
            try {
                val legacy = folder.resolve(name)
                val target = path(folder, name)
                if (!Files.isRegularFile(legacy) || Files.exists(target)) continue
                Files.createDirectories(target.parent)
                Files.copy(legacy, target)
            } catch (_: Throwable) {
            }
        }
    }
}
