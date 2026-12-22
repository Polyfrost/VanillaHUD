package org.polyfrost.vanillahud.mixin.elements;

//? if > 1.8.9 {
import org.spongepowered.asm.mixin.Mixin;

//? if <26 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
//? if >=26 {
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
//? if <26.4
//import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.StatusEffectsHud;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}
//? if >=1.21.8 {
import org.polyfrost.vanillahud.render.ForeignTransform;
//?}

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
public class GuiMixinStatusEffects {
    //? if >=1.21.8 {
    @Inject(
            //? if <26 {
            /*method = "renderEffects",
            *///?} else {
            method = "extractEffects",
            //?}
            at = @At("HEAD")
    )
    private void vanillahud$foreignProbe(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/, CallbackInfo ci) {
        ForeignTransform.probe(graphics);
    }
    //?}

    //? if <26 {
    /*@Inject(method = "renderEffects", at = @At("HEAD"), order = 1100, cancellable = true)
    private void vanillahud$statusEffects$hide(CallbackInfo ci) {
        if (!Huds.INSTANCE.getStatusEffects().shouldDraw()) ci.cancel();
    }

    @WrapMethod(method = "renderEffects")
    private void vanillahud$statusEffects(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        if (!Huds.INSTANCE.getStatusEffects().shouldDraw()) {
            original.call(graphics, deltaTracker);
            return;
        }

        HudTransform.begin(graphics, Huds.INSTANCE.getStatusEffects());
        original.call(graphics, deltaTracker);
        HudTransform.end(graphics);
    }
    *///?} else {
    @Inject(
            method = "extractEffects",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;isAmbient()Z")
    )
    private void vanillahud$shiftEffectRow(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/, CallbackInfo ci,
                                           @Local(name = "x") LocalIntRef x, @Local(name = "y") LocalIntRef y) {
        StatusEffectsHud hud = Huds.INSTANCE.getStatusEffects();
        if (hud.isDrawnAsVanilla() || !hud.shouldDraw()) return;

        int rowY = y.get();
        x.set(x.get() + hud.rowShiftX(rowY));
        y.set(rowY + hud.rowShiftY(rowY));
    }
    //?}
}
//?}
