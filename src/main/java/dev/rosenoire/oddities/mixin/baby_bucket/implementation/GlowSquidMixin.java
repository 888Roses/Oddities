package dev.rosenoire.oddities.mixin.baby_bucket.implementation;

import dev.rosenoire.oddities.common.content.baby_bucket.BabyBucketable;
import dev.rosenoire.oddities.common.index.AllItems;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GlowSquid.class)
public abstract class GlowSquidMixin implements BabyBucketable {
    @Override
    public @NonNull ItemStack getBucketItemStack() {
        return AllItems.BABY_GLOW_SQUID_BUCKET.getDefaultInstance();
    }
}
