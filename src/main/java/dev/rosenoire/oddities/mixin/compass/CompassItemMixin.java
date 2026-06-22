package dev.rosenoire.oddities.mixin.compass;

import dev.rosenoire.oddities.common.content.atlas.AtlasCompatibleItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CompassItem.class)
public class CompassItemMixin implements AtlasCompatibleItem {
    @Override
    public void playSelectSound(@NonNull Player player, boolean isSuccess) {
        player.playSound(isSuccess ? SoundEvents.LODESTONE_COMPASS_LOCK : SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF);
    }
}
