package dev.rosenoire.oddities.client;

import dev.rosenoire.oddities.api.client.SimpleTooltipComponent;
import dev.rosenoire.oddities.client.content.atlas.AtlasHudElement;
import dev.rosenoire.oddities.client.content.atlas.AtlasTooltipComponent;
import dev.rosenoire.oddities.common.Oddities;
import dev.rosenoire.oddities.common.content.atlas.AtlasTooltipData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class OdditiesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Oddities.id("compass_atlas"), new AtlasHudElement());

        SimpleTooltipComponent.register(AtlasTooltipData.class, AtlasTooltipComponent::new);
    }
}
