package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @ModifyExpressionValue(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;"))
    private GameType fixGhostItemInHandExtractionGameMode(GameType original) {
        return GhostManager.activeRenderingGameMode(original);
    }
}
