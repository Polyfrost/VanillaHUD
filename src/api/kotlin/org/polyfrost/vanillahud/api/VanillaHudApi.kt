package org.polyfrost.vanillahud.api

import java.util.ServiceLoader
import java.util.concurrent.ConcurrentHashMap

/**
 * Lets other mods turn off VanillaHUD's changes for single HUD elements.
 *
 * It works from any client entrypoint on, even if VanillaHUD's own hasn't run yet, with one exception: see [elements].
 * The choices apply to all mods and are not saved, so make them again after every game start.
 */
public object VanillaHudApi {
    // not set by the entrypoint, because other mods' entrypoints can run first
    private val elementIds: ElementIds =
        ServiceLoader.load(ElementIds::class.java, VanillaHudApi::class.java.classLoader).first()

    private val vanilla: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * The IDs of all elements VanillaHUD changes in this game, such as `vanillahud-hotbar`, whether the user shows them
     * or not. Every call makes a new list.
     *
     * The elements differ between versions: 1.8.9 has no status effects, and closed captions only with SoundFix.
     *
     * Call it on the render thread. On 1.8.9, wait until the game has finished starting, because the elements need its
     * fonts and language files.
     */
    @JvmStatic
    public fun elements(): List<String> = elementIds.all().map { normalise(it) }

    /**
     * Sets whether the element [hudId] is drawn exactly as vanilla draws it. It then ignores all of the user's settings
     * for it, including its position and whether it's hidden. Previews in Edit HUD keep VanillaHUD's look.
     *
     * Takes effect the next time the element is drawn. Can be called from any thread.
     *
     * @param hudId an ID from [elements], with or without `.json` at the end. Unknown IDs affect no element.
     */
    @JvmStatic
    public fun setDrawnAsVanilla(hudId: String, drawnAsVanilla: Boolean) {
        val id = normalise(hudId)
        val keys = listOf(id, "$id.json")
        if (drawnAsVanilla) vanilla.addAll(keys) else vanilla.removeAll(keys)
    }

    /**
     * Whether a mod has set the element [hudId] to be drawn as vanilla draws it.
     *
     * Allocates nothing, so it can run in every frame. Can be called from any thread.
     *
     * @param hudId an ID from [elements], with or without `.json` at the end
     */
    @JvmStatic
    public fun isDrawnAsVanilla(hudId: String): Boolean = vanilla.isNotEmpty() && hudId in vanilla

    /**
     * Gives all elements VanillaHUD's look again, also those that other mods have set to vanilla's.
     */
    @JvmStatic
    public fun clear() {
        vanilla.clear()
    }

    private fun normalise(id: String) = id.trim().removeSuffix(".json")
}
