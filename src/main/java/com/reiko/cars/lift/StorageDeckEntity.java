package com.reiko.cars.lift;

import com.reiko.cars.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

/**
 * Half of a {@link StorageLiftBlockEntity storage lift}'s deck, so there's something to drive on, stand on and bump your head on: it can't
 * be seen (the lift draws its decks), and does nothing but be where the lift has it, on both sides. Each deck has two, as what's looked for
 * around something that moves is only what's within a couple of blocks of it. Never saved: the lift makes them again.
 */
public final class StorageDeckEntity extends Entity {
    /** How big one is: half a deck. */
    public static final float SIZE = 3.0F;

    private static final EntityDataAccessor<BlockPos> DATA_LIFT = SynchedEntityData.defineId(StorageDeckEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Byte> DATA_SPOT = SynchedEntityData.defineId(StorageDeckEntity.class, EntityDataSerializers.BYTE);

    public StorageDeckEntity(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        blocksBuilding = true;
    }

    static StorageDeckEntity of(StorageLiftBlockEntity lift, int spot) {
        StorageDeckEntity deck = new StorageDeckEntity(ModEntities.STORAGE_DECK.get(), lift.getLevel());
        deck.entityData.set(DATA_LIFT, lift.getBlockPos());
        deck.entityData.set(DATA_SPOT, (byte) spot);
        deck.setPos(lift.spot(spot));
        return deck;
    }

    /** Which deck it's half of, times two, and one more if it's the far half. */
    public int spot() {
        return entityData.get(DATA_SPOT);
    }

    @Nullable
    private StorageLiftBlockEntity lift() {
        BlockPos at = entityData.get(DATA_LIFT);
        return level().isLoaded(at) && level().getBlockEntity(at) instanceof StorageLiftBlockEntity lift ? lift : null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_LIFT, BlockPos.ZERO);
        builder.define(DATA_SPOT, (byte) 0);
    }

    @Override
    public void tick() {
        StorageLiftBlockEntity lift = lift();
        if (lift != null && lift.claim(this)) {
            setPos(lift.spot(spot()));
        } else if (!level().isClientSide && (lift != null || level().isLoaded(entityData.get(DATA_LIFT)))) {
            discard();
        }
    }

    /** (It knows better than the server's told it: see {@link #tick}.) */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isRemoved();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
