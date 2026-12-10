package io.github.thevoidblock.parkourpractice.ghost;

import io.github.thevoidblock.parkourpractice.ParkourPractice;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

import java.util.Random;

public class GhostUtil {
    private static final int ID_ASSIGNMENT_ATTEMPT_LIMIT = 1_000;
    private static final Random RANDOM = new Random();

    public static int getFreeEntityId(ClientLevel level) {
        int id;
        int attempt = 0;
        while(true) {
            id = RANDOM.nextInt(Integer.MIN_VALUE, 0);

            if(level.getEntity(id) == null) {
                return id;
            }

            ++attempt;

            if(attempt > ID_ASSIGNMENT_ATTEMPT_LIMIT) {
                throw new RuntimeException("Could not find a free entity ID");
            }
        }
    }

    public static void addEntity(ClientLevel level, Entity entity) {
        entity.setId(getFreeEntityId(level));
        level.addEntity(entity);
    }

    public static GameType activeRenderingGameMode(GameType original) {
        return ParkourPractice.isActivated() ? ParkourPractice.getGhost().gameMode() : original;
    }
}
