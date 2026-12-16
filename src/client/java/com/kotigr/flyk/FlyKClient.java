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
            if (client.player == null) {
                enabled = false;
                return;
            }

            var abilities = client.player.getAbilities();

            while (toggleKey.consumeClick()) {
                // Only fly when the world/server has granted flight permission.
                if (!abilities.mayfly) {
                    enabled = false;
                    client.player.displayClientMessage(
                            Component.literal("FlyK: сервер не разрешил полёт"),
                            true
                    );
                    continue;
                }

                enabled = !enabled;
                abilities.flying = enabled;
                client.player.displayClientMessage(
                        Component.literal("FlyK: " + (enabled ? "ON" : "OFF")),
                        true
                );
            }

            // Stop the toggle if the server revokes flight permission.
            if (enabled && !abilities.mayfly) {
                enabled = false;
                abilities.flying = false;
            }
        });
    }
}
