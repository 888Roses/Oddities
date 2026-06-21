package dev.rosenoire.oddities.mixin.map;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
    @Shadow
    protected abstract byte calculateRotation(@Nullable LevelAccessor level, double yRot);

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
