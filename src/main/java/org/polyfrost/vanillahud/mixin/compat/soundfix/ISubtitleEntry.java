package org.polyfrost.vanillahud.mixin.compat.soundfix;

//? if = 1.8.9 {
/*import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "io.github.moehreag.soundfix.subtitles.SubtitlesHud$Subtitle", remap = false)
public interface ISubtitleEntry {
    @Accessor("text")
    String vanillahud$getSubtitleText();

    @Invoker("isStillActive")
    boolean vanillahud$isStillActive();

    @Invoker("isAudibleFrom")
    boolean vanillahud$isAudibleFrom(Vec3 position);
}
*///?}
