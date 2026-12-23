package org.polyfrost.vanillahud.compat

//? if = 1.8.9 {
/*import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.resource.language.I18n
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.vanillahud.hud.ClosedCaptionsHud
import org.polyfrost.vanillahud.mixin.compat.soundfix.ISubtitleEntry
import org.polyfrost.vanillahud.mixin.compat.soundfix.ISubtitlesHud

object SoundFixCaptions {
    val loaded: Boolean = FabricLoader.getInstance().isModLoaded("soundfix")

    private var overlay: ISubtitlesHud? = null

    private val demoLines = listOf(
        "entity.skeleton.ambient" to "", "entity.zombie.ambient" to "<", "block.generic.footsteps" to ">",
        "entity.generic.swim" to "", "entity.generic.splash" to "<",
    )

    @JvmStatic
    fun attach(hud: ISubtitlesHud) {
        overlay = hud
    }

    fun texts(): List<String> =
        overlay?.audibleSubtitles?.mapNotNull { (it as? ISubtitleEntry)?.subtitleText }.orEmpty()

    fun demoTexts(): List<String> = demoLines.map { I18n.translate("subtitles.${it.first}") }

    fun audible(): List<*>? = overlay?.audibleSubtitles

    fun hasLiveData() = overlay?.let { it.showSubtitles && it.subtitles.isNotEmpty() } == true

    @JvmStatic
    fun drawDemo(graphics: GuiGraphicsExtractor, hud: ClosedCaptionsHud) {
        val font = mc.font
        val texts = demoTexts()
        val half = (texts.maxOf { font.width(it) } + font.width("<") + font.width(" ") * 2 + font.width(">")) / 2
        val centre = graphics.guiWidth() - half - 2
        val color = hud.captionTextArgb(-1)
        for ((i, text) in texts.withIndex()) {
            val y = graphics.guiHeight() - 35 - i * 10
            GuiElement.fill(centre - half - 1, y - 5, centre + half + 1, y + 5, hud.captionBgArgb)
            val arrow = demoLines[i].second
            val arrowX = if (arrow == ">") centre + half - font.width(arrow) else centre - half
            if (arrow.isNotEmpty()) font.draw(arrow, arrowX.toFloat(), y - 4f, color, hud.textShadow)
            font.draw(text, (centre - font.width(text) / 2).toFloat(), y - 4f, color, hud.textShadow)
        }
    }
}
*///?}
