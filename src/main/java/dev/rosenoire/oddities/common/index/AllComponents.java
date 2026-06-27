package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.Oddities;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.content.ruler.RulerComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.NonNull;

import java.util.function.UnaryOperator;

public interface AllComponents {
    DataComponentType<AtlasComponent> ATLAS = create("atlas", builder -> builder
            .persistent(AtlasComponent.CODEC)
            .networkSynchronized(AtlasComponent.NETWORK_CODEC)
    );

    DataComponentType<RulerComponent> RULER = create("ruler", builder -> builder
            .persistent(RulerComponent.CODEC)
    );

    static void register() {
    }

    private static <C> @NonNull DataComponentType<C> create(
            @NonNull String name,
            @NonNull DataComponentType<C> type
    ) {
        var resourceKey = Oddities.resourceKey(Registries.DATA_COMPONENT_TYPE, name);
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, resourceKey, type);
    }

    private static <C> @NonNull DataComponentType<C> create(
            @NonNull String name,
            DataComponentType.@NonNull Builder<C> builder
    ) {
        return create(name, builder.build());
    }

    private static <C> @NonNull DataComponentType<C> create(
            @NonNull String name,
            @NonNull UnaryOperator<DataComponentType.Builder<C>> builder
    ) {
        return create(name, builder.apply(DataComponentType.builder()));
    }
}
