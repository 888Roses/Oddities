package dev.rosenoire.oddities.client.index;

import dev.rosenoire.oddities.client.content.ruler.RulerRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public interface AllClientCallbacks {
    static void register() {
        ClientTickEvents.END_LEVEL_TICK.register(new RulerRenderer());
    }
}
