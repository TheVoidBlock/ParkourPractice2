package io.github.thevoidblock.parkourpractice.ghost;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.Set;

public class GhostThrownEnderpearl extends ThrownEnderpearl {
    public GhostThrownEnderpearl(EntityType<? extends ThrownEnderpearl> type, Level level) {
        super(type, level);
    }

    @Override
    protected void onHit(final @NonNull HitResult hitResult) {
        super.onHit(hitResult);

        GhostPlayer ghostPlayer = GhostManager.getGhost();

        if(ghostPlayer == null) {
            return;
        }

        Vec3 teleportPos = oldPosition();
        ghostPlayer.teleportSetPosition(new PositionMoveRotation(teleportPos, Vec3.ZERO, ghostPlayer.getYRot(), ghostPlayer.getXRot()), Set.of());

        this.discard();
    }
}
