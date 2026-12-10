package io.github.thevoidblock.parkourpractice;

import io.github.thevoidblock.parkourpractice.ghost.GhostPlayer;
import io.github.thevoidblock.parkourpractice.ghost.GhostUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ParkourPractice implements ClientModInitializer {
    public static final String MOD_ID = "parkourpractice";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static GhostPlayer ghostPlayer = null;

    @Override
    public void onInitializeClient() {
        KeyMappings.initialize();
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((_, _) -> deactivate());
        GhostPlayer.initializeUsableItems();

        LOGGER.info("Parkour Practice by TheVoidBlock initialized");
    }

    public static boolean isActivated() {
        return ghostPlayer != null && !ghostPlayer.isRemoved();
    }

    public static void toggle() {
        if(isActivated()) {
            deactivate();
        } else {
            activate();
        }
    }

    public static void activate() {
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.player == null) {
            LOGGER.warn("Attempted to activate ghost player, but Minecraft's player was not present");
            return;
        }

        if(minecraft.level == null) {
            LOGGER.warn("Attempted to activate ghost player, but Minecraft's level was not present");
            return;
        }

        LOGGER.info("Activating ghost player");

        ghostPlayer = new GhostPlayer(minecraft, minecraft.player);
        GhostUtil.addEntity(minecraft.level, ghostPlayer);
    }

    public static void deactivate() {
        if(isActivated()) {
            LOGGER.info("Deactivating ghost player");
            ghostPlayer.remove(Entity.RemovalReason.DISCARDED);
        }

        ghostPlayer = null;
    }

    public static GhostPlayer getGhost() {
        return ghostPlayer;
    }
}
