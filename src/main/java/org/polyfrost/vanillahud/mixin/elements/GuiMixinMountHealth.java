package org.polyfrost.vanillahud.mixin.elements;

//? if <1.21.6 && >1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixinMountHealth {
    @Inject(method = "renderVehicleHealth", at = @At("HEAD"), order = 1100, cancellable = true)
    private void vanillahud$mount$hide(CallbackInfo ci) {
        if (!Huds.INSTANCE.getHunger().shouldDraw()) ci.cancel();
    }

    @WrapMethod(method = "renderVehicleHealth")
    private void vanillahud$mount(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!Huds.INSTANCE.getHunger().shouldDraw()) {
            original.call(graphics);
            return;
        }

        HudTransform.beginIcons(graphics, Huds.INSTANCE.getHunger());
        original.call(graphics);
        HudTransform.endIcons(graphics);
    }
}
*///?}
