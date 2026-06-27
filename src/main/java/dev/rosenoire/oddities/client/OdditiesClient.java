package dev.rosenoire.oddities.client;

import dev.rosenoire.oddities.client.index.*;
import net.fabricmc.api.ClientModInitializer;

public class OdditiesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AllHudElements.register();
        AllTooltipComponents.register();
        AllConditionalItemModelProperties.register();
        AllItemCategories.register();
        AllClientCallbacks.register();
        AllClientPacketReceivers.register();
        AllDebugEntries.register();
    }
}
