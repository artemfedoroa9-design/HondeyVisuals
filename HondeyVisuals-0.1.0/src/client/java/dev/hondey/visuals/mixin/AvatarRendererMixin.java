package dev.hondey.visuals.mixin;

import dev.hondey.visuals.HondeyConfig;
import dev.hondey.visuals.HondeyHandsTextures;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @ModifyArg(
            method = "renderRightHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V"
            ),
            index = 3
    )
    private Identifier hondey$rightHandTexture(Identifier original) {
        return HondeyHandsTextures.getTexture(original);
    }

    @ModifyArg(
            method = "renderLeftHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V"
            ),
            index = 3
    )
    private Identifier hondey$leftHandTexture(Identifier original) {
        return HondeyHandsTextures.getTexture(original);
    }
}
