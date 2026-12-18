package dev.hondey.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

public final class HondeyHud {
    private enum DragTarget { NONE, WATERMARK, POTIONS }
    private static DragTarget dragging = DragTarget.NONE;
    private HondeyHud() {}

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(HondeyVisualsClient.MOD_ID, "overlay"), HondeyHud::render);
    }

    private static void render(GuiGraphics g, net.minecraft.client.DeltaTracker delta) {
        HondeyConfig c = HondeyConfig.get();
        Minecraft mc = Minecraft.getInstance();
        if (!c.hudEnabled || mc.player == null || mc.options.hideGui) return;

        if (c.hudWatermark) {
            String text = "HONDEY  |  0.2.0";
            int w = mc.font.width(text) + 16;
            g.fill(c.watermarkX, c.watermarkY, c.watermarkX + w, c.watermarkY + 20, 0xB8141022);
            g.fill(c.watermarkX, c.watermarkY, c.watermarkX + 2, c.watermarkY + 20, 0xFFB77CFF);
            g.drawString(mc.font, text, c.watermarkX + 8, c.watermarkY + 6, 0xFFE9DDF7, false);
        }

        if (c.hudPotionStatus) {
            int x = c.potionX, y = c.potionY;
            int count = mc.player.getActiveEffects().size();
            int rows = Math.max(1, count);
            int panelW = 176, panelH = 22 + rows * 12;
            g.fill(x, y, x + panelW, y + panelH, 0xB8141022);
            g.fill(x, y, x + panelW, y + 2, 0xFF35D6FF);
            g.drawString(mc.font, "POTION STATUS", x + 8, y + 7, 0xFFB77CFF, false);
            int lineY = y + 22;
            if (count == 0) {
                g.drawString(mc.font, "No active effects", x + 8, lineY, 0xFFBDB4C9, false);
            } else {
                for (MobEffectInstance effect : mc.player.getActiveEffects()) {
                    String name = net.minecraft.network.chat.Component.translatable(effect.getDescriptionId()).getString();
                    int level = effect.getAmplifier() + 1;
                    String duration = formatDuration(effect.getDuration());
                    g.drawString(mc.font, name + " " + level + "  " + duration,
                            x + 8, lineY, 0xFFE9DDF7, false);
                    lineY += 12;
                }
            }
        }
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0 || ticks == Integer.MAX_VALUE) return "∞";
        int seconds = ticks / 20;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    public static boolean beginDrag(double mouseX, double mouseY) {
        HondeyConfig c = HondeyConfig.get();
        if (c.hudWatermark && mouseX >= c.watermarkX && mouseX <= c.watermarkX + 180
                && mouseY >= c.watermarkY && mouseY <= c.watermarkY + 24) {
            dragging = DragTarget.WATERMARK;
            return true;
        }
        if (c.hudPotionStatus && mouseX >= c.potionX && mouseX <= c.potionX + 190
                && mouseY >= c.potionY && mouseY <= c.potionY + 180) {
            dragging = DragTarget.POTIONS;
            return true;
        }
        return false;
    }

    public static boolean isDragging() { return dragging != DragTarget.NONE; }

    public static void dragTo(double mouseX, double mouseY) {
        HondeyConfig c = HondeyConfig.get();
        int x = Math.max(0, (int) mouseX), y = Math.max(0, (int) mouseY);
        if (dragging == DragTarget.WATERMARK) { c.watermarkX = x; c.watermarkY = y; }
        if (dragging == DragTarget.POTIONS) { c.potionX = x; c.potionY = y; }
    }

    public static void endDrag() {
        if (dragging != DragTarget.NONE) HondeyConfig.save();
        dragging = DragTarget.NONE;
    }
}
