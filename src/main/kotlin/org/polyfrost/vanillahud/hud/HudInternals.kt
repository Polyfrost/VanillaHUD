package org.polyfrost.vanillahud.hud

object HudInternals {
    var scoreboardRevision: Int = 0

    @JvmStatic
    fun bumpScoreboardRevision() {
        scoreboardRevision++
    }
}
