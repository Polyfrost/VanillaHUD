package org.polyfrost.vanillahud.mixin;

//? if > 1.8.9 {
//? if <26.4
//import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
//? if <1.21.8
//import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.vanillahud.hud.VanillaHud;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public class GuiFrameMixin {

    // 1.8.9 starts the frame in GuiEditorMixin's render wrapper
    //? if <26 {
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

    // OneConfig draws the HUDs that go under chat at the head of this method
    //? if <1.21.8 {
    /*@Inject(method = "renderChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;isChatFocused()Z"))
    private void vanillahud$deferredTextUnderChat(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (HudCapture.deferredUnderChat && HudManager.getChatLayersSplit() && !HudManager.INSTANCE.isEditorOpen()) HudCapture.drawDeferredText(graphics, true);
    }
    *///?}
}
//?}
