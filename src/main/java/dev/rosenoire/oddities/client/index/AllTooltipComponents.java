package dev.rosenoire.oddities.client.index;

import dev.rosenoire.oddities.api.client.SimpleTooltipComponent;
import dev.rosenoire.oddities.client.content.atlas.AtlasTooltipComponent;
import dev.rosenoire.oddities.client.content.ruler.RulerTooltipComponent;
import dev.rosenoire.oddities.common.content.atlas.AtlasTooltipData;
import dev.rosenoire.oddities.common.content.ruler.RulerTooltipData;

public interface AllTooltipComponents {
    static void register() {
        SimpleTooltipComponent.register(AtlasTooltipData.class, AtlasTooltipComponent::new);
        SimpleTooltipComponent.register(RulerTooltipData.class, RulerTooltipComponent::new);
    }
}
