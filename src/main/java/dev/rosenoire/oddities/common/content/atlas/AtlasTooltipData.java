package dev.rosenoire.oddities.common.content.atlas;

import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public record AtlasTooltipData(
        @NonNull ItemStack itemStack,
        @NonNull AtlasComponent component
) implements TooltipComponent {
}
