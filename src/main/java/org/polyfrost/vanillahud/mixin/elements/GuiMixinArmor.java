package org.polyfrost.vanillahud.mixin.elements;

//? if <1.21.6 && >1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixinArmor {
    @Inject(method = "renderArmor", at = @At("HEAD"), order = 1100, cancellable = true)
    private static void vanillahud$armor$hide(CallbackInfo ci) {
        if (!Huds.INSTANCE.getArmor().shouldDraw()) ci.cancel();
    }

    @WrapMethod(method = "renderArmor")
    private static void vanillahud$armor(
            GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, Operation<Void> original) {
        if (!Huds.INSTANCE.getArmor().shouldDraw()) {
            original.call(graphics, player, yLineBase, numHealthRows, healthRowHeight, xLeft);
            return;
        }

        HudTransform.beginIcons(graphics, Huds.INSTANCE.getArmor());
        original.call(graphics, player, yLineBase, numHealthRows, healthRowHeight, xLeft);
        HudTransform.endIcons(graphics);
    }
}
*///?}
