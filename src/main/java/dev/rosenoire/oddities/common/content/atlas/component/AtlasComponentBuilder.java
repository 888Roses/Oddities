package dev.rosenoire.oddities.common.content.atlas.component;

import dev.rosenoire.oddities.common.index.AllItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AtlasComponentBuilder {
    protected @NonNull List<ItemStack> items;
    protected int capacity;
    protected int index;

    AtlasComponentBuilder(@NonNull AtlasComponent component) {
        this.items = new ArrayList<>(component.items());
        this.capacity = component.capacity();
        this.index = component.index();
    }

    public @NonNull AtlasComponent build() {
        return new AtlasComponent(List.copyOf(this.items), this.capacity, this.index);
    }

    public boolean setIndex(int index) {
        return this.setIndexUnclamped(Math.clamp(index, 0, this.items.size() - 1));
    }

    public boolean setIndexUnclamped(int index) {
        if (this.isEmpty()) {
            this.index = 0;
            return false;
        }

        this.index = index;
        return true;
    }

    public boolean incrementIndex(int increment) {
        var previousIndex = this.index;
        var newIndex = this.index + increment;

        if (newIndex >= this.items.size()) newIndex = 0;
        if (newIndex < 0) newIndex = this.items.size() - 1;

        if (previousIndex == newIndex) {
            return false;
        }

        return this.setIndexUnclamped(newIndex);
    }

    public boolean tryInsert(@NonNull ItemStack itemStack, @NonNull LivingEntity owner) {
        if (itemStack.is(AllItemTags.COMPASS_ATLAS_INSERTABLE) && !this.isFull()) {
            this.items.add(itemStack.copyWithCount(1));
            itemStack.consume(1, owner);
            return true;
        }

        return false;
    }

    public boolean tryTransfer(@NonNull Slot slot, @NonNull Player player) {
        var item = slot.getItem();

        if (item.is(AllItemTags.COMPASS_ATLAS_INSERTABLE) && !this.isFull()) {
            return this.tryInsert(slot.safeTake(item.getCount(), 1, player), player);
        }

        return false;
    }

    public @NonNull Optional<ItemStack> tryRemove() {
        if (this.isEmpty()) {
            return Optional.empty();
        }

        var itemStack = this.items.removeLast();
        return Optional.of(itemStack.copy());
    }

    protected int count() {
        return this.items.size();
    }

    protected boolean isFull() {
        return this.count() >= this.capacity;
    }

    protected boolean isEmpty() {
        return this.items.isEmpty();
    }

    public @NonNull Optional<ItemStack> selectedItem() {
        if (this.isEmpty() || (this.index < 0 || this.index >= this.items.size())) return Optional.empty();
        return Optional.of(this.items.get(this.index));
    }
}
