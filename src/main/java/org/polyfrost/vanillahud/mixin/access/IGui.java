package org.polyfrost.vanillahud.mixin.access;

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} elif > 1.8.9 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.gui.GameGui;
*///?}
//? if > 1.8.9 {
//? if <26.4
//import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
//?} else {
/*import net.minecraft.client.render.Window;
import net.minecraft.scoreboard.ScoreboardObjective;
*///?}
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

//? if >=26.2 {
@Mixin(Hud.class)
//?} elif > 1.8.9 {
/*@Mixin(Gui.class)
*///?} else {
/*@Mixin(GameGui.class)
*///?}
public interface IGui {
    //? if > 1.8.9 {
    @Accessor("title")
    Component getTitle();

    @Accessor("subtitle")
    Component getSubtitle();

    @Accessor("titleTime")
    int getTitleTime();

    @Accessor("overlayMessageString")
    Component getOverlay();

    @Accessor("overlayMessageTime")
    int getOverlayMessageTime();

    @Accessor("toolHighlightTimer")
    int getToolHighlightTimer();

    @Accessor("lastToolHighlight")
    ItemStack getLastToolHighlight();

    @Accessor("subtitleOverlay")
    SubtitleOverlay getSubtitleOverlay();

    //~ if >=26 '"render' -> '"extract' {
    @Invoker("extractOverlayMessage")
    void invokeOverlayMessage(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/);

    @Invoker("extractTitle")
    void invokeTitle(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/);

    @Invoker("extractEffects")
    void invokeEffects(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/);

    @Invoker("extractSelectedItemName")
    void invokeSelectedItemName(GuiGraphicsExtractor graphics);
    //~}

    @Invoker("displayScoreboardSidebar")
    void invokeScoreboardSidebar(GuiGraphicsExtractor graphics, Objective objective);
    //?} else {
    /*// 1.8.9 holds these as legacy formatted strings, and has no subtitle overlay at all
    @Accessor("title")
    String getTitleText();

    @Accessor("subtitle")
    String getSubtitleText();

    @Accessor("titleTime")
    int getTitleTime();

    @Accessor("overlayMessage")
    String getOverlayText();

    @Accessor("overlayMessageCooldown")
    int getOverlayMessageCooldown();

    @Accessor("itemSelectedTimer")
    int getItemSelectedTimer();

    @Accessor("selectedItem")
    ItemStack getLastToolHighlight();

    @Invoker("renderBossBars")
    void invokeBossBars();

    @Invoker("renderScoreboardObjective")
    void invokeScoreboardSidebar(ScoreboardObjective objective, Window window);
    *///?}
}
