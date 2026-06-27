package dev.rosenoire.oddities.common.content.ruler;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public record RulerTooltipData(@NonNull ItemStack itemStack) implements TooltipComponent {
    public static @NonNull Optional<TooltipComponent> of(@NonNull ItemStack itemStack) {
        return Optional.of(new RulerTooltipData(itemStack));
    }
}
