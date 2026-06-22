package dev.rosenoire.oddities.mixin.map;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MapColor.class)
public class MapColorMixin {
    @WrapMethod(method = "calculateARGBColor")
    private int calculateARGBColor$sepia(MapColor.Brightness brightness, Operation<Integer> original) {
        final int[] PALETTE = new int[]{
                0xc9b28d, // LOW
                0xd6be96, // NORMAL
                0xdfcba4, // HIGH
                0xb39e7e, // LOWEST
        };

        final int[] WATER_PALETTE = new int[]{
                0xd3bb95, // LOW
                0xd6be96, // NORMAL
                0xd8c098, // HIGH
                0xd2ba94, // LOWEST
        };

        var mapColor = (MapColor) (Object) this;

        if (mapColor == MapColor.NONE) {
            return 0;
        }

        // return ARGB.color(brightness.modifier, brightness.modifier, brightness.modifier);

        var originalColour = original.call(brightness);
        var alpha = ARGB.alpha(originalColour);

        var palette = PALETTE;
        if (mapColor == MapColor.WATER) {
            palette = WATER_PALETTE;
            originalColour = ARGB.scaleRGB(ARGB.opaque(0x407cff), brightness.modifier);
        }

        return ARGB.linearLerp(0.8f, originalColour, ARGB.color(alpha, palette[brightness.ordinal()]));
    }
}
