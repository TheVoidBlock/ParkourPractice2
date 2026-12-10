package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public class HudMixin {
    @ModifyExpressionValue(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;"))
    private GameType fixGhostHotbarExtractionGameMode(GameType original) {
        return GhostManager.activeRenderingGameMode(original);
    }

    @ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;"))
    private GameType fixGhostCrosshairExtractionGameMode(GameType original) {
        return GhostManager.activeRenderingGameMode(original);
    }

    /*
     * I intentionally leave the health, armor, experience bar, and hunger rendering as the normal player.
     * It's good to know your health and if you're taking damage while not present at your real location.
     */
}
