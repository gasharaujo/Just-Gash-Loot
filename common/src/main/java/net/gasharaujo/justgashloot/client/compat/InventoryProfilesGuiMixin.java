package net.gasharaujo.justgashloot.client.compat;

import net.gasharaujo.justgashloot.client.ClientScreens;

import net.gasharaujo.justgashloot.client.FilterScreen;
import net.gasharaujo.justgashloot.client.LootScreen;
import net.gasharaujo.justgashloot.client.TabletScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Optional IPN hooks: ignore annotations alone leave settings and hotbar overlays active. */
@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.gui.inject.ContainerScreenEventHandler", remap = false)
public abstract class InventoryProfilesGuiMixin {
    @Inject(method = {"onScreenInit", "preRender", "onBackgroundRender", "onForegroundRender", "postRender"},
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void justgashloot$preserveGui(CallbackInfo callback) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        var screen = ClientScreens.current(minecraft);
        if (screen instanceof LootScreen || screen instanceof FilterScreen || screen instanceof TabletScreen) callback.cancel();
    }
}
