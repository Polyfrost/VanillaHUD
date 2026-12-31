package org.polyfrost.vanillahud.compat

//? if > 1.8.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline
//?} elif >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines
*///?}
//? if >=26 {
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Items
//?}
import net.minecraft.world.scores.Scoreboard
//? if >=26
import org.polyfrost.compose.minecraft.mc.McItemIcons
import org.polyfrost.vanillahud.render.TitlePass
//?} else {
/*import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.Window
import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.world.scores.Scoreboard
import org.lwjgl.opengl.GL11
import org.polyfrost.vanillahud.hud.TitleLineHud
import org.polyfrost.vanillahud.render.ScoreboardBackground
import org.polyfrost.vanillahud.render.TextBackdrop
*///?}
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.vanillahud.hud.Huds
import org.polyfrost.vanillahud.hud.StatBarHud
import org.polyfrost.vanillahud.hud.VanillaHud
import org.polyfrost.vanillahud.render.HudCapture
import org.polyfrost.vanillahud.render.HudTransform
import org.polyfrost.vanillahud.util.DemoData

/** Draws the previews of every HUD while the editor is open without a world, where the game never draws its own HUD. */
object OffWorldDemo {
    //? if > 1.8.9 {
    private val HOTBAR = sprite("hotbar")
    private val HOTBAR_SELECTION = sprite("hotbar_selection")
    private val XP_BACKGROUND = sprite("experience_bar_background")
    private val XP_PROGRESS = sprite("experience_bar_progress")
    private val HEART_CONTAINER = sprite("heart/container")
    private val HEART = sprite("heart/full")
    private val HARDCORE_CONTAINER = sprite("heart/container_hardcore")
    private val HARDCORE_HEART = sprite("heart/hardcore_full")
    private val FOOD_EMPTY = sprite("food_empty")
    private val FOOD = sprite("food_full")
    private val ARMOR = sprite("armor_full")
    private val AIR = sprite("air")

    private fun sprite(name: String) = Identifier.withDefaultNamespace("hud/$name")
    //?} else {
    /*private class Sprite(val sheet: Identifier, val u: Int, val v: Int)

    private val WIDGETS = Identifier("textures/gui/widgets.png")
    private val HOTBAR = Sprite(WIDGETS, 0, 0)
    private val HOTBAR_SELECTION = Sprite(WIDGETS, 0, 22)
    private val XP_BACKGROUND = icon(0, 64)
    private val XP_PROGRESS = icon(0, 69)
    private val HEART_CONTAINER = icon(16, 0)
    private val HEART = icon(52, 0)
    private val HARDCORE_CONTAINER = icon(16, 45)
    private val HARDCORE_HEART = icon(52, 45)
    private val FOOD_EMPTY = icon(16, 27)
    private val FOOD = icon(52, 27)
    private val ARMOR = icon(34, 9)
    private val AIR = icon(16, 18)

    private fun icon(u: Int, v: Int) = Sprite(GuiElement.ICONS_LOCATION, u, v)

    private var poseDepth = 0

    @JvmStatic
    var drewScoreboardImage = false
        private set
    *///?}

    private const val XP_GREEN = 0xFF80FF20.toInt()

    private val warned = HashSet<String>()
    private var captured = false

    @JvmStatic
    fun active(): Boolean = mc.level == null && HudManager.isEditorOpen && !HudManager.isSamplingVanilla

    @JvmStatic
    fun frame(graphics: GuiGraphicsExtractor) {
        if (!active()) {
            // joining a world fires no unload, so its HUD could replay the previews before its first capture
            if (captured) HudCapture.closeIcons()
            captured = false
            return
        }
        captured = true
        //? if = 1.8.9 {
        /*GlStateManager.matrixMode(GL11.GL_MODELVIEW)
        GlStateManager.pushMatrix()
        GlStateManager.loadIdentity()
        poseDepth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH)
        *///?}
        VanillaHud.beginFrame(graphics)
        icons(graphics)
        elements(graphics)
        HudCapture.endFrame()
        //? if = 1.8.9
        //GlStateManager.popMatrix()
    }

