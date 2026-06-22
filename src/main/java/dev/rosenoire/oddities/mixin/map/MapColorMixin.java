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
                0x99876c, // LOW
                0xb8a382, // NORMAL
                0xd6be96, // HIGH
                0x8b785b, // LOWEST
        };

        if ((Object) this == MapColor.NONE) {
            return 0;
        }

        // return ARGB.color(brightness.modifier, brightness.modifier, brightness.modifier);

        var originalColour = original.call(brightness);
        var alpha = ARGB.alpha(originalColour);
        return ARGB.color(alpha, PALETTE[brightness.ordinal()]);
    }
}
