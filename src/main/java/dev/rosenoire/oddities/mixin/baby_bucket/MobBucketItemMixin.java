package dev.rosenoire.oddities.mixin.baby_bucket;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rosenoire.oddities.common.content.baby_bucket.BabyMobBucketItem;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(MobBucketItem.class)
public class MobBucketItemMixin {
    @WrapOperation(
            method = "spawn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/EntityType;createDefaultStackConfig(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/function/Consumer;"
            )
    )
    private <T extends Entity> Consumer<T> spawn$spawnAsBaby(
            Level level,
            ItemStack itemStack,
            @Nullable LivingEntity user,
            Operation<Consumer<T>> original
    ) {
        if ((Object) this instanceof BabyMobBucketItem) {
            return EntityType.appendDefaultStackConfig(
                    entity -> {
                        if (entity instanceof AgeableMob ageableMob) {
                            ageableMob.setBaby(true);
                        }
                    },
                    level,
                    itemStack,
                    user
            );
        }

        return original.call(level, itemStack, user);
    }
}
