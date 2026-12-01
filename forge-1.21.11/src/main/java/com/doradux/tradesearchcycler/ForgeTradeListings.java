package com.doradux.tradesearchcycler;

import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.Optional;

final class ForgeTradeListings {
    private static final String PREFIX = "net.minecraft.world.entity.npc.villager.VillagerTrades$";
    private static Object field(Object listing,String name) throws ReflectiveOperationException {
        var f = listing.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(listing);
    }
    @SuppressWarnings("unchecked")
    static TradeListingMetadata metadata(VillagerTrades.ItemListing listing) {
        try {
            if (listing.getClass().getName().equals(PREFIX+"EnchantBookForEmeralds")) {
                var tag = (TagKey<Enchantment>)field(listing,"tradeableEnchantments");
                int min = (Integer)field(listing,"minLevel");
                int max = (Integer)field(listing,"maxLevel");
                int xp = (Integer)field(listing,"villagerXp");
                return new TradeListingMetadata() {
                    public TagKey<Enchantment> tradeSearch$bookTag(){return tag;}
                    public int tradeSearch$bookMin(){return min;}
                    public int tradeSearch$bookMax(){return max;}
                    public int tradeSearch$bookXp(){return xp;}
                };
            }
            if (listing.getClass().getName().equals(PREFIX+"TreasureMapForEmeralds")) {
                int emerald = (Integer)field(listing,"emeraldCost");
                String name = (String)field(listing,"displayName");
                int uses = (Integer)field(listing,"maxUses");
                int xp = (Integer)field(listing,"villagerXp");
                var map = new ItemStack(Items.FILLED_MAP);
                map.set(DataComponents.CUSTOM_NAME,Component.translatable(name));
                var offer = new MerchantOffer(new ItemCost(Items.EMERALD,emerald),Optional.of(new ItemCost(Items.COMPASS)),map,uses,xp,0.2f);
                return new TradeListingMetadata() {
                    public MerchantOffer tradeSearch$previewMap(){return offer;}
                };
            }
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            // Dynamic or inaccessible factories are handled by the shared catalogue fallback.
        }
        return null;
    }
}
