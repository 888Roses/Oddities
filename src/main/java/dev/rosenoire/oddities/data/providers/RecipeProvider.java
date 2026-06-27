package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class RecipeProvider extends FabricRecipeProvider {
    public RecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected net.minecraft.data.recipes.@NonNull RecipeProvider createRecipeProvider(
            HolderLookup.@NonNull Provider registries,
            @NonNull RecipeOutput output
    ) {
        return new net.minecraft.data.recipes.RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                var itemLookup = registries.lookupOrThrow(Registries.ITEM);

                shapeless(RecipeCategory.TOOLS, AllItems.ATLAS)
                        .requires(Items.BOOK)
                        .requires(Items.LODESTONE)
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .save(output);

                shaped(RecipeCategory.TOOLS, AllItems.RULER)
                        .pattern(" x")
                        .pattern("x ")
                        .define('x', Items.STICK)
                        .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                        .group("multi_bench")
                        .save(output);
            }
        };
    }

    @Override
    public @NonNull String getName() {
        return "Oddities Recipe Provider";
    }
}
