package dev.rosenoire.oddities.client.index;

import dev.rosenoire.oddities.client.content.ruler.networking.SyncRulerProxyS2C;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public interface AllClientPacketReceivers {
    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncRulerProxyS2C.TYPE, new SyncRulerProxyS2C.R());
    }
}
