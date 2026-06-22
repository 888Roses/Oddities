package dev.rosenoire.oddities.common.content.atlas.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Optional;

public record AtlasComponent(@NonNull List<ItemStack> items, int capacity, int index) {
    public static final Codec<AtlasComponent> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    ItemStack.CODEC
                            .listOf()
                            .fieldOf("items")
                            .forGetter(AtlasComponent::items),
                    Codec.INT
                            .fieldOf("capacity")
                            .forGetter(AtlasComponent::capacity),
                    Codec.INT
                            .fieldOf("index")
                            .forGetter(AtlasComponent::index)
            )
            .apply(instance, AtlasComponent::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, AtlasComponent> NETWORK_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), AtlasComponent::items,
            ByteBufCodecs.VAR_INT, AtlasComponent::capacity,
            ByteBufCodecs.VAR_INT, AtlasComponent::index,
            AtlasComponent::new
    );

    public static @NonNull AtlasComponent definition(int maxCapacity) {
        return new AtlasComponent(List.of(), maxCapacity, -1);
    }

    public float getDelta() {
        return Math.clamp(this.count() / (float) this.capacity(), 0f, 1f);
    }

    public int count() {
        return this.items().size();
    }

    public boolean isFull() {
        return this.count() >= this.capacity();
    }

    public boolean isEmpty() {
        return this.items().isEmpty();
    }

    public @NonNull AtlasComponentBuilder builder() {
        return new AtlasComponentBuilder(this);
    }

    public @NonNull Optional<ItemStack> optionalSelectedItem() {
        if (this.isEmpty() || (this.index < 0 || this.index >= this.items.size())) {
            return Optional.empty();
        }

        return Optional.of(this.items().get(this.index()));
    }
}
