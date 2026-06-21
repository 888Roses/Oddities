package dev.rosenoire.oddities.common.content.atlas;

import dev.rosenoire.oddities.api.Language;
import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.index.AllComponents;
import dev.rosenoire.oddities.common.index.AllItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class AtlasItem extends Item {
    private static final int PROGRESSBAR_COLOR_FULL = ARGB.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);
    private static final int PROGRESSBAR_COLOR = ARGB.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);

    public AtlasItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(@NonNull ItemStack itemStack) {
        return Optional
                .ofNullable(itemStack.get(AllComponents.ATLAS))
                .map(component -> new AtlasTooltipData(itemStack, component));
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            @NonNull ItemStack self,
            @NonNull ItemStack other,
            @NonNull Slot slot,
            @NonNull ClickAction clickAction,
            @NonNull Player player,
            @NonNull SlotAccess carriedItem
    ) {
        // Normal click on the item.
        if (other.isEmpty() && clickAction == ClickAction.PRIMARY) return false;

        var component = self.get(AllComponents.ATLAS);
        if (component == null) return false;

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            var mutable = component.builder();

            if (slot.allowModification(player) && mutable.tryInsert(other, player)) this.playInsertSound(player);
            else this.playInsertFailSound(player);

            self.set(AllComponents.ATLAS, mutable.build());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            var mutable = component.builder();

            if (slot.allowModification(player)) {
                var removed = mutable.tryRemove();

                if (removed.isPresent()) {
                    this.playRemoveOneSound(player);
                    carriedItem.set(removed.get());
                }
            }

            self.set(AllComponents.ATLAS, mutable.build());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }

        return false;
    }

    @Override
    public boolean overrideStackedOnOther(
            @NonNull ItemStack self,
            @NonNull Slot slot,
            @NonNull ClickAction clickAction,
            @NonNull Player player
    ) {
        var component = self.get(AllComponents.ATLAS);
        if (component == null) return false;

        var other = slot.getItem();
        var mutable = component.builder();

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (mutable.tryTransfer(slot, player)) this.playInsertSound(player);
            else this.playInsertFailSound(player);

            self.set(AllComponents.ATLAS, mutable.build());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        } else if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            var removed = mutable.tryRemove();

            if (removed.isPresent()) {
                var remainder = slot.safeInsert(removed.get());

                if (remainder.getCount() > 0) mutable.tryInsert(remainder, player);
                else this.playRemoveOneSound(player);
            }

            self.set(AllComponents.ATLAS, mutable.build());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }

        return false;
    }

    @Override
    public boolean isBarVisible(@NonNull ItemStack stack) {
        return Optional.ofNullable(stack.get(AllComponents.ATLAS))
                .map(component -> !component.isEmpty())
                .orElse(false);
    }

    @Override
    public int getBarColor(@NonNull ItemStack stack) {
        return Optional.ofNullable(stack.get(AllComponents.ATLAS))
                .map(AtlasComponent::isFull)
                .orElse(false)
                ? PROGRESSBAR_COLOR_FULL
                : PROGRESSBAR_COLOR;
    }

    @Override
    public int getBarWidth(@NonNull ItemStack stack) {
        var delta = Optional.ofNullable(stack.get(AllComponents.ATLAS))
                .map(AtlasComponent::getDelta)
                .orElse(0f);

        return Math.clamp(1 + (int) Math.ceil(delta * 12), 0, 13);
    }

    @Override
    public @NonNull InteractionResult use(
            @NonNull Level level,
            @NonNull Player player,
            @NonNull InteractionHand hand
    ) {
        return Optional.of(player.getItemInHand(hand))
                .map(item -> item.get(AllComponents.ATLAS))
                .map(component -> this.useWithComponent(level, player, hand, component))
                .orElse(super.use(level, player, hand));
    }

    private @NonNull InteractionResult useWithComponent(
            @NonNull Level level,
            @NonNull Player player,
            @NonNull InteractionHand hand,
            @NonNull AtlasComponent component
    ) {
        var mutable = component.builder();

        var isSuccess = mutable.incrementIndex(player.isCrouching() ? -1 : 1);

        if (isSuccess) this.playSelectSound(player);
        else this.playSelectFailSound(player);

        mutable.selectedItem().ifPresent(selectedItem -> player.sendOverlayMessage(Component.translatable(
                Language.key(AllItems.ATLAS, ".description.selection"),
                selectedItem.getStyledHoverName()
        ).withStyle(ChatFormatting.GRAY)));

        var itemStack = player.getItemInHand(hand);
        itemStack.set(AllComponents.ATLAS, mutable.build());
        player.setItemInHand(hand, itemStack);

        return isSuccess ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override
    public void inventoryTick(
            @NonNull ItemStack itemStack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot slot
    ) {
        super.inventoryTick(itemStack, level, owner, slot);

        Optional.ofNullable(itemStack.get(AllComponents.ATLAS))
                .ifPresent(component -> component
                        .items()
                        .forEach(containedStack -> {
                                    if (containedStack.getItem() instanceof AtlasCompatibleItem atlasCompatibleItem) {
                                        atlasCompatibleItem.tickInAtlas(itemStack, containedStack, level, owner, slot);
                                    }
                                }
                        )
                );
    }

    private void playRemoveOneSound(@NonNull Player player) {
        // TODO: Custom sound!
        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE);
    }

    private void playInsertSound(@NonNull Player player) {
        // TODO: Custom sound!
        player.playSound(SoundEvents.BUNDLE_INSERT);
    }

    private void playInsertFailSound(@NonNull Player player) {
        // TODO: Custom sound!
        player.playSound(SoundEvents.BUNDLE_INSERT_FAIL);
    }

    private void playSelectSound(@NonNull Player player) {
        // TODO: Custom sound!
        player.playSound(SoundEvents.LODESTONE_COMPASS_LOCK);
    }

    private void playSelectFailSound(@NonNull Player player) {
        // TODO: Custom sound!
        player.playSound(SoundEvents.LODESTONE_BREAK);
    }

    private void broadcastChangesOnContainerMenu(@NonNull Player player) {
        //noinspection OptionalOfNullableMisuse
        Optional.ofNullable(player.containerMenu)
                .ifPresent(menu -> menu.slotsChanged(player.getInventory()));
    }
}
