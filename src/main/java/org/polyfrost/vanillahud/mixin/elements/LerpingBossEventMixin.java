package org.polyfrost.vanillahud.mixin.elements;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.polyfrost.vanillahud.hud.BossBarHud;
import org.polyfrost.vanillahud.hud.Huds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LerpingBossEvent.class)
public class LerpingBossEventMixin {
    @Shadow
    protected float targetPercent;

    @WrapMethod(method = "getProgress")
    private float vanillahud$inline$instant(Operation<Float> original) {
        BossBarHud hud = Huds.INSTANCE.getBossBar();
        if (!hud.isDrawnAsVanilla() && !hud.getSmoothHealth()) return targetPercent;
        return original.call();
    }

    @ModifyExpressionValue(method = "getProgress", at = @At(value = "CONSTANT", args = "floatValue=100.0f"))
    private float vanillahud$lerpSpeed(float original) {
        BossBarHud hud = Huds.INSTANCE.getBossBar();
        return hud.isDrawnAsVanilla() ? original : hud.getLerpSpeed();
    }
}
//?}
