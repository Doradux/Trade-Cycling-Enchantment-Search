package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class PlatformScreen {
    public static Screen current(Minecraft mc) { return mc.screen; }
    static void open(Minecraft mc, Screen screen) { mc.setScreen(screen); }
}
