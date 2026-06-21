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
        var colour = original.call(brightness);

        var inputRed = ARGB.red(colour);
        var inputGreen = ARGB.green(colour);
        var inputBlue = ARGB.blue(colour);

        var outputRed = Math.round((inputRed * 0.393F) + (inputGreen * 0.769F) + (inputBlue * 0.189F));
        var outputGreen = Math.round((inputRed * 0.349F) + (inputGreen * 0.686F) + (inputBlue * 0.168F));
        var outputBlue = Math.round((inputRed * 0.272F) + (inputGreen * 0.534F) + (inputBlue * 0.131F));

        return ARGB.color(
                ARGB.alpha(colour),
                Math.clamp(outputRed, 0, 255),
                Math.clamp(outputGreen, 0, 255),
                Math.clamp(outputBlue, 0, 255 )
        );
    }
}
