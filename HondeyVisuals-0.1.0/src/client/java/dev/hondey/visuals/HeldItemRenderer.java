package dev.hondey.visuals.mixin;

import dev.hondey.visuals.HondeyConfig;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @ModifyVariable(
            method = "renderFirstPersonItem",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private ItemStack hondey$replaceHandItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return stack;
        HondeyConfig config = HondeyConfig.get();
        if (!config.handsEnabled) return stack;

        // Подменяем только если предмет не из нашего мода
        if (stack.getItem() == dev.hondey.visuals.HondeyVisualsClient.CUSTOM_HAND_ITEM) {
            return stack;
        }

        return new ItemStack(dev.hondey.visuals.HondeyVisualsClient.CUSTOM_HAND_ITEM);
    }
}
package dev.hondey.visuals;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resources.Identifier;

public final class HondeyItems {
    private HondeyItems() {}

    public static final Item CUSTOM_HAND_ITEM = new Item(
            new Item.Settings().maxCount(1)
    );

    public static void register() {
        Registry.register(Registries.ITEM,
                Identifier.of("hondey_visuals", "custom_hand"),
                CUSTOM_HAND_ITEM);
    }
}
HondeyItems.register();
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

        return Identifier.of("hondey_visuals",
                "textures/hands/" + pattern + "_" + palette);
    }
}
{
  "required": true,
  "package": "dev.hondey.visuals.mixin",
  "compatibilityLevel": "JAVA_21",
  "client": [
    "HeldItemRendererMixin"
  ],
  "injectors": {
    "defaultRequire": 1
  }
}"mixins": [
  {
    "config": "hondey.mixins.json",
    "environment": "client"
  }
{
  "parent": "item/generated",
  "textures": {
    "layer0": "hondey_visuals:textures/hands/checker_cyan"
  }
}
public boolean handsEnabled = true;
public String handsPattern = "checker";
public int handsPrimary = 0xFF35D6FF;
