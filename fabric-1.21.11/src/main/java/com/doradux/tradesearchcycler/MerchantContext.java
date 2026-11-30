package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

/** A short-lived client-side record of the entity actually interacted with. Never guess by distance. */
public final class MerchantContext {
    private static Villager pending;
    private static long at;
    private MerchantContext() {}
    public static void remember(Entity entity) {
        pending = entity instanceof Villager villager ? villager : null;
        at = System.nanoTime();
    }
    static Villager consume() {
        Villager result = pending;
        pending = null;
        return result != null && !result.isRemoved() && result.level() == Minecraft.getInstance().level
            && System.nanoTime() - at < 5_000_000_000L ? result : null;
    }
}
