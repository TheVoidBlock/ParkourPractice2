package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.thevoidblock.parkourpractice.ParkourPractice;
import io.github.thevoidblock.parkourpractice.ghost.GhostPlayer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @WrapOperation(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/UvMapping;)V"))
    private void makeArmTransparent(SubmitNodeCollector instance, ModelPart modelPart, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, UvMapping uvMapping, Operation<Void> original) {
        if(ParkourPractice.isActivated()) {
            instance.submitModelPart(modelPart, poseStack, renderType, lightCoords, overlayCoords, uvMapping, GhostPlayer.TINT_COLOR);
        } else {
            original.call(instance, modelPart, poseStack, renderType, lightCoords, overlayCoords, uvMapping);
        }
    }
}
