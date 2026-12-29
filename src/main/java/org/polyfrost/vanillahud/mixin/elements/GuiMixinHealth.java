package org.polyfrost.vanillahud.mixin.elements;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if > 1.8.9
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if > 1.8.9 {
import net.minecraft.world.entity.player.Player;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
*///?}
import org.polyfrost.vanillahud.hud.HealthHud;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.injection.At;
//? if <=1.21.6 && >1.8.9 {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
//? if > 1.8.9
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public class GuiMixinHealth {
    //? if > 1.8.9 {
    //? if <=1.21.6 && >1.8.9 {
    /*@Inject(method = "renderHearts", at = @At("HEAD"), order = 1100, cancellable = true)
    private void vanillahud$hearts$hide(CallbackInfo ci) {
        if (!Huds.INSTANCE.getHealth().shouldDraw()) ci.cancel();
    }
    *///?}

    @WrapMethod(
            //? if <26 {
            /*method = "renderHearts"
            *///?} else {
            method = "extractHearts"
            //?}
    )
    private void vanillahud$healthAnimation(
            GuiGraphicsExtractor graphics, Player player, int xLeft, int yLineBase, int healthRowHeight,
            int heartOffsetIndex, float maxHealth, int currentHealth, int oldHealth,
            int absorption, boolean blink, Operation<Void> original) {
        HealthHud hud = Huds.INSTANCE.getHealth();
        //? if <=1.21.6 && >1.8.9 {
        /*boolean draws = hud.shouldDraw();
        if (draws) HudTransform.beginIcons(graphics, hud);
        *///?}

        original.call(graphics, player, xLeft, yLineBase, healthRowHeight, heartOffsetIndex, maxHealth,
                currentHealth, oldHealth, absorption, blink && (hud.isDrawnAsVanilla() || (!hud.getPreviewing() && hud.getAnimation())));

        //? if <=1.21.6 && >1.8.9 {
        /*if (draws) HudTransform.endIcons(graphics);
        *///?}
    }

    @ModifyVariable(
            //? if >= 26 {
            method = "extractHeart", at = @At(value = "HEAD"), argsOnly = true, index = 5
            //?} else {
            /*method = "renderHearts", at = @At(value = "STORE"), ordinal = 1
            *///?}
    )
    private boolean vanillahud$setAlwaysHardcoreHearts(boolean isHardcore) {
        HealthHud hud = Huds.INSTANCE.getHealth();
        if (hud.isDrawnAsVanilla()) return isHardcore;
        int mode = hud.getHardcoreHearts();
        if (mode == 1) return true;
        if (mode == 2) return false;
        return isHardcore;
    }
    //?} else {
    /*@ModifyExpressionValue(
            method = "renderStatusBars",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelData;isHardcore()Z")
    )
    private boolean vanillahud$hardcoreHearts(boolean isHardcore) {
        HealthHud hud = Huds.INSTANCE.getHealth();
        if (hud.isDrawnAsVanilla()) return isHardcore;
        int mode = hud.getHardcoreHearts();
        if (mode == 1) return true;
        if (mode == 2) return false;
        return isHardcore;
    }
    *///?}
}
