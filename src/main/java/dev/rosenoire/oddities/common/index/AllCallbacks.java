package dev.rosenoire.oddities.common.index;

import dev.rosenoire.oddities.common.content.ruler.RulerProxy;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;

public interface AllCallbacks {
    static void register() {
        AttackBlockCallback.EVENT.register(RulerProxy.instance);
    }
}
