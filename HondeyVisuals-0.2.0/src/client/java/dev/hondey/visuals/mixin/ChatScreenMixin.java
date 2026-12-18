package dev.hondey.visuals.mixin;

import dev.hondey.visuals.HondeyHud;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void hondey$startHudDrag(double mouseX, double mouseY, int button,
                                     CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen && button == 0 && HondeyHud.beginDrag(mouseX, mouseY)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void hondey$moveHud(double mouseX, double mouseY, int button, double dragX, double dragY,
                                CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen && button == 0 && HondeyHud.isDragging()) {
            HondeyHud.dragTo(mouseX, mouseY);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void hondey$stopHudDrag(double mouseX, double mouseY, int button,
                                    CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen && button == 0) HondeyHud.endDrag();
    }
}
