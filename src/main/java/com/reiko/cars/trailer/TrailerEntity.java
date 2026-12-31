package com.reiko.cars.trailer;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.key.Keyed;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.repair.Repairable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * A trailer: a semi's box trailer full of cargo, tanker full of any fluid or car hauler carrying two cars; a camper
 * (bumper-pull, or a fifth-wheel one for the semi) to sleep and cook in; or a livestock trailer full of farm animals.
 *
 * <p>Hitched, a trailer rides its tractor the way a player rides a car: it's one of the tractor's passengers, so
 * Minecraft moves it straight after the tractor, every tick, on every side, and saves it with the tractor. Where it
 * goes is worked out here ({@link #followTractor}): the kingpin stays on the tractor's fifth wheel (or the coupler on a
 * pickup's tow ball) and the axles at the back trail behind, so the trailer swings out on turns and cuts corners as a real one does. Unhitched, it stands on
 * its landing legs where it was left.
 *
 * <p>Cars ride a car hauler the same way, as its passengers, so they go wherever it goes; and so do the animals in a
 * livestock trailer ({@link Livestock}).
 *
 * <p>A camper parked on its own sets up camp: its awning, steps, stabilizer jacks and camp chairs fold out (and the
 * chairs can be sat in). Its stove cooks food while it's parked, and its beds can be slept in ({@link CamperLife}).
 *
 * <p>Trailers wear out too, though they have no engine: their tires wear as they're towed (faster loaded and off the
 * road), their brakes whenever the tractor brakes, and their body when the rig crashes or jackknifes. Worn trailer
 * brakes and tires make the rig slower to stop, a battered trailer slows it down, and one with a part worn out can't
 * be towed: the rig breaks down until it's unhitched or the trailer is repaired.
 */
public class TrailerEntity extends VehicleEntity implements Repairable, Keyed, BedsAboard {
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_LOCKED = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    /** The lock its keys fit (0 before any are cut). */
    private static final EntityDataAccessor<Long> DATA_LOCK_CODE = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.LONG);
    private static final byte FLASH_EVENT = 101;
    private static final EntityDataAccessor<Integer> DATA_FLUID = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FLUID_AMOUNT = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CarCondition> DATA_CONDITION = SynchedEntityData.defineId(TrailerEntity.class, ModDataSerializers.CONDITION);
    /** A camper's camp set up, or a livestock trailer's ramp down. */
    private static final EntityDataAccessor<Boolean> DATA_DEPLOYED = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.BOOLEAN);
    /** A camper's stove alight. */
    private static final EntityDataAccessor<Boolean> DATA_STOVE_LIT = SynchedEntityData.defineId(TrailerEntity.class, EntityDataSerializers.BOOLEAN);
    /** A trailer's two axles carry four wheels. */
    public static final int WHEELS = 4;
    /** The share of a crash the rig's trailer takes: its load shoves it into the cab. */
    public static final double CRASH_SHARE = 0.5;

    /** Set by the client: opens the tanker's screen. */
    public static Consumer<TrailerEntity> openTankerScreen = trailer -> {
    };

    /** How long a camper stands unhitched before its camp unfolds, in ticks. */
    private static final int CAMP_DELAY = 20;
    /** How long a livestock trailer stands unhitched before its ramp drops, in ticks. */
    private static final int RAMP_DELAY = 10;

    private final TrailerType type;
    private final SimpleContainer cargo;
    private final FluidTank tank;
    private final TrailerPart[] parts;
    /** How far ahead of its middle each of them is, but for a camper's chairs. */
    private final double[] partOffsets;
    /** A camper's stove: food, fuel, and what's cooked. */
    private final CamperStove stove;
    private String ownerName = "";
    /** Ticks left of the lights flashing for a key's lock or unlock. Client-side. */
    private int flashTicks;
    /** Where the axles are, on the ground, while hitched. Null until the trailer has been placed behind a tractor. */
    @Nullable
    private Vec3 axle;
    private CarCondition condition = CarCondition.NEW;
    /** Swung all the way round against the tractor last tick. */
    private boolean jackknifed;

    // Lerping toward the server's position, on clients, while parked
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;

    // Client-side animation
    private float wheelAngle;
    private float wheelAngleO;
    /** How far a camper's camp, or a livestock trailer's ramp, has unfolded, 0 to 1. Client-side. */
    private float deployAnim;
    private float deployAnimO;

    /** Ticks it has stood unhitched, up to a while. Server side. */
    private int parkedTicks;
    /** Ticks it has stood still, hitched or not, up to a while. */
    private int stillTicks;
    @Nullable
    private Vec3 lastPosition;
    /** Ticks left of a hitched livestock trailer's ramp being down, while animals go in or out. Server side. */
    private int rampTicks;
    /** Animals just let out on a lead, and the game time until which they won't walk back in up the ramp. Server side. */
    private final Map<UUID, Long> justLetOut = new HashMap<>();
    /** Who's asleep in a camper's beds, and in which. Server side, not saved (sleepers wake when they leave). */
    private final Map<Player, CamperLife.Sleeper> sleepers = new HashMap<>();

    public TrailerEntity(EntityType<? extends TrailerEntity> entityType, Level level, TrailerType type) {
        super(entityType, level);
        this.type = type;
        this.blocksBuilding = true;
        List<TrailerPart> pieces = new ArrayList<>();
        this.partOffsets = type.partOffsets();
        for (int i = 0; i < partOffsets.length; i++) {
            pieces.add(new TrailerPart(this, type.partWidth(), type.height, partOffsets[i] > 0.0 ? TrailerPart.Role.FRONT : TrailerPart.Role.BACK, i));
        }
        for (int chair = 0; chair < CampLayout.chairs(type).size(); chair++) {
            pieces.add(new TrailerPart(this, 0.8F, 1.0F, TrailerPart.Role.CHAIR, chair));
        }
        this.parts = pieces.toArray(TrailerPart[]::new);
        // Part ids follow the trailer's, so the client can match them up (as the ender dragon's do).
        setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
        this.cargo = new SimpleContainer(Math.max(1, type.cargoRows) * 9) {
            @Override
            public boolean stillValid(Player player) {
                return TrailerEntity.this.isAlive() && player.distanceToSqr(TrailerEntity.this) < 100.0;
            }
        };
        this.tank = new FluidTank(Math.max(1, type.tankBuckets) * 1000) {
            @Override
            protected void onContentsChanged() {
                syncFluid();
            }
        };
        this.stove = new CamperStove(this);
        this.entityData.set(DATA_COLOR, type.defaultColor);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, 0xFFFFFF);
        builder.define(DATA_LOCKED, false);
        builder.define(DATA_LOCK_CODE, 0L);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_FLUID, 0);
        builder.define(DATA_FLUID_AMOUNT, 0);
        builder.define(DATA_CONDITION, CarCondition.NEW);
        builder.define(DATA_DEPLOYED, false);
        builder.define(DATA_STOVE_LIT, false);
    }

    public TrailerType trailerType() {
        return type;
    }

    // ---- what it's like: the kind it is says, unless it's one that somebody's built (com.reiko.cars.custom.CustomTrailer) ----

    /** How far ahead of its middle its body starts, and how far behind it ends, in blocks. */
    public double ahead() {
        return type.length / 2.0;
    }

    public double behind() {
        return type.length / 2.0;
    }

    /** How far behind its middle the point it turns about is. */
    public double axleBack() {
        return type.axleBack();
    }

    /** How far ahead of its middle its coupler or its kingpin is. */
    public double couplerForward() {
        return type.couplerForward();
    }

    public double wheelRadius() {
        return type.wheelRadius();
    }

    /** How wide it is, and how wide each of the boxes that cover its length is; and how far ahead of its middle the {@code i}th of those is. */
    public double across() {
        return type.width;
    }

    protected float boxWidth() {
        return type.partWidth();
    }

    protected double boxAt(int i) {
        return partOffsets[i];
    }

    /** How high it is {@code along} blocks ahead of its middle. */
    protected float heightAt(double along) {
        return type.height;
    }

    /** Rows of nine slots, and buckets, that it holds. */
    public int cargoRows() {
        return type.cargoRows;
    }

    public int tankBuckets() {
        return type.tankBuckets;
    }

    /** Whether farm animals ride in it, and the pens they stand in. */
    public boolean carriesLivestock() {
        return type.carriesLivestock();
    }

    public Livestock.Pens pens() {
        return Livestock.Pens.of(type);
    }

    /** Where an animal in {@code place} of its pens stands, in pixels: ahead of its middle, to its right, and up. */
    protected double[] penSpot(Livestock.Place place) {
        return new double[] {place.along(), place.across(), pens().floor()};
    }

    /** Whether vehicles can ride on it at all, and whether there's room on it for {@code car}. */
    public boolean carriesCars() {
        return type.carSlots > 0;
    }

    public boolean takes(CarEntity car) {
        return carriesCars() && car.carType().fitsOnHauler() && cars().size() < type.carSlots;
    }

    /** Where {@code car} stands on it. */
    protected Vec3 carPosition(CarEntity car) {
        int slot = Math.max(0, cars().indexOf(car));
        return position().add(forward().scale(TrailerType.carSlotForward(slot))).add(0.0, TrailerType.DECK_HEIGHT / 16.0, 0.0);
    }

    /** How far {@code car}'s nose is up on it, in degrees, where its deck slopes. */
    protected float carPitch(CarEntity car) {
        return 0.0F;
    }

    /** Told when {@code car} has driven aboard, or off. */
    public void loaded(CarEntity car, Player driver) {
        driver.displayClientMessage(Component.translatable("trailer.reikocars.loaded", cars().size(), type.carSlots), true);
    }

    /** How much further off than usual it can be hitched up from. */
    public double hitchReach() {
        return 0.0;
    }

    /** How hard it is to pull, against a finished trailer with something in it: 1 is as hard, 0 nothing at all. */
    public double pull() {
        return 1.0;
    }

    /** What it weighs, load and all, in kilos. */
    public double mass() {
        return 60.0 * type.length * type.width * type.height;
    }

    /**
     * A winch moves it by {@code way}, and turns it {@code turn} degrees: on the server, while it stands on its own. It stops at
     * whatever's in its way.
     */
    public void tug(Vec3 way, float turn) {
        if (isPassenger() || blockedAt(new Pose(position().add(way), getYRot() + turn))) {
            return;
        }
        setYRot(getYRot() + turn);
        move(MoverType.SELF, way);
    }

    /** How much of what the tractor's brakes could do is left with this pushing it. */
    public double braking() {
        return 0.4 + 0.6 * condition().braking() * condition().grip();
    }

    /** Whether it can be towed as it is, and why not. */
    public boolean canBeTowed() {
        return !isBrokenDown();
    }

    public Component whyNotTowed() {
        // A trailer with a part worn out can't be towed: it has to be fixed where it stands.
        Part broken = condition().brokenPart();
        return Component.translatable("trailer.reikocars.too_worn_to_hitch", getDisplayName(), (broken == null ? Part.BODY : broken).displayName());
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < parts.length; i++) {
            parts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    // ---- paint, owner, lock (as for cars) ----

    /** Its paint: a color, and on one that's built by hand a finish too (see {@link Paint}). */
    public int color() {
        return entityData.get(DATA_COLOR);
    }

    public void setColor(int paint) {
        entityData.set(DATA_COLOR, type.isCustom() ? Paint.tidy(paint) : Paint.rgb(paint));
    }

    public boolean isLocked() {
        return entityData.get(DATA_LOCKED);
    }

    public void setLocked(boolean locked) {
        entityData.set(DATA_LOCKED, locked);
    }

    @Nullable
    public UUID owner() {
        return entityData.get(DATA_OWNER).orElse(null);
    }

    public String ownerName() {
        return ownerName;
    }

    public void setOwner(@Nullable Player player) {
        entityData.set(DATA_OWNER, Optional.ofNullable(player).map(Entity::getUUID));
        ownerName = player == null ? "" : player.getGameProfile().getName();
    }

    public boolean isOwner(Player player) {
        return player.getUUID().equals(owner());
    }

    /** Who may open, hitch or load it: anyone unless it's locked, and then its owner, admins and anyone with its key. */
    public boolean canBeUsedBy(Player player) {
        return !isLocked() || owner() == null || isOwner(player) || player.hasPermissions(2) || CarKeys.holds(player, lockCode());
    }

    // ---- keys ----

    @Override
    public long lockCode() {
        return entityData.get(DATA_LOCK_CODE);
    }

    @Override
    public void setLockCode(long code) {
        entityData.set(DATA_LOCK_CODE, code);
    }

    @Override
    public String nameKey() {
        return "entity.reikocars." + type.id();
    }

    /** Locks or unlocks it for its owner or someone with its key; false, changing nothing, for anyone else. */
    @Override
    public boolean toggleLock(ServerPlayer player) {
        if (owner() == null || !(canManage(player) || CarKeys.holds(player, lockCode()))) {
            return false;
        }
        setLocked(!isLocked());
        playSound(ModSounds.LOCK.get(), 0.7F, isLocked() ? 1.0F : 1.3F);
        level().broadcastEntityEvent(this, FLASH_EVENT);
        player.displayClientMessage(Component.translatable(isLocked() ? "trailer.reikocars.now_locked" : "trailer.reikocars.now_unlocked"), true);
        return true;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == FLASH_EVENT) {
            flashTicks = 12;
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Who may pick it up, repaint it or lock it: its owner, an admin, or anyone if nobody owns it. */
    public boolean canManage(Player player) {
        return owner() == null || isOwner(player) || player.hasPermissions(2);
    }

    // ---- cargo and fluid ----

    /** The box trailer's 54 slots. */
    public SimpleContainer cargo() {
        return cargo;
    }

    /** The tanker's tank: 64 buckets of any one fluid. */
    public FluidTank tank() {
        return tank;
    }

    protected void syncFluid() {
        FluidStack fluid = tank.getFluid();
        entityData.set(DATA_FLUID, fluid.isEmpty() ? 0 : BuiltInRegistries.FLUID.getId(fluid.getFluid()));
        entityData.set(DATA_FLUID_AMOUNT, fluid.getAmount());
    }

    /** What's in the tank, as the client sees it. */
    public FluidStack shownFluid() {
        int amount = entityData.get(DATA_FLUID_AMOUNT);
        Fluid fluid = BuiltInRegistries.FLUID.byId(entityData.get(DATA_FLUID));
        return amount <= 0 || fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    /** The cars on a car hauler, front first. */
    public List<CarEntity> cars() {
        return getPassengers().stream().filter(CarEntity.class::isInstance).map(CarEntity.class::cast).toList();
    }

    // ---- wear and tear ----

    @Override
    public CarCondition condition() {
        return level().isClientSide ? entityData.get(DATA_CONDITION) : condition;
    }

    /** Sets the trailer's wear and tear, telling the tractor's driver when a part runs low or gives out. Server side. */
    @Override
    public void setCondition(CarCondition newCondition) {
        CarCondition before = condition;
        condition = newCondition;
        if (newCondition.differs(entityData.get(DATA_CONDITION), 0.005F) || newCondition.isNew()) {
            entityData.set(DATA_CONDITION, newCondition);
        }
        if (level().isClientSide || tractor() == null) {
            return;
        }
        Part brokeNow = CarsConfig.get(CarsConfig.BREAKDOWNS) ? newCondition.brokenPart() : null;
        if (brokeNow != null && before.brokenPart() == null) {
            if (brokeNow == Part.TIRES) {
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.35F, 1.9F); // a blowout
            } else {
                playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 0.8F, 0.6F);
            }
            tellDriver(Component.translatable("car.reikocars.trailer_broke_down." + brokeNow.id()));
            return;
        }
        for (Part part : Part.WEAR) {
            CarCondition.Level was = before.level(part);
            CarCondition.Level now = newCondition.level(part);
            if (now.ordinal() > was.ordinal() && now != CarCondition.Level.BROKEN) {
                tellDriver(Component.translatable("car.reikocars.trailer_part_" + now.name().toLowerCase(java.util.Locale.ROOT),
                        part.displayName(), CarCondition.percent(newCondition.get(part))));
            }
        }
    }

    /** Whether a worn-out part keeps the trailer from being towed. */
    public boolean isBrokenDown() {
        return CarsConfig.get(CarsConfig.BREAKDOWNS) && condition().brokenPart() != null;
    }

    protected final void tellDriver(Component message) {
        CarEntity tractor = tractor();
        if (tractor != null && tractor.getControllingPassenger() instanceof Player player) {
            player.displayClientMessage(message, true);
        }
    }

    /** A trailer has tires, brakes and a body, but no oil or engine. */
    @Override
    public boolean hasPart(Part part) {
        return part == Part.TIRES || part == Part.BRAKES || part == Part.BODY;
    }

    @Override
    public int wheelCount() {
        return WHEELS;
    }

    @Override
    public boolean isHeavy() {
        return true;
    }

    @Override
    public Component kindName() {
        return Component.translatable("entity.reikocars." + type.id());
    }

    /** Fuel delivered to pumps not yet paid as a whole bucket, in millibuckets (not saved). */
    private int deliveredRemainder;

    /**
     * Adds {@code millibuckets} delivered to pumps, and takes the whole buckets back out for paying: returns them,
     * in millibuckets, keeping the rest for next time.
     */
    public int addDelivered(int millibuckets) {
        int total = deliveredRemainder + millibuckets;
        deliveredRemainder = total % 1000;
        return total - deliveredRemainder;
    }

    /** How full it is, 0 to 1: a loaded trailer is harder on its tires. */
    public double fullness() {
        if (type.cargoRows > 0) {
            return usedSlots() / (double) cargo.getContainerSize();
        }
        if (type.tankBuckets > 0) {
            return tank.getFluidAmount() / (double) tank.getCapacity();
        }
        if (type.carriesLivestock()) {
            return Livestock.fullness(this);
        }
        return type.carSlots > 0 ? cars().size() / (double) type.carSlots : 0.0;
    }

    /** How many of its cargo's slots have something in them. */
    protected int usedSlots() {
        int used = 0;
        for (int slot = 0; slot < cargo.getContainerSize(); slot++) {
            if (!cargo.getItem(slot).isEmpty()) {
                used++;
            }
        }
        return used;
    }

    /** The farm animals riding in a livestock trailer, front first. */
    public List<Entity> animals() {
        return getPassengers().stream().filter(passenger -> !(passenger instanceof CarEntity)).toList();
    }

    /** How much faster than empty its load wears it out. */
    protected double strain() {
        return 1.0 + 0.4 * fullness();
    }

    /** The tractor braked: the trailer's brakes did their share, and a skid scrubbed its tires. Server side. */
    public void brakeWear(double braked, double skidded) {
        setCondition(condition.afterBraking(braked, skidded, strain(), CarsConfig.get(CarsConfig.WEAR)));
    }

    /** The trailer took a knock at {@code impact} blocks per tick, with a clang if {@code loud}. Server side. */
    public void crash(double impact, boolean loud) {
        if (impact <= CarCondition.CRASH_THRESHOLD) {
            return;
        }
        double damage = CarsConfig.get(CarsConfig.CRASH_DAMAGE);
        if (damage > 0.0) {
            setCondition(condition.with(Part.BODY, condition.afterCrash(impact, damage).body()));
        }
        if (loud) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.NEUTRAL,
                    (float) Math.min(1.2, 0.4 + impact), 0.6F);
            if (level() instanceof ServerLevel server) {
                Vec3 nose = position().add(forward().scale(ahead()));
                server.sendParticles(ParticleTypes.CRIT, nose.x, getY() + 1.5, nose.z, 10, 0.8, 0.4, 0.8, 0.2);
            }
        }
    }

    /** Wear from being towed {@code moved} blocks this tick. Server side. */
    protected void wearFromTowing(double moved) {
        if (moved <= 0.0 || moved > 8.0) {
            return; // standing still, or teleported
        }
        BlockPos under = BlockPos.containing(getX(), getY() - 0.2, getZ());
        double tires = level().getBlockState(under).is(CarEntity.OFF_ROAD) || level().getBlockState(blockPosition()).is(CarEntity.OFF_ROAD)
                ? 2.5 : 1.0;
        setCondition(condition.afterRolling(moved, tires, strain(), CarsConfig.get(CarsConfig.WEAR)));
    }

    // ---- where its parts are ----

    /** The way the trailer faces, flat. */
    public Vec3 forward() {
        return fromYaw(getYRot());
    }

    private static Vec3 fromYaw(float yaw) {
        float radians = yaw * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(radians), 0.0, Mth.cos(radians));
    }

    /** The way to the trailer's right (its curb side, where a camper's door is), flat. */
    public Vec3 right() {
        Vec3 forward = forward();
        return new Vec3(-forward.z, 0.0, forward.x);
    }

    /** The kingpin, which sits on a tractor's fifth wheel, or a bumper-pull's coupler, which sits on a tow ball. */
    public Vec3 coupler() {
        return position().add(forward().scale(couplerForward())).add(0.0, type.couplerHeight(), 0.0);
    }

    /** The middle of the back end, where cars drive onto a car hauler and animals walk into a livestock trailer. */
    public Vec3 rear() {
        return position().add(forward().scale(-behind()));
    }

    /** {@code spot} (in the model's pixels: x to the right, y up, z toward the back) where the trailer stands now. */
    public Vec3 toWorld(CampLayout.Spot spot) {
        return position().add(right().scale(spot.x() / 16.0)).add(0.0, spot.y() / 16.0, 0.0).add(forward().scale(-spot.z() / 16.0));
    }

    /** The tractor pulling it, if it's hitched. */
    @Nullable
    public CarEntity tractor() {
        return getVehicle() instanceof CarEntity car ? car : null;
    }

    /**
     * Puts the trailer behind {@code tractor}: kingpin on the fifth wheel (or coupler on the ball), pointing from where
     * its axles were toward the hitch. Called by the tractor every tick while hitched, on the server and on every
     * client.
     */
    public void followTractor(CarEntity tractor) {
        Vec3 hitch = tractor.hitchPoint(type);
        if (axle == null) {
            Vec3 forward = forward();
            axle = new Vec3(getX() - forward.x * axleBack(), 0.0, getZ() - forward.z * axleBack());
        }
        double dx = hitch.x - axle.x;
        double dz = hitch.z - axle.z;
        float yaw = dx * dx + dz * dz < 1.0E-6 ? getYRot() : (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
        // No folding back on itself: a trailer can only swing so far round. Getting there (usually backing up
        // badly) jackknifes it: it slams into the cab.
        float relative = Mth.wrapDegrees(yaw - tractor.getYRot());
        boolean folded = Math.abs(relative) > type.maxArticulation();
        if (folded) {
            yaw = tractor.getYRot() + Math.copySign(type.maxArticulation(), relative);
        }
        if (type.isCarried()) {
            yaw = tractor.getYRot(); // held up by the tractor's own arms, it goes where they do
            folded = false;
        }
        yaw = getYRot() + Mth.wrapDegrees(yaw - getYRot()); // keep turning smoothly, never jumping by 360
        Vec3 direction = fromYaw(yaw);
        double couplerToAxle = couplerForward() + axleBack();
        axle = new Vec3(hitch.x - direction.x * couplerToAxle, 0.0, hitch.z - direction.z * couplerToAxle);
        Vec3 before = position();
        setYRot(yaw);
        setPos(hitch.x - direction.x * couplerForward(), hitch.y - type.couplerHeight(), hitch.z - direction.z * couplerForward());
        updateParts();
        Vec3 moved = position().subtract(before);
        if (level().isClientSide) {
            spinWheels(moved);
        } else {
            double distance = moved.horizontalDistance();
            wearFromTowing(distance);
            if (folded && !jackknifed && distance > 0.03 && distance < 8.0) {
                crash(CarCondition.CRASH_THRESHOLD + 0.1 + distance * 2.0, true);
            }
            jackknifed = folded;
        }
    }

    private void spinWheels(Vec3 moved) {
        if (moved.lengthSqr() < 64.0) { // not a teleport
            wheelAngle += (float) (moved.dot(forward()) / wheelRadius());
        }
    }

    private void updateParts() {
        Vec3 forward = forward();
        List<CampLayout.Spot> chairs = CampLayout.chairs(type);
        for (TrailerPart part : parts) {
            part.xo = part.getX();
            part.yo = part.getY();
            part.zo = part.getZ();
            part.xOld = part.xo;
            part.yOld = part.yo;
            part.zOld = part.zo;
            if (part.role() == TrailerPart.Role.CHAIR) {
                Vec3 chair = toWorld(chairs.get(part.index()));
                part.setPos(chair.x, getY(), chair.z);
            } else {
                double along = boxAt(part.index());
                part.setSize(boxWidth(), heightAt(along));
                part.setPos(getX() + forward.x * along, getY(), getZ() + forward.z * along);
            }
        }
    }

    // ---- ticking ----

    @Override
    public void tick() {
        if (flashTicks > 0) {
            flashTicks--;
        }
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0.0F) {
            setDamage(getDamage() - 1.0F);
        }
        super.tick();
        wheelAngleO = wheelAngle;
        tickStanding();
        if (!isPassenger()) {
            axle = null;
            if (level().isClientSide) {
                tickLerp();
            } else {
                // Parked on its legs: it only falls.
                double vy = isNoGravity() || onGround() ? 0.0 : (getDeltaMovement().y - 0.08) * 0.98;
                setDeltaMovement(0.0, vy, 0.0);
                if (vy != 0.0) {
                    move(MoverType.SELF, getDeltaMovement());
                }
            }
            updateParts();
            if (level().isClientSide) {
                spinWheels(position().subtract(xo, yo, zo));
            }
        }
    }

    /** Camp, stove, ramp and sleepers: what a trailer does standing (or, for some of it, rolling) along. */
    private void tickStanding() {
        Vec3 here = position();
        stillTicks = lastPosition != null && here.distanceToSqr(lastPosition) < 1.0E-4 ? Math.min(stillTicks + 1, 1000) : 0;
        lastPosition = here;
        if (level().isClientSide) {
            deployAnimO = deployAnim;
            float target = deployed() ? 1.0F : 0.0F;
            float step = type.camper ? 1.0F / 30.0F : 1.0F / 12.0F;
            if (tickCount < 3) {
                deployAnim = deployAnimO = target; // just come into view: as it is, without unfolding all over again
            }
            deployAnim = deployAnim < target ? Math.min(target, deployAnim + step) : Math.max(target, deployAnim - step);
            if (stoveLit() && random.nextInt(6) == 0) {
                Vec3 vent = toWorld(CampLayout.vent(type));
                level().addParticle(ParticleTypes.SMOKE, vent.x, vent.y, vent.z, 0.0, 0.04, 0.0);
            }
            return;
        }
        parkedTicks = isPassenger() ? 0 : Math.min(parkedTicks + 1, 1000);
        if (type.camper) {
            entityData.set(DATA_DEPLOYED, parkedTicks >= CAMP_DELAY);
            stove.tick(!isPassenger());
            entityData.set(DATA_STOVE_LIT, stove.lit() && !isPassenger());
            CamperLife.tickSleepers(this);
        } else if (hasRamp()) {
            if (rampTicks > 0) {
                rampTicks--;
            }
            entityData.set(DATA_DEPLOYED, rampDown(parkedTicks >= RAMP_DELAY) || rampTicks > 0);
        }
        if (carriesLivestock()) {
            if (deployed() && tickCount % 5 == 0) {
                long now = level().getGameTime();
                justLetOut.values().removeIf(until -> until < now);
                Livestock.loadAtRamp(this);
            }
        }
    }

    /** Whether it has a ramp (or a gate) that goes up and down. */
    protected boolean hasRamp() {
        return carriesLivestock();
    }

    /** Whether its ramp's down, when nothing's going in or out: a livestock trailer's is whenever it's parked. */
    protected boolean rampDown(boolean parked) {
        return parked && carriesLivestock();
    }

    /** A camper's camp is set up, or a livestock trailer's ramp is down. */
    public boolean deployed() {
        return entityData.get(DATA_DEPLOYED);
    }

    /** A camper's camp is set up: awning out, chairs out. */
    public boolean campOut() {
        return type.camper && deployed();
    }

    /** How far the camp (or ramp) has unfolded, 0 to 1. Client-side. */
    public float deployAmount(float partialTick) {
        return Mth.lerp(partialTick, deployAnimO, deployAnim);
    }

    /** Drops a hitched livestock trailer's ramp for {@code ticks}, while animals go in or out. */
    public void openRampFor(int ticks) {
        rampTicks = Math.max(rampTicks, ticks);
        entityData.set(DATA_DEPLOYED, true);
    }

    /** Remembers that {@code animal} was just led out, so it doesn't walk straight back in up the ramp. */
    public void letOut(Entity animal) {
        justLetOut.put(animal.getUUID(), level().getGameTime() + 100);
    }

    /** Whether {@code animal} was let out on a lead a moment ago. */
    public boolean justLetOut(Entity animal) {
        Long until = justLetOut.get(animal.getUUID());
        return until != null && until >= level().getGameTime();
    }

    /** Whether it's being pulled along (or has been, in the last quarter second). Unhitched, it stands still. */
    public boolean isMoving() {
        return isPassenger() && stillTicks < 5;
    }

    /** Whether it's been parked, unhitched, for a while. Server side. */
    public boolean isParked() {
        return !isPassenger() && parkedTicks >= CAMP_DELAY;
    }

    /** A camper's stove. */
    public CamperStove stove() {
        return stove;
    }

    public boolean stoveLit() {
        return entityData.get(DATA_STOVE_LIT);
    }

    @Override
    public Map<Player, CamperLife.Sleeper> sleepers() {
        return sleepers;
    }

    @Override
    public int beds() {
        return CampLayout.beds(type).size();
    }

    @Override
    public Vec3 bedSpot(int bed) {
        return toWorld(CampLayout.beds(type).get(bed).head());
    }

    @Override
    public Vec3 feetWay(int bed) {
        return CampLayout.beds(type).get(bed).feetBack() ? forward().scale(-1.0) : right();
    }

    @Override
    public Vec3 bedDoor() {
        return toWorld(CampLayout.door(type));
    }

    @Override
    public float doorYaw() {
        return getYRot() + 90.0F;
    }

    @Override
    public boolean isRolling() {
        return isPassenger();
    }

    @Override
    public String noBed(boolean rolling) {
        return rolling ? "trailer.reikocars.camper.park_to_sleep" : "trailer.reikocars.camper.beds_full";
    }

    @Override
    public String nightIn() {
        return "camper";
    }

    /** Sits {@code player} in camp chair {@code chair}, if the camp is set up. */
    public InteractionResult sitOnChair(Player player, int chair) {
        if (!campOut()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            CamperLife.sit(player, this, chair);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private void tickLerp() {
        if (lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYRot, getXRot());
            lerpSteps--;
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYRot = yRot;
        lerpSteps = 5;
    }

    @Override
    public double lerpTargetX() {
        return lerpSteps > 0 ? lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return lerpSteps > 0 ? lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return lerpSteps > 0 ? lerpZ : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return lerpSteps > 0 ? (float) lerpYRot : getYRot();
    }

    public float wheelAngle(float partialTick) {
        return Mth.lerp(partialTick, wheelAngleO, wheelAngle);
    }

    /** Lit while it's hitched to a tractor with its engine running. */
    public boolean lightsOn() {
        CarEntity tractor = tractor();
        return (tractor != null && (tractor.isEngineRunning() || tractor.lightsFlashing()
                || (tractor.alarmOn() && com.reiko.cars.car.CarSignals.blinkOn(tractor)))) || (flashTicks > 0 && (flashTicks / 3) % 2 == 1);
    }

    // ---- cars riding a car hauler ----

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof CarEntity car ? takes(car) : carriesLivestock() && Livestock.is(passenger) && Livestock.fits(this, passenger);
    }

    /** Where the animals stand, worked out once a tick (for the passengers as they are then). */
    @Nullable
    private List<Livestock.Place> stockPlaces;
    private List<Entity> stockPlacesFor = List.of();

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (carriesLivestock() && !(passenger instanceof CarEntity)) {
            List<Entity> animals = animals();
            if (stockPlaces == null || !animals.equals(stockPlacesFor)) {
                stockPlaces = Livestock.layout(pens(), animals);
                stockPlacesFor = animals;
            }
            int index = animals.indexOf(passenger);
            Livestock.Place place = stockPlaces != null && index >= 0 && index < stockPlaces.size() ? stockPlaces.get(index) : new Livestock.Place(0, 0);
            double[] spot = penSpot(place);
            Vec3 at = position().add(forward().scale(spot[0] / 16.0)).add(right().scale(spot[1] / 16.0)).add(0.0, spot[2] / 16.0, 0.0);
            at = swung(at);
            callback.accept(passenger, at.x, at.y, at.z);
            passenger.setYRot(getYRot() + swing());
            passenger.setYBodyRot(getYRot() + swing());
            if (passenger instanceof LivingEntity living) {
                living.yBodyRotO = getYRot() + swing();
            }
            return;
        }
        if (!(passenger instanceof CarEntity car)) {
            super.positionRider(passenger, callback);
            return;
        }
        Vec3 at = swung(carPosition(car));
        callback.accept(passenger, at.x, at.y, at.z);
        car.setTowPitch(carPitch(car));
        car.setYRot(getYRot() + swing());
    }

    /** How far round its coupler it's swinging behind the tractor just now, in degrees, as it's drawn. What's on it swings with it. */
    protected float swing() {
        return 0.0F;
    }

    private Vec3 swung(Vec3 at) {
        float swing = swing();
        if (swing == 0.0F) {
            return at;
        }
        Vec3 coupler = coupler();
        return at.subtract(coupler).yRot(-swing * Mth.DEG_TO_RAD).add(coupler);
    }

    @Nullable
    @Override
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        return null;
    }

    /** Animals getting out (or tipped out when the trailer's picked up) go down the ramp. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (carriesLivestock()) {
            return Livestock.outside(this, passenger, 0);
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        stockPlaces = null;
    }

    // ---- interaction ----

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        InteractionResult keyed = CarKeys.useOn(this, player, hand);
        if (keyed != null) {
            return keyed;
        }
        if (player.isSecondaryUseActive() && held.isEmpty()) {
            if (owner() == null || !(canManage(player) || CarKeys.holds(player, lockCode()))) {
                return refuse(player, Component.translatable("trailer.reikocars.not_yours", ownerName));
            }
            if (player instanceof ServerPlayer serverPlayer) {
                toggleLock(serverPlayer);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof DyeItem dye) {
            if (!canManage(player)) {
                return refuse(player, Component.translatable("trailer.reikocars.not_yours", ownerName));
            }
            int rgb = dye.getDyeColor().getTextureDiffuseColor() & 0xFFFFFF;
            if (rgb != color()) {
                if (!level().isClientSide) {
                    setColor(rgb);
                    held.consume(1, player);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        if (!canBeUsedBy(player)) {
            return refuse(player, Component.translatable("trailer.reikocars.locked"));
        }
        use(player, hand, held);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Right-clicked by somebody who may use it: opens it, fills it, or lets out what's in it. On both sides. */
    protected void use(Player player, InteractionHand hand, ItemStack held) {
        switch (type) {
            case BOX_TRAILER -> {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.sixRows(id, inventory, cargo), getDisplayName()));
                }
            }
            case TANKER_TRAILER -> {
                useTank(player, hand, held);
            }
            case CAR_HAULER -> {
                if (!level().isClientSide) {
                    player.displayClientMessage(Component.translatable("trailer.reikocars.hauler_help", cars().size(), type.carSlots), true);
                }
            }
            case CAMPER, FIFTH_WHEEL_CAMPER -> {
                if (player instanceof ServerPlayer serverPlayer) {
                    CamperMenu.open(serverPlayer, this);
                }
            }
            case LIVESTOCK_TRAILER, SEMI_LIVESTOCK_TRAILER -> {
                if (player instanceof ServerPlayer serverPlayer) {
                    Livestock.interact(serverPlayer, hand, this);
                }
            }
            default -> {
            }
        }
    }

    /** A bucket in or out of its tank, or with nothing of the sort in hand, the tanker's screen. */
    protected final void useTank(Player player, InteractionHand hand, ItemStack held) {
        if (FluidUtil.getFluidHandler(held).isPresent()) {
            if (!level().isClientSide && !FluidUtil.interactWithFluidHandler(player, hand, tank)) {
                player.displayClientMessage(Component.translatable("trailer.reikocars.tank_wont_take"), true);
            }
        } else if (level().isClientSide) {
            openTankerScreen.accept(this);
        }
    }

    protected final InteractionResult refuse(Player player, Component message) {
        if (!level().isClientSide) {
            player.displayClientMessage(message, true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ---- physical properties ----

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    /**
     * Solid, along its whole length (with its parts): other vehicles, players and mobs bump into it and can stand on it.
     * Its own tractor and the cars it carries don't (see {@link #collidesWith}).
     */
    @Override
    public boolean canBeCollidedWith() {
        return !isRemoved();
    }

    /**
     * Whether {@code car} bumps into {@code piece} (a trailer, or one of a trailer's parts). Not its own rig's trailer;
     * and a semi backs under the front of a trailer standing on its legs, to hitch it, so it only meets the back.
     */
    public static boolean collidesWith(CarEntity car, Entity piece) {
        TrailerEntity trailer = piece instanceof TrailerPart part ? part.getParent() : piece instanceof TrailerEntity t ? t : null;
        if (trailer == null) {
            return true;
        }
        if (trailer.getRootVehicle() == car.getRootVehicle()) {
            return false;
        }
        if (trailer.trailerType().isSemiTrailer() && car.carType().isTractor() && trailer.tractor() == null) {
            return piece instanceof TrailerPart part && !part.front();
        }
        return true;
    }

    // ---- walls ----

    /** Where it would stand, and which way it'd face, if its tractor's hitch were at {@code hitch}. */
    public record Pose(Vec3 position, float yaw) {
    }

    /** {@link #followTractor}'s sums, without moving it: where it'd go behind a hitch at {@code hitch}. */
    public Pose poseBehind(Vec3 hitch, float tractorYaw) {
        Vec3 from = axle != null ? axle : position().subtract(forward().scale(axleBack()));
        double dx = hitch.x - from.x;
        double dz = hitch.z - from.z;
        float yaw = dx * dx + dz * dz < 1.0E-6 ? getYRot() : (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
        float relative = Mth.wrapDegrees(yaw - tractorYaw);
        if (Math.abs(relative) > type.maxArticulation()) {
            yaw = tractorYaw + Math.copySign(type.maxArticulation(), relative);
        }
        Vec3 direction = fromYaw(yaw);
        return new Pose(new Vec3(hitch.x - direction.x * couplerForward(), hitch.y - type.couplerHeight(),
                hitch.z - direction.z * couplerForward()), yaw);
    }

    /**
     * Whether the trailer's body, standing at {@code pose}, is in a wall: boxes a block apart down its length, from a
     * block up (so it rides over curbs and steps, as its tractor does) to near its roof.
     */
    public boolean blockedAt(Pose pose) {
        Vec3 forward = fromYaw(pose.yaw());
        double half = across() * 0.42;
        double bottom = pose.position().y + 1.01;
        double top = pose.position().y + Math.max(1.3, Math.min(getBbHeight() - 0.1, 3.4));
        for (double along = -behind() + half; along <= ahead() - half + 1.0E-3; along += 1.0) {
            double x = pose.position().x + forward.x * along;
            double z = pose.position().z + forward.z * along;
            if (!level().noBlockCollision(this, new AABB(x - half, bottom, z - half, x + half, top, z + half))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        fallDistance = 0.0F;
    }

    /**
     * It's far longer than its hitbox (and a camper's camp spreads out beside it): don't stop drawing it while any of
     * it could be on screen.
     */
    @Override
    public AABB getBoundingBoxForCulling() {
        double reach = Math.max(Math.max(ahead(), behind()), couplerForward()) + (type.camper ? 2.5 : 1.0);
        return getBoundingBox().inflate(reach, 0.5, reach);
    }

    // ---- damage and dropping ----

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) {
            return true;
        }
        if (!(source.getEntity() instanceof Player player)) {
            return false;
        }
        if (!canManage(player)) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.not_yours", ownerName), true);
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void destroy(DamageSource source) {
        kill();
        if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            spawnAtLocation(toItem());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy() && type.cargoRows > 0) {
            Containers.dropContents(level(), this, cargo);
        }
        if (!level().isClientSide && reason.shouldDestroy() && type.camper) {
            Containers.dropContents(level(), this, stove.items());
        }
        if (!level().isClientSide && type.camper) {
            CamperLife.wakeAll(this);
        }
        super.remove(reason);
    }

    /** This trailer as an item, keeping its paint, name, wear and (for a tanker) load. */
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(getDropItem());
        CarItem.withCondition(stack, condition);
        if (lockCode() != 0L) {
            stack.set(ModDataComponents.LOCK.get(), lockCode()); // so the keys still fit when it's put down again
        }
        if (color() != type.defaultColor) {
            Paint.put(stack, color());
        }
        if (!tank.isEmpty() && tankBuckets() > 0) {
            stack.set(ModDataComponents.TANK_FLUID.get(), SimpleFluidContent.copyOf(tank.getFluid()));
        }
        if (hasCustomName()) {
            stack.set(DataComponents.CUSTOM_NAME, getCustomName());
        }
        return stack;
    }

    /** Sets up a trailer just put down from {@code stack} by {@code player}. */
    public void setUpFrom(ItemStack stack, Player player) {
        setColor(TrailerItem.colorOf(stack, type));
        SimpleFluidContent fluid = stack.get(ModDataComponents.TANK_FLUID.get());
        if (fluid != null && tankBuckets() > 0) {
            tank.setFluid(fluid.copy());
            syncFluid();
        }
        setCondition(CarItem.conditionOf(stack));
        setLockCode(stack.getOrDefault(ModDataComponents.LOCK.get(), 0L));
        setOwner(player);
        setLocked(CarsConfig.get(CarsConfig.LOCK_NEW_CARS));
    }

    @Override
    protected Item getDropItem() {
        return ModItems.trailer(type);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    // ---- saving ----

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Color", color());
        tag.putBoolean("Locked", isLocked());
        if (owner() != null) {
            tag.putUUID("Owner", owner());
            tag.putString("OwnerName", ownerName);
        }
        if (lockCode() != 0L) {
            tag.putLong("LockCode", lockCode());
        }
        if (type.cargoRows > 0) {
            tag.put("Cargo", cargo.createTag(registryAccess()));
        }
        if (tankBuckets() > 0) {
            tag.put("Tank", tank.writeToNBT(registryAccess(), new CompoundTag()));
        }
        if (!condition.isNew()) {
            CarCondition.CODEC.encodeStart(NbtOps.INSTANCE, condition).result().ifPresent(saved -> tag.put("Condition", saved));
        }
        if (type.camper) {
            tag.put("Stove", stove.save(registryAccess()));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Color", Tag.TAG_INT)) {
            setColor(tag.getInt("Color"));
        }
        setLocked(tag.getBoolean("Locked"));
        entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        ownerName = tag.getString("OwnerName");
        setLockCode(tag.getLong("LockCode"));
        if (type.cargoRows > 0 && tag.contains("Cargo", Tag.TAG_LIST)) {
            cargo.fromTag(tag.getList("Cargo", Tag.TAG_COMPOUND), registryAccess());
        }
        if (tankBuckets() > 0 && tag.contains("Tank", Tag.TAG_COMPOUND)) {
            tank.readFromNBT(registryAccess(), tag.getCompound("Tank"));
            syncFluid();
        }
        condition = tag.contains("Condition") ? CarCondition.CODEC.parse(NbtOps.INSTANCE, tag.get("Condition")).result().orElse(CarCondition.NEW)
                : CarCondition.NEW;
        entityData.set(DATA_CONDITION, condition);
        if (type.camper && tag.contains("Stove", Tag.TAG_COMPOUND)) {
            stove.load(tag.getCompound("Stove"), registryAccess());
        }
    }
}
