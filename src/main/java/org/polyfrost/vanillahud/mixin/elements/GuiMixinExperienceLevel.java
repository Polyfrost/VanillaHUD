package org.polyfrost.vanillahud.mixin.elements;

//? if <1.21.4 && >1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Gui.class)
public class GuiMixinExperienceLevel {
    @AllowInjector.OriginalCall(reason = "Raised moves the pose at HEAD and back at TAIL, so a cancel would leave it moved")
    @WrapMethod(method = "renderExperienceLevel")
    private void vanillahud$xpLevel(GuiGraphicsExtractor graphics, DeltaTracker delta, Operation<Void> original) {
        if (!Huds.INSTANCE.getExperienceLevel().shouldDraw()) return;

        HudTransform.beginText(graphics, Huds.INSTANCE.getExperienceLevel());
        original.call(graphics, delta);
        HudTransform.endText(graphics, Huds.INSTANCE.getExperienceLevel());
    }
}
*///?}
