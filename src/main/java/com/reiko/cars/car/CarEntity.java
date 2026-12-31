package com.reiko.cars.car;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.custom.RestomodStats;
import com.reiko.cars.fare.CarFares;
import com.reiko.cars.fare.FareSettingsMenu;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.sale.CarSaleMenu;
import com.reiko.cars.sale.ForSaleSignItem;
import com.reiko.cars.key.Keyed;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.repair.Repairable;
import com.reiko.cars.tow.Towing;
import com.reiko.cars.drift.DriftScore;
import com.reiko.cars.drift.Slide;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/**
 * A drivable car. Like a boat, the driver's own client works out where the car goes and the server accepts it, so
 * steering feels instant even with lag. The server burns fuel for the distance the car actually covered, hurts
 * whatever it runs over, and keeps the fuel, paint, owner and lock, which it sends to every client.
 *
 * <p>Fuel is stored as energy (BuildCraft MJ) rather than as a fluid, so stronger fuels go further. A full tank is
 * {@link CarType#tankBuckets} buckets of BuildCraft's own fuel of the car's kind: light fuel, or dense fuel for diesels.
 *
 * <p>A semi tractor pulls a {@link TrailerEntity}, which rides it as a passenger (without taking a seat), so it's
 * moved straight after the tractor every tick. A car can ride a car hauler the same way, and doesn't drive while it does.
 *
 * <p>Cars wear out as they're driven (see {@link CarCondition}). The server wears the oil, engine and tires by the
 * distance covered; the driver's client, which alone knows when the brakes are on and when the car hits something,
 * reports braking and crashes, and the server checks those against what the car could do. Worn parts change how the
 * car drives on the driver's client, from the condition the server sends with the rest of the car's data.
 */
public class CarEntity extends VehicleEntity implements Repairable, Keyed {
    public static final ResourceKey<DamageType> RUN_OVER = ResourceKey.create(Registries.DAMAGE_TYPE, ReikoCars.id("car"));
    /** Grass, dirt, sand, snow and the like slow every car but the off-roader. */
    public static final TagKey<Block> OFF_ROAD = BlockTags.create(ReikoCars.id("off_road"));

