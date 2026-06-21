package dev.rosenoire.oddities.data;

import dev.rosenoire.oddities.data.providers.ItemTagProvider;
import dev.rosenoire.oddities.data.providers.LangProvider;
import dev.rosenoire.oddities.data.providers.ModelProvider;
import dev.rosenoire.oddities.data.providers.RecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import org.jspecify.annotations.NonNull;

public class OdditiesDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(@NonNull FabricDataGenerator fabricDataGenerator) {
        var pack = fabricDataGenerator.createPack();
        pack.addProvider(LangProvider::new);
        pack.addProvider(ModelProvider::new);
        pack.addProvider(RecipeProvider::new);
        pack.addProvider(ItemTagProvider::new);
    }
}
