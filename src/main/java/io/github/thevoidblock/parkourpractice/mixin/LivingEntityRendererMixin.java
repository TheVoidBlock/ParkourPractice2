package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.thevoidblock.parkourpractice.ParkourPractice;
import io.github.thevoidblock.parkourpractice.ghost.GhostPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<S extends LivingEntityRenderState> {
    @WrapOperation(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"))
    Entity showOwnName(Minecraft instance, Operation<Entity> original) {
        return ParkourPractice.isActivated() ? ParkourPractice.getGhost() : original.call(instance);
    }

    @WrapMethod(method = "getRenderType")
    protected RenderType getRenderType(S state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing, Operation<RenderType> original) {
        return original.call(state, isBodyVisible, GhostPlayer.isGhost(state) || forceTransparent, appearGlowing);
    }

    @ModifyReturnValue(method = "getModelTint", at = @At("RETURN"))
    private int makeGhostTranslucent(int original, S state) {
        return GhostPlayer.isGhost(state) ? GhostPlayer.TINT_COLOR : original;
    }
}
