package com.doradux.tradesearchcycler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.server.packs.PackResources;
final class PlatformTradeData {
 static HolderSet<VillagerTrade> trades(TradeSet set) { return set.trades(); }
 static PackResources vanillaResources() { return Minecraft.getInstance().getVanillaPackResources().fullResources(); }
}
