package io.github.thevoidblock.parkourpractice.ghost;

import io.github.thevoidblock.parkourpractice.ParkourPractice;
import io.github.thevoidblock.parkourpractice.mixin.LocalPlayerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.BiFunction;

public class GhostPlayer extends LocalPlayer {
    public static final int TINT_COLOR = 0x80FFFFFF;

    private static final Map<Item, BiFunction<GhostPlayer, ItemStack, Boolean>> USABLE_ITEMS = new HashMap<>();

    private final LocalPlayer owner;
    private final ClientLevel clientLevel;

    private boolean spectator = false;

    public GhostPlayer(Minecraft minecraft, LocalPlayer owner) {
        Objects.requireNonNull(minecraft.player);

        super(
                minecraft,
                (ClientLevel) owner.level(),
                new GhostPacketListener(minecraft, minecraft.player.connection),
                owner.getStats(),
                owner.getRecipeBook(),
                owner.getLastSentInput(),
                ((LocalPlayerAccessor) owner).getWasSprinting(),
                owner.chatAbilities(),
                owner.itemActivation()
        );

        this.owner = owner;
        this.clientLevel = minecraft.level;

        this.input = new KeyboardInput(minecraft.options);

        this.yBodyRot = owner.yBodyRot;
        this.yBodyRotO = owner.yBodyRotO;
        this.yHeadRot = owner.yHeadRot;
        this.yHeadRotO = owner.yHeadRotO;

        this.snapTo(owner.position(), owner.getYRot(), owner.getXRot());
        this.setDeltaMovement(owner.getDeltaMovement());

        ((LocalPlayerAccessor) this).setAutoJumpEnabled(minecraft.options.autoJump().get());

        syncEntityData();
    }

    public void setSpectator(boolean ghostMode) {
        this.spectator = ghostMode;

        var abilities = this.getAbilities();

        abilities.mayfly = ghostMode;
        abilities.flying = ghostMode;

        if(this.isFallFlying()) {
            this.stopFallFlying();
        }
    }

    @Override
    public boolean isSpectator() {
        return this.spectator;
    }

    private void syncEntityData() {
        List<SynchedEntityData.DataValue<?>> ownerNonDefaultValues = owner.getEntityData().getNonDefaultValues();
        this.getEntityData().assignValues(ownerNonDefaultValues == null ? Collections.emptyList() : ownerNonDefaultValues);
    }

    private void syncInventory() {
        Inventory inventory = this.getInventory();
        Inventory ownerInventory = owner.getInventory();

        for(int slot = 0; slot < ownerInventory.getContainerSize(); ++slot) {
            inventory.setItem(slot, ownerInventory.getItem(slot));
        }

        inventory.setSelectedSlot(ownerInventory.getSelectedSlot());
    }

    public static void initializeUsableItems() {
        USABLE_ITEMS.put(Items.ENDER_PEARL, (ghost, _) -> ghost.spawnGhostPearl());
        USABLE_ITEMS.put(Items.FIREWORK_ROCKET, GhostPlayer::spawnGhostRocket);
    }

    private boolean spawnGhostPearl() {
        GhostThrownEnderpearl pearl = new GhostThrownEnderpearl(EntityTypes.ENDER_PEARL, this.level());

        Vec3 eyePos = this.getEyePosition();
        pearl.setPos(eyePos);
        pearl.shootFromRotation(this, this.getXRot(), this.getYRot(), 0.0F, 1.5F, 1.0F);

        GhostUtil.addEntity(clientLevel, pearl);

        return true;
    }

    private boolean spawnGhostRocket(ItemStack stack) {
        if(!this.isFallFlying()) {
            return false;
        }

        FireworkRocketEntity firework = new GhostFireworkRocketEntity(this.level(), stack, this);
        GhostUtil.addEntity(clientLevel, firework);

        return true;
    }

    public void tryUseItem() {
        if(this.isSpectator()) {
            return;
        }

        for(InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = this.getItemInHand(hand);
            Item item = stack.getItem();

            if(this.getCooldowns().isOnCooldown(stack) || !USABLE_ITEMS.containsKey(stack.getItem())) {
                continue;
            }

            if(USABLE_ITEMS.get(item).apply(this, stack)) {
                this.swing(hand, stack.getInteractAnimation(), false);
                this.itemUsed(hand);

                UseCooldown useCooldown = stack.get(DataComponents.USE_COOLDOWN);
                if(useCooldown != null) {
                    this.getCooldowns().addCooldown(stack, useCooldown.ticks());
                }

                return;
            }
        }
    }

    private void predictElytra() {
        if(this.isFallFlying() && !this.canGlide()) {
            this.stopFallFlying();
        }
    }

    @Override
    public void tick() {
        predictElytra();
        syncInventory();

        super.tick();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {}

    @Override
    protected void doPush(@NonNull Entity entity) {}

    @Override
    protected boolean isControlledCamera() {
        return ParkourPractice.isActivated();
    }

    @Override
    public @NonNull PlayerSkin getSkin() {
        LocalPlayer clientPlayer = Minecraft.getInstance().player;
        return clientPlayer == null ? super.getSkin() : clientPlayer.getSkin();
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public @Nullable GameType gameMode() {
        return this.isSpectator() ? GameType.SPECTATOR : super.gameMode();
    }

    public static <S> boolean isGhost(S state) {
        return state instanceof AvatarRenderState avatarRenderState && ParkourPractice.isActivated() && avatarRenderState.id == ParkourPractice.getGhost().getId();
    }
}