    // vanilla reads these off the player, so they are drawn here at the values the editor previews in a world
    private fun icons(graphics: GuiGraphicsExtractor) {
        val left = graphics.guiWidth() / 2 - 91
        val height = graphics.guiHeight()
        placed(graphics, Huds.hotbar) {
            blit(graphics, HOTBAR, left, height - 22, 182, 22)
            //~ if > 1.8.9 '24, 22' -> '24, 23'
            blit(graphics, HOTBAR_SELECTION, left - 1, height - 23, 24, 23)
            if (itemsReady()) for (slot in 0 until 9) item(graphics, slot, left + 3 + slot * 20, height - 19)
        }
        placed(graphics, Huds.experienceBar) {
            blit(graphics, XP_BACKGROUND, left, height - 29, 182, 5)
            //? if > 1.8.9 {
            graphics.blitSprite(/*? if >=1.21.6 {*/PIPELINE, /*?}*/XP_PROGRESS, 182, 5, 0, 0, left, height - 29, 91, 5)
            //?} else
            //blit(graphics, XP_PROGRESS, left, height - 29, 91, 5)
        }
        preview(graphics, Huds.experienceLevel) {
            val level = "30"
            val color = PackXpColor.argb?.takeIf { it and 0xFFFFFF != 0 } ?: XP_GREEN
            val x = (graphics.guiWidth() - mc.font.width(level)) / 2
            HudTransform.beginText(graphics, Huds.experienceLevel)
            //? if >=26 {
            graphics.text(mc.font, level, x, height - 35, color, false)
            //?} elif > 1.8.9 {
            /*graphics.drawString(mc.font, level, x, height - 35, color, false)
            *///?} else
            //mc.font.draw(level, x, height - 35, color)
            HudTransform.endText(graphics, Huds.experienceLevel)
        }
        if (Huds.health.hardcoreHearts == 1) row(graphics, Huds.health, HARDCORE_CONTAINER, HARDCORE_HEART)
        else row(graphics, Huds.health, HEART_CONTAINER, HEART)
        row(graphics, Huds.hunger, FOOD_EMPTY, FOOD)
        row(graphics, Huds.armor, ARMOR)
        row(graphics, Huds.air, AIR)
    }

    //? if > 1.8.9 {
    private fun row(graphics: GuiGraphicsExtractor, hud: StatBarHud, vararg sprites: Identifier) = preview(graphics, hud) {
    //?} else
    //private fun row(graphics: GuiGraphicsExtractor, hud: StatBarHud, vararg sprites: Sprite) = preview(graphics, hud) {
        val x = hud.vanillaOriginX(graphics.guiWidth(), graphics.guiHeight()).toInt()
        val y = hud.vanillaOriginY(graphics.guiWidth(), graphics.guiHeight()).toInt()
        HudTransform.beginIcons(graphics, hud)
        for (i in 0 until 10) for (sprite in sprites) blit(graphics, sprite, x + i * 8, y, 9, 9)
        HudTransform.endIcons(graphics)
    }

    private fun item(graphics: GuiGraphicsExtractor, slot: Int, x: Int, y: Int) {
        HudTransform.beginUpright(graphics, Huds.hotbar, x + 8f, y + 8f)
        //? if >=26 {
        graphics.fakeItem(DemoData.demoHotbarItem(slot), x, y)
        //?} elif > 1.8.9 {
        /*graphics.renderFakeItem(DemoData.demoHotbarItem(slot), x, y)
        *///?} else
        //DemoData.demoHotbar()[slot]?.let { mc.itemRenderer.renderGuiItem(it, x, y) }
        HudTransform.endUpright(graphics, Huds.hotbar)
    }

    // from 26.1 a stack can't be made until the item components are bound, which only joining a world does on its own
    private fun itemsReady(): Boolean {
        //? if >=26 {
        if (!BuiltInRegistries.ITEM.wrapAsHolder(Items.DIAMOND_SWORD).areComponentsBound()) {
            McItemIcons.requestAvailability()
            return false
        }
        //?}
        return true
    }

    //? if > 1.8.9 {
    //? if >=26.4 {
    private val PIPELINE = GuiPipeline.TEXTURED
    //?} elif >=1.21.6
    //private val PIPELINE = RenderPipelines.GUI_TEXTURED

    private fun blit(graphics: GuiGraphicsExtractor, sprite: Identifier, x: Int, y: Int, width: Int, height: Int) =
        graphics.blitSprite(/*? if >=1.21.6 {*/PIPELINE, /*?}*/sprite, x, y, width, height)

