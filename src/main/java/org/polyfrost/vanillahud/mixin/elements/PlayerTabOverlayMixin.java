package org.polyfrost.vanillahud.mixin.elements;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.TabListHud;
import org.polyfrost.vanillahud.render.ForeignTransform;
import org.polyfrost.vanillahud.render.HudCapture;
import org.polyfrost.vanillahud.render.HudTransform;
import org.polyfrost.vanillahud.render.TextBackdrop;
//? if >=1.21.8 {
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//? if >=1.21.6 {
import org.joml.Matrix3x2fStack;
//?}
//? if >=26 {
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
//?}
//? if <1.21.6 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if <1.21.4 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

@Mixin(value = PlayerTabOverlay.class, priority = 1100)
public abstract class PlayerTabOverlayMixin {
    @Final
    @Shadow
    private Minecraft minecraft;

    // from 26.4 the list is drawn in extractContents, which extractRenderState calls once it decides to show
    //~ if >=26.4 '"extractRenderState"' -> '"extractContents"' {
    @WrapOperation(
            method = "getPlayerInfos",
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;")
    )
    private Stream<PlayerInfo> vanillahud$selfAtTopAndLimit(Stream<PlayerInfo> stream, long original,
            Operation<Stream<PlayerInfo>> op) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return op.call(stream, original);
        long limit = hud.getPlayerLimit();
        if (hud.getSelfAtTop() && this.minecraft.player != null) {
            UUID self = this.minecraft.player.getUUID();
            List<PlayerInfo> list = stream.collect(Collectors.toList());
            for (int i = 0; i < list.size(); i++) {
                //? if >=1.21.9 {
                UUID id = list.get(i).getProfile().id();
                //?} else {
                /*UUID id = list.get(i).getProfile().getId();
                *///?}
                if (self.equals(id)) {
                    list.addFirst(list.remove(i));
                    break;
                }
            }
            return list.stream().limit(limit);
        }
        return op.call(stream, limit);
    }

    @ModifyExpressionValue(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundColor(I)I")
    )
    private int vanillahud$widgetColor(int original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return hud.isDrawnAsVanilla() ? original : hud.getTabWidgetArgb();
    }

    @Unique
    private int vanillahud$shapeX0, vanillahud$shapeX1, vanillahud$shapeTop, vanillahud$shapeBottom;

    @Unique
    private boolean vanillahud$shapeRoundTop, vanillahud$shapeRoundBottom;

    @Unique
    private void vanillahud$markShape(int x0, int y0, int x1, int y1, boolean header, boolean footer) {
        this.vanillahud$shapeX0 = x0;
        this.vanillahud$shapeX1 = x1;
        this.vanillahud$shapeTop = y0;
        this.vanillahud$shapeBottom = y1;
        this.vanillahud$shapeRoundTop = !header;
        this.vanillahud$shapeRoundBottom = !footer;
    }

    @Unique
    private boolean vanillahud$headerDrawn;

    @Unique
    private boolean vanillahud$footerPending(TabListHud hud) {
        return hud.getShowFooter() && (hud.getPreviewing() || ((PlayerTabOverlay) (Object) this).footer != null);
    }

    @Unique
    private static void vanillahud$fill(Operation<Void> original, GuiGraphicsExtractor graphics, TabListHud hud, int x0, int y0, int x1, int y1, int color,
            boolean roundTop, boolean roundBottom) {
        if ((color >>> 24) == 0) return;
        TextBackdrop.roundedSegment(graphics, x0, y0, x1, y1, hud.getRadius(), roundTop, roundBottom,
                (a, b, c, d) -> original.call(graphics, a, b, c, d, color));
    }

    @Expression("? / 2 + @(?) / 2")
    @ModifyExpressionValue(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private int vanillahud$keepOddPixel(int original) {
        return Huds.INSTANCE.getTabList().isDrawnAsVanilla() ? original : original + (original & 1);
    }

    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",
                    ordinal = 0)
    )
    private void vanillahud$headerBg(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(graphics, x0, y0, x1, y1, color);
            return;
        }
        int argb = hud.getHeaderBgArgb();
        this.vanillahud$headerDrawn = (argb >>> 24) != 0;
        HudTransform.tabListDrawn(graphics, hud, x0, x1);
        vanillahud$fill(original, graphics, hud, x0, y0, x1, y1, argb, true, false);
    }

    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",
                    ordinal = 1)
    )
    private void vanillahud$bodyBg(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(graphics, x0, y0, x1, y1, color);
            return;
        }
        boolean header = this.vanillahud$headerDrawn;
        this.vanillahud$headerDrawn = false;
        HudTransform.tabListDrawn(graphics, hud, x0, x1);
        boolean footer = vanillahud$footerPending(hud);
        vanillahud$markShape(x0, y0, x1, y1, header, footer);
        vanillahud$fill(original, graphics, hud, x0, y0, x1, y1, hud.getBodyBgArgb(), !header, !footer);
    }

    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",
                    ordinal = 3)
    )
    private void vanillahud$footerBg(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(graphics, x0, y0, x1, y1, color);
            return;
        }
        vanillahud$fill(original, graphics, hud, x0, y0, x1, y1, hud.getFooterBgArgb(), false, true);
    }

    //? if >=1.21.8 {
    @Inject(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At("HEAD")
    )
    private void vanillahud$foreignProbe(GuiGraphicsExtractor graphics, int width, Scoreboard scoreboard, @Nullable Objective objective, CallbackInfo ci) {
        if (ForeignTransform.probe(graphics)) {
            graphics.pose().translate(ForeignTransform.realGuiWidth(graphics) / 2 - width / 2, 0f);
        }
    }
    //?}

    @Inject(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At("HEAD")
    )
    private void vanillahud$pushTextShadow(CallbackInfo ci) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (!hud.isDrawnAsVanilla()) TextShadowHook.push(hud.getShowShadow());
    }

    @Inject(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At("RETURN")
    )
    private void vanillahud$popTextShadow(CallbackInfo ci) {
        if (!Huds.INSTANCE.getTabList().isDrawnAsVanilla()) TextShadowHook.pop();
    }

    @ModifyVariable(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At("STORE"), ordinal = 0
    )
    private boolean vanillahud$showHead(boolean original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return original && (hud.isDrawnAsVanilla() || hud.getShowHead());
    }

    @Unique
    private boolean vanillahud$showsFullPing() {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return !hud.isDrawnAsVanilla() && hud.getShowPing() && hud.getNumberPing() && hud.getPingType() == 1;
    }

    @Unique
    private int vanillahud$pingReserve() {
        return vanillahud$showsFullPing() ? this.minecraft.font.width("999") + 3 : 0;
    }

    @Unique
    private int vanillahud$measuredPing;
    @Unique
    private String vanillahud$pingText = "";
    @Unique
    private int vanillahud$pingWidth;

    @Unique
    private void vanillahud$measurePing(int ping) {
        vanillahud$measuredPing = ping;
        vanillahud$pingText = String.valueOf(ping);
        vanillahud$pingWidth = this.minecraft.font.width(vanillahud$pingText);
    }

    @Unique
    private int vanillahud$nameClipRight(int x, int slotRight, int ping) {
        if (!vanillahud$showsFullPing()) return Integer.MIN_VALUE;
        if (Huds.INSTANCE.getTabList().hidesPing(ping)) return slotRight;
        vanillahud$measurePing(ping);
        int clipRight = slotRight - vanillahud$pingWidth - 3;
        return clipRight > x ? clipRight : slotRight;
    }

    @ModifyExpressionValue(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "CONSTANT", args = "intValue=13"))
    private int vanillahud$pingReserveWidth(int original) {
        int reserve = vanillahud$pingReserve();
        return reserve > 0 ? Math.max(original, reserve) : original;
    }

    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", ordinal = 0))
    private int vanillahud$fixWidth(int a, int b, Operation<Integer> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return original.call(a, b);
        return hud.getFixWidth() ? a : original.call(a, hud.rowWidthCap(ForeignTransform.realGuiWidth(), b));
    }

    // captures each slot right edge so the name clip below knows where the ping sits
    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V",
                    ordinal = 2))
    private void vanillahud$captureSlotRight(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color,
            Operation<Void> original,
            @Share("vhTabSlotRight") LocalIntRef slotRight) {
        slotRight.set(x2);
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(graphics, x1, y1, x2, y2, color);
            return;
        }
        if ((color >>> 24) == 0) return;
        TextBackdrop.roundedClip(graphics, x1, y1, x2, y2, vanillahud$shapeX0, vanillahud$shapeTop, vanillahud$shapeX1, vanillahud$shapeBottom,
                hud.getRadius(), vanillahud$shapeRoundTop, vanillahud$shapeRoundBottom,
                (a, b, c, d) -> original.call(graphics, a, b, c, d, color));
    }

    // at clamped GUI scales names overflow their column into the numeric ping so clip them
    @WrapOperation(
            //? if <1.21.6 {
            /*method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I", ordinal = 0)
            *///?} else if <26 {
            /*method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", ordinal = 0)
            *///?} else {
            method = "extractContents",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", ordinal = 0)
            //?}
    )
    //? if <1.21.6 {
    /*private int vanillahud$clipName(GuiGraphicsExtractor graphics, Font font, Component name, int x, int y, int color,
                                   Operation<Integer> original, @Share("vhTabSlotRight") LocalIntRef slotRight, @Local PlayerInfo info) {
        int clipRight = vanillahud$nameClipRight(x, slotRight.get(), info.getLatency());
        boolean clip = clipRight > x && x + this.minecraft.font.width(name) > clipRight;
        if (clip) graphics.enableScissor(x, y - 1, clipRight, y + 9);
        int r = original.call(graphics, font, name, x, y, color);
        if (clip) graphics.disableScissor();
        return r;
    }
    *///?} else {
    private void vanillahud$clipName(GuiGraphicsExtractor graphics, Font font, Component name, int x, int y, int color,
            Operation<Void> original, @Share("vhTabSlotRight") LocalIntRef slotRight, @Local PlayerInfo info) {
        int clipRight = vanillahud$nameClipRight(x, slotRight.get(), info.getLatency());
        boolean clip = clipRight > x && x + this.minecraft.font.width(name) > clipRight;
        if (clip) graphics.enableScissor(x, y - 1, clipRight, y + 9);
        original.call(graphics, font, name, x, y, color);
        if (clip) graphics.disableScissor();
    }
    //?}

    @Inject(
            //? if <26 {
            /*method = "renderPingIcon",
            *///?} else {
            method = "extractPingIcon",
            //?}
            at = @At("HEAD"), cancellable = true
    )
    private void vanillahud$ping(GuiGraphicsExtractor graphics, int slotWidth, int xo, int yo, PlayerInfo info,
            CallbackInfo ci) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return;
        if (!hud.getShowPing()) {
            ci.cancel();
            return;
        }
        if (hud.getNumberPing()) {
            int ping = info.getLatency();
            ci.cancel();
            if (hud.hidesPing(ping)) return;
            int color = hud.pingColor(ping);
            if (vanillahud$pingText.isEmpty() || vanillahud$measuredPing != ping) vanillahud$measurePing(ping);
            String str = vanillahud$pingText;
            vanillahud$pingText = "";
            int w = vanillahud$pingWidth;
            boolean full = hud.getPingType() == 1;
            int fullX = xo + slotWidth - w - 1;
            int scaledX = 2 * (xo + slotWidth) - w - 2;
            int scaledY = 2 * yo + 4;
            //? if >=26 {
            // digits read the same in every language, so skip working out their reading order
            FormattedCharSequence text = FormattedCharSequence.forward(str, Style.EMPTY);
            if (full) {
                graphics.text(this.minecraft.font, text, fullX, yo, color);
            } else {
                Matrix3x2fStack pose = graphics.pose();
                pose.pushMatrix();
                pose.scale(0.5f, 0.5f);
                graphics.text(this.minecraft.font, text, scaledX, scaledY, color);
                pose.popMatrix();
            }
            //?} else if >=1.21.6 {
            /*if (full) {
                graphics.drawString(this.minecraft.font, str, fullX, yo, color);
            } else {
                Matrix3x2fStack pose = graphics.pose();
                pose.pushMatrix();
                pose.scale(0.5f, 0.5f);
                graphics.drawString(this.minecraft.font, str, scaledX, scaledY, color);
                pose.popMatrix();
            }
            *///?} else {
            /*if (full) {
                graphics.drawString(this.minecraft.font, str, fullX, yo, color);
            } else {
                PoseStack pose = graphics.pose();
                pose.pushMatrix();
                pose.scale(0.5f, 0.5f, 1.0f);
                graphics.drawString(this.minecraft.font, str, scaledX, scaledY, color);
                pose.popMatrix();
            }
            *///?}
        }
    }

    @WrapWithCondition(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(
                    value = "INVOKE",
                    //? if >= 26.1 {
                    target = "Lnet/minecraft/client/gui/components/PlayerFaceExtractor;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;IIIZZI)V"
                    //?} else if >= 1.21.11 {
                    /*target = "Lnet/minecraft/client/gui/components/PlayerFaceRenderer;draw(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;IIIZZI)V"
                    *///?} else {
                    /*target = "Lnet/minecraft/client/gui/components/PlayerFaceRenderer;draw(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;IIIZZ)V"
                    *///?}
            )
    )
    private boolean vanillahud$head(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size, boolean hat, boolean flip /*? if >= 1.21.4 {*/, int color /*?}*/) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return hud.isDrawnAsVanilla() || !HudCapture.head(graphics, texture, x, y, size, hud.headStyle(hat), flip, /*? if >= 1.21.4 {*/ color /*?} else {*/ /*vanillahud$shaderTint() *//*?}*/);
    }

    //~}

    //? if <1.21.4 {
    /*@Unique
    private static int vanillahud$shaderTint() {
        float[] c = RenderSystem.getShaderColor();
        return ((int) (c[3] * 255f) << 24) | ((int) (c[0] * 255f) << 16) | ((int) (c[1] * 255f) << 8) | (int) (c[2] * 255f);
    }
    *///?}
}
//?} else {
/*
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Objective;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hud.TabListHud;
import org.polyfrost.vanillahud.render.HudCapture;
import org.polyfrost.vanillahud.render.HudTransform;
import org.polyfrost.vanillahud.render.TextBackdrop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerTabOverlay.class, priority = 1100)
public abstract class PlayerTabOverlayMixin {
    @Unique
    private static void vanillahud$captureFill(Operation<Void> original, int x0, int y0, int x1, int y1, int color) {
        if (!HudCapture.fill(LegacyDrawContext.INSTANCE, x0, y0, x1, y1, color)) original.call(x0, y0, x1, y1, color);
    }

    @WrapWithCondition(method = "renderPing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;drawTexture(IIIIII)V"))
    private boolean vanillahud$pingBars(PlayerTabOverlay self, int x, int y, int u, int v, int width, int height) {
        if (!HudCapture.isActive()) return true;
        self.drawTexture(x, y, u, v, width, height);
        return false;
    }

    @WrapWithCondition(method = "renderDisplayScore", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;drawTexture(FFIIII)V"))
    private boolean vanillahud$heart(PlayerTabOverlay self, float x, float y, int u, int v, int width, int height) {
        if (!HudCapture.isActive()) return true;
        self.drawTexture(x, y, u, v, width, height);
        return false;
    }

    @Unique
    private static void vanillahud$fill(Operation<Void> original, TabListHud hud, int x0, int y0, int x1, int y1, int color,
                                        boolean roundTop, boolean roundBottom) {
        if ((color >>> 24) == 0) return;
        TextBackdrop.roundedSegment(LegacyDrawContext.INSTANCE, x0, y0, x1, y1, hud.getRadius(), roundTop, roundBottom,
                (a, b, c, d) -> vanillahud$captureFill(original, a, b, c, d, color));
    }

    @Unique
    private int vanillahud$shapeX0, vanillahud$shapeX1, vanillahud$shapeTop, vanillahud$shapeBottom;

    @Unique
    private boolean vanillahud$shapeRoundTop, vanillahud$shapeRoundBottom;

    @Unique
    private void vanillahud$markShape(int x0, int y0, int x1, int y1, boolean header, boolean footer) {
        this.vanillahud$shapeX0 = x0;
        this.vanillahud$shapeX1 = x1;
        this.vanillahud$shapeTop = y0;
        this.vanillahud$shapeBottom = y1;
        this.vanillahud$shapeRoundTop = !header;
        this.vanillahud$shapeRoundBottom = !footer;
    }

    @Unique
    private boolean vanillahud$headerDrawn;

    @Unique
    private boolean vanillahud$hasFooter;

    @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=80"))
    private int vanillahud$playerLimit(int original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return hud.isDrawnAsVanilla() ? original : hud.getPlayerLimit();
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;header:Lnet/minecraft/network/chat/Component;",
            opcode = Opcodes.GETFIELD))
    private @Nullable Component vanillahud$header(@Nullable Component original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return original;
        if (!hud.getShowHeader()) return null;
        return hud.getPreviewing() ? hud.previewHeader(original) : original;
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;footer:Lnet/minecraft/network/chat/Component;",
            opcode = Opcodes.GETFIELD))
    private @Nullable Component vanillahud$footer(@Nullable Component original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        Component footer = hud.isDrawnAsVanilla() ? original : !hud.getShowFooter() ? null : hud.getPreviewing() ? hud.previewFooter(original) : original;
        this.vanillahud$hasFooter = footer != null;
        return footer;
    }

    @Expression("? / 2 + @(?) / 2")
    @ModifyExpressionValue(method = "render", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int vanillahud$keepOddPixel(int original) {
        return Huds.INSTANCE.getTabList().isDrawnAsVanilla() ? original : original + (original & 1);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;fill(IIIII)V", ordinal = 0))
    private void vanillahud$headerBg(int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(x0, y0, x1, y1, color);
            return;
        }
        int argb = hud.getHeaderBgArgb();
        this.vanillahud$headerDrawn = (argb >>> 24) != 0;
        HudTransform.tabListDrawn(LegacyDrawContext.INSTANCE, hud, x0, x1);
        vanillahud$fill(original, hud, x0, y0, x1, y1, argb, true, false);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;fill(IIIII)V", ordinal = 1))
    private void vanillahud$bodyBg(int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(x0, y0, x1, y1, color);
            return;
        }
        boolean header = this.vanillahud$headerDrawn;
        this.vanillahud$headerDrawn = false;
        HudTransform.tabListDrawn(LegacyDrawContext.INSTANCE, hud, x0, x1);
        vanillahud$markShape(x0, y0, x1, y1, header, this.vanillahud$hasFooter);
        vanillahud$fill(original, hud, x0, y0, x1, y1, hud.getBodyBgArgb(), !header, !this.vanillahud$hasFooter);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;fill(IIIII)V", ordinal = 2))
    private void vanillahud$widget(int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(x0, y0, x1, y1, color);
            return;
        }
        int argb = hud.getTabWidgetArgb();
        if ((argb >>> 24) == 0) return;
        TextBackdrop.roundedClip(LegacyDrawContext.INSTANCE, x0, y0, x1, y1, vanillahud$shapeX0, vanillahud$shapeTop, vanillahud$shapeX1, vanillahud$shapeBottom,
                hud.getRadius(), vanillahud$shapeRoundTop, vanillahud$shapeRoundBottom,
                (a, b, c, d) -> vanillahud$captureFill(original, a, b, c, d, argb));
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;fill(IIIII)V", ordinal = 3))
    private void vanillahud$footerBg(int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) {
            original.call(x0, y0, x1, y1, color);
            return;
        }
        vanillahud$fill(original, hud, x0, y0, x1, y1, hud.getFooterBgArgb(), false, true);
    }

    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 0)
    private boolean vanillahud$showHead(boolean original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        return original && (hud.isDrawnAsVanilla() || hud.getShowHead());
    }

    @Unique
    private int vanillahud$pingReserve() {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (!hud.isDrawnAsVanilla() && hud.getShowPing() && hud.getNumberPing() && hud.getPingType() == 1) {
            return Minecraft.getInstance().font.width("999") + 3;
        }
        return 0;
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=13"))
    private int vanillahud$pingReserveWidth(int original) {
        int reserve = vanillahud$pingReserve();
        return reserve > 0 ? Math.max(original, reserve) : original;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", ordinal = 1))
    private int vanillahud$fixWidth(int a, int b, Operation<Integer> original) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return original.call(a, b);
        return hud.getFixWidth() ? a : original.call(a, hud.rowWidthCap(b + 50));
    }

    @Inject(method = "renderPing", at = @At("HEAD"), cancellable = true)
    private void vanillahud$ping(int slotWidth, int xo, int yo, PlayerInfo info, CallbackInfo ci) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        if (hud.isDrawnAsVanilla()) return;
        if (!hud.getShowPing()) {
            ci.cancel();
            return;
        }
        if (hud.getNumberPing()) {
            int ping = info.getPing();
            ci.cancel();
            if (hud.hidesPing(ping)) return;

            Font font = Minecraft.getInstance().font;
            String str = String.valueOf(ping);
            int width = font.width(str);
            int color = hud.pingColor(ping);
            if (hud.getPingType() == 1) {
                font.drawWithShadow(str, (float) (xo + slotWidth - width - 1), (float) yo, color);
            } else {
                float x = (float) (2 * (xo + slotWidth) - width - 2);
                float y = (float) (2 * yo + 4);
                this.vanillahud$smallPings.add(() -> font.drawWithShadow(str, x, y, color));
            }
        }
    }

    @Unique
    private final List<Runnable> vanillahud$smallPings = new ArrayList<>();

    @Unique
    private boolean vanillahud$headCaptured;

    @Unique
    private static boolean vanillahud$captureSkin(PlayerInfo info, int x, int y, float u, float v, int regionWidth, int regionHeight, int width, int height, float texWidth, float texHeight) {
        if (!HudCapture.isActive()) return false;
        HudCapture.bind(info.getSkinTexture());
        return HudCapture.texture(LegacyDrawContext.INSTANCE, x, y, width, height, u / texWidth, v / texHeight, (u + regionWidth) / texWidth, (v + regionHeight) / texHeight);
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiElement;drawTexture(IIFFIIIIFF)V", ordinal = 0))
    private boolean vanillahud$head(int x, int y, float u, float v, int regionWidth, int regionHeight, int width, int height, float texWidth, float texHeight, @Local PlayerInfo info, @Local @Nullable Player player) {
        TabListHud hud = Huds.INSTANCE.getTabList();
        boolean hat = player != null && player.isModelPartVisible(PlayerModelPart.HAT);
        this.vanillahud$headCaptured = !hud.isDrawnAsVanilla() &&
                HudCapture.head(LegacyDrawContext.INSTANCE, info.getSkinTexture(), x, y, width, hud.headStyle(hat), regionHeight < 0);
        return !this.vanillahud$headCaptured && !vanillahud$captureSkin(info, x, y, u, v, regionWidth, regionHeight, width, height, texWidth, texHeight);
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiElement;drawTexture(IIFFIIIIFF)V", ordinal = 1))
    private boolean vanillahud$hat(int x, int y, float u, float v, int regionWidth, int regionHeight, int width, int height, float texWidth, float texHeight, @Local PlayerInfo info) {
        return !this.vanillahud$headCaptured && !vanillahud$captureSkin(info, x, y, u, v, regionWidth, regionHeight, width, height, texWidth, texHeight);
    }

    @WrapMethod(method = "render", order = 2000)
    private void vanillahud$drawSmallPings(int width, Scoreboard scoreboard, @Nullable Objective objective, Operation<Void> original) {
        this.vanillahud$smallPings.clear();
        TabListHud hud = Huds.INSTANCE.getTabList();
        boolean pushed = !hud.isDrawnAsVanilla();
        if (pushed) TextShadowHook.push(hud.getShowShadow());
        try {
            original.call(width, scoreboard, objective);
        } finally {
            try {
                if (!this.vanillahud$smallPings.isEmpty()) {
                    LegacyDrawContext.INSTANCE.pose().pushMatrix();
                    LegacyDrawContext.INSTANCE.pose().scale(0.5F, 0.5F);
                    this.vanillahud$smallPings.forEach(Runnable::run);
                    LegacyDrawContext.INSTANCE.pose().popMatrix();
                    this.vanillahud$smallPings.clear();
                }
            } finally {
                if (pushed) TextShadowHook.pop();
            }
        }
    }
}
*///?}
