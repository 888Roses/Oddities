package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.common.index.AllVillagerTrades;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.VillagerTradeTags;
import net.minecraft.world.item.trading.VillagerTrade;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class VillagerTradeTagProvider extends FabricTagsProvider<VillagerTrade> {
    public VillagerTradeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, Registries.VILLAGER_TRADE, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        builder(VillagerTradeTags.CARTOGRAPHER_LEVEL_2)
                .add(AllVillagerTrades.CARTOGRAPHER_2_EMERALD_ATLAS);
    }
}
