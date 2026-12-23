package org.polyfrost.vanillahud.mixin.compat.soundfix;

//? if = 1.8.9 {
/*import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(targets = "io.github.moehreag.soundfix.subtitles.SubtitlesHud", remap = false)
public interface ISubtitlesHud {
    @Accessor("audibleSubtitles")
    List<?> getAudibleSubtitles();

    @Accessor("subtitles")
    List<Object> getSubtitles();

    @Accessor("showSubtitles")
    boolean getShowSubtitles();
}
*///?}
