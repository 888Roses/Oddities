package dev.rosenoire.oddities.client.content.index;

import dev.rosenoire.oddities.api.client.SimpleTooltipComponent;
import dev.rosenoire.oddities.client.content.atlas.AtlasTooltipComponent;
import dev.rosenoire.oddities.common.content.atlas.AtlasTooltipData;

public interface AllTooltipComponents {
    static void register() {
        SimpleTooltipComponent.register(AtlasTooltipData.class, AtlasTooltipComponent::new);
    }
}
