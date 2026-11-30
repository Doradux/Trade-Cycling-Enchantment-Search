package com.doradux.tradesearchcycler;

import net.minecraft.world.item.trading.MerchantOffer;

/** Metadata from vanilla factories; no map generation or server-world side effects. */
public interface TradeListingMetadata {
    default boolean tradeSearch$isVanillaBook() { return false; }
    default MerchantOffer tradeSearch$previewMap() { return null; }
}
