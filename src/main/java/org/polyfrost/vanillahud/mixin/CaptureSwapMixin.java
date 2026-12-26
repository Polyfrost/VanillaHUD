package org.polyfrost.vanillahud.mixin;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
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
        if (HudCapture.textSink == null) HudCapture.textSink = text -> this.guiRenderState.addText((GuiTextRenderState) text);
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }
}
//?} elif >= 26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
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
        if (HudCapture.textSink == null) HudCapture.textSink = text -> this.gameRenderState.guiRenderState.addText((GuiTextRenderState) text);
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "extractGui", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }
}
*///?} elif >= 1.21.8 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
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
        if (HudCapture.textSink == null) HudCapture.textSink = text -> this.guiRenderState.submitText((GuiTextRenderState) text);
        HudCapture.swapBeforePrepare();
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "NEW", target = "net/minecraft/client/gui/GuiGraphicsExtractor"))
    private GuiGraphicsExtractor vanillahud$offWorldFrame(GuiGraphicsExtractor graphics) {
        OffWorldDemo.frame(graphics);
        return graphics;
    }
}
*///?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
        HudCapture.drawDeferredText(graphics, false);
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
