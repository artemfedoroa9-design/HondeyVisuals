package dev.hondey.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HondeyHitboxRenderer {
    private static final double MAX_DISTANCE_SQUARED = 64.0 * 64.0;
    private HondeyHitboxRenderer() {}

    public static void render(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        HondeyConfig c = HondeyConfig.get();
        if (!c.hitboxEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        float width = Math.max(1.0f, Math.min(5.0f, c.hitboxThickness));
        try (var collector = context.worldRenderer().collectPerFrameGizmos()) {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (!entity.isAlive() || entity == mc.player) continue;
                if (entity.distanceToSqr(mc.player) > MAX_DISTANCE_SQUARED) continue;

                boolean hovered = mc.crosshairPickEntity == entity;
                int stroke = hovered ? c.hitboxHoverColor : c.hitboxColor;
                int fill = hovered ? c.hitboxHoverFillColor : c.hitboxFillColor;
                fill = withAlpha(fill, c.hitboxOpacity);
                Gizmos.cuboid(entity.getBoundingBox(), GizmoStyle.filledAndStroked(stroke, width, fill));

                if (c.hitboxEyeLine) {
                    AABB box = entity.getBoundingBox();
                    double y = entity.getEyeY();
                    Vec3 a = new Vec3(box.minX, y, box.minZ);
                    Vec3 b = new Vec3(box.maxX, y, box.minZ);
                    Vec3 d = new Vec3(box.minX, y, box.maxZ);
                    Vec3 e = new Vec3(box.maxX, y, box.maxZ);
                    Gizmos.line(a, b, stroke, width);
                    Gizmos.line(b, e, stroke, width);
                    Gizmos.line(e, d, stroke, width);
                    Gizmos.line(d, a, stroke, width);
                }
            }
        }
    }

    private static int withAlpha(int argb, float opacity) {
        int original = (argb >>> 24) & 255;
        int alpha = Math.max(0, Math.min(255, Math.round(original * opacity)));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
