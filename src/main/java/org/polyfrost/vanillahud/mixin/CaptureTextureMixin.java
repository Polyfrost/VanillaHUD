package org.polyfrost.vanillahud.mixin;

//? if = 1.8.9 {
/*import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resources.Identifier;
import org.polyfrost.vanillahud.render.HudCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureManager.class)
public abstract class CaptureTextureMixin {
    @Inject(method = "bind", at = @At("HEAD"))
    private void vanillahud$bind(Identifier id, CallbackInfo ci) {
        HudCapture.bind(id);
    }

    @Inject(method = "reload", at = @At("TAIL"))
    private void vanillahud$reload(ResourceManager manager, CallbackInfo ci) {
        HudCapture.resourcesReloaded();
    }
}
*///?}
