package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public class ModelProvider extends FabricModelProvider {
    private ItemModelGenerators itemGenerators;

    public ModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators blockModelGenerators) {
    }

    @Override
    public void generateItemModels(@NonNull ItemModelGenerators itemModelGenerators) {
        this.itemGenerators = itemModelGenerators;

        this.generated(AllItems.ATLAS);
    }

    private void generated(@NonNull Item item) {
        this.flat(item, ModelTemplates.FLAT_ITEM);
    }

    private void flat(@NonNull Item item, @NonNull ModelTemplate template) {
        this.itemGenerators.generateFlatItem(item, template);
    }
}
