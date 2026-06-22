package dev.rosenoire.oddities.common.content.atlas;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface AtlasCompatibleItem {
    default void tickInAtlas(
            @NonNull ItemStack atlasItemStack,
            @NonNull ItemStack itemStack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot atlasSlot
    ) {
    }

    default void playSelectSound(@NonNull Player player, boolean isSuccess) {
        playGenericSelectSound(player, isSuccess);
    }

    default void playInsertSound(@NonNull Player player, boolean isSuccess) {
        playGenericInsertSound(player, isSuccess);
    }

    default void playRemoveSound(@NonNull Player player) {
        playGenericRemoveSound(player);
    }

    static void playGenericRemoveSound(@NonNull Player player) {
        player.playSound(SoundEvents.CHISELED_BOOKSHELF_PICKUP);
    }

    static void playGenericInsertSound(@NonNull Player player, boolean isSuccess) {
        player.playSound(isSuccess ? SoundEvents.BUNDLE_INSERT : SoundEvents.BUNDLE_INSERT_FAIL);
    }

    static void playGenericSelectSound(@NonNull Player player, boolean isSuccess) {
        player.playSound(isSuccess ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.CHISELED_BOOKSHELF_INSERT);
    }
}
