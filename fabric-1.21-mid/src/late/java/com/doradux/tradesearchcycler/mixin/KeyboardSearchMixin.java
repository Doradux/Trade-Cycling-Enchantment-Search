package com.doradux.tradesearchcycler.mixin;
import com.doradux.tradesearchcycler.SearchMerchantScreen;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Consume search keystrokes before the upstream Trade Cycling key binding. */
@Mixin(value = KeyboardHandler.class, priority = 1100)
public abstract class KeyboardSearchMixin {
    @Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("HEAD"), cancellable = true)
    private void tradeSearch$consumeSearchKeys(long window, int action, KeyEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (window == mc.getWindow().handle() && action != GLFW.GLFW_RELEASE
                && mc.screen instanceof SearchMerchantScreen screen && screen.handleSearchKey(event)) {
            ci.cancel();
        }
    }
}
