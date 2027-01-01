package org.polyfrost.vanillahud.mixin;

//? if >=1.21.8 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?}
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.render.HeldTooltipBounds;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26 {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
*///?}

@Mixin(value = GuiGraphicsExtractor.class, priority = 1500)
public abstract class DrawCaptureMixin {
    @Shadow
    private static GuiSpriteScaling getSpriteScaling(TextureAtlasSprite sprite) {
        throw new AssertionError();
    }

    @Unique
    private GuiGraphicsExtractor vanillahud$self() {
        return (GuiGraphicsExtractor) (Object) this;
    }

    //? if >=26.4 {
    @Inject(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$sprite(GuiPipeline pipeline, TextureAtlasSprite sprite, int x, int y, int w, int h, int color, CallbackInfo ci) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.INSTANCE.getCapturing() &&
                getSpriteScaling(sprite) instanceof GuiSpriteScaling.Stretch &&
                HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, color))
            ci.cancel();
    }

    @Inject(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$spritePart(GuiPipeline pipeline, TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int w, int h, int color, CallbackInfo ci) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, color)) ci.cancel();
    }

    @Inject(method = "innerBlit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$texture(GuiPipeline pipeline, Identifier id, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color, CallbackInfo ci) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, color)) ci.cancel();
    }

    @WrapMethod(method = "blitNineSlicedSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/resources/metadata/gui/GuiSpriteScaling$NineSlice;IIIII)V")
    private void vanillahud$inline$nineSlice(GuiPipeline pipeline, TextureAtlasSprite sprite, GuiSpriteScaling.NineSlice scaling, int x, int y, int w, int h, int color, Operation<Void> original) {
        HudCapture.nineSlice = sprite;
        try {
            original.call(pipeline, sprite, scaling, x, y, w, h, color);
        } finally {
            HudCapture.nineSlice = null;
        }
    }
    //?} else {
    /*@Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$sprite(RenderPipeline pipeline, TextureAtlasSprite sprite, int x, int y, int w, int h, int color, CallbackInfo ci) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.INSTANCE.getCapturing() &&
                getSpriteScaling(sprite) instanceof GuiSpriteScaling.Stretch &&
                HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, color)) ci.cancel();
    }

    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$spritePart(RenderPipeline pipeline, TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int w, int h, int color, CallbackInfo ci) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, color)) ci.cancel();
    }

    @Inject(method = "innerBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$texture(RenderPipeline pipeline, Identifier id, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color, CallbackInfo ci) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, color)) ci.cancel();
    }

    @WrapMethod(method = "blitNineSlicedSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/resources/metadata/gui/GuiSpriteScaling$NineSlice;IIIII)V")
    private void vanillahud$inline$nineSlice(RenderPipeline pipeline, TextureAtlasSprite sprite, GuiSpriteScaling.NineSlice scaling, int x, int y, int w, int h, int color, Operation<Void> original) {
        HudCapture.nineSlice = sprite;
        try {
            original.call(pipeline, sprite, scaling, x, y, w, h, color);
        } finally {
            HudCapture.nineSlice = null;
        }
    }
    *///?}

    //? if >=26.4 {
    @Inject(method = "innerTiledBlit(Lnet/minecraft/client/gui/GuiPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$tiled(GuiPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, CallbackInfo ci) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) ci.cancel();
    }
    //?} elif >=26 {
    /*@Inject(method = "innerTiledBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$tiled(RenderPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, CallbackInfo ci) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) ci.cancel();
    }
    *///?} else {
    /*@Inject(method = "submitTiledBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$tiled(RenderPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, CallbackInfo ci) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) ci.cancel();
    }
    *///?}
    //? if >=26.4 {
    @Inject(method = "fill(Lnet/minecraft/client/gui/GuiPipeline;IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$fill(GuiPipeline pipeline, int x0, int y0, int x1, int y1, int color, CallbackInfo ci) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.fill(vanillahud$self(), x0, y0, x1, y1, color);
        if (pipeline == GuiPipeline.DEFAULT && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$fill(RenderPipeline pipeline, int x0, int y0, int x1, int y1, int color, CallbackInfo ci) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.fill(vanillahud$self(), x0, y0, x1, y1, color);
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean untextured = pipeline == RenderPipelines.GUI;
        if (untextured && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) ci.cancel();
    }
    *///?}

    @WrapMethod(method = "enableScissor")
    private void vanillahud$inline$clipStart(int x0, int y0, int x1, int y1, Operation<Void> original) {
        HudCapture.clipStart(vanillahud$self(), x0, y0, x1, y1);
        original.call(x0, y0, x1, y1);
    }

    @WrapMethod(method = "disableScissor")
    private void vanillahud$inline$clipEnd(Operation<Void> original) {
        HudCapture.clipEnd();
        original.call();
    }

    //? if >=26 {
    @Inject(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V", at = @At("HEAD"), cancellable = true)
    //?} else
    /*@Inject(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V", at = @At("HEAD"), cancellable = true)*/
    private void vanillahud$item(@Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        if (HudCapture.item(vanillahud$self(), stack, x, y)) ci.cancel();
    }

    //? if >=26 {
    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), cancellable = true)
    //?} else
    /*@Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), cancellable = true)*/
    private void vanillahud$string(Font font, @Nullable String text, int x, int y, int color, boolean shadow, CallbackInfo ci) {
        if (text != null && HeldTooltipBounds.recording) HeldTooltipBounds.text(vanillahud$self(), x, y, font.width(text), color);
        if (text != null) {
            boolean drop = TextShadowHook.apply(shadow);
            FormattedCharSequence drawn = HudCapture.drawnText(font, text);
            if (drawn != null ? HudCapture.text(vanillahud$self(), drawn, x, y, color, drop) : HudCapture.text(vanillahud$self(), text, x, y, color, drop)) ci.cancel();
        }
    }

    //? if >=26 {
    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), cancellable = true)
    //?} else
    /*@Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), cancellable = true)*/
    private void vanillahud$sequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, CallbackInfo ci) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.text(vanillahud$self(), x, y, font.width(text), color);
        if (HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, TextShadowHook.apply(shadow))) ci.cancel();
    }

    //? if >=26 {
    @WrapOperation(
            method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addText(Lnet/minecraft/client/renderer/state/gui/GuiTextRenderState;)V")
    )
    //?} else {
    /*@WrapOperation(
            method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/state/GuiRenderState;submitText(Lnet/minecraft/client/gui/render/state/GuiTextRenderState;)V")
    )
    *///?}
    private void vanillahud$inline$deferUncapturedText(GuiRenderState state, GuiTextRenderState text, Operation<Void> original) {
        if (!HudCapture.deferText(text)) original.call(state, text);
    }
}
//?} elif > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.function.Consumer;

