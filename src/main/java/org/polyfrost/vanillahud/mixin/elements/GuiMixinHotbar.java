package org.polyfrost.vanillahud.mixin.elements;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if > 1.8.9
import net.minecraft.client.DeltaTracker;
//? if > 1.8.9
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.polyfrost.lint.annotations.AllowInjector;
import org.polyfrost.vanillahud.hud.HotbarHud;
import org.polyfrost.vanillahud.hud.Huds;
import org.polyfrost.vanillahud.hook.TextShadowHook;
import org.polyfrost.vanillahud.render.HudTransform;
//? if > 1.8.9
import org.jspecify.annotations.Nullable;
import org.polyfrost.vanillahud.util.DemoData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} elif >=1.21.6 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?}

import net.minecraft.resources.Identifier;

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Window;
import org.polyfrost.vanillahud.compat.LegacyDrawContext;
*///?}

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}

//? if >=26.2 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
public abstract class GuiMixinHotbar {
    //? if > 1.8.9 {
    @AllowInjector.OriginalCall(reason = "REDACTION draws its black bar at HEAD, which has to hide with the hotbar")
    @WrapMethod(
            //? if < 26 {
            /*method = "renderItemHotbar"
            *///?} else {
            method = "extractItemHotbar"
            //?}
    )
    private void vanillahud$hotbar(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/, Operation<Void> original) {
        HotbarHud hud = Huds.INSTANCE.getHotbar();
        if (hud.isDrawnAsVanilla()) {
            original.call(graphics/*? if <26.4 {*//*, deltaTracker *//*?}*/);
            return;
        }
        if (!hud.shouldDraw()) return;

        HudTransform.begin(graphics, hud);
        //? if >=26.4 {
        vanillahud$setup(graphics.deltaTracker(), hud);
        //?} else
        //vanillahud$setup(deltaTracker, hud);
        original.call(graphics/*? if <26.4 {*//*, deltaTracker *//*?}*/);
        vanillahud$active = false;
        HudTransform.end(graphics);
    }

    @Shadow
    protected abstract @Nullable Player getCameraPlayer();

    @Unique
    private static final Identifier VANILLAHUD$SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");

    // half an item icon so the counter rotation can pivot on the icon centre
    @Unique
    private static final float VANILLAHUD$ITEM_HALF = 8f;

    @Unique
    private boolean vanillahud$active;
    @Unique
    private float vanillahud$animSlot;
    @Unique
    private boolean vanillahud$animInit;

    @Unique
    private void vanillahud$setup(DeltaTracker deltaTracker, HotbarHud hud) {
        Player player = getCameraPlayer();
        int selected;
        if (player == null || hud.showsDemo()) {
            selected = 0;
        } else {
            //? if >=1.21.5 {
            selected = player.getInventory().getSelectedSlot();
            //?} else {
            /*selected = player.getInventory().selected;
            *///?}
        }
        if (!vanillahud$animInit) {
            vanillahud$animSlot = (float) selected;
            vanillahud$animInit = true;
        }
        if (!hud.getAnimation()) {
            vanillahud$animSlot = (float) selected;
        } else {
            float t = Math.min(1f, deltaTracker.getRealtimeDeltaTicks() * hud.getAnimationSpeed());
            vanillahud$animSlot += ((float) selected - vanillahud$animSlot) * t;
        }

        vanillahud$active = hud.getAnimation() || hud.showsDemo();
    }

    @WrapOperation(
            //? if < 26 {
            /*method = "renderItemHotbar",
            *///?} else {
            method = "extractItemHotbar",
            //?}
            //? if >=26.4 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V")
            //?} elif >=1.21.6 {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V")
            *///?} else {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/Identifier;IIII)V")
            *///?}
    )
    private void vanillahud$blit(GuiGraphicsExtractor graphics,
            //? if >=26.4 {
            GuiPipeline pipeline,
            //?} elif >=1.21.6 {
            /*RenderPipeline pipeline,
            *///?}
            Identifier sprite,
            int x, int y, int width, int height, Operation<Void> original) {
        if (vanillahud$active && VANILLAHUD$SELECTION.equals(sprite)) {
            x = graphics.guiWidth() / 2 - 92 + Math.round(vanillahud$animSlot * 20f);
        }
        original.call(graphics,
                //? if >=1.21.2 {
                pipeline,
                //?}
                sprite, x, y, width, height);
    }

