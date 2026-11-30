package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public abstract class MinecraftScreenMixin {
    @ModifyVariable(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"), argsOnly = true)
    private Screen tradeSearch$replaceMerchantScreen(Screen original) {
        if (ClientConfig.enabled() && original != null && original.getClass() == MerchantScreen.class
                && Minecraft.getInstance().player != null) {
            MerchantScreen merchant = (MerchantScreen) original;
            return new SearchMerchantScreen(merchant.getMenu(), Minecraft.getInstance().player.getInventory(), merchant.getTitle());
        }
        return original;
    }
}
