package dev.rosenoire.oddities.client.index;

import dev.rosenoire.oddities.common.index.AllItems;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public interface AllItemCategories {
    static void register() {
        createFor(CreativeModeTabs.TOOLS_AND_UTILITIES, output -> {
            output.insertBefore(Items.FISHING_ROD, AllItems.RULER);
            output.insertBefore(Items.BUNDLE, AllItems.ATLAS);

            output.insertBefore(Items.TADPOLE_BUCKET, AllItems.BABY_SQUID_BUCKET, AllItems.BABY_GLOW_SQUID_BUCKET, AllItems.BABY_DOLPHIN_BUCKET);
        });
    }

    private static void createFor(
            @NonNull ResourceKey<CreativeModeTab> creativeModeTab,
            CreativeModeTabEvents.@NonNull ModifyOutput event
    ) {
        CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(event);
    }
}
