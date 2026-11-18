package io.github.thevoidblock.parkourpractice.mixin;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ThrownEnderpearl.class)
public interface ThrownEnderpearlAccessor {
    @Invoker
    void invokePlaySound(final Level level, final Vec3 position);
}
