package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private @Nullable Entity entity;

    @WrapMethod(method = "alignWithEntity")
    private void alignWithEntity(float partialTicks, Operation<Void> original) {
        if(GhostManager.isActivated()) {
            Entity originalEntity = this.entity;
            this.entity = GhostManager.getGhost();
            original.call(partialTicks);
            this.entity = originalEntity;
        } else {
            original.call(partialTicks);
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyeHeight()F"))
    public float tick(Entity instance, Operation<Float> original) {
        return GhostManager.isActivated() ? GhostManager.getGhost().getEyeHeight() : original.call(instance);
    }
}
