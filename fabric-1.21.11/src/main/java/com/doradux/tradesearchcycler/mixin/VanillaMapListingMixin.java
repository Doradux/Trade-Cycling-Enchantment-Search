package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.entity.npc.villager.VillagerTrades$TreasureMapForEmeralds")
public abstract class VanillaMapListingMixin implements TradeListingMetadata {
    @Shadow @Final private int emeraldCost;
    @Shadow @Final private String displayName;
    @Shadow @Final private int maxUses;
    @Shadow @Final private int villagerXp;

    @Override public MerchantOffer tradeSearch$previewMap() {
        ItemStack map = new ItemStack(Items.FILLED_MAP);
        map.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.translatable(displayName));
        return new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, emeraldCost),
                java.util.Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.COMPASS)), map, maxUses, villagerXp, 0.2f);
    }
}
