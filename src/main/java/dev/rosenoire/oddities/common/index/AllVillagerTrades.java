package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.Oddities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.VillagerTrade;
import org.jspecify.annotations.NonNull;

public interface AllVillagerTrades {
    ResourceKey<VillagerTrade> CARTOGRAPHER_2_EMERALD_ATLAS = create("cartographer/2/emerald_atlas");

    static void register() {
    }

    private static @NonNull ResourceKey<VillagerTrade> create(@NonNull String name) {
        return ResourceKey.create(Registries.VILLAGER_TRADE, Oddities.id(name));
    }
}
