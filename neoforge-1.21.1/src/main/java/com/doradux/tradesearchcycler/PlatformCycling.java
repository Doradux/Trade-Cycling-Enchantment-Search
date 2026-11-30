package com.doradux.tradesearchcycler;
import de.maxhenkel.tradecycling.net.CycleTradesPacket;
import net.neoforged.neoforge.network.PacketDistributor;
final class PlatformCycling {
    static void send() { PacketDistributor.sendToServer(new CycleTradesPacket()); }
}
