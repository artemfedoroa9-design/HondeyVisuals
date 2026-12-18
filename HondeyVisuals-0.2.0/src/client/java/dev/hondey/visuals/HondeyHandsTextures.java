package dev.hondey.visuals;

import net.minecraft.resources.Identifier;

public final class HondeyHandsTextures {
    private HondeyHandsTextures() {}

    public static Identifier getTexture(Identifier original) {
        HondeyConfig config = HondeyConfig.get();
        if (!config.handsEnabled) return original;

        String pattern = switch (config.handsPattern.toLowerCase()) {
            case "checker" -> "checker";
            case "flame" -> "flame";
            case "runes" -> "runes";
            default -> "gradient";
        };

        String palette = switch (config.handsPrimary) {
            case 0xFF35D6FF -> "cyan";
            case 0xFFFF69B4 -> "pink";
            case 0xFFFFFFFF -> "white";
            default -> "violet";
        };

        return Identifier.fromNamespaceAndPath(
                "hondey_visuals", "textures/hands/" + pattern + "_" + palette + ".png"
        );
    }
}
