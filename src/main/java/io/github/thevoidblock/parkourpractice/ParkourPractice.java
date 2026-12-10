package io.github.thevoidblock.parkourpractice;

import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ParkourPractice implements ClientModInitializer {
    public static final String MOD_ID = "parkourpractice";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        KeyMappings.initialize();
        GhostManager.initialize();

        LOGGER.info("Parkour Practice by TheVoidBlock initialized");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
