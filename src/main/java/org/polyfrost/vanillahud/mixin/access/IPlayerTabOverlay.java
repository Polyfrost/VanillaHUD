package org.polyfrost.vanillahud.mixin.access;

//? if > 1.8.9 {
import java.util.List;
//? if >=26.4
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
//? if >=26.4 {
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
//?}
import org.spongepowered.asm.mixin.gen.Invoker;
//?} else {
/*import com.google.common.collect.Ordering;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.text.Text;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerTabOverlay.class)
public interface IPlayerTabOverlay {
    //? if > 1.8.9 {
    @Accessor("header")
    Component getHeader();

    @Accessor("footer")
    Component getFooter();

    @Invoker("getPlayerInfos")
    List<PlayerInfo> invokeGetPlayerInfos();

    @Invoker("getNameForDisplay")
    Component invokeGetNameForDisplay(PlayerInfo info);

    //? if >=26.4 {
    @Invoker("extractContents")
    void invokeExtractContents(GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective objective);
    //?}
    //?} else {
    /*@Accessor("header")
    Text getHeader();

    @Accessor("footer")
    Text getFooter();

    @Accessor("PLAYER_ORDERING")
    static Ordering<PlayerInfo> getPlayerOrdering() {
        throw new AssertionError();
    }
    *///?}
}
