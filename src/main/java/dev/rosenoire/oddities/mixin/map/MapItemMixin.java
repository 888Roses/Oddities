package dev.rosenoire.oddities.mixin.map;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multisets;
import dev.rosenoire.oddities.common.content.atlas.AtlasCompatibleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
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

        var colors = new MapColor[MAP_SIZE * MAP_SIZE];

        for (var imageX = playerImageX - radius + 1; imageX < playerImageX + radius; imageX++) {
            if ((imageX & 15) != (holdingPlayer.step & 15)) {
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

                            if (false) {
                                var biome = level.getBiome(pos);

                                if (biome.is(BiomeTags.WATER_ON_MAP_OUTLINES)) colorCount.add(MapColor.WATER);
                                else if (biome.is(BiomeTags.IS_FOREST)) colorCount.add(MapColor.COLOR_GREEN);
                                else if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.HAS_VILLAGE_DESERT)) {
                                    colorCount.add(MapColor.SAND);
                                } else if (biome.is(BiomeTags.IS_SAVANNA)) colorCount.add(MapColor.COLOR_LIGHT_GREEN);
                                else if (biome.is(BiomeTags.IS_BADLANDS)) colorCount.add(MapColor.TERRACOTTA_ORANGE);
                                else if (biome.is(BiomeTags.HAS_VILLAGE_PLAINS))
                                    colorCount.add(MapColor.TERRACOTTA_LIGHT_GREEN);

                                continue;
                            }

                            colorCount.add(state.getMapColor(level, pos));
                        }
                    }
                }

                var packedIndex = imageX + imageY * MAP_SIZE;
                if (packedIndex >= 0) {
                    colors[packedIndex] = Iterables.getFirst(Multisets.copyHighestCountFirst(colorCount), MapColor.NONE);
                }
            }
        }

        var outlineFading = 1.04F;

        for (var x = 0; x < MAP_SIZE; x++) {
            for (var y = 0; y < MAP_SIZE; y++) {
                var center = colors[x + y * MAP_SIZE];

                if (center == null) {
                    continue;
                }

                var right = x + 1 >= MAP_SIZE ? null : colors[(x + 1) + y * MAP_SIZE];
                var left = x - 1 < 0 ? null : colors[(x - 1) + y * MAP_SIZE];
                var up = y + 1 >= MAP_SIZE ? null : colors[x + (y + 1) * MAP_SIZE];
                var down = y - 1 < 0 ? null : colors[x + (y - 1) * MAP_SIZE];

                if (right == null) right = MapColor.NONE;
                if (left == null) left = MapColor.NONE;
                if (up == null) up = MapColor.NONE;
                if (down == null) down = MapColor.NONE;

                var center_r = ARGB.red(ARGB.greyscale(center.col)) / 255f;
                var right_r = ARGB.red(ARGB.greyscale(right.col)) / 255f;
                var left_r = ARGB.red(ARGB.greyscale(left.col)) / 255f;
                var up_r = ARGB.red(ARGB.greyscale(up.col)) / 255f;
                var down_r = ARGB.red(ARGB.greyscale(down.col)) / 255f;

                var left_difference = Math.pow(Math.abs(center_r - left_r), outlineFading);
                var right_difference = Math.pow(Math.abs(center_r - right_r), outlineFading);
                var up_difference = Math.pow(Math.abs(center_r - up_r), outlineFading);
                var down_difference = Math.pow(Math.abs(center_r - down_r), outlineFading);
                var total_difference = Math.clamp((left_difference + right_difference + up_difference + down_difference) / 4f, 0, 1);

                MapColor.Brightness brightness;

                var fractionalBrightness = total_difference * 1.5f;

                var isShaded = left_difference > right_difference || up_difference > down_difference;
                if (fractionalBrightness >= 0.5f) brightness = isShaded ? MapColor.Brightness.LOWEST : MapColor.Brightness.LOW;
                else if (fractionalBrightness >= 0.25f) brightness = isShaded ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
                else brightness = isShaded ? MapColor.Brightness.NORMAL : MapColor.Brightness.HIGH;

                data.updateColor(x, y, center.getPackedId(brightness));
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
