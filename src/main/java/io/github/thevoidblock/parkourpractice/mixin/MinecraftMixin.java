package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.thevoidblock.parkourpractice.ParkourPractice;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @WrapMethod(method = "startAttack")
    public boolean startAttack(Operation<Boolean> original) {
        if(ParkourPractice.isActivated()) {
            ParkourPractice.getGhost().swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
            return false;
        } else {
            return original.call();
        }
    }

    @Definition(id = "rightClickDelay", field = "Lnet/minecraft/client/Minecraft;rightClickDelay:I")
    @Expression("this.rightClickDelay = 4")
    @Inject(method = "startUseItem", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER), cancellable = true)
    public void startUseItem(CallbackInfo ci) {
        if(ParkourPractice.isActivated()) {
            ParkourPractice.getGhost().tryUseItem();
            ci.cancel();
        }
    }

    @WrapMethod(method = "continueAttack")
    public void continueAttack(boolean down, Operation<Void> original) {
        if(!ParkourPractice.isActivated()) {
            original.call(down);
        }
    }
}
