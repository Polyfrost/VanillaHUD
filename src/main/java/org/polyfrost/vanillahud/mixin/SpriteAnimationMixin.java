package org.polyfrost.vanillahud.mixin;

//? if > 1.8.9 {
import net.minecraft.client.renderer.texture.SpriteContents;
import org.polyfrost.vanillahud.render.AnimatedSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class SpriteAnimationMixin implements AnimatedSprite {
    @Unique
    private Object vanillahud$animation;

    @Unique
    private Object vanillahud$animationState;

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
    public Object vanillahud$animation() {
        return this.vanillahud$animation;
    }

    @Override
    public Object vanillahud$animationState() {
        return this.vanillahud$animationState;
    }
}
//?} else {
/*import net.minecraft.client.gui.GameGui;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GameGui.class)
public abstract class SpriteAnimationMixin {
}
*///?}
