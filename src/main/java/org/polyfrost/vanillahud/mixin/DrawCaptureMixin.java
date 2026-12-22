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
    @WrapMethod(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V")
    private void vanillahud$inline$sprite(GuiPipeline pipeline, TextureAtlasSprite sprite, int x, int y, int w, int h, int color, Operation<Void> original) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.INSTANCE.getCapturing() &&
                getSpriteScaling(sprite) instanceof GuiSpriteScaling.Stretch &&
                HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, color))
            return;
        original.call(pipeline, sprite, x, y, w, h, color);
    }

    @WrapMethod(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V")
    private void vanillahud$inline$spritePart(GuiPipeline pipeline, TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int w, int h, int color, Operation<Void> original) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, color)) return;
        original.call(pipeline, sprite, texW, texH, u, v, x, y, w, h, color);
    }

    @WrapMethod(method = "innerBlit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V")
    private void vanillahud$inline$texture(GuiPipeline pipeline, Identifier id, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color, Operation<Void> original) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, color)) return;
        original.call(pipeline, id, x0, x1, y0, y1, u0, u1, v0, v1, color);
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
    /*@WrapMethod(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V")
    private void vanillahud$inline$sprite(RenderPipeline pipeline, TextureAtlasSprite sprite, int x, int y, int w, int h, int color, Operation<Void> original) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.INSTANCE.getCapturing() &&
                getSpriteScaling(sprite) instanceof GuiSpriteScaling.Stretch &&
                HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, color)) return;
        original.call(pipeline, sprite, x, y, w, h, color);
    }

    @WrapMethod(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V")
    private void vanillahud$inline$spritePart(RenderPipeline pipeline, TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int w, int h, int color, Operation<Void> original) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, color)) return;
        original.call(pipeline, sprite, texW, texH, u, v, x, y, w, h, color);
    }

    @WrapMethod(method = "innerBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIFFFFI)V")
    private void vanillahud$inline$texture(RenderPipeline pipeline, Identifier id, int x0, int x1, int y0, int y1, float u0, float u1, float v0, float v1, int color, Operation<Void> original) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, color)) return;
        original.call(pipeline, id, x0, x1, y0, y1, u0, u1, v0, v1, color);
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
    @WrapMethod(method = "innerTiledBlit(Lnet/minecraft/client/gui/GuiPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V")
    private void vanillahud$inline$tiled(GuiPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, Operation<Void> original) {
        if (pipeline == GuiPipeline.TEXTURED && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) return;
        original.call(pipeline, texture, sampler, tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color);
    }
    //?} elif >=26 {
    /*@WrapMethod(method = "innerTiledBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V")
    private void vanillahud$inline$tiled(RenderPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, Operation<Void> original) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) return;
        original.call(pipeline, texture, sampler, tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color);
    }
    *///?} else {
    /*@WrapMethod(method = "submitTiledBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIIIFFFFI)V")
    private void vanillahud$inline$tiled(RenderPipeline pipeline, GpuTextureView texture, GpuSampler sampler, int tileW, int tileH, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color, Operation<Void> original) {
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean textured = pipeline == RenderPipelines.GUI_TEXTURED;
        if (textured && HudCapture.tiled(vanillahud$self(), tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color)) return;
        original.call(pipeline, texture, sampler, tileW, tileH, x0, y0, x1, y1, u0, u1, v0, v1, color);
    }
    *///?}
    //? if >=26.4 {
    @WrapMethod(method = "fill(Lnet/minecraft/client/gui/GuiPipeline;IIIII)V")
    private void vanillahud$inline$fill(GuiPipeline pipeline, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.fill(vanillahud$self(), x0, y0, x1, y1, color);
        if (pipeline == GuiPipeline.DEFAULT && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) return;
        original.call(pipeline, x0, y0, x1, y1, color);
    }
    //?} else {
    /*@WrapMethod(method = "fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V")
    private void vanillahud$inline$fill(RenderPipeline pipeline, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.fill(vanillahud$self(), x0, y0, x1, y1, color);
        // pipelines are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean untextured = pipeline == RenderPipelines.GUI;
        if (untextured && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) return;
        original.call(pipeline, x0, y0, x1, y1, color);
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
    @WrapMethod(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V")
    //?} else
    /*@WrapMethod(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V")*/
    private void vanillahud$inline$item(@Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed, Operation<Void> original) {
        if (HudCapture.item(vanillahud$self(), stack, x, y)) return;
        original.call(entity, level, stack, x, y, seed);
    }

    //? if >=26 {
    @WrapMethod(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    //?} else
    /*@WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")*/
    private void vanillahud$inline$string(Font font, @Nullable String text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        if (text != null && HeldTooltipBounds.recording) HeldTooltipBounds.text(vanillahud$self(), x, y, font.width(text), color);
        if (text != null) {
            boolean drop = TextShadowHook.apply(shadow);
            FormattedCharSequence drawn = HudCapture.drawnText(font, text);
            if (drawn != null ? HudCapture.text(vanillahud$self(), drawn, x, y, color, drop) : HudCapture.text(vanillahud$self(), text, x, y, color, drop)) return;
        }
        original.call(font, text, x, y, color, shadow);
    }

    //? if >=26 {
    @WrapMethod(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V")
    //?} else
    /*@WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V")*/
    private void vanillahud$inline$sequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, Operation<Void> original) {
        if (HeldTooltipBounds.recording) HeldTooltipBounds.text(vanillahud$self(), x, y, font.width(text), color);
        if (HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, TextShadowHook.apply(shadow))) return;
        original.call(font, text, x, y, color, shadow);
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
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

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

    @WrapMethod(method = "blitSprite(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V")
    private void vanillahud$inline$sprite(TextureAtlasSprite sprite, int x, int y, int z, int w, int h, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$tint())) return;
        original.call(sprite, x, y, z, w, h);
    }

    @WrapMethod(method = "blitSprite(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V")
    private void vanillahud$inline$spritePart(TextureAtlasSprite sprite, int texW, int texH, int u, int v, int x, int y, int z, int w, int h, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, texW, texH, u, v, w, h, x, y, w, h, vanillahud$tint())) return;
        original.call(sprite, texW, texH, u, v, x, y, z, w, h);
    }

    @WrapMethod(method = "blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V")
    private void vanillahud$inline$atlasSprite(int x, int y, int z, int w, int h, TextureAtlasSprite sprite, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$tint())) return;
        original.call(x, y, z, w, h, sprite);
    }

    @WrapMethod(method = "blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFF)V")
    private void vanillahud$inline$atlasSpriteTinted(int x, int y, int z, int w, int h, TextureAtlasSprite sprite, float r, float g, float b, float a, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.sprite(vanillahud$self(), sprite, x, y, w, h, vanillahud$argb(r, g, b, a))) return;
        original.call(x, y, z, w, h, sprite, r, g, b, a);
    }

    @WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFF)V")
    private void vanillahud$inline$texture(Identifier id, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0, float v1, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, vanillahud$tint())) return;
        original.call(id, x0, x1, y0, y1, z, u0, u1, v0, v1);
    }

    @WrapMethod(method = "innerBlit(Lnet/minecraft/resources/Identifier;IIIIIFFFFFFFF)V")
    private void vanillahud$inline$textureTinted(Identifier id, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0, float v1, float r, float g, float b, float a, Operation<Void> original) {
        if (HudCapture.INSTANCE.getCapturing() && HudCapture.texture(vanillahud$self(), id, x0, x1, y0, y1, u0, u1, v0, v1, vanillahud$argb(r, g, b, a))) return;
        original.call(id, x0, x1, y0, y1, z, u0, u1, v0, v1, r, g, b, a);
    }

    @WrapMethod(method = "fill(Lnet/minecraft/client/renderer/RenderType;IIIIII)V")
    private void vanillahud$inline$fill(RenderType type, int x0, int y0, int x1, int y1, int z, int color, Operation<Void> original) {
        // render types are singletons, so identity is the exact and cheapest check
        @SuppressWarnings("ReferenceEquality")
        boolean gui = type == RenderType.gui() || type == RenderType.guiOverlay();
        if (gui && HudCapture.fill(vanillahud$self(), x0, y0, x1, y1, color)) return;
        original.call(type, x0, y0, x1, y1, z, color);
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

    @WrapMethod(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V")
    private void vanillahud$inline$item(@Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed, int offset, Operation<Void> original) {
        if (HudCapture.item(vanillahud$self(), stack, x, y)) return;
        original.call(entity, level, stack, x, y, seed, offset);
    }

    @WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I")
    private int vanillahud$inline$string(Font font, @Nullable String text, int x, int y, int color, boolean shadow, Operation<Integer> original) {
        boolean drop = TextShadowHook.apply(shadow);
        if (text != null && HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, drop)) {
            int width = HudCapture.getTextWidth();
            return x + (width >= 0 ? width : font.width(text)) + (drop ? 1 : 0);
        }
        return original.call(font, text, x, y, color, shadow);
    }

    @WrapMethod(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I")
    private int vanillahud$inline$sequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, Operation<Integer> original) {
        boolean drop = TextShadowHook.apply(shadow);
        if (HudCapture.text(vanillahud$self(), HudCapture.drawnText(font, text), x, y, color, drop)) {
            int width = HudCapture.getTextWidth();
            return x + (width >= 0 ? width : font.width(text)) + (drop ? 1 : 0);
        }
        if (HudCapture.canDeferText() && HudCapture.deferText(vanillahud$redraw(font, text, x, y, color, drop))) {
            return x + font.width(text) + (drop ? 1 : 0);
        }
        return original.call(font, text, x, y, color, shadow);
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
            g.pose().pushPose();
            g.pose().last().pose().set(pose);
            g.drawString(font, text, x, y, color, shadow);
            g.pose().popPose();
            RenderSystem.setShaderColor(old[0], old[1], old[2], old[3]);
            for (int i = 0; i < clips.length; i++) g.disableScissor();
        };
    }
}
*///?} else {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiElement;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;

