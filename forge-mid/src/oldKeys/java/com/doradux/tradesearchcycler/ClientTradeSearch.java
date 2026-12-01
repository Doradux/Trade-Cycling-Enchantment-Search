package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import java.util.function.Predicate;

public final class ClientTradeSearch {
    public static void register() {
        PlayerInteractEvent.EntityInteract.BUS.addListener((Predicate<PlayerInteractEvent.EntityInteract>) event -> {
            if (event.getEntity() == Minecraft.getInstance().player) MerchantContext.remember(event.getTarget());
            return false;
        });
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener((Predicate<PlayerInteractEvent.EntityInteractSpecific>) event -> {
            if (event.getEntity() == Minecraft.getInstance().player) MerchantContext.remember(event.getTarget());
            return false;
        });
        ScreenEvent.Opening.BUS.addListener(Priority.LOWEST, ClientTradeSearch::open);
        ScreenEvent.KeyPressed.Pre.BUS.addListener(Priority.HIGHEST, (Predicate<ScreenEvent.KeyPressed.Pre>) ClientTradeSearch::key);
        ScreenEvent.CharacterTyped.Pre.BUS.addListener(Priority.HIGHEST, (Predicate<ScreenEvent.CharacterTyped.Pre>) ClientTradeSearch::character);
    }

    private static void open(ScreenEvent.Opening event) {
        if (ClientConfig.enabled() && event.getNewScreen() != null && event.getNewScreen().getClass() == MerchantScreen.class
                && Minecraft.getInstance().player != null) {
            MerchantScreen original = (MerchantScreen) event.getNewScreen();
            event.setNewScreen(new SearchMerchantScreen(original.getMenu(),
                    Minecraft.getInstance().player.getInventory(), original.getTitle()));
        }
    }

    private static boolean key(ScreenEvent.KeyPressed.Pre event) {
        return event.getScreen() instanceof SearchMerchantScreen screen && screen.handleSearchKey(event.getKeyCode(),event.getScanCode(),event.getModifiers());
    }

    private static boolean character(ScreenEvent.CharacterTyped.Pre event) {
        return event.getScreen() instanceof SearchMerchantScreen screen && screen.handleSearchCharacter(event.getCodePoint(),event.getModifiers());
    }
}
