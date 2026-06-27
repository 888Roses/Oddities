package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.Oddities;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.content.atlas.AtlasItem;
import dev.rosenoire.oddities.common.content.baby_bucket.BabyMobBucketItem;
import dev.rosenoire.oddities.common.content.ruler.RulerComponent;
import dev.rosenoire.oddities.common.content.ruler.RulerItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public interface AllItems {
    Item ATLAS = create(
            "atlas", AtlasItem::new,
            properties -> properties
                    .stacksTo(1)
                    .component(AllComponents.ATLAS, AtlasComponent.definition(16))
    );

    Item RULER = create(
            "ruler", RulerItem::new,
            properties -> properties
                    .stacksTo(1)
                    .component(AllComponents.RULER, new RulerComponent())
                    .sword(ToolMaterial.WOOD, 1f, -2)
    );

    Item BABY_SQUID_BUCKET = create(
            // TODO: Use a custom sound!
            "baby_squid_bucket",
            properties -> new BabyMobBucketItem(
                    EntityType.SQUID,
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    properties
            ),
            properties -> properties
                    .stacksTo(1)
                    .component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
    );

    Item BABY_GLOW_SQUID_BUCKET = create(
            // TODO: Use a custom sound!
            "baby_glow_squid_bucket",
            properties -> new BabyMobBucketItem(
                    EntityType.GLOW_SQUID,
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    properties
            ),
            properties -> properties
                    .stacksTo(1)
                    .component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
    );

    Item BABY_DOLPHIN_BUCKET = create(
            // TODO: Use a custom sound!
            "baby_dolphin_bucket",
            properties -> new BabyMobBucketItem(
                    EntityType.DOLPHIN,
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_AXOLOTL,
                    properties
            ),
            properties -> properties
                    .stacksTo(1)
                    .component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
    );

    static void register() {
    }

    private static <I extends Item> @NonNull I create(
            @NonNull String name,
            @NonNull Function<Item.Properties, I> factory,
            Item.@NonNull Properties properties
    ) {
        var resourceKey = Oddities.resourceKey(Registries.ITEM, name);
        properties.setId(resourceKey);
        return Registry.register(BuiltInRegistries.ITEM, resourceKey, factory.apply(properties));
    }

    private static <I extends Item> @NonNull I create(
            @NonNull String name,
            @NonNull Function<Item.Properties, I> factory,
            @NonNull UnaryOperator<Item.Properties> propertyBuilder
    ) {
        return create(name, factory, propertyBuilder.apply(new Item.Properties()));
    }
}
