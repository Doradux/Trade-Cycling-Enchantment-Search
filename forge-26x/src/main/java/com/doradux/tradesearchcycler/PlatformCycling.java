package com.doradux.tradesearchcycler;
import de.maxhenkel.tradecycling.ForgeTradeCyclingMod;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
final class PlatformCycling {
    static void send() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null && ForgeTradeCyclingMod.CYCLE_TRADES_CHANNEL != null) {
            ForgeTradeCyclingMod.CYCLE_TRADES_CHANNEL.send(new FriendlyByteBuf(Unpooled.buffer()), connection.getConnection());
        }
    }
}
