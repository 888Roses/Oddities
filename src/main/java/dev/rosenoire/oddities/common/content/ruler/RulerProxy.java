package dev.rosenoire.oddities.common.content.ruler;

import dev.rosenoire.oddities.api.math.Vec3Segment;
import dev.rosenoire.oddities.client.content.ruler.networking.SyncRulerProxyS2C;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class RulerProxy implements AttackBlockCallback {
    public static final @NonNull RulerProxy instance = new RulerProxy();

    public static final float SYNCHRONISATION_DISTANCE_SQR = 100 * 100;

    public static @NonNull RulerPhase phase = RulerPhase.NOT_USING;
    public static @NonNull Vec3Segment segment = Vec3Segment.IDENTITY;

    public static void onUsed(@NonNull ServerLevel serverLevel, @NonNull BlockPos pos) {
        phase = switch (phase) {
            case NOT_USING: {
                segment = Vec3Segment.first(pos.getCenter());
                yield RulerPhase.FIRST_SEGMENT_SET;
            }
            case FIRST_SEGMENT_SET,
                 SECOND_SEGMENT_SET: {
                segment = segment.withSecond(pos.getCenter());
                yield RulerPhase.SECOND_SEGMENT_SET;
            }
        };

        syncWithClient(serverLevel, pos.getCenter());
    }

    public static void syncWithClient(@NonNull ServerLevel serverLevel, @NonNull Vec3 center) {
        for (var player : serverLevel.getPlayers(player -> player.distanceToSqr(center) < SYNCHRONISATION_DISTANCE_SQR)) {
            ServerPlayNetworking.send(player, new SyncRulerProxyS2C(phase, segment));
        }
    }

    @Override
    public @NonNull InteractionResult interact(
            @NonNull Player player,
            @NonNull Level level,
            @NonNull InteractionHand hand,
            @NonNull BlockPos pos,
            @NonNull Direction direction
    ) {
        if (!player.getItemInHand(hand).has(AllComponents.RULER)) {
            return InteractionResult.PASS;
        }

        if (phase != RulerPhase.NOT_USING) {
            phase = RulerPhase.NOT_USING;
            segment = Vec3Segment.IDENTITY;
            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }
}

