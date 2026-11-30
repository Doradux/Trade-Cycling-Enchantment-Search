package com.doradux.tradesearchcycler;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/** Metadata read directly from the vanilla factory, without server-world map generation. */
final class ForgeTradeListings {
    static boolean isVanillaBook(VillagerTrades.ItemListing listing) {
        return listing.getClass() == VillagerTrades.EnchantBookForEmeralds.class;
    }

    static MerchantOffer previewMap(VillagerTrades.ItemListing listing) {
        if (!(listing instanceof VillagerTrades.TreasureMapForEmeralds map)) return null;
        ItemStack result = new ItemStack(Items.FILLED_MAP);
        result.setHoverName(Component.translatable(map.displayName));
        return new MerchantOffer(new ItemStack(Items.EMERALD, map.emeraldCost),
                new ItemStack(Items.COMPASS), result, map.maxUses, map.villagerXp, 0.2f);
    }
}
