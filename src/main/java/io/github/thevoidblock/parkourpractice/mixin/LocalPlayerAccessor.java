package io.github.thevoidblock.parkourpractice.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LocalPlayer.class)
public interface LocalPlayerAccessor {
    @Accessor
    boolean getWasSprinting();

    @Accessor
    void setAutoJumpEnabled(boolean autoJumpEnabled);
}
