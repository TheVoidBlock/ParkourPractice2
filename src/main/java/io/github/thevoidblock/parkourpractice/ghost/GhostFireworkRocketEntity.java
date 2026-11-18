package io.github.thevoidblock.parkourpractice.ghost;

import io.github.thevoidblock.parkourpractice.mixin.FireworkRocketEntityAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GhostFireworkRocketEntity extends FireworkRocketEntity {
    public GhostFireworkRocketEntity(Level level, ItemStack sourceItemStack, LivingEntity stuckTo) {
        super(level, sourceItemStack, stuckTo);
    }

    @Override
    public void tick() {
        super.tick();

        if(((FireworkRocketEntityAccessor) this).getLife() > ((FireworkRocketEntityAccessor) this).getLifetime()) {
            this.discard();
        }
    }
}