@Mixin(value = GuiGraphicsExtractor.class, priority = 1500)
public abstract class DrawCaptureMixin {
    @Unique
    private final ArrayDeque<int[]> vanillahud$clips = new ArrayDeque<>();

    @Unique
    private GuiGraphicsExtractor vanillahud$self() {
        return (GuiGraphicsExtractor) (Object) this;
    }

    @Unique
    private static int vanillahud$argb(float r, float g, float b, float a) {
        return ((int) (a * 255f) << 24) | ((int) (r * 255f) << 16) | ((int) (g * 255f) << 8) | (int) (b * 255f);
    }

    // this version tints through the shader colour
    @Unique
    private static int vanillahud$tint() {
        float[] c = RenderSystem.getShaderColor();
        return vanillahud$argb(c[0], c[1], c[2], c[3]);
    }

    @Inject(method = "blitSprite(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$sprite(TextureAtlasSprite sprite, int x, int y, int z, int w, int h, CallbackInfo ci) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$tint())) ci.cancel();
    }

    @Inject(method = "blitSprite(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$spritePart(TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int z, int w, int h, CallbackInfo ci) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, vanillahud$tint())) ci.cancel();
    }

    @Inject(method = "blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$atlasSprite(int x, int y, int z, int w, int h, TextureAtlasSprite sprite, CallbackInfo ci) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$tint())) ci.cancel();
    }

    @Inject(method = "blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFF)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$atlasSpriteTinted(int x, int y, int z, int w, int h, TextureAtlasSprite sprite, float r, float g, float b, float a, CallbackInfo ci) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$argb(r, g, b, a))) ci.cancel();
    }

