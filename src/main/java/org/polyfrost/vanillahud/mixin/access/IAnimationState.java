package org.polyfrost.vanillahud.mixin.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.GameGui;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if > 1.8.9 {
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

//? if >= 1.21.11 {
@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimationState")
//?} else if > 1.8.9 {
/*@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$Ticker")
*///?} else {
/*@Mixin(GameGui.class)
*///?}
public interface IAnimationState {
    //? if > 1.8.9 {
    @Accessor("frame")
    int vanillahud$frame();

    @Accessor("subFrame")
    int vanillahud$subFrame();
    //?}
}
