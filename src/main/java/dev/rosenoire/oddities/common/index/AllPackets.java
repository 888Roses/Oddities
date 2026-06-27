package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.client.content.ruler.networking.SyncRulerProxyS2C;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public interface AllPackets {
    static void register() {
        PayloadTypeRegistry.clientboundPlay().register(SyncRulerProxyS2C.TYPE, SyncRulerProxyS2C.CODEC);
    }
}
