package dev.rosenoire.oddities.mixin.baby_bucket.implementation;

import dev.rosenoire.oddities.common.content.baby_bucket.BabyBucketable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AgeableMob.class)
public class AgeableMobMixin {
    @Inject(
            method = "mobInteract",
            at = @At("HEAD"),
            cancellable = true
    )
    private void mobInteract$bucketBabies(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        var self = (AgeableMob) (Object) this;

        if (self instanceof BabyBucketable && self instanceof LivingEntity) {
            Bucketable.bucketMobPickup(player, hand, (LivingEntity & Bucketable) (Object) this)
                    .ifPresent(cir::setReturnValue);
        }
    }
}
