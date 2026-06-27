package dev.rosenoire.oddities.common.content.ruler;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class RulerComponent {
    public static final @NonNull Codec<RulerComponent> CODEC = MapCodec.unitCodec(new RulerComponent());

    public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel) {
            var pos = context.getClickedPos();
            RulerProxy.onUsed(serverLevel, pos);
        }

        return InteractionResult.SUCCESS;
    }

    public void tick(@NonNull Entity entity) {
        if (entity instanceof Player player) {
            switch (RulerProxy.phase) {
                case FIRST_SEGMENT_SET: {
                    var blockPos = BlockPos.containing(RulerProxy.segment.first());
                    player.sendOverlayMessage(Component.literal(incompleteDistanceText(blockPos)));
                    break;
                }
                case SECOND_SEGMENT_SET: {
                    var first = BlockPos.containing(RulerProxy.segment.first());
                    var second = BlockPos.containing(RulerProxy.segment.second());

                    player.sendOverlayMessage(Component.literal(distanceText(first, second)));
                    break;
                }
            }
        }
    }

    private static @NonNull String incompleteDistanceText(BlockPos blockPos) {
        return "§7" + blockPos(blockPos) + " §8-> ...";
    }

    private static @NonNull String distanceText(BlockPos first, BlockPos second) {
        var decimalDistance = new Vec3(first).distanceTo(new Vec3(second)) + 1;
        var distance = Math.ceil(decimalDistance * 2d) / 2d;
        var prettyDistance = Math.round(distance) == distance
                ? String.valueOf((int) distance)
                : String.valueOf(distance);

        return "§7" + blockPos(first) + " §8-> §7" + blockPos(second) + " §8= §f" + prettyDistance + "m";
    }

    private static @NonNull String blockPos(@NonNull BlockPos blockPos) {
        return blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ();
    }
}
