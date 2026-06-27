package dev.rosenoire.oddities.common.content.ruler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class RulerItem extends Item {
    public RulerItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(@NonNull ItemStack itemStack) {
        return RulerTooltipData.of(itemStack);
    }

    @Override
    public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel) {
            var pos = context.getClickedPos();
            RulerProxy.onUsed(serverLevel, pos);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(
            @NonNull ItemStack itemStack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot slot
    ) {
        if (owner instanceof Player player) {
            switch (RulerProxy.phase) {
                case FIRST_SEGMENT_SET: {
                    var blockPos = BlockPos.containing(RulerProxy.segment.first());
                    player.sendOverlayMessage(Component.literal("§7" + prettifyBlockPos(blockPos) + " §8-> ..."));
                    break;
                }
                case SECOND_SEGMENT_SET: {
                    var first = BlockPos.containing(RulerProxy.segment.first());
                    var second = BlockPos.containing(RulerProxy.segment.second());

                    var decimalDistance = new Vec3(first).distanceTo(new Vec3(second)) + 1;
                    var distance = Math.ceil(decimalDistance * 2d) / 2d;
                    var prettyDistance = Math.round(distance) == distance
                            ? String.valueOf((int) distance)
                            : String.valueOf(distance);

                    player.sendOverlayMessage(Component.literal("§7" + prettifyBlockPos(first) + " §8-> §7" + prettifyBlockPos(second) + " §8= §f" + prettyDistance + "m"));
                    break;
                }
            }
        }
    }

    private static @NonNull String prettifyBlockPos(@NonNull BlockPos blockPos) {
        return blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ();
    }
}
