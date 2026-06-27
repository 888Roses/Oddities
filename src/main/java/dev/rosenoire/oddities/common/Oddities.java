package dev.rosenoire.oddities.common;

import dev.rosenoire.oddities.common.index.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.NonNull;

public class Oddities implements ModInitializer {
    public static final String MOD_ID = "oddities";

    public static @NonNull Identifier id(@NonNull String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    public static <T> @NonNull ResourceKey<T> resourceKey(@NonNull ResourceKey<? extends Registry<T>> registry, @NonNull String name) {
        return ResourceKey.create(registry, id(name));
    }

    @Override
    public void onInitialize() {
        AllComponents.register();
        AllItems.register();
        AllCompostableItems.register();
        AllItemTags.register();
        AllBlockTags.register();
        AllVillagerTrades.register();
        AllPackets.register();
        AllCallbacks.register();
    }
}
