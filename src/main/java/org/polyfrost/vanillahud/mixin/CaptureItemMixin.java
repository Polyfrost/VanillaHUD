package org.polyfrost.vanillahud.mixin;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class CaptureItemMixin {
    @Inject(method = "renderGuiItem", at = @At("HEAD"), cancellable = true)
    private void vanillahud$item(@Nullable ItemStack stack, int x, int y, CallbackInfo ci) {
        if (stack != null && HudCapture.item(LegacyDrawContext.INSTANCE, stack, x, y)) ci.cancel();
    }

    @Inject(method = "renderGuiItemDecorations", at = @At("HEAD"), cancellable = true)
    private void vanillahud$decorations(Font font, @Nullable ItemStack stack, int x, int y, @Nullable String text, CallbackInfo ci) {
        if (HudCapture.itemDecorations()) ci.cancel();
    }
}
*///?}
