package org.polyfrost.vanillahud.mixin;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemRenderer.class)
public abstract class CaptureItemMixin {
    @WrapMethod(method = "renderGuiItem")
    private void vanillahud$item(@Nullable ItemStack stack, int x, int y, Operation<Void> original) {
        if (stack != null && HudCapture.item(LegacyDrawContext.INSTANCE, stack, x, y)) return;
        original.call(stack, x, y);
    }

    @WrapMethod(method = "renderGuiItemDecorations")
    private void vanillahud$decorations(Font font, @Nullable ItemStack stack, int x, int y, @Nullable String text, Operation<Void> original) {
        if (HudCapture.itemDecorations()) return;
        original.call(font, stack, x, y, text);
    }
}
*///?}
