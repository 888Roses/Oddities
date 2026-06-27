package dev.rosenoire.oddities.mixin.baby_bucket.implementation;

import dev.rosenoire.oddities.common.content.baby_bucket.BabyBucketable;
import dev.rosenoire.oddities.common.index.AllItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@SuppressWarnings("deprecation")
@Mixin(Squid.class)
public class SquidMixin implements BabyBucketable {
    @Override
    public boolean fromBucket() {
        return true;
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
    }

    @Override
    public void saveToBucketTag(@NonNull ItemStack bucket) {
        var self = (Squid) (Object) this;

        Bucketable.saveDefaultDataToBucketTag(self, bucket);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putInt("Age", self.getAge());
            tag.putBoolean("AgeLocked", self.isAgeLocked());
        });
    }

    @Override
    public void loadFromBucketTag(@NonNull CompoundTag tag) {
        var self = (Squid) (Object) this;

        Bucketable.loadDefaultDataFromBucketTag(self, tag);
        tag.getInt("Age").ifPresent(self::setAge);
        self.setAgeLocked(tag.getBooleanOr("AgeLocked", false));
    }

    @Override
    public @NonNull ItemStack getBucketItemStack() {
        return AllItems.BABY_SQUID_BUCKET.getDefaultInstance();
    }

    @Override
    public @NonNull SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }
}
