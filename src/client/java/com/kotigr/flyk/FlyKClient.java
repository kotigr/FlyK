package com.kotigr.flyk;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class FlyKClient implements ClientModInitializer {
    private static final String CATEGORY = "category.flyk";
    private static KeyMapping toggleKey;
    private static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.flyk.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                // Deliberately limit this flight toggle to a local singleplayer world.
                if (client.player == null || !client.hasSingleplayerServer()) {
                    enabled = false;
                    continue;
                }

                enabled = !enabled;
                applyFlight(client);
                client.player.displayClientMessage(
                        Component.literal("FlyK: " + (enabled ? "ON" : "OFF")),
                        true
                );
            }

            if (client.player == null || !client.hasSingleplayerServer()) {
                enabled = false;
                return;
            }

            if (enabled) {
                applyFlight(client);
            }
        });
    }

    private static void applyFlight(Minecraft client) {
        if (client.player == null) return;
        var abilities = client.player.getAbilities();
        abilities.mayfly = enabled;
        abilities.flying = enabled;
        if (!enabled) {
            abilities.flying = false;
        }
    }
}
