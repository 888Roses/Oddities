package dev.rosenoire.oddities.client;

import dev.rosenoire.oddities.client.content.index.AllConditionalItemModelProperties;
import dev.rosenoire.oddities.client.content.index.AllHudElements;
import dev.rosenoire.oddities.client.content.index.AllTooltipComponents;
import net.fabricmc.api.ClientModInitializer;

public class OdditiesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AllHudElements.register();
        AllTooltipComponents.register();
        AllConditionalItemModelProperties.register();
    }
}
