package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.thevoidblock.parkourpractice.ghost.GhostManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @WrapOperation(method = "tick", at = @At(value = "NEW", target = "(ZZZZZZZ)Lnet/minecraft/world/entity/player/Input;"))
    Input cancelKeypresses(boolean forward, boolean backward, boolean left, boolean right, boolean jump, boolean shift, boolean sprint, Operation<Input> original) {
        Input keyPresses = original.call(forward, backward, left, right, jump, shift, sprint);

        LocalPlayer clientPlayer = Minecraft.getInstance().player;
        KeyboardInput self = (KeyboardInput) (Object) this;

        return GhostManager.isActivated() && clientPlayer != null && self == clientPlayer.input ?
                new Input(false, false, false, false, false, false, false) : keyPresses;
    }
}
