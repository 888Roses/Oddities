package dev.rosenoire.oddities.api.client;

import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public interface SimpleTooltipComponent {
    static <T extends TooltipComponent, C extends ClientTooltipComponent> void register(
            @NonNull Class<T> clazz,
            @NonNull Function<T, C> function
    ) {
        ClientTooltipComponentCallback.EVENT.register(SimpleTooltipComponent.create(clazz, function));
    }

    static <T extends TooltipComponent, C extends ClientTooltipComponent> @NonNull ClientTooltipComponentCallback create(
            @NonNull Class<T> clazz,
            @NonNull Function<T, C> function
    ) {
        return new ClientTooltipComponentCallback() {
            @Override
            public @Nullable ClientTooltipComponent getClientComponent(@NonNull TooltipComponent component) {
                if (clazz.isAssignableFrom(component.getClass())) {
                    //noinspection unchecked
                    return function.apply((T) component);
                }

                return null;
            }
        };
    }
}
