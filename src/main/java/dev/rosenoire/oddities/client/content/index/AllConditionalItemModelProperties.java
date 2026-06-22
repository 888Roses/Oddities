package dev.rosenoire.oddities.client.content.index;

import com.mojang.serialization.MapCodec;
import dev.rosenoire.oddities.client.content.atlas.AtlasIsOpen;
import dev.rosenoire.oddities.common.Oddities;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import org.jspecify.annotations.NonNull;

public interface AllConditionalItemModelProperties {
    static void register() {
        create("atlas_is_open", AtlasIsOpen.MAP_CODEC);
    }

    static void create(@NonNull String name, @NonNull MapCodec<? extends ConditionalItemModelProperty> codec) {
        ConditionalItemModelProperties.ID_MAPPER.put(Oddities.id(name), codec);
    }
}
