package dev.hondey.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Uses Minecraft 1.21.11's Gizmos debug-render API.
 */
public final class HondeyHitboxRenderer {
    private static final double MAX_DISTANCE_SQUARED = 64.0 * 64.0;

    private HondeyHitboxRenderer() {}

    public static void render(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        HondeyConfig config = HondeyConfig.get();
        if (!config.hitboxEnabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        int color = withAlpha(config.hitboxColor, config.hitboxOpacity);
        float width = Math.max(1.0f, Math.min(5.0f, config.hitboxThickness));

        try (var collector = context.worldRenderer().collectPerFrameGizmos()) {
            for (Entity entity : client.level.entitiesForRendering()) {
                if (!entity.isAlive() || entity == client.player) continue;
                if (entity.distanceToSqr(client.player) > MAX_DISTANCE_SQUARED) continue;

                AABB box = entity.getBoundingBox();
                Gizmos.cuboid(box, GizmoStyle.stroke(color, width));

                if (config.hitboxEyeLine) {
                    double y = entity.getEyeY();
                    Vec3 a = new Vec3(box.minX, y, box.minZ);
                    Vec3 b = new Vec3(box.maxX, y, box.minZ);
                    Vec3 c = new Vec3(box.maxX, y, box.maxZ);
                    Vec3 d = new Vec3(box.minX, y, box.maxZ);
                    Gizmos.line(a, b, color, width);
                    Gizmos.line(b, c, color, width);
                    Gizmos.line(c, d, color, width);
                    Gizmos.line(d, a, color, width);
                }
            }
        }
    }

    private static int withAlpha(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0f)));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
