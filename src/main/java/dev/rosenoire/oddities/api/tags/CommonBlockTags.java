package dev.rosenoire.oddities.api.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

public interface CommonBlockTags {
    TagKey<Block> GLASS_BLOCKS = c("glass_blocks");
    TagKey<Block> GLASS_PANES = c("glass_panes");

    private static @NonNull TagKey<Block> c(@NonNull String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", name));
    }
}