    private fun elements(graphics: GuiGraphicsExtractor) {
        //? if >=26.2 {
        val gui = mc.gui.hud
        //?} else
        //val gui = mc.gui
        //? if >=1.21.4 && <26.4 {
        /*val delta = mc.deltaTracker
        *///?} elif <1.21.4 {
        /*val delta = mc.timer
        *///?}
        element(graphics, Huds.bossBar) { gui.bossOverlay./*? if >=26 {*/extractRenderState/*?} else {*//*render*//*?}*/(graphics) }
        //~ if >=26 'gui.render' -> 'gui.extract'
        element(graphics, Huds.actionBar) { gui.extractOverlayMessage(graphics/*? if <26.4 {*//*, delta*//*?}*/) }
        //~ if >=26 'gui.render' -> 'gui.extract'
        if (itemsReady()) element(graphics, Huds.heldItemTooltip) { gui.extractSelectedItemName(graphics) }
        // Fabric wraps SubtitleOverlay itself, so calling it here would also run other mods' HUD layers without a world
        placed(graphics, Huds.closedCaptions) { captions(graphics) }
        //? if >=26 {
        placed(graphics, Huds.statusEffects) { gui.extractEffects(graphics/*? if <26.4 {*//*, delta*//*?}*/) }
        //?} else
        //preview(graphics, Huds.statusEffects) { gui.renderEffects(graphics, delta) }
        attempt(graphics, Huds.title) {
            //? if >=1.21.6 {
            //~ if >=26 'gui.render' -> 'gui.extract'
            TitlePass.draw(graphics) { gui.extractTitle(graphics/*? if <26.4 {*//*, delta*//*?}*/) }
            //?} else
            //gui.renderTitle(graphics, delta)
        }
        placed(graphics, Huds.scoreboard) {
            Huds.scoreboard.previewObjective()?.let { gui.displayScoreboardSidebar(graphics, it) }
        }
        placed(graphics, Huds.tabList) {
            //? if >=26.4 {
            gui.tabList.extractContents(graphics, graphics.guiWidth(), Scoreboard(), null)
            //?} elif >=26 {
            /*gui.tabList.extractRenderState(graphics, graphics.guiWidth(), Scoreboard(), null)
            *///?} else
            //gui.tabList.render(graphics, graphics.guiWidth(), Scoreboard(), null)
        }
    }

    private fun captions(graphics: GuiGraphicsExtractor) {
        val hud = Huds.closedCaptions
        val font = mc.font
        val rows = DemoData.demoSubtitleRows()
        val half = (rows.maxOf { font.width(it.text) } + font.width("<") + font.width(" ") * 2 + font.width(">")) / 2
        val centre = graphics.guiWidth() - half - 2
        val vanilla = hud.isDrawnAsVanilla
        val bg = if (vanilla) mc.options.getBackgroundColor(0.8f) else hud.captionBgArgb
        val color = if (vanilla) -1 else hud.captionTextArgb(-1)
        val shadow = vanilla || hud.textShadow
        for ((i, row) in rows.withIndex()) {
            val y = graphics.guiHeight() - 35 - i * 10
            graphics.fill(centre - half - 1, y - 5, centre + half + 1, y + 5, bg)
            if (row.arrow.isNotEmpty()) {
                val arrowX = if (row.arrow == ">") centre + half - font.width(row.arrow) else centre - half
                //~ if >=26 'graphics.drawString' -> 'graphics.text'
                graphics.text(font, row.arrow, arrowX, y - 4, color, shadow)
            }
            //~ if >=26 'graphics.drawString' -> 'graphics.text'
            graphics.text(font, row.text, centre - font.width(row.text) / 2, y - 4, color, shadow)
        }
    }

