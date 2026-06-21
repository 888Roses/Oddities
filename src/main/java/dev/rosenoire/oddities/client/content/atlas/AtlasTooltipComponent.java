package dev.rosenoire.oddities.client.content.atlas;

import dev.rosenoire.oddities.api.Language;
import dev.rosenoire.oddities.common.content.atlas.AtlasTooltipData;
import dev.rosenoire.oddities.common.index.AllItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import static net.minecraft.resources.Identifier.withDefaultNamespace;

public record AtlasTooltipComponent(@NonNull AtlasTooltipData data) implements ClientTooltipComponent {
    private static final Identifier PROGRESSBAR_BORDER_SPRITE = withDefaultNamespace("container/bundle/bundle_progressbar_border");
    private static final Identifier PROGRESSBAR_FILL_SPRITE = withDefaultNamespace("container/bundle/bundle_progressbar_fill");
    private static final Identifier PROGRESSBAR_FULL_SPRITE = withDefaultNamespace("container/bundle/bundle_progressbar_full");

    private static final @NonNull Component DESCRIPTION = Component
            .translatable(Language.key(AllItems.ATLAS, ".description"))
            .withStyle(ChatFormatting.GRAY);
    private static final Component PROGRESSBAR_TEXT_FULL = Component
            .translatable("item.minecraft.bundle.full");
    private static final Component PROGRESSBAR_TEXT_EMPTY = Component
            .translatable("item.minecraft.bundle.empty");

    private static final int MAX_WIDTH = 96;
    private static final int PROGRESSBAR_PADDING = 2;
    private static final int PROGRESSBAR_HEIGHT = 13;
    private static final int PROGRESSBAR_MARGIN = 4;

    @Override
    public int getHeight(@NonNull Font font) {
        var height = this.getDescriptionHeight(font) + PROGRESSBAR_HEIGHT + 2 * PROGRESSBAR_MARGIN;

        var selection = this.data().component().optionalSelectedItem();
        if (selection.isPresent()) {
            height += PROGRESSBAR_MARGIN + font.wordWrapHeight(this.getSelectionText(selection.get()), MAX_WIDTH);
        }

        return height;
    }

    @Override
    public int getWidth(@NonNull Font font) {
        return MAX_WIDTH;
    }

    @Override
    public void extractImage(@NonNull Font font, int x, int y, int w, int h, @NonNull GuiGraphicsExtractor graphics) {
        graphics.textWithWordWrap(font, DESCRIPTION, x, y, MAX_WIDTH, 0xFFffffff);
        y += this.getDescriptionHeight(font) + PROGRESSBAR_MARGIN;

        this.extractProgressbar(font, graphics, x, y);
        y += PROGRESSBAR_HEIGHT + PROGRESSBAR_MARGIN;

        final var finalY = y;
        this.data().component()
                .optionalSelectedItem()
                .map(this::getSelectionText)
                .ifPresent(text -> graphics.textWithWordWrap(font, text, x, finalY, MAX_WIDTH, 0xFFffffff));
    }

    private @NonNull Component getSelectionText(@NonNull ItemStack selectedStack) {
        var itemName = selectedStack.getStyledHoverName();
        var color = itemName.getStyle().getColor();
        // If no styled colour or if the colour is white, make it grey. This is so that unstyled colour names are grey
        // instead of being white by default, because white looks yucky.
        if (color == null || ARGB.opaque(color.getValue()) == 0xFFffffff) {
            itemName = itemName.copy().withStyle(ChatFormatting.GRAY);
        }

        return Component.translatable(Language.key(AllItems.ATLAS, ".description.selection"), itemName)
                .withStyle(ChatFormatting.DARK_GRAY);
    }

    private int getDescriptionHeight(@NonNull Font font) {
        return font.wordWrapHeight(DESCRIPTION, MAX_WIDTH);
    }

    private void extractProgressbar(@NonNull Font font, @NonNull GuiGraphicsExtractor graphics, int x, int y) {
        var texture = this.data().component().isFull() ? PROGRESSBAR_FULL_SPRITE : PROGRESSBAR_FILL_SPRITE;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, texture, x + 1, y, this.progressbarFill(), PROGRESSBAR_HEIGHT);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PROGRESSBAR_BORDER_SPRITE, x, y, MAX_WIDTH, PROGRESSBAR_HEIGHT);

        graphics.centeredText(font, this.progressbarText(), x + MAX_WIDTH / 2, y + 3, -1);
    }

    private int progressbarFill() {
        var width = MAX_WIDTH - PROGRESSBAR_PADDING;
        return Mth.clamp((int) Math.ceil(this.data().component().getDelta() * width), 0, width);
    }

    private @NonNull Component progressbarText() {
        var component = this.data().component();

        if (component.isEmpty()) return PROGRESSBAR_TEXT_EMPTY;
        if (component.isFull()) return PROGRESSBAR_TEXT_FULL;

        return Component.literal(component.count() + "/" + component.capacity());
    }
}
