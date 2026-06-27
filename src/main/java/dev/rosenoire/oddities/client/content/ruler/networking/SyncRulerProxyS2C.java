package dev.rosenoire.oddities.client.content.ruler.networking;

import dev.rosenoire.oddities.api.math.Vec3Segment;
import dev.rosenoire.oddities.common.Oddities;
import dev.rosenoire.oddities.common.content.ruler.RulerPhase;
import dev.rosenoire.oddities.common.content.ruler.RulerProxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record SyncRulerProxyS2C(@NonNull RulerPhase phase, @NonNull Vec3Segment segment) implements CustomPacketPayload {
    public static final @NonNull Identifier IDENTIFIER = Oddities.id("sync_ruler_proxy_s2c");
    public static final @NonNull Type<SyncRulerProxyS2C> TYPE = new Type<>(IDENTIFIER);

    public static final @NonNull StreamCodec<RegistryFriendlyByteBuf, SyncRulerProxyS2C> CODEC = StreamCodec.composite(
            RulerPhase.NETWORK_CODEC, SyncRulerProxyS2C::phase,
            Vec3Segment.NETWORK_CODEC, SyncRulerProxyS2C::segment,
            SyncRulerProxyS2C::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Environment(EnvType.CLIENT)
    public record R() implements ClientPlayNetworking.PlayPayloadHandler<SyncRulerProxyS2C> {
        @Override
        public void receive(@NonNull SyncRulerProxyS2C payload, ClientPlayNetworking.@NonNull Context context) {
            RulerProxy.phase = payload.phase();
            RulerProxy.segment = payload.segment();
        }
    }
}
