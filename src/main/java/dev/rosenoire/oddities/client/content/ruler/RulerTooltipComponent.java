package dev.rosenoire.oddities.client.content.ruler;

import dev.rosenoire.oddities.api.client.SimpleTooltipComponent;
import dev.rosenoire.oddities.common.content.ruler.RulerTooltipData;
import dev.rosenoire.oddities.common.index.AllItems;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public record RulerTooltipComponent(@NonNull RulerTooltipData data) implements SimpleTooltipComponent<RulerTooltipData> {
    @Override
    public @NonNull Item item() {
        return AllItems.RULER;
    }
}
