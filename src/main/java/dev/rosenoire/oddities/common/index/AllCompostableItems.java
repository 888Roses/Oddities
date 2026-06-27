package dev.rosenoire.oddities.common.index;

import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.minecraft.world.item.Items;

public interface AllCompostableItems {
    static void register() {
        CompostableRegistry.INSTANCE.add(Items.EGG, 0.33f);
    }
}
