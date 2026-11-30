package com.doradux.tradesearchcycler;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = TradeSearchCycler.MOD_ID, dist = Dist.CLIENT)
public final class TradeSearchCycler {
    public static final String MOD_ID = "trade_search_cycler";

    public TradeSearchCycler(ModContainer container) {
        ClientConfig.register(container);
        ClientTradeSearch.register();
    }
}
