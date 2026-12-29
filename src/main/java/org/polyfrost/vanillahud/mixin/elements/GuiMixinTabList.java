package org.polyfrost.vanillahud.mixin.elements;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Objective;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.render.HudTransform;
*///?}

import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.TabListHud;
import org.polyfrost.vanillahud.hud.VanillaHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

//? if <1.21.4 && >1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.vanillahud.render.HudTransform;
*///?}

import net.minecraft.client.gui.components.PlayerTabOverlay;
//? if <26.2 {
/*import net.minecraft.client.gui.Gui;
*///?} elif <26.4 {
/*import net.minecraft.client.gui.Hud;
*///?}

// from 26.4 the list decides on its own whether to show
//? if >=26.4 {
@Mixin(PlayerTabOverlay.class)
//?} elif >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
/*@Mixin(Gui.class)
*///?}
public class GuiMixinTabList {
    //? if > 1.8.9 {
    //? if <1.21.4 && >1.8.9 {
    /*@AllowInjector.OriginalCall(reason = "Raised moves the pose at HEAD and back at TAIL, so a cancel would leave it moved")
    @WrapMethod(method = "renderTabList")
    private void vanillahud$tabList(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker,
                                    Operation<Void> original) {
        if (!Huds.INSTANCE.getTabList().shouldDraw()) return;

        HudTransform.begin(graphics, Huds.INSTANCE.getTabList());
        original.call(graphics, deltaTracker);
        HudTransform.end(graphics);
    }
    *///?}

    @Unique
    private boolean vanillahud$keyHeld;
    @Unique
    private boolean vanillahud$toggled;

    @ModifyExpressionValue(
            //? if <26 {
            /*method = "renderTabList",
            *///?} elif <26.4 {
            /*method = "extractTabList",
            *///?} else {
            method = "extractRenderState",
            //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z")
    )
    private boolean vanillahud$displayMode(boolean down) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return down;
        if (hud.getPreviewing()) {
            hud.resetOpen();
            return !hud.getCollapsed();
        }
        boolean open;
        if (hud.getDisplayMode() == 0) {
            open = down;
        } else {
            if (down && !vanillahud$keyHeld) vanillahud$toggled = !vanillahud$toggled;
            vanillahud$keyHeld = down;
            open = vanillahud$toggled;
        }
        hud.updateOpen(open);
        return open || hud.isRendering();
    }
    //?} else {
    /*// 1.8.9 only asks the overlay to render while the list is open, so that call is the
    // transform bracket and the key check below is the open signal the slide animation needs.
    @Unique
    private boolean vanillahud$keyHeld;
    @Unique
    private boolean vanillahud$toggled;

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean vanillahud$displayMode(boolean down) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return down;
        if (hud.getPreviewing()) {
            hud.resetOpen();
            return !hud.getCollapsed();
        }
        boolean open;
        if (hud.getDisplayMode() == 0) {
            open = down;
        } else {
            if (down && !vanillahud$keyHeld) vanillahud$toggled = !vanillahud$toggled;
            vanillahud$keyHeld = down;
            open = vanillahud$toggled;
        }
        hud.updateOpen(open);
        return open || hud.isRendering();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;render(ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"))
    private void vanillahud$tabList(PlayerTabOverlay overlay, int width, Scoreboard scoreboard,
                                    @Nullable Objective objective, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (!hud.shouldDraw()) return;

        HudTransform.begin(LegacyDrawContext.INSTANCE, hud);
        original.call(overlay, width, scoreboard, objective);
        HudTransform.end(LegacyDrawContext.INSTANCE);
    }
    *///?}
}
