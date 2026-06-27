package dev.rosenoire.oddities.mixin.path_block;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rosenoire.oddities.common.index.AllBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Unique
    private static Vec3 calculateInput(@NonNull Vec3 input, float speed, float yRot) {
        var length = input.lengthSqr();
        if (length < 0.0000001) return Vec3.ZERO;

        var movement = (length > 1.0 ? input.normalize() : input).scale(speed);
        var sin = Mth.sin(yRot * (float) (Math.PI / 180F));
        var cos = Mth.cos(yRot * (float) (Math.PI / 180F));
        return new Vec3(movement.x * cos - movement.z * sin, movement.y, movement.z * cos + movement.x * sin);
    }

    @ModifyReturnValue(method = "maxUpStep", at = @At("RETURN"))
    private float maxUpStep$applyPathBlockBuff(float original) {
        var livingEntity = (LivingEntity) (Object) this;

        var level = livingEntity.level();

        var position = livingEntity.position();
        var input = new Vec3(livingEntity.xxa, livingEntity.yya, livingEntity.zza);
        var rotatedInput = calculateInput(input, 1, livingEntity.getYRot());

        var expectedPos = position.add(rotatedInput).add(0, original, 0);
        var expectedBlockPos = BlockPos.containing(expectedPos);
        var expectedBlockState = level.getBlockState(expectedBlockPos);

        if (expectedBlockState.is(AllBlockTags.AUTO_STEP)) {
            var shape = expectedBlockState.getCollisionShape(level, expectedBlockPos);
            return (float) shape.bounds().getYsize() + 1f;
        }

        return original;
    }
}
