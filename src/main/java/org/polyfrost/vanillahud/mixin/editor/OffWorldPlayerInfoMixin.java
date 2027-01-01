package org.polyfrost.vanillahud.mixin.editor;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.scores.PlayerTeam;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public abstract class OffWorldPlayerInfoMixin {
    // the tab list asks for teams both to draw the previewed players and to measure its box
    @Inject(method = "getTeam", at = @At("HEAD"), cancellable = true, order = 1100)
    private void vanillahud$noTeam(CallbackInfoReturnable<PlayerTeam> cir) {
        if (OffWorldDemo.active()) cir.setReturnValue(null);
    }
}
