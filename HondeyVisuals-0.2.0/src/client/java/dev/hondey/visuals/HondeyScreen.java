package dev.hondey.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A compact PvP-client style settings screen with a fixed sidebar and responsive content area. */
public final class HondeyScreen extends Screen {
    private int page;
    private static final String[] PAGES = {"Overview", "Hands", "Hitbox", "HUD", "World", "Settings"};
    private static final int PANEL = 0xF0141022;
    private static final int PANEL_LIGHT = 0xFF211832;
    private static final int ACCENT = 0xFFB77CFF;

    public HondeyScreen() { super(Component.literal("Hondey Visuals")); }

    @Override
    protected void init() {
        clearWidgets();
        int panelWidth = Math.min(560, this.width - 24);
        int panelHeight = Math.min(360, this.height - 24);
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;
        int sidebar = Math.min(132, Math.max(104, panelWidth / 4));
        int contentX = x + sidebar + 18;
        int contentWidth = panelWidth - sidebar - 34;
        int buttonWidth = Math.min(220, contentWidth);
        int top = y + 58;

        for (int i = 0; i < PAGES.length; i++) {
            final int selected = i;
            addRenderableWidget(Button.builder(Component.literal(PAGES[i]), b -> {
                page = selected;
                rebuildWidgets();
            }).bounds(x + 10, y + 48 + i * 31, sidebar - 20, 25).build());
        }

        int row = 0;
        switch (page) {
            case 0 -> {
                addToggle("Custom Hands", () -> HondeyConfig.get().handsEnabled,
                        v -> HondeyConfig.get().handsEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Custom Hitbox", () -> HondeyConfig.get().hitboxEnabled,
                        v -> HondeyConfig.get().hitboxEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("HUD Overlay", () -> HondeyConfig.get().hudEnabled,
                        v -> HondeyConfig.get().hudEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addText(contentX, top + row * 31 + 8, "Right Shift  /  Hondey Visuals 0.2");
            }
            case 1 -> {
                addToggle("Enable custom hands", () -> HondeyConfig.get().handsEnabled,
                        v -> HondeyConfig.get().handsEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addCycle("Pattern", new String[]{"gradient", "checker", "flame", "runes"},
                        () -> HondeyConfig.get().handsPattern, v -> HondeyConfig.get().handsPattern = v,
                        contentX, top + row++ * 31, buttonWidth);
                addCycle("Palette", new String[]{"Violet", "Cyan", "Pink", "White"},
                        () -> colorName(HondeyConfig.get().handsPrimary),
                        v -> HondeyConfig.get().handsPrimary = colorValue(v), contentX, top + row++ * 31, buttonWidth);
                addCycle("Hand scale", new String[]{"Small", "Normal", "Large"},
                        () -> scaleName(HondeyConfig.get().handsScale),
                        v -> HondeyConfig.get().handsScale = scaleValue(v), contentX, top + row++ * 31, buttonWidth);
                addText(contentX, top + row * 31 + 7, "Changes the first-person arm texture.");
            }
            case 2 -> {
                addToggle("Enable hitbox", () -> HondeyConfig.get().hitboxEnabled,
                        v -> HondeyConfig.get().hitboxEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Eye-height guide", () -> HondeyConfig.get().hitboxEyeLine,
                        v -> HondeyConfig.get().hitboxEyeLine = v, contentX, top + row++ * 31, buttonWidth);
                addCycle("Outline", new String[]{"Thin", "Normal", "Thick"},
                        () -> thicknessName(HondeyConfig.get().hitboxThickness),
                        v -> HondeyConfig.get().hitboxThickness = thicknessValue(v), contentX, top + row++ * 31, buttonWidth);
                addCycle("Outline color", new String[]{"Violet", "Cyan", "Pink", "White"},
                        () -> colorName(HondeyConfig.get().hitboxColor),
                        v -> HondeyConfig.get().hitboxColor = colorValue(v), contentX, top + row++ * 31, buttonWidth);
                addText(contentX, top + row * 31 + 7, "Fill: translucent purple. Hover: warm amber.");
            }
            case 3 -> {
                addToggle("Enable HUD", () -> HondeyConfig.get().hudEnabled,
                        v -> HondeyConfig.get().hudEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Potion Status", () -> HondeyConfig.get().hudPotionStatus,
                        v -> HondeyConfig.get().hudPotionStatus = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Watermark", () -> HondeyConfig.get().hudWatermark,
                        v -> HondeyConfig.get().hudWatermark = v, contentX, top + row++ * 31, buttonWidth);
                addText(contentX, top + row * 31 + 7, "Open chat and drag a HUD panel to move it.");
            }
            case 4 -> {
                addToggle("Enable world effects", () -> HondeyConfig.get().worldEnabled,
                        v -> HondeyConfig.get().worldEnabled = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Stars", () -> HondeyConfig.get().worldStars,
                        v -> HondeyConfig.get().worldStars = v, contentX, top + row++ * 31, buttonWidth);
                addToggle("Aurora", () -> HondeyConfig.get().worldAurora,
                        v -> HondeyConfig.get().worldAurora = v, contentX, top + row++ * 31, buttonWidth);
                addText(contentX, top + row * 31 + 7, "World options are saved in your config.");
            }
            default -> {
                addText(contentX, top, "Config file:");
                addText(contentX, top + 24, "config/hondey-visuals.json");
                addText(contentX, top + 56, "Commands: .cfg save / .cfg load / .cfg dir");
            }
        }

        addRenderableWidget(Button.builder(Component.literal("Save"), b -> HondeyConfig.save())
                .bounds(x + sidebar + 18, y + panelHeight - 38, 84, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(x + panelWidth - 96, y + panelHeight - 38, 84, 22).build());
    }

    private interface BoolGetter { boolean get(); }
    private interface StringGetter { String get(); }

    private void addToggle(String name, BoolGetter getter, java.util.function.Consumer<Boolean> setter,
                           int x, int y, int width) {
        addRenderableWidget(Button.builder(label(name, getter.get()), b -> {
            boolean next = !getter.get(); setter.accept(next); b.setMessage(label(name, next)); HondeyConfig.save();
        }).bounds(x, y, width, 23).build());
    }

    private Component label(String name, boolean on) {
        return Component.literal(name + "   " + (on ? "ON" : "OFF"));
    }

    private void addCycle(String name, String[] values, StringGetter getter,
                          java.util.function.Consumer<String> setter, int x, int y, int width) {
        addRenderableWidget(Button.builder(Component.literal(name + "   ‹ " + getter.get() + " ›"), b -> {
            int index = 0;
            for (int i = 0; i < values.length; i++) if (values[i].equals(getter.get())) index = i;
            String next = values[(index + 1) % values.length]; setter.accept(next);
            b.setMessage(Component.literal(name + "   ‹ " + next + " ›")); HondeyConfig.save();
        }).bounds(x, y, width, 23).build());
    }

    private void addText(int x, int y, String value) {
        addRenderableWidget(Button.builder(Component.literal(value), b -> {})
                .bounds(x, y, Math.min(360, this.width - x - 12), 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xB9000000);
        int panelWidth = Math.min(560, width - 24), panelHeight = Math.min(360, height - 24);
        int x = (width - panelWidth) / 2, y = (height - panelHeight) / 2;
        int sidebar = Math.min(132, Math.max(104, panelWidth / 4));
        g.fill(x, y, x + panelWidth, y + panelHeight, PANEL);
        g.fill(x, y, x + panelWidth, y + 34, 0xFF171020);
        g.fill(x, y + 34, x + sidebar, y + panelHeight, 0xFF191324);
        g.fill(x + sidebar, y + 34, x + sidebar + 2, y + panelHeight, 0xFF49305F);
        g.drawString(font, "HONDEY VISUALS", x + 14, y + 12, ACCENT, false);
        g.drawString(font, "CLIENT  /  0.2.0", x + panelWidth - 112, y + 12, 0xFFB5A7C8, false);
        g.drawString(font, PAGES[page].toUpperCase(), x + sidebar + 18, y + 42, 0xFFE7DDF5, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean isPauseScreen() { return false; }

    private static String colorName(int c) {
        return switch (c) { case 0xFF35D6FF -> "Cyan"; case 0xFFFF69B4 -> "Pink"; case 0xFFFFFFFF -> "White"; default -> "Violet"; };
    }
    private static int colorValue(String s) {
        return switch (s) { case "Cyan" -> 0xFF35D6FF; case "Pink" -> 0xFFFF69B4; case "White" -> 0xFFFFFFFF; default -> 0xFF9B5CFF; };
    }
    private static String scaleName(float v) { return v < .9f ? "Small" : v > 1.1f ? "Large" : "Normal"; }
    private static float scaleValue(String s) { return switch (s) { case "Small" -> .8f; case "Large" -> 1.2f; default -> 1f; }; }
    private static String thicknessName(float v) { return v < 1.25f ? "Thin" : v > 1.75f ? "Thick" : "Normal"; }
    private static float thicknessValue(String s) { return switch (s) { case "Thin" -> 1f; case "Thick" -> 2f; default -> 1.5f; }; }
}
