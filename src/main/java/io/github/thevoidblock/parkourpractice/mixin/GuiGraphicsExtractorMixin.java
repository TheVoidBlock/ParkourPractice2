package io.github.thevoidblock.parkourpractice.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.thevoidblock.parkourpractice.ParkourPractice;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin {
    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "localPlayer", local = @Local(type = LocalPlayer.class, name = "player"))
    @Expression("localPlayer = this.minecraft.player")
    @Inject(method = "itemCooldown", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void renderGhostItemCooldown(ItemStack itemStack, int x, int y, CallbackInfo ci, @Local(name = "player") LocalRef<LocalPlayer> player) {
        if(ParkourPractice.isActivated()) {
            player.set(ParkourPractice.getGhost());
        }
    }
}
