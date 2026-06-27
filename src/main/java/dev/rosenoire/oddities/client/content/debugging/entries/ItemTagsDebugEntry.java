package dev.rosenoire.oddities.client.content.debugging.entries;

import dev.rosenoire.oddities.client.index.AllDebugEntries;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class ItemTagsDebugEntry implements DebugScreenEntry {
    @Override
    public void display(
            @NonNull DebugScreenDisplayer displayer,
            @Nullable Level serverOrClientLevel,
            @Nullable LevelChunk clientChunk,
            @Nullable LevelChunk serverChunk
    ) {
    }

    public record TooltipCallback() implements ItemTooltipCallback {
        @Override
        public void getTooltip(
                @NonNull ItemStack stack,
                Item.@NonNull TooltipContext tooltipContext,
                @NonNull TooltipFlag tooltipFlag,
                @NonNull List<Component> lines
        ) {
            if (!AllDebugEntries.isVisible(AllDebugEntries.ITEM_TAGS)) {
                return;
            }

            var tags = stack
                    .tags()
                    .sorted(Comparator.comparing(tagKey -> tagKey.location().toString()))
                    .toList();

            if (tags.isEmpty()) return;

            lines.add(Component.empty());
            lines.add(Component.literal("Item Tags:").withStyle(ChatFormatting.LIGHT_PURPLE));

            for (var tag : tags) {
                lines.add(Component.literal(" §8-> §7" + tag.location()));
            }
        }
    }
}
