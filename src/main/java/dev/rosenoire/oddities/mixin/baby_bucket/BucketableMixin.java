package dev.rosenoire.oddities.mixin.baby_bucket;

import dev.rosenoire.oddities.common.content.baby_bucket.BabyBucketable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Bucketable.class)
public interface BucketableMixin {
    @Inject(
            method = "bucketMobPickup",
            at = @At("HEAD"),
            cancellable = true
    )
    private static <T extends LivingEntity & Bucketable> void bucketMobPickup$babyBucketable$cancelIfNotBaby(
            Player player,
            InteractionHand hand,
            T pickupEntity,
            CallbackInfoReturnable<Optional<InteractionResult>> cir
    ) {
        if (pickupEntity instanceof BabyBucketable babyBucketable) {
            if (babyBucketable.onlyWhenBaby(player, hand, babyBucketable) && !pickupEntity.isBaby()) {
                cir.setReturnValue(Optional.of(InteractionResult.FAIL));
            }
        }
    }
}
