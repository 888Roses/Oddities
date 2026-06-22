package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.common.index.AllItems;
import dev.rosenoire.oddities.common.index.AllVillagerTrades;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.world.item.trading.VillagerTrades.villagerTypeHolderSet;
import static net.minecraft.world.item.trading.VillagerTrades.villagerTypeRestriction;

public class VillagerTradeProvider extends FabricDynamicRegistryProvider {
    public VillagerTradeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.@NonNull Provider registries, @NonNull Entries entries) {
        entries.addAll(registries.lookupOrThrow(Registries.VILLAGER_TRADE));
    }

    @Override
    public @NonNull String getName() {
        return "Oddities Villager Trades";
    }

    private static void add(@NonNull BootstrapContext<VillagerTrade> ctx, @NonNull ResourceKey<VillagerTrade> key, VillagerTrade trade) {
        ctx.register(key, trade);
    }

    public static void bootstrap(@NonNull BootstrapContext<VillagerTrade> ctx) {
        add(ctx, AllVillagerTrades.CARTOGRAPHER_2_EMERALD_ATLAS, new VillagerTrade(
                new TradeCost(Items.EMERALD, 8),
                Optional.empty(),
                new ItemStackTemplate(AllItems.ATLAS),
                4, 6, 0.3f,
                Optional.empty(), List.of()
        ));
    }
}
