package dev.rosenoire.oddities.common.content.ruler;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class RulerItem extends Item {
    public RulerItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(@NonNull ItemStack itemStack) {
        return RulerTooltipData.of(itemStack);
    }
}
