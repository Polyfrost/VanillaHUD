package org.polyfrost.vanillahud.mixin.access;

//? if > 1.8.9 {
import java.util.List;
//?} else {
/*import net.minecraft.client.gui.GameGui;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if > 1.8.9 {
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

//? if > 1.8.9 {
@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimatedTexture")
//?} else {
/*@Mixin(GameGui.class)
*///?}
public interface IAnimatedTexture {
    //? if > 1.8.9 {
    @Accessor("frames")
    List<?> vanillahud$frames();

    @Accessor("frameRowSize")
    int vanillahud$frameRowSize();

    @Accessor("interpolateFrames")
    boolean vanillahud$interpolateFrames();
    //?}
}
