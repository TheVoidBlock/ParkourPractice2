package io.github.thevoidblock.parkourpractice.ghost;

import io.github.thevoidblock.parkourpractice.ParkourPractice;
import io.github.thevoidblock.parkourpractice.mixin.ThrownEnderpearlAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class GhostThrownEnderpearl extends ThrownEnderpearl {
    public GhostThrownEnderpearl(EntityType<? extends ThrownEnderpearl> type, Level level) {
        super(type, level);
    }

    @Override
    protected void onHit(final @NonNull HitResult hitResult) {
        super.onHit(hitResult);

        GhostPlayer ghostPlayer = ParkourPractice.getGhost();

        if(ghostPlayer == null) {
            return;
        }

        Vec3 teleportPos = oldPosition();
        ghostPlayer.setPos(teleportPos);
        ((ThrownEnderpearlAccessor) this).invokePlaySound(this.level(), teleportPos);

        this.discard();
    }
}