    /** an element that Fabric's HUD layers place in a world, or its own mixin on the versions without them */
    private inline fun element(graphics: GuiGraphicsExtractor, hud: VanillaHud, draw: () -> Unit) =
        //? if >=1.21.6 {
        placed(graphics, hud, draw)
        //?} else
        //preview(graphics, hud, draw)
    //?} else {
    /*private fun blit(graphics: GuiGraphicsExtractor, sprite: Sprite, x: Int, y: Int, width: Int, height: Int) {
        mc.textureManager.bind(sprite.sheet)
        mc.gui.drawTexture(x, y + HudTransform.mirrorShift(y, y + height), sprite.u, sprite.v, width, height)
    }

    private fun elements(graphics: GuiGraphicsExtractor) {
        val window = Window(mc)
        preview(graphics, Huds.bossBar) { mc.gui.renderBossBars() }
        preview(graphics, Huds.heldItemTooltip) { mc.gui.renderSelectedItemName(window) }
        if (SoundFixCaptions.loaded) placed(graphics, Huds.closedCaptions) { SoundFixCaptions.drawDemo(graphics, Huds.closedCaptions) }
        placed(graphics, Huds.scoreboard) {
            drewScoreboardImage = scoreboardImage(graphics)
            Huds.scoreboard.previewObjective()?.let { mc.gui.renderScoreboardObjective(it, window) }
        }
        placed(graphics, Huds.tabList) {
            mc.gui.tabList.render(graphics.guiWidth(), Scoreboard(), null)
        }

        // Gui.render draws these three inline
        placed(graphics, Huds.actionBar) {
            val hud = Huds.actionBar
            val text = hud.previewMessage()
            val width = mc.font.width(text)
            graphics.pose().translate(graphics.guiWidth() / 2f, graphics.guiHeight() - 68f)
            TextBackdrop.draw(graphics, hud, -width / 2, -4, width, 9, -1)
            mc.font.draw(text, (-width / 2).toFloat(), -4f, -1, hud.textShadow)
        }
        title(graphics, Huds.title, -10)
        title(graphics, Huds.subtitle, 5)
    }

    private fun scoreboardImage(graphics: GuiGraphicsExtractor): Boolean {
        val hud = Huds.scoreboard
        if (!hud.hasCustomBackground) return false
        val x = hud.vanillaOriginX(graphics.guiWidth(), graphics.guiHeight()).toInt()
        val y = hud.vanillaOriginY(graphics.guiWidth(), graphics.guiHeight()).toInt()
        return ScoreboardBackground.render(
            graphics, hud.imageX0(x), hud.imageY0(y),
            hud.imageX1(x + hud.unrotatedWidth.toInt()), hud.imageY1(y + hud.unrotatedHeight.toInt()),
            hud.backgroundImagePath, hud.backgroundImageMode,
        )
    }

    private fun title(graphics: GuiGraphicsExtractor, hud: TitleLineHud, y: Int) = placed(graphics, hud) {
        val text = hud.previewText()
        val width = mc.font.width(text)
        val wanted = width * hud.scale + 50f
        val scale = if (hud.autoTitleScale && wanted > graphics.guiWidth()) hud.scale * graphics.guiWidth() / wanted else hud.scale
        graphics.pose().translate(graphics.guiWidth() / 2f, graphics.guiHeight() / 2f)
        graphics.pose().scale(scale, scale)
        TextBackdrop.draw(graphics, hud, -width / 2, y, width, 9, -1)
        mc.font.draw(text, (-width / 2).toFloat(), y.toFloat(), -1, hud.textShadow)
    }
    *///?}

    private inline fun placed(graphics: GuiGraphicsExtractor, hud: VanillaHud, draw: () -> Unit) = preview(graphics, hud) {
        HudTransform.begin(graphics, hud)
        draw()
        HudTransform.end(graphics)
    }

    private inline fun preview(graphics: GuiGraphicsExtractor, hud: VanillaHud, draw: () -> Unit) = attempt(graphics, hud) {
        if (hud.shouldDraw()) draw()
    }

    /** keeps an element that fails from taking the others with it, even when it leaves its capture and transform open */
    private inline fun attempt(graphics: GuiGraphicsExtractor, hud: VanillaHud, draw: () -> Unit) {
        //? if = 1.8.9 {
        /*GlStateManager.color4f(1f, 1f, 1f, 1f)
        GlStateManager.enableBlend()
        *///?}
        try {
            draw()
        } catch (e: Throwable) {
            recover(graphics, hud, e)
        }
    }

    private fun recover(graphics: GuiGraphicsExtractor, hud: VanillaHud, cause: Throwable) {
        if (warned.add(hud.hudId)) LogManager.getLogger("VanillaHUD").warn("Could not preview ${hud.hudId} without a world", cause)
        while (HudCapture.capturing) HudCapture.end()
        HudTransform.resetFrame()
        //? if >=1.21.6 {
        graphics.pose().identity()
        //?} elif > 1.8.9 {
        /*graphics.pose().setIdentity()
        *///?} else {
        /*while (GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH) > poseDepth) GlStateManager.popMatrix()
        GlStateManager.loadIdentity()
        *///?}
    }
}