    @AllowInjector.OriginalCall(reason = "ImmediatelyFast batches the quad and cancels at HEAD, so an inject would never capture it")
    @WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFF)V")
    private void vanillahud$inline$texture(Identifier id, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0, float v1, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, vanillahud$tint())) return;
        original.call(id, x0, x1, y0, y1, z, u0, u1, v0, v1);
    }

    @AllowInjector.OriginalCall(reason = "ImmediatelyFast batches the quad and cancels at HEAD, so an inject would never capture it")
    @WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFFFFFF)V")
    private void vanillahud$inline$textureTinted(Identifier id, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0, float v1, float r, float g, float b, float a, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, vanillahud$argb(r, g, b, a))) return;
        original.call(id, x0, x1, y0, y1, z, u0, u1, v0, v1, r, g, b, a);
    }

    @Inject(method = "fill(Lnet/minecraft/client/renderer/RenderType;IIIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$fill(RenderType type, int x0, int y0, int x1, int y1, int z, int color, CallbackInfo ci) {
        // render types are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean gui = type == RenderType.gui() || type == RenderType.guiOverlay();
        if (gui && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) ci.cancel();
    }

    @WrapMethod(method = "enableScissor")
    private void vanillahud$inline$clipStart(int x0, int y0, int x1, int y1, Operation<Void> original) {
        HudCapture.clipStart(vanillahud$self(), x0, y0, x1, y1);
        vanillahud$clips.addLast(new int[]{x0, y0, x1, y1});
        original.call(x0, y0, x1, y1);
    }

    @WrapMethod(method = "disableScissor")
    private void vanillahud$inline$clipEnd(Operation<Void> original) {
        HudCapture.clipEnd();
        vanillahud$clips.pollLast();
        original.call();
    }

    @Inject(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$item(@Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed, int offset, CallbackInfo ci) {
        if (HudCapture.item(vanillahud$self(), stack, x, y)) ci.cancel();
    }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I", at = @At("HEAD"), cancellable = true)
    private void vanillahud$string(Font font, @Nullable String text, int x, int y, int color, boolean shadow, CallbackInfoReturnable<Integer> cir) {
        boolean drop = TextShadowHook.apply(shadow);
        if (text != null && HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, drop)) {
            int width = HudCapture.getTextWidth();
            cir.setReturnValue(x + (width >= 0 ? width : font.width(text)) + (drop ? 1 : 0));
        }
    }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I", at = @At("HEAD"), cancellable = true)
    private void vanillahud$sequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, CallbackInfoReturnable<Integer> cir) {
        boolean drop = TextShadowHook.apply(shadow);
        if (HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, drop)) {
            int width = HudCapture.getTextWidth();
            cir.setReturnValue(x + (width >= 0 ? width : font.width(text)) + (drop ? 1 : 0));
        } else if (HudCapture.canDeferText() && HudCapture.deferText(vanillahud$redraw(font, text, x, y, color, drop))) {
            cir.setReturnValue(x + font.width(text) + (drop ? 1 : 0));
        }
    }

    @Unique
    private Consumer<GuiGraphicsExtractor> vanillahud$redraw(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        Matrix4f pose = new Matrix4f(vanillahud$self().pose().last().pose());
        int[][] clips = vanillahud$clips.toArray(new int[0][]);
        float[] tint = RenderSystem.getShaderColor().clone();
        return g -> {
            for (int[] c : clips) g.enableScissor(c[0], c[1], c[2], c[3]);
            float[] old = RenderSystem.getShaderColor().clone();
            RenderSystem.setShaderColor(tint[0], tint[1], tint[2], tint[3]);
            // each layer of the game's HUD sits higher than the last, so text kept at its own depth would fail the depth test
            float z = Math.max(pose.m32(), g.pose().last().pose().m32());
            g.pose().pushPose();
            g.pose().last().pose().set(pose).m32(z);
            g.drawString(font, text, x, y, color, shadow);
            g.pose().popPose();
            RenderSystem.setShaderColor(old[0], old[1], old[2], old[3]);
            for (int i = 0; i < clips.length; i++) g.disableScissor();
        };
    }
}
*///?} else {
/*import net.minecraft.client.gui.GuiElement;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.8.9 has no draw context, so each kind of draw is caught where it reaches GL: these for quads,
// with the font, item, texture and colour hooks in the Capture mixins beside this one
@Mixin(value = GuiElement.class, priority = 1500)
public abstract class DrawCaptureMixin {
    @Inject(method = "drawTexture(IIIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$quad(int x, int y, int u, int v, int w, int h, CallbackInfo ci) {
        float s = 1f / 256f;
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u * s, v * s, (u + w) * s, (v + h) * s)) ci.cancel();
    }

    @Inject(method = "drawTexture(FFIIII)V", at = @At("HEAD"), cancellable = true)
    private void vanillahud$fractional(float x, float y, int u, int v, int w, int h, CallbackInfo ci) {
        float s = 1f / 256f;
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u * s, v * s, (u + w) * s, (v + h) * s)) ci.cancel();
    }

    @Inject(method = "drawTexture(IIFFIIFF)V", at = @At("HEAD"), cancellable = true)
    private static void vanillahud$sized(int x, int y, float u, float v, int w, int h, float texW, float texH, CallbackInfo ci) {
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u / texW, v / texH, (u + w) / texW, (v + h) / texH)) ci.cancel();
    }

    @Inject(method = "drawTexture(IIFFIIIIFF)V", at = @At("HEAD"), cancellable = true)
    private static void vanillahud$scaled(int x, int y, float u, float v, int uW, int vH, int w, int h, float texW, float texH, CallbackInfo ci) {
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u / texW, v / texH, (u + uW) / texW, (v + vH) / texH)) ci.cancel();
    }

    @Inject(method = "fill(IIIII)V", at = @At("HEAD"), cancellable = true)
    private static void vanillahud$fill(int x0, int y0, int x1, int y1, int color, CallbackInfo ci) {
        if (HudCapture.fill(LegacyDrawContext.INSTANCE, x0, y0, x1, y1, color)) ci.cancel();
    }
}
*///?}
