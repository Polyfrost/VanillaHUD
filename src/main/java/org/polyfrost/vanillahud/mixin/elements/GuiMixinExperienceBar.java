package org.polyfrost.vanillahud.mixin.elements;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.hud.ExperienceBarHud;
import org.polyfrost.vanillahud.hud.ExperienceLevelHud;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public class GuiMixinExperienceBar {
    // 1.8.9 draws the bar and the level number together in renderXpBar, and renderJumpBar
    // replaces it while riding, so each draw gets its own transform to let the two elements
    // move independently.
    @WrapOperation(method = {"renderXpBar", "renderJumpBar"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;drawTexture(IIIIII)V"))
    private void vanillahud$xpBarSprite(Gui self, int x, int y, int u, int v, int width, int height,
                                        Operation<Void> original) {
        ExperienceBarHud hud = Huds.INSTANCE.getExperienceBar();
        if (!hud.shouldDraw()) return;
        HudTransform.begin(LegacyDrawContext.INSTANCE, hud);
        original.call(self, x, y, u, v, width, height);
        HudTransform.end(LegacyDrawContext.INSTANCE);
    }

    @WrapOperation(method = "renderXpBar", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;draw(Ljava/lang/String;III)I"))
    private int vanillahud$xpLevel(Font font, String text, int x, int y, int color,
                                   Operation<Integer> original) {
        ExperienceLevelHud hud = Huds.INSTANCE.getExperienceLevel();
        if (!hud.shouldDraw()) return 0;
        HudTransform.beginText(LegacyDrawContext.INSTANCE, hud);
        int width = original.call(font, text, x, y, color);
        HudTransform.endText(LegacyDrawContext.INSTANCE, hud);
        return width;
    }
}
*///?} elif <=1.21.5 {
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
public class GuiMixinExperienceBar {
    @Inject(method = "renderExperienceBar", at = @At("HEAD"), order = 1100, cancellable = true)
    private void vanillahud$xpBar$hide(CallbackInfo ci) {
        if (!Huds.INSTANCE.getExperienceBar().shouldDraw()) ci.cancel();
    }

    @WrapMethod(method = "renderExperienceBar")
    private void vanillahud$xpBar(GuiGraphicsExtractor graphics, int xpBarX, Operation<Void> original) {
        if (!Huds.INSTANCE.getExperienceBar().shouldDraw()) {
            original.call(graphics, xpBarX);
            return;
        }

        HudTransform.begin(graphics, Huds.INSTANCE.getExperienceBar());
        original.call(graphics, xpBarX);
        HudTransform.end(graphics);
    }
}
*///?}
