package org.polyfrost.vanillahud.mixin.elements;

//? if 1.21.1 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixinAir {
    @Inject(
            method = "renderPlayerHealth",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getMaxAirSupply()I")
    )
    private void vanillahud$air(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (Huds.INSTANCE.getAir().shouldDraw()) HudTransform.beginIcons(guiGraphics, Huds.INSTANCE.getAir());
    }

    // the bubbles are the only sprites renderPlayerHealth draws itself
    @WrapWithCondition(
            method = "renderPlayerHealth",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/Identifier;IIII)V")
    )
    private boolean vanillahud$hideAir(GuiGraphicsExtractor guiGraphics, Identifier sprite, int x, int y, int width, int height) {
        return Huds.INSTANCE.getAir().shouldDraw();
    }

    @Inject(
            method = "renderPlayerHealth",
            at = @At("TAIL")
    )
    private void vanillahud$airEnd(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (Huds.INSTANCE.getAir().shouldDraw()) HudTransform.endIcons(guiGraphics);
    }
}
*///?}
