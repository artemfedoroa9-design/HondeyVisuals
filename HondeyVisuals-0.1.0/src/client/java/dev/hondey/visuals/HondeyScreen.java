[14.12.2026 21:44] : package dev.hondey.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HondeyScreen extends Screen {
    private int page;
    private static final String[] PAGES = {
            "Main", "Hands", "Hitbox", "World", "Settings"
    };

    public HondeyScreen() {
        super(Component.literal("Hondey Visuals"));
    }

    @Override
    protected void init() {
        clearWidgets();

        int left = this.width / 2 - 150;
        int top = this.height / 2 - 105;

        for (int i = 0; i < PAGES.length; i++) {
            final int selected = i;

            addRenderableWidget(Button.builder(
                    Component.literal(PAGES[i]), b -> {
                        page = selected;
                        rebuildWidgets();
                    }).bounds(left + i * 61, top, 58, 20).build());
        }

        int y = top + 34;

        switch (page) {
            case 0 -> {
                addToggle("Custom Hands",
                        () -> HondeyConfig.get().handsEnabled,
                        v -> HondeyConfig.get().handsEnabled = v, left, y);

                addToggle("Custom Hitbox",
                        () -> HondeyConfig.get().hitboxEnabled,
                        v -> HondeyConfig.get().hitboxEnabled = v, left, y + 25);

                addToggle("Custom World",
                        () -> HondeyConfig.get().worldEnabled,
                        v -> HondeyConfig.get().worldEnabled = v, left, y + 50);

                addText(left + 190, y + 4, "Hondey Visuals 0.1.0");
            }

            case 1 -> {
                addToggle("Enable hands",
                        () -> HondeyConfig.get().handsEnabled,
                        v -> HondeyConfig.get().handsEnabled = v, left, y);

                addCycle("Pattern",
                        new String[]{"gradient", "checker", "flame", "runes"},
                        () -> HondeyConfig.get().handsPattern,
                        v -> HondeyConfig.get().handsPattern = v, left, y + 25);

                addCycle("Hand color",
                        new String[]{"Violet", "Cyan", "Pink", "White"},
                        () -> colorName(HondeyConfig.get().handsPrimary),
                        v -> HondeyConfig.get().handsPrimary = colorValue(v),
                        left, y + 50);

                addCycle("Hand size",
                        new String[]{"Small", "Normal", "Large"},
                        () -> scaleName(HondeyConfig.get().handsScale),
                        v -> HondeyConfig.get().handsScale = scaleValue(v),
                        left, y + 75);

                addText(left, y + 105,
                        "Patterns replace the first-person arm texture.");
            }

            case 2 -> {
                addToggle("Enable hitbox",
                        () -> HondeyConfig.get().hitboxEnabled,
                        v -> HondeyConfig.get().hitboxEnabled = v, left, y);

                addToggle("Eye-height line",
                        () -> HondeyConfig.get().hitboxEyeLine,
                        v -> HondeyConfig.get().hitboxEyeLine = v,
                        left, y + 25);

                addToggle("Full frame",
                        () -> HondeyConfig.get().hitboxFullFrame,
                        v -> HondeyConfig.get().hitboxFullFrame = v,
                        left, y + 50);

                addCycle("Line thickness",
                        new String[]{"Thin", "Normal", "Thick"},
                        () -> thicknessName(HondeyConfig.get().hitboxThickness),
                        v -> HondeyConfig.get().hitboxThickness = thicknessValue(v),
                        left, y + 75);
[14.12.2026 21:44] : addCycle("Color",
                        new String[]{"Violet", "Cyan", "Pink", "White"},
                        () -> colorName(HondeyConfig.get().hitboxColor),
                        v -> HondeyConfig.get().hitboxColor = colorValue(v),
                        left, y + 100);
            }

            case 3 -> {
                addToggle("Enable custom world",
                        () -> HondeyConfig.get().worldEnabled,
                        v -> HondeyConfig.get().worldEnabled = v, left, y);

                addToggle("Stars",
                        () -> HondeyConfig.get().worldStars,
                        v -> HondeyConfig.get().worldStars = v, left, y + 25);

                addToggle("Aurora",
                        () -> HondeyConfig.get().worldAurora,
                        v -> HondeyConfig.get().worldAurora = v, left, y + 50);

                addCycle("Star count",
                        new String[]{"40", "100", "180"},
                        () -> Integer.toString(HondeyConfig.get().worldStarCount),
                        v -> HondeyConfig.get().worldStarCount =
                                Integer.parseInt(v), left, y + 75);

                addCycle("Preset",
                        new String[]{"default", "stars", "aurora", "galaxy"},
                        () -> HondeyConfig.get().worldPreset,
                        v -> {
                            HondeyConfig.get().worldPreset = v;
                            HondeyConfig.get().worldStars = !v.equals("default");
                            HondeyConfig.get().worldAurora =
                                    v.equals("aurora") || v.equals("galaxy");
                        }, left, y + 100);
            }

            default -> {
                addText(left, y, "Config: config/hondey-visuals.json");
                addText(left, y + 25, "Right Shift opens this menu.");
            }
        }

        addRenderableWidget(Button.builder(
                Component.literal("Save"), b -> HondeyConfig.save())
                .bounds(left, top + 145, 88, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Close"), b -> onClose())
                .bounds(left + 92, top + 145, 88, 20).build());
    }

    private interface BoolGetter {
        boolean get();
    }

    private interface StringGetter {
        String get();
    }

    private void addToggle(
            String name,
            BoolGetter getter,
            java.util.function.Consumer<Boolean> setter,
            int x,
            int y) {

        addRenderableWidget(Button.builder(
                toggleLabel(name, getter.get()), b -> {
                    boolean next = !getter.get();
                    setter.accept(next);
                    b.setMessage(toggleLabel(name, next));
                    HondeyConfig.save();
                }).bounds(x, y, 180, 20).build());
    }

    private Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private void addCycle(
            String name,
            String[] values,
            StringGetter getter,
            java.util.function.Consumer<String> setter,
            int x,
            int y) {

        addRenderableWidget(Button.builder(
                cycleLabel(name, getter.get()), b -> {
                    String current = getter.get();
                    int index = 0;

                    for (int i = 0; i < values.length; i++) {
                        if (values[i].equals(current)) {
                            index = i;
                        }
                    }

                    String next = values[(index + 1) % values.length];
                    setter.accept(next);
                    b.setMessage(cycleLabel(name, next));
                    HondeyConfig.save();
                }).bounds(x, y, 180, 20).build());
    }

    private Component cycleLabel(String name, String value) {
        return Component.literal(name + ": " + value);
    }
[14.12.2026 21:44] : private void addText(int x, int y, String value) {
        addRenderableWidget(Button.builder(
                Component.literal(value), b -> {})
                .bounds(x, y, 280, 20).build());
    }

    private static String colorName(int color) {
        return switch (color) {
            case 0xFF35D6FF -> "Cyan";
            case 0xFFFF69B4 -> "Pink";
            case 0xFFFFFFFF -> "White";
            default -> "Violet";
        };
    }

    private static int colorValue(String name) {
        return switch (name) {
            case "Cyan" -> 0xFF35D6FF;
            case "Pink" -> 0xFFFF69B4;
            case "White" -> 0xFFFFFFFF;
            default -> 0xFF9B5CFF;
        };
    }

    private static String scaleName(float value) {
        return value < 0.9f ? "Small"
                : value > 1.1f ? "Large" : "Normal";
    }

    private static float scaleValue(String value) {
        return switch (value) {
            case "Small" -> 0.8f;
            case "Large" -> 1.2f;
            default -> 1.0f;
        };
    }

    private static String thicknessName(float value) {
        return value < 1.25f ? "Thin"
                : value > 1.75f ? "Thick" : "Normal";
    }

    private static float thicknessValue(String value) {
        return switch (value) {
            case "Thin" -> 1.0f;
            case "Thick" -> 2.0f;
            default -> 1.5f;
        };
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta) {

        // Рисуем фон без размытия
        graphics.fill(0, 0, this.width, this.height, 0xE6100B1C);

        graphics.drawCenteredString(
                this.font,
                "HONDEY VISUALS 0.1.0",
                this.width / 2,
                this.height / 2 - 127,
                0xFFB88CFF
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
