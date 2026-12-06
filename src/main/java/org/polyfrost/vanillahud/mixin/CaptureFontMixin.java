package org.polyfrost.vanillahud.mixin;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.Font;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Font.class)
public abstract class CaptureFontMixin {
    @ModifyVariable(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
    private boolean vanillahud$shadow(boolean shadow) {
        return TextShadowHook.apply(shadow);
    }

    @Inject(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), cancellable = true)
    private void vanillahud$draw(String text, float x, float y, int color, boolean shadow, CallbackInfoReturnable<Integer> cir) {
        shadow = TextShadowHook.apply(shadow);
        if (text != null && HudCapture.text(LegacyDrawContext.INSTANCE, text, (int) x, (int) y, color, shadow)) {
            int width = HudCapture.getTextWidth();
            cir.setReturnValue((int) x + (width >= 0 ? width : HudCapture.width((Font) (Object) this, text)) + (shadow ? 1 : 0));
        }
    }

    @ModifyReturnValue(method = "width(Ljava/lang/String;)I", at = @At("RETURN"))
    private int vanillahud$width(int width, String text) {
        return text == null ? width : HudCapture.fontWidth(width, text);
    }
}
*///?} else {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.21.8 {
/*import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;
*///?}

@Mixin(Font.class)
public abstract class CaptureFontMixin {
    //? if >=1.21.11 {
    @WrapOperation(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))
    //?} elif >=1.21.8 {
    /*@WrapOperation(method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))
    *///?} elif >=1.21.2 {
    /*@WrapOperation(method = "renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))
    *///?} else
    /*@WrapOperation(method = "renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;accept(Lnet/minecraft/util/FormattedCharSink;)Z"))*/
    private boolean vanillahud$drawnSequence(FormattedCharSequence text, FormattedCharSink sink, Operation<Boolean> original) {
        return HudCapture.fontDraws(text) || original.call(text, sink);
    }

    //? if >=1.21.2 <1.21.8 {
    /*@WrapOperation(method = "renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    *///?} elif <1.21.2 {
    /*@WrapOperation(method = "renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringDecomposer;iterateFormatted(Ljava/lang/String;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z"))
    *///?}
    //? if <1.21.8 {
    /*private boolean vanillahud$drawnString(String text, Style style, FormattedCharSink sink, Operation<Boolean> original) {
        return HudCapture.fontDraws(text) || original.call(text, style, sink);
    }
    *///?}

    @ModifyReturnValue(method = "width(Ljava/lang/String;)I", at = @At("RETURN"))
    private int vanillahud$width(int width, String text) {
        return HudCapture.fontWidth(width, text);
    }

    @ModifyReturnValue(method = "width(Lnet/minecraft/network/chat/FormattedText;)I", at = @At("RETURN"))
    private int vanillahud$widthText(int width, FormattedText text) {
        return HudCapture.fontWidth(width, text);
    }

    @ModifyReturnValue(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("RETURN"))
    private int vanillahud$widthSequence(int width, FormattedCharSequence text) {
        return HudCapture.fontWidth(width, text);
    }
}
//?}
