package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.world.entity.npc.VillagerTrades$EnchantBookForEmeralds")
public abstract class VanillaBookListingMixin implements TradeListingMetadata {
    @Override public boolean tradeSearch$isVanillaBook() { return true; }
}
