package dev.rosenoire.oddities.client.content.index;

import dev.rosenoire.oddities.client.content.atlas.AtlasHudElement;
import dev.rosenoire.oddities.common.Oddities;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public interface AllHudElements {
    static void register() {
        create(VanillaHudElements.CROSSHAIR, "compass_atlas", new AtlasHudElement());
    }

    private static void create(@NonNull Identifier after, @NonNull String name, @NonNull HudElement element) {
        HudElementRegistry.attachElementAfter(after, Oddities.id(name), element);
    }
}
