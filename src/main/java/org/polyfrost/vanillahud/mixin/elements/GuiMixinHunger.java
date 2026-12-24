package org.polyfrost.vanillahud.mixin.elements;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.HungerHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.6 {
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

//? if <1.21.6 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.vanillahud.render.HudTransform;
*///?}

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
public class GuiMixinHunger {
    //? if <1.21.6 {
    /*@AllowInjector.OriginalCall(reason = "AppleSkin draws the exhaustion bar at HEAD, which has to hide with the hunger bar")
    @WrapMethod(method = "renderFood")
    private void vanillahud$hunger(
            GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, Operation<Void> original) {
        if (!Huds.INSTANCE.getHunger().shouldDraw()) return;

        HudTransform.beginIcons(graphics, Huds.INSTANCE.getHunger());
        original.call(graphics, player, yLineBase, xRight);
        HudTransform.endIcons(graphics);
    }
    *///?}

    // 1.8.9 shakes the food icons from inside renderStatusBars, where the call cannot be told
    // apart from the heart jitter, so the toggle has no hook there yet
    @ModifyExpressionValue(
            //? if < 26 {
            /*method = "renderFood",
            *///?} else {
            method = "extractFood",
            //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I")
    )
    private int vanillahud$hungerShake(int original) {
        HungerHud hud = Huds.INSTANCE.getHunger();
        return hud.isDrawnAsVanilla() || hud.getAnimation() ? original : 1;
    }

    //? if >=1.21.6 {
    @Inject(
            //? if >=26 {
            method = "extractPlayerHealth",
            //?} else
            /*method = "renderPlayerHealth",*/
            at = @At(
                    value = "INVOKE",
                    //? if >=26.2 {
                    target = "Lnet/minecraft/client/gui/Hud;extractFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"
                    //?} elif >=26 {
                    /*target = "Lnet/minecraft/client/gui/Gui;extractFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"
                    *///?} else
                    /*target = "Lnet/minecraft/client/gui/Gui;renderFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"*/
            ),
            require = 0
    )
    private void vanillahud$foodAsked(CallbackInfo ci) {
        HudCapture.asked(Huds.INSTANCE.getHunger(), 0);
    }
    //?}
}
//?}
