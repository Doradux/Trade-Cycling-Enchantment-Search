package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.TradeListingMetadata;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.entity.npc.VillagerTrades$TreasureMapForEmeralds")
public abstract class VanillaMapListingMixin implements TradeListingMetadata {
    @Shadow @Final private int emeraldCost;
    @Shadow @Final private net.minecraft.world.level.levelgen.feature.StructureFeature<?> destination;
    @Shadow @Final private int maxUses;
    @Shadow @Final private int villagerXp;

    @Override public MerchantOffer tradeSearch$previewMap() {
        ItemStack map = new ItemStack(Items.FILLED_MAP);
        map.setHoverName(new net.minecraft.network.chat.TranslatableComponent("filled_map." + destination.getFeatureName().toLowerCase(java.util.Locale.ROOT)));
        return new MerchantOffer(new ItemStack(Items.EMERALD, emeraldCost),
                new ItemStack(Items.COMPASS), map, maxUses, villagerXp, 0.2f);
    }
}
