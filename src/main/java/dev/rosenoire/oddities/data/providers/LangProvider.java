package dev.rosenoire.oddities.data.providers;

import dev.rosenoire.oddities.api.Language;
import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class LangProvider extends FabricLanguageProvider {
    private TranslationBuilder currentTranslation;

    public LangProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(packOutput, registryLookup);
    }

    @Override
    public void generateTranslations(
            HolderLookup.@NonNull Provider registryLookup,
            @NonNull TranslationBuilder translationBuilder
    ) {
        this.currentTranslation = translationBuilder;

        this.add(AllItems.ATLAS, "Atlas");
        this.add(AllItems.ATLAS, ".description", "Holds navigation items and cycles through them");
        this.add(AllItems.ATLAS, ".description.selection", "Selecting %s");

        this.add(AllItems.RULER, "Ruler");
        this.add(AllItems.RULER, ".description", "Measures the distance between two points");

        this.add(AllItems.BABY_SQUID_BUCKET, "Bucket of Baby Squid");
        this.add(AllItems.BABY_GLOW_SQUID_BUCKET, "Bucket of Baby Glow Squid");
        this.add(AllItems.BABY_DOLPHIN_BUCKET, "Bucket of Baby Dolphin");
    }

    private void add(@NonNull Item item, @NonNull String name) {
        this.currentTranslation.add(item, name);
    }

    private void add(@NonNull Item item, @NonNull String suffix, @NonNull String name) {
        this.currentTranslation.add(Language.key(item, suffix), name);
    }
}
