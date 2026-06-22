package dev.rosenoire.oddities.client.content.atlas;

import com.mojang.serialization.MapCodec;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public record AtlasIsOpen() implements ConditionalItemModelProperty {
    public static final MapCodec<AtlasIsOpen> MAP_CODEC = MapCodec.unit(new AtlasIsOpen());

    @Override
    public @NonNull MapCodec<AtlasIsOpen> type() {
        return MAP_CODEC;
    }

    @Override
    public boolean get(
            @NonNull ItemStack itemStack,
            @Nullable ClientLevel level,
            @Nullable LivingEntity owner,
            int seed,
            @NonNull ItemDisplayContext displayContext
    ) {
        return Optional.ofNullable(itemStack.get(AllComponents.ATLAS))
                .map(component -> component.index() > -1)
                .orElse(false);
    }
}
