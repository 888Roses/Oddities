package dev.rosenoire.oddities.common;

import dev.rosenoire.oddities.common.index.AllComponents;
import dev.rosenoire.oddities.common.index.AllItemTags;
import dev.rosenoire.oddities.common.index.AllItems;
import dev.rosenoire.oddities.common.index.AllVillagerTrades;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class Oddities implements ModInitializer {
    public static final String MOD_ID = "oddities";

    public static @NonNull Identifier id(@NonNull String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    @Override
    public void onInitialize() {
        AllComponents.register();
        AllItems.register();
        AllItemTags.register();
        AllVillagerTrades.register();
    }
}
