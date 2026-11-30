package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class PlatformScreen {
    public static Screen current(Minecraft mc) { return mc.gui.screen(); }
    static void open(Minecraft mc, Screen screen) { mc.gui.setScreen(screen); }
}
