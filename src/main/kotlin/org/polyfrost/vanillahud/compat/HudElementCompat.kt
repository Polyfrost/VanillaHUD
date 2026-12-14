package org.polyfrost.vanillahud.compat

//? if >=1.21.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor
import org.polyfrost.vanillahud.hud.Huds
import org.polyfrost.vanillahud.hud.VanillaHud
import net.minecraft.resources.Identifier
//?}

//? if >=1.21.6 {
//? if >=26.4
import net.minecraft.client.DeltaTracker
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import org.polyfrost.vanillahud.render.HudCapture
import org.polyfrost.vanillahud.render.HudTransform
import org.polyfrost.vanillahud.render.TitlePass

object HudElementCompat {
    /** whether the experience bar's foreground is its own Fabric element, which Gnetum runs only on the passes it draws it */
    var infoBarForegroundWrapped = false
        private set

    fun init() {
        replaceIcons(VanillaHudElements.AIR_BAR) { Huds.air }
        replaceIcons(VanillaHudElements.ARMOR_BAR) { Huds.armor }
        replaceIcons(VanillaHudElements.HEALTH_BAR) { Huds.health }
        replaceIcons(VanillaHudElements.FOOD_BAR) { Huds.hunger }
        // its own part, since Gnetum can run it on a different pass than the food bar
        replaceIcons(VanillaHudElements.MOUNT_HEALTH, part = 1) { Huds.hunger }
        replace(VanillaHudElements.INFO_BAR) { Huds.experienceBar }
        //? if >=26 {
        // older Fabric API has no such element, which leaves the bar's foreground to the mixin
        infoBarForegroundWrapped = runCatching {
            wrap(Identifier.withDefaultNamespace("info_bar_foreground"), { Huds.experienceBar }, { ctx, element -> HudTransform.begin(ctx, element, 1) }, HudTransform::end)
        }.isSuccess
        //?}
        wrap(VanillaHudElements.EXPERIENCE_LEVEL, { Huds.experienceLevel }, HudTransform::beginText, { ctx -> HudTransform.endText(ctx, Huds.experienceLevel) })
        replace(VanillaHudElements.HELD_ITEM_TOOLTIP) { Huds.heldItemTooltip }
        replace(VanillaHudElements.OVERLAY_MESSAGE) { Huds.actionBar }
        HudElementRegistry.replaceElement(VanillaHudElements.TITLE_AND_SUBTITLE) { original ->
            around(original) { context, draw -> TitlePass.draw(context) { draw() } }
        }
        replace(VanillaHudElements.SCOREBOARD) { Huds.scoreboard }
        replace(VanillaHudElements.PLAYER_LIST) { Huds.tabList }
        replace(VanillaHudElements.BOSS_BAR) { Huds.bossBar }
        //? if >=26 {
        replace(VanillaHudElements.MOB_EFFECTS) { Huds.statusEffects }
        //?}
        replace(VanillaHudElements.SUBTITLES) { Huds.closedCaptions }
        if (HudCapture.gnetum) {
            // Wrapping the hotbar element itself keeps the mark on the hotbar's own Gnetum pass. Done once every
            // mod has started, so it wraps a hotbar another mod replaced and still runs when that mod draws instead.
            ClientLifecycleEvents.CLIENT_STARTED.register { _ ->
                HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR) { original ->
                    around(original) { context, draw ->
                        HudCapture.asked(Huds.hotbar, 0)
                        draw()
                    }
                }
            }
        }
    }

    private fun replace(id: Identifier, hud: () -> VanillaHud) = wrap(id, hud, HudTransform::begin, HudTransform::end)

    /** layers built from standalone icons where each sprite is kept upright inside the rotation */
    private fun replaceIcons(id: Identifier, part: Int = 0, hud: () -> VanillaHud) =
        wrap(id, hud, { ctx, element -> HudTransform.beginIcons(ctx, element, part) }, HudTransform::endIcons)

    private fun wrap(
        id: Identifier,
        hud: () -> VanillaHud,
        begin: (GuiGraphicsExtractor, VanillaHud) -> Unit,
        end: (GuiGraphicsExtractor) -> Unit,
        visible: () -> Boolean = { true },
    ) {
        HudElementRegistry.replaceElement(id) { original ->
            around(original) { context, draw ->
                val element = hud()
                if (element.shouldDraw() && visible()) {
                    begin(context, element)
                    try {
                        draw()
                    } finally {
                        end(context)
                    }
                }
            }
        }
    }

    private fun around(original: HudElement, draw: (GuiGraphicsExtractor, () -> Unit) -> Unit): HudElement =
        //? if >=26.4 {
        // Fabric only updates the outermost element, so the wrapper passes updates on to what it wraps
        object : HudElement {
            override fun update(deltaTracker: DeltaTracker) = original.update(deltaTracker)
            override fun extractRenderState(graphics: GuiGraphicsExtractor) = draw(graphics) { original.extractRenderState(graphics) }
        }
        //?} elif >=26 {
        /*HudElement { context, tickCounter -> draw(context) { original.extractRenderState(context, tickCounter) } }
        *///?} else {
        /*HudElement { context, tickCounter -> draw(context) { original.render(context, tickCounter) } }
        *///?}
}
//?} else {

/*object HudElementCompat {
    fun init() {}
}
*///?}
