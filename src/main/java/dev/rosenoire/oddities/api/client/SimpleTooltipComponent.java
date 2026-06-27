package dev.rosenoire.oddities.api.client;

import dev.rosenoire.oddities.api.Language;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public interface SimpleTooltipComponent<T extends TooltipComponent> extends ClientTooltipComponent {
    int MAX_WIDTH = 96;

    @NonNull Item item();

    default @NonNull Component description() {
        return Component.translatable(Language.key(this.item(), ".description")).withStyle(ChatFormatting.GRAY);
    }

    @Override
    default int getHeight(@NonNull Font font) {
        return font.wordWrapHeight(this.description(), MAX_WIDTH) + 2;
    }

    @Override
    default int getWidth(@NonNull Font font) {
        return MAX_WIDTH;
    }

    @Override
    default void extractImage(@NonNull Font font, int x, int y, int w, int h, @NonNull GuiGraphicsExtractor graphics) {
        graphics.textWithWordWrap(font, this.description(), x, y, MAX_WIDTH, 0xFFffffff);
    }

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