    // items and their overlays are counter rotated so only the slot frames follow the element rotation
    @WrapOperation(
            //? if < 26 {
            /*method = "renderItemHotbar",
            *///?} else {
            method = "extractItemHotbar",
            //?}
            //? if >=26.4 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V")
            //?} elif >=26.2 {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V")
            *///?} else if >=26 {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V")
            *///?} else {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V")
            *///?}
    )
    private void vanillahud$slot(
            //? if >=26.2 {
            Hud self,
            //?} else {
            /*Gui self,
            *///?}
            GuiGraphicsExtractor graphics, int x, int y/*? if <26.4 {*//*, DeltaTracker deltaTracker *//*?}*/,
            Player player, ItemStack stack, int seed, Operation<Void> original) {
        HotbarHud hud = Huds.INSTANCE.getHotbar();
        if (hud.isDrawnAsVanilla()) {
            original.call(self, graphics, x, y/*? if <26.4 {*//*, deltaTracker *//*?}*/, player, stack, seed);
            return;
        }
        HudTransform.beginUpright(graphics, hud,
                (float) x + VANILLAHUD$ITEM_HALF, (float) y + VANILLAHUD$ITEM_HALF);
        TextShadowHook.push(hud.getShowShadow());
        try {
            original.call(self, graphics, x, y/*? if <26.4 {*//*, deltaTracker *//*?}*/, player, hud.showsDemo() ? DemoData.demoHotbarItem(seed - 1) : stack, seed);
        } finally {
            TextShadowHook.pop();
        }
        HudTransform.endUpright(graphics, hud);
    }
    //?} else {
    /*@Unique private boolean vanillahud$active;
    @Unique private float vanillahud$animSlot;
    @Unique private boolean vanillahud$animInit;
    @Unique private long vanillahud$animNanos;

    // half an item icon so the counter rotation can pivot on the icon centre
    @Unique private static final float VANILLAHUD$ITEM_HALF = 8f;

    @AllowInjector.OriginalCall(reason = "REDACTION draws its black bar at HEAD, which has to hide with the hotbar")
    @WrapMethod(method = "renderHotbar")
    private void vanillahud$hotbar(Window window, float tickDelta, Operation<Void> original) {
        HotbarHud hud = Huds.INSTANCE.getHotbar();
        if (hud.isDrawnAsVanilla()) {
            original.call(window, tickDelta);
            return;
        }
        if (!hud.shouldDraw()) return;

        HudTransform.begin(LegacyDrawContext.INSTANCE, hud);
        vanillahud$setup(hud);
        original.call(window, tickDelta);
        vanillahud$active = false;
        HudTransform.end(LegacyDrawContext.INSTANCE);
    }

    // 1.8.9 has no delta tracker to ask, so the slide is paced off wall clock time converted
    // into ticks to match the easing the newer versions use.
    @Unique
    private void vanillahud$setup(HotbarHud hud) {
        Player player = Minecraft.getInstance().player;
        int selected = player == null || hud.showsDemo() ? 0 : player.inventory.selectedSlot;

        long now = System.nanoTime();
        float elapsedTicks = vanillahud$animNanos == 0L ? 0f : (now - vanillahud$animNanos) / 50_000_000f;
        vanillahud$animNanos = now;

        if (!vanillahud$animInit) {
            vanillahud$animSlot = (float) selected;
            vanillahud$animInit = true;
        }
        if (!hud.getAnimation()) {
            vanillahud$animSlot = (float) selected;
        } else {
            float t = Math.min(1f, elapsedTicks * 0.6f);
            vanillahud$animSlot += ((float) selected - vanillahud$animSlot) * t;
        }

        vanillahud$active = hud.getAnimation() || hud.showsDemo();
    }

    // the second blit in renderHotbar is the selected slot frame
    @WrapOperation(
            method = "renderHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;drawTexture(IIIIII)V", ordinal = 1)
    )
    private void vanillahud$selection(Gui self, int x, int y, int u, int v, int width, int height,
                                      Operation<Void> original) {
        if (vanillahud$active) {
            x = LegacyDrawContext.INSTANCE.guiWidth() / 2 - 92 + Math.round(vanillahud$animSlot * 20f);
        }
        original.call(self, x, y, u, v, width, height);
    }

    // items and their overlays are counter rotated so only the slot frames follow the rotation
    @WrapOperation(
            method = "renderHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderItemSlot(IIIFLnet/minecraft/world/entity/player/Player;)V")
    )
    private void vanillahud$slot(Gui self, int slot, int x, int y, float tickDelta, Player player,
                                 Operation<Void> original) {
        HotbarHud hud = Huds.INSTANCE.getHotbar();
        if (hud.isDrawnAsVanilla()) {
            original.call(self, slot, x, y, tickDelta, player);
            return;
        }
        HudTransform.beginUpright(LegacyDrawContext.INSTANCE, hud,
                (float) x + VANILLAHUD$ITEM_HALF, (float) y + VANILLAHUD$ITEM_HALF);
        TextShadowHook.push(hud.getShowShadow());
        try {
            original.call(self, slot, x, y, tickDelta, player);
        } finally {
            TextShadowHook.pop();
        }
        HudTransform.endUpright(LegacyDrawContext.INSTANCE, hud);
    }
    *///?}
}
