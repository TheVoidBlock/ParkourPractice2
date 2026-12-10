package io.github.thevoidblock.parkourpractice;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import io.github.thevoidblock.parkourpractice.ghost.GhostPlayer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class KeyMappings {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(ParkourPractice.id("main"));

    public static final KeyMapping ACTIVATE = registerKeybind("activate", InputConstants.KEY_F4);
    public static final KeyMapping RESET = registerKeybind("reset", InputConstants.UNKNOWN.getValue());
    public static final KeyMapping GHOST_MODE = registerKeybind("ghost-mode", InputConstants.UNKNOWN.getValue());

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(client.player == null) return;

            if(ACTIVATE.consumeClick()) {
                GhostManager.toggle();
            }

            if(RESET.consumeClick()) {
                if(GhostManager.isActivated()) {
                    GhostManager.deactivate();
                    GhostManager.activate();
                }
            }

            if(GHOST_MODE.consumeClick()) {
                if(GhostManager.isActivated()) {
                    GhostPlayer ghost = GhostManager.getGhost();
                    ghost.setSpectator(!ghost.isSpectator());
                }
            }
        });
    }

    private static KeyMapping registerKeybind(String name, int key) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.parkourpractice." + name, key, CATEGORY));
    }
}
