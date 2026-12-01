package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public final class ClientTradeSearch {
    public static void register() {
        NeoForge.EVENT_BUS.register(new ClientTradeSearch());
    }

    @SubscribeEvent
    public void interact(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getEntity() == Minecraft.getInstance().player) MerchantContext.remember(event.getTarget());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void open(ScreenEvent.Opening event) {
        // Reuse the server's menu and container ID. Respect another mod's custom screen.
        if (ClientConfig.enabled() && event.getNewScreen() != null && event.getNewScreen().getClass() == MerchantScreen.class
                && Minecraft.getInstance().player != null) {
            MerchantScreen original = (MerchantScreen) event.getNewScreen();
            event.setNewScreen(new SearchMerchantScreen(original.getMenu(),
                    Minecraft.getInstance().player.getInventory(), original.getTitle()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void key(ScreenEvent.KeyPressed.Pre event) {
        if (event.getScreen() instanceof SearchMerchantScreen screen
                && screen.handleSearchKey(event.getKeyEvent())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void character(ScreenEvent.CharacterTyped.Pre event) {
        if (event.getScreen() instanceof SearchMerchantScreen screen
                && screen.handleSearchCharacter(event.getCharacterEvent())) {
            event.setCanceled(true);
        }
    }
}
