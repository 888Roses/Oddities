package dev.rosenoire.oddities.mixin.map;

import com.llamalad7.mixinextras.sugar.Local;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponentBuilder;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Shadow
    protected abstract void synchronizeSpecialItemUpdates(ItemStack itemStack);

    @Inject(
            method = "doTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private void doTick$updateAtlasIndex(CallbackInfo ci, @Local(ordinal = 0) int i) {
        if (Inventory.isHotbarSlot(i)) {
            return;
        }

        var player = (ServerPlayer) (Object) this;
        var stack = player.getInventory().getItem(i);
        if (!stack.isEmpty()) {
            Optional.ofNullable(stack.get(AllComponents.ATLAS))
                    .map(AtlasComponent::builder)
                    .map(builder -> {
                        builder.setIndexUnclamped(-1);
                        return builder;
                    })
                    .map(AtlasComponentBuilder::build)
                    .ifPresent(component -> stack.set(AllComponents.ATLAS, component));
        }
    }

    @Inject(method = "synchronizeSpecialItemUpdates", at = @At("HEAD"))
    private void synchronizeSpecialItemUpdates$updateItemsInsideAtlas(ItemStack itemStack, CallbackInfo ci) {
        Optional.ofNullable(itemStack.get(AllComponents.ATLAS))
                .map(AtlasComponent::items)
                .ifPresent(items -> items.forEach(this::synchronizeSpecialItemUpdates));
    }
}
