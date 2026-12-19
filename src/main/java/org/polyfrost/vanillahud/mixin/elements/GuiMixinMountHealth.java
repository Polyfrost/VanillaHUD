package org.polyfrost.vanillahud.mixin.elements;

//? if <1.21.6 && >1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Gui.class)
public class GuiMixinMountHealth {
    @WrapMethod(method = "renderVehicleHealth")
    private void vanillahud$mount(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!Huds.INSTANCE.getHunger().shouldDraw()) return;

        HudTransform.beginIcons(graphics, Huds.INSTANCE.getHunger());
        original.call(graphics);
        HudTransform.endIcons(graphics);
    }
}
*///?}
