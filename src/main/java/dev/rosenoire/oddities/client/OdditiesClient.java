package dev.rosenoire.oddities.client;

import dev.rosenoire.oddities.client.index.AllConditionalItemModelProperties;
import dev.rosenoire.oddities.client.index.AllHudElements;
import dev.rosenoire.oddities.client.index.AllTooltipComponents;
import net.fabricmc.api.ClientModInitializer;

public class OdditiesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AllHudElements.register();
        AllTooltipComponents.register();
        AllConditionalItemModelProperties.register();
    }
}
