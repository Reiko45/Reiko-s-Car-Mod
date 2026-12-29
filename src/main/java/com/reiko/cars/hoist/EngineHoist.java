package com.reiko.cars.hoist;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * An Engine Hoist: a little crane on casters, for swinging an engine in and out of a car with all that's bolted to it still on.
 * Right-click it to take hold of its handle, and it rolls along in front of you; again to let go. Sneak and right-click, and it lets
 * its hook down to the engine that's under it and lifts that out; or, with one hanging from it, sets that in the car or on the
 * Engine Stand that's under it, or on the ground.
 */
public final class EngineHoist extends VehicleEntity {
    private static final EntityDataAccessor<OptionalInt> DATA_HOLDER = SynchedEntityData.defineId(EngineHoist.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final EntityDataAccessor<Build> DATA_LOAD = SynchedEntityData.defineId(EngineHoist.class, ModDataSerializers.BUILD);
    private static final EntityDataAccessor<Float> DATA_BOOM = SynchedEntityData.defineId(EngineHoist.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TURN = SynchedEntityData.defineId(EngineHoist.class, EntityDataSerializers.FLOAT);

    // By the models (tools/models/garage.py), in pixels: how high the boom's pin is, and how far behind the hoist's middle; how long
    // the boom is; and how far under its end the top of an engine hangs.
    public static final float PIN_HEIGHT = 28.0F;
    public static final float PIN_BACK = 6.0F;
    public static final float BOOM = 22.0F;
    public static final float SLING = 7.0F;
    /** How far the boom goes down and up, in degrees, and where it's kept: empty, and with an engine on it. */
    private static final float LOWEST = -38.0F;
    private static final float HIGHEST = 45.0F;
    private static final float EMPTY = 14.0F;
    private static final float CARRYING = 26.0F;
    /** How fast it goes up and down, and what's on it turns, in degrees a tick. */
    private static final float BOOM_SPEED = 1.3F;
    private static final float TURN_SPEED = 5.0F;
    /** How far in front of whoever's got its handle its middle is, and how far away they lose hold of it, in blocks. */
    private static final double AHEAD = 1.5;
    private static final double LOSE_HOLD = 3.6;
    /** How near its hook has to be to what it's for, in blocks. */
    private static final double NEAR = 1.5;
    /** How long it tries for, in ticks. */
    private static final int GIVE_UP = 120;

    private static final ResourceLocation HEAVY = ReikoCars.id("engine_hoist");
    private static final String LOAD = "Load";
    private static final String CONDITION = "Condition";
    private static final String TURNED = "Turned";

    /** What it's in the middle of doing. (Not saved: it just has to be told again.) */
    private enum Job { HOOK, SET }

    /** Whoever's got its handle. (On the server: clients are told.) */
    @Nullable
    private Player pusher;
    @Nullable
    private Job job;
    private int jobTicks;
    @Nullable
    private Player worker;
    /** The car it's doing it to, or else the Engine Stand. */
    @Nullable
    private CarEntity car;
    @Nullable
    private EngineStandBlockEntity stand;
    private float condition = 1.0F;
    private com.reiko.cars.service.Service service = com.reiko.cars.service.Service.NEW;

    private float boom = EMPTY;
    private float boomBefore = EMPTY;
    private float turn;
    private float turnBefore;
    private boolean shown;
    private float rolled;
    private float rolledBefore;

    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private float lerpYaw;

    public EngineHoist(EntityType<? extends EngineHoist> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HOLDER, OptionalInt.empty());
        builder.define(DATA_LOAD, Build.EMPTY);
        builder.define(DATA_BOOM, EMPTY);
        builder.define(DATA_TURN, 0.0F);
    }

    // ---- what's on it ----

    /** What's hanging from it. */
    public EngineSwap load() {
        return new EngineSwap(entityData.get(DATA_LOAD), condition, service);
    }

    public void setLoad(EngineSwap load) {
        entityData.set(DATA_LOAD, load.load());
        condition = load.condition();
        service = load.service();
        entityData.set(DATA_BOOM, load.isEmpty() ? EMPTY : CARRYING);
    }

    /** How far up its boom is, in degrees from level. */
    public float boom(float partialTick) {
        return Mth.lerp(partialTick, boomBefore, boom);
    }

    /** Which way round what's on it is, in degrees from the way the hoist's facing. */
    public float turn(float partialTick) {
        return turnBefore + Mth.wrapDegrees(turn - turnBefore) * partialTick;
    }

    /** How far its casters have gone round, in degrees. */
    public float rolled(float partialTick) {
        return Mth.lerp(partialTick, rolledBefore, rolled);
    }

    public boolean isBusy() {
        return job != null;
    }

    /** How far in front of its middle its hook is with the boom at {@code angle}, in blocks. */
    private static double reach(float angle) {
        return (BOOM * Math.cos(Math.toRadians(angle)) - PIN_BACK) / 16.0;
    }

    /** The angle that has the top of an engine {@code height} blocks over the ground the hoist's on. */
    private static float angleFor(double height) {
        return (float) Math.toDegrees(Math.asin(Mth.clamp((height * 16.0 + SLING - PIN_HEIGHT) / BOOM, -1.0, 1.0)));
    }

    /** Where its hook is with the boom level, looking straight down on it. */
    public Vec3 hook() {
        return position().add(Vec3.directionFromRotation(0.0F, getYRot()).scale(reach(0.0F)));
    }

    // ---- by hand ----

    @Nullable
    public Player holder() {
        if (!level().isClientSide) {
            return pusher;
        }
        OptionalInt id = entityData.get(DATA_HOLDER);
        return id.isPresent() && level().getEntity(id.getAsInt()) instanceof Player player ? player : null;
    }

    public void hold(@Nullable Player player) {
        Player was = holder();
        if (was != null && was != player) {
            weigh(was, false);
        }
        pusher = player;
        entityData.set(DATA_HOLDER, player == null ? OptionalInt.empty() : OptionalInt.of(player.getId()));
        if (player != null) {
            weigh(player, !load().isEmpty());
        }
    }

    /** Whoever's pushing one with an engine on it goes slower. */
    private static void weigh(Player player, boolean loaded) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && !player.level().isClientSide) {
            speed.removeModifier(HEAVY);
            if (loaded) {
                speed.addTransientModifier(new AttributeModifier(HEAVY, -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        EngineSwap engine = EngineSwap.of(held);
        if (!player.mayBuild()) {
            tell(player, Component.translatable("custom.reikocars.may_not"));
        } else if (!engine.isEmpty()) {
            hang(player, held, engine);
        } else if (player.isSecondaryUseActive()) {
            work(player);
        } else if (holder() == player) {
            hold(null);
            sound(SoundEvents.CHAIN_STEP, 0.6F, 0.7F);
        } else if (job == null) {
            hold(player);
            tell(player, Component.translatable("hoist.reikocars.held"));
            sound(SoundEvents.CHAIN_STEP, 0.6F, 1.1F);
        }
        return InteractionResult.CONSUME;
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 1.0, getZ(), sound, SoundSource.BLOCKS, volume, pitch);
    }

    private static void tell(@Nullable Player player, Component message) {
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    /** Hangs an engine that somebody's carrying on it. */
    private void hang(Player player, ItemStack held, EngineSwap engine) {
        if (!load().isEmpty() || job != null) {
            tell(player, Component.translatable("hoist.reikocars.taken"));
            return;
        }
        held.consume(1, player);
        setLoad(engine);
        entityData.set(DATA_TURN, 180.0F);
        sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
    }

    // ---- hooking up and setting down ----

    /** Starts on whatever there is for its hook to do where it is. */
    public void work(Player player) {
        if (job != null) {
            return;
        }
        EngineSwap load = load();
        find();
        Component no;
        if (car == null && stand == null) {
            if (load.isEmpty()) {
                no = Component.translatable("hoist.reikocars.nothing");
            } else {
                putDown(player);
                return;
            }
        } else if (load.isEmpty()) {
            no = car != null ? EngineSwap.stuck(car.workpiece(), player) : null;
        } else {
            no = car != null ? load.refusal(car.workpiece(), player) : onStand(load);
        }
        if (no == null && target() == null) {
            no = Component.translatable("hoist.reikocars.too_high");
        }
        if (no != null) {
            tell(player, no);
            return;
        }
        job = load.isEmpty() ? Job.HOOK : Job.SET;
        jobTicks = 0;
        worker = player;
        hold(null);
        sound(ModSounds.HYDRAULIC.get(), 0.6F, 1.1F);
    }

    /** Why {@code load} can't go on the stand, or null if it can. */
    @Nullable
    private Component onStand(EngineSwap load) {
        for (PartSlot slot : EngineSwap.ON_ENGINE) {
            if (load.load().has(slot)) {
                return Component.translatable("custom.reikocars.take_off_first", slot.displayName());
            }
        }
        return stand.refusal(load.engine());
    }

    /** Takes everything on it off, and puts it on the ground in front. */
    private void putDown(Player player) {
        Vec3 at = hook();
        for (ItemStack stack : load().items()) {
            net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level(), at.x, getY() + 0.5, at.z, stack);
            item.setDefaultPickUpDelay();
            level().addFreshEntity(item);
        }
        setLoad(EngineSwap.NOTHING);
        if (holder() != null) {
            weigh(holder(), false);
        }
        sound(SoundEvents.ANVIL_PLACE, 0.4F, 1.2F);
    }

    /** Finds what's under its hook: the nearest car with somewhere for an engine, or Engine Stand. */
    private void find() {
        car = null;
        stand = null;
        boolean loaded = !load().isEmpty();
        Vec3 hook = hook();
        double nearest = NEAR;
        for (CarEntity found : level().getEntitiesOfClass(CarEntity.class, new AABB(hook, hook).inflate(4.0, 3.0, 4.0))) {
            Workpiece on = found.workpiece();
            Vec3 at = on == null || on.layout().frame == null || on.layout().frame.bike ? null : mount(on);
            double away = at == null ? Double.MAX_VALUE : at.subtract(hook).horizontalDistance();
            if (away < nearest) {
                nearest = away;
                car = found;
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(hook).offset(-1, -1, -1), BlockPos.containing(hook).offset(1, 1, 1))) {
            if (level().getBlockEntity(pos) instanceof EngineStandBlockEntity found && (found.engine() != null) != loaded) {
                double away = Vec3.atBottomCenterOf(pos).subtract(hook).horizontalDistance();
                if (away < Math.min(nearest, 1.0)) {
                    nearest = away;
                    car = null;
                    stand = found;
                }
            }
        }
    }

    @Nullable
    private static Vec3 mount(Workpiece on) {
        Layout layout = on.layout();
        float[] at = layout.engineMount();
        return at == null ? null : on.spot().toWorld(new float[] {at[0], at[1], at[2]});
    }

    /** Where the engine it's after stands, or the one it's got is going to; null if there's no such place any more, or its hook can't get there. */
    @Nullable
    private Vec3 target() {
        Vec3 at = car != null ? car.isRemoved() ? null : mount(car.workpiece())
                : stand != null && !stand.isRemoved() ? Vec3.atBottomCenterOf(stand.getBlockPos()).add(0.0, 0.5, 0.0) : null;
        if (at == null) {
            return null;
        }
        double height = at.y + top() / 16.0 - getY();
        float angle = angleFor(height);
        return angle < LOWEST || angle > HIGHEST || Math.abs(height * 16.0 + SLING - PIN_HEIGHT) > BOOM ? null : at;
    }

    /** How tall the engine is that it's after, or that it's got, in pixels. */
    private float top() {
        EngineSwap load = load();
        if (!load.isEmpty()) {
            return load.top();
        }
        Build build = car != null ? car.workpiece().build() : Build.EMPTY;
        return build.has(PartSlot.ENGINE) ? new EngineSwap(build, 1.0F).top() : stand != null && stand.engine() != null
                ? new EngineSwap(Build.EMPTY.with(PartSlot.ENGINE, stand.engine()), 1.0F).top() : 10.0F;
    }

    /** Which way round the engine is, or is to be, where it's after. */
    private float heading() {
        if (car != null) {
            float[] at = car.workpiece().layout().engineMount();
            return car.getYRot() + (at != null && at[3] > 0.0F ? 180.0F : 0.0F);
        }
        return stand == null ? getYRot() : stand.getBlockState().getValue(HorizontalDirectionalBlock.FACING).toYRot();
    }

    /** One tick more of what it's doing: over it, down to it, and then it's done. */
    private void carryOn() {
        Vec3 at = target();
        if (at == null || ++jobTicks > GIVE_UP || worker == null || worker.isRemoved()) {
            tell(worker, Component.translatable("hoist.reikocars.too_high"));
            finish();
            return;
        }
        float angle = angleFor(at.y + top() / 16.0 - getY());
        entityData.set(DATA_BOOM, angle);
        if (job == Job.SET) {
            entityData.set(DATA_TURN, Mth.wrapDegrees(heading() - getYRot()));
        }
        // It's shoved about till its hook's right over the place.
        Vec3 to = at.subtract(Vec3.directionFromRotation(0.0F, getYRot()).scale(reach(angle)));
        Vec3 off = new Vec3(to.x - getX(), 0.0, to.z - getZ());
        Vec3 step = off.length() < 0.07 ? off : off.normalize().scale(0.07);
        setPos(getX() + step.x, getY(), getZ() + step.z);
        if (off.length() < 0.02 && Math.abs(boom - angle) < 0.1F && (job == Job.HOOK || Math.abs(Mth.wrapDegrees(turn - entityData.get(DATA_TURN))) < 0.5F)) {
            swap();
        }
    }

    /** The moment itself: what's on the hook's in the car, or the other way round. */
    private void swap() {
        EngineSwap load = load();
        Workpiece on = car == null ? null : car.workpiece();
        // (Somebody may have been at it since.)
        Component no = on == null ? load.isEmpty() ? null : onStand(load) : load.isEmpty() ? EngineSwap.stuck(on, worker) : load.refusal(on, worker);
        if (no == null && on == null && load.isEmpty() && stand.engine() == null) {
            no = Component.translatable("hoist.reikocars.nothing");
        }
        if (no == null && car != null) {
            car.log().hands(worker);
        }
        if (no != null) {
            tell(worker, no);
        } else if (job == Job.HOOK) {
            float heading = heading();
            EngineSwap engine = on == null ? EngineSwap.of(stand.take()) : EngineSwap.out(on);
            setLoad(engine);
            turn = turnBefore = Mth.wrapDegrees(heading - getYRot());
            entityData.set(DATA_TURN, turn);
            sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
            sound(ModSounds.HYDRAULIC.get(), 0.6F, 0.9F);
        } else {
            if (on == null) {
                stand.put(load.engine());
            } else {
                load.in(on, worker);
                tell(worker, Component.translatable("hoist.reikocars.in", CustomPartItem.stack(load.load().get(PartSlot.ENGINE)).getHoverName()));
            }
            setLoad(EngineSwap.NOTHING);
            sound(SoundEvents.ANVIL_PLACE, 0.4F, 1.3F);
        }
        if (no == null && on != null && worker instanceof ServerPlayer mechanic) {
            com.reiko.cars.advancement.CarAdvancements.award(mechanic, job == Job.HOOK ? "hoist_out" : "hoist_in");
        }
        finish();
    }

    private void finish() {
        job = null;
        worker = null;
        car = null;
        stand = null;
        entityData.set(DATA_BOOM, load().isEmpty() ? EMPTY : CARRYING);
    }

    // ---- rolling about ----

    @Override
    public void tick() {
        super.tick();
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0.0F) {
            setDamage(getDamage() - 1.0F);
        }
        boomBefore = boom;
        turnBefore = turn;
        rolledBefore = rolled;
        double x = getX();
        double z = getZ();
        boom = Mth.approach(boom, entityData.get(DATA_BOOM), BOOM_SPEED);
        turn = Mth.approachDegrees(turn, entityData.get(DATA_TURN), TURN_SPEED);
        if (!shown) {
            shown = true;
            boom = boomBefore = entityData.get(DATA_BOOM);
            turn = turnBefore = entityData.get(DATA_TURN);
        }
        Player holder = holder();
        if (!level().isClientSide) {
            if (holder != null && (holder.isRemoved() || !holder.isAlive() || holder.isPassenger() || holder.isSpectator() || holder.distanceToSqr(this) > LOSE_HOLD * LOSE_HOLD)) {
                hold(null);
                holder = null;
            }
            if (job != null) {
                carryOn();
            } else {
                roll(holder);
            }
        } else if (holder != null) {
            // Every client that can see whoever's got it moves it along with them, and only minds the server if that's got somewhere else.
            roll(holder);
            if (lerpSteps > 0 && position().distanceToSqr(lerpX, lerpY, lerpZ) > 1.0) {
                setPos(lerpX, lerpY, lerpZ);
            }
            lerpSteps = 0;
        } else if (lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps--, lerpX, lerpY, lerpZ, lerpYaw, getXRot());
        }
        double gone = Math.sqrt((getX() - x) * (getX() - x) + (getZ() - z) * (getZ() - z));
        rolled += (float) (gone * 16.0 / 1.3 * Mth.RAD_TO_DEG);
        if (level().isClientSide && holder != null && gone > 0.05 && tickCount % 7 == 0) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.12F, 0.5F, false);
        }
    }

    /** Rolls it to where {@code holder}'s pushing it to, or lets it stand (or fall). */
    private void roll(@Nullable Player holder) {
        Vec3 way = Vec3.ZERO;
        if (holder != null) {
            Vec3 to = holder.position().add(Vec3.directionFromRotation(0.0F, holder.getYRot()).scale(AHEAD)).subtract(position()).multiply(1.0, 0.0, 1.0);
            double fastest = load().isEmpty() ? 0.42 : 0.24;
            way = to.length() > fastest ? to.normalize().scale(fastest) : to;
            setYRot(Mth.approachDegrees(getYRot(), holder.getYRot(), load().isEmpty() ? 14.0F : 8.0F));
        }
        double down = onGround() ? -0.04 : Math.max(-2.0, getDeltaMovement().y - 0.06);
        setDeltaMovement(way.x, down, way.z);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(0.0, onGround() ? 0.0 : down, 0.0);
    }

    @Override
    public float maxUpStep() {
        return 0.6F;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        lerpSteps = 4;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == DATA_LOAD && !level().isClientSide && holder() != null) {
            weigh(holder(), !load().isEmpty());
        }
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    /** (Whoever's got hold of it walks right up behind it.) */
    @Override
    public boolean canBeCollidedWith() {
        return entityData.get(DATA_HOLDER).isEmpty();
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return entity.canBeCollidedWith() && !(entity instanceof Player);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1.8, 0.6, 1.8);
    }

    // ---- breaking it, and saving it ----

    @Override
    protected Item getDropItem() {
        return ModItems.ENGINE_HOIST.get();
    }

    @Override
    protected void destroy(DamageSource source) {
        super.destroy(source);
        load().items().forEach(this::spawnAtLocation);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && holder() != null) {
            weigh(holder(), false);
        }
        super.remove(reason);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    /** Stands one on the ground where {@code player} put it, its back to them. */
    static void put(Level level, EngineHoist hoist, Player player) {
        level.addFreshEntity(hoist);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, hoist.position());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        EngineSwap load = load();
        if (!load.isEmpty()) {
            Build.CODEC.encodeStart(NbtOps.INSTANCE, load.load()).result().ifPresent(saved -> tag.put(LOAD, saved));
            tag.putFloat(CONDITION, load.condition());
            com.reiko.cars.service.Service.save(tag, load.service());
            tag.putFloat(TURNED, entityData.get(DATA_TURN));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        Build load = tag.contains(LOAD) ? Build.CODEC.parse(NbtOps.INSTANCE, tag.get(LOAD)).result().orElse(Build.EMPTY) : Build.EMPTY;
        setLoad(new EngineSwap(load, tag.contains(CONDITION) ? tag.getFloat(CONDITION) : 1.0F, com.reiko.cars.service.Service.load(tag)));
        entityData.set(DATA_TURN, tag.getFloat(TURNED));
    }
}
