package org.polyfrost.vanillahud.mixin.editor;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if > 1.8.9 {
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.scores.PlayerTeam;
//?} else {
/*import net.minecraft.client.network.PlayerInfo;
import net.minecraft.scoreboard.team.Team;
*///?}
import org.polyfrost.vanillahud.compat.OffWorldDemo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerInfo.class)
public abstract class OffWorldPlayerInfoMixin {
    // the tab list asks for teams both to draw the previewed players and to measure its box
    @WrapMethod(method = "getTeam")
    //? if > 1.8.9 {
    private PlayerTeam vanillahud$noTeam(Operation<PlayerTeam> original) {
    //?} else
    //private Team vanillahud$noTeam(Operation<Team> original) {
        return OffWorldDemo.active() ? null : original.call();
    }
}
