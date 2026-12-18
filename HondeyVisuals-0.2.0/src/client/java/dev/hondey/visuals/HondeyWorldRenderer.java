package dev.hondey.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/**
 * Procedural star points and aurora ribbons, submitted through the 1.21.11 Gizmos API.
 */
public final class HondeyWorldRenderer {
    private HondeyWorldRenderer() {}

    public static void render(WorldRenderContext context) {
        HondeyConfig config = HondeyConfig.get();
        if (!config.worldEnabled || (!config.worldStars && !config.worldAurora)) return;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        Vec3 camera = client.gameRenderer.getMainCamera().position();

        try (var collector = context.worldRenderer().collectPerFrameGizmos()) {
            if (config.worldStars) {
                renderStars(camera, Math.max(20, Math.min(220, config.worldStarCount)));
            }
            if (config.worldAurora) {
                renderAurora(camera);
            }
        }
    }

    private static void renderStars(Vec3 camera, int count) {
        Random random = new Random(0x484F4E444559L);
        for (int i = 0; i < count; i++) {
            double x = camera.x + random.nextDouble() * 180.0 - 90.0;
            double y = camera.y + 38.0 + random.nextDouble() * 58.0;
            double z = camera.z + random.nextDouble() * 180.0 - 90.0;
            float size = 1.2f + random.nextFloat() * 1.8f;
            int brightness = 175 + random.nextInt(81);
            int blue = Math.min(255, brightness + 20);
            int color = 0xFF000000 | (brightness << 16) | (brightness << 8) | blue;
            Gizmos.point(new Vec3(x, y, z), color, size);
        }
    }

    private static void renderAurora(Vec3 camera) {
        for (int ribbon = 0; ribbon < 2; ribbon++) {
            double zBase = camera.z + (ribbon == 0 ? -34.0 : 28.0);
            for (int i = 0; i < 54; i++) {
                double x1 = camera.x - 62.0 + i * 2.3;
                double x2 = x1 + 2.3;
                double wave1 = Math.sin(i * 0.19 + ribbon * 1.7) * 5.0
                        + Math.sin(i * 0.07 + ribbon) * 3.0;
                double wave2 = Math.sin((i + 1) * 0.19 + ribbon * 1.7) * 5.0
                        + Math.sin((i + 1) * 0.07 + ribbon) * 3.0;
                double y1 = camera.y + 52.0 + wave1 + ribbon * 5.0;
                double y2 = camera.y + 52.0 + wave2 + ribbon * 5.0;
                double z1 = zBase + Math.sin(i * 0.12 + ribbon) * 4.0;
                double z2 = zBase + Math.sin((i + 1) * 0.12 + ribbon) * 4.0;
                float t = i / 53.0f;
                int red = Math.round(50 + 70 * t);
                int green = Math.round(220 - 30 * t);
                int blue = 245;
                int color = 0xD0000000 | (red << 16) | (green << 8) | blue;
                Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), color, 3.0f);
            }
        }
    }
}
