package org.polyfrost.vanillahud.mixin;

import net.minecraft.world.scores.Scoreboard;
//? if > 1.8.9 {
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;
//?} else {
/*import net.minecraft.world.scores.Objective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.scoreboard.ServerScoreboard;
*///?}
import org.polyfrost.vanillahud.hud.HudInternals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Scoreboard.class)
public class ScoreboardRevisionMixin {
    //? if > 1.8.9 {
    @Inject(
            method = {
                    "onObjectiveAdded",
                    "onObjectiveChanged",
                    "onObjectiveRemoved",
                    "onScoreChanged",
                    "onScoreLockChanged",
                    "onPlayerRemoved",
                    "onPlayerScoreRemoved",
                    "onTeamAdded",
                    "onTeamChanged",
                    "onTeamRemoved",
                    "setDisplayObjective",
                    "removePlayerFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V"
            },
            at = @At("HEAD"),
            require = 12
    )
    private void vanillahud$bump(CallbackInfo ci) {
        vanillahud$bumpRevision();
    }

    @Inject(method = "addPlayerToTeam", at = @At("HEAD"))
    private void vanillahud$bumpMembership(String player, PlayerTeam team, CallbackInfoReturnable<Boolean> cir) {
        vanillahud$bumpRevision();
    }

    @Unique
    private void vanillahud$bumpRevision() {
        if (!((Object) this instanceof ServerScoreboard)) HudInternals.bumpScoreboardRevision();
    }
    //?} else {
    /*// 1.8.9 names these differently and has no score lock or per player score removal.
    // removeMemberFromTeam has a boolean returning overload, so it needs its own callback.
    @Inject(
            method = {
                    "onObjectiveCreated",
                    "onObjectiveUpdated",
                    "onObjectiveRemoved",
                    "onScoreUpdated",
                    "onScoresRemoved",
                    "onScoreRemoved",
                    "onTeamAdded",
                    "onTeamUpdated",
                    "onTeamRemoved",
                    "setDisplayObjective",
                    "removeMemberFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V"
            },
            at = @At("HEAD"),
            require = 11
    )
    private void vanillahud$bump(CallbackInfo ci) {
        vanillahud$bumpRevision();
    }

    @Inject(method = "removeMemberFromTeam(Ljava/lang/String;)Z", at = @At("HEAD"), require = 1)
    private void vanillahud$bumpTeamLeave(String player, CallbackInfoReturnable<Boolean> cir) {
        vanillahud$bumpRevision();
    }

    @Inject(method = "addMemberToTeam", at = @At("HEAD"), require = 1)
    private void vanillahud$bumpMembership(String player, String team, CallbackInfoReturnable<Boolean> cir) {
        vanillahud$bumpRevision();
    }

    @Inject(method = "getScore", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1), require = 1)
    private void vanillahud$bumpCreated(String owner, Objective objective, CallbackInfoReturnable<ScoreboardScore> cir) {
        vanillahud$bumpRevision();
    }

    @Unique
    private void vanillahud$bumpRevision() {
        if (!((Object) this instanceof ServerScoreboard)) HudInternals.bumpScoreboardRevision();
    }
    *///?}
}
