package com.doradux.tradesearchcycler;

import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import java.lang.reflect.Field;
import java.util.Optional;

final class ForgeTradeListings {
    private static final String PREFIX = "net.minecraft.world.entity.npc.VillagerTrades$";
    static boolean isVanillaBook(VillagerTrades.ItemListing listing) {
        return listing.getClass().getName().equals(PREFIX + "EnchantBookForEmeralds");
    }
    private static Object field(Object listing,String mojang,String srg) throws ReflectiveOperationException {
        Field f;
        try { f = listing.getClass().getDeclaredField(mojang); }
        catch (NoSuchFieldException ignored) { f = listing.getClass().getDeclaredField(srg); }
        f.setAccessible(true);
        return f.get(listing);
    }
    static MerchantOffer previewMap(VillagerTrades.ItemListing listing) {
        if (!listing.getClass().getName().equals(PREFIX + "TreasureMapForEmeralds")) return null;
        try {
            int emerald = (Integer)field(listing,"emeraldCost","f_35805_");
            String name = (String)field(listing,"displayName","f_207765_");
            int uses = (Integer)field(listing,"maxUses","f_35808_");
            int xp = (Integer)field(listing,"villagerXp","f_35809_");
            ItemStack result = new ItemStack(Items.FILLED_MAP);
            result.set(DataComponents.CUSTOM_NAME, Component.translatable(name));
            return new MerchantOffer(new ItemCost(Items.EMERALD, emerald),
                    Optional.of(new ItemCost(Items.COMPASS)), result, uses, xp, 0.2f);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return null;
        }
    }
}
