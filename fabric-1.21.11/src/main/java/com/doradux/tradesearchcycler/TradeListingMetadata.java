package com.doradux.tradesearchcycler;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.MerchantOffer;

/** Metadata read from the actual vanilla listing, without generating server-world offers. */
public interface TradeListingMetadata {
    default TagKey<Enchantment> tradeSearch$bookTag() { return null; }
    default int tradeSearch$bookMin() { return 0; }
    default int tradeSearch$bookMax() { return Integer.MAX_VALUE; }
    default int tradeSearch$bookXp() { return 0; }
    default MerchantOffer tradeSearch$previewMap() { return null; }
}
