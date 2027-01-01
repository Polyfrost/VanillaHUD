package org.polyfrost.vanillahud.compat

//? if = 1.8.9 {
/*import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.resources.language.I18n
import net.minecraft.sounds.SoundSource
import net.minecraft.client.sound.SoundPool
import net.minecraft.client.sound.instance.SimpleSoundInstance
import net.minecraft.resources.Identifier
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.vanillahud.hud.ClosedCaptionsHud
import org.polyfrost.vanillahud.mixin.compat.soundfix.ISubtitleEntry
import org.polyfrost.vanillahud.mixin.compat.soundfix.ISubtitlesHud
import kotlin.math.cos
import kotlin.math.sin

object SoundFixCaptions {
    val loaded: Boolean = FabricLoader.getInstance().isModLoaded("soundfix")

    private var overlay: ISubtitlesHud? = null

    private var audibleHoldsDemoEntries = false

    private val demoLines = listOf(
        "mob.skeleton.say" to 1, "mob.zombie.say" to -1, "step.stone" to 0,
        "game.player.swim" to 1, "game.player.swim.splash" to -1,
    )

    private val demoRows = listOf(
        "entity.skeleton.ambient" to "", "entity.zombie.ambient" to "<", "block.generic.footsteps" to ">",
        "entity.generic.swim" to "", "entity.generic.splash" to "<",
    )

    @JvmStatic
    fun attach(hud: ISubtitlesHud) {
        overlay = hud
    }

    fun texts(): List<String> =
        overlay?.`vanillahud$getAudibleSubtitles`()?.mapNotNull { (it as? ISubtitleEntry)?.`vanillahud$getSubtitleText`() }.orEmpty()

    fun demoTexts(): List<String> = demoRows.map { I18n.get("subtitles.${it.first}") }

    fun audible(): List<*>? = overlay?.`vanillahud$getAudibleSubtitles`()

    // SoundFix keeps every caption it has shown, and its audible ones still hold the examples after a preview
    fun hasLiveData(): Boolean {
        val hud = overlay?.takeIf { it.`vanillahud$getShowSubtitles`() } ?: return false
        val ears = mc.player?.getEyePosition(1f) ?: return false
        return hud.`vanillahud$getSubtitles`().any {
            it is ISubtitleEntry && it.`vanillahud$isStillActive`() && it.`vanillahud$isAudibleFrom`(ears)
        }
    }

    @JvmStatic
    fun render(hud: ISubtitlesHud, previewing: Boolean, draw: Runnable) {
        val player = Minecraft.getInstance().player
        if (!previewing || player == null) {
            if (audibleHoldsDemoEntries) {
                hud.`vanillahud$getAudibleSubtitles`().clear()
                audibleHoldsDemoEntries = false
            }
            draw.run()
            return
        }
        audibleHoldsDemoEntries = true
        val realSubtitles = ArrayList(hud.`vanillahud$getSubtitles`())
        val realShowSubtitles = hud.`vanillahud$getShowSubtitles`()
        hud.`vanillahud$getSubtitles`().clear()
        hud.`vanillahud$setShowSubtitles`(true)
        val yaw = Math.toRadians(player.yRot.toDouble())
        val forwardX = -sin(yaw)
        val forwardZ = cos(yaw)
        val rightX = -cos(yaw)
        val rightZ = -sin(yaw)
        for ((key, direction) in demoLines) {
            val id = Identifier(key)
            val offsetX = if (direction == 0) rightX else forwardX * direction
            val offsetZ = if (direction == 0) rightZ else forwardZ * direction
            val sound = SimpleSoundInstance(
                id, 1f, 1f,
                (player.x + offsetX * DEMO_DISTANCE).toFloat(), player.y.toFloat(), (player.z + offsetZ * DEMO_DISTANCE).toFloat(),
            )
            hud.`vanillahud$playSound`(sound, SoundPool(id, 1.0, 1.0, SoundSource.MASTER), Float.POSITIVE_INFINITY)
        }
        try {
            draw.run()
        } finally {
            hud.`vanillahud$getSubtitles`().clear()
            hud.`vanillahud$getSubtitles`().addAll(realSubtitles)
            hud.`vanillahud$setShowSubtitles`(realShowSubtitles)
        }
    }

    fun drawDemo(graphics: GuiGraphicsExtractor, hud: ClosedCaptionsHud) {
        val font = mc.font
        val texts = demoTexts()
        val half = (texts.maxOf { font.width(it) } + font.width("<") + font.width(" ") * 2 + font.width(">")) / 2
        val centre = graphics.guiWidth() - half - 2
        val color = hud.captionTextArgb(-1)
        for ((i, text) in texts.withIndex()) {
            val y = graphics.guiHeight() - 35 - i * 10
            GuiElement.fill(centre - half - 1, y - 5, centre + half + 1, y + 5, hud.captionBgArgb)
            val arrow = demoRows[i].second
            val arrowX = if (arrow == ">") centre + half - font.width(arrow) else centre - half
            if (arrow.isNotEmpty()) font.draw(arrow, arrowX.toFloat(), y - 4f, color, hud.textShadow)
            font.draw(text, (centre - font.width(text) / 2).toFloat(), y - 4f, color, hud.textShadow)
        }
    }

    private const val DEMO_DISTANCE = 8
}
*///?}
