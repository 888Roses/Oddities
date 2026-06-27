package dev.rosenoire.oddities.common.content.ruler;

import dev.rosenoire.oddities.common.index.AllComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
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
        return Optional.of(context.getItemInHand())
                .filter(itemStack -> !itemStack.isEmpty())
                .map(itemStack -> itemStack.get(AllComponents.RULER))
                .map(ruler -> ruler.useOn(context))
                .orElse(InteractionResult.PASS);
    }

    @Override
    public void inventoryTick(
            @NonNull ItemStack itemStack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot slot
    ) {
        if (slot != EquipmentSlot.MAINHAND) {
            return;
        }

        Optional.of(itemStack)
                .map(stack -> stack.get(AllComponents.RULER))
                .ifPresent(ruler -> ruler.tick(owner));
    }
}