package dev.rosenoire.oddities.api;

import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

public interface Language {
    static @NonNull String key(@NonNull Item item, @NonNull String suffix) {
        return item.getDescriptionId() + suffix;
    }
    static @NonNull String key(@NonNull Item item) {
        return item.getDescriptionId();
    }
}
