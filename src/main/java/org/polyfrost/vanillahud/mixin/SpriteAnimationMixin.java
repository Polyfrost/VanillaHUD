package org.polyfrost.vanillahud.mixin;

//? if > 1.8.9 {
import net.minecraft.client.renderer.texture.SpriteContents;
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.render.AnimatedSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class SpriteAnimationMixin implements AnimatedSprite {
    @Unique
    private @Nullable Object vanillahud$animation;

    @Unique
    private @Nullable Object vanillahud$animationState;

    @Inject(method = "createAnimatedTexture", at = @At("RETURN"))
    private void vanillahud$keepAnimation(CallbackInfoReturnable<?> cir) {
        this.vanillahud$animation = cir.getReturnValue();
    }

    //? if >= 1.21.11 {
    @Inject(method = "createAnimationState", at = @At("RETURN"))
    //?} else
    //@Inject(method = "createTicker", at = @At("RETURN"))
    private void vanillahud$keepAnimationState(CallbackInfoReturnable<?> cir) {
        this.vanillahud$animationState = cir.getReturnValue();
    }

    @Override
    public @Nullable Object vanillahud$animation() {
        return this.vanillahud$animation;
    }

    @Override
    public @Nullable Object vanillahud$animationState() {
        return this.vanillahud$animationState;
    }
}
//?}
