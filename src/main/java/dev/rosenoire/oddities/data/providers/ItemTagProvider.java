package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.api.tags.CommonItemTags;
import dev.rosenoire.oddities.common.index.AllItemTags;
import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class ItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        valueLookupBuilder(AllItemTags.COMPASS_ATLAS_INSERTABLE)
                .add(Items.COMPASS)
                .add(Items.FILLED_MAP);

        valueLookupBuilder(CommonItemTags.BUCKETS)
                .add(AllItems.BABY_SQUID_BUCKET)
                .add(AllItems.BABY_GLOW_SQUID_BUCKET)
                .add(AllItems.BABY_DOLPHIN_BUCKET);

        valueLookupBuilder(CommonItemTags.BUCKETS_ENTITY_WATER)
                .add(AllItems.BABY_SQUID_BUCKET)
                .add(AllItems.BABY_GLOW_SQUID_BUCKET)
                .add(AllItems.BABY_DOLPHIN_BUCKET);
    }
}
