package org.polyfrost.vanillahud.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if > 1.8.9
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;

//? if >=26.4-alpha {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} elif >=1.21.6 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?}

@Mixin(GuiGraphicsExtractor.class)
public class UprightIconMixin {
    @WrapMethod(method = "blitSprite(" +
            //? if >=26.4-alpha {
            /*"Lnet/minecraft/client/gui/GuiPipeline;" +
            *///?} elif >=1.21.6 {
            "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;" +
            //?}
            "Lnet/minecraft/resources/Identifier;IIII)V")
    private void vanillahud$uprightIcon(
            //? if >=26.4-alpha {
            /*GuiPipeline pipeline,
            *///?} elif >=1.21.6 {
            RenderPipeline pipeline,
            //?}
            Identifier sprite, int x, int y, int width, int height, Operation<Void> original) {
        GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
        boolean rotated = HudTransform.uprightIcon(self, x, y, width, height);
        original.call(
                //? if >=1.21.2 {
                pipeline,
                //?}
                sprite, x, y, width, height);
        if (rotated) HudTransform.endUprightIcon(self);
    }

    //? if >=26.4-alpha {
    /*@WrapMethod(method = "innerBlit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V")
    private void vanillahud$mirrorQuad(
            GuiPipeline pipeline,
            Identifier location, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color,
            Operation<Void> original) {
        int dy = HudTransform.mirrorShift(y0, y1);
        original.call(pipeline, location, x0, x1, y0 + dy, y1 + dy, u0, u1, v0, v1, color);
    }
    *///?} elif >=1.21.2 {
    @WrapMethod(method = "innerBlit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V")
    private void vanillahud$mirrorQuad(
            RenderPipeline pipeline,
            Identifier location, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color,
            Operation<Void> original) {
        int dy = HudTransform.mirrorShift(y0, y1);
        original.call(pipeline, location, x0, x1, y0 + dy, y1 + dy, u0, u1, v0, v1, color);
    }
    //?} else {
    /*@WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFF)V")
    private void vanillahud$mirrorQuad(Identifier location, int x0, int x1, int y0, int y1, int z,
                                       float u0, float u1, float v0, float v1, Operation<Void> original) {
        int dy = HudTransform.mirrorShift(y0, y1);
        original.call(location, x0, x1, y0 + dy, y1 + dy, z, u0, u1, v0, v1);
    }

    @WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFFFFFF)V")
    private void vanillahud$mirrorTintedQuad(Identifier location, int x0, int x1, int y0, int y1, int z,
                                             float u0, float u1, float v0, float v1,
                                             float r, float g, float b, float a, Operation<Void> original) {
        int dy = HudTransform.mirrorShift(y0, y1);
        original.call(location, x0, x1, y0 + dy, y1 + dy, z, u0, u1, v0, v1, r, g, b, a);
    }
    *///?}
}
//?} else {
/*// 1.8.9 blits every HUD sprite through GameGui.drawTexture and draws all the status bars in
// renderStatusBars, so each bar's icons are told apart by their row in icons.png and given
// the transform of their own element. Argentum batches these blits and draws them later,
// losing any GL rotation around them, so rotated icons are turned upright in LegacyIconBatch.
// While a capture runs, icons skip Argentum's batch so the capture hook on drawTexture records them.
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.compat.LegacyIconBatch;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.VanillaHud;
import org.polyfrost.vanillahud.render.HudCapture;
import org.polyfrost.vanillahud.render.HudTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public abstract class UprightIconMixin extends GuiElement {
    @WrapOperation(method = "renderStatusBars", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GameGui;drawTexture(IIIIII)V"))
    private void vanillahud$statusIcon(GameGui self, int x, int y, int u, int v, int width, int height,
                                       Operation<Void> original) {
        VanillaHud hud;
        if (v == 18) hud = Huds.INSTANCE.getAir();
        else if (v == 27) hud = Huds.INSTANCE.getHunger();
        else if (v == 9) hud = x < LegacyDrawContext.INSTANCE.guiWidth() / 2
                ? Huds.INSTANCE.getArmor() : Huds.INSTANCE.getHunger();
        else hud = Huds.INSTANCE.getHealth();

        if (!HudTransform.iconRun(LegacyDrawContext.INSTANCE, hud)) return;
        y += HudTransform.mirrorShift(y, y + height);
        int turns = HudTransform.getIconTurns();
        if (HudCapture.isActive()) {
            this.drawTexture(x, y, u, v, width, height);
        } else if (turns == 0) {
            original.call(self, x, y, u, v, width, height);
        } else {
            LegacyIconBatch.quad(x, y, u, v, width, height, width, height, 256, 256, this.drawOffset, turns);
            LegacyIconBatch.draw();
        }
    }

    @Inject(method = "renderStatusBars", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/profiler/Profiler;pop()V"))
    private void vanillahud$endStatusIcons(Window window, CallbackInfo ci) {
        HudTransform.endIconRun(LegacyDrawContext.INSTANCE);
    }

    @Inject(method = "renderStatusBars", at = @At("RETURN"))
    private void vanillahud$endStatusIconsOnReturn(Window window, CallbackInfo ci) {
        HudTransform.endIconRun(LegacyDrawContext.INSTANCE);
    }

    @WrapOperation(method = {"renderHotbar", "renderXpBar", "renderJumpBar"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GameGui;drawTexture(IIIIII)V"))
    private void vanillahud$mirrorQuad(GameGui self, int x, int y, int u, int v, int width, int height,
                                       Operation<Void> original) {
        original.call(self, x, y + HudTransform.mirrorShift(y, y + height), u, v, width, height);
    }
}
*///?}
