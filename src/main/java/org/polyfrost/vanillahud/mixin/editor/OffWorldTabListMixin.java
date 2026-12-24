package org.polyfrost.vanillahud.mixin.editor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if <26.2
//import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
//?} else {
/*import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
*///?}

/** Stands in for the connection and level that the tab list asks for, which don't exist without a world. */
@Mixin(PlayerTabOverlay.class)
public abstract class OffWorldTabListMixin {
    //? if > 1.8.9 {
    @WrapOperation(method = "getPlayerInfos", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;"))
    private ClientPacketListener vanillahud$noConnection(LocalPlayer player, Operation<ClientPacketListener> original) {
        return player == null && OffWorldDemo.active() ? null : original.call(player);
    }

    @WrapOperation(method = "getPlayerInfos", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getListedOnlinePlayers()Ljava/util/Collection;"))
    private Collection<PlayerInfo> vanillahud$noPlayers(ClientPacketListener connection, Operation<Collection<PlayerInfo>> original) {
        return connection == null && OffWorldDemo.active() ? Collections.emptyList() : original.call(connection);
    }

    //~ if >=26.4 '"extractRenderState"' -> '"extractContents"' {
    //? if >=26.2 {
    @WrapOperation(method = "extractContents", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;onlineMode()Z"))
    private boolean vanillahud$showHeads(ClientPacketListener connection, Operation<Boolean> original) {
        return connection == null && OffWorldDemo.active() || original.call(connection);
    }
    //?}

    @WrapOperation(
            //? if <26 {
            /*method = "render",
            *///?} else {
            method = "extractContents",
            //?}
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getPlayerByUUID(Ljava/util/UUID;)Lnet/minecraft/world/entity/player/Player;"))
    private Player vanillahud$noPlayer(ClientLevel level, UUID id, Operation<Player> original) {
        return level == null && OffWorldDemo.active() ? null : original.call(level, id);
    }
    //~}
    //?} else {
    /*@WrapOperation(method = "render", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/player/LocalPlayer;networkHandler:Lnet/minecraft/client/network/handler/ClientPlayNetworkHandler;"))
    private ClientPlayNetworkHandler vanillahud$noConnection(LocalPlayer player, Operation<ClientPlayNetworkHandler> original) {
        return player == null && OffWorldDemo.active() ? null : original.call(player);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/handler/ClientPlayNetworkHandler;getOnlinePlayers()Ljava/util/Collection;"))
    private Collection<PlayerInfo> vanillahud$noPlayers(ClientPlayNetworkHandler connection, Operation<Collection<PlayerInfo>> original) {
        return connection == null && OffWorldDemo.active() ? Collections.emptyList() : original.call(connection);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientWorld;getPlayer(Ljava/util/UUID;)Lnet/minecraft/world/entity/player/Player;"))
    private Player vanillahud$noPlayer(ClientWorld level, UUID id, Operation<Player> original) {
        return level == null && OffWorldDemo.active() ? null : original.call(level, id);
    }
    *///?}

    //? if <26.2 {
    /*@WrapOperation(
            //? if >=26 {
            method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
            //?} elif > 1.8.9 {
            /^method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
            ^///?} else {
            /^method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isIntegratedServerRunning()Z"))
            ^///?}
    private boolean vanillahud$showHeads(Minecraft minecraft, Operation<Boolean> original) {
        return OffWorldDemo.active() || original.call(minecraft);
    }
    *///?}
}
