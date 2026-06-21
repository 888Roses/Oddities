package dev.rosenoire.oddities.mixin.map;

import dev.rosenoire.oddities.common.content.atlas.AtlasCompatibleItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(MapItem.class)
public abstract class MapItemMixin implements AtlasCompatibleItem {
    @Shadow public static @Nullable MapItemSavedData getSavedData(ItemStack itemStack, Level level) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow public abstract void update(Level level, Entity player, MapItemSavedData data);

    @Override
    public void tickInAtlas(
            @NonNull ItemStack atlasItemStack,
            @NonNull ItemStack itemStack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot atlasSlot
    ) {
        Optional.ofNullable(getSavedData(itemStack, level))
                .ifPresent(data -> {
                    if (owner instanceof Player player) data.tickCarriedBy(player, itemStack, null);
                    if (!data.locked) this.update(level, owner, data);
                });
    }
}
