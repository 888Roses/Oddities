package dev.rosenoire.oddities.mixin.map;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multisets;
import dev.rosenoire.oddities.common.content.atlas.AtlasCompatibleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(MapItem.class)
public abstract class MapItemMixin implements AtlasCompatibleItem {
    @Shadow
    public static @Nullable MapItemSavedData getSavedData(ItemStack itemStack, Level level) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    protected abstract BlockState getCorrectStateForFluidBlock(Level level, BlockState state, BlockPos pos);

    /// @author Rosenoire T.
    /// @reason Replacing map rendering with custom colouring.
    @Overwrite
    public void update(Level level, Entity entity, MapItemSavedData data) {
        final int MAP_SIZE = 128;

        if (level.dimension() != data.dimension || !(entity instanceof Player player)) {
            return;
        }

        // Represents the scale multiplier of the map. Ranges between 1 and 16.
        var scale = 1 << data.scale;

        var centerX = data.centerX;
        var centerZ = data.centerZ;

        var playerImageX = Mth.floor(player.getX() - centerX) / scale + 64;
        var playerImageY = Mth.floor(player.getZ() - centerZ) / scale + 64;

        var radius = 128 / scale;
        if (level.dimensionType().hasCeiling()) radius /= 2;

        var holdingPlayer = data.getHoldingPlayer(player);
        holdingPlayer.step++;

        var pos = new BlockPos.MutableBlockPos();
        var below = new BlockPos.MutableBlockPos();

        boolean foundConsecutiveChanges = false;

        for (var imageX = playerImageX - radius + 1; imageX < playerImageX + radius; imageX++) {
            if ((imageX & 15) != (holdingPlayer.step & 15) && !foundConsecutiveChanges) {
                continue;
            }

            for (var imageY = playerImageY - radius - 1; imageY < playerImageY + radius; imageY++) {
                if (imageX < 0 || imageY < -1 || imageX >= MAP_SIZE || imageY >= MAP_SIZE) {
                    continue;
                }

                var averagingAreaMinX = (centerX / scale + imageX - MAP_SIZE / 2) * scale;
                var averagingAreaMinZ = (centerZ / scale + imageY - MAP_SIZE / 2) * scale;

                var colorCount = LinkedHashMultiset.<MapColor>create();

                var chunk = level.getChunk(
                        SectionPos.blockToSectionCoord(averagingAreaMinX),
                        SectionPos.blockToSectionCoord(averagingAreaMinZ)
                );

                if (chunk.isEmpty()) {
                    continue;
                }

                if (level.dimensionType().hasCeiling()) {
                    var ceilingNoise = averagingAreaMinX + averagingAreaMinZ * 231871;
                    ceilingNoise = ceilingNoise * ceilingNoise * 31287121 + ceilingNoise * 11;

                    if ((ceilingNoise >> 20 & 1) == 0) {
                        colorCount.add(Blocks.DIRT.defaultBlockState().getMapColor(level, BlockPos.ZERO), 10);
                    } else {
                        colorCount.add(Blocks.STONE.defaultBlockState().getMapColor(level, BlockPos.ZERO), 100);
                    }
                } else {
                    for (var averagingAreaDeltaX = 0; averagingAreaDeltaX < scale; averagingAreaDeltaX++) {
                        for (var averagingAreaDeltaZ = 0; averagingAreaDeltaZ < scale; averagingAreaDeltaZ++) {
                            pos.set(averagingAreaMinX + averagingAreaDeltaX, 0, averagingAreaMinZ + averagingAreaDeltaZ);
                            var columnY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) + 1;

                            BlockState state;
                            if (columnY <= level.getMinY()) {
                                state = Blocks.BEDROCK.defaultBlockState();
                            } else {
                                do {
                                    pos.setY(--columnY);
                                    state = chunk.getBlockState(pos);
                                } while (state.getMapColor(level, pos) == MapColor.NONE && columnY > level.getMinY());

                                if (columnY > level.getMinY() && !state.getFluidState().isEmpty()) {
                                    var solidY = columnY - 1;
                                    below.set(pos);

                                    BlockState belowBlock;
                                    do {
                                        below.setY(solidY--);
                                        belowBlock = chunk.getBlockState(below);
                                    } while (solidY > level.getMinY() && !belowBlock.getFluidState().isEmpty());

                                    state = this.getCorrectStateForFluidBlock(level, state, pos);
                                }
                            }

                            data.checkBanners(level, pos.getX(), pos.getZ());
                            colorCount.add(state.getMapColor(level, pos));
                        }
                    }
                }

                var distanceToPlayerSqr = Mth.square(imageX - playerImageX) + Mth.square(imageY - playerImageY);
                boolean ditherBlack = distanceToPlayerSqr > (radius - 2) * (radius - 2);

                var packedIndex = imageX + imageY * MAP_SIZE;
                if (packedIndex >= 0 && distanceToPlayerSqr < radius * radius && (!ditherBlack || (imageX + imageY & 1) != 0)) {
                    var color = Iterables.getFirst(Multisets.copyHighestCountFirst(colorCount), MapColor.NONE);

                    pos.setY(chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ()));
                    var o = level.getBlockState(pos);
                    var n = level.getBlockState(pos.north());
                    var e = level.getBlockState(pos.east());
                    var s = level.getBlockState(pos.south());
                    var w = level.getBlockState(pos.west());

                    MapColor.Brightness brightness;

                    if (n.isAir() || e.isAir() || s.isAir() || w.isAir()) {
                        brightness = s.isAir() || w.isAir() ? MapColor.Brightness.LOWEST : MapColor.Brightness.LOW;
                    } else if (!n.is(o.getBlock()) || !s.is(o.getBlock()) || !w.is(o.getBlock())) {
                        brightness = !s.is(o.getBlock()) ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
                    } else {
                        brightness = MapColor.Brightness.HIGH;
                    }

                    foundConsecutiveChanges |= data.updateColor(imageX, imageY, color.getPackedId(brightness));
                }
            }
        }
    }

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
