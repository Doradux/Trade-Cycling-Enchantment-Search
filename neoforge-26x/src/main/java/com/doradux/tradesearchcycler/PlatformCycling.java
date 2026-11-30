package com.doradux.tradesearchcycler;
import de.maxhenkel.tradecycling.net.CycleTradesPacket;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
final class PlatformCycling {
    static void send() {
        if (net.minecraft.client.Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new CycleTradesPacket());
        }
    }
}
