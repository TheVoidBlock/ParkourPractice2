package io.github.thevoidblock.parkourpractice.ghost;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import static io.github.thevoidblock.parkourpractice.ParkourPractice.LOGGER;

public class GhostManager {
    private static final Map<Item, BiFunction<GhostPlayer, ItemStack, Boolean>> USABLE_ITEMS = new HashMap<>();
    private static GhostPlayer ghostPlayer = null;

    public static void initialize() {
        initializeDisabler();
        initializeGhostItems();
    }

    private static void initializeDisabler() {
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((_, _) -> deactivate());
    }

    private static void initializeGhostItems() {
        USABLE_ITEMS.put(Items.ENDER_PEARL, (ghost, _) -> ghost.spawnGhostPearl());
        USABLE_ITEMS.put(Items.FIREWORK_ROCKET, GhostPlayer::spawnGhostRocket);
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

        ghostPlayer = new GhostPlayer(minecraft, minecraft.player, USABLE_ITEMS);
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

    public static GameType activeRenderingGameMode(GameType original) {
        return isActivated() ? getGhost().gameMode() : original;
    }

    public static <S> boolean isGhost(S state) {
        return state instanceof AvatarRenderState avatarRenderState && GhostManager.isActivated() && avatarRenderState.id == GhostManager.getGhost().getId();
    }
}
