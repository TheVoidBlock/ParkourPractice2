package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.thevoidblock.parkourpractice.ParkourPractice;
import io.github.thevoidblock.parkourpractice.ghost.GhostPlayer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @WrapOperation(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;"))
    private Entity entity(Camera instance, Operation<Entity> original) {
        return ParkourPractice.isActivated() ? ParkourPractice.getGhost() : original.call(instance);
    }

    @Definition(id = "camera", local = @Local(type = Camera.class))
    @Definition(id = "getCameraEntity", method = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;")
    @Definition(id = "entity", local = @Local(type = Entity.class))
    @Expression("camera.getCameraEntity() == entity")
    @ModifyExpressionValue(method = "extractVisibleEntities", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean onCompareCameraEntity(boolean original, Camera camera, @Local(name = "entity") Entity entity) {
        return original || (ParkourPractice.isActivated() && entity == Minecraft.getInstance().player);
    }

    @WrapOperation(method = "extractPlayerState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/FirstPersonHandsAndItems;extractRenderState(Lnet/minecraft/client/player/LocalPlayer;FLnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V"))
    private void extractGhostHandsAndItems(FirstPersonHandsAndItems instance, LocalPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state, Operation<Void> original) {
        if (ParkourPractice.isActivated()) {
            GhostPlayer ghost = ParkourPractice.getGhost();
            ghost.firstPersonHandsAndItems().extractRenderState(ghost, partialTicks, state);
        } else {
            original.call(instance, player, partialTicks, state);
        }
    }

    @Definition(id = "localPlayer", local = @Local(type = LocalPlayer.class, name = "player"))
    @Definition(id = "minecraft", field = "Lnet/minecraft/client/renderer/extract/LevelExtractor;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Expression("localPlayer = this.minecraft.player")
    @Inject(method = "extractPlayerState", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void extractGhostState(Camera camera, DeltaTracker deltaTracker, float worldPartialTicks, PlayerRenderState state, CallbackInfo ci, @Local(name = "player") LocalRef<LocalPlayer> player) {
        if(ParkourPractice.isActivated()) {
            player.set(ParkourPractice.getGhost());
        }
    }
}