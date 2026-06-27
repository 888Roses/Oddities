package dev.rosenoire.oddities.api.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public interface CommonItemTags {
    TagKey<Item> SEEDS = c("seeds");
    TagKey<Item> BUCKETS = c("buckets");
    TagKey<Item> BUCKETS_ENTITY_WATER = c("buckets/entity_water");

    private static @NonNull TagKey<Item> c(@NonNull String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
    }
}
