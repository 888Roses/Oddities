package dev.rosenoire.oddities.common.content.baby_bucket;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.material.Fluid;

public class BabyMobBucketItem extends MobBucketItem {
    public BabyMobBucketItem(EntityType<? extends Mob> type, Fluid content, SoundEvent emptySound, Properties properties) {
        super(type, content, emptySound, properties);
    }
}
