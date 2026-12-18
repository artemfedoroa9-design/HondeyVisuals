package dev.hondey.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HondeyVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "hondey_visuals";
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        HondeyConfig.load();
        HondeyHud.register();
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(HondeyHitboxRenderer::render);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(HondeyWorldRenderer::render);

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hondey_visuals.open_menu", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new HondeyScreen());
            }
        });

        // Dot-prefixed local config commands are consumed before they reach the server.
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            String command = message.trim().toLowerCase(java.util.Locale.ROOT);
            if (!command.startsWith(".cfg")) return true;
            switch (command) {
                case ".cfg save" -> {
                    HondeyConfig.save();
                    feedback("Hondey: configuration saved.");
                }
                case ".cfg load" -> {
                    HondeyConfig.load();
                    feedback("Hondey: configuration loaded.");
                }
                case ".cfg dir" -> feedback("Config: " + HondeyConfig.getFile().toAbsolutePath());
                default -> feedback("Usage: .cfg save  |  .cfg load  |  .cfg dir");
            }
            return false;
        });
    }

    private static void feedback(String message) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal(message), false);
    }
}
