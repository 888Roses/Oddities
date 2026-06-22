package dev.rosenoire.oddities.mixin.map;

import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Shadow protected abstract void synchronizeSpecialItemUpdates(ItemStack itemStack);

    @Inject(method = "synchronizeSpecialItemUpdates", at = @At("HEAD"))
    private void synchronizeSpecialItemUpdates$updateItemsInsideAtlas(ItemStack itemStack, CallbackInfo ci) {
        Optional.ofNullable(itemStack.get(AllComponents.ATLAS))
                .map(AtlasComponent::items)
                .ifPresent(items -> items.forEach(this::synchronizeSpecialItemUpdates));
    }
}
