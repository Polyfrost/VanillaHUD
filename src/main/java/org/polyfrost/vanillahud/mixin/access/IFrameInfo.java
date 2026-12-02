package org.polyfrost.vanillahud.mixin.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.GameGui;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if > 1.8.9 {
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

//? if > 1.8.9 {
@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$FrameInfo")
//?} else {
/*@Mixin(GameGui.class)
*///?}
public interface IFrameInfo {
    //? if > 1.8.9 {
    @Accessor("index")
    int vanillahud$index();

    @Accessor("time")
    int vanillahud$time();
    //?}
}
