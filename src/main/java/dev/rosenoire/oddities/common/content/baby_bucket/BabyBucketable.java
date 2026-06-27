package dev.rosenoire.oddities.common.content.baby_bucket;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;

public interface BabyBucketable extends Bucketable {
    default boolean onlyWhenBaby(Player player, InteractionHand hand, BabyBucketable self) {
        return true;
    }
}