    private static final EntityDataAccessor<Float> DATA_FUEL = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_LOCKED = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    /** The lock its keys fit (0 before any are cut). */
    private static final EntityDataAccessor<Long> DATA_LOCK_CODE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** Whether the driver may start it: they carry its key, or it needs none. Worked out by the server. */
    private static final EntityDataAccessor<Boolean> DATA_KEYED = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** What's been done to it by somebody without its key: {@link #HOTWIRED}, {@link #WIRES_OUT} and {@link #STOLEN}. */
    private static final EntityDataAccessor<Byte> DATA_THEFT = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BYTE);
    private static final int HOTWIRED = 1;
    private static final int WIRES_OUT = 2;
    private static final int STOLEN = 4;
    /** What its owner is selling it for, in cents: -1 when it isn't for sale. */
    private static final EntityDataAccessor<Long> DATA_SALE_PRICE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** A taxi's meter, in cents, for the dashboard: -1 when it isn't running. */
    private static final EntityDataAccessor<Long> DATA_METER = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** Whether a police car's or ambulance's lights and siren are on. */
    private static final EntityDataAccessor<Boolean> DATA_SIREN = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** The turn signals: {@link CarSignals#OFF}, {@link CarSignals#LEFT}, {@link CarSignals#RIGHT} or {@link CarSignals#HAZARDS}. */
    private static final EntityDataAccessor<Byte> DATA_SIGNAL = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BYTE);
    /** Its radio's settings: see {@link com.reiko.cars.radio.CarRadio}. */
    private static final EntityDataAccessor<Integer> DATA_RADIO = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** When the disc in its radio started playing, in game time, so everyone hears the same moment of it. */
    private static final EntityDataAccessor<Long> DATA_RADIO_START = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** The disc in its radio, for riders' clients to play. */
    private static final EntityDataAccessor<ItemStack> DATA_RADIO_DISC = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.ITEM_STACK);
    /** When its alarm stops, in game time: 0 when it isn't sounding. */
    private static final EntityDataAccessor<Long> DATA_ALARM_UNTIL = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** When a dump truck started tipping its bed, in game time: -1 when it isn't. */
    private static final EntityDataAccessor<Long> DATA_TIP_START = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** Whether it's held at an impound lot. */
    private static final EntityDataAccessor<Boolean> DATA_IMPOUNDED = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** Who it's rented to, if anyone, and until when (game time). */
    private static final EntityDataAccessor<Optional<UUID>> DATA_RENTER = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Long> DATA_RENTAL_UNTIL = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<String> DATA_PLATE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_UNLICENSED = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** Its valet keys, as clients know them: see {@link com.reiko.cars.key.Valets}. */
    private static final EntityDataAccessor<net.minecraft.nbt.CompoundTag> DATA_VALETS = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> DATA_UPGRADES = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LIVERY = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<com.reiko.cars.badge.Badges> DATA_BADGES = SynchedEntityData.defineId(CarEntity.class,
            com.reiko.cars.registry.ModDataSerializers.BADGES);
    private static final EntityDataAccessor<com.reiko.cars.stripe.Stripes> DATA_STRIPES = SynchedEntityData.defineId(CarEntity.class, com.reiko.cars.registry.ModDataSerializers.STRIPES);
    private static final EntityDataAccessor<com.reiko.cars.wrap.Wrap> DATA_WRAP = SynchedEntityData.defineId(CarEntity.class, com.reiko.cars.registry.ModDataSerializers.WRAP);
    /** On a race or time trial: when the clock started (game time; -1 waiting to cross the line), 0 for none. */
    private static final EntityDataAccessor<Long> DATA_RACE_START = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** On a race: lap, laps, checkpoint, checkpoints, place and racers, packed (see {@link com.reiko.cars.racing.RaceInfo}). */
    private static final EntityDataAccessor<Integer> DATA_RACE_INFO = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** Millibuckets of water in a fire truck's tank. */
    private static final EntityDataAccessor<Integer> DATA_WATER = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** When a fire truck's ladder last started going up or down, in game time: -1 while it's stowed. */
    private static final EntityDataAccessor<Long> DATA_LADDER_START = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** Whether the ladder is going (or gone) up, rather than coming (or come) down. */
    private static final EntityDataAccessor<Boolean> DATA_LADDER_UP = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** How many blocks up from the ground the raised ladder reaches. */
    private static final EntityDataAccessor<Integer> DATA_LADDER_HEIGHT = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** Whether a road paver's screed is down: it's paving. */
    private static final EntityDataAccessor<Boolean> DATA_PAVING = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BOOLEAN);
    /** A construction machine: what it's doing, where its arm's headed, and how much of what is in its bucket or on its hook. */
    private static final EntityDataAccessor<Integer> DATA_MACHINE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<org.joml.Vector3f> DATA_ARM = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> DATA_LOAD = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> DATA_LOAD_BLOCK = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BLOCK_STATE);
    /** The entity event that flashes the lights, when it's locked or unlocked with a key. */
    private static final byte FLASH_EVENT = 101;
    /** It's hit something, with a dashcam running: whoever's in it has that to save. */
    private static final byte DASHCAM_EVENT = 102;
    private static final byte LIGHT_UP_EVENT = 103;
    private static final int LIT_UP = 300;
    /** How near you have to be to get at what's in its trunk, once its key's opened it, in blocks. */
    private static final double TRUNK_REACH = 8.0;
    /** Whose seat belts are done up: a bit for each seat. */
    private static final EntityDataAccessor<Integer> DATA_BELTS = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CarCondition> DATA_CONDITION = SynchedEntityData.defineId(CarEntity.class, ModDataSerializers.CONDITION);
    /** How dirty it is, 0 to 1 (see {@link com.reiko.cars.wash.Dirt}). */
    private static final EntityDataAccessor<Float> DATA_DIRT = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    /** What's been done for its paint by hand (see {@link com.reiko.cars.care.Detailing}). */
    private static final EntityDataAccessor<com.reiko.cars.care.Care> DATA_CARE = SynchedEntityData.defineId(CarEntity.class, ModDataSerializers.CARE);
    /** How much snow's settled on it, 0 to 1 (see {@link com.reiko.cars.weather.CarWeather}). */
    private static final EntityDataAccessor<Float> DATA_SNOW = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    /** A city bus's route number (0 for none), and 0x100 while someone's rung for the next stop. */
    private static final EntityDataAccessor<Integer> DATA_BUS = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** A city bus's next stop's name ("" for none). */
    private static final EntityDataAccessor<String> DATA_NEXT_STOP = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.STRING);
    /** What its tires are doing: {@link #TIRES_LOCKED} and {@link #TIRES_SPINNING}. */
    private static final EntityDataAccessor<Byte> DATA_TIRES = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BYTE);
    /** The drift its driver's on, for the score on the screen: see {@link DriftScore#pack}. */
    private static final EntityDataAccessor<Long> DATA_DRIFT = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.LONG);
    /** The back wheels are locked by the handbrake, on the move; and the wheels it drives are spinning. */
    public static final int TIRES_LOCKED = 1;
    public static final int TIRES_SPINNING = 2;
    /** Only the front ones locked, by brakes that ask too much of them. */
    public static final int TIRES_FRONT = 4;
    /** The foot of the car lift that's holding it up, if one is (see {@link com.reiko.cars.lift.CarLiftBlockEntity}). */
    /** The truck whose crane it's hanging from: see {@link com.reiko.cars.workshop.Crane}. */
    private static final EntityDataAccessor<Optional<UUID>> DATA_CRANE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_LIFT = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    /** The charger it's plugged in to. */
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_PLUG = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    /** How far it's sunk into the ground, in blocks, and how much it's been dug out, 0 to 1; the air in its tires; and its low range and lockers: see {@link com.reiko.cars.offroad.Footing}. */
    private static final EntityDataAccessor<Float> DATA_SUNK = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DUG = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_PRESSURE = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_GEARING = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BYTE);
    /** What's on its windows, and what its wipers and its heater are set to; and the chains on its tires: see {@link com.reiko.cars.climate.CarClimate}. */
    private static final EntityDataAccessor<Integer> DATA_GLASS = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CHAINS = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.INT);
    /** What's in a ready-made car's places for parts, if it's {@link #CHANGED}; and whether it is, and whether its hood's up. */
    private static final EntityDataAccessor<Build> DATA_RESTOMOD = SynchedEntityData.defineId(CarEntity.class, com.reiko.cars.registry.ModDataSerializers.BUILD);
    private static final EntityDataAccessor<Byte> DATA_SHOP = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.BYTE);
    /** How far it's been driven, in blocks, near enough for its dashboard: its {@link com.reiko.cars.logbook.CarLog} knows just how far. */
    private static final EntityDataAccessor<Float> DATA_ODOMETER = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    /** The storage lift whose deck it's up on, if it's on one (see {@link com.reiko.cars.lift.StorageLiftBlockEntity}). */
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_STORED = SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final int CHANGED = 1;
    private static final int HOOD_UP = 2;
    /** Wear smaller than this isn't sent to clients straight away (warning levels always are). */
    private static final float CONDITION_SYNC_STEP = 0.005F;
    /** The fewest ticks between a driver's wear reports, so a client can't flood the server. */
    private static final int REPORT_INTERVAL = 5;

    /** Fuel changes smaller than this (in MJ) aren't sent to clients straight away, so driving doesn't send a packet every tick. */
    private static final float FUEL_SYNC_STEP = 250;
    private static final int HORN_COOLDOWN = 12;
    /** How far a motorcycle leans at full lock and speed, in degrees. */
    private static final float MAX_LEAN = 32.0F;
    /** How far a parked motorcycle leans over on its kickstand, to its left, in degrees. */
    private static final float KICKSTAND_LEAN = 9.0F;

    private final CarType type;
    private final SimpleContainer bed;
    /** The radio's disc slot. */
    private final SimpleContainer radioDisc = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            if (!level().isClientSide && !ItemStack.isSameItemSameComponents(getItem(0), entityData.get(DATA_RADIO_DISC))) {
                entityData.set(DATA_RADIO_DISC, getItem(0).copy());
                restartRadio(); // a new disc starts from the top
            }
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    };

    // Server-side state
    private double fuel;
    private String ownerName = "";
    @Nullable
    private Vec3 lastFuelPos;
    private int hornCooldown;
    private CarCondition condition = CarCondition.NEW;
    private int lastBrakeReport = -REPORT_INTERVAL;
    private int lastCrashReport = -REPORT_INTERVAL;
    private int lastCoastReport = -REPORT_INTERVAL;

    private double pace;
    /** What's written down about it. */
    private final com.reiko.cars.logbook.CarLog log = new com.reiko.cars.logbook.CarLog(this);

    // Driving state, on whichever side simulates the car
    protected boolean inputForward;
    protected boolean inputBack;
    protected boolean inputLeft;
    protected boolean inputRight;
    protected boolean inputBrake;
    /** Signed speed along the car's heading, in blocks per tick. */
    protected double speed;
    /** -1 (full right) to 1 (full left), eased toward the keys being held. */
    protected float steering;
    /** How much the car turned this tick, which turns its passengers with it. */
    private float deltaRotation;
    /** How far to turn the view of this client's player next, over and above the car's turning, in degrees. */
    private float viewTurn;
    /** Its tires, once they've let go of the road; and whether it's standing on the handbrake with its wheels spinning. */
    private final Slide slide = new Slide();
    /** What it's standing on, and how it's getting about on it. */
    private final com.reiko.cars.offroad.Footing footing = new com.reiko.cars.offroad.Footing(this);
    /** How it sits on it, to look at. Client-side. */
    private final com.reiko.cars.offroad.Lean groundLean = new com.reiko.cars.offroad.Lean(this);
    /** The weather, as it has it. */
    private final com.reiko.cars.setup.TireHeat tireHeat = new com.reiko.cars.setup.TireHeat();
    private final com.reiko.cars.climate.CarClimate climate = new com.reiko.cars.climate.CarClimate(this);
    private final com.reiko.cars.weather.Blown blown = new com.reiko.cars.weather.Blown(this);
    private boolean burning;
    private double burnTurn;
    /** This tick's sideways shift from turning about a point behind the middle (see {@link CarType#pivotBack}). */
    protected Vec3 pivotShift = Vec3.ZERO;

    // What the driver's client has to tell the server: speed taken off by the brakes, and by skidding on the
    // handbrake, in blocks per tick, and the hardest hit since the last report.
    private double brakeWork;
    private double skidWork;
    /** And what an electric car's motors took off it with the driver's feet off everything. */
    private double coastWork;
    private double crashImpact;
    /** Where the hardest crash since the last report hit: radians round from straight ahead, positive to the car's left. */
    private float crashAngle;
    private int squealCooldown;
    // Tilted nose-up on a wrecker's wheel-lift (client and server both work it out).
    private float towPitch;
    private float towPitchO;

    // Lerping toward the server's position, on clients that don't drive it
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;

    // Client-side animation
    private double measuredSpeed;
    private float wheelAngle;
    private float wheelAngleO;
    private float steerAngle;
    private float steerAngleO;
    /** How fast it's going sideways, to its left; and its back wheels, which the handbrake locks and the engine spins. */
    private double sideSpeed;
    private float rearAngle;
    private float rearAngleO;
    private double revUp;
    /** How far it's come down since it was last on the ground, in blocks; and when its driver was last told that its wheels are shaking it. */
    private double dropped;
    private long toldOfShaking = Long.MIN_VALUE / 2;
    /** A motorcycle's lean, in degrees: positive to its right. Client-side, for drawing. */
    private float lean;
    private float leanO;
    /** Ticks left of the lights flashing for a key's lock or unlock. Client-side. */
    /** How long the truck it's hanging from has been out of sight, in ticks. */
    private int unhooked;
    private int flashTicks;
    private int litTicks;
    /** A bus's or taxi's fares, on the server. */
    private final CarFares fares = new CarFares(this);
    private final com.reiko.cars.key.Valets valets = new com.reiko.cars.key.Valets(this);
    /** A city bus's route, bell and villager passengers, on the server. */
    private final com.reiko.cars.bus.BusLine busLine = new com.reiko.cars.bus.BusLine(this);
    /** The light its headlights and beacons cast in the dark, on the server. */
    private final Headlights headlights = new Headlights(this);
    /** A road paver's settings, and its road in progress (on the server). */
    private com.reiko.cars.road.PaverSettings paverSettings = com.reiko.cars.road.PaverSettings.DEFAULT;
    private final com.reiko.cars.road.RoadPaver.State paverState = new com.reiko.cars.road.RoadPaver.State();
    /** A construction machine's arm and what it's doing with it; null for anything else. */
    @Nullable
    private final com.reiko.cars.construction.Machine machine;

    /** What can be changed on it by hand, on a ready-made car; null if nothing can. */
    @Nullable
    private final Restomod restomod;

    public CarEntity(EntityType<? extends CarEntity> entityType, Level level, CarType type) {
        super(entityType, level);
        this.type = type;
        this.blocksBuilding = true;
        this.bed = new SimpleContainer((type.isCustom() ? com.reiko.cars.custom.BuildStats.MOST_ROWS : Math.max(1, type.storageRows)) * 9) {
            @Override
            public boolean stillValid(Player player) {
                return CarEntity.this.isAlive() && player.distanceToSqr(CarEntity.this) < 64.0;
            }
        };
        this.entityData.set(DATA_COLOR, type.defaultColor);
        com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.restomod(type);
        this.restomod = frame == null ? null : new Restomod(this, frame);
        this.machine = com.reiko.cars.construction.Machine.of(type, this);
        if (machine != null) {
            machine.load(new CompoundTag()); // its arm folded away
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FUEL, 0.0F);
        builder.define(DATA_COLOR, 0xFFFFFF);
        builder.define(DATA_LOCKED, false);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_LOCK_CODE, 0L);
        builder.define(DATA_KEYED, false);
        builder.define(DATA_THEFT, (byte) 0);
        builder.define(DATA_METER, -1L);
        builder.define(DATA_SALE_PRICE, -1L);
        builder.define(DATA_SIREN, false);
        builder.define(DATA_TIP_START, -1L);
        builder.define(DATA_WATER, 0);
        builder.define(DATA_IMPOUNDED, false);
        builder.define(DATA_RENTER, Optional.empty());
        builder.define(DATA_RENTAL_UNTIL, 0L);
        builder.define(DATA_PLATE, "");
        builder.define(DATA_UNLICENSED, false);
        builder.define(DATA_VALETS, new CompoundTag());
        builder.define(DATA_UPGRADES, 0);
        builder.define(DATA_LIVERY, 0);
        builder.define(DATA_BADGES, com.reiko.cars.badge.Badges.NONE);
        builder.define(DATA_WRAP, com.reiko.cars.wrap.Wrap.BLANK);
        builder.define(DATA_STRIPES, com.reiko.cars.stripe.Stripes.NONE);
        builder.define(DATA_RACE_START, 0L);
        builder.define(DATA_RACE_INFO, 0);
        builder.define(DATA_LADDER_START, -1L);
        builder.define(DATA_LADDER_UP, false);
        builder.define(DATA_LADDER_HEIGHT, 0);
        builder.define(DATA_PAVING, false);
        builder.define(DATA_MACHINE, 0);
        builder.define(DATA_ARM, new org.joml.Vector3f());
        builder.define(DATA_LOAD, 0);
        builder.define(DATA_LOAD_BLOCK, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        builder.define(DATA_SIGNAL, CarSignals.OFF);
        builder.define(DATA_ALARM_UNTIL, 0L);
        builder.define(DATA_RADIO, com.reiko.cars.radio.CarRadio.DEFAULT);
        builder.define(DATA_RADIO_DISC, ItemStack.EMPTY);
        builder.define(DATA_RADIO_START, 0L);
        builder.define(DATA_CONDITION, CarCondition.NEW);
        builder.define(DATA_BELTS, 0);
        builder.define(DATA_DIRT, 0.0F);
        builder.define(DATA_CARE, com.reiko.cars.care.Care.NONE);
        builder.define(DATA_SNOW, 0.0F);
        builder.define(DATA_BUS, 0);
        builder.define(DATA_NEXT_STOP, "");
        builder.define(DATA_TIRES, (byte) 0);
        builder.define(DATA_DRIFT, 0L);
        builder.define(DATA_LIFT, Optional.empty());
        builder.define(DATA_CRANE, Optional.empty());
        builder.define(DATA_PLUG, Optional.empty());
        builder.define(DATA_RESTOMOD, Build.EMPTY);
        builder.define(DATA_SHOP, (byte) 0);
        builder.define(DATA_ODOMETER, 0.0F);
        builder.define(DATA_STORED, Optional.empty());
        builder.define(DATA_SUNK, 0.0F);
        builder.define(DATA_DUG, 0.0F);
        builder.define(DATA_PRESSURE, 1.0F);
        builder.define(DATA_GEARING, (byte) 0);
        builder.define(DATA_GLASS, com.reiko.cars.climate.Glass.CLEAR.pack());
        builder.define(DATA_CHAINS, 0);
    }

    public CarType carType() {
        return type;
    }

    /** The light its headlights (and beacons) cast in the dark, on the server. */
    Headlights headlights() {
        return headlights;
    }

    // ---- the weather (see com.reiko.cars.climate) ----

    /** What the wind's doing to it. */
    public com.reiko.cars.weather.Blown blown() {
        return blown;
    }

    /** How warm its tires are: on the server only. */
    public com.reiko.cars.setup.TireHeat tireHeat() {
        return tireHeat;
    }

    public com.reiko.cars.climate.CarClimate climate() {
        return climate;
    }

    /** What's on its windows, packed: see {@link com.reiko.cars.climate.Glass}. */
    public int glassState() {
        return entityData.get(DATA_GLASS);
    }

    public void setGlassState(int packed) {
        entityData.set(DATA_GLASS, packed);
    }

    /** The chains on its tires, packed: see {@link com.reiko.cars.climate.Chains}. */
    public int chains() {
        return entityData.get(DATA_CHAINS);
    }

    public void setChains(int packed) {
        entityData.set(DATA_CHAINS, packed);
    }

    /** Whether whoever's in it sits behind glass, that can fog up. */
    public boolean hasCab() {
        return hasWipers() && !type.openTop();
    }

    public boolean hasWipers() {
        return !type.isLittle() && !type.isMachine() && !type.isPaver() && type != CarType.FARM_TRACTOR;
    }

    /** How much of the outside gets in: 0 with everything shut, 1 with no roof on it. */
    public float airy() {
        return type.openTop() ? 1.0F : 0.0F;
    }

    /** What it has to warm and cool whoever's in it. */
    public com.reiko.cars.climate.ClimateUnit climateUnit() {
        return hasCab() ? com.reiko.cars.climate.ClimateUnit.READY_MADE : com.reiko.cars.climate.ClimateUnit.NONE;
    }

    /** How well its wipers wipe, against ordinary ones; and how well they do on ice, which those don't. */
    public float wiperReach() {
        return 1.0F;
    }

    public float wiperBite() {
        return 0.0F;
    }

    // ---- its logbook ----

    /** Its logbook, on the server: a client's asks for it. */
    public com.reiko.cars.logbook.CarLog log() {
        return log;
    }

    /** How far it's been driven, in blocks, as its dashboard has it. */
    public float odometer() {
        return entityData.get(DATA_ODOMETER);
    }

    public void setOdometer(double blocks) {
        if (Math.abs(blocks - odometer()) >= 16.0 || blocks < 16.0) {
            entityData.set(DATA_ODOMETER, (float) blocks);
        }
    }

    // ---- off the road ----

    public com.reiko.cars.offroad.Footing footing() {
        return footing;
    }

    /** How it sits on uneven ground, as it's drawn. */
    public com.reiko.cars.offroad.Lean groundLean() {
        return groundLean;
    }

    /** How its engine gets to its wheels. */
    public com.reiko.cars.offroad.Drivetrain drivetrain() {
        return com.reiko.cars.offroad.Drivetrain.of(type, upgrades());
    }

    /** How much taller a ledge it can crawl up for how high it stands and how far its wheels drop, in blocks. */
    public double clearance() {
        return (type.offRoad ? 0.2 : 0.0) + (isRestomod() ? springs(restomodBuild()) : 0.0) + switch (upgrades().suspension()) {
            case LIFTED -> 0.25;
            case LOWERED -> -0.2;
            default -> 0.0;
        };
    }

    /** What the suspension in {@code build} does for that: how far it lifts a car, and how far it lets its wheels drop. */
    protected static double springs(Build build) {
        double both = 0.0;
        for (PartSlot slot : new PartSlot[] {PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS, PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS}) {
            both += build.has(slot) ? (build.part(slot).stat("lift") * 0.08 + build.part(slot).stat("travel")) / 2.0 : 0.0;
        }
        return both;
    }

    /** Whether it's kept up by something other than the ground: water, or a car it's on top of. */
    public boolean floats() {
        return false;
    }

    /** Whether its driver can let the air out of its tires, and put it back, without getting out. */
    public boolean hasAirOnBoard() {
        return false;
    }

    /** How far it's sunk into the ground, in blocks, as everyone knows it. */
    public float sunk() {
        return entityData.get(DATA_SUNK);
    }

    public void setSunk(float sunk) {
        if (Math.abs(sunk - sunk()) > 0.004F || sunk == 0.0F) {
            entityData.set(DATA_SUNK, sunk);
        }
    }

    /** How much of the ground round its wheels has been dug away, 0 to 1. */
    public float dug() {
        return entityData.get(DATA_DUG);
    }

    public void setDug(float dug) {
        entityData.set(DATA_DUG, dug);
    }

    /** The air in its tires, against what ought to be in them: see {@link com.reiko.cars.offroad.TirePressure}. */
    public float tirePressure() {
        return entityData.get(DATA_PRESSURE);
    }

    public void setTirePressure(float pressure) {
        entityData.set(DATA_PRESSURE, Mth.clamp(pressure, 0.0F, com.reiko.cars.offroad.TirePressure.HARDEST));
    }

    /** What's switched on in its drivetrain: {@link com.reiko.cars.offroad.Footing#LOW} and the rest. */
    public int gearing() {
        return entityData.get(DATA_GEARING);
    }

    public void setGearing(int gearing) {
        entityData.set(DATA_GEARING, (byte) gearing);
    }

    /** How fast it's been going, on the server, in blocks a tick. */
    public double pace() {
        return level().isClientSide ? Math.abs(measuredSpeed) : pace;
    }

    /** Which way its driver's trying to drive it: 1 on, -1 back, 0 neither. */
    protected int pushing() {
        return inputForward == inputBack || !isEngineRunning() ? 0 : inputForward ? 1 : speed > 0.001 ? 0 : -1;
    }

    // ---- other parts in a ready-made car ----

    /** What can be changed on it by hand, or null if it isn't a ready-made car anything can be changed on. */
    @Nullable
    public Restomod restomod() {
        return restomod;
    }

    /** Whether there's anything on it, or missing, that isn't how it came. */
    public boolean isRestomod() {
        return (entityData.get(DATA_SHOP) & CHANGED) != 0;
    }

    /** What's on it then: see {@link Restomod#build}. */
    public Build restomodBuild() {
        return entityData.get(DATA_RESTOMOD);
    }

    /** Has what's in {@code build} in its places for parts, or null for what it came with. */
    public void setRestomodBuild(@Nullable Build build) {
        entityData.set(DATA_RESTOMOD, build == null ? Build.EMPTY : build);
        shop(CHANGED, build != null && restomod != null);
    }

    public boolean isHoodUp() {
        return (entityData.get(DATA_SHOP) & HOOD_UP) != 0;
    }

    public void setHoodUp(boolean up) {
        shop(HOOD_UP, up);
    }

    private void shop(int flag, boolean on) {
        byte flags = entityData.get(DATA_SHOP);
        entityData.set(DATA_SHOP, (byte) (on ? flags | flag : flags & ~flag));
    }

    /** What it can do with other parts in it, or null if it's as it came. */
    @Nullable
    private RestomodStats mods() {
        return isRestomod() ? restomod.stats() : null;
    }

    // ---- what it can do: its type's, except for a car built by hand, which is worked out from its parts, or one with other parts in it ----

    /** Top speed on a road, in blocks a tick. */
    public double topSpeed() {
        RestomodStats mods = mods();
        return mods == null ? type.topSpeed : mods.topSpeed;
    }

    /** Speed gained each tick from a standstill. */
    public double acceleration() {
        RestomodStats mods = mods();
        return mods == null ? type.acceleration : mods.acceleration;
    }

    /** Speed the brakes take off each tick. */
    public double braking() {
        RestomodStats mods = mods();
        return mods == null ? type.braking : mods.braking;
    }

    public double reverseSpeed() {
        return type.reverseSpeed;
    }

    /** Degrees a tick at full lock. */
    public double turnRate() {
        RestomodStats mods = mods();
        return mods == null ? type.turnRate : mods.turnRate;
    }

    /** MJ burned for each block driven. */
    public double fuelPerBlock() {
        RestomodStats mods = mods();
        return mods == null ? type.fuelPerBlock : mods.fuelPerBlock;
    }

    /** What its tank (or battery) holds before any tuning, in MJ. */
    public double baseTank() {
        RestomodStats mods = mods();
        return mods == null ? type.tankCapacity() : mods.tank;
    }

    public FuelType fuelType() {
        RestomodStats mods = mods();
        return mods == null ? type.fuel() : mods.fuel;
    }

    public boolean isElectric() {
        return fuelType().isElectric();
    }

    /** Whether it keeps its speed (and spares its tires) off the road. */
    public boolean offRoad() {
        RestomodStats mods = mods();
        return mods == null ? type.offRoad : mods.offRoad(type.offRoad ? 1.0 : 0.0) >= 0.5;
    }

    /** What share of its speed it keeps off the road. */
    protected double offRoadSpeed() {
        RestomodStats mods = mods();
        double share = upgrades().offRoad(type.offRoad ? 1.0 : CarsConfig.get(CarsConfig.OFF_ROAD_SPEED));
        return mods == null ? share : mods.offRoad(share);
    }

    /** The kind of tires it's on, for the weather. */
    public com.reiko.cars.tuning.Upgrades.Tires tireKind() {
        RestomodStats mods = mods();
        return mods == null || mods.tires == null ? upgrades().tires() : mods.tires;
    }

    /** What the tires grip with on a dry road, against ordinary ones. */
    protected double tireGrip() {
        RestomodStats mods = mods();
        return mods == null ? 1.0 : com.reiko.cars.custom.CustomCar.weather(this, mods.wet, mods.snow, mods.studs);
    }

    public int seatCount() {
        return type.seatCount();
    }

    /** How long it is, in blocks. */
    public float length() {
        return type.length;
    }

    /** How wide it is, in blocks: as its sort of car is, unless it's on a frame of somebody's own. */
    public float across() {
        return type.width;
    }

    /** And how tall. */
    public float tall() {
        return type.height;
    }

    /** Where seat {@code index}'s passenger is attached: see {@link CarType#seatOffset}. */
    public Vec3 seatOffset(int index) {
        Vec3 seat = type.seatOffset(index);
        return !isRestomod() ? seat : seat.add(0.0, restomod.layout().rise((float) (-seat.z * 16.0)) / 16.0, 0.0);
    }

    public int storageRows() {
        return type.storageRows;
    }

    public String storageKey() {
        return type.storageKey();
    }

    public double wheelRadius() {
        return type.wheelRadius();
    }

    public boolean hasTowBall() {
        return type.hasTowBall();
    }

    /** What it weighs, in kilograms, near enough: by its size, and twice that for a machine. */
    public double mass() {
        RestomodStats mods = mods();
        return mods == null ? type.mass() : mods.mass;
    }

    /** Whether it can pull any trailer at all. */
    public boolean canTowTrailers() {
        return type.isTractor() || hasTowBall();
    }

    /** Whether it's made for semi-trailers, whose fronts rest on its back. */
    public boolean isTractor() {
        return type.isTractor();
    }

    /** Whether it's a bus, that stops at bus stops. */
    public boolean runsRoutes() {
        return type.runsRoutes();
    }

    /** Whether whoever rides along pays for it. */
    public boolean takesFares() {
        return type.takesFares();
    }

    public boolean canTow(com.reiko.cars.trailer.TrailerType trailer) {
        return trailer.isImplement() ? type == CarType.FARM_TRACTOR : trailer.isSemiTrailer() ? type.isTractor() : hasTowBall();
    }

    /** How much of its speed it keeps pulling a trailer, and how much of its acceleration. */
    protected double towedSpeed() {
        RestomodStats mods = mods();
        return mods == null ? 0.9 : 0.9 + 0.1 * mods.carry;
    }

    protected double towedAcceleration() {
        RestomodStats mods = mods();
        return mods == null ? 0.7 : 0.7 + 0.3 * mods.carry;
    }

    /** Where a trailer hitches: see {@link CarType#hitchOffset}. */
    public Vec3 hitchOffset() {
        return type.hitchOffset();
    }

    /** Where one of {@code trailer}'s sort does. (It's the same place for them all, unless it has a fifth wheel and a ball.) */
    public Vec3 hitchOffset(com.reiko.cars.trailer.TrailerType trailer) {
        if (trailer.isImplement()) {
            return new Vec3(0.0, trailer.couplerHeight(), -type.length / 2.0 - (trailer.isCarried() ? 0.42 : 0.2)); // (a farm tractor's drawbar)
        }
        return hitchOffset();
    }

    /** How far behind its middle it turns about, in blocks: see {@link CarType#pivotBack}. */
    public double pivotBack() {
        return type.pivotBack();
    }

    /** Whether its engine's in its tail. */
    protected boolean engineBehind() {
        return false;
    }

    /** Where its exhaust stacks' tops are, if it has any: see {@link CarType#exhaustStacks}. */
    public List<Vec3> exhaustStacks() {
        return type.exhaustStacks();
    }

    /** Whether the exhaust smokes (a finished car's always does). */
    protected boolean hasExhaustSmoke() {
        return !isElectric();
    }

    public float enginePitch() {
        RestomodStats mods = mods();
        return mods == null ? type.enginePitch() : type.enginePitch() * mods.pitch;
    }

    /** How loud its engine is, against an ordinary car's. */
    public float engineVolume() {
        return 1.0F;
    }

    public float hornPitch() {
        return type.hornPitch();
    }

    /** Whether its headlights are where they light the road: not while they're hidden in the nose. */
    protected boolean showsHeadlights() {
        return true;
    }

    /** Whether its riders sit in the open. */
    public boolean openTop() {
        return type.openTop();
    }

    /** Whether it can be driven at all: false for a car built by hand until everything it needs is on it and tight. */
    public boolean canRun() {
        RestomodStats mods = mods();
        return mods == null ? true : mods.canRun();
    }

    /** What to tell a driver whose car can't run. */
    protected Component cantRunMessage() {
        RestomodStats mods = mods();
        return mods == null || mods.canRun() ? Component.empty() : com.reiko.cars.custom.BuildStats.message(mods.problems);
    }

    /** How fast its tires wear, against a stock car's. */
    protected double tireWear() {
        RestomodStats mods = mods();
        return mods == null ? upgrades().tireWear() : upgrades().tireWear() * mods.tireWear;
    }

    /** How fast its engine wears, against a stock car's. */
    protected double engineWear() {
        RestomodStats mods = mods();
        return mods == null ? upgrades().engineWear() : upgrades().engineWear() * mods.engineWear;
    }

    /** How fast it goes through its oil, against an ordinary car. */
    protected double oilWear() {
        RestomodStats mods = mods();
        return mods == null ? 1.0 : mods.oilWear;
    }

    /** How much of a crash's damage gets through to it: less with a roll cage and strong bumpers. */
    protected double crashShare() {
        return 1.0;
    }

    /** The same, of one from there: {@code angle} is 0 from in front, and a quarter turn from the left. */
    protected double crashShare(double angle) {
        return crashShare();
    }

    /** Called on the server after a crash that did it damage. */
    protected void crashed(double impact, double angle) {
    }

    /** The rest of a car's tick on the server, once it's burned its fuel and worn its parts driving {@code moved} blocks. */
    protected void afterDriving(double moved) {
        if (restomod != null) {
            restomod.afterDriving(moved);
        }
    }

    /** Which wheels its engine turns, as far as sliding goes. */
    public Slide.Drive slideDrive() {
        return com.reiko.cars.drift.Drifting.driveOf(type);
    }

    /** Whether something its driver's just done with the engine has kicked its back wheels loose. */
    protected boolean kicksLoose() {
        return false;
    }

    /** The rest of a car's tick on a client. */
    protected void afterClientTick() {
        if (restomod != null) {
            restomod.animate();
        }
    }

    /** Whether its driver's shifting its gears for themselves: then the pedals are gas and brake, and reverse is a gear. */
    public boolean shiftsByHand() {
        return false;
    }

    /** How fast it's going after a tick of that, having gone {@code speed}: see {@link com.reiko.cars.custom.Gearbox}. */
    protected double driveByHand(double speed, boolean gas, boolean brake, boolean handbrake, double accel, double brakes, double top, double grip, boolean engine) {
        return speed;
    }

    // ---- fuel ----

    /** MJ in the tank. Exact on the server; on clients, accurate to within a few hundred MJ. */
    public double fuel() {
        return level().isClientSide ? entityData.get(DATA_FUEL) : fuel;
    }

    /** What its tank (or battery) holds, in MJ: as it came, or bigger with a fuel tank upgrade. */
    public double tankCapacity() {
        return baseTank() * upgrades().tankSize();
    }

    /** 0 to 1. */
    public float fuelFraction() {
        return (float) Mth.clamp(fuel() / tankCapacity(), 0.0, 1.0);
    }

    /** MJ of free space in the tank. */
    public double fuelRoom() {
        return Math.max(0.0, tankCapacity() - fuel());
    }

    // (Some built by hand take two kinds: one that burns gasoline and can be plugged in as well, or an electric one with an engine to charge it.)

    /** Whether there's anywhere on it for {@code kind} to go in. */
    public boolean takesFuel(FuelType kind) {
        return kind == fuelType();
    }

    /** MJ of {@code kind} there's room for, wherever that goes. */
    public double fuelRoom(FuelType kind) {
        return takesFuel(kind) ? fuelRoom() : 0.0;
    }

    /** Puts {@code mj} of {@code kind} in, as much as there's room for. Returns how much went in. */
    public double addFuel(FuelType kind, double mj) {
        return takesFuel(kind) ? addFuel(mj) : 0.0;
    }

    /** How full of {@code kind} it is, 0 to 1. */
    public float fuelFraction(FuelType kind) {
        return takesFuel(kind) ? fuelFraction() : 0.0F;
    }

    // ---- plugged in: see HomeCharger ----

    /** The charger it's plugged in to, or null. */
    @Nullable
    public BlockPos pluggedIn() {
        return entityData.get(DATA_PLUG).orElse(null);
    }

    public void setPluggedIn(@Nullable BlockPos charger) {
        entityData.set(DATA_PLUG, Optional.ofNullable(charger));
        restTicks = 0;
    }

    /** The most MJ a tick that can be put in it now: less and less, once it's nearly full. */
    public double chargesAt() {
        return isElectric() ? Math.max(20.0, 8.0 * tankCapacity() / FuelType.ELECTRIC.bucketEnergy) * com.reiko.cars.electric.HomeCharger.eases(fuelFraction()) : 0.0;
    }

    /** Where the plug goes in, in the world. */
    public Vec3 plugPoint() {
        float reach = type.isLittle() ? 0.12F : (float) across() / 2.0F + 0.02F;
        return position().add(new Vec3(reach, type.isLittle() ? 0.6 : 0.68, type.isLittle() ? 0.0 : length() * 0.27).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    public boolean hasFuel() {
        return fuel() > 0.0;
    }

    public void setFuel(double mj) {
        double capacity = tankCapacity();
        double clamped = Mth.clamp(mj, 0.0, capacity);
        fuel = clamped;
        float synced = entityData.get(DATA_FUEL);
        if (Math.abs(synced - clamped) >= FUEL_SYNC_STEP || clamped == 0.0 || clamped >= capacity
                || (synced == 0.0F) != (clamped == 0.0)) {
            entityData.set(DATA_FUEL, (float) clamped);
        }
    }

    /** Adds fuel, up to a full tank. Returns the MJ that went in. */
    public double addFuel(double mj) {
        double added = Math.min(mj, fuelRoom());
        if (added > 0) {
            setFuel(fuel + added);
            entityData.set(DATA_FUEL, (float) fuel); // fills always show straight away
        }
        return added;
    }

    // ---- wear and tear ----

    /** The car's wear and tear. Exact on the server; on clients, to within half a percent. */
    @Override
    public CarCondition condition() {
        return level().isClientSide ? entityData.get(DATA_CONDITION) : condition;
    }

    /**
     * Sets the car's wear and tear, telling the driver when a part runs low or gives out. Server side.
     */
    @Override
    public void setCondition(CarCondition newCondition) {
        CarCondition before = condition;
        condition = newCondition;
        if (newCondition.differs(entityData.get(DATA_CONDITION), CONDITION_SYNC_STEP) || newCondition.isNew()) {
            entityData.set(DATA_CONDITION, newCondition);
        }
        if (level().isClientSide) {
            return;
        }
        if (newCondition.brokenPart() == null) {
            towPaid = false; // fixed: its next breakdown's tow pays again
        }
        Part brokeNow = CarsConfig.get(CarsConfig.BREAKDOWNS) ? newCondition.brokenPart() : null;
        if (brokeNow != null && before.brokenPart() == null && getControllingPassenger() != null) {
            playSound(ModSounds.BREAKDOWN.get(), 1.0F, 1.0F);
            tellDriver(Component.translatable("car.reikocars.broke_down." + brokeNow.id()));
            return;
        }
        for (Part part : Part.WEAR) {
            CarCondition.Level was = before.level(part);
            CarCondition.Level now = newCondition.level(part);
            if (now.ordinal() > was.ordinal() && now != CarCondition.Level.BROKEN) {
                tellDriver(Component.translatable("car.reikocars.part_" + now.name().toLowerCase(java.util.Locale.ROOT),
                        part.displayName(), CarCondition.percent(newCondition.get(part))));
            }
        }
    }

    /**
     * Whether a worn-out part keeps the car from running, or its trailer from being towed (unless the server has
     * breakdowns turned off).
     */
    /** Where a tow truck picked this car up (not saved): a tow pays the Mechanic job once it's come far enough. */
    @Nullable
    private Vec3 towedFrom;
    /** Whether this breakdown's tow has been paid for already (not saved; a repair clears it). */
    private boolean towPaid;

    @Nullable
    public Vec3 towedFrom() {
        return towedFrom;
    }

    public void setTowedFrom(@Nullable Vec3 from) {
        towedFrom = from;
    }

    public boolean towPaid() {
        return towPaid;
    }

    public void setTowPaid(boolean paid) {
        towPaid = paid;
    }

    public boolean isBrokenDown() {
        TrailerEntity towed = trailer();
        return CarsConfig.get(CarsConfig.BREAKDOWNS) && condition().brokenPart() != null || towed != null && !towed.canBeTowed();
    }

    /** What's broken down, for the driver: one of the car's parts, or its trailer's. */
    private Component brokenDownMessage() {
        Part own = condition().brokenPart();
        if (own != null && CarsConfig.get(CarsConfig.BREAKDOWNS)) {
            return Component.translatable("car.reikocars.broke_down." + own.id());
        }
        TrailerEntity towed = trailer();
        Part trailers = towed == null ? null : towed.condition().brokenPart();
        return towed != null && trailers == null ? towed.whyNotTowed()
                : Component.translatable("car.reikocars.trailer_broke_down." + (trailers == null ? Part.BODY : trailers).id());
    }

    /** A car has every part, but an electric one has no oil to change, a motorcycle no windows, and a machine on tracks no tires. */
    @Override
    public boolean hasPart(Part part) {
        return switch (part) {
            case OIL -> !isElectric();
            case GLASS -> !type.isLittle();
            case TIRES -> !type.isTracked();
            default -> true;
        };
    }

    @Override
    public int wheelCount() {
        return type.wheels;
    }

    /** Diesel trucks are heavy-duty. */
    @Override
    public boolean isHeavy() {
        return fuelType() == FuelType.DIESEL;
    }

    @Override
    public Component kindName() {
        return Component.translatable("entity.reikocars." + type.id());
    }

    /** What kind of car it is, with its plate: "Sedan (RKC 482)". For tickets and fines. */
    public Component describe() {
        String plate = plate();
        return plate.isEmpty() ? kindName() : Component.translatable("plate.reikocars.car_with_plate", kindName(), plate);
    }

    /** What's been fitted at a Tuning Bench. */
    public com.reiko.cars.tuning.Upgrades upgrades() {
        return com.reiko.cars.tuning.Upgrades.unpack(entityData.get(DATA_UPGRADES));
    }

    public void setUpgrades(com.reiko.cars.tuning.Upgrades upgrades) {
        entityData.set(DATA_UPGRADES, upgrades.pack());
    }

    /** Its race number (0 for none) and stripes (see {@link com.reiko.cars.tuning.Livery}). */
    public com.reiko.cars.tuning.Livery livery() {
        return com.reiko.cars.tuning.Livery.unpack(entityData.get(DATA_LIVERY));
    }

    public void setLivery(com.reiko.cars.tuning.Livery livery) {
        entityData.set(DATA_LIVERY, livery.pack());
    }

    /** Its owner's own badges: on its grille, its wheels and its plates. */
    public com.reiko.cars.badge.Badges badges() {
        return entityData.get(DATA_BADGES);
    }

    public void setBadges(com.reiko.cars.badge.Badges badges) {
        entityData.set(DATA_BADGES, badges);
    }

    /** The design somebody's drawn that's all over it; a blank one if there's none. */
    public com.reiko.cars.wrap.Wrap wrap() {
        return entityData.get(DATA_WRAP);
    }

    public void setWrap(com.reiko.cars.wrap.Wrap wrap) {
        entityData.set(DATA_WRAP, wrap);
    }

    /** The lines painted on it by hand. */
    public com.reiko.cars.stripe.Stripes stripes() {
        return entityData.get(DATA_STRIPES);
    }

    public void setStripes(com.reiko.cars.stripe.Stripes stripes) {
        entityData.set(DATA_STRIPES, stripes);
    }

    /** When this player saw its wrap put on, by its {@link #tickCount}. Client-side. */
    public int wrappedAt() {
        return wrappedAt;
    }

    private int wrappedAt = -1000;

    /** When its race clock started (game time), -1 waiting at the line, or 0 if it isn't racing. */
    public long raceStart() {
        return entityData.get(DATA_RACE_START);
    }

    /** Where it is in its race: lap, checkpoint, place (packed; see {@link com.reiko.cars.racing.RaceInfo}). */
    public int raceInfo() {
        return entityData.get(DATA_RACE_INFO);
    }

    public void setRace(long start, int info) {
        if (entityData.get(DATA_RACE_START) != start) {
            entityData.set(DATA_RACE_START, start);
        }
        if (entityData.get(DATA_RACE_INFO) != info) {
            entityData.set(DATA_RACE_INFO, info);
        }
    }

    /** Its license plate number ("" until it's first been in a server world). */
    public String plate() {
        return entityData.get(DATA_PLATE);
    }

    public void setPlate(String plate) {
        entityData.set(DATA_PLATE, plate);
    }

    /** Gives it a plate if it has none, on the server. */
    private void issuePlate() {
        if (plate().isEmpty() && getServer() != null) {
            setPlate(com.reiko.cars.plate.PlateRegistry.get(getServer()).issue(random));
        }
    }

    private void tellDriver(Component message) {
        if (getControllingPassenger() instanceof Player player) {
            player.displayClientMessage(message, true);
        }
    }

    /**
     * What the driver's client has seen since it last reported: braking, handbrake skids and the hardest crash, or
     * null if there's nothing to tell. Clears what it returns. A crash is reported straight away; braking every
     * second or so.
     */
    @Nullable
    public float[] takeWearReport() {
        boolean crash = crashImpact > CarCondition.CRASH_THRESHOLD;
        if (!crash && (tickCount % 20 != 0 || (brakeWork <= 0.0 && skidWork <= 0.0 && coastWork <= 0.0))) {
            return null;
        }
        float[] report = {(float) brakeWork, (float) skidWork, (float) (crash ? crashImpact : 0.0), crashAngle, (float) coastWork};
        coastWork = 0.0;
        brakeWork = 0.0;
        skidWork = 0.0;
        crashImpact = 0.0;
        crashAngle = 0.0F;
        return report;
    }

    /**
     * Applies what the driver's client reported, within what the car could really have done. Server side.
     *
     * @param brakeSpeed speed the brakes took off, in blocks per tick, summed
     * @param skidSpeed speed taken off with the wheels locked
     * @param impact the hardest crash, in blocks per tick (0 for none)
     * @param angle where it hit, in radians round from straight ahead, positive to the car's left
     */
    public void applyWearReport(ServerPlayer from, float brakeSpeed, float skidSpeed, float impact, float angle) {
        if (getControllingPassenger() != from || isPassenger()) {
            return;
        }
        double rate = CarsConfig.get(CarsConfig.WEAR);
        double load = haulage();
        if ((brakeSpeed > 0.0F || skidSpeed > 0.0F) && tickCount - lastBrakeReport >= REPORT_INTERVAL) {
            // At most what the brakes could take off in two seconds.
            double most = braking() * 1.5 * 40;
            double braked = Mth.clamp(brakeSpeed, 0.0, most);
            double skidded = Mth.clamp(skidSpeed, 0.0, most);
            lastBrakeReport = tickCount;
            setCondition(condition.afterBraking(braked, skidded, load, rate * (1.0 - padsSpared()), padsWear()));
            regenerate(braked - skidded);
            TrailerEntity towed = trailer();
            if (towed != null) {
                towed.brakeWear(braked, skidded);
            }
            if ((condition.brakes() < 0.25F || (towed != null && towed.condition().brakes() < 0.25F)) && braked > 0.1) {
                level().playSound(from, getX(), getY(), getZ(), ModSounds.BRAKE_SQUEAL.get(), SoundSource.NEUTRAL, 0.8F, 1.0F);
            }
        }
        if (impact > 0.0F && tickCount - lastCrashReport >= REPORT_INTERVAL) {
            lastCrashReport = tickCount;
            crash(Math.min(impact, topSpeed() * CarsConfig.get(CarsConfig.SPEED) * 1.6), angle);
        }
    }

    /**
     * An electric car's motor brakes it too, charging the battery: a stop from top speed gets back what 5 to 10 blocks
     * of driving take (8 blocks' worth per block-per-tick of speed). Not with the wheels locked.
     */
    private void regenerate(double braked) {
        if (braked > 0.0 && keyedIn()) {
            recover(braked);
        }
    }

    /** What its motors get back out of {@code braked} blocks a tick of speed, if it has any that do. */
    protected void recover(double braked) {
        if (isElectric()) {
            setFuel(fuel + braked * fuelPerBlock() * REGEN_BLOCKS_PER_SPEED * CarsConfig.get(CarsConfig.FUEL_USE));
        }
    }

    /** The share of the braking that its motors do, and its brake pads don't. */
    protected double padsSpared() {
        return 0.0;
    }

    /** How much speed its motors take off it a tick, in blocks a tick, with the driver's feet off everything. */
    protected double coasts() {
        return 0.0;
    }

    /** From the driver's client: how much speed they've taken off that way since it last said. */
    public void applyCoasting(ServerPlayer from, float coasted) {
        if (getControllingPassenger() == from && !isPassenger() && coasted > 0.0F && tickCount - lastCoastReport >= REPORT_INTERVAL) {
            lastCoastReport = tickCount;
            regenerate(Mth.clamp(coasted, 0.0, coasts() * 40));
        }
    }

    /** MJ a full stop gives back, in blocks' worth of driving per block-per-tick of speed taken off. */
    static final double REGEN_BLOCKS_PER_SPEED = 8.0;

    /** The starter, or an electric car's chime. */
    public net.minecraft.sounds.SoundEvent startSound() {
        return isElectric() ? ModSounds.EV_READY.get() : ModSounds.ENGINE_START.get();
    }

    /** A head-on crash: see {@link #crash(double, double)}. */
    public void crash(double impact) {
        crash(impact, 0.0);
    }

    /**
     * The car hit something at {@code impact} blocks per tick, {@code angle} radians round from straight ahead (positive
     * to its left, a half turn its back): dents its body (and its engine, if hard) on that side, maybe cracks its glass
     * and smashes its lamps there, with a bang.
     */
    public void crash(double impact, double angle) {
        if (impact <= CarCondition.CRASH_THRESHOLD) {
            return;
        }
        com.reiko.cars.crash.Contact contact = com.reiko.cars.crash.Contact.find(this, angle);
        crash(impact, angle, contact == null ? null : contact.hit());
        if (contact != null && contact.struck() instanceof CarEntity other) {
            com.reiko.cars.crash.Crashes.struck(this, other, impact, angle, contact);
        }
    }

    /** The same, with {@code hit} saying where on it that was, if anything's known of that; and nothing about what it hit. */
    public void crash(double impact, double angle, @Nullable com.reiko.cars.crash.Hit hit) {
        if (impact <= CarCondition.CRASH_THRESHOLD) {
            return;
        }
        com.reiko.cars.drift.Drifting.crashed(this);
        com.reiko.cars.car.CarDamage whole = condition.damage();
        double damage = CarsConfig.get(CarsConfig.CRASH_DAMAGE) * crashShare(angle);
        if (damage > 0.0) {
            CarCondition before = condition;
            CarCondition after = condition.afterCrash(impact, damage);
            setCondition(after.withDamage(after.damage().afterCrash(impact * Math.min(1.0, damage), angle, condition.body() - after.body(),
                    type.isLittle(), hit, com.reiko.cars.bodyshop.BodyShop.seed(this), random)));
            com.reiko.cars.bodyshop.Cracks.settle(this, before);
            if (getControllingPassenger() instanceof net.minecraft.server.level.ServerPlayer driver) {
                com.reiko.cars.advancement.CarAdvancements.award(driver, "crash");
            }
            log.crashed(impact, angle);
            if (this instanceof com.reiko.cars.custom.CustomCar custom && custom.dash().isRecording()) {
                level().broadcastEntityEvent(this, DASHCAM_EVENT);
                custom.dash().aboard().forEach(player -> com.reiko.cars.advancement.CarAdvancements.award(player, "dashcam_crash"));
            }
            crashed(impact, angle);
            com.reiko.cars.wheels.Wobble.hit(this, impact, angle);
            com.reiko.cars.setup.Knocks.hit(this, impact, angle);
        }
        com.reiko.cars.crash.Crashes.shaken(this, impact, angle, hit, whole);
        TrailerEntity towed = trailer();
        if (towed != null) {
            towed.crash(impact * TrailerEntity.CRASH_SHARE, false); // the load shoves the trailer into the cab
        }
        boolean hard = impact > 0.55;
        level().playSound(null, getX(), getY(), getZ(), hard ? ModSounds.CRUMPLE_HEAVY.get() : ModSounds.CRUMPLE_LIGHT.get(), SoundSource.NEUTRAL,
                (float) Math.min(1.4, 0.35 + impact), 1.12F - (float) Math.min(0.3, impact * 0.2));
        if (level() instanceof ServerLevel server) {
            // Sparks where it hit.
            Vec3 at = hit != null ? position().add(forward().scale(hit.z() * length() * 0.45)).add(left().scale(-hit.x() * across() * 0.45))
                    : position().add(forward().scale(Math.cos(angle) * length() * 0.45)).add(left().scale(Math.sin(angle) * across() * 0.45));
            server.sendParticles(ParticleTypes.CRIT, at.x, getY() + tall() * 0.4, at.z, (int) (6 + impact * 12),
                    across() * 0.3, 0.2, across() * 0.3, 0.2);
        }
    }

    // ---- driven over ----

    /** How flat a car's roof is by the time there's no getting into it. */
    private static final float NO_ROOM = 0.25F;

    /** Whether its roof's down too far for anyone to get in. */
    public boolean isFlattened() {
        return condition().damage().roof() > NO_ROOM;
    }

    /** Something heavy's on it, and its roof's {@code flat} now: its windows go, and whoever's in it gets out. {@code by} is who's driving, if anyone. */
    public void flatten(float flat, @Nullable LivingEntity by) {
        float before = condition.damage().roof();
        if (level().isClientSide || flat <= before) {
            return;
        }
        if (flat > NO_ROOM * 0.5F) {
            for (Entity rider : List.copyOf(riders())) {
                rider.stopRiding(); // (out of the doors, and none the worse for it)
            }
        }
        com.reiko.cars.car.CarDamage hurt = condition.damage().afterCrush(flat, random);
        int glass = 0;
        for (int i = 0; i < CarDamage.WINDOWS; i++) {
            glass += hurt.window(i) == CarDamage.SHATTERED && condition.damage().window(i) != CarDamage.SHATTERED ? 1 : 0;
        }
        if (before <= NO_ROOM && flat > NO_ROOM) {
            log.write(com.reiko.cars.logbook.Logbook.Kind.FLATTENED, Component.empty(), by instanceof Player player ? com.reiko.cars.logbook.CarLog.name(player) : "", -1.0);
        }
        float body = Math.min(condition.body(), Math.max(0.0F, 1.0F - flat * 1.03F));
        setCondition(condition.with(Part.BODY, body).withDamage(hurt));
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        double top = getY() + tall() * hurt.height();
        if (before <= 0.0F || (int) (flat * 9.0F) > (int) (before * 9.0F)) {
            level().playSound(null, getX(), top, getZ(), ModSounds.CRUNCH.get(), SoundSource.NEUTRAL, 1.1F, 0.8F + random.nextFloat() * 0.35F);
            server.sendParticles(ParticleTypes.CRIT, getX(), top, getZ(), 10, across() * 0.35, 0.1, across() * 0.35, 0.25);
        }
        if (glass > 0) {
            level().playSound(null, getX(), top, getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F + random.nextFloat() * 0.3F);
            server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState()),
                    getX(), top, getZ(), 14 * glass, across() * 0.4, 0.15, across() * 0.4, 0.15);
        }
    }

    /** How high it is with all that's on its roof. */
    public double standsTall() {
        return getBbHeight();
    }

    /** (As tall as what's left of it.) */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions whole = super.getDimensions(pose);
        float left = entityData.get(DATA_CONDITION).damage().height();
        return left >= 1.0F ? whole : whole.scale(1.0F, left);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (DATA_WRAP.equals(data) && tickCount > 5) {
            wrappedAt = tickCount;
        }
        if (DATA_CONDITION.equals(data) && Math.abs(getBbHeight() - getDimensions(getPose()).height()) > 0.01F) {
            refreshDimensions();
        }
    }

    // ---- paint, owner, lock ----

    /** Its paint: a color, and a finish (see {@link Paint}). */
    public int color() {
        return entityData.get(DATA_COLOR);
    }

    public void setColor(int paint) {
        int before = color();
        entityData.set(DATA_COLOR, Paint.tidy(paint));
        if (!level().isClientSide && color() != before) {
            com.reiko.cars.care.Detailing.resprayed(this);
        }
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

    /** A new owner who may not be on (a dealership's, for a trade-in). */
    public void setOwner(UUID id, String name) {
        entityData.set(DATA_OWNER, Optional.of(id));
        ownerName = name;
    }

    // ---- for sale ----

    /** What its owner is selling it for, in cents, or -1 if it isn't for sale. */
    public long salePrice() {
        return entityData.get(DATA_SALE_PRICE);
    }

    public boolean isForSale() {
        return salePrice() >= 0;
    }

    /** Puts it up for sale at {@code cents}, or takes it off sale with -1. */
    public void setSalePrice(long cents) {
        entityData.set(DATA_SALE_PRICE, cents < 0 ? -1L : cents);
    }

    public boolean isOwner(Player player) {
        return player.getUUID().equals(owner());
    }

    // ---- impound lots, rentals and car loans (see com.reiko.cars.impound, .rental and .finance) ----

    /** Why and where it's held, if it's at an impound lot. Server side; clients see {@link #isImpounded()}. */
    @Nullable
    private com.reiko.cars.impound.Impound impound;
    /** Who it's rented to and until when, if it's out on rent. Server side; clients see {@link #renter()}. */
    @Nullable
    private com.reiko.cars.rental.Rental rental;
    /** The car loan it was bought on, until it's paid off. Server side. */
    @Nullable
    private UUID loanId;
    /** Whether it was picked up by a tow truck from an expired parking meter: dropped at an impound lot, it's impounded. */
    private boolean towedBadlyParked;

    @Nullable
    public com.reiko.cars.impound.Impound impound() {
        return impound;
    }

    public void setImpound(@Nullable com.reiko.cars.impound.Impound impound) {
        this.impound = impound;
        entityData.set(DATA_IMPOUNDED, impound != null);
        if (impound != null) {
            setLocked(true);
            setSalePrice(-1);
            setSiren(false);
        }
    }

    /** Whether it's held at an impound lot: its owner can't get in, drive it or pick it up until it's released. */
    public boolean isImpounded() {
        return entityData.get(DATA_IMPOUNDED);
    }

    /** Whether {@code player} runs the impound lot that holds it (or is an admin): they may move it about the lot. */
    public boolean holdsImpounded(Player player) {
        return impound != null && (player.getUUID().equals(impound.lotOwner()) || player.hasPermissions(2));
    }

    @Nullable
    public com.reiko.cars.rental.Rental rental() {
        return rental;
    }

    public void setRental(@Nullable com.reiko.cars.rental.Rental rental) {
        this.rental = rental;
        entityData.set(DATA_RENTER, rental == null ? Optional.empty() : Optional.of(rental.renter()));
        entityData.set(DATA_RENTAL_UNTIL, rental == null ? 0L : rental.until());
    }

    /** Who it's rented to, on either side, or null. */
    @Nullable
    public UUID renter() {
        return entityData.get(DATA_RENTER).orElse(null);
    }

    /** When its rental runs out, in game time (0 if it isn't rented). */
    public long rentalUntil() {
        return entityData.get(DATA_RENTAL_UNTIL);
    }

    /** Whether {@code player} has it on rent right now: then they may open and drive it as if they had its key. */
    public boolean rentedBy(Player player) {
        return player.getUUID().equals(renter()) && level().getGameTime() < rentalUntil();
    }

    @Nullable
    public UUID loanId() {
        return loanId;
    }

    public void setLoanId(@Nullable UUID loanId) {
        this.loanId = loanId;
    }

    public boolean towedBadlyParked() {
        return towedBadlyParked;
    }

    public void setTowedBadlyParked(boolean towedBadlyParked) {
        this.towedBadlyParked = towedBadlyParked;
    }

    // ---- the work vehicles (see WorkVehicles) ----

    /** What an ice cream truck sells each item in its freezer for, in cents: unpriced items aren't for sale. */
    private final java.util.Map<Item, Long> shopPrices = new java.util.LinkedHashMap<>();
    /** The mixer's drum's turn, client side, in radians. */
    private float drumSpin;
    private float drumSpinO;

    public boolean sirenOn() {
        return entityData.get(DATA_SIREN);
    }

    public void setSiren(boolean on) {
        entityData.set(DATA_SIREN, on && type.hasSiren());
    }

    public long tipStart() {
        return entityData.get(DATA_TIP_START);
    }

    // ---- dirt (see com.reiko.cars.wash) ----

    /** How dirty it is, from 0 (clean) to 1 (filthy). */
    public float dirt() {
        return entityData.get(DATA_DIRT);
    }

    public void setDirt(float dirt) {
        float clamped = Mth.clamp(dirt, 0.0F, 1.0F);
        if (clamped < 0.001F) {
            clamped = 0.0F;
        }
        if (!level().isClientSide && clamped < dirt()) {
            climate.washed(dirt() - clamped, clamped == 0.0F);
        }
        entityData.set(DATA_DIRT, clamped);
    }

    /** What's been done for its paint by hand: clay, polish, wax and ceramic coating. */
    public com.reiko.cars.care.Care care() {
        return entityData.get(DATA_CARE);
    }

    public void setCare(com.reiko.cars.care.Care care) {
        entityData.set(DATA_CARE, care);
    }

    // ---- weather (see com.reiko.cars.weather) ----

    /** When lightning last struck it (game time; not saved). */
    private long lastStruck = -100;

    /** How much snow's on it, from 0 to 1. */
    public float snow() {
        return entityData.get(DATA_SNOW);
    }

    public void setSnow(float snow) {
        float clamped = Mth.clamp(snow, 0.0F, 1.0F);
        entityData.set(DATA_SNOW, clamped < 0.001F ? 0.0F : clamped);
    }

    public long lastStruck() {
        return lastStruck;
    }

    public void setLastStruck(long time) {
        lastStruck = time;
    }

    /** Lightning scorches a car's body; it doesn't set it alight. */
    @Override
    public void thunderHit(ServerLevel level, net.minecraft.world.entity.LightningBolt bolt) {
        com.reiko.cars.weather.CarWeather.struck(this);
    }

    // ---- the fire truck (see com.reiko.cars.fire) ----

    /** Millibuckets of water in its tank: always 0 for anything but a fire truck. */
    public int water() {
        return entityData.get(DATA_WATER);
    }

    public void setWater(int millibuckets) {
        entityData.set(DATA_WATER, Mth.clamp(millibuckets, 0, waterCapacity()));
    }

    /** Millibuckets of water its tank holds: 0 for anything that hasn't one. */
    public int waterCapacity() {
        return type.isFireTruck() ? com.reiko.cars.fire.FireTrucks.tankCapacity() : 0;
    }

    /** How full its water tank is, 0 to 1. */
    public float waterFraction() {
        int capacity = waterCapacity();
        return capacity <= 0 ? 0.0F : Math.min(1.0F, water() / (float) capacity);
    }

    public long ladderStart() {
        return entityData.get(DATA_LADDER_START);
    }

    /** Whether the ladder is going up or is up. */
    public boolean ladderUp() {
        return entityData.get(DATA_LADDER_UP);
    }

    public int ladderHeight() {
        return entityData.get(DATA_LADDER_HEIGHT);
    }

    /** Starts the ladder going up (to {@code height} blocks) or down, now. */
    public void moveLadder(boolean up, int height) {
        entityData.set(DATA_LADDER_UP, up);
        if (up) {
            entityData.set(DATA_LADDER_HEIGHT, height);
        }
        entityData.set(DATA_LADDER_START, level().getGameTime());
    }

    /** Whether a road paver's screed is down, laying road. */
    public boolean paving() {
        return entityData.get(DATA_PAVING);
    }

    public void setPaving(boolean on) {
        entityData.set(DATA_PAVING, on);
    }

    public com.reiko.cars.road.PaverSettings paverSettings() {
        return paverSettings;
    }

    public void setPaverSettings(com.reiko.cars.road.PaverSettings settings) {
        this.paverSettings = settings;
    }

    /** A road paver's road in progress, on the server. */
    public com.reiko.cars.road.RoadPaver.State paverState() {
        return paverState;
    }

    // ---- construction machines (see com.reiko.cars.construction) ----

    /** What makes it a construction machine, or null if it isn't one. */
    @Nullable
    public com.reiko.cars.construction.Machine machine() {
        return machine;
    }

    /** What the machine's doing: {@link com.reiko.cars.construction.Machine#WORKING} and the rest. */
    public int machineFlags() {
        return entityData.get(DATA_MACHINE);
    }

    public void setMachineFlags(int flags) {
        entityData.set(DATA_MACHINE, flags);
    }

    /** Where its arm's headed: how far round (degrees), out and up (blocks). */
    public org.joml.Vector3f armTarget() {
        return entityData.get(DATA_ARM);
    }

    public void setArmTarget(org.joml.Vector3f target) {
        org.joml.Vector3f now = armTarget();
        // (Not for a hair's breadth: that would be a packet to everyone, every tick, as the driver's view settles.)
        if (Math.abs(Mth.wrapDegrees(target.x - now.x)) > 0.15F || Math.abs(target.y - now.y) > 0.01F || Math.abs(target.z - now.z) > 0.01F) {
            entityData.set(DATA_ARM, target);
        }
    }

    /** How many blocks are in its bucket, or in front of its blade. */
    public int machineLoad() {
        return entityData.get(DATA_LOAD);
    }

    /** What they mostly are, or the block on the crane's hook; air for nothing. */
    public BlockState machineLoadBlock() {
        return entityData.get(DATA_LOAD_BLOCK);
    }

    public void setMachineLoad(int count, BlockState block) {
        entityData.set(DATA_LOAD, count);
        entityData.set(DATA_LOAD_BLOCK, block);
    }

    /** The way its seats face: with an excavator's or a crane's cab, which turns. */
    public float seatYaw() {
        return machine == null ? getYRot() : getYRot() + machine.cabSwing();
    }

    /** The ladder's come all the way down. */
    public void stowLadder() {
        entityData.set(DATA_LADDER_UP, false);
        entityData.set(DATA_LADDER_START, -1L);
    }

    /** How far up the ladder is, 0 (stowed on the roof) to 1 (raised and fully out). */
    public float ladderOut(float partialTick) {
        long start = ladderStart();
        if (start < 0) {
            return 0.0F;
        }
        float ticks = level().getGameTime() - start + partialTick;
        return ladderUp() ? Math.min(1.0F, ticks / com.reiko.cars.fire.FireLadder.RAISE_TICKS)
                : Math.max(0.0F, 1.0F - ticks / com.reiko.cars.fire.FireLadder.LOWER_TICKS);
    }

    /** Whether its ladder is anything but stowed: then it can't be driven. */
    public boolean ladderDeployed() {
        return ladderStart() >= 0;
    }

    /** Ticks it's stood still for, on the server. */
    private int stillTicks;

    /** Whether it's been standing still for half a second or more, on the server. */
    public boolean standingStill() {
        return stillTicks >= 10 && !isPassenger();
    }

    /** Where the raised ladder's climbable column starts, on the server: kept while it's up, so it comes down where it went up. */
    @Nullable
    public BlockPos ladderBase;

    // ---- the radio (see CarRadio) ----

    public int radioState() {
        return entityData.get(DATA_RADIO);
    }

    public void setRadioState(int state) {
        entityData.set(DATA_RADIO, state);
    }

    /** When the disc in the radio started, in game time. */
    public long radioStart() {
        return entityData.get(DATA_RADIO_START);
    }

    /** The disc starts again from the top, now. Server side. */
    public void restartRadio() {
        entityData.set(DATA_RADIO_START, level().getGameTime());
    }

    /** Whether there was a player aboard last tick, so the disc starts over when someone gets back in. */
    private boolean radioHadListener;

    /** Whether its radio plays even with nobody aboard. */
    public boolean playsToNobody() {
        return false;
    }

    /** The radio's disc slot. Server side; clients see {@link #radioDiscPlaying()}. */
    public SimpleContainer radioDisc() {
        return radioDisc;
    }

    /** The disc in the radio, as every client sees it. */
    public ItemStack radioDiscPlaying() {
        return entityData.get(DATA_RADIO_DISC);
    }

    /** Puts {@code disc} on without its being in the slot: one that's been copied on to a dash screen. */
    public void showDisc(ItemStack disc) {
        if (!ItemStack.isSameItemSameComponents(disc, radioDiscPlaying())) {
            entityData.set(DATA_RADIO_DISC, disc.copy());
        }
    }

    // ---- traffic cameras (see TrafficCameras) ----

    /** When a red-light or speed camera last fined this car, in game time. Server side, not saved. */
    public long lastRedLightFine = -1_000_000L;
    public long lastSpeedingFine = -1_000_000L;
    /** Where the car was over the last half second, for its speed past a speed camera. */
    private final Vec3[] trail = new Vec3[10];
    private int trailAt;

    // ---- turn signals and the alarm (see CarSignals) ----

    // Server-side: how far it's turned since the signal went on, and for how many ticks it's run straight since.
    float signalTurned;
    int signalStraight;
    float signalYaw;
    boolean wasBrokenDown;
    /** Server-side: until when loud noises won't set off its alarm again. */
    long usedToNoiseUntil;
    /** Server-side: its alarm's going off though it isn't locked, somebody having got in the wrong way. */
    boolean brokenInto;

    /** {@link CarSignals#OFF}, {@link CarSignals#LEFT}, {@link CarSignals#RIGHT} or {@link CarSignals#HAZARDS}. */
    public byte signal() {
        return entityData.get(DATA_SIGNAL);
    }

    public void setSignal(byte signal) {
        entityData.set(DATA_SIGNAL, signal);
        signalTurned = 0.0F;
        signalStraight = 0;
    }

    /** When the alarm stops, in game time; 0 if it isn't sounding. */
    public long alarmUntil() {
        return entityData.get(DATA_ALARM_UNTIL);
    }

    public void setAlarmUntil(long gameTime) {
        entityData.set(DATA_ALARM_UNTIL, gameTime);
    }

    /** Whether its alarm is sounding. */
    public boolean alarmOn() {
        return alarmUntil() > level().getGameTime();
    }

    /** Whether {@code player} could unlock it: its owner, an admin, or someone with its key. */
    public boolean opensLocks(Player player) {
        return opens(player);
    }

    public void setTipStart(long gameTime) {
        entityData.set(DATA_TIP_START, gameTime);
    }

    /** How far the dump truck's bed is tipped up, 0 to 1, for drawing. */
    public float bedTilt(float partialTick) {
        long start = tipStart();
        return start < 0 ? 0.0F : WorkVehicles.tilt(level().getGameTime() - start + partialTick);
    }

    /** The mixer's drum's turn, in radians, for drawing. */
    public float drumSpin(float partialTick) {
        return Mth.lerp(partialTick, drumSpinO, drumSpin);
    }

    public java.util.Map<Item, Long> shopPrices() {
        return shopPrices;
    }

    /** Its insurance, if it was ever insured (it may have run out, or be its last owner's). Server side. */
    @Nullable
    private com.reiko.cars.insurance.Policy policy;

    @Nullable
    public com.reiko.cars.insurance.Policy policy() {
        return policy;
    }

    public void setPolicy(@Nullable com.reiko.cars.insurance.Policy policy) {
        this.policy = policy;
    }

    /** Its cover now, if it's insured for its current owner. */
    @Nullable
    public com.reiko.cars.insurance.Policy activePolicy() {
        UUID owner = owner();
        return policy != null && owner != null && policy.covers(owner, level().getGameTime()) ? policy : null;
    }

    /**
     * Owners, admins and anyone carrying its key can always get in. Anyone can get into an unlocked or unowned car,
     * or join someone inside who could open it.
     */
    public boolean canBeUsedBy(Player player) {
        if (isImpounded()) {
            // Held at an impound lot: only whoever runs the lot (or an admin) gets in, to move it about.
            return impound == null ? player.hasPermissions(2) : holdsImpounded(player);
        }
        if (!isLocked() || owner() == null || opens(player) || hasPassenger(player)) {
            return true;
        }
        return getPassengers().stream().anyMatch(passenger -> passenger instanceof Player p && opens(p));
    }

    /** Whether {@code player} can open it when it's locked: its owner, an admin, or someone with its key. */
    private boolean opens(Player player) {
        return opensAll(player) || valets.opens(player);
    }

    /** The same, but not with nothing more than a valet key. */
    private boolean opensAll(Player player) {
        return isOwner(player) || player.hasPermissions(2) || CarKeys.holds(player, lockCode()) || rentedBy(player);
    }

    /** Whether {@code player} could open it if it were locked: its owner, an admin, someone with its key, its renter. */
    public boolean holdsKeyFor(Player player) {
        return opens(player);
    }

    /**
     * Shut in a garage (see {@link com.reiko.cars.garage.GarageDoors#garaged}), locked or not, it's only for whoever
     * could open it locked, and anyone joining them inside.
     */
    private boolean garagedAgainst(Player player) {
        if (owner() == null || opens(player) || hasPassenger(player)
                || getPassengers().stream().anyMatch(passenger -> passenger instanceof Player rider && opens(rider))) {
            return false;
        }
        return com.reiko.cars.garage.GarageDoors.garaged(this);
    }

    // ---- keys ----

    @Override
    public long lockCode() {
        return entityData.get(DATA_LOCK_CODE);
    }

    @Override
    public void setLockCode(long code) {
        if (lockCode() != 0L && lockCode() != code) {
            valets.clear(); // (they've the same teeth as the rest of its keys, so they don't turn any more)
        }
        entityData.set(DATA_LOCK_CODE, code);
    }

    /** The valet keys that are out for it. */
    public com.reiko.cars.key.Valets valets() {
        return valets;
    }

    /** What clients are told about those. */
    public CompoundTag valetTag() {
        return entityData.get(DATA_VALETS);
    }

    public void setValetTag(CompoundTag tag) {
        entityData.set(DATA_VALETS, tag);
    }

    /** Whether {@code player} can't go into its trunk or its glovebox, having come by nothing better than a valet key: they're told. */
    public boolean isShutTo(ServerPlayer player) {
        if (owner() == null || valets.opensTrunk(player, opensAll(player))) {
            return false;
        }
        player.displayClientMessage(Component.translatable("key.reikocars.valet.no_trunk"), true);
        playSound(ModSounds.LOCK.get(), 0.5F, 0.6F);
        return true;
    }

    /** Whether it'll start for {@code driver}, who may have any key to it, or need none. */
    private boolean turnsFor(Player driver) {
        boolean free = startsWithout(driver) && (valets.isEmpty() || canManage(driver)) || CarKeys.holds(driver, lockCode()) || rentedBy(driver);
        return level().isClientSide ? free || valets.opens(driver) : valets.drive(driver, valets.usedBy(driver, free)) || free;
    }

    // Whose key it is that's sticking, and till when.
    @Nullable
    private UUID turning;
    private int turnsAt;

    /** Whether {@code driver} has a key in it that's so roughly cut it takes some turning. */
    private boolean sticks(Player driver) {
        if (driver.getUUID().equals(turning)) {
            return tickCount < turnsAt;
        }
        turning = driver.getUUID();
        int sticks = startsWithout(driver) ? 0 : CarKeys.sticks(driver, this);
        turnsAt = tickCount + sticks;
        return sticks > 0;
    }

    @Override
    public String nameKey() {
        return "entity.reikocars." + type.id();
    }

    /** Whether the driver can't drive it for want of a valid driver's license (with licenses required). */
    public boolean unlicensed() {
        return entityData.get(DATA_UNLICENSED);
    }

    /** Whether the driver may start it: they carry its key, or it needs none (see {@link CarKeys#required}). */
    public boolean keyedIn() {
        return entityData.get(DATA_KEYED);
    }

    /** Whether it starts for {@code driver} with no key on them: when the server doesn't ask for one, and nor does the car. */
    protected boolean startsWithout(Player driver) {
        return !CarKeys.required(this);
    }

    // ---- without its key (see the security package) ----

    /** Server-side: who's got it running with no key. */
    @Nullable
    private UUID hotwirer;

    private boolean theft(int flag) {
        return (entityData.get(DATA_THEFT) & flag) != 0;
    }

    private void setTheft(int flag, boolean on) {
        byte flags = entityData.get(DATA_THEFT);
        entityData.set(DATA_THEFT, (byte) (on ? flags | flag : flags & ~flag));
    }

    /** Whether it's running on twisted wires, for as long as whoever did it stays at the wheel. */
    public boolean isHotwired() {
        return theft(HOTWIRED);
    }

    public void setHotwired(boolean hotwired) {
        hotwirer = hotwired && getControllingPassenger() != null ? getControllingPassenger().getUUID() : null;
        setTheft(HOTWIRED, hotwirer != null);
    }

    /** Whether the wires are hanging out of its steering column, so it takes nobody long to start it, till somebody with the key puts them back. */
    public boolean hasWiresOut() {
        return theft(WIRES_OUT);
    }

    public void setWiresOut(boolean out) {
        setTheft(WIRES_OUT, out);
    }

    /** Whether somebody's driven it off without its key, and it hasn't been back in its owner's hands since: the police can tell. */
    public boolean isStolen() {
        return theft(STOLEN);
    }

    public void setStolen(boolean stolen) {
        setTheft(STOLEN, stolen);
    }

    /** On the server: {@code key}'s in its ignition now, or none is. */
    protected void turnedWith(ItemStack key) {
    }

    /** From how far off its key works, in blocks. */
    public double fobRange() {
        return CarKeys.FOB_RANGE;
    }

    /** Works out whether the driver has the key, on the server; with {@code announce}, starts the engine when they get it. */
    private boolean updateKey(boolean announce) {
        boolean keyed = getControllingPassenger() instanceof Player driver
                && (isImpounded() ? holdsImpounded(driver)
                        : rental != null && driver.getUUID().equals(rental.renter()) ? rentedBy(driver) // out of time, out of luck
                        : turnsFor(driver));
        if (!level().isClientSide) {
            if (getControllingPassenger() instanceof Player driver) {
                keyed &= !keyed || entityData.get(DATA_KEYED) || !sticks(driver);
            } else {
                turning = null;
                valets.drive(null, null);
            }
            if (isHotwired()) {
                if (getControllingPassenger() instanceof Player driver && driver.getUUID().equals(hotwirer)) {
                    keyed = true;
                } else {
                    setHotwired(false); // whoever had it running has got out: it dies
                }
            }
            // With licenses required, no license (or a suspended one), no driving: except on the driving test.
            boolean unlicensed = getControllingPassenger() instanceof ServerPlayer driver && !com.reiko.cars.license.LicenseService.mayDrive(driver);
            if (entityData.get(DATA_UNLICENSED) != unlicensed) {
                entityData.set(DATA_UNLICENSED, unlicensed);
            }
            keyed &= !unlicensed;
            turnedWith(keyed && getControllingPassenger() instanceof Player driver && !isHotwired() ? CarKeys.turning(driver, this) : ItemStack.EMPTY);
        }
        boolean was = entityData.get(DATA_KEYED);
        if (keyed != was) {
            entityData.set(DATA_KEYED, keyed);
            if (announce && keyed && hasFuel() && canRun() && !isBrokenDown()) {
                playSound(startSound(), 1.0F, 1.0F);
            }
        }
        return keyed;
    }

    // ---- fares ----

    /** The city bus's or taxi's fares and their passengers (the server's; the client's knows nothing). */
    public CarFares fares() {
        return fares;
    }

    /** A city bus's route and the riders who've rung for the next stop (the server's). */
    public com.reiko.cars.bus.BusLine busLine() {
        return busLine;
    }

    /** A city bus's route number, 0 for none. */
    public int busRoute() {
        return entityData.get(DATA_BUS) & 0xFF;
    }

    /** Whether someone on the bus has rung for the next stop. */
    public boolean stopRequested() {
        return (entityData.get(DATA_BUS) & 0x100) != 0;
    }

    /** The name of the bus's next stop, "" for none. */
    public String nextStopName() {
        return entityData.get(DATA_NEXT_STOP);
    }

    public void setBusDisplay(int route, boolean bell, String nextStop) {
        int packed = (route & 0xFF) | (bell ? 0x100 : 0);
        if (entityData.get(DATA_BUS) != packed) {
            entityData.set(DATA_BUS, packed);
        }
        if (!entityData.get(DATA_NEXT_STOP).equals(nextStop)) {
            entityData.set(DATA_NEXT_STOP, nextStop);
        }
    }

    /** The taxi's meter, in cents, or -1 when it isn't running. */
    public long meterCents() {
        return entityData.get(DATA_METER);
    }

    public void setMeter(long cents) {
        if (entityData.get(DATA_METER) != cents) {
            entityData.set(DATA_METER, cents);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        int seat = seatOf(passenger);
        if (!level().isClientSide && seat >= 0) {
            // Everyone behind them moves up one, belts and all.
            int belts = entityData.get(DATA_BELTS);
            int before = belts & (1 << seat) - 1;
            entityData.set(DATA_BELTS, before | (belts >>> seat + 1) << seat);
        }
        super.removePassenger(passenger);
        if (!level().isClientSide) {
            fares.riderLeft(passenger);
            busLine.riderLeft(passenger);
            if (isHotwired() && getControllingPassenger() == null) {
                setHotwired(false);
                playSound(ModSounds.ENGINE_DIES.get(), 0.6F, 1.1F);
            }
        }
    }

    /** Checks the driver's pockets for the key now, rather than on the next tick (as after handing them one). */
    public boolean checkKey() {
        return updateKey(true);
    }

    /** Why the driver can't start it: no key. */
    private Component noKeyMessage(Player driver) {
        if (com.reiko.cars.security.Hotwiring.hasStrippers(driver) && com.reiko.cars.security.Theft.refusal(driver, this) == null) {
            return Component.translatable("security.reikocars.hint", kindName());
        }
        return canManage(driver) ? Component.translatable("key.reikocars.no_key_owner", kindName())
                : Component.translatable("key.reikocars.no_key", kindName());
    }

    /** The lights flash twice: locked or unlocked with a key. */
    public void flashLights() {
        level().broadcastEntityEvent(this, FLASH_EVENT);
    }

    /** Its lights come on for a bit, so whoever has its key can see where they're going; or go off again. */
    public void lightUp() {
        level().broadcastEntityEvent(this, LIGHT_UP_EVENT);
    }

    /** Whether there's anything at the back for a key to open. */
    public boolean hasTrunk() {
        return storageRows() > 0;
    }

    /** Its trunk, by a button on its key, from {@code away} blocks off; says why not, if it can't be. */
    @Nullable
    public Component openTrunk(ServerPlayer player, double away) {
        if (!hasTrunk()) {
            return Component.translatable("key.reikocars.no_trunk");
        }
        if (away > TRUNK_REACH) {
            return Component.translatable("key.reikocars.trunk_far");
        }
        openBed(player);
        return null;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == FLASH_EVENT) {
            flashTicks = 12;
        } else if (id == LIGHT_UP_EVENT) {
            litTicks = litTicks > 0 ? 0 : LIT_UP;
        } else if (id == DASHCAM_EVENT) {
            com.reiko.cars.dash.DashInbox.crash.accept(this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Whether the lights are on for a key's flash. Client-side. */
    public boolean lightsFlashing() {
        return litTicks > 0 || flashTicks > 0 && (flashTicks / 3) % 2 == 1;
    }

    /** Who may break the car to pick it up or repaint it: its owner, an admin, or anyone if nobody owns it. */
    public boolean canManage(Player player) {
        if (isImpounded()) {
            return player.hasPermissions(2); // not its owner's to pick up or repaint while it's held
        }
        return owner() == null || isOwner(player) || player.hasPermissions(2);
    }

    // ---- interaction ----

    /** Right-clicking an ice cream truck's serving hatch: its shop. */
    @Override
    public InteractionResult interactAt(Player player, Vec3 at, InteractionHand hand) {
        Item held = player.getItemInHand(hand).getItem();
        boolean tool = held instanceof ForSaleSignItem || held instanceof com.reiko.cars.key.BlankKeyItem || held instanceof com.reiko.cars.key.CarKeyItem
                || com.reiko.cars.care.CareToolItem.isHandTool(player.getMainHandItem()) || com.reiko.cars.service.ServiceItem.isFor(player.getMainHandItem(), this);
        if (type == CarType.ICE_CREAM_TRUCK && !player.isSecondaryUseActive() && !hasPassenger(player) && !isForSale() && !tool
                && (WorkVehicles.atHatch(this, at) || !canBeUsedBy(player))) {
            if (player instanceof ServerPlayer serverPlayer) {
                com.reiko.cars.icecream.IceCreamMenu.open(serverPlayer, this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.interactAt(player, at, hand);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        log.hands(player);
        if (held.getItem() instanceof com.reiko.cars.logbook.LogbookItem) {
            return com.reiko.cars.logbook.LogbookItem.useOn(this, player);
        }
        InteractionResult plugged = com.reiko.cars.electric.HomeCharger.useOn(this, player, hand);
        if (plugged != null) {
            return plugged;
        }
        if (com.reiko.cars.care.CareToolItem.isHandTool(player.getMainHandItem()) || com.reiko.cars.service.ServiceItem.isFor(player.getMainHandItem(), this)) {
            return InteractionResult.PASS; // that's up to the tool (and an empty other hand gets nobody in)
        }
        if (held.getItem() instanceof com.reiko.cars.license.TicketBookItem) {
            // A police officer's plate check.
            if (player instanceof ServerPlayer officer) {
                com.reiko.cars.license.TicketService.checkCar(officer, this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof com.reiko.cars.badge.BadgeItem) {
            return com.reiko.cars.badge.BadgeItem.useOn(this, player, hand);
        }
        if (held.getItem() instanceof com.reiko.cars.stripe.StripingBrushItem) {
            return com.reiko.cars.stripe.StripingBrushItem.useOn(this, player, hand);
        }
        if (held.getItem() instanceof com.reiko.cars.wrap.WrapItem) {
            return com.reiko.cars.wrap.WrapItem.useOn(this, player, hand);
        }
        if (held.is(com.reiko.cars.registry.ModItems.LOCK_PICKS.get()) && !hasPassenger(player)) {
            return com.reiko.cars.security.LockPicking.useOn(this, player, hand);
        }
        InteractionResult keyed = CarKeys.useOn(this, player, hand);
        if (keyed != null) {
            return keyed;
        }
        if (held.getItem() instanceof ForSaleSignItem) {
            // The owner sets a price on it (or takes it off sale).
            if (!isOwner(player)) {
                return refuse(player, Component.translatable("car.reikocars.not_yours", ownerName));
            }
            if (player instanceof ServerPlayer serverPlayer) {
                CarSaleMenu.open(serverPlayer, this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isForSale() && !isOwner(player) && !player.isSecondaryUseActive() && !isPassenger() && !hasPassenger(player)) {
            // For sale: anyone else gets the buying screen.
            if (player instanceof ServerPlayer serverPlayer) {
                CarSaleMenu.open(serverPlayer, this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        InteractionResult dug = com.reiko.cars.offroad.Recovery.useOn(this, player, hand);
        if (dug != InteractionResult.PASS) {
            return dug;
        }
        InteractionResult packed = com.reiko.cars.crash.Airbags.useOn(this, player, hand);
        if (packed != InteractionResult.PASS) {
            return packed;
        }
        InteractionResult weathered = com.reiko.cars.climate.WeatherWork.useOn(this, player, hand);
        if (weathered != InteractionResult.PASS) {
            return weathered;
        }
        if (com.reiko.cars.wash.HandWash.holdsWater(held) && !isPassenger()
                && (waterCapacity() == 0 || player.isSecondaryUseActive() || water() >= waterCapacity())) {
            // A bucket of water thrown over it washes it (a fire truck's tank takes it first, unless they're sneaking).
            InteractionResult washed = com.reiko.cars.wash.HandWash.wash(this, player, hand);
            if (washed != InteractionResult.PASS) {
                return washed;
            }
        }
        if (player.isSecondaryUseActive()) {
            if (takesFares() && held.isEmpty()) {
                // The owner sets the fares; anyone else is told them.
                if (player instanceof ServerPlayer serverPlayer) {
                    if (canManage(player) && owner() != null) {
                        FareSettingsMenu.open(serverPlayer, this);
                    } else {
                        serverPlayer.displayClientMessage(fares.priceLine(), true);
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (storageRows() == 0) {
                return InteractionResult.PASS;
            }
            if (!canBeUsedBy(player)) {
                return refuseLocked(player);
            }
            if (garagedAgainst(player)) {
                return refuse(player, Component.translatable("car.reikocars.garaged", ownerName));
            }
            if (player instanceof ServerPlayer serverPlayer) {
                if (type.isPaver()) {
                    com.reiko.cars.road.PaverMenu.open(serverPlayer, this);
                } else {
                    openBed(serverPlayer);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof DyeItem dye) {
            if (!canManage(player)) {
                return refuse(player, Component.translatable("car.reikocars.not_yours", ownerName));
            }
            int paint = Paint.recolored(color(), Paint.rgb(dye.getDyeColor()));
            if (paint != color()) {
                if (!level().isClientSide) {
                    setColor(paint);
                    held.consume(1, player);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }
        if (held.getItem() instanceof com.reiko.cars.paint.SprayGunItem) {
            return com.reiko.cars.paint.SprayGunItem.useOn(this, player, held);
        }
        if (waterCapacity() > 0 && FluidUtil.getFluidContained(held).filter(fluid -> fluid.is(net.minecraft.tags.FluidTags.WATER)).isPresent()) {
            // A bucket (or any container) of water goes in the water tank.
            if (!level().isClientSide) {
                com.reiko.cars.fire.FireTrucks.pourWater(this, player, hand);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof com.reiko.cars.fire.FireHoseItem || held.getItem() instanceof com.reiko.cars.wash.PressureWasherItem) {
            return InteractionResult.PASS; // spraying, not getting in
        }
        if (CarsConfig.get(CarsConfig.BUCKET_FUELING) && FluidUtil.getFluidContained(held).filter(CarFuel::isFuel).isPresent()) {
            FuelType poured = FuelType.of(FluidUtil.getFluidContained(held).get());
            if (!takesFuel(poured)) {
                return refuse(player, Component.translatable("car.reikocars.wrong_fuel", fuelType().displayName(), poured.displayName()));
            }
            if (!level().isClientSide) {
                pourFrom(player, hand);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isFlattened()) {
            return refuse(player, Component.translatable("car.reikocars.flattened"));
        }
        if (isOnLift() || isStored()) {
            return refuse(player, Component.translatable("lift.reikocars.up"));
        }
        if (!canAddPassenger(player)) {
            return InteractionResult.PASS;
        }
        if (isImpounded() && !canBeUsedBy(player)) {
            return refuse(player, impound == null ? Component.translatable("impound.reikocars.held")
                    : Component.translatable("impound.reikocars.held_at", impound.lotOwnerName(), impound.lot().getX(), impound.lot().getY(),
                            impound.lot().getZ()));
        }
        if (!canBeUsedBy(player)) {
            return refuseLocked(player);
        }
        if (garagedAgainst(player)) {
            return refuse(player, Component.translatable("car.reikocars.garaged", ownerName));
        }
        if (!level().isClientSide && getControllingPassenger() != null && !opensAll(player) && !valets.takesRiders()) {
            return refuse(player, Component.translatable("key.reikocars.valet.no_riders"));
        }
        if (!level().isClientSide) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    /** Someone without a key trying a locked car's doors: it's locked, and its alarm goes off. */
    private InteractionResult refuseLocked(Player player) {
        if (!level().isClientSide) {
            CarSignals.triggerAlarm(this, player, com.reiko.cars.security.Incident.Kind.TRIED);
        }
        return refuse(player, Component.translatable("car.reikocars.locked"));
    }

    private InteractionResult refuse(Player player, Component message) {
        if (!level().isClientSide) {
            player.displayClientMessage(message, true);
            playSound(ModSounds.LOCK.get(), 0.5F, 0.6F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Pours a bucket (or any fluid container) of fuel into the tank. */
    private void pourFrom(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        CarTank tank = new CarTank(this);
        FluidActionResult result = FluidUtil.tryEmptyContainer(held, tank, Integer.MAX_VALUE, player, true);
        if (result.isSuccess()) {
            player.setItemInHand(hand, com.reiko.cars.expedition.JerryCanItem.poured(held, player, result.getResult()));
            player.displayClientMessage(Component.translatable("car.reikocars.fuel_level", Math.round(tank.fraction() * 100)), true);
        } else {
            player.displayClientMessage(Component.translatable(tank.room() <= 0 ? "car.reikocars.tank_full" : "car.reikocars.no_room_for_bucket"), true);
        }
    }

    /** Shows them what's kept in it. */
    protected void openBed(ServerPlayer player) {
        if (isShutTo(player)) {
            return;
        }
        Component title = Component.translatable(storageKey());
        int rows = storageRows();
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> chest(id, inventory, bed, rows), title));
    }

    /** A chest's screen for the first {@code rows} rows of {@code hold}. */
    public static ChestMenu chest(int id, net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.Container hold, int rows) {
        return switch (rows) {
            case 1 -> new ChestMenu(MenuType.GENERIC_9x1, id, inventory, hold, 1);
            case 2 -> new ChestMenu(MenuType.GENERIC_9x2, id, inventory, hold, 2);
            case 4 -> new ChestMenu(MenuType.GENERIC_9x4, id, inventory, hold, 4);
            case 5 -> new ChestMenu(MenuType.GENERIC_9x5, id, inventory, hold, 5);
            case 6 -> ChestMenu.sixRows(id, inventory, hold);
            default -> ChestMenu.threeRows(id, inventory, hold);
        };
    }

    /** The truck bed's items, or an empty container for cars without one. */
    public SimpleContainer bed() {
        return bed;
    }

    /** Holds its door open for a moment for whoever's getting on and off, if it has one that opens. */
    public void openForRiders() {
    }

    /** Whether the lamps on it that warn whoever's behind are flashing: a bus's with its doors open, or a wide load's. */
    public boolean warnsNow() {
        return false;
    }

    /** How loud its horn is: at 2, it's heard for 32 blocks. */
    protected float hornVolume() {
        return 2.0F;
    }

    /** What it sounds instead of an ordinary horn, if it has something else. */
    @Nullable
    protected SoundEvent otherHorn() {
        return null;
    }

    /** The horn, sent from the driver's key. */
    public void honk() {
        if (hornCooldown <= 0) {
            if (type == CarType.ICE_CREAM_TRUCK) {
                hornCooldown = WorkVehicles.JINGLE_TICKS; // the horn plays the jingle, right through
                level().playSound(null, getX(), getY(), getZ(), ModSounds.ICE_CREAM_JINGLE.get(), SoundSource.NEUTRAL, 2.0F, 1.0F);
                return;
            }
            hornCooldown = HORN_COOLDOWN;
            SoundEvent other = otherHorn();
            level().playSound(null, getX(), getY(), getZ(), other == null ? ModSounds.HORN.get() : other, SoundSource.NEUTRAL, hornVolume(),
                    other == null ? hornPitch() : 1.0F);
        }
    }

    /**
     * Locks or unlocks the car for its owner or someone with its key. Returns false, and changes nothing, for anyone
     * else.
     */
    @Override
    public boolean toggleLock(ServerPlayer player) {
        boolean real = canManage(player) || CarKeys.holds(player, lockCode());
        if (owner() == null || !(real || valets.opens(player))) {
            return false;
        }
        if (alarmOn()) {
            // The first press stops the alarm and leaves it locked.
            CarSignals.silenceAlarm(this);
            playSound(ModSounds.LOCK.get(), 0.7F, 1.0F);
            flashLights();
            player.displayClientMessage(Component.translatable("car.reikocars.alarm_off"), true);
            return true;
        }
        setStolen(false);
        setLocked(!isLocked());
        valets.unlockedBy(player, real);
        TrailerEntity trailer = trailer();
        if (trailer != null && (trailer.canManage(player) || CarKeys.holds(player, trailer.lockCode()))) {
            trailer.setLocked(isLocked()); // the rig locks as one
        }
        playSound(ModSounds.LOCK.get(), 0.7F, isLocked() ? 1.0F : 1.3F);
        flashLights();
        player.displayClientMessage(Component.translatable(isLocked() ? "car.reikocars.now_locked" : "car.reikocars.now_unlocked"), true);
        return true;
    }

    // ---- passengers ----

    /** Which seat {@code rider}'s in, from 0 for the driver's, or -1 for none (as a trailer hasn't). */
    public int seatOf(Entity rider) {
        return riders().indexOf(rider);
    }

    /** Whether the belt on seat {@code seat} is done up. */
    public boolean isBuckled(int seat) {
        return seat >= 0 && (entityData.get(DATA_BELTS) & 1 << seat) != 0;
    }

    public void setBuckled(int seat, boolean on) {
        int belts = entityData.get(DATA_BELTS);
        entityData.set(DATA_BELTS, on ? belts | 1 << seat : belts & ~(1 << seat));
    }

    /** Everyone in a seat, the driver first. */
    public final List<Entity> riding() {
        return riders();
    }

    /** Whether there's a windshield in front of whoever's driving. */
    public boolean hasWindshield() {
        return hasPart(Part.GLASS) && !type.isMachine();
    }

    /** The passengers in seats: everyone but the trailer, or a car being towed. */
    protected final List<Entity> riders() {
        return getPassengers().stream().filter(passenger -> !isCargo(passenger)).toList();
    }

    /** Whether {@code passenger} rides along without being in a seat: a trailer, or a car being towed. */
    protected boolean isCargo(Entity passenger) {
        return passenger instanceof TrailerEntity || passenger instanceof CarEntity;
    }

    /** The car this tow truck is towing, if any. */
    @Nullable
    public CarEntity towed() {
        return Towing.towed(this);
    }

    /** What it picks up other cars with, or null if it isn't a tow truck. */
    @Nullable
    public Towing.Rig towRig() {
        return type == CarType.FLATBED ? Towing.FLATBED : type == CarType.WRECKER ? Towing.WRECKER : null;
    }

    /** Whether what it tows with is any good for {@code car}, as big and heavy as that is. */
    public boolean picksUp(CarEntity car) {
        return car.carType().towableBy(type);
    }

    /** Whether a car goes up onto its deck slowly enough to see it go; and how much of the way there the one on it is, from 0 to 1. */
    public boolean winchesUp() {
        return false;
    }

    public double winchedUp() {
        return 1.0;
    }

    /** Nose-up tilt while hanging off a wrecker's wheel-lift, in degrees. */
    public float towPitch(float partialTick) {
        return Mth.lerp(partialTick, towPitchO, towPitch);
    }

    public void setTowPitch(float pitch) {
        towPitch = pitch;
    }

    /** The trailer this tractor is pulling, if any. */
    @Nullable
    public TrailerEntity trailer() {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof TrailerEntity trailer) {
                return trailer;
            }
        }
        return null;
    }

    /** Where a trailer's kingpin sits: the top of the fifth wheel, behind the cab. */
    public Vec3 fifthWheel() {
        return position().add(type.fifthWheelOffset().yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    /** Where a trailer hitches: a semi's fifth wheel, or a pickup's tow ball. */
    public Vec3 hitchPoint() {
        return position().add(hitchOffset().yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    /** Where one of {@code trailer}'s sort does. */
    public Vec3 hitchPoint(com.reiko.cars.trailer.TrailerType trailer) {
        return position().add(hitchOffset(trailer).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    /** How much harder its engine works for what it's pulling. */
    private double haulage() {
        TrailerEntity trailer = trailer();
        return trailer != null ? 1.0 + 0.4 * trailer.pull() : towed() != null ? 1.3 : 1.0;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (isOnLift() || isStored()) {
            return false;
        }
        if (passenger instanceof TrailerEntity trailer) {
            return canTow(trailer.trailerType()) && trailer() == null && towed() == null;
        }
        if (passenger instanceof CarEntity car) {
            if (type.isCrane()) {
                return machine != null && !machine.carrying();
            }
            return towRig() != null && towed() == null && trailer() == null && picksUp(car);
        }
        return riders().size() < seatCount() && !isFlattened();
    }

    /** The driver: whoever's in the first seat. */
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        // The first rider (not a trailer or a car it's carrying), if it's a player. Asked many times a tick, so no list.
        for (Entity passenger : getPassengers()) {
            if (!isCargo(passenger)) {
                return passenger instanceof Player player ? player : null;
            }
        }
        return null;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        boolean hadDriver = getControllingPassenger() != null;
        boolean idling = isRunningAlone();
        super.addPassenger(passenger);
        if (!level().isClientSide && !hadDriver && getControllingPassenger() instanceof Player driver) {
            if (!updateKey(false)) {
                playSound(ModSounds.LOCK.get(), 0.4F, 0.6F); // no key: nothing happens
                tellDriver(unlicensed() ? Component.translatable("license.reikocars.cant_drive") : driver.getUUID().equals(turning) && tickCount < turnsAt ? Component.translatable("key.reikocars.sticks")
                        : noKeyMessage(driver));
            } else if (!canRun()) {
                playSound(ModSounds.LOCK.get(), 0.4F, 0.8F);
                tellDriver(cantRunMessage());
            } else if (hasFuel()) {
                if (isBrokenDown()) {
                    playSound(ModSounds.BREAKDOWN.get(), 0.6F, 1.2F); // turns over, won't start
                    tellDriver(brokenDownMessage());
                } else if (!idling) {
                    playSound(startSound(), 1.0F, 1.0F);
                }
            }
            if (isStolen() && opens(driver)) {
                setStolen(false); // it's back where it belongs
            }
        }
        if (level().isClientSide && passenger instanceof Player player && player.isLocalPlayer()) {
            // Getting in, you face the windscreen (your client owns your view, so it's set here).
            player.setYRot(getYRot());
            player.yRotO = getYRot();
            player.setYHeadRot(getYRot());
            player.setXRot(Math.max(player.getXRot(), 5.0F));
        }
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        int seat = Math.max(0, riders().indexOf(entity));
        return groundLean.seat(seatOffset(seat)).yRot(-seatYaw() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (passenger instanceof TrailerEntity trailer) {
            trailer.followTractor(this);
            return;
        }
        if (passenger instanceof CarEntity car) {
            if (machine != null) {
                Vec3 at = machine.hangs(car); // on the crane's hook
                callback.accept(car, at.x, at.y, at.z);
            } else {
                Towing.position(this, car, callback);
            }
            return;
        }
        super.positionRider(passenger, callback);
        if (level().isClientSide) {
            passenger.setYRot(passenger.getYRot() + deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + deltaRotation);
            if (passenger instanceof Player player && player.isLocalPlayer()) {
                passenger.setYRot(passenger.getYRot() + viewTurn);
                viewTurn = 0.0F;
            }
        }
        clampRotation(passenger);
    }

    /** Passengers face roughly forward, but can look over their shoulder. */
    protected void clampRotation(Entity passenger) {
        if (type.cabTurns()) {
            passenger.setYBodyRot(seatYaw()); // the cab turns to face where its driver looks, so they can look anywhere
            passenger.setYHeadRot(passenger.getYRot());
            return;
        }
        float ahead = getYRot() + seatTurn(passenger);
        passenger.setYBodyRot(ahead);
        float relative = Mth.wrapDegrees(passenger.getYRot() - ahead);
        float clamped = Mth.clamp(relative, -120.0F, 120.0F);
        passenger.yRotO += clamped - relative;
        passenger.setYRot(passenger.getYRot() + clamped - relative);
        passenger.setYHeadRot(passenger.getYRot());
    }

    /** How far round from the way the car's facing {@code passenger}'s seat is, in degrees. */
    protected float seatTurn(Entity passenger) {
        return 0.0F;
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        clampRotation(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // Out of the door on the passenger's own side, then the other side, then anywhere around the car.
        int seat = riders().indexOf(passenger);
        double side = seat >= 0 && seatOffset(seat).x < 0 ? -1.0 : 1.0;
        double reach = across() / 2.0 + passenger.getBbWidth() / 2.0 + 0.2;
        for (double sideSign : new double[] {side, -side}) {
            Vec3 offset = new Vec3(sideSign * reach, 0.0, 0.0).yRot(-getYRot() * Mth.DEG_TO_RAD);
            // The ground beside the car: level with its wheels, or a step up or down (a curb). (Not from its roof down:
            // a truck's roof is more than three blocks up, and nothing up there would be found to stand on.)
            BlockPos pos = BlockPos.containing(getX() + offset.x, getY() + 0.01, getZ() + offset.z);
            for (BlockPos candidate : new BlockPos[] {pos, pos.above(), pos.below()}) {
                double floor = level().getBlockFloorHeight(candidate);
                if (!DismountHelper.isBlockFloorValid(floor)) {
                    continue;
                }
                Vec3 spot = new Vec3(getX() + offset.x, candidate.getY() + floor, getZ() + offset.z);
                for (Pose pose : passenger.getDismountPoses()) {
                    if (DismountHelper.canDismountTo(level(), spot, passenger, pose)) {
                        passenger.setPose(pose);
                        return spot;
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    // ---- input (set by the driver's client) ----

    public void setInput(boolean forward, boolean back, boolean left, boolean right, boolean brake) {
        this.inputForward = forward;
        this.inputBack = back;
        this.inputLeft = left;
        this.inputRight = right;
        this.inputBrake = brake;
    }

    // ---- ticking ----

    @Override
    public void tick() {
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0.0F) {
            setDamage(getDamage() - 1.0F);
        }
        float yawBefore = getYRot();
        if (flashTicks > 0) {
            flashTicks--;
        }
        if (litTicks > 0) {
            litTicks--;
        }
        drumSpinO = drumSpin;
        if (type == CarType.CEMENT_MIXER && isEngineRunning()) {
            drumSpin += 0.12F; // the drum turns slowly whenever the engine runs
        }
        towPitchO = towPitch;
        if (!(getVehicle() instanceof CarEntity)) {
            towPitch = 0.0F;
        }
        super.tick();
        tickLerp();
        boolean parked = false;
        if (!isPassenger() && !isOnLift() && !isStored() && isControlledByLocalInstance()) {
            blown.tick();
        }
        if (!level().isClientSide && liftedBy() != null && (isPassenger() || !com.reiko.cars.lift.CarLiftBlockEntity.holds(level(), liftedBy(), this))) {
            setLift(null);
        }
        if (!level().isClientSide && cranedBy() != null && !isHooked()) {
            setCranedBy(null);
        }
        if (!level().isClientSide && storedOn() != null && (isPassenger() || !com.reiko.cars.lift.StorageLiftBlockEntity.holds(level(), storedOn(), this))) {
            setStored(null);
        }
        if (!level().isClientSide && pluggedIn() != null && !com.reiko.cars.electric.HomeCharger.holds(level(), pluggedIn(), this)) {
            setPluggedIn(null);
        }
        if (isPassenger()) {
            stopDead(); // carried on a car hauler or a tow truck: that moves it
        } else if ((isOnLift() || isStored()) && isControlledByLocalInstance()) {
            parked = true;
            stopDead(); // the lift says where it is
        } else if (isControlledByLocalInstance() && restingNow()) {
            // Parked and still: nothing to work out, nor to collide with. Once a second it checks again, in case the
            // ground's gone from under it. (A server full of parked cars spent most of its time here otherwise.)
            parked = true;
            setDeltaMovement(Vec3.ZERO);
        } else if (isControlledByLocalInstance()) {
            if (getControllingPassenger() == null) {
                setInput(false, false, false, false, false);
            }
            go();
            Vec3 shift = pivotShift.add(tugged()).add(blown.shift());
            setYRot(getYRot() + blown.turn());
            Vec3 before = position();
            Vec3 intended = getDeltaMovement().add(shift);
            boolean endsWereClear = !endsBlocked();
            TrailerEntity towing = trailer();
            boolean trailerWasClear = towing == null || !towing.blockedAt(new TrailerEntity.Pose(towing.position(), towing.getYRot()));
            // The pivot shift, a winch's pull and the wind move the car but aren't speed: they mustn't carry over into next tick's velocity.
            move(MoverType.SELF, getDeltaMovement().add(shift));
            if (endsWereClear && endsBlocked() || trailerWasClear && towing != null
                    && towing.blockedAt(towing.poseBehind(hitchPoint(towing.trailerType()), getYRot()))) {
                // A long vehicle's nose or tail ran into a wall, or its trailer did: stop it there, as its hitbox alone
                // wouldn't.
                noteImpact(Math.abs(speed), speed >= 0.0 ? 0.0F : Mth.PI);
                setPos(before.x, getY(), before.z);
                setYRot(yawBefore);
                slide.grip();
                speed = 0.0;
                setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            }
            afterMove(before, intended);
        } else {
            slide.grip();
            burning = false;
            footing.elsewhere();
            setDeltaMovement(Vec3.ZERO);
        }
        deltaRotation = Mth.wrapDegrees(getYRot() - yawBefore);
        if (level().isClientSide) {
            clientTick();
        } else {
            serverTick();
        }
        if (machine != null && !isRemoved()) {
            machine.tick();
        }
        if (!parked) {
            checkInsideBlocks();
        }
    }

    /** How a winch is moving it this tick, on whichever side works out where it goes; null if none is. */
    @Nullable
    private Vec3 tuggedBy;
    private float tugTurn;

    /** A winch moves it by {@code way}, and turns it {@code turn} degrees, as it next moves: told every tick, for as long as it pulls. */
    public void tug(Vec3 way, float turn) {
        tuggedBy = way;
        tugTurn = turn;
    }

    /** What it's moved by that way, once. One that's pulled up something steep hangs on the rope: it doesn't fall meanwhile. */
    private Vec3 tugged() {
        Vec3 way = tuggedBy;
        if (way == null) {
            return Vec3.ZERO;
        }
        tuggedBy = null;
        footing.pulled(way.length());
        setYRot(getYRot() + tugTurn);
        if (way.y > 0.0) {
            setDeltaMovement(getDeltaMovement().multiply(1.0, 0.0, 1.0));
        }
        return way;
    }

    /** How much of its top speed what it's working with leaves it: less with a plow down. */
    protected double workPace() {
        return trailer() != null && trailer().trailerType().isImplement() ? com.reiko.cars.farm.FarmGear.pace(this, topSpeed()) : 1.0;
    }

    /** The turn it makes by itself with its driver's hands off the wheel, in degrees to the left; or NaN if it's theirs to steer. */
    protected float steersItself(double speed) {
        return Float.NaN;
    }

    /** Whether it's driving itself, whoever's in it or not: see the assist package. */
    public boolean drivesItself() {
        return false;
    }

    /** How far round its front wheels are for whatever's steering it besides its driver, -1 (right) to 1. */
    protected float helmed() {
        return 0.0F;
    }

    /** Whether something other than its driver has hold of the wheel. */
    protected boolean hasWheel() {
        return false;
    }

    /** What speed it ends the tick at, going {@code after} by the pedals and {@code before} until now: for what holds it to one. */
    protected double governed(double before, double after) {
        return after;
    }

    /** What its brakes would take off its speed this tick, all told; how fast it could go; and how far it could turn, in degrees. As it was last worked out. */
    private double brakesNow = 0.04;
    private double topNow = 1.0;
    protected float turnNow;

    public double brakePull() {
        return brakesNow;
    }

    public double flatOut() {
        return topNow;
    }

    /** How fast it's going along its own length, in blocks a tick: known where it's driven from. */
    public double speedNow() {
        return speed;
    }

    /** How much light its headlights give, against ordinary ones: 0 if none of what's in them lights the road. */
    protected float headlightPower() {
        return 1.0F;
    }

    /** The spots its work lights light, while they're on; there's room for three. */
    public java.util.List<Vec3> workLights() {
        return java.util.List.of();
    }

    /** How far ahead the lamps on its roof reach, in blocks, if there are any and they're lit; or 0. */
    protected double longBeam() {
        return 0.0;
    }

    /** Whether there's a light flashing on its roof. */
    protected boolean flashesAmber() {
        return false;
    }

    /** Ticks it's been sat still, with nobody at the wheel, on the server. */
    private int restTicks;

    /**
     * Whether it's parked: nobody at the wheel, not moving, on the ground, out of the water; and not the tick, once a
     * second, when it's worked out as usual all the same. Server side.
     */
    private boolean restingNow() {
        boolean still = !level().isClientSide && getControllingPassenger() == null && !drivesItself() && Math.abs(speed) < 1.0E-4 && onGround() && !isInWater()
                && !isInLava() && tuggedBy == null && !blown.isMoving() && getDeltaMovement().horizontalDistanceSqr() < 1.0E-8 && pivotShift.lengthSqr() < 1.0E-8;
        restTicks = still ? restTicks + 1 : 0;
        return still && restTicks % 20 != 0;
    }

    private void tickLerp() {
        if (isControlledByLocalInstance()) {
            lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
        }
        if (lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYRot, lerpXRot);
            lerpSteps--;
        }
    }

    /** Works out where it's going this tick: by driving, unless there's something else it can do. */
    protected void go() {
        footing.before(pushing());
        drive();
        if (!slide.isLoose()) {
            Vec3 way = getDeltaMovement();
            double up = footing.climb(way.y);
            if (up != way.y) {
                setDeltaMovement(way.x, up, way.z);
            }
        }
    }

    /** Whether it steers by turning its two sides at different speeds, on tracks: on the spot, if need be. */
    protected boolean steersByTracks() {
        return type.isTracked();
    }

    /** How fast it drives through water that's over its wheels, in blocks a tick. */
    protected double wades() {
        return 0.1;
    }

    /** How fast it gets along on its starter motor when its engine won't run for being full of water, in blocks a tick; 0 if that's not what's wrong. */
    protected double creeps() {
        return 0.0;
    }

    /** How quickly it slows down again, going faster than its engine takes it. */
    protected double overspeedDrag() {
        return 0.03;
    }

    /** Works out this tick's speed, heading and velocity from the driver's keys and the ground under the car. */
    private void drive() {
        double speedScale = CarsConfig.get(CarsConfig.SPEED);
        BlockState ground = level().getBlockState(getBlockPosBelowThatAffectsMyMovement());
        float friction = ground.getFriction(level(), getBlockPosBelowThatAffectsMyMovement(), this);
        com.reiko.cars.tuning.Upgrades tuned = upgrades();
        double grip = 0.0;
        if (onGround()) {
            friction = com.reiko.cars.weather.RoadWeather.film(this, friction);
            // The block's grip, less for the weather (see RoadWeather).
            double surface = Mth.clamp((1.0 - friction) / 0.4, 0.1, 1.0);
            com.reiko.cars.weather.RoadWeather.Condition road = com.reiko.cars.weather.RoadWeather.at(this);
            boolean icy = road == com.reiko.cars.weather.RoadWeather.Condition.ICE || friction > 0.7F;
            grip = icy ? com.reiko.cars.weather.RoadWeather.iceGrip(surface, tireKind()) : surface * com.reiko.cars.weather.RoadWeather.gripFactor(road, tireKind());
            grip = com.reiko.cars.climate.Chains.grip(com.reiko.cars.climate.Chains.share(this), icy ? com.reiko.cars.weather.RoadWeather.Condition.ICE : road, grip);
        }
        CarCondition wear = condition();
        double tires = wear.grip() * tireGrip() * climate.tires() * com.reiko.cars.wheels.Wobble.grip(this);
        double top = topSpeed() * tuned.topSpeed() * speedScale * surfaceFactor() * wear.power() * wear.drag();
        if (isInWater()) {
            top = Math.min(top, wades());
        }
        if (paving()) {
            top = Math.min(top, CarsConfig.get(CarsConfig.PAVING_SPEED) / 20.0); // laying road: a walking pace
        }
        if (machine != null) {
            top = machine.limit(top);
        }
        top *= workPace() * footing.pace();
        com.reiko.cars.axles.SteerMode mode = steerMode();
        if (mode == com.reiko.cars.axles.SteerMode.CRAB) {
            top = Math.min(top, com.reiko.cars.axles.SteerMode.CRABS * speedScale);
        }
        double accel = acceleration() * tuned.acceleration() * speedScale * wear.power() * tires * footing.pull() * valets.power();
        double brakes = braking() * tuned.braking() * wear.braking() * tires * footing.grip();
        if (machine == null && towed() != null) {
            top *= Towing.LOADED_SPEED; // a car on the back: slower, and slower to get going
            accel *= Towing.LOADED_ACCELERATION;
        }
        TrailerEntity towed = trailer();
        if (towed != null) {
            double pull = towed.pull();
            top *= Math.pow(towedSpeed(), pull); // pulling a trailer: slower, and slower to get going
            accel *= Math.pow(towedAcceleration(), pull);
            // A trailer's worn brakes and bald tires don't help stop the rig; a battered one drags.
            brakes *= towed.braking();
            top *= 0.5 + 0.5 * towed.condition().drag();
        }
        brakes *= bites(inputBack && speed > 0.001 && onGround(), grip);
        boolean anchored = machine != null && machine.anchored() || isHeld();
        boolean engine = (getControllingPassenger() != null && keyedIn() || drivesItself()) && hasFuel() && canRun() && !isBrokenDown() && !ladderDeployed() && !anchored;
        double creeps = !engine && getControllingPassenger() != null && keyedIn() && !ladderDeployed() && !anchored ? creeps() : 0.0;
        if (creeps > 0.0) { // (a gear's all it takes, and no gas)
            engine = true;
            top = Math.min(top, creeps);
        }
        if (anchored) {
            // A crane on its outriggers stays where it is.
            speed = approach(speed, 0, 0.05);
            if ((inputForward || inputBack) && level().isClientSide && tickCount % 40 == 0 && getControllingPassenger() instanceof Player driver) {
                driver.displayClientMessage(isHeld() ? heldBy() : Component.translatable("machine.reikocars.crane.anchored"), true);
            }
        }
        if (ladderDeployed()) {
            // The ladder's out and the truck's on its jacks: it doesn't go anywhere until the ladder's down.
            speed = approach(speed, 0, 0.05);
            if ((inputForward || inputBack) && level().isClientSide && tickCount % 40 == 0 && getControllingPassenger() instanceof Player driver) {
                driver.displayClientMessage(Component.translatable("fire.reikocars.ladder_blocks_driving"), true);
            }
        }
        if (goesSideways(accel, brakes, Math.min(top, valets.pace()), grip, tires, engine)) {
            return;
        }
        standing = mode.isOnTheSpot() ? standing + 1 : 0;
        if (mode.isOnTheSpot()) {
            goesOnTheSpot(mode, engine && !anchored, grip, speedScale);
            return;
        }
        sidling = 0.0;
        double before = speed;
        brakesNow = brakes * grip;
        topNow = top;
        boolean byHand = shiftsByHand() && creeps <= 0.0;
        boolean braking = onGround() && (byHand ? inputBack || inputBrake : (inputForward && speed < 0) || (inputBack && speed > 0.001) || inputBrake);

        if (byHand) {
            speed = driveByHand(speed, inputForward, inputBack, inputBrake, accel, brakes, top, grip, engine);
        } else if (onGround()) {
            if (inputForward && engine) {
                speed = speed < 0 ? approach(speed, 0, brakes * grip) : speed + accel * grip * (1.0 - 0.5 * speed / top);
            } else if (inputBack) {
                if (speed > 0.001) {
                    speed = approach(speed, 0, brakes * grip);
                } else if (engine) {
                    speed = Math.max(-reverseSpeed() * speedScale, speed - accel * 0.8 * grip);
                }
            } else {
                speed = approach(speed * 0.992, 0, 0.003 * Math.max(grip, 0.3));
            }
            if (inputBrake) {
                speed = approach(speed, 0, brakes * 1.5 * grip);
            }
            if (Math.abs(speed) > top) {
                speed = approach(speed, Math.copySign(top, speed), overspeedDrag());
            }
        } else {
            speed *= 0.995;
        }
        if (engine && onGround() && !inputForward && !inputBack && !inputBrake && Math.abs(speed) > 0.0) {
            // An electric motor with nothing asked of it's a generator.
            double rolling = Math.abs(speed);
            speed = approach(speed, 0, coasts() * grip);
            if (level().isClientSide) {
                coastWork += rolling - Math.abs(speed);
            }
        }
        speed = valets.governed(before, governed(before, speed));
        if (onGround()) {
            speed = footing.work(before, speed, grip);
        }
        if (machine != null && speed > 0.0 && machine.blocked()) {
            speed = 0.0; // up against ground it hasn't cleared yet
        }
        if (braking) {
            brakesWorked(Math.abs(before), Math.abs(speed), inputBrake);
        }
        if (braking && level().isClientSide) {
            noteBraking(Math.abs(before) - Math.abs(speed), wear);
        }

        com.reiko.cars.setup.Handling setup = handling();
        float steerTarget = (inputLeft ? 1.0F : 0.0F) - (inputRight ? 1.0F : 0.0F);
        steering += (steerTarget - steering) * setup.follows();
        double pace = Math.abs(speed);
        double turnFactor = Mth.clamp(pace / 0.15, 0.0, 1.0) * (1.0 - 0.35 * Math.min(1.0, pace / Math.max(0.05, topSpeed())));
        float turn = (float) (steering * steersLocked() * turnRate() * setup.turns(pace, topSpeed()) * tuned.turning() * footing.turn() * turnFactor * Math.signum(speed) * (onGround() ? 1.0 : 0.2)
                * (0.75 + 0.25 * tires)); // bald tires don't bite into the turn
        if (mode == com.reiko.cars.axles.SteerMode.CIRCLE) {
            turn *= (float) circles(pace);
        } else if (mode == com.reiko.cars.axles.SteerMode.CRAB) {
            turn = 0.0F; // (it goes off to the side of where it's pointed, and doesn't turn at all)
        }
        crabbing += ((mode == com.reiko.cars.axles.SteerMode.CRAB ? steering * (float) allTurn() * Mth.DEG_TO_RAD : 0.0F) - crabbing) * 0.3F;
        crabbing = mode != com.reiko.cars.axles.SteerMode.CRAB && Math.abs(crabbing) < 0.002F ? 0.0F : crabbing;
        if (steersByTracks()) {
            // On tracks it turns on the spot, one forward and one back.
            turn = engine && onGround() ? (float) (steering * turnRate() * tuned.turning() * (speed < -0.01 ? -1.0 : 1.0)) : 0.0F;
        }
        // A car bent on one side pulls that way, and the driver has to hold it straight.
        turn += (float) (wear.damage().pull() * turnFactor * Math.signum(speed) * (onGround() ? 1.0 : 0.0));
        // So does one whose wheels don't agree about which way's ahead; and with nothing to keep them straight, it wanders.
        turn += (float) ((setup.pull * Math.signum(speed) + setup.wanders(tickCount, pace)) * turnFactor * (onGround() ? 1.0 : 0.0));
        if (paving() && steerTarget == 0.0F && Math.abs(steering) < 0.05F) {
            // Laying road, left to itself the paver straightens up along the nearest 45 degrees, so the road runs straight.
            float yaw = getYRot();
            float snapped = Math.round(yaw / 45.0F) * 45.0F;
            float off = Mth.wrapDegrees(snapped - yaw);
            if (Math.abs(off) < 12.0F && Math.abs(speed) > 0.005) {
                turn = Math.abs(off) <= 0.6F ? -off : -Mth.clamp(off * 0.25F, -1.5F, 1.5F);
            }
        }
        turnNow = (float) (steersLocked() * turnRate() * setup.turns(pace, topSpeed()) * tuned.turning() * footing.turn() * turnFactor * (onGround() ? 1.0 : 0.2) * (0.75 + 0.25 * tires));
        float held = hasWheel() || steerTarget == 0.0F && Math.abs(steering) < 0.08F ? steersItself(speed) : Float.NaN;
        if (!Float.isNaN(held)) {
            turn = held;
        }
        Vec3 pivotBefore = forward().scale(-pivotBack());
        setYRot(getYRot() - turn);
        pivotShift = pivotBack() != 0.0 ? pivotBefore.subtract(forward().scale(-pivotBack())) : Vec3.ZERO;

        Vec3 forward = heading();
        Vec3 current = getDeltaMovement();
        double vy = isNoGravity() ? 0.0 : (current.y - 0.08) * 0.98;
        if (isInWater()) {
            vy *= 0.6;
        }
        // On ice the car keeps sliding the way it was going, instead of following its wheels.
        double vx = Mth.lerp(onGround() ? grip : 0.02, current.x, forward.x * speed);
        double vz = Mth.lerp(onGround() ? grip : 0.02, current.z, forward.z * speed);
        setDeltaMovement(vx, vy, vz);
    }

    // ---- with every wheel turning: see the axles package ----

    /** How far off to the side of where it's pointed its wheels all take it, in radians: positive to its left. */
    private float crabbing;
    /** How fast it's going sideways, in blocks a tick, or round where it stands, in degrees: to its left. And how long its wheels have been turned for that, in ticks. */
    private double sidling;
    private int standing;
    /** Ticks its wheels take to swing round to where they go nowhere. */
    private static final int SWINGS = 12;

    /** What all of its wheels do when it's steered. */
    public com.reiko.cars.axles.SteerMode steerMode() {
        return com.reiko.cars.axles.SteerMode.ROAD;
    }

    /** How far all of its wheels turn together, in degrees, on one that can. */
    protected double allTurn() {
        return 0.0;
    }

    /** How much sooner it comes round at {@code pace} with its back wheels turned against its front ones. */
    protected double circles(double pace) {
        return 1.0;
    }

    /** Which way its wheels take it: where it's pointed, but for one that's crabbing. */
    private Vec3 heading() {
        return crabbing == 0.0F ? forward() : forward().scale(Mth.cos(crabbing)).add(left().scale(Mth.sin(crabbing)));
    }

    /** A tick of it going straight out sideways, or round where it stands, by its steering alone. */
    private void goesOnTheSpot(com.reiko.cars.axles.SteerMode mode, boolean engine, double grip, double speedScale) {
        boolean spins = mode == com.reiko.cars.axles.SteerMode.SPIN;
        float way = (inputLeft ? 1.0F : 0.0F) - (inputRight ? 1.0F : 0.0F);
        boolean goes = engine && way != 0.0F && !inputBrake && onGround() && standing > SWINGS;
        double most = spins ? com.reiko.cars.axles.SteerMode.SPINS : com.reiko.cars.axles.SteerMode.SIDLES * speedScale;
        sidling = approach(sidling, goes ? way * most : 0.0, most * (goes ? 0.09 : 0.16) * Math.max(0.2, grip));
        steering += -steering * 0.4F;
        speed = approach(speed, 0.0, 0.04);
        crabbing = 0.0F;
        pivotShift = Vec3.ZERO;
        if (spins) {
            setYRot((float) (getYRot() - sidling));
        }
        Vec3 along = forward().scale(speed).add(spins ? Vec3.ZERO : left().scale(sidling));
        Vec3 current = getDeltaMovement();
        double holds = onGround() ? grip : 0.02;
        setDeltaMovement(Mth.lerp(holds, current.x, along.x), isNoGravity() ? 0.0 : (current.y - 0.08) * 0.98, Mth.lerp(holds, current.z, along.z));
    }

    /** How much speed sideways the tires of a slide take off in a tick, on a dry road; and that share of it off the road. */
    private static final double HOLD = 0.036;
    private static final double LOOSE_GROUND = 0.72;
    /** Going slower than this with the gas and the handbrake both down, its wheels spin where it stands. */
    private static final double STANDING = 0.12;
    /** Too heavy (in kilograms) to spin its wheels. */
    private static final double HEAVY = 4500.0;

    /** Whether it's tires that it has on the ground, to slide and smoke: not tracks, and it isn't in the water. */
    public boolean isOnTires() {
        return !type.isTracked() && !isInWater();
    }

    /** Whether its tires can let go at all: not pulling or carrying anything, nor as a machine. */
    public boolean canSlide() {
        return isOnTires() && steerMode() == com.reiko.cars.axles.SteerMode.ROAD && machine == null && !type.isPaver() && trailer() == null && towed() == null && !isHeld() && !ladderDeployed()
                && !footing.isDeep() && !footing.isLow() && CarsConfig.get(CarsConfig.DRIFTING);
    }

    /** Whatever its tires were doing, they aren't now. */
    protected void endSlide() {
        slide.grip();
        burning = false;
    }

    /**
     * A tick of it going sideways, or spinning its wheels on the handbrake, instead of driving as usual: true if it is. The handbrake
     * lets the back wheels go in a turn, and the {@link Slide} has it until they take hold again.
     */
    private boolean goesSideways(double accel, double brakes, double top, double grip, double tires, boolean engine) {
        boolean can = canSlide();
        if (!can) {
            slide.grip();
        }
        Vec3 current = getDeltaMovement();
        double pace = current.horizontalDistance();
        boolean gas = inputForward && engine;
        burning = can && onGround() && !slide.isLoose() && gas && inputBrake && pace < STANDING && mass() < HEAVY && spinsStanding();
        if (burning) {
            burnRubber(current);
            return true;
        }
        burnTurn = 0.0;
        if (!can || !onGround()) {
            return false; // (off the ground, it goes on as it was)
        }
        com.reiko.cars.setup.Handling setup = handling();
        double rate = turnRate() * upgrades().turning() * (0.75 + 0.25 * tires) * Mth.clamp(pace / 0.15, 0.0, 1.0)
                * (1.0 - 0.35 * Math.min(1.0, pace / Math.max(0.05, topSpeed())));
        if (!slide.isLoose()) {
            if (speed < Slide.SLOWEST || Math.abs(steering) < 0.3F || !inputBrake && !kicksLoose() && !setup.stepsOut(steering, pace, topSpeed(), gas)) {
                return false;
            }
            slide.breakLoose(steering * rate * Slide.YANK * 0.8);
        }
        float wheel = (inputLeft ? 1.0F : 0.0F) - (inputRight ? 1.0F : 0.0F);
        steering += ((wheel == 0.0F ? (float) setup.catches(slide.angle()) : wheel) - steering) * setup.follows();
        double pulls = !gas ? 0.0 : shiftsByHand() ? Math.max(0.0, driveByHand(speed, true, false, false, accel, brakes, top, grip, engine) - speed) : accel * grip;
        if (!gas && shiftsByHand()) {
            driveByHand(speed, false, false, false, accel, brakes, top, grip, engine); // (its revs still come and go)
        }
        double hold = HOLD * (0.25 + 0.75 * Math.min(1.0, grip)) * Math.sqrt(tires) * (isOffRoad() ? LOOSE_GROUND : 1.0);
        double drag = (gas ? 0.0 : 0.004) + (inputBack ? brakes * 0.7 * grip : 0.0) + (inputBrake ? brakes * 0.25 * grip : 0.0) + Math.max(0.0, Math.min(0.03, pace - top));
        slide.tick(getYRot(), current.x, current.z, slideDrive(), new Slide.Forces(steering, rate, hold, Slide.pull(pulls, pace / top), drag, gas, inputBrake, setup.lock));
        setYRot(slide.yaw());
        pivotShift = Vec3.ZERO;
        Vec3 way = new Vec3(slide.vx(), isNoGravity() ? 0.0 : (current.y - 0.08) * 0.98, slide.vz());
        speed = way.dot(forward());
        setDeltaMovement(way);
        if (level().isClientSide) {
            skidWork += SCRUB * Math.abs(way.dot(left()));
        }
        return true;
    }

    /** How hard sliding, and spinning its wheels, are on its tires: speed they'd wear as much skidding off, for each tick and block of it. */
    private static final double SCRUB = 0.05;
    private static final double BURN = 0.05;

    /** Whether it's got what it takes to spin its wheels standing still: any gear will do, if its driver's shifting it. */
    protected boolean spinsStanding() {
        return true;
    }

    /** A tick of its wheels spinning where it stands: with the back ones turning, it swings round its front end. */
    private void burnRubber(Vec3 current) {
        steering += ((inputLeft ? 1.0F : 0.0F) - (inputRight ? 1.0F : 0.0F) - steering) * 0.3F;
        if (shiftsByHand()) {
            driveByHand(0.0, true, false, true, 0.0, 1.0, topSpeed(), 1.0, true);
        }
        double most = slideDrive() == Slide.Drive.FRONT ? 0.0 : Math.min(5.0, turnRate()) * (slideDrive() == Slide.Drive.ALL ? 1.1 : 1.6);
        burnTurn += (steering * most - burnTurn) * 0.12;
        Vec3 front = forward().scale(rearWheel());
        setYRot((float) (getYRot() - burnTurn));
        pivotShift = front.subtract(forward().scale(rearWheel()));
        speed = 0.0;
        setDeltaMovement(current.x * 0.6, isNoGravity() ? 0.0 : (current.y - 0.08) * 0.98, current.z * 0.6);
        if (level().isClientSide) {
            skidWork += BURN;
        }
    }

    /** What its tires are doing ({@link #TIRES_LOCKED}, {@link #TIRES_SPINNING}): as its driver's client has it there, and as it's told everybody else. */
    public int tires() {
        if (!level().isClientSide || !(isControlledByLocalInstance() && getControllingPassenger() instanceof Player)) {
            return entityData.get(DATA_TIRES);
        }
        boolean gas = inputForward && isEngineRunning();
        return ((inputBrake || locksRear()) && !burning && onGround() && groundSpeed() > STANDING ? TIRES_LOCKED : 0) | (locksFront() && onGround() ? TIRES_FRONT : 0)
                | (burning || footing.isSpinning() || (slide.isLoose() || spinsUp()) && gas && !inputBrake && onGround() ? TIRES_SPINNING : 0);
    }

    /** Whether its engine is, at the moment, more than its tires can put down. */
    protected boolean spinsUp() {
        return false;
    }

    /** From the driver's client: see {@link #tires()}. */
    public void setTires(int tires) {
        entityData.set(DATA_TIRES, (byte) (tires & (TIRES_LOCKED | TIRES_SPINNING | TIRES_FRONT)));
    }

    /** What its springs, and the way its wheels are lined up, do to the way it drives. */
    public com.reiko.cars.setup.Handling handling() {
        return isRestomod() ? restomod().stats().handling : com.reiko.cars.setup.Handling.PLAIN;
    }

    /** Whether it's standing still with its wheels spinning. */
    public boolean isBurningRubber() {
        return burning || (tires() & TIRES_SPINNING) != 0 && groundSpeed() < STANDING * 1.6;
    }

    /** How fast it's going sideways, in blocks a tick: positive to its left. As seen on this client. */
    public double sideSpeed() {
        return sideSpeed;
    }

    /** How fast it's going over the ground, whichever way it's pointed, in blocks a tick. As seen on this client. */
    public double groundSpeed() {
        return Math.abs(sideSpeed) < 0.03 ? Math.abs(measuredSpeed) : Math.hypot(measuredSpeed, sideSpeed);
    }

    /** How far its nose is round from the way it's going, in degrees: positive to the left of it. As seen on this client; 0 at a crawl, and afloat. */
    public double slipAngle() {
        return groundSpeed() < 0.1 || !isOnTires() ? 0.0 : Mth.wrapDegrees(Mth.atan2(-sideSpeed, measuredSpeed) * Mth.RAD_TO_DEG);
    }

    /** Turns the view of this client's player, who's in it, by {@code degrees} as they next ride along. */
    public void turnView(float degrees) {
        viewTurn = degrees;
    }

    /** The drift its driver's on, packed: see {@link DriftScore#pack}. */
    public long drift() {
        return entityData.get(DATA_DRIFT);
    }

    public void setDrift(long packed) {
        entityData.set(DATA_DRIFT, packed);
    }

    /** Its score so far, on the server. */
    private final DriftScore driftScore = new DriftScore();

    public DriftScore driftScore() {
        return driftScore;
    }

    /** Which way it was pointed last tick, and how far it's gone round standing on the handbrake, for {@link com.reiko.cars.drift.Drifting}. */
    public float yawBefore;
    public double turnedStanding;

    /** How well its brakes bite this tick, against how they do at their best: {@code pedal} if they're being asked to, on ground with {@code grip}. */
    protected double bites(boolean pedal, double grip) {
        return 1.0;
    }

    /** They've slowed it from {@code before} to {@code after}, in blocks a tick; {@code hand} if it was the handbrake. On whichever side works out where it goes. */
    protected void brakesWorked(double before, double after, boolean hand) {
    }

    /** How much of its steering it has, for its front wheels being locked or not; and whether those are, or the back ones, by its brake pedal. */
    protected double steersLocked() {
        return 1.0;
    }

    protected boolean locksFront() {
        return false;
    }

    protected boolean locksRear() {
        return false;
    }

    /** How fast its pads wear, against ordinary ones. */
    protected double padsWear() {
        return 1.0;
    }

    /** The brakes just took {@code lost} off its speed. Driver's client only. */
    protected void braked(double lost) {
    }

    /** Counts speed the brakes took off, for the wear report, and squeals if they're worn. Driver's client only. */
    private void noteBraking(double lost, CarCondition wear) {
        if (lost <= 0.0) {
            return;
        }
        braked(lost);
        brakeWork += lost;
        if (inputBrake) {
            skidWork += lost;
        }
        if (squealCooldown > 0) {
            squealCooldown--;
        } else if ((wear.brakes() < 0.25F || (trailer() != null && trailer().condition().brakes() < 0.25F)) && Math.abs(speed) > 0.15) {
            squealCooldown = 30;
            level().playLocalSound(getX(), getY(), getZ(), ModSounds.BRAKE_SQUEAL.get(), SoundSource.NEUTRAL, 0.8F, 1.0F, false);
        }
    }

    /**
     * The car ran into something this tick at {@code impact} blocks per tick, {@code angle} radians round from straight
     * ahead (positive to its left): reported to the server.
     */
    private void noteImpact(double impact, float angle) {
        if (level().isClientSide && getControllingPassenger() instanceof Player && impact > crashImpact) {
            crashImpact = impact;
            crashAngle = angle;
        }
    }

    /** It's come down again from wherever a tornado had it, at {@code pace} blocks a tick. */
    public void land(double pace) {
        speed = getDeltaMovement().dot(forward()) * 0.5;
        float angle = (random.nextFloat() - 0.5F) * Mth.TWO_PI;
        if (level().isClientSide) {
            noteImpact(pace, angle);
        } else {
            crash(pace, angle);
        }
    }

    /** Whether {@code rider} is out of the weather in it: behind glass and under a roof, with no more than a door open; or in a machine's cab. */
    public boolean shelters(Entity rider) {
        return type.isMachine() || hasCab() && airy() <= 0.4F;
    }

    /** The way to the car's left, level. */
    public Vec3 left() {
        float radians = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(Mth.cos(radians), 0.0, Mth.sin(radians));
    }

    /** Stops the car where it is, for when it's carried or moved. */
    public void stopDead() {
        slide.grip();
        burning = false;
        speed = 0.0;
        setDeltaMovement(Vec3.ZERO);
    }

    /**
     * Whether a long vehicle's nose or tail is inside a wall. Its hitbox is square, as every entity's is, so for the
     * semi it stops well short of the bumpers; these boxes cover the ends, from a block up (so it still climbs
     * curbs) to its roof. Ordinary cars are short enough that their hitbox does the job.
     */
    private boolean endsBlocked() {
        if (length() < across() + 2.0F) {
            return false;
        }
        double half = across() * 0.45;
        double reach = length() / 2.0 - half;
        Vec3 forward = forward();
        for (double sign : new double[] {1.0, -1.0}) {
            double x = getX() + forward.x * reach * sign;
            double z = getZ() + forward.z * reach * sign;
            AABB end = new AABB(x - half, getY() + Math.max(maxUpStep(), footing.reach()) + 0.01, z - half, x + half, getY() + tall(), z + half);
            if (!level().noBlockCollision(this, end)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Hitting a wall stops the car instead of leaving it pushing forever at full speed. Where it hit is the way it was
     * stopped from going: the movement it lost, seen from the car.
     */
    private void afterMove(Vec3 before, Vec3 intended) {
        if (horizontalCollision) {
            Vec3 moved = position().subtract(before);
            double along = moved.dot(forward());
            if (slide.isLoose()) {
                // Sideways into something, as likely as not: what it's lost is what hit.
                Vec3 lost = new Vec3(intended.x - moved.x, 0.0, intended.z - moved.z);
                noteImpact(lost.horizontalDistance(), (float) Mth.atan2(lost.dot(left()), lost.dot(forward())));
                speed = along;
                setDeltaMovement(moved.x, getDeltaMovement().y, moved.z);
                return;
            }
            if (Math.abs(along) < Math.abs(speed)) {
                Vec3 lost = new Vec3(intended.x - moved.x, 0.0, intended.z - moved.z);
                float angle = lost.lengthSqr() < 1.0E-6 ? (speed >= 0.0 ? 0.0F : Mth.PI)
                        : (float) Mth.atan2(lost.dot(left()), lost.dot(forward()));
                noteImpact(Math.abs(speed) - Math.abs(along), angle);
                speed = along;
            }
        }
    }

    /** How fast it goes on what's under it, as a share of what it'd do on a hard, flat floor. */
    protected double surfaceFactor() {
        if (isOnRoad()) {
            return CarsConfig.get(CarsConfig.ROAD_SPEED);
        }
        if (!isOffRoad()) {
            return 1.0;
        }
        return offRoadSpeed();
    }

    /** On asphalt. */
    public boolean isOnRoad() {
        BlockPos on = getOnPos();
        BlockState ground = level().getBlockState(on);
        return ground.is(com.reiko.cars.road.Asphalt.ROAD) || level().getBlockState(blockPosition()).is(com.reiko.cars.road.Asphalt.ROAD)
                || ground.is(com.reiko.cars.weather.RoadWeather.THIN_ICE) && level().getBlockState(on.below()).is(com.reiko.cars.road.Asphalt.ROAD);
    }

    /** On grass, dirt, sand, snow or the like, rather than a road. */
    public boolean isOffRoad() {
        return level().getBlockState(getOnPos()).is(OFF_ROAD) || level().getBlockState(blockPosition()).is(OFF_ROAD);
    }

    private static double approach(double value, double target, double step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    /** The way the car faces, flat. */
    public Vec3 forward() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
    }

    private void serverTick() {
        if (hornCooldown > 0) {
            hornCooldown--;
        }
        issuePlate();
        updateKey(true);
        headlights.tick();
        WorkVehicles.serverTick(this);
        if (tickCount % 20 == 0) {
            if (rental != null) {
                com.reiko.cars.rental.RentalService.carTick(this);
            }
            if (tickCount % 100 == 0) {
                if (impound != null) {
                    com.reiko.cars.impound.ImpoundService.carTick(this);
                }
                if (loanId != null) {
                    com.reiko.cars.finance.LoanService.carTick(this);
                }
            }
            if (isRemoved()) {
                return; // sent off to a lot
            }
        }
        CarSignals.serverTick(this);
        com.reiko.cars.gps.CarLocator.carTick(this);
        log.tick();
        boolean listener = playsToNobody();
        for (Entity passenger : getPassengers()) {
            listener |= passenger instanceof Player;
        }
        if (listener && !radioHadListener) {
            restartRadio();
        }
        radioHadListener = listener;
        if (isPassenger()) {
            lastFuelPos = null; // being carried, not driven: no fuel burned, nobody run over
            return;
        }
        fares.tick();
        Vec3 pos = position();
        double moved = lastFuelPos == null ? 0.0 : Math.sqrt(Mth.square(pos.x - lastFuelPos.x) + Mth.square(pos.z - lastFuelPos.z));
        Vec3 previous = lastFuelPos;
        if (moved > 8.0) {
            moved = 0.0; // teleported, not driven
            previous = null;
        }
        pace = moved;
        footing.serverTick(getControllingPassenger() instanceof ServerPlayer driving ? driving : null, moved);
        stillTicks = moved < 0.005 ? stillTicks + 1 : 0;
        lastFuelPos = pos;
        Vec3 halfSecondAgo = trail[trailAt];
        trail[trailAt] = pos;
        trailAt = (trailAt + 1) % trail.length;
        double speed = halfSecondAgo == null ? moved
                : Math.sqrt(Mth.square(pos.x - halfSecondAgo.x) + Mth.square(pos.z - halfSecondAgo.z)) / trail.length;
        averageSpeed = previous == null ? 0.0 : speed;
        if (previous != null && moved > 0.0) {
            com.reiko.cars.traffic.TrafficCameras.check(this, previous, pos, speed);
        }
        LivingEntity driver = getControllingPassenger();
        if (driver == null && entityData.get(DATA_TIRES) != 0) {
            setTires(0);
        }
        com.reiko.cars.drift.Drifting.tick(this, driver instanceof ServerPlayer player ? player : null, previous == null ? Vec3.ZERO : pos.subtract(previous));
        if (driver instanceof net.minecraft.server.level.ServerPlayer player && moved > 0.0) {
            com.reiko.cars.advancement.CarAdvancements.drove(player, this, moved);
            log.drove(player, moved);
        }
        double load = haulage();
        if (driver != null && hasFuel() && canRun() && !isBrokenDown() && keyedIn()) {
            haul(driver, moved);
            // An electric car draws next to nothing standing still.
            double burn = moved * fuelPerBlock() * load * CarsConfig.get(CarsConfig.FUEL_USE) * condition.fuelUse() * upgrades().fuelUse()
                    + (idles() ? CarsConfig.get(CarsConfig.IDLE_FUEL_USE) : 0.0);
            boolean some = fuel > 0.0;
            setFuel(fuel - burn);
            log.burned(burn);
            if (some && fuel <= 0 && driver instanceof Player player) {
                log.ranDry();
                player.displayClientMessage(Component.translatable(isElectric() ? "car.reikocars.battery_flat" : "car.reikocars.out_of_fuel"),
                        true);
                if (player instanceof net.minecraft.server.level.ServerPlayer driven) {
                    com.reiko.cars.advancement.CarAdvancements.award(driven, "out_of_fuel");
                }
            }
        }
        if (driver != null && moved > 0.0) {
            double tires = isOnRoad() ? 0.75 : isOffRoad() ? (offRoad() ? 1.5 : 2.5) : 1.0;
            CarCondition worn = condition.afterDriving(moved, tires * tireWear() * footing.wear(), load, CarsConfig.get(CarsConfig.WEAR));
            double engineWear = engineWear();
            if (engineWear != 1.0) {
                // A tuned engine wears faster.
                worn = worn.with(Part.ENGINE, (float) (condition.engine() - (condition.engine() - worn.engine()) * engineWear));
            }
            if (oilWear() != 1.0) {
                worn = worn.with(Part.OIL, (float) (condition.oil() - (condition.oil() - worn.oil()) * oilWear()));
            }
            setCondition(isElectric() ? worn.with(Part.OIL, 1.0F) : worn); // no oil in an electric motor
        } else if (driver == null && drivesItself()) {
            setFuel(fuel - moved * fuelPerBlock() * CarsConfig.get(CarsConfig.FUEL_USE) * condition.fuelUse() * upgrades().fuelUse() - (idles() ? CarsConfig.get(CarsConfig.IDLE_FUEL_USE) : 0.0));
            setCondition(condition.afterDriving(moved, tireWear(), 1.0, CarsConfig.get(CarsConfig.WEAR) * 0.5));
        }
        com.reiko.cars.wash.Dirt.tick(this, moved, driver != null);
        com.reiko.cars.care.Detailing.tick(this);
        com.reiko.cars.weather.CarWeather.tick(this, moved);
        climate.tick(moved);
        if (runsRoutes()) {
            busLine.tick(moved);
        }
        tireHeat.tick(this, moved);
        if (moved > com.reiko.cars.wheels.Wobble.STARTS && tickCount % 20 == 0) {
            toldOfShaking = com.reiko.cars.wheels.Wobble.tell(this, toldOfShaking);
        }
        if (moved > 0.3) {
            runOver(driver, moved);
        }
        afterDriving(moved);
        com.reiko.cars.crash.Crashes.drove(this, moved);
    }

    /** Blocks driven with a loaded trailer since the last Trucker pay (not saved). */
    private double haulBlocks;

    /** Driving on with a loaded trailer: every 100 blocks pays the Trucker job. */
    private void haul(LivingEntity driver, double moved) {
        TrailerEntity hauled = trailer();
        if (moved <= 0.0 || hauled == null || !(driver instanceof ServerPlayer player) || !hauled.trailerType().isFreight()
                || hauled.fullness() < com.reiko.cars.job.CarJobs.LOADED) {
            return;
        }
        haulBlocks += moved;
        if (haulBlocks >= 100.0) {
            int hundreds = (int) (haulBlocks / 100.0);
            haulBlocks -= hundreds * 100.0;
            com.reiko.cars.job.CarJobs.work(player, com.reiko.cars.job.CarJobs.HAUL_DISTANCE, hundreds);
        }
    }

    /** Hurts and shoves mobs in the car's way, scaled by how fast it's going. Players only with PvP on. */
    private void runOver(@Nullable LivingEntity driver, double moved) {
        double perSpeed = CarsConfig.get(CarsConfig.RUN_OVER_DAMAGE);
        if (perSpeed <= 0) {
            return;
        }
        Vec3 heading = forward().scale(Math.signum(speedAlong(moved)));
        AABB box = getBoundingBox().inflate(0.1, 0.0, 0.1).expandTowards(heading.scale(0.6));
        List<LivingEntity> hit = level().getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive()
                && !entity.isPassengerOfSameVehicle(this) && entity.getVehicle() != this && !entity.isSpectator());
        if (hit.isEmpty()) {
            return;
        }
        DamageSource source = level().damageSources().source(RUN_OVER, this, driver);
        for (LivingEntity entity : hit) {
            if (entity instanceof Player player && (player.isCreative() || level().getServer() == null
                    || !level().getServer().isPvpAllowed())) {
                continue;
            }
            if (driver != null && entity instanceof OwnableEntity pet && driver.getUUID().equals(pet.getOwnerUUID())) {
                continue;
            }
            if (entity.hurt(source, (float) (moved * perSpeed))) {
                entity.push(heading.x * moved * 0.8, 0.25 + moved * 0.2, heading.z * moved * 0.8);
                entity.hurtMarked = true;
                CarCondition was = condition;
                com.reiko.cars.crash.Hit hitAt = com.reiko.cars.crash.Contact.on(this, entity.position(), 0.1F, 1.0F, entity.getBbHeight() > 1.2F ? 1.0F : 0.0F);
                setCondition(condition.afterHitting(moved, CarsConfig.get(CarsConfig.CRASH_DAMAGE),
                        new com.reiko.cars.crash.Hit(hitAt.x(), (float) Math.signum(speedAlong(moved)), hitAt.width(), hitAt.low(), hitAt.high()),
                        com.reiko.cars.bodyshop.BodyShop.seed(this)));
                com.reiko.cars.bodyshop.Cracks.settle(this, was);
            }
        }
    }

    /** Whether this tick's movement went forward (positive) or backward (negative). */
    private double speedAlong(double moved) {
        Vec3 delta = position().subtract(xo, yo, zo);
        double along = delta.dot(forward());
        return along == 0.0 ? moved : along;
    }

    /** Below this, the engine smokes while it runs (and a dead one with someone trying to start it). */
    static final float SMOKES_BELOW = 0.35F;

    /** Smoke from under the hood, thicker and darker the worse the engine is. Client side. */
    private void smokeFromEngine() {
        float engine = condition().engine();
        if (engine >= SMOKES_BELOW || isPassenger() || !(isEngineRunning() || (engine <= 0.0F && getControllingPassenger() != null))) {
            return;
        }
        float badness = 1.0F - engine / SMOKES_BELOW; // 0 just hurt, 1 dead
        if (random.nextFloat() > 0.25F + 0.75F * badness) {
            return;
        }
        Vec3 hood = position().add(forward().scale((length() / 2.0 - Math.min(0.9, length() * 0.18)) * (engineBehind() ? -1.0 : 1.0)))
                .add(left().scale((random.nextDouble() - 0.5) * across() * 0.5));
        double y = getY() + tall() * (type.isBike() ? 0.35 : type.isFarmFrame() && !engineBehind() ? 0.45 : 0.6);
        Vec3 drift = getDeltaMovement().scale(0.4);
        level().addParticle(badness > 0.55F ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, hood.x, y, hood.z, drift.x,
                0.03 + 0.04 * badness, drift.z);
        if (badness > 0.85F && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, hood.x, y, hood.z, drift.x * 0.5, 0.02, drift.z * 0.5);
        }
    }

    /** What its wheels are doing when they don't all point where it does: they still roll the way they go, and it isn't sliding. */
    private void rollsAlong(com.reiko.cars.axles.SteerMode mode) {
        if (!isControlledByLocalInstance()) { // (somebody else's: by the way it's going)
            double most = mode == com.reiko.cars.axles.SteerMode.CRAB ? allTurn() * Mth.DEG_TO_RAD : 0.0;
            double going = Math.hypot(measuredSpeed, sideSpeed) < 0.02 ? 0.0 : Math.atan(sideSpeed / (Math.abs(measuredSpeed) < 1.0E-3 ? 1.0E-3 : measuredSpeed));
            crabbing += (float) ((Mth.clamp(going, -most, most) - crabbing) * 0.3);
            crabbing = most == 0.0 && Math.abs(crabbing) < 0.002F ? 0.0F : crabbing;
        }
        double way = mode == com.reiko.cars.axles.SteerMode.SIDEWAYS ? Mth.HALF_PI : crabbing;
        double ahead = measuredSpeed * Math.cos(way) + sideSpeed * Math.sin(way);
        sideSpeed = sideSpeed * Math.cos(way) - measuredSpeed * Math.sin(way);
        measuredSpeed = ahead;
    }

    private void clientTick() {
        smokeFromEngine();
        Vec3 delta = position().subtract(xo, yo, zo);
        measuredSpeed = delta.dot(forward());
        sideSpeed = delta.dot(left());
        com.reiko.cars.axles.SteerMode mode = steerMode();
        if (mode != com.reiko.cars.axles.SteerMode.ROAD || crabbing != 0.0F) {
            rollsAlong(mode);
        }
        int tires = tires();
        boolean spinning = (tires & TIRES_SPINNING) != 0;
        boolean burns = isBurningRubber();
        double spun = burns ? footing.spinsBack() ? -0.4 : 0.55 : spinning ? groundSpeed() * 1.2 : wheelSpeed();
        wheelAngleO = wheelAngle;
        wheelAngle += (float) ((tires & TIRES_FRONT) != 0 ? 0.0 : (spinning && slideDrive().front() ? spun : wheelSpeed()) / wheelRadius());
        rearAngleO = rearAngle;
        rearAngle += (float) ((tires & TIRES_LOCKED) != 0 ? 0.0 : (spinning && slideDrive().rear() ? spun : wheelSpeed()) / wheelRadius());
        revUp += ((burns ? 0.85 : spinning ? Math.min(1.1, groundSpeed() / Math.max(0.01, topSpeed()) + 0.25) : 0.0) - revUp) * 0.25;
        steerAngleO = steerAngle;
        float target;
        if (isControlledByLocalInstance()) {
            target = Mth.clamp(steering + helmed(), -1.0F, 1.0F) * 0.5F;
        } else if (mode == com.reiko.cars.axles.SteerMode.CRAB) {
            target = crabbing;
        } else {
            // Other players' cars: guess the steering from how fast the car is turning.
            target = Math.abs(measuredSpeed) < 0.01 ? steerAngle : (float) Mth.clamp(-deltaRotation / turnRate() * 0.5F, -0.5F, 0.5F);
        }
        if (mode.isOnTheSpot()) {
            target = 0.0F;
        } else if (mode == com.reiko.cars.axles.SteerMode.CRAB && isControlledByLocalInstance()) {
            target = steering * (float) allTurn() * Mth.DEG_TO_RAD;
        }
        double slip = slipAngle();
        if (Math.abs(slip) > 8.0 && Math.abs(slip) < 100.0 && !burns) {
            float most = 0.65F + (float) handling().lock * Mth.DEG_TO_RAD;
            target = (float) Mth.clamp(-slip * Mth.DEG_TO_RAD * 0.85 + target * 0.3, -most, most); // sideways: turned the way it's going
        } else {
            target *= 1.0F + (float) handling().lock / 30.0F * (float) Math.max(0.0, 1.0 - Math.abs(measuredSpeed) / 0.4);
        }
        steerAngle += (target - steerAngle) * 0.4F;
        leanO = lean;
        if (type.isBike()) {
            // Into the turn, more the faster it's going; parked with nobody on, over on its kickstand.
            float leanTarget = riders().isEmpty() ? -parkedLean()
                    : -steerAngle / 0.5F * MAX_LEAN * (float) Math.min(1.0, Math.abs(measuredSpeed) / 0.35);
            lean += (leanTarget - lean) * 0.25F;
        }

        engineSmoke();
        groundLean.tick();
        afterClientTick();
        com.reiko.cars.weather.TireSpray.tick(this, measuredSpeed);
        if (isEngineRunning() && tickCount % 3 == 0 && hasExhaustSmoke()) {
            if (!exhaustStacks().isEmpty()) {
                // Out of the tops of its exhaust stacks (the semi's behind the cab, the tractor's on the hood).
                for (Vec3 local : exhaustStacks()) {
                    Vec3 stack = local.yRot(-getYRot() * Mth.DEG_TO_RAD);
                    level().addParticle(ParticleTypes.SMOKE, getX() + stack.x, getY() + stack.y, getZ() + stack.z, 0.0, 0.06, 0.0);
                }
            } else {
                Vec3 tail = forward().scale(-length() / 2.0 - 0.1);
                Vec3 side = new Vec3(type.isBike() ? -0.25 : -0.35, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD);
                level().addParticle(ParticleTypes.SMOKE, getX() + tail.x + side.x, getY() + 0.3, getZ() + tail.z + side.z,
                        tail.x * 0.02, 0.02, tail.z * 0.02);
            }
        }
    }

    /**
     * A tired engine smokes from under the bonnet while it runs, more as it gets worse; one run dry of oil smokes
     * too, and so does a broken-down one with somebody at the wheel.
     */
    private void engineSmoke() {
        CarCondition wear = condition();
        boolean running = isEngineRunning();
        boolean dead = getControllingPassenger() != null && isBrokenDown() && wear.engine() <= 0.0F;
        if (!(running && (wear.engine() < 0.3F || wear.oil() <= 0.0F)) && !dead) {
            return;
        }
        boolean bad = wear.engine() < 0.1F;
        if (tickCount % (dead ? 8 : bad ? 2 : 5) != 0) {
            return;
        }
        if (isElectric()) {
            // A worn electric motor sparks rather than smokes.
            double along = type.isBike() ? 0.3 : length() * 0.3;
            Vec3 at = forward().scale(along);
            var random = level().getRandom();
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + at.x + (random.nextDouble() - 0.5) * across() * 0.5,
                    getY() + 0.5, getZ() + at.z + (random.nextDouble() - 0.5) * across() * 0.5, 0.0, 0.05, 0.0);
            return;
        }
        // Over the engine: under the bonnet, the bus's at its back, a motorcycle's low in the middle.
        double along = type.isBike() || type.isLittle() && !engineBehind() ? 0.05 : type == CarType.CITY_BUS ? -type.length * 0.42 : engineBehind() ? length() * -0.32 : length() * 0.32;
        Vec3 at = forward().scale(along);
        double up = type.isLittle() ? 0.55 : Math.min(tall() * 0.55, 1.4);
        var random = level().getRandom();
        level().addParticle(bad || dead ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                getX() + at.x + (random.nextDouble() - 0.5) * across() * 0.5, getY() + up,
                getZ() + at.z + (random.nextDouble() - 0.5) * across() * 0.5, 0.0, 0.04 + random.nextDouble() * 0.03, 0.0);
    }

    /** Whether it burns anything just standing there with somebody at the wheel. */
    protected boolean idles() {
        return !isElectric();
    }

    /** How much harder it is to move with what it's pulling: 1 with nothing. */
    public double towingLoad() {
        return haulage();
    }

    /** Whether its driver's foot is on the gas: known where it's driven from. */
    public boolean isGasDown() {
        return inputForward;
    }

    /** Whether its engine's been started from its key, with nobody at the wheel (custom cars can). */
    public boolean isRunningAlone() {
        return false;
    }

    /** Someone's driving, there's fuel and nothing's worn out. */
    public boolean isEngineRunning() {
        return (getControllingPassenger() != null && keyedIn() || isRunningAlone()) && hasFuel() && canRun() && !isBrokenDown();
    }

    private double averageSpeed;

    /** How fast it's been going over the last half second, in blocks a tick, as a radar has it: on the server. */
    public double averageSpeed() {
        return averageSpeed;
    }

    /** Speed along the heading in blocks per tick, as seen on this client. */
    public double displaySpeed() {
        return measuredSpeed;
    }

    /** How hard its engine's turning, by how fast it's going: 0 standing still, 1 at its top speed. */
    public double enginePace() {
        return Math.max(Math.abs(displaySpeed()) / Math.max(0.01, topSpeed() * footing.pace()), revUp); // (more, with its wheels spinning)
    }

    /** How fast its wheels are going round, in blocks a tick, on this client. */
    protected double wheelSpeed() {
        return measuredSpeed;
    }

    /** Whether something's holding it where it stands, engine running or not: a dyno's straps, or a lift. */
    protected boolean isHeld() {
        return isOnLift() || isStored() || pluggedIn() != null;
    }

    /** What to tell a driver who tries to drive off held like that. */
    protected Component heldBy() {
        return Component.translatable(pluggedIn() != null ? "charger.reikocars.plugged_in" : "dyno.reikocars.strapped");
    }

    /** It, as something parts go on by hand; or null, if none do. */
    @Nullable
    public com.reiko.cars.custom.Workpiece workpiece() {
        return restomod;
    }

    /** The foot of the car lift that's got hold of it, or null. */
    @Nullable
    public BlockPos liftedBy() {
        return entityData.get(DATA_LIFT).orElse(null);
    }

    public void setLift(@Nullable BlockPos lift) {
        entityData.set(DATA_LIFT, Optional.ofNullable(lift));
        restTicks = 0;
    }

    /** Whether it's up in the air to be worked on: on a car lift, or hanging from a truck's crane. */
    public boolean isOnLift() {
        return entityData.get(DATA_LIFT).isPresent() || entityData.get(DATA_CRANE).isPresent();
    }

    /** The truck whose crane has got hold of it, or null. */
    @Nullable
    public UUID cranedBy() {
        return entityData.get(DATA_CRANE).orElse(null);
    }

    public void setCranedBy(@Nullable UUID truck) {
        entityData.set(DATA_CRANE, Optional.ofNullable(truck));
        restTicks = 0;
        unhooked = 0;
    }

    /** Whether that truck's still there, and holding it; or might only not have been loaded yet. */
    private boolean isHooked() {
        if (isPassenger()) {
            return false;
        }
        if (((ServerLevel) level()).getEntity(cranedBy()) instanceof com.reiko.cars.custom.CustomCar truck && !truck.isRemoved()) {
            unhooked = 0;
            return truck.workshop().crane.holds(this);
        }
        return ++unhooked < 100;
    }

    /** The main post of the storage lift it's parked up on, or null: that's to put it away, not to work under it. */
    @Nullable
    public BlockPos storedOn() {
        return entityData.get(DATA_STORED).orElse(null);
    }

    public void setStored(@Nullable BlockPos lift) {
        entityData.set(DATA_STORED, Optional.ofNullable(lift));
        restTicks = 0;
    }

    public boolean isStored() {
        return entityData.get(DATA_STORED).isPresent();
    }

    public float wheelAngle(float partialTick) {
        return Mth.lerp(partialTick, wheelAngleO, wheelAngle);
    }

    /** The same for its back wheels, which don't always turn when the front ones do: see {@link #tires()}. */
    public float rearWheelAngle(float partialTick) {
        return Mth.lerp(partialTick, rearAngleO, rearAngle);
    }

    /** A motorcycle's lean in degrees, positive to its right; 0 for a car. */
    public float lean(float partialTick) {
        return Mth.lerp(partialTick, leanO, lean);
    }

    /** How far a motorcycle leans to its left with nobody on it, in degrees. */
    protected float parkedLean() {
        return KICKSTAND_LEAN;
    }

    /** How far a motorcycle's front wheel is off the ground, in degrees: it's up on the back one. 0 for most, most of the time. */
    public float wheelie(float partialTick) {
        return 0.0F;
    }

    /** How far behind its middle its back wheel stands, in blocks. */
    public double rearWheel() {
        return length() * 0.33;
    }

    /** Front wheels' steering angle in radians, positive to the left. */
    public float steerAngle(float partialTick) {
        return Mth.lerp(partialTick, steerAngleO, steerAngle) + com.reiko.cars.wheels.Wobble.shimmy(this, partialTick);
    }

    /** And its back ones', the same way: 0 on all but the few that steer with them. */
    public float rearSteerAngle(float partialTick) {
        com.reiko.cars.axles.SteerMode mode = steerMode();
        if (mode != com.reiko.cars.axles.SteerMode.ROAD) {
            double most = allTurn() / 28.6;
            return mode == com.reiko.cars.axles.SteerMode.CRAB ? steerAngle(partialTick) : mode.isOnTheSpot() ? 0.0F
                    : steerAngle(partialTick) * (float) (-most * Math.max(0.0, 1.0 - Math.abs(measuredSpeed) / com.reiko.cars.axles.SteerMode.CIRCLES));
        }
        double share = handling().rearShare(Math.abs(measuredSpeed));
        return share == 0.0 ? 0.0F : steerAngle(partialTick) * (float) share;
    }

    // ---- syncing position with the server ----

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYRot = yRot;
        lerpXRot = xRot;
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
    public float lerpTargetXRot() {
        return lerpSteps > 0 ? (float) lerpXRot : getXRot();
    }

    @Override
    public float lerpTargetYRot() {
        return lerpSteps > 0 ? (float) lerpYRot : getYRot();
    }

    // ---- physical properties ----

    /** Climbs a full block, so curbs, slabs and stairs don't stop it. */
    @Override
    public float maxUpStep() {
        return footing == null ? 1.0F : footing.stride(1.0F);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    /** The semi is longer than its hitbox: keep drawing it while its ends could be on screen. */
    @Override
    public AABB getBoundingBoxForCulling() {
        AABB box = getBoundingBox().inflate(length() / 2.0, 0.5, length() / 2.0);
        if (machine != null) {
            return box.inflate(machine.drawnWithin()); // wherever its arm's reaching
        }
        return ladderDeployed() ? box.expandTowards(0.0, ladderHeight(), 0.0) : box; // a fire truck's raised ladder
    }

    /** Solid to other vehicles; drives through mobs (and hurts them) instead of stopping at them. */
    @Override
    public boolean canCollideWith(Entity entity) {
        return entity.canBeCollidedWith() && !isPassengerOfSameVehicle(entity) && TrailerEntity.collidesWith(this, entity);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /** How fast it was coming down a tick ago, in blocks a tick. */
    private double falling;

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        fallDistance = 0.0F; // cars land on their suspension; the people inside don't take the fall either
        if (!level().isClientSide) {
            if (onGround && falling > 0.0) {
                com.reiko.cars.crash.Crashes.landed(this, falling); // (its glass does, if it's cracked)
            }
            falling = onGround || isInWater() ? 0.0 : Math.max(0.0, -y);
        }
        if (onGround || isInWater()) {
            if (dropped > 0.0 && onGround && !level().isClientSide) {
                com.reiko.cars.wheels.Wobble.landed(this, dropped);
                com.reiko.cars.setup.Knocks.landed(this, dropped);
                com.reiko.cars.springs.Tired.landed(this, dropped);
            }
            dropped = 0.0;
        } else if (y < 0.0) {
            dropped -= y;
        }
    }

    // ---- damage and dropping ----

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) {
            return true;
        }
        if (!(source.getEntity() instanceof Player player)) {
            return false; // only players can break cars: no losing one to a creeper or lava
        }
        if (isImpounded() && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("impound.reikocars.cant_pick_up"), true);
            return false;
        }
        if (!canManage(player)) {
            if (!canBeUsedBy(player)) {
                CarSignals.triggerAlarm(this, player, com.reiko.cars.security.Incident.Kind.HIT); // a stranger hitting a locked car
            }
            player.displayClientMessage(Component.translatable("car.reikocars.not_yours", ownerName), true);
            return false;
        }
        if (loanId != null && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("loan.reikocars.cant_pick_up"), true);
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
        if (!level().isClientSide && reason.shouldDestroy() && storageRows() > 0) {
            Containers.dropContents(level(), this, bed);
        }
        if (!level().isClientSide && reason.shouldDestroy()) {
            Containers.dropContents(level(), this, radioDisc);
            if (machine != null) {
                machine.broken();
            }
        }
        if (!level().isClientSide && reason != RemovalReason.UNLOADED_TO_CHUNK && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
            headlights.clear(); // (an unloading car's lights see to themselves: no car, no light)
            com.reiko.cars.fire.FireLadder.clear(this);
        }
        if (!level().isClientSide) {
            com.reiko.cars.gps.CarLocator.carRemoved(this, reason);
            com.reiko.cars.logbook.CarRegister.removed(this, reason);
        }
        super.remove(reason);
    }

    /** This car as an item, keeping its fuel, wear, paint and name. */
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(getDropItem());
        CarItem.withFuel(stack, fuel());
        CarItem.withCondition(stack, condition());
        CarItem.withWater(stack, water());
        if (lockCode() != 0L) {
            stack.set(ModDataComponents.LOCK.get(), lockCode()); // so the keys still fit when it's put down again
        }
        if (!valets.all().isEmpty()) {
            stack.set(ModDataComponents.VALETS.get(), valets.all());
        }
        if (color() != type.defaultColor) {
            Paint.put(stack, color());
        }
        if (hasCustomName()) {
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, getCustomName());
        }
        if (policy != null) {
            stack.set(ModDataComponents.INSURANCE.get(), policy);
        }
        if (!plate().isEmpty()) {
            stack.set(ModDataComponents.PLATE.get(), plate()); // it keeps its plate
        }
        if (!upgrades().isStock()) {
            stack.set(ModDataComponents.UPGRADES.get(), upgrades()); // and its tuning
        }
        if (isRestomod()) {
            stack.set(ModDataComponents.BUILD.get(), restomodBuild()); // and whatever's been swapped
        }
        if (!livery().isPlain()) {
            stack.set(ModDataComponents.LIVERY.get(), livery());
        }
        if (!badges().isNone()) {
            stack.set(ModDataComponents.BADGES.get(), badges());
        }
        if (!stripes().isNone()) {
            stack.set(ModDataComponents.STRIPES.get(), stripes());
        }
        if (!wrap().isBlank()) {
            stack.set(ModDataComponents.WRAP.get(), wrap());
        }
        if (dirt() > 0.0F) {
            stack.set(ModDataComponents.DIRT.get(), dirt()); // and its dirt
        }
        if (!care().isNone()) {
            stack.set(ModDataComponents.CARE.get(), care());
        }
        if (tirePressure() != com.reiko.cars.offroad.TirePressure.RIGHT) {
            stack.set(ModDataComponents.TIRE_PRESSURE.get(), tirePressure());
        }
        if (chains() != 0) {
            stack.set(ModDataComponents.CHAINS.get(), chains());
        }
        if (!level().isClientSide) {
            log.look();
            com.reiko.cars.logbook.Logbook book = log.book();
            if (!book.isBlank()) {
                stack.set(ModDataComponents.LOGBOOK.get(), book);
            }
        }
        return stack;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.car(type);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    // ---- saving ----

    /** What's in the back, and which slot each thing's in, so that it's all where it was left. */
    private ListTag saveBed() {
        ListTag list = new ListTag();
        for (int slot = 0; slot < bed.getContainerSize(); slot++) {
            if (!bed.getItem(slot).isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putByte("Slot", (byte) slot);
                list.add(bed.getItem(slot).save(registryAccess(), entry));
            }
        }
        return list;
    }

    private void loadBed(ListTag list) {
        bed.clearContent();
        for (Tag each : list) {
            CompoundTag entry = (CompoundTag) each;
            ItemStack.parse(registryAccess(), entry).ifPresent(stack -> {
                int slot = entry.contains("Slot") ? entry.getByte("Slot") : -1; // (it wasn't always saved)
                if (slot >= 0 && slot < bed.getContainerSize() && bed.getItem(slot).isEmpty()) {
                    bed.setItem(slot, stack);
                } else {
                    bed.addItem(stack);
                }
            });
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("Log", log.save(registryAccess()));
        if (storedOn() != null) {
            tag.put("Stored", net.minecraft.nbt.NbtUtils.writeBlockPos(storedOn()));
        }
        if (cranedBy() != null) {
            tag.putUUID("Crane", cranedBy());
        }
        if (liftedBy() != null) {
            tag.put("Lift", net.minecraft.nbt.NbtUtils.writeBlockPos(liftedBy()));
        }
        if (pluggedIn() != null) {
            tag.put("Plug", net.minecraft.nbt.NbtUtils.writeBlockPos(pluggedIn()));
        }
        if (isRestomod()) {
            Build.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, restomodBuild()).ifSuccess(build -> tag.put("Restomod", build));
        }
        tag.putBoolean("HoodUp", isHoodUp());
        tag.putDouble("Fuel", fuel);
        if (type.isPaver()) {
            com.reiko.cars.road.PaverSettings.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, paverSettings)
                    .ifSuccess(settings -> tag.put("Paver", settings));
        }
        if (machine != null) {
            CompoundTag work = new CompoundTag();
            machine.save(work);
            tag.put("Machine", work);
        }
        tag.putInt("Color", color());
        tag.putInt("Belts", entityData.get(DATA_BELTS));
        tag.putBoolean("Locked", isLocked());
        if (hasWiresOut()) {
            tag.putBoolean("WiresOut", true);
        }
        if (isStolen()) {
            tag.putBoolean("Stolen", true);
        }
        if (owner() != null) {
            tag.putUUID("Owner", owner());
            tag.putString("OwnerName", ownerName);
        }
        if (lockCode() != 0L) {
            tag.putLong("LockCode", lockCode());
        }
        valets.save(tag);
        fares.save(tag);
        busLine.save(tag);
        if (isForSale()) {
            tag.putLong("SalePrice", salePrice());
        }
        if (policy != null) {
            com.reiko.cars.insurance.Policy.CODEC.encodeStart(NbtOps.INSTANCE, policy).result().ifPresent(saved -> tag.put("Insurance", saved));
        }
        if (sirenOn()) {
            tag.putBoolean("Siren", true);
        }
        if (impound != null) {
            com.reiko.cars.impound.Impound.CODEC.encodeStart(NbtOps.INSTANCE, impound).result().ifPresent(saved -> tag.put("Impound", saved));
        }
        if (rental != null) {
            com.reiko.cars.rental.Rental.CODEC.encodeStart(NbtOps.INSTANCE, rental).result().ifPresent(saved -> tag.put("Rental", saved));
        }
        if (loanId != null) {
            tag.putUUID("Loan", loanId);
        }
        if (towedBadlyParked) {
            tag.putBoolean("TowedBadlyParked", true);
        }
        if (!plate().isEmpty()) {
            tag.putString("Plate", plate());
        }
        if (entityData.get(DATA_UPGRADES) != 0) {
            tag.putInt("Upgrades", entityData.get(DATA_UPGRADES));
        }
        if (entityData.get(DATA_LIVERY) != 0) {
            tag.putInt("Livery", entityData.get(DATA_LIVERY));
        }
        if (!badges().isNone()) {
            com.reiko.cars.badge.Badges.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, badges()).ifSuccess(saved -> tag.put("Badges", saved));
        }
        if (!stripes().isNone()) {
            tag.putByteArray("Stripes", stripes().packed());
        }
        if (!wrap().isBlank()) {
            tag.putByteArray("Wrap", wrap().packed());
        }
        if (dirt() > 0.0F) {
            tag.putFloat("Dirt", dirt());
        }
        if (!care().isNone()) {
            tag.putByteArray("Care", care().bytes());
        }
        if (snow() > 0.0F) {
            tag.putFloat("Snow", snow());
        }
        if (sunk() > 0.0F) {
            tag.putFloat("Sunk", sunk());
            tag.putFloat("Dug", dug());
        }
        if (tirePressure() != com.reiko.cars.offroad.TirePressure.RIGHT) {
            tag.putFloat("TirePressure", tirePressure());
        }
        if (gearing() != 0) {
            tag.putByte("Gearing", (byte) (gearing() & ~com.reiko.cars.offroad.Footing.CLIMBING));
        }
        climate.save(tag);
        if (waterCapacity() > 0) {
            tag.putInt("Water", water());
            if (ladderUp()) {
                tag.putInt("Ladder", ladderHeight());
            }
        }
        if (signal() != CarSignals.OFF) {
            tag.putByte("Signal", signal());
        }
        if (!shopPrices.isEmpty()) {
            CompoundTag prices = new CompoundTag();
            shopPrices.forEach((item, cents) -> prices.putLong(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString(), cents));
            tag.put("ShopPrices", prices);
        }
        if (storageRows() > 0) {
            tag.put("Bed", saveBed());
        }
        tag.putInt("Radio", radioState());
        tag.putLong("RadioStart", radioStart());
        if (!radioDisc.isEmpty()) {
            tag.put("RadioDisc", radioDisc.getItem(0).save(registryAccess()));
        }
        if (!condition.isNew()) {
            CarCondition.CODEC.encodeStart(NbtOps.INSTANCE, condition).result().ifPresent(saved -> tag.put("Condition", saved));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        log.load(tag.get("Log"), registryAccess());
        setStored(net.minecraft.nbt.NbtUtils.readBlockPos(tag, "Stored").orElse(null));
        setCranedBy(tag.hasUUID("Crane") ? tag.getUUID("Crane") : null);
        setLift(net.minecraft.nbt.NbtUtils.readBlockPos(tag, "Lift").orElse(null));
        setPluggedIn(net.minecraft.nbt.NbtUtils.readBlockPos(tag, "Plug").orElse(null));
        entityData.set(DATA_UPGRADES, tag.getInt("Upgrades")); // first: a bigger tank holds more
        if (tag.contains("Paver")) {
            com.reiko.cars.road.PaverSettings.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.get("Paver")).ifSuccess(settings -> paverSettings = settings);
        }
        if (machine != null) {
            machine.load(tag.getCompound("Machine"));
        }
        setRestomodBuild(tag.contains("Restomod") ? Build.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.get("Restomod")).resultOrPartial().orElse(null) : null);
        setHoodUp(tag.getBoolean("HoodUp"));
        setSunk(tag.getFloat("Sunk"));
        setDug(tag.getFloat("Dug"));
        setTirePressure(tag.contains("TirePressure") ? tag.getFloat("TirePressure") : com.reiko.cars.offroad.TirePressure.RIGHT);
        setGearing(tag.getByte("Gearing"));
        climate.load(tag);
        entityData.set(DATA_BELTS, tag.getInt("Belts"));
        setFuel(tag.getDouble("Fuel")); // (once it's known what tank it has)
        entityData.set(DATA_FUEL, (float) fuel);
        if (tag.contains("Color", Tag.TAG_INT)) {
            setColor(tag.getInt("Color"));
        }
        setLocked(tag.getBoolean("Locked"));
        setWiresOut(tag.getBoolean("WiresOut"));
        setStolen(tag.getBoolean("Stolen"));
        entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        ownerName = tag.getString("OwnerName");
        setLockCode(tag.getLong("LockCode"));
        valets.load(tag);
        fares.load(tag);
        busLine.load(tag);
        setSalePrice(tag.contains("SalePrice") ? tag.getLong("SalePrice") : -1L);
        policy = tag.contains("Insurance") ? com.reiko.cars.insurance.Policy.CODEC.parse(NbtOps.INSTANCE, tag.get("Insurance")).result().orElse(null) : null;
        setSiren(tag.getBoolean("Siren"));
        setImpound(tag.contains("Impound") ? com.reiko.cars.impound.Impound.CODEC.parse(NbtOps.INSTANCE, tag.get("Impound")).result().orElse(null) : null);
        setRental(tag.contains("Rental") ? com.reiko.cars.rental.Rental.CODEC.parse(NbtOps.INSTANCE, tag.get("Rental")).result().orElse(null) : null);
        loanId = tag.hasUUID("Loan") ? tag.getUUID("Loan") : null;
        towedBadlyParked = tag.getBoolean("TowedBadlyParked");
        setPlate(tag.getString("Plate"));
        entityData.set(DATA_UPGRADES, tag.getInt("Upgrades"));
        entityData.set(DATA_LIVERY, tag.getInt("Livery"));
        setBadges(tag.contains("Badges") ? com.reiko.cars.badge.Badges.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.get("Badges")).result()
                .orElse(com.reiko.cars.badge.Badges.NONE) : com.reiko.cars.badge.Badges.NONE);
        setWrap(com.reiko.cars.wrap.Wrap.unpacked(tag.getByteArray("Wrap")));
        setStripes(com.reiko.cars.stripe.Stripes.unpacked(tag.getByteArray("Stripes")));
        setDirt(tag.getFloat("Dirt"));
        setCare(com.reiko.cars.care.Care.from(tag.getByteArray("Care"))); // (once its paint's on)
        setSnow(tag.getFloat("Snow"));
        if (waterCapacity() > 0) {
            setWater(tag.getInt("Water"));
            if (tag.contains("Ladder", Tag.TAG_INT)) {
                // Saved with its ladder up: it's still up, all the way.
                entityData.set(DATA_LADDER_UP, true);
                entityData.set(DATA_LADDER_HEIGHT, tag.getInt("Ladder"));
                entityData.set(DATA_LADDER_START, level().getGameTime() - com.reiko.cars.fire.FireLadder.RAISE_TICKS);
            }
        }
        entityData.set(DATA_SIGNAL, (byte) Math.floorMod(tag.getByte("Signal"), 4));
        shopPrices.clear();
        CompoundTag prices = tag.getCompound("ShopPrices");
        for (String id : prices.getAllKeys()) {
            net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.tryParse(id))
                    .ifPresent(item -> shopPrices.put(item, prices.getLong(id)));
        }
        if (tag.contains("Radio", Tag.TAG_INT)) {
            setRadioState(tag.getInt("Radio"));
        }
        radioDisc.setItem(0, tag.contains("RadioDisc") ? ItemStack.parse(registryAccess(), tag.get("RadioDisc")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY);
        entityData.set(DATA_RADIO_START, tag.getLong("RadioStart")); // after the disc, which would otherwise restart it
        if (storageRows() > 0 && tag.contains("Bed", Tag.TAG_LIST)) {
            loadBed(tag.getList("Bed", Tag.TAG_COMPOUND));
        }
        condition = tag.contains("Condition") ? CarCondition.CODEC.parse(NbtOps.INSTANCE, tag.get("Condition")).result().orElse(CarCondition.NEW)
                : CarCondition.NEW;
        entityData.set(DATA_CONDITION, condition);
        wasBrokenDown = isBrokenDown(); // already broken down: its hazards stay as they were saved
    }
}
