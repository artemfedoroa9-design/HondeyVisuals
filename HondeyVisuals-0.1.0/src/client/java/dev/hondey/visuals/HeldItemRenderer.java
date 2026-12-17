package dev.hondey.visuals.mixin;

import dev.hondey.visuals.HondeyConfig;
import dev.hondey.visuals.HondeyItems;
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
        if (stack.getItem() == HondeyItems.CUSTOM_HAND_ITEM) return stack;
        return new ItemStack(HondeyItems.CUSTOM_HAND_ITEM);
    }
}
