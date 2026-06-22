package dev.rosenoire.oddities.mixin.map;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;
import java.util.function.Predicate;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
    @Shadow
    protected abstract byte calculateRotation(@Nullable LevelAccessor level, double yRot);

    @WrapMethod(method = "mapMatcher")
    private static @NonNull Predicate<ItemStack> mapMatcher$matchMapsInAtlas(
            ItemStack mapStack,
            Operation<Predicate<ItemStack>> original
    ) {
        return original.call(mapStack).or(stack -> Optional
                .ofNullable(stack.get(AllComponents.ATLAS))
                .map(AtlasComponent::items)
                .map(items -> items.stream().anyMatch(item -> original.call(item).test(item)))
                .orElse(false)
        );
    }

    @WrapMethod(method = "playerDecorationTypeAndRotation")
    private @Nullable Pair<Holder<MapDecorationType>, Byte> playerDecorationTypeAndRotation$alwaysUseRotation(
            Holder<MapDecorationType> type,
            @Nullable LevelAccessor level,
            double yRot, float xDeltaFromCenter, float yDeltaFromCenter,
            Operation<Pair<Holder<MapDecorationType>, Byte>> original
    ) {
        return Optional.ofNullable(original.call(type, level, yRot, xDeltaFromCenter, yDeltaFromCenter))
                .map(pair -> pair.mapSecond(_ -> this.calculateRotation(level, yRot)))
                .orElse(null);
    }
}
