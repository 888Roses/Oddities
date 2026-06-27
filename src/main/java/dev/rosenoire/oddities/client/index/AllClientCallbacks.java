package dev.rosenoire.oddities.client.index;

import dev.rosenoire.oddities.client.content.debugging.entries.ItemTagsDebugEntry;
import dev.rosenoire.oddities.client.content.ruler.RulerRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public interface AllClientCallbacks {
    static void register() {
        ClientTickEvents.END_LEVEL_TICK.register(new RulerRenderer());
        ItemTooltipCallback.EVENT.register(new ItemTagsDebugEntry.TooltipCallback());
    }
}
