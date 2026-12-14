package dev.hondey.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class HondeyVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "hondey_visuals";
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        HondeyConfig.load();
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(HondeyHitboxRenderer::render);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(HondeyWorldRenderer::render);
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hondey_visuals.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new HondeyScreen());
                }
            }
        });
    }
}
