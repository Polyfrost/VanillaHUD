package org.polyfrost.vanillahud.mixin.editor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if > 1.8.9 {
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;
import java.util.List;
//?} else {
/*import net.minecraft.client.multiplayer.MultiPlayerGameMode;
*///?}

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

/** Stands in for the player and game mode that the previewed elements ask for, which don't exist without a world. */
//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public abstract class OffWorldGuiMixin {
    //? if > 1.8.9 {
    //~ if >=26 'renderEffects' -> 'extractEffects'
    @WrapOperation(method = "extractEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
    private Collection<MobEffectInstance> vanillahud$inline$noEffects(@Nullable LocalPlayer player, Operation<Collection<MobEffectInstance>> original) {
        return player == null && OffWorldDemo.active() ? List.of() : original.call(player);
    }

    //~ if >=26 'renderSelectedItemName' -> 'extractSelectedItemName'
    @WrapOperation(method = "extractSelectedItemName", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"))
    private boolean vanillahud$inline$survival(@Nullable MultiPlayerGameMode gameMode, Operation<Boolean> original) {
        return (gameMode == null && OffWorldDemo.active()) || original.call(gameMode);
    }
    //?} else {
    /*@WrapOperation(method = "renderSelectedItemName", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"))
    private boolean vanillahud$inline$survival(@Nullable MultiPlayerGameMode gameMode, Operation<Boolean> original) {
        return (gameMode == null && OffWorldDemo.active()) || original.call(gameMode);
    }
    *///?}
}
