package org.polyfrost.vanillahud.hud

import org.polyfrost.vanillahud.api.ElementIds

internal class HudElementIds : ElementIds {
    override fun all(): List<String> = Huds.all.map { it.hudId }
}
