package dev.rosenoire.oddities.client.content.atlas;

import dev.rosenoire.oddities.common.content.atlas.component.AtlasComponent;
import dev.rosenoire.oddities.common.index.AllComponents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class AtlasHudElement implements HudElement {
    private static final int ITEM_PREVIEW_MARGIN_TOP = 45;
    private static final int ITEM_PREVIEW_SIZE = 16;

    private static final Identifier MINIMAP_BACKGROUND = Identifier.withDefaultNamespace("container/cartography_table/map");
    private static final int MINIMAP_MARGIN = 8;
    private static final int MINIMAP_BACKGROUND_SIZE = 108;
    private static final int MINIMAP_MAP_MARGIN = 6;
    private static final float MINIMAP_MAP_SCALE = 0.75F;

    private final @NonNull MapRenderState mapRenderState = new MapRenderState();

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, @NonNull DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();
        var localPlayer = minecraft.player;

        if (localPlayer == null || localPlayer.isSpectator()) {
            return;
        }

        var deltaTime = deltaTracker.getGameTimeDeltaPartialTick(true);

        var inventory = localPlayer.getInventory();
        for (var i = 0; i < 9; i++) {
            var itemStack = inventory.getItem(i);
            Optional.of(itemStack)
                    .map(stack -> stack.get(AllComponents.ATLAS))
                    .ifPresent(component -> this.extractComponent(graphics, itemStack, component, deltaTime));
        }
    }

    private void extractComponent(
            @NonNull GuiGraphicsExtractor graphics,
            @NonNull ItemStack itemStack,
            @NonNull AtlasComponent component,
            float deltaTime
    ) {
        component.optionalSelectedItem().ifPresent(selectedItem -> {
            if (selectedItem.is(Items.FILLED_MAP)) {
                this.extractMapComponentBehaviour(graphics, itemStack, component, selectedItem, deltaTime);
                return;
            }

            this.extractDefaultComponentBehaviour(graphics, itemStack, component, selectedItem, deltaTime);
        });
    }

    private void extractMapComponentBehaviour(
            @NonNull GuiGraphicsExtractor graphics,
            @NonNull ItemStack itemStack,
            @NonNull AtlasComponent component,
            @NonNull ItemStack selectedItem,
            float deltaTime
    ) {
        var minecraft = Minecraft.getInstance();

        var level = minecraft.level;
        if (level == null) return;

        var id = selectedItem.get(DataComponents.MAP_ID);
        if (id == null) return;

        var data = MapItem.getSavedData(id, level);

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED, MINIMAP_BACKGROUND,
                MINIMAP_MARGIN, MINIMAP_MARGIN,
                MINIMAP_BACKGROUND_SIZE, MINIMAP_BACKGROUND_SIZE
        );

        var mapMargin = MINIMAP_MARGIN + MINIMAP_MAP_MARGIN;
        this.extractMap(graphics, id, data, this.mapRenderState, mapMargin, mapMargin, MINIMAP_MAP_SCALE);
    }

    private void extractMap(
            @NonNull GuiGraphicsExtractor graphics,
            @Nullable MapId id,
            @Nullable MapItemSavedData data,
            @NonNull MapRenderState renderState,
            int x, int y,
            float scale
    ) {
        if (id != null && data != null) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(scale, scale);

            var minecraft = Minecraft.getInstance();
            var mapRenderer = minecraft.getMapRenderer();
            mapRenderer.extractRenderState(id, data, renderState);

            map(graphics, renderState);

            graphics.pose().popMatrix();
        }
    }

    private static void map(@NonNull GuiGraphicsExtractor graphics, @NonNull MapRenderState mapRenderState) {
        var minecraft = Minecraft.getInstance();
        var textureManager = minecraft.getTextureManager();
        var pose = graphics.pose();

        var textureIdentifier = mapRenderState.texture;
        if (textureIdentifier == null) return;
        var texture = textureManager.getTexture(textureIdentifier);


        graphics.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler()),
                new Matrix3x2f(pose),
                0, 0, 128, 128, 0, 1, 0, 1, -1,
                graphics.scissorStack.peek()
        ));

        for (var decoration : mapRenderState.decorations) {
            pose.pushMatrix();

            pose.translate(decoration.x / 2.0F + 64.0F, decoration.y / 2.0F + 64.0F);
            pose.rotate((float) (Math.PI / 180.0) * decoration.rot * 360.0F / 16.0F);
            pose.scale(4.0F, 4.0F);
            pose.translate(-0.125F, 0.125F);

            TextureAtlasSprite atlasSprite = decoration.atlasSprite;
            if (atlasSprite != null) {
                AbstractTexture decorationTexture = textureManager.getTexture(atlasSprite.atlasLocation());

                graphics.guiRenderState.addGuiElement(new BlitRenderState(
                        RenderPipelines.GUI_TEXTURED,
                        TextureSetup.singleTexture(decorationTexture.getTextureView(), decorationTexture.getSampler()),
                        new Matrix3x2f(pose),
                        -1, -1, 1, 1,
                        atlasSprite.getU0(), atlasSprite.getU1(), atlasSprite.getV1(), atlasSprite.getV0(),
                        -1,
                        graphics.scissorStack.peek()
                ));
            }

            pose.popMatrix();

            if (decoration.name != null) {
                var font = minecraft.font;
                var width = (float) font.width(decoration.name);
                var scale = Mth.clamp(25.0F / width, 0.0F, 6.0F / 9.0F);

                pose.pushMatrix();

                var translationX = decoration.x / 2.0F + 64.0F - width * scale / 2.0F;
                var translationY = decoration.y / 2.0F + 64.0F + 4.0F;

                pose.translate(translationX, translationY);
                pose.scale(scale, scale);

                graphics.textWithBackdrop(font, decoration.name, 0, 0, (int)width, -1);

                pose.popMatrix();
            }
        }
    }

    private void extractDefaultComponentBehaviour(
            @NonNull GuiGraphicsExtractor graphics,
            @NonNull ItemStack itemStack,
            @NonNull AtlasComponent component,
            @NonNull ItemStack selectedItem,
            float deltaTime
    ) {
        var centerX = graphics.guiWidth() / 2;
        var centerY = graphics.guiHeight() / 2;

        graphics.item(selectedItem, centerX - ITEM_PREVIEW_SIZE / 2, centerY + ITEM_PREVIEW_MARGIN_TOP - ITEM_PREVIEW_SIZE / 2);
    }
}
