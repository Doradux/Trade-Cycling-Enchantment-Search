package com.doradux.tradesearchcycler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(TradeSearchCycler.MOD_ID)
public final class TradeSearchCycler {
    public static final String MOD_ID = "trade_search_cycler";

    public TradeSearchCycler(FMLJavaModLoadingContext context) {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            ClientConfig.register(context);
            ClientTradeSearch.register();
        }
    }
}
