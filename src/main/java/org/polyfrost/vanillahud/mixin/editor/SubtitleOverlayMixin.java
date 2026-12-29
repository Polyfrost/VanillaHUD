package org.polyfrost.vanillahud.mixin.editor;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.audio.ListenerTransform;
import net.minecraft.client.Minecraft;
//? if > 1.8.9
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SubtitleOverlay;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.util.DemoData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.ArrayList;
import java.util.List;

@Mixin(SubtitleOverlay.class)
public abstract class SubtitleOverlayMixin {
    @Unique
    private static boolean vanillahud$editing() {
        return Huds.INSTANCE.getClosedCaptions().getPreviewing();
    }

    @Unique
    private boolean vanillahud$forcedSubtitles;

    @WrapMethod(
            //? if <26 {
            /*method = "render"
            *///?} else {
            method = "extractRenderState"
            //?}
    )
    private void vanillahud$forceSubtitles(GuiGraphicsExtractor graphics, Operation<Void> original) {
        SubtitleOverlay self = (SubtitleOverlay) (Object) this;
        ListenerTransform transform = Minecraft.getInstance().getSoundManager().getListenerTransform();
        if (!vanillahud$editing() || transform == null) {
            if (vanillahud$forcedSubtitles) {
                self.audibleSubtitles.clear();
                vanillahud$forcedSubtitles = false;
            }
            original.call(graphics);
            return;
        }

        vanillahud$forcedSubtitles = true;
        List<SubtitleOverlay.Subtitle> subtitles = self.subtitles;
        List<SubtitleOverlay.Subtitle> real = new ArrayList<>(subtitles);
        subtitles.clear();
        for (DemoData.DemoSubtitle demo : DemoData.demoSubtitles(transform.position(), transform.forward(), transform.right())) {
            self.onPlaySound(demo.getSound(), demo.getEvent(), demo.getRange()/*? if >=26.4 {*/, true/*?}*/);
        }
        original.call(graphics);
        subtitles.clear();
        subtitles.addAll(real);
    }

    @ModifyExpressionValue(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractRenderState",
            //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"),
            slice = @Slice(to = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundManager;getListenerTransform()Lcom/mojang/blaze3d/audio/ListenerTransform;"))
    )
    private Object vanillahud$forceSubtitleOption(Object original) {
        return vanillahud$editing() ? true : original;
    }
}
//?}
