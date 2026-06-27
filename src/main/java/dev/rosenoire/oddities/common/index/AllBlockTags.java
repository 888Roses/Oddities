package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.Oddities;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

public interface AllBlockTags {
    TagKey<Block> GLASS = create("glass");
    TagKey<Block> STAINED_GLASS = create("stained_glass");
    TagKey<Block> ALL_GLASS = create("all_glass");

    static void register() {
    }

    private static @NonNull TagKey<Block> create(@NonNull String name) {
        var identifier = Oddities.id(name);
        return TagKey.create(Registries.BLOCK, identifier);
    }
}
