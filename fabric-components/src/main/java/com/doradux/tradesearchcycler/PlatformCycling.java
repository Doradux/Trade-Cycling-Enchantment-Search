package com.doradux.tradesearchcycler;
import de.maxhenkel.tradecycling.FabricTradeCyclingClientMod;
final class PlatformCycling {
    static void send() { FabricTradeCyclingClientMod.instance().sendCycleTradesPacket(); }
}
