package dev.hondey.visuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ItemInHandRenderer;
import dev.hondey.visuals.HondeyConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    private void hondey$scaleHands(float tickProgress, PoseStack poseStack,
                                   SubmitNodeCollector collector, LocalPlayer player,
                                   int light, CallbackInfo ci) {
        HondeyConfig config = HondeyConfig.get();
        if (!config.handsEnabled) return;

        float scale = Math.max(0.65f, Math.min(1.45f, config.handsScale));
        poseStack.pushPose();
        poseStack.translate(0.0f, 0.18f, 0.0f);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0f, -0.18f, 0.0f);
    }

    @Inject(method = "renderHandsWithItems", at = @At("RETURN"))
    private void hondey$restoreHands(float tickProgress, PoseStack poseStack,
                                     SubmitNodeCollector collector, LocalPlayer player,
                                     int light, CallbackInfo ci) {
        if (HondeyConfig.get().handsEnabled) {
            poseStack.popPose();
        }
    }
}
