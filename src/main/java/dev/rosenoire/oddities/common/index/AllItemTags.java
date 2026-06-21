package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.Oddities;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public interface AllItemTags {
    TagKey<Item> COMPASS_ATLAS_INSERTABLE = create("compass_atlas_insertable");

    static void register() {
    }

    private static @NonNull TagKey<Item> create(@NonNull String name) {
        var identifier = Oddities.id(name);
        return TagKey.create(Registries.ITEM, identifier);
    }
}
