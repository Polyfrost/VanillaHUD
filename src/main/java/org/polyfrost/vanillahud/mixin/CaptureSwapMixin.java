package org.polyfrost.vanillahud.mixin;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class CaptureSwapMixin {
    @Shadow
    @Final
    private GuiRenderState guiRenderState;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void vanillahud$swapCaptures(CallbackInfo ci) {
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 0))
    private void vanillahud$submitDeferredText(CallbackInfo ci) {
        if (this.guiRenderState.isHudHidden || !HudCapture.hasDeferredText) return;
        HudCapture.forEachDeferredText(this.guiRenderState::addText);
    }
}
//?} elif >= 26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class CaptureSwapMixin {
    @Shadow
    @Final
    private GameRenderState gameRenderState;

    @Inject(method = "extractGui", at = @At("HEAD"))
    private void vanillahud$swapCaptures(CallbackInfo ci) {
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "extractGui", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }

    @Inject(method = "extractGui", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 0))
    private void vanillahud$submitDeferredText(CallbackInfo ci) {
        if (Minecraft.getInstance().options.hideGui || !HudCapture.hasDeferredText) return;
        HudCapture.forEachDeferredText(this.gameRenderState.guiRenderState::addText);
    }
}
*///?} elif >= 1.21.8 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class CaptureSwapMixin {
    @Shadow
    @Final
    private GuiRenderState guiRenderState;

    @Inject(method = "render", at = @At("HEAD"))
    private void vanillahud$swapCaptures(CallbackInfo ci) {
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0))
    private void vanillahud$submitDeferredText(CallbackInfo ci) {
        if (Minecraft.getInstance().options.hideGui || !HudCapture.hasDeferredText) return;
        HudCapture.forEachDeferredText(this.guiRenderState::submitText);
    }
}
*///?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(GameRenderer.class)
public class CaptureSwapMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void vanillahud$swapCaptures(CallbackInfo ci) {
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0))
    private void vanillahud$drawDeferredText(CallbackInfo ci, @Local GuiGraphicsExtractor graphics) {
        if (Minecraft.getInstance().options.hideGui || !HudCapture.hasDeferredText) return;
        boolean[] drew = {false};
        HudCapture.<Consumer<GuiGraphicsExtractor>>forEachDeferredText(redraw -> {
            redraw.accept(graphics);
            drew[0] = true;
        });
        if (drew[0]) RenderSystem.clear(GlConst.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
    }
}
*///?} else {
/*import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class CaptureSwapMixin {
    @Inject(method = "render(FJ)V", at = @At("HEAD"))
    private void vanillahud$offWorldFrame(CallbackInfo ci) {
        OffWorldDemo.frame(LegacyDrawContext.INSTANCE);
    }
}
*///?}