// 1.8.9 has no draw context, so each kind of draw is caught where it reaches GL: these for quads,
// with the font, item, texture and colour hooks in the Capture mixins beside this one
@Mixin(value = GuiElement.class, priority = 1500)
public abstract class DrawCaptureMixin {
    @WrapMethod(method = "drawTexture(IIIIII)V")
    private void vanillahud$inline$quad(int x, int y, int u, int v, int w, int h, Operation<Void> original) {
        float s = 1f / 256f;
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u * s, v * s, (u + w) * s, (v + h) * s)) return;
        original.call(x, y, u, v, w, h);
    }

    @WrapMethod(method = "drawTexture(IIFFIIFF)V")
    private static void vanillahud$inline$sized(int x, int y, float u, float v, int w, int h, float texW, float texH, Operation<Void> original) {
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u / texW, v / texH, (u + w) / texW, (v + h) / texH)) return;
        original.call(x, y, u, v, w, h, texW, texH);
    }

    @WrapMethod(method = "drawTexture(IIFFIIIIFF)V")
    private static void vanillahud$inline$scaled(int x, int y, float u, float v, int uW, int vH, int w, int h, float texW, float texH, Operation<Void> original) {
        if (HudCapture.isActive() && HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, w, h, u / texW, v / texH, (u + uW) / texW, (v + vH) / texH)) return;
        original.call(x, y, u, v, uW, vH, w, h, texW, texH);
    }

    @WrapMethod(method = "fill(IIIII)V")
    private static void vanillahud$inline$fill(int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        if (HudCapture.fill(LegacyDrawContext.INSTANCE, x0, y0, x1, y1, color)) return;
        original.call(x0, y0, x1, y1, color);
    }
}
*///?}
