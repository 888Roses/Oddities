package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.client.content.atlas.AtlasIsOpen;
import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.resources.Identifier;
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

        this.itemGenerators.itemModelOutput.accept(
                AllItems.ATLAS,
                ItemModelUtils.conditional(
                        new AtlasIsOpen(),
                        ItemModelUtils.plainModel(createModel(AllItems.ATLAS, "_open")),
                        ItemModelUtils.plainModel(createModel(AllItems.ATLAS, "_close"))
                )
        );

        this.generated(AllItems.RULER);
        this.generated(AllItems.BABY_SQUID_BUCKET);
        this.generated(AllItems.BABY_GLOW_SQUID_BUCKET);
        this.generated(AllItems.BABY_DOLPHIN_BUCKET);
    }

    private @NonNull Identifier createModel(@NonNull Item item, @NonNull String suffix, @NonNull ModelTemplate template) {
        return this.itemGenerators.createFlatItemModel(item, suffix, template);
    }

    private @NonNull Identifier createModel(@NonNull Item item, @NonNull String suffix) {
        return createModel(item, suffix, ModelTemplates.FLAT_ITEM);
    }

    private @NonNull Identifier createModel(@NonNull Item item, @NonNull ModelTemplate template) {
        return createModel(item, "", template);
    }

    private @NonNull Identifier createModel(@NonNull Item item) {
        return createModel(item, ModelTemplates.FLAT_ITEM);
    }

    private void generated(@NonNull Item item) {
        this.flat(item, ModelTemplates.FLAT_ITEM);
    }

    private void flat(@NonNull Item item, @NonNull ModelTemplate template) {
        this.itemGenerators.generateFlatItem(item, template);
    }
}
