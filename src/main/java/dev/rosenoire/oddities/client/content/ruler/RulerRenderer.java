package dev.rosenoire.oddities.client.content.ruler;

import dev.rosenoire.oddities.api.math.Vec3Segment;
import dev.rosenoire.oddities.common.content.ruler.RulerPhase;
import dev.rosenoire.oddities.common.content.ruler.RulerProxy;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public record RulerRenderer() implements ClientTickEvents.EndLevelTick {
    public static final double STEP_SIZE = 0.25;
    public static final int MAX_TOKENS = 1000;

    public static final int SELECTING_COLOUR = 0xFFFFAA55;
    public static final int SELECTED_COLOUR = 0xFF55FF55;

    @Override
    public void onEndTick(@NonNull ClientLevel level) {
        if (RulerProxy.phase == RulerPhase.NOT_USING) {
            return;
        }

        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var hitResult = minecraft.hitResult;

        if (player == null || !(hitResult instanceof BlockHitResult blockHitResult)) {
            return;
        }

        var segment = switch (RulerProxy.phase) {
            case FIRST_SEGMENT_SET -> RulerProxy.segment.withSecond(blockHitResult.getBlockPos().getCenter());
            case SECOND_SEGMENT_SET -> RulerProxy.segment;
            case null,
                 default -> throw new IllegalStateException("RulerRenderer does not handle rendering this phase!");
        };

        var startPosition = segment.first();
        var targetPosition = segment.second();
        var direction = targetPosition.subtract(startPosition).normalize();

        var colour = RulerProxy.phase == RulerPhase.FIRST_SEGMENT_SET ? SELECTING_COLOUR : SELECTED_COLOUR;
        var segmentsColour = ARGB.color(0.5f, colour);

        var currentPosition = startPosition;
        var tokens = MAX_TOKENS;

        var positions = new ArrayList<Vec3>();
        positions.add(currentPosition);

        while (currentPosition.distanceTo(targetPosition) > STEP_SIZE && tokens > 0) {
            tokens--;
            currentPosition = currentPosition.add(direction.scale(STEP_SIZE));
            positions.add(currentPosition);
        }

        Gizmos.line(startPosition, targetPosition, colour, 2f);

        Gizmos.cuboid(AABB.ofSize(startPosition, 0.2, 0.2, 0.2), GizmoStyle.fill(ARGB.color(0.5f, colour))).setAlwaysOnTop();

        var gameRenderer = minecraft.gameRenderer;
        var camera = gameRenderer.getMainCamera();

        for (var i = 0; i < positions.size(); i++) {
            var pos = positions.get(i);

            var clipContext = new ClipContext(camera.position(), pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player);
            var clipResult = level.clip(clipContext);
            var isVisible = level.getBlockState(clipResult.getBlockPos()).isAir();

            if (isVisible && level.getRandom().nextFloat() < 0.05f) {
                level.addParticle(new DustParticleOptions(colour, 0.5f), pos.x(), pos.y(), pos.z(), 0, 0, 0);
            } else {
                if (i < positions.size() - 1 && i % 2 != 0) {
                    var o = (Util.getMillis() / 6000f) % (2 * STEP_SIZE);
                    var seg = new Vec3Segment(pos, positions.get(i + 1)).add(direction.scale(o));
                    Gizmos.line(seg.first(), seg.second(), segmentsColour, 2f).setAlwaysOnTop();
                }
            }
        }
    }
}
