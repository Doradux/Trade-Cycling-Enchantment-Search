package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.entity.npc.villager.VillagerTrades$EnchantBookForEmeralds")
public abstract class VanillaBookListingMixin implements TradeListingMetadata {
    @Shadow @Final private TagKey<Enchantment> tradeableEnchantments;
    @Shadow @Final private int minLevel;
    @Shadow @Final private int maxLevel;
    @Shadow @Final private int villagerXp;
    @Override public TagKey<Enchantment> tradeSearch$bookTag() { return tradeableEnchantments; }
    @Override public int tradeSearch$bookMin() { return minLevel; }
    @Override public int tradeSearch$bookMax() { return maxLevel; }
    @Override public int tradeSearch$bookXp() { return villagerXp; }
}
