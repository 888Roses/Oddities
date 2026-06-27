package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.api.tags.CommonBlockTags;
import dev.rosenoire.oddities.common.index.AllBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class BlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public BlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
                .addOptionalTag(CommonBlockTags.GLASS_BLOCKS)
                .addOptionalTag(CommonBlockTags.GLASS_PANES);

        valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE)
                .addOptionalTag(CommonBlockTags.GLASS_BLOCKS)
                .addOptionalTag(CommonBlockTags.GLASS_PANES);

        valueLookupBuilder(AllBlockTags.AUTO_STEP)
                .add(Blocks.DIRT_PATH);
    }
}
