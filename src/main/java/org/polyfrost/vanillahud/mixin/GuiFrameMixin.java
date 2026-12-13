package org.polyfrost.vanillahud.mixin;

//? if > 1.8.9 {
//? if > 1.8.9 && <26.4
//import net.minecraft.client.DeltaTracker;
//? if > 1.8.9
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} elif > 1.8.9 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.gui.GameGui;
*///?}
import org.polyfrost.vanillahud.hud.VanillaHud;
//? if > 1.8.9
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
@Mixin(Hud.class)
//?} elif > 1.8.9 {
/*@Mixin(Gui.class)
*///?} else {
/*@Mixin(GameGui.class)
*///?}
public class GuiFrameMixin {

    // 1.8.9 starts the frame in GuiEditorMixin's render wrapper
    //? if <26 && >1.8.9 {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void vanillahud$beginFrame(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        VanillaHud.beginFrame(graphics);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void vanillahud$endFrame(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        HudCapture.endFrame();
    }
    *///?} elif >=26 {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vanillahud$beginFrame(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker delta *//*?}*/, CallbackInfo ci) {
        VanillaHud.beginFrame(graphics);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void vanillahud$endFrame(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker delta *//*?}*/, CallbackInfo ci) {
        HudCapture.endFrame();
    }
    //?}
}
