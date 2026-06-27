package dev.rosenoire.oddities.api.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public interface CommonItemTags {
    TagKey<Item> SEEDS = c("seeds");

    private static @NonNull TagKey<Item> c(@NonNull String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
    }
}
