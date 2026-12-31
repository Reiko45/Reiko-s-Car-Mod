package com.reiko.cars.custom;

import com.reiko.cars.addon.Plow;
import com.reiko.cars.addon.Winch;
import com.reiko.cars.addon.WinchHook;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.HybridStats;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.tow.Towing;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.weather.RoadWeather;
import com.reiko.cars.wild.Afloat;
import com.reiko.cars.wild.Crushing;
import com.reiko.cars.wild.JetRun;
import com.reiko.cars.wild.Ride;
import com.reiko.cars.wild.Tracks;
import com.reiko.cars.wiring.Device;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A car somebody's building, or has built, by hand on a frame. What it can do comes from the parts on it (see {@link BuildStats}),
 * and how it looks from where they go ({@link Layout}). Besides what every car has, it has an engine temperature, a battery
 * that starts it, and maybe a bottle of nitrous.
 */
public class CustomCar extends CarEntity implements Workpiece, com.reiko.cars.trailer.BedsAboard {
    private static final EntityDataAccessor<Build> DATA_BUILD = SynchedEntityData.defineId(CustomCar.class, ModDataSerializers.BUILD);
    /** The engine's temperature, in degrees C. */
    private static final EntityDataAccessor<Float> DATA_HEAT = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    /** What's in the battery and in the nitrous bottle, 0 to 1. */
    private static final EntityDataAccessor<Float> DATA_CHARGE = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_NITROUS = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_BOOSTING = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BOOLEAN);
    /** How rusty its frame is (see {@link Rust}), and whether it's a wreck or was one ({@link Past}). */
    private static final EntityDataAccessor<Byte> DATA_FRAME_RUST = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_PAST = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    /** How fast it's turning on a dyno, as a share of its top speed; below 0 off one. */
    private static final EntityDataAccessor<Float> DATA_DYNO = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    /** What its add-ons are doing: {@link #PLOW_DOWN}, {@link #BAR_LIT} and {@link #REELING}. And where its winch's hook is. */
    private static final EntityDataAccessor<Byte> DATA_ADD_ONS = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<WinchHook> DATA_WINCH_HOOK = SynchedEntityData.defineId(CustomCar.class, ModDataSerializers.WINCH_HOOK);

    /** Its jet: {@link #JET_LIT} and {@link #JET_PUSHING}. */
    private static final EntityDataAccessor<Byte> DATA_JET = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    private static final int JET_LIT = 1;
    private static final int JET_PUSHING = 2;

    private static final int PLOW_DOWN = 1;
    private static final int BAR_LIT = 2;
    private static final int REELING = 4;
    /** What its driver's doing to its sound, and what its stereo is: {@link #VALVE_OPEN}, {@link #REVVING} and {@link #SHOWING}. */
    private static final EntityDataAccessor<Byte> DATA_SOUND = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    private static final int VALVE_OPEN = 1;
    private static final int REVVING = 2;
    private static final int SHOWING = 4;
    /** Add-ons leave this much in the battery, so it still starts. */
    private static final float KEEPS = 0.1F;
    /** How fast add-ons use a battery up: one that draws 1 takes this much of it a tick. */
    private static final double DRAWS = 0.1 / 20.0;
    /** How far behind the truck a towed car's nose is on a strap, and its front axle on a crane, in pixels. */
    private static final float STRAP = 26.0F;
    private static final float HOIST = 12.8F;
    /** What gear it's in and what its driver's feet are doing, while they're shifting for themselves (see {@link Gearbox#pack}). */
    private static final EntityDataAccessor<Integer> DATA_GEARS = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** How it's been set to sit (see {@link Stance#pack}); and its last hop: how many there have been, which way, and how hard. */
    private static final EntityDataAccessor<Integer> DATA_STANCE = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HOP = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** What's open on it (see {@link OpenState}). */
    private static final EntityDataAccessor<Integer> DATA_OPEN = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);

    /** How it's wired up; which of its switches (and whatever else turns a circuit on) are on, a bit for each; and what has current to it now. */
    private static final EntityDataAccessor<com.reiko.cars.wiring.Wiring> DATA_WIRING = SynchedEntityData.defineId(CustomCar.class, ModDataSerializers.WIRING);
    private static final EntityDataAccessor<Integer> DATA_SOURCES = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_POWERED = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** How full its radiator is, and how much of that's antifreeze: see {@link com.reiko.cars.climate.Coolant}. */
    private static final EntityDataAccessor<Float> DATA_COOLANT = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ANTIFREEZE = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);

    /** What wants servicing on it. */
    private static final EntityDataAccessor<com.reiko.cars.service.Service> DATA_SERVICE = SynchedEntityData.defineId(CustomCar.class, ModDataSerializers.SERVICE);
    /** What it's doing as a police car or the like (see {@link com.reiko.cars.emergency.Duty}); who's on its water gun, one more than their id; and who's in the back. */
    private static final EntityDataAccessor<Integer> DATA_DUTY = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GUNNER = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<java.util.Optional<java.util.UUID>> DATA_PATIENT = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.OPTIONAL_UUID);
    /** What its electric motors are doing and how they're set (see {@link ElectricDrive}), and how full its other pack, or tank, is. */
    /** What a tractor's or a combine's own gear is doing: see FarmGear. */
    private static final EntityDataAccessor<Integer> DATA_FARM = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** What nitrous that somebody's built is doing, all in one: see {@link com.reiko.cars.nitrous.Spraying}. */
    private static final EntityDataAccessor<Integer> DATA_SPRAY = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DRIVE = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RESERVE = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.FLOAT);
    /** MJ a tick that goes in through nothing better than the lead that came with it. */
    private static final double NO_PORT = 12.0;

    /** What's going on in the back of it, if it's a home or a food truck; and what's for sale there. See {@link com.reiko.cars.home.Home}. */
    private static final EntityDataAccessor<Byte> DATA_HOME = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<CompoundTag> DATA_MENU = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.COMPOUND_TAG);
    /** What's kept on its dash screen: see {@link com.reiko.cars.dash.CarDash}. */
    private static final EntityDataAccessor<CompoundTag> DATA_DASH = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.COMPOUND_TAG);
    /** What its alarm, immobilizer and remote starter are doing (see {@link com.reiko.cars.security.CarSecurity}). */
    private static final EntityDataAccessor<Byte> DATA_SECURITY = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    /** What it's doing on a long trip: its tent, its drawer, what's on its can rack. See {@link com.reiko.cars.expedition.Expedition}. */
    private static final EntityDataAccessor<Integer> DATA_TRIP = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** Whether it's driving itself: see {@link com.reiko.cars.assist.CarAssists#DRIVING}. */
    private static final EntityDataAccessor<Byte> DATA_ASSIST = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    /** How its wheels turn (a {@link com.reiko.cars.axles.SteerMode}, in the low three bits), and which of its axles are lifted off the road (above that). */
    private static final EntityDataAccessor<Byte> DATA_AXLES = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.BYTE);
    /** How hot its brakes are: see {@link com.reiko.cars.brakes.CarBrakes#pack}. */
    private static final EntityDataAccessor<Integer> DATA_BRAKES = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    /** What's shut and what's open on a dashboard of somebody's own: see {@link com.reiko.cars.dashboard.CarDashboard}. */
    private static final EntityDataAccessor<Integer> DATA_DASHBOARD = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);

    /** What's open and running on a truck that's a workshop, and what's on its crane's hook: see {@link com.reiko.cars.workshop.Workshop}. */
    private static final EntityDataAccessor<Integer> DATA_SHOP = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<com.reiko.cars.workshop.Rigging> DATA_RIGGING = SynchedEntityData.defineId(CustomCar.class, com.reiko.cars.registry.ModDataSerializers.RIGGING);

    /** The key in its ignition while somebody drives it with one that's been cut by hand, or nothing. */
    private static final EntityDataAccessor<net.minecraft.world.item.ItemStack> DATA_KEY = SynchedEntityData.defineId(CustomCar.class, EntityDataSerializers.ITEM_STACK);

    /** An engine that's been left alone, one that's getting hot, and one that's too hot to pull properly. */
    public static final float COLD = 20.0F;
    public static final float HOT = 104.0F;
    /** How far up its front wheel comes (degrees) for it to be called a wheelie. */
    private static final float WHEELIE = 9.0F;
    public static final float OVERHEATED = 112.0F;
    /** What nitrous adds to its top speed and its acceleration. */
    private static final double NITROUS_SPEED = 1.15;
    private static final double NITROUS_PULL = 1.5;

    // Worked out again whenever the build changes. (Not set here: the entity's own constructor asks for some of them first.)
    private FrameKind frame;
    private Metalwork.Form framed;
    private java.util.Set<PartSlot> offcuts;
    private Build offcutsFor;
    private Layout layout;
    private BuildStats stats;
    private Build statsFor;
    private List<Vec3> pipes;
    private Layout pipesFor;

    // Exact, on the server; clients are told as they change enough to show.
    private float heat = COLD;
    private float charge;
    private float nitrous;
    private boolean nitrousHeld;
    /** Blocks driven in the last tick, on the server. */
    private double moved;
    private int rattleCooldown;
    private final Rust.Brushing brushing = new Rust.Brushing();
    // On a client, for exhaust tips that spit flames: how fast it was going, how long it's been pulling, and the flames left to come.
    private double paceBefore;
    private int pulling;
    private int flames;
    /** On a client, for a motorcycle's wheelies: how fast it's gaining speed, and how far up its front wheel is. */
    private double gaining;
    private double gainedFrom;
    private float wheelie;
    private float wheelieBefore;
    private boolean toldOfWheelie;
    /** Ticks until it's let go of a dyno that's stopped turning it. */
    private int dynoTicks;
    private final Winch winch = new Winch(this);
    private final Plow plow = new Plow(this);
    /** On a client: how far up its plow is, 0 to 1, now and a tick ago. */
    private float plowUp = -1.0F;
    private float plowUpO;

    private final OpenState open = new OpenState(this);
    private final com.reiko.cars.service.Servicing servicing = new com.reiko.cars.service.Servicing(this);
    /** What driving does to a gearbox, a driveline and an axle built up by hand. */
    private final com.reiko.cars.gears.DrivelineWear driveline = new com.reiko.cars.gears.DrivelineWear(this);
    private com.reiko.cars.service.Symptoms symptoms;
    private com.reiko.cars.service.Service symptomsOf;
    private Build symptomsOn;
    private boolean symptomsMatter;
    private final com.reiko.cars.home.Home home = new com.reiko.cars.home.Home(this);
    /** (Null while the entity's own constructor runs.) */
    private final com.reiko.cars.expedition.Expedition trip = new com.reiko.cars.expedition.Expedition(this);
    /** (Null while the entity's own constructor runs.) */
    private final com.reiko.cars.workshop.Workshop workshop = new com.reiko.cars.workshop.Workshop(this);
    private final com.reiko.cars.wiring.CarWiring electrics = new com.reiko.cars.wiring.CarWiring(this);
    /** (Null while the entity's own constructor runs.) */
    private final com.reiko.cars.emergency.Duty duty = new com.reiko.cars.emergency.Duty(this);
    private final com.reiko.cars.dash.CarDash dash = new com.reiko.cars.dash.CarDash(this);
    private final com.reiko.cars.security.CarSecurity security = new com.reiko.cars.security.CarSecurity(this);
    /** What helps to drive it, or does. (Null while the entity's own constructor runs.) */
    private final com.reiko.cars.assist.CarAssists assists = new com.reiko.cars.assist.CarAssists(this);
    private final com.reiko.cars.brakes.CarBrakes brakes = new com.reiko.cars.brakes.CarBrakes(this);
    private final com.reiko.cars.dashboard.CarDashboard ownDash = new com.reiko.cars.dashboard.CarDashboard(this);
    /** On its driver's client: what had current a tick ago. */
    private int poweredBefore;
    private final Gearbox gearbox = new Gearbox();
    /** On a client: how fast its engine's turning, for the sound of it. */
    private final com.reiko.cars.sound.Revs revs = new com.reiko.cars.sound.Revs();
    private final EngineRock rock = new EngineRock();
    /** What its turbo's doing, if somebody built that or the pipes to it. */
    private final com.reiko.cars.turbo.Blown turbo = new com.reiko.cars.turbo.Blown(this);
    /** And its supercharger, if somebody built that. */
    private final com.reiko.cars.blower.Driven blower = new com.reiko.cars.blower.Driven(this);
    private final com.reiko.cars.fuel.Supply supply = new com.reiko.cars.fuel.Supply(this);
    /** And its nitrous. */
    private final com.reiko.cars.nitrous.Spraying spraying = new com.reiko.cars.nitrous.Spraying(this);
    private final com.reiko.cars.cooling.Circuit circuit = new com.reiko.cars.cooling.Circuit(this);
    /** On the server: the tick its gearbox last did something, and how many gears its driver's gone up through without missing one. */
    private int gearNews;
    private int cleanGears;

    /** How it's sitting on its suspension. (Null while the entity's own constructor runs.) */
    private final Stance stance = new Stance();
    private BuildStats stanceFor;
    private com.reiko.cars.offroad.Drivetrain drivetrain;
    private BuildStats drivetrainFor;
    private int hopped = -1;
    private int lastHop;
    private int stanceNoise;

    // What the wilder parts do. (Null while the entity's own constructor runs.)
    private final Crushing crushing = new Crushing(this);
    private final Afloat afloat = new Afloat(this);
    private final com.reiko.cars.wild.Skimming skimming = new com.reiko.cars.wild.Skimming(this);
    private final JetRun jet = new JetRun(this);
    private final Ride ride = new Ride(this);
    private final ElectricDrive electricDrive = new ElectricDrive(this);
    private final com.reiko.cars.farm.FarmGear gear = new com.reiko.cars.farm.FarmGear(this);
    /** On a client: how far round each side's track has gone, in pixels, and how far round its propeller, now and a tick ago. */
    private final float[] trackRun = new float[2];
    private final float[] trackRunO = new float[2];
    private float screw;
    private float screwO;

    public CustomCar(EntityType<? extends CarEntity> entityType, Level level, CarType type) {
        super(entityType, level, type);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BUILD, Build.EMPTY);
        builder.define(DATA_HEAT, COLD);
        builder.define(DATA_CHARGE, 0.0F);
        builder.define(DATA_NITROUS, 0.0F);
        builder.define(DATA_BOOSTING, false);
        builder.define(DATA_FRAME_RUST, (byte) Rust.CLEAN);
        builder.define(DATA_PAST, (byte) Past.NEW.ordinal());
        builder.define(DATA_DYNO, -1.0F);
        builder.define(DATA_ADD_ONS, (byte) 0);
        builder.define(DATA_WINCH_HOOK, WinchHook.STOWED);
        builder.define(DATA_GEARS, 0);
        builder.define(DATA_STANCE, 0);
        builder.define(DATA_HOP, 0);
        builder.define(DATA_JET, (byte) 0);
        builder.define(DATA_OPEN, 0);
        builder.define(DATA_SOUND, (byte) 0);
        builder.define(DATA_WIRING, com.reiko.cars.wiring.Wiring.NONE);
        builder.define(DATA_SOURCES, 0);
        builder.define(DATA_POWERED, 0);
        builder.define(DATA_SERVICE, com.reiko.cars.service.Service.NEW);
        builder.define(DATA_COOLANT, 1.0F);
        builder.define(DATA_ANTIFREEZE, com.reiko.cars.climate.Coolant.MIXED);
        builder.define(DATA_DUTY, 0);
        builder.define(DATA_GUNNER, 0);
        builder.define(DATA_PATIENT, java.util.Optional.empty());
        builder.define(DATA_DRIVE, ElectricDrive.NEW);
        builder.define(DATA_SPRAY, 0);
        builder.define(DATA_RESERVE, 0.0F);
        builder.define(DATA_HOME, (byte) 0);
        builder.define(DATA_FARM, 0);
        builder.define(DATA_MENU, new CompoundTag());
        builder.define(DATA_SECURITY, (byte) 0);
        builder.define(DATA_DASH, new CompoundTag());
        builder.define(DATA_TRIP, 0);
        builder.define(DATA_ASSIST, (byte) 0);
        builder.define(DATA_BRAKES, 0);
        builder.define(DATA_DASHBOARD, 0);
        builder.define(DATA_AXLES, (byte) 0);
        builder.define(DATA_SHOP, 0);
        builder.define(DATA_RIGGING, com.reiko.cars.workshop.Rigging.STOWED);
        builder.define(DATA_KEY, net.minecraft.world.item.ItemStack.EMPTY);
    }

    // ---- what's on it ----

    /** Its frame, as it is now if it's been cut about. */
    public FrameKind frame() {
        Metalwork.Form form = build().work().form();
        if (frame == null || framed != form) { // (it's asked for this all the time)
            if (frame == null || !frame.form.equals(form)) {
                frame = FrameKind.of(carType()).shaped(build().work());
            }
            framed = form;
        }
        return frame;
    }

    @Override
    public float across() {
        return frame().shell != null ? frame().shell.across() : super.across();
    }

    @Override
    public float tall() {
        return frame().shell != null ? frame().shell.tall() : frame().bikeShell != null ? frame().bikeShell.tall() : super.tall();
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        net.minecraft.world.entity.EntityDimensions out = super.getDimensions(pose);
        return frame().design() == null ? out : out.scale(across() / carType().width, tall() / carType().height);
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (DATA_BUILD.equals(data) && Math.abs(getBbWidth() - getDimensions(getPose()).width()) + Math.abs(getBbHeight() - getDimensions(getPose()).height()) > 0.01F) {
            refreshDimensions(); // (it's on another frame: one of somebody's own, or it's been cut)
        }
    }

    @Override
    public float length() {
        return frame().length();
    }

    @Override
    public Build build() {
        return entityData.get(DATA_BUILD);
    }

    /** Puts {@code build} on the frame in place of what's there. Fuel, or bags in the trunk, that it's no room for is lost or spilled. */
    @Override
    public void setBuild(Build build) {
        FuelType fuelBefore = fuelType();
        FrameKind before = frame();
        Build had = build();
        CustomPart radiator = had.part(PartSlot.RADIATOR);
        entityData.set(DATA_BUILD, build);
        if (level().isClientSide) {
            return;
        }
        com.reiko.cars.care.Detailing.rebuilt(this, had);
        if (!stripes().isNone() && !before.form.equals(frame().form)) {
            setStripes(Bodywork.moved(stripes(), before, frame()));
        }
        if (build.part(PartSlot.RADIATOR) != radiator) {
            setCoolant(1.0F, com.reiko.cars.climate.Coolant.MIXED); // (it comes filled)
        }
        setFuel(fuelType() == fuelBefore ? fuel() : 0.0);
        electricDrive.setReserve(electricDrive.reserve());
        if (!build.has(PartSlot.BATTERY)) {
            setCharge(0.0F);
        }
        if (!build.has(PartSlot.NITROUS)) {
            setNitrous(0.0F);
        }
        dropAddOns(build);
        if (!build.has(PartSlot.JET)) {
            setJet(false);
        }
        trip.fit();
        workshop.fit();
        open.fit();
        home.fit();
        ownDash.fit();
        if (riders().size() > seatCount()) { // (there's a kitchen where they were sitting)
            riders().stream().skip(seatCount()).toList().forEach(Entity::stopRiding);
        }
        for (int slot = storageRows() * 9; slot < bed().getContainerSize(); slot++) {
            ItemStack spilled = bed().removeItemNoUpdate(slot);
            if (!spilled.isEmpty()) {
                spawnAtLocation(spilled, 0.6F);
            }
        }
    }

    /** The lines painted on {@code half} of a car, where they'd be on this one, which has that half on it now. */
    public com.reiko.cars.stripe.Stripes stripesOff(com.reiko.cars.stripe.Stripes stripes, FrameKind half) {
        return Bodywork.moved(stripes, half, frame());
    }

    /** Where everything on it is. */
    @Override
    public Layout layout() {
        Build build = build();
        if (layout == null || layout.build != build) {
            layout = Layout.of(frame(), build);
        }
        return layout;
    }

    @Override
    public double standsTall() {
        return Math.max(super.standsTall(), layout().top() / 16.0);
    }

    /** What it can do. */
    public BuildStats stats() {
        Build build = build();
        if (stats == null || statsFor != build) {
            stats = new BuildStats(frame(), build);
            statsFor = build;
        }
        return stats;
    }

    // ---- working on it, by the rules in Assembly ----

    @Override
    public PartPicker.Spot spot() {
        return PartPicker.Spot.of(this);
    }

    /** (Up on a lift, there's room to swing a wrench; and with air for it, near a truck with a compressor, it does more by itself.) */
    @Override
    public int turns() {
        return (isOnLift() ? 2 : 1) + com.reiko.cars.workshop.Workshop.helpFor(this).bolts();
    }

    @Override
    public Vec3 middle() {
        return position().add(0.0, 0.5, 0.0);
    }

    @Override
    public Level workLevel() {
        return level();
    }

    @Override
    public boolean isGone() {
        return isRemoved();
    }

    @Override
    public boolean isInReach(Player player) {
        double reach = player.blockInteractionRange() + length() / 2.0 + 1.5;
        return player.distanceToSqr(this) <= reach * reach;
    }

    @Override
    @Nullable
    public Component mayNot(Player player) {
        return !canManage(player) ? Component.translatable("car.reikocars.not_yours", ownerName())
                : isMoving() || isPassenger() || isOnDyno() ? Component.translatable("custom.reikocars.moving") : null;
    }

    @Override
    @Nullable
    public Component refusal(PartSlot slot, Fitted fitted) {
        Component no = Assembly.refusal(frame(), reachedBy(slot), slot, fitted);
        if (no == null && build().has(PartSlot.HOOD) && (slot == PartSlot.INTAKE || slot == PartSlot.BOOST) && open.isOpen(Leaf.Opens.HOOD)
                && Assembly.tooTall(frame(), build().with(slot, fitted), build().part(PartSlot.HOOD)) > 0.0F) {
            return Component.translatable("custom.reikocars.wont_clear", build().part(PartSlot.HOOD).displayName()); // (it'd never shut again)
        }
        return no;
    }

    @Override
    @Nullable
    public PartSlot slotFor(CustomPart part, Vec3 from, Vec3 way) {
        return Assembly.slotFor(layout(), part, from, way);
    }

    @Override
    @Nullable
    public Component stuck(PartSlot slot) {
        if (slot == PartSlot.SEATS && isVehicle()) {
            return Component.translatable("custom.reikocars.everyone_out");
        }
        if (slot == PartSlot.TOW_GEAR && (towed() != null || trailer() != null)) {
            return Component.translatable("custom.reikocars.still_towing", (towed() != null ? towed() : trailer()).getDisplayName());
        }
        if (slot == PartSlot.WINCH && !winchHook().isStowed()) {
            return Component.translatable("custom.reikocars.still_hooked");
        }
        if (slot == PartSlot.RESCUE && duty.patients.aboard() != null) {
            return Component.translatable("duty.reikocars.still_in_it", duty.patients.aboard().getDisplayName());
        }
        if (offcuts().contains(slot)) {
            return Component.translatable("custom.reikocars.weld.offcut");
        }
        Build whole = build();
        for (PartSlot offcut : offcuts()) {
            whole = whole.without(offcut); // (they hold nothing on)
        }
        return Assembly.stuck(frame(), reachedBy(slot).has(PartSlot.HOOD) ? whole : whole.without(PartSlot.HOOD), slot);
    }

    /** On the back half of a car: what's only the end of a part that's on the front half. */
    public java.util.Set<PartSlot> offcuts() {
        if (!frame().isHalf()) {
            return java.util.Set.of();
        }
        if (offcuts == null || offcutsFor != build()) {
            offcutsFor = build();
            offcuts = com.reiko.cars.welding.Welding.offcuts(frame(), offcutsFor);
        }
        return offcuts;
    }

    @Override
    public void settle(PartSlot slot, ItemStack stack) {
        Assembly.settle(this, slot, stack);
    }

    @Override
    public List<ItemStack> takeOff(PartSlot slot) {
        return Assembly.takeOff(this, slot);
    }

    @Override
    public int baseColor() {
        return color();
    }

    @Override
    public void setBaseColor(int color) {
        setColor(color);
    }

    @Override
    public List<BuildStats.Problem> problems() {
        return stats().problems;
    }

    @Override
    public Component workName() {
        return getDisplayName();
    }

    @Override
    public Component slotName(PartSlot slot) {
        return frame().slotName(slot);
    }

    @Override
    public void worked(Player player) {
        BuildStats stats = stats();
        if (stats.canRun() && player instanceof ServerPlayer builder) {
            switch (past()) {
                case NEW -> {
                    log().built(builder);
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "built_by_hand");
                    switch (carType()) {
                        case GARDEN_TRACTOR_FRAME, ROW_CROP_FRAME, UTILITY_TRACTOR_FRAME, FIELD_TRACTOR_FRAME, COMBINE_FRAME -> com.reiko.cars.advancement.CarAdvancements.award(builder, "built_tractor");
                        case HOT_ROD_FRAME, HIGHBOY_FRAME, LOWRIDER_FRAME -> com.reiko.cars.advancement.CarAdvancements.award(builder, "built_rod");
                        default -> {
                            if (carType().isLittle()) {
                                com.reiko.cars.advancement.CarAdvancements.award(builder, carType().isBike() ? "built_bike" : carType().isSled() ? "built_sled" : "built_toy");
                            }
                        }
                    }
                }
                case WRECK -> {
                } // that's for when it's all done: see checkRestored
                case RESTORED -> com.reiko.cars.advancement.CarAdvancements.reach(builder, "restored_points", stats.score);
            }
            com.reiko.cars.advancement.CarAdvancements.reach(builder, "class_points", stats.score);
            if (stats.letter().equals("F")) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "rust_bucket");
            }
            if (stats.pack != null && stats.pack.isBuilt()) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "pack_builder");
                if (carType().isBike()) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "bike_pack_builder");
                }
            }
            if (stats.axles.count > 0) {
                com.reiko.cars.advancement.CarAdvancements.reach(builder, "extra_axles", stats.axles.count);
            }
            if (carType().isBike() && frame().design() != null && build().has(PartSlot.FUEL_TANK, com.reiko.cars.bikeparts.TankDesign.PART)
                    && build().has(PartSlot.STEERING_WHEEL, com.reiko.cars.bikeparts.BarsDesign.PART)) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "own_motorcycle");
            }
            if (carType().isBike() && java.util.stream.Stream.of(PartSlot.FUEL_TANK, PartSlot.STEERING_WHEEL, PartSlot.FRONT_END, PartSlot.REAR_BODY, PartSlot.SEATS)
                    .allMatch(slot -> build().has(slot) && build().part(slot).design() instanceof com.reiko.cars.bikeparts.BikePartDesign)) {
                com.reiko.cars.advancement.CarAdvancements.award(builder, "head_to_tail");
            }
            player.displayClientMessage(Component.translatable("custom.reikocars.ready"), true);
        }
    }

    // ---- rust, and bringing a wreck back ----

    /** How rusty its frame is, 0 to 3 (see {@link Rust}). */
    public int frameRust() {
        return entityData.get(DATA_FRAME_RUST);
    }

    public void setFrameRust(int rust) {
        entityData.set(DATA_FRAME_RUST, (byte) Rust.clamp(rust));
    }

    @Override
    public int rust(@Nullable PartSlot slot) {
        if (slot == null) {
            return frameRust();
        }
        Fitted fitted = build().get(slot);
        // (Terminals that are all over white crust come clean with the same brush.)
        return fitted == null ? Rust.CLEAN : Math.max(fitted.worstRust(), slot == PartSlot.BATTERY && service().has(com.reiko.cars.service.Fault.TERMINALS) ? Rust.SPOTTED : Rust.CLEAN);
    }

    @Override
    public int rustLeft() {
        return build().rusty() + (frameRust() > Rust.CLEAN ? 1 : 0);
    }

    @Override
    @Nullable
    public Component hidden(@Nullable PartSlot slot) {
        PartSlot way = slot == null ? null : covers(slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", way.displayName());
    }

    /** What has to come off, or open, before {@code slot} can be got at; null for nothing. */
    @Nullable
    public PartSlot covers(PartSlot slot) {
        PartSlot way = Assembly.inTheWay(frame(), build(), slot);
        return way == PartSlot.HOOD && open.isOpen(Leaf.Opens.HOOD) ? null : way;
    }

    /** What's on it, but for a hood that's up, for getting at {@code slot}: most of what's bolted to an engine can come off and go on with it like that. */
    private Build reachedBy(PartSlot slot) {
        boolean small = slot == PartSlot.INTAKE || slot == PartSlot.BOOST || slot == PartSlot.IGNITION || slot == PartSlot.ALTERNATOR || slot == PartSlot.CHARGE_PIPES || slot == PartSlot.BLOW_OFF
                || com.reiko.cars.blower.Blowers.DRIVE.contains(slot)
                || slot == PartSlot.HEADERS;
        return small && open.isOpen(Leaf.Opens.HOOD) ? build().without(PartSlot.HOOD) : build();
    }

    @Override
    public boolean brush(@Nullable PartSlot slot, boolean atOnce) {
        if (!atOnce && !brushing.stroke(slot)) {
            return false;
        }
        if (slot == PartSlot.BATTERY && service().has(com.reiko.cars.service.Fault.TERMINALS)) {
            setService(service().withFault(com.reiko.cars.service.Fault.TERMINALS, false));
        }
        int left = atOnce ? Rust.CLEAN : Math.max(Rust.CLEAN, rust(slot) - 1);
        if (slot == null) {
            setFrameRust(left);
        } else {
            setBuild(build().with(slot, build().get(slot).scrubbed(left)));
        }
        return true;
    }

    /** Whoever first puts some work into a wreck has it for their own. */
    @Override
    public void claim(Player player) {
        if (owner() == null && past() == Past.WRECK) {
            setOwner(player);
            player.displayClientMessage(Component.translatable("custom.reikocars.claimed", kindName()), false);
        }
    }

    /** Whether it's a wreck, or was one. */
    public Past past() {
        return Past.byIndex(entityData.get(DATA_PAST));
    }

    public void setPast(Past past) {
        entityData.set(DATA_PAST, (byte) past.ordinal());
    }

    /** The part of a wreck that's most in need of mending, or null if nothing's below half. */
    @Nullable
    public Part worn() {
        Part worst = null;
        for (Part part : Part.WEAR) {
            float left = condition().get(part);
            if (hasPart(part) && left < 0.5F && (worst == null || left < condition().get(worst))) {
                worst = part;
            }
        }
        return worst;
    }

    /** Once a second: a wreck with no rust left, nothing missing and nothing worn out isn't a wreck any more. */
    private void checkRestored() {
        if (past() != Past.WRECK || rustLeft() > 0 || !stats().canRun() || worn() != null) {
            return;
        }
        setPast(Past.RESTORED);
        level().playSound(null, getX(), getY() + 0.6, getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0F, 0.8F);
        if (level() instanceof net.minecraft.server.level.ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.9, getZ(), 40, across() * 0.6, 0.5, across() * 0.6, 0.0);
            if (owner() != null && server.getServer().getPlayerList().getPlayer(owner()) instanceof ServerPlayer restorer) {
                restorer.displayClientMessage(Component.translatable("custom.reikocars.restored"), false);
                com.reiko.cars.advancement.CarAdvancements.award(restorer, "restored");
                com.reiko.cars.advancement.CarAdvancements.reach(restorer, "restored_points", stats().score);
            }
        }
    }

    // ---- its engine's temperature, its battery and its nitrous ----

    /** The engine's temperature, in degrees C. */
    public float heat() {
        return level().isClientSide ? entityData.get(DATA_HEAT) : heat;
    }

    public void setHeat(float degrees) {
        heat = degrees;
        if (Math.abs(entityData.get(DATA_HEAT) - degrees) >= 1.0F) {
            entityData.set(DATA_HEAT, degrees);
        }
    }

    /** How full its radiator is, 0 to 1; and what share of that's antifreeze. */
    public float coolant() {
        return entityData.get(DATA_COOLANT);
    }

    public float antifreeze() {
        return entityData.get(DATA_ANTIFREEZE);
    }

    public void setCoolant(float full, float antifreeze) {
        entityData.set(DATA_COOLANT, Mth.clamp(full, 0.0F, 1.0F));
        entityData.set(DATA_ANTIFREEZE, Mth.clamp(antifreeze, 0.0F, 1.0F));
    }

    public float charge() {
        return level().isClientSide ? entityData.get(DATA_CHARGE) : charge;
    }

    public void setCharge(float share) {
        charge = Mth.clamp(share, 0.0F, 1.0F);
        sync(DATA_CHARGE, charge);
    }

    public float nitrous() {
        return level().isClientSide ? entityData.get(DATA_NITROUS) : nitrous;
    }

    public void setNitrous(float share) {
        nitrous = Mth.clamp(share, 0.0F, 1.0F);
        sync(DATA_NITROUS, nitrous);
    }

    private void sync(EntityDataAccessor<Float> data, float share) {
        float sent = entityData.get(data);
        if (Math.abs(sent - share) >= 0.01F || (share == 0.0F) != (sent == 0.0F) || share == 1.0F && sent != 1.0F) {
            entityData.set(data, share);
        }
    }

    /** Whether nitrous is going into the engine this moment. */
    public boolean isBoosting() {
        return entityData.get(DATA_BOOSTING);
    }

    /** The driver's nitrous key went down, or up. */
    public void holdNitrous(boolean held) {
        nitrousHeld = held && lendsNitrous();
        spraying.hold(nitrousHeld, true);
    }

    /** It went down with no foot on the gas: that's to clear the lines, on a car that can. */
    public void purgeNitrous() {
        nitrousHeld = lendsNitrous();
        spraying.hold(nitrousHeld, false);
    }

    /** Whether whoever's driving may use any: not on a valet key that keeps some of the engine's power from them, as that'd be more of it than it has. */
    public boolean lendsNitrous() {
        return valets().power() >= 1.0;
    }

    /** What its nitrous is doing, if somebody built that. */
    public com.reiko.cars.nitrous.Spraying spraying() {
        return spraying;
    }

    @Override
    protected boolean spinsUp() {
        return spraying.isOwn() && spraying.isSpinning();
    }

    /** For {@link com.reiko.cars.nitrous.Spraying}: all that clients need to know of it, in one, wherever it's asked. */
    public int spray() {
        return entityData.get(DATA_SPRAY);
    }

    public void setSpray(int state) {
        entityData.set(DATA_SPRAY, state);
    }

    /** How much of its power an engine this hot still gives: all of it, until it overheats. */
    private double cooked() {
        return CarsConfig.get(CarsConfig.OVERHEATING) ? 1.0 - 0.45 * Mth.clamp((heat() - boilsAt()) / 14.0, 0.0, 1.0) : 1.0;
    }

    /** An engine that burns fuel needs something in the battery to turn it over and keep its spark going. */
    public boolean isBatteryFlat() {
        return !isElectric() && build().has(PartSlot.BATTERY) && charge() <= 0.0F && CarsConfig.get(CarsConfig.CAR_BATTERIES)
                && !(electricDrive.stats() != null && electricDrive.stats().goesAlone() && electricDrive.reserveFraction() > 0.0F); // (its other one will do)
    }

    // ---- its electric motors, its battery pack, and what goes in where: see ElectricDrive ----

    public ElectricDrive electricDrive() {
        return electricDrive;
    }

    /** For {@link ElectricDrive}: how it's set and what it's doing, all in one, wherever it's asked. */
    public int driveState() {
        return entityData.get(DATA_DRIVE);
    }

    public void setDriveState(int state) {
        entityData.set(DATA_DRIVE, state);
    }

    /** For {@link ElectricDrive}: how full its other pack or tank is, 0 to 1, as clients know it. */
    public float reserveShare() {
        return entityData.get(DATA_RESERVE);
    }

    public void setReserveShare(float share) {
        sync(DATA_RESERVE, share);
    }

    /** Whether it's a hybrid that can be plugged in, with something to plug in to. */
    private boolean plugsIn() {
        HybridStats hybrid = electricDrive.stats();
        return hybrid != null && hybrid.isHybrid() && hybrid.plugs && build().has(PartSlot.CHARGE_PORT);
    }

    /** Whether {@code kind} goes in its second pack or tank, and not the main one. */
    private boolean goesInReserve(FuelType kind) {
        HybridStats hybrid = electricDrive.stats();
        return hybrid != null && (kind == FuelType.ELECTRIC ? plugsIn() : kind == FuelType.GASOLINE && hybrid.isExtended());
    }

    @Override
    public boolean takesFuel(FuelType kind) {
        return super.takesFuel(kind) || goesInReserve(kind);
    }

    @Override
    public double fuelRoom(FuelType kind) {
        return goesInReserve(kind) ? electricDrive.reserveRoom() : super.fuelRoom(kind);
    }

    @Override
    public double addFuel(FuelType kind, double mj) {
        return goesInReserve(kind) ? electricDrive.addReserve(mj) : super.addFuel(kind, mj);
    }

    @Override
    public float fuelFraction(FuelType kind) {
        return goesInReserve(kind) ? electricDrive.reserveFraction() : super.fuelFraction(kind);
    }

    @Override
    public boolean hasFuel() {
        return super.hasFuel() || electricDrive.runsWithoutFuel();
    }

    @Override
    protected boolean idles() {
        return super.idles() && !electricDrive.isSilent();
    }

    @Override
    protected boolean hasExhaustSmoke() {
        return isElectric() ? electricDrive.isExtending() : !electricDrive.isSilent();
    }

    @Override
    protected void recover(double braked) {
        electricDrive.recover(braked);
    }

    @Override
    protected double padsSpared() {
        return electricDrive.spares();
    }

    @Override
    protected double coasts() {
        return electricDrive.coasts();
    }

    /** As fast as what it's plugged in by and what's to be charged both allow. */
    @Override
    public double chargesAt() {
        if (!takesFuel(FuelType.ELECTRIC)) {
            return 0.0;
        }
        CustomPart port = build().part(PartSlot.CHARGE_PORT);
        double takes = !isElectric() ? electricDrive.stats().fill : stats().pack == null ? 0.0 : stats().pack.fill;
        return Math.min(port == null ? NO_PORT : port.stat("fill"), takes) * com.reiko.cars.electric.HomeCharger.eases(fuelFraction(FuelType.ELECTRIC));
    }

    @Override
    public Vec3 plugPoint() {
        float[] face = build().has(PartSlot.CHARGE_PORT) ? layout().zero(PartSlot.CHARGE_PORT) : null;
        return face == null ? super.plugPoint() : PartPicker.toWorld(this, face);
    }

    // ---- what the parts make of it ----

    @Override
    public double topSpeed() {
        return stats().topSpeed * (liftedAxles() == 0 ? 1.0 : 1.02) * cooked() * (electricDrive.isSilent() ? 1.0 : symptoms().speed(heat())) * (!isBoosting() ? 1.0 : spraying.isOwn() ? spraying.faster() : NITROUS_SPEED) * electricDrive.pace();
    }

    @Override
    public double acceleration() {
        return stats().acceleration * cooked() * (electricDrive.isSilent() ? 1.0 : symptoms().power(heat())) * (!isBoosting() ? 1.0 : spraying.isOwn() ? spraying.harder() : NITROUS_PULL) * electricDrive.pull()
                * (level().isClientSide && !gearbox.byHand() && !electricDrive.isSilent() ? stats().engine.surges(revs.rpm(), turbo.spool()) * supply.gives() : 1.0);
    }

    @Override
    public double braking() {
        return stats().braking * (1.0 + open.brakes(displaySpeed()));
    }

    @Override
    public double turnRate() {
        // (Raised or dropped at the wheel, it's as it would be set that high on a dyno.)
        return stats().turnRate * stats().axles.drags(liftedAxles()) * (1.0 - 0.012 * stance.height() / Dial.HEIGHT_STEP);
    }

    @Override
    public double fuelPerBlock() {
        return stats().fuelPerBlock * (liftedAxles() == 0 ? 1.0 : 0.95) * (1.0 + gear.works()) * symptoms().fuel * electricDrive.thirst() * (!isBoosting() ? 1.0 : spraying.isOwn() ? Math.max(1.0, 1.2 * spraying.gives()) : 1.6) * (gearbox.byHand() ? 0.75 + 0.45 * Math.min(1.0, gearbox.revs()) : 1.0); // high gears save fuel
    }

    @Override
    public double baseTank() {
        return stats().tank;
    }

    @Override
    public float fuelFraction() {
        return tankCapacity() <= 0.0 ? 0.0F : super.fuelFraction();
    }

    @Override
    public FuelType fuelType() {
        return stats().fuel;
    }

    @Override
    public boolean offRoad() {
        return stats().rough >= 0.5;
    }

    /** (A snowmobile wants snow.) */
    @Override
    protected double surfaceFactor() {
        if (!carType().isSled()) {
            return super.surfaceFactor();
        }
        if (isControlledByLocalInstance()) {
            skimming.mind(inputForward);
        }
        return skimming.isSkimming() ? 1.0 : skimming.surface();
    }

    @Override
    protected double offRoadSpeed() {
        double rough = CarsConfig.get(CarsConfig.OFF_ROAD_SPEED);
        return rough + (1.0 - rough) * Mth.clamp(stats().rough + 0.02 * stance.height() / Dial.HEIGHT_STEP, 0.0, 1.0);
    }

    /** What most of its tires are (or both of them), for the weather. */
    @Override
    public Upgrades.Tires tireKind() {
        int[] count = new int[Upgrades.Tires.values().length];
        for (int corner = 0; corner < 4; corner++) {
            CustomPart tire = com.reiko.cars.wild.Tracks.underneath(build(), corner);
            if (tire != null) {
                count[kindOf(tire).ordinal()]++;
            }
        }
        for (Upgrades.Tires kind : Upgrades.Tires.values()) {
            if (count[kind.ordinal()] >= Math.min(3, carType().wheels)) {
                return kind;
            }
        }
        return Upgrades.Tires.STOCK;
    }

    /** What {@code tire} is for. */
    static Upgrades.Tires kindOf(CustomPart tire) {
        if (tire.design() instanceof com.reiko.cars.wheels.TireDesign own) {
            return own.kind();
        }
        return switch (tire.id()) {
            case "tire_sport", "tire_slick", "tire_bike_sport", "tire_bike_slick", "tire_quad_slick" -> Upgrades.Tires.SPORT;
            case "tire_winter", "tire_snow", "track_snow", "track_spiked", "tire_quad_studded", "runner_steel", "runner_carbide", "runner_ice", "snowtrack_trail", "snowtrack_powder",
                    "snowtrack_studded", "snowtrack_worn" -> Upgrades.Tires.WINTER;
            case "tire_mud", "tire_all_terrain", "tire_monster", "tire_paddle", "track_rubber", "track_steel", "tire_bike_knobby", "tire_bike_dual_sport",
                    "tire_quad_sand", "tire_quad_mud", "tire_quad_trail", "tire_quad_race" -> Upgrades.Tires.OFF_ROAD;
            default -> Upgrades.Tires.STOCK;
        };
    }

    /** What tires that gain {@code wet} and {@code snow} on ordinary ones hold with where {@code car} is, in the weather there is, as a share. */
    public static double weather(CarEntity car, double wet, double snow, double studs) {
        return weather(RoadWeather.at(car), wet, snow, studs);
    }

    public static double weather(RoadWeather.Condition road, double wet, double snow, double studs) {
        return Math.max(0.3, switch (road) {
            case WET, STORM -> 1.0 + wet;
            case SNOW -> 1.0 + snow * (snow > 0.0 ? 0.35 : 1.0);
            case ICE, BLACK_ICE -> 1.0 + studs + snow * (snow > 0.0 ? 0.35 : 1.0);
            default -> 1.0;
        });
    }

    /** (What the tires grip with on a dry road is in its braking, turning and acceleration already.) */
    @Override
    protected double tireGrip() {
        BuildStats stats = stats();
        return weather(this, stats.wet, stats.snow, stats.studs) * Math.max(0.1, stance.footing()) * (1.0 + open.press(stats.downforce) * Math.min(1.0, sqr(getDeltaMovement().horizontalDistance())));
    }

    private static double sqr(double n) {
        return n * n;
    }

    @Override
    protected double tireWear() {
        return (0.6 + 0.4 * Math.max(0.0, stats().grip)) * stats().wears; // the stickier, the sooner they're gone
    }

    @Override
    protected double engineWear() {
        return build().has(PartSlot.ENGINE) ? stats().engine.wear * (!isBoosting() ? 1.0 : spraying.isOwn() ? 1.0 + 3.0 * Math.max(0.0, spraying.gives() - 1.0) : 3.0) * (electricDrive.isSilent() ? 0.1 : 1.0) : 1.0;
    }

    /** With no valve covers on it, an engine throws its oil out of the top. */
    @Override
    protected double oilWear() {
        Fitted engine = build().get(PartSlot.ENGINE);
        return (engine != null && Engines.leaksOil(engine) ? 6.0 : 1.0) * symptoms().oil * com.reiko.cars.cooling.CoolingSystem.oilWear(build());
    }

    @Override
    public boolean hasPart(Part part) {
        Build build = build();
        return switch (part) {
            case OIL -> build.has(PartSlot.ENGINE) && !isElectric();
            case ENGINE -> build.has(PartSlot.ENGINE);
            case TIRES -> PartSlot.TIRES.stream().anyMatch(build::has) || build.has(PartSlot.TRACK_LEFT) || build.has(PartSlot.TRACK_RIGHT);
            case BRAKES -> PartSlot.BRAKES.stream().anyMatch(build::has);
            case GLASS -> build.has(PartSlot.WINDSHIELD);
            case LIGHTS -> build.has(PartSlot.HEADLIGHTS) || build.has(PartSlot.TAILLIGHTS);
            default -> true;
        };
    }

    @Override
    public int seatCount() {
        CustomPart seat = build().part(PartSlot.SEATS);
        return seat == null || frame().isHalf() ? 0 : seat.stat("solo") > 0.0F ? 1 : hips().size();
    }

    /** Everyone's hips, and how far they're laid back: with nothing over their heads, there's no need for that. */
    private List<float[]> hips() {
        Layout layout = layout();
        if (hips == null || hipsFor != layout) {
            hips = Room.seats(frame(), build(), layout.covered ? frame().seats : frame().upright);
            hipsFor = layout;
        }
        return hips;
    }

    private List<float[]> hips;
    private Layout hipsFor;

    /** Where the hips of whoever's in seat {@code index} are, in the layout's pixels, or null without a seat. */
    @Nullable
    public float[] hips(int index) {
        List<float[]> seats = hips();
        return index < 0 || index >= seats.size() ? null : seats.get(index);
    }

    /** (A booth in the back has two benches, and one of them faces the other.) */
    @Override
    protected float seatTurn(Entity passenger) {
        List<float[]> seats = hips();
        int seat = seatOf(passenger);
        return seat > 0 && seat < seats.size() && seats.get(seat).length > 4 && seats.get(seat)[4] > 0.0F ? 180.0F : 0.0F;
    }

    /** How far a seated player's eyes are above their hips, in pixels. */
    private static final float EYES = Bodywork.EYES;

    /**
     * How much of the thickness of their outside arm there's room for between whoever's in seat {@code index} and the door, all of it being 1;
     * less than nothing if that's their right arm.
     */
    public float elbowRoom(int index) {
        if (frame().toy != null) {
            return 1.0F; // (there they tuck it in instead: see RiderPose)
        }
        List<float[]> seats = hips();
        float x = seats.isEmpty() ? 0.0F : seats.get(Mth.clamp(index, 0, seats.size() - 1))[0];
        // A player's drawn at 15/16 of the size they're made; their arms start 5 pixels out, and are 3 more across from there.
        float room = Mth.clamp(((frame().width - 0.6F - Math.abs(x)) / 0.9375F - 5.0F) / 3.0F, 0.3F, 1.0F);
        return x == 0.0F ? 1.0F : x < 0.0F ? room : -room;
    }

    /** How much of the length of their legs there's room for ahead of whoever's in seat {@code index}, all of it being 1: under a low roof they slide forward. */
    public float legRoom(int index) {
        float back = laidBack(index);
        if (back == 0.0F) {
            return 1.0F;
        }
        List<float[]> seats = hips();
        float hips = seats.get(Mth.clamp(index, 0, seats.size() - 1))[2];
        float ahead = frame().cowl + 1.0F;
        for (float[] seat : seats) {
            if (seat[2] < hips - 1.0F) {
                ahead = Math.max(ahead, seat[2] + 3.0F); // (the back of the seat in front)
            }
        }
        // Sitting, their legs point 9 degrees down and 18 out; they're 11.25 pixels long, and lie back with the rest of them.
        float reach = 11.25F * Mth.cos((back - 9.0F) * Mth.DEG_TO_RAD) * 0.95F;
        return Mth.clamp((hips - ahead) / reach, 0.4F, 1.0F);
    }

    /** How far under a seated player's eyes their neck is, in blocks: that's what they lie back from, with their head level. */
    public static final float TO_NECK = (Bodywork.EYES - Bodywork.NECK) / 16.0F;

    /** How far back whoever's in seat {@code index} is lying, in degrees: only under a low roof, or one that's been lowered. */
    public float laidBack(int index) {
        List<float[]> seats = hips();
        if (seats.isEmpty()) {
            return 0.0F;
        }
        float[] hips = seats.get(Mth.clamp(index, 0, seats.size() - 1));
        return hips.length > 3 ? hips[3] : 0.0F;
    }

    @Override
    public Vec3 seatOffset(int index) {
        List<float[]> seats = hips();
        if (seats.isEmpty()) {
            return Vec3.ZERO; // (only half a car)
        }
        float[] hips = seats.get(Mth.clamp(index, 0, seats.size() - 1));
        // Their eyes go where the car leaning over puts them, as they do the looking out; they're drawn leaning from there.
        float back = laidBack(index) * Mth.DEG_TO_RAD;
        float neck = Bodywork.NECK;
        Vec3 at = stance().move(hips[0], hips[1] + layout().rise(hips[2]) + neck * Mth.cos(back) + EYES - neck, hips[2] + neck * Mth.sin(back), 1.0F);
        // A seated player hangs 1.65 pixels below where they're attached.
        Vec3 seat = new Vec3(-at.x / 16.0, (at.y - EYES - 1.65) / 16.0, -at.z / 16.0);
        return ride != null && ride.isRiding() ? ride.move(seat.add(0.0, EYES / 16.0, 0.0)).subtract(0.0, EYES / 16.0, 0.0) : seat;
    }

    @Override
    public int storageRows() {
        return stats().storageRows;
    }

    @Override
    public String storageKey() {
        if (carType().isBike()) {
            CustomPart bags = build().part(PartSlot.ROOF_EXTRA);
            return switch (bags == null ? "" : bags.id()) {
                case "bags_top_box" -> "container.reikocars.top_box";
                case "bags_bedroll" -> "container.reikocars.duffel";
                default -> "container.reikocars.saddlebags";
            };
        }
        if (carType().isToy()) {
            CustomPart rack = build().part(PartSlot.ROOF_EXTRA);
            return switch (rack == null ? "" : rack.id()) {
                case "cargo_box" -> "container.reikocars.cargo_box";
                case "cargo_cooler" -> "container.reikocars.cooler";
                default -> "container.reikocars.cargo_racks";
            };
        }
        if (carType().isFarmFrame()) {
            return carType() == CarType.COMBINE_FRAME ? "container.reikocars.grain_tank" : "container.reikocars.grass_catcher";
        }
        CustomPart rear = build().part(PartSlot.REAR_BODY);
        return switch (rear == null ? "" : rear.id()) {
            case "rear_bed", "rear_flatbed" -> "container.reikocars.truck_bed";
            case "rear_wagon", "rear_panel" -> "container.reikocars.cargo_area";
            case "rear_pumper", "rear_ambulance", "rear_wrecker" -> "container.reikocars.lockers";
            case "", "rear_tube" -> "container.reikocars.roof_rack";
            default -> "container.reikocars.trunk";
        };
    }

    @Override
    public double wheelRadius() {
        return frame().frontWheel / 16.0;
    }

    @Override
    public double mass() {
        return stats().mass;
    }

    @Override
    public boolean hasTowBall() {
        if (carType().isFarmFrame()) {
            return build().has(PartSlot.TOW_GEAR);
        }
        return stats().towBall || hasGear("ball");
    }

    @Override
    protected double towedSpeed() {
        return 0.84 + 0.16 * carries();
    }

    @Override
    protected double towedAcceleration() {
        return 0.6 + 0.4 * carries();
    }

    @Override
    public Vec3 hitchOffset() {
        return hitchOffset(trailer() != null ? trailer().trailerType() : TrailerType.CAMPER);
    }

    /** How well it carries and pulls, on the axles it has on the road. */
    private double carries() {
        int lifted = liftedAxles();
        return lifted == 0 ? stats().carry : Math.max(0.0, stats().carry - stats().axles.lifted("carry", lifted));
    }

    // ---- axles past the second, and steering with all of them: see the axles package ----

    /** On a client, how its wheels are turned and have rolled; null for a car that has no more than four, and steers with two. */
    @Nullable
    private com.reiko.cars.axles.Wheels wheels;

    @Nullable
    public com.reiko.cars.axles.Wheels wheels() {
        return wheels;
    }

    /** Which of its axles past the second are up off the road, one bit each. */
    public int liftedAxles() {
        return entityData.get(DATA_AXLES) >> 3 & stats().axles.lifts();
    }

    @Override
    public com.reiko.cars.axles.SteerMode steerMode() {
        com.reiko.cars.axles.SteerMode mode = com.reiko.cars.axles.SteerMode.of(entityData.get(DATA_AXLES) & 7);
        return mode == com.reiko.cars.axles.SteerMode.ROAD || hasWheel() || drivesItself() || whyNot(mode) != null ? com.reiko.cars.axles.SteerMode.ROAD : mode;
    }

    @Override
    protected double allTurn() {
        return stats().axles.crabs(liftedAxles());
    }

    @Override
    protected double circles(double pace) {
        return stats().axles.circles(pace, liftedAxles());
    }

    /** What keeps its wheels from turning as they do in {@code mode}, in words; or null if nothing does. */
    @Nullable
    private Component whyNot(com.reiko.cars.axles.SteerMode mode) {
        com.reiko.cars.axles.Axles axles = stats().axles;
        if (!axles.has(mode)) {
            return Component.translatable("axles.reikocars.cannot");
        }
        if (mode.isOnTheSpot() && (trailer() != null || towed() != null)) {
            return Component.translatable("axles.reikocars.towing", mode.displayName());
        }
        CustomPart stops = axles.stops(mode, liftedAxles());
        return stops == null ? null : Component.translatable(stops.stat("lifts") > 0.0F ? "axles.reikocars.stops_lift" : "axles.reikocars.stops", stops.displayName(), mode.displayName());
    }

    /** Its driver wants its wheels to turn some other way: whichever's next that they can. */
    public void nextSteerMode(net.minecraft.server.level.ServerPlayer driver) {
        if (!stats().axles.hasModes()) {
            driver.displayClientMessage(Component.translatable("axles.reikocars.cannot"), true);
            return;
        }
        int count = com.reiko.cars.axles.SteerMode.values().length;
        int now = entityData.get(DATA_AXLES) & 7;
        Component why = null;
        for (int i = 1; i <= count; i++) {
            com.reiko.cars.axles.SteerMode mode = com.reiko.cars.axles.SteerMode.of((now + i) % count);
            if (!stats().axles.has(mode)) {
                continue;
            }
            Component not = mode.isOnTheSpot() && pace() > com.reiko.cars.axles.SteerMode.STILL ? Component.translatable("axles.reikocars.stop_first", mode.displayName()) : whyNot(mode);
            if (not == null) {
                setSteerMode(mode);
                Component text = Component.translatable("axles.reikocars.mode." + mode.id() + ".on");
                driver.displayClientMessage(why == null ? text : Component.translatable("axles.reikocars.skipped", text, why), true);
                level().playSound(null, this, net.minecraft.sounds.SoundEvents.PISTON_EXTEND, net.minecraft.sounds.SoundSource.PLAYERS, 0.25F, mode.isOnTheSpot() ? 1.5F : 1.8F);
                if (mode == com.reiko.cars.axles.SteerMode.CRAB) {
                    com.reiko.cars.advancement.CarAdvancements.award(driver, "crab_walk");
                } else if (mode == com.reiko.cars.axles.SteerMode.SIDEWAYS) {
                    com.reiko.cars.advancement.CarAdvancements.award(driver, "drive_sideways");
                }
                return;
            }
            why = why == null ? not : why;
        }
    }

    public void setSteerMode(com.reiko.cars.axles.SteerMode mode) {
        entityData.set(DATA_AXLES, (byte) (entityData.get(DATA_AXLES) & ~7 | mode.ordinal()));
    }

    /** Picks its lift axles up off the road, or puts them back down. */
    public void liftAxles(@Nullable net.minecraft.server.level.ServerPlayer driver) {
        int lifts = stats().axles.lifts();
        if (lifts == 0) {
            if (driver != null) {
                driver.displayClientMessage(Component.translatable("axles.reikocars.no_lift"), true);
            }
            return;
        }
        boolean up = liftedAxles() == 0;
        entityData.set(DATA_AXLES, (byte) (entityData.get(DATA_AXLES) & 7 | (up ? lifts << 3 : 0)));
        level().playSound(null, this, net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.PLAYERS, 0.35F, up ? 1.6F : 0.7F);
        if (driver != null) {
            driver.displayClientMessage(Component.translatable(up ? "axles.reikocars.lifted" : "axles.reikocars.lowered"), true);
            if (up) {
                com.reiko.cars.advancement.CarAdvancements.award(driver, "lift_axle");
            }
        }
    }

    /** (The long ones turn about their back wheels, so what's on a rig's fifth wheel follows it round instead of being flung out.) */
    @Override
    public double pivotBack() {
        if (carType() == CarType.COMBINE_FRAME) {
            return frame().frontAxle / 16.0; // (it steers with its back wheels, about the front ones: less than nothing)
        }
        return carType().isHeavyFrame() ? Math.max(0.0, frame().rearAxle / 16.0) : 0.0;
    }

    @Override
    protected boolean engineBehind() {
        return frame().rearEngine || frame().turned || carType().isToy() && frame().toy == FrameKind.Toy.KART || carType() == CarType.COMBINE_FRAME;
    }

    /** (A ball in a receiver sits further out than a hauler's own.) */
    @Override
    public Vec3 hitchOffset(TrailerType trailer) {
        if (carType().isFarmFrame()) {
            // (A drawbar sticks out behind; what's on a hitch's arms sits right up against it.)
            float k = frame().farmScale();
            float out = trailer.isCarried() ? frame().tail + 9.0F * k - 2.4F : frame().tail + 3.6F * k;
            return new Vec3(0.0, trailer.couplerHeight(), -out / 16.0);
        }
        if (trailer.isImplement()) {
            return new Vec3(0.0, trailer.couplerHeight(), -(frame().tail + 4.0F) / 16.0);
        }
        if (trailer.isSemiTrailer() && hasGear("fifth")) {
            return new Vec3(0.0, trailer.couplerHeight(), -frame().places("fifth_wheel").getFirst().z() / 16.0);
        }
        float back = frame().tail + (frame().rearType.isHaulerFrame() && !hasGear("ball") ? 2.8F : 4.0F);
        return new Vec3(0.0, TrailerType.BALL_HEIGHT / 16.0, -back / 16.0);
    }

    /** Whether what it has for towing is (or has) a {@code kind}: a {@code ball}, a {@code strap}, a {@code hoist} or a {@code fifth} wheel. */
    public boolean hasGear(String kind) {
        CustomPart gear = build().part(PartSlot.TOW_GEAR);
        return gear != null && gear.stat(kind) > 0.0F;
    }

    @Override
    public boolean canTowTrailers() {
        if (carType().isFarmFrame()) {
            return build().has(PartSlot.TOW_GEAR);
        }
        return hasTowBall() || hasGear("fifth");
    }

    @Override
    public boolean isTractor() {
        return hasGear("fifth") && (frame().rearType.isHaulerFrame() || frame().rearType.isRigFrame());
    }

    /** (A rig with a bus's cabin is for a crew, and pulls trailers.) */
    @Override
    public boolean runsRoutes() {
        return super.runsRoutes() && !frame().rearType.isRigFrame();
    }

    @Override
    public boolean takesFares() {
        return super.takesFares() && !frame().rearType.isRigFrame();
    }

    /** Whether it's a big rig or a bus that somebody's drawn. */
    public boolean isDrawnHeavy() {
        return frame().form.design() != null && carType().isHeavyFrame();
    }

    /** With a fifth wheel, a pickup pulls a gooseneck, and a heavy hauler or a rig anything there is. */
    @Override
    public boolean canTow(TrailerType trailer) {
        if (carType().isFarmFrame()) {
            return build().has(PartSlot.TOW_GEAR) && (trailer.isCarried() ? hasGear("arms") : !trailer.isSemiTrailer());
        }
        if (trailer.isImplement()) {
            return false;
        }
        return trailer.isSemiTrailer() ? hasGear("fifth") && (trailer == TrailerType.GOOSENECK_TRAILER_FRAME || frame().rearType.isHaulerFrame() || frame().rearType.isRigFrame()) : hasTowBall();
    }

    /** Where its smoke comes out: the end of each exhaust pipe, whether it's a stack or under the bumper. */
    @Override
    public List<Vec3> exhaustStacks() {
        Layout layout = layout();
        if (pipes == null || pipesFor != layout) {
            pipes = layout.pipes().stream().map(end -> new Vec3(-end[0] / 16.0, end[1] / 16.0, -end[2] / 16.0)).toList();
            pipesFor = layout;
        }
        return pipes;
    }

    /** (A wild camshaft lopes: it hunts up and down, ticking over, and smooths out as it gets going.) */
    @Override
    public float enginePitch() {
        double lope = stats().engine.lope * (1.0 - Math.min(1.0, enginePace() * 4.0));
        double rough = symptoms().shake(heat()) * (1.0 - 0.7 * Math.min(1.0, enginePace() * 2.0)); // (nor does one that's short of a cylinder run evenly)
        return stats().pitch * (lope <= 0.0 && rough <= 0.0 ? 1.0F : (float) (1.0 + 0.22 * lope * Math.sin(tickCount * 1.7) * Math.sin(tickCount * 0.53)
                + 0.09 * rough * Math.sin(tickCount * 2.3) * Math.sin(tickCount * 0.41)));
    }

    @Override
    public float engineVolume() {
        return note().loudness;
    }

    // ---- what it sounds like ----

    private boolean sounds(int flag) {
        return (entityData.get(DATA_SOUND) & flag) != 0;
    }

    private void setSounds(int flag, boolean on) {
        byte flags = entityData.get(DATA_SOUND);
        entityData.set(DATA_SOUND, (byte) (on ? flags | flag : flags & ~flag));
    }

    /** What its engine sounds like now, with the valve in its muffler as it is. */
    public ExhaustNote note() {
        return isValveOpen() ? stats().openNote : stats().note(MufflerPipes.burnt(build(), service()));
    }

    private com.reiko.cars.sound.EngineVoice voice;
    private com.reiko.cars.sound.EngineVoice voiceOf;
    private com.reiko.cars.service.Symptoms voiceWith;

    /** What its engine sounds like, by the beat: short of a few of them, if there's something wrong with it. Null if it's electric. */
    @Nullable
    public com.reiko.cars.sound.EngineVoice voice() {
        com.reiko.cars.sound.EngineVoice whole = note().voice;
        if (whole != voiceOf || voiceWith != symptoms()) {
            voiceOf = whole;
            voiceWith = symptoms();
            voice = whole == null ? null : whole.missing(voiceWith.missing());
        }
        return voice;
    }

    /** Whether there's a valve in its exhaust to open. */
    public boolean hasValve() {
        return stats().openNote != stats().note;
    }

    public boolean isValveOpen() {
        return sounds(VALVE_OPEN) && hasValve();
    }

    /** Opens the valve in its exhaust, or shuts it. */
    public void turnValve(ServerPlayer player) {
        if (!hasValve()) {
            player.displayClientMessage(Component.translatable("custom.reikocars.no_valve"), true);
            return;
        }
        boolean open = !isValveOpen();
        setSounds(VALVE_OPEN, open);
        player.displayClientMessage(Component.translatable(open ? "custom.reikocars.valve_open" : "custom.reikocars.valve_shut", note().decibels()), true);
        Vec3 at = partPosition(PartSlot.MUFFLER);
        level().playSound(null, at.x, at.y, at.z, SoundEvents.COPPER_TRAPDOOR_OPEN, SoundSource.NEUTRAL, 0.5F, open ? 1.6F : 1.2F);
    }

    /** Whether its driver's blipping the throttle, standing still. */
    public boolean isRevving() {
        return sounds(REVVING) && isEngineRunning() && !isElectric();
    }

    /** From the driver: the throttle goes down, or up. */
    public void setRevving(ServerPlayer player, boolean on) {
        on &= isEngineRunning() && !isElectric() && !isOnDyno() && !isMoving();
        if (on && !sounds(REVVING) && note().loudness >= LOUD) {
            com.reiko.cars.advancement.CarAdvancements.award(player, "loud_exhaust");
        }
        setSounds(REVVING, on);
    }

    /** What it takes for people to come to their windows. */
    private static final float LOUD = 1.8F;

    /** How fast its engine's turning, as near as anyone can tell from the outside. (On a client.) */
    public com.reiko.cars.sound.Revs revs() {
        return revs;
    }

    /** How its engine's moving on its mounts. (On a client.) */
    public EngineRock engineRock() {
        return rock;
    }

    /** An engine with twice as many cylinders runs that much more evenly; a rotary hardly shakes at all. */
    private void rockEngine() {
        EnginePower engine = stats().engine;
        CustomPart block = build().part(PartSlot.ENGINE);
        float cylinders = block == null ? 0.0F : block.stat("cylinders");
        float smooth = block != null && Engines.isRotary(block) ? 0.8F : cylinders >= 10.0F ? 0.7F : cylinders == 6.0F || block != null && Engines.family(block).equals("i8") ? 0.4F : cylinders >= 8.0F ? 0.15F : 0.0F;
        rock.tick(isEngineRunning() && !isElectric(), revs.rpm(), engine.idle, engine.redline, (float) engine.lope, smooth);
    }

    /** On its own driver's client: whether there's a foot on the gas, or something else that sees to that. */
    public boolean isOnThrottle() {
        return stats().spray == null || (gearbox.byHand() ? gearbox.isGasDown() : assists.hasWheel() ? revs.pedal() > 0.3 : inputForward);
    }

    /** Its turbo spins up with the pedal, or down without it. (Its own driver's client knows how far down that is; the rest go by how it sounds.) */
    private void spinTurbo(boolean own) {
        double down = isOnDyno() ? 1.0 : gearbox.byHand() ? gearbox.isGasDown() ? 1.0 : 0.0 : own && !assists.hasWheel() && Math.abs(displaySpeed()) > 0.02 ? inputForward ? 1.0 : 0.0 : revs.pedal();
        for (int i = 0; i < (isBoosting() && spraying.isOwn() ? 2 : 1); i++) { // (there's twice as much coming down the exhaust with nitrous in it, and a turbo's awake in half the time)
            if (turbo.turn(revs.rpm(), down, isEngineRunning() && !electricDrive.isSilent())) {
                spit(ParticleTypes.FLAME, 0.16);
            }
        }
        blower.turn(revs.rpm(), down, isEngineRunning() && !electricDrive.isSilent());
        circuit.turn(revs.rpm(), isEngineRunning() && !electricDrive.isSilent());
        if (own) {
            supply.turn(down, isEngineRunning() && !electricDrive.isSilent());
        }
    }

    /** What its supercharger's doing, if it's one that's been built by hand. */
    public com.reiko.cars.blower.Driven blower() {
        return blower;
    }

    /** What goes round in its radiator, and what goes round behind it. */
    public com.reiko.cars.cooling.Circuit circuit() {
        return circuit;
    }

    /** The heat that what's in its radiator boils at, and the heat at which it's getting there: more with a cap on it that holds more. */
    public float boilsAt() {
        return com.reiko.cars.cooling.CoolingSystem.boilsAt(build());
    }

    public float hotAt() {
        return boilsAt() - (OVERHEATED - HOT);
    }

    /** How it's getting on for fuel. */
    public com.reiko.cars.fuel.Supply supply() {
        return supply;
    }

    /** What its turbo's doing. */
    public com.reiko.cars.turbo.Blown turbo() {
        return turbo;
    }

    private void turnEngine() {
        EnginePower engine = stats().engine;
        if (electricDrive.isSilent()) {
            revs.set(0.0, false); // stopped, for as long as nobody needs it
            return;
        }
        if (!isEngineRunning() || isElectric() || engine.redline <= 0.0) {
            revs.set(engine.idle, false);
            return;
        }
        double eager = Mth.clamp(engine.peakRpm / 6000.0, 0.6, 1.6);
        boolean blips = isRevving();
        if (isOnDyno()) {
            revs.set(Math.max(engine.idle, entityData.get(DATA_DYNO) * engine.redline), true);
        } else if (gearbox.byHand() && !(blips && Math.abs(displaySpeed()) < 0.02)) {
            revs.set(Math.max(engine.idle * 0.7, gearbox.revs() * engine.redline), gearbox.isGasDown());
        } else {
            revs.tick(new com.reiko.cars.sound.Revs.Car(engine.idle, engine.redline, stats().ratios, Math.max(0.1, topGear()), eager, stats().box.steps()), displaySpeed(), blips);
        }
    }

    // ---- its sound system ----

    /** Whether it's being shown off: its trunk open, its subwoofer up out of it, and its radio playing whether or not anyone's in it. */
    public boolean isShowing() {
        return sounds(SHOWING) && hasSomethingToShow();
    }

    /** Whether there's anything in its trunk worth opening it for: a subwoofer, or a rack of pumps. */
    public boolean hasSomethingToShow() {
        return build().has(PartSlot.SUBWOOFER) || build().has(PartSlot.PUMPS);
    }

    @Override
    public boolean playsToNobody() {
        return isShowing() && build().has(PartSlot.SUBWOOFER);
    }

    @Override
    public boolean hasTrunk() {
        return super.hasTrunk() || hasSomethingToShow() || open.hasBackDoor();
    }

    @Override
    @Nullable
    public Component openTrunk(ServerPlayer player, double away) {
        if (!hasSomethingToShow() && !open.hasBackDoor() || isShutTo(player)) {
            return super.openTrunk(player, away);
        }
        if (hasSomethingToShow()) {
            setShowing(player, !isShowing());
        } else {
            open.backByKey(player);
        }
        return null;
    }

    /** Opens it up to be looked at and listened to, or puts it all away. Whether anything came of it. */
    public boolean setShowing(ServerPlayer player, boolean on) {
        if (on == isShowing()) {
            return false;
        }
        boolean plays = build().has(PartSlot.SUBWOOFER);
        Component no = !on ? null : !hasSomethingToShow() ? Component.translatable("custom.reikocars.no_show")
                : isMoving() || isPassenger() || isOnDyno() ? Component.translatable("custom.reikocars.show_moving")
                : plays && !hasCurrent() ? Component.translatable("custom.reikocars.show_flat") : null;
        if (no != null) {
            player.displayClientMessage(no, true);
            return false;
        }
        show(on);
        if (on && plays) {
            int radio = radioState();
            if (!CarRadio.on(radio)) {
                setRadioState(CarRadio.pack(true, CarRadio.source(radio), Math.max(1, CarRadio.volume(radio)), CarRadio.bass(radio)));
                restartRadio();
            }
            com.reiko.cars.advancement.CarAdvancements.award(player, "show_off");
            if (decibels() >= DEAFENING) {
                com.reiko.cars.advancement.CarAdvancements.award(player, "loudest_system");
            }
        }
        return true;
    }

    private void show(boolean on) {
        setSounds(SHOWING, on);
        Vec3 at = partPosition(build().has(PartSlot.SUBWOOFER) ? PartSlot.SUBWOOFER : PartSlot.PUMPS);
        level().playSound(null, at.x, at.y, at.z, on ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.NEUTRAL, 0.5F, 0.7F);
        level().playSound(null, at.x, at.y, at.z, ModSounds.HYDRAULIC.get(), SoundSource.NEUTRAL, 0.35F, on ? 1.3F : 1.1F);
    }

    /** What a meter on the driver's seat would say now, with its radio turned to what it is. */
    public int decibels() {
        int radio = radioState();
        return CarRadio.on(radio) ? stats().sound.decibels(CarRadio.volume(radio), CarRadio.bass(radio)) : 0;
    }

    /** How loud a sound system has to be to be talked about, and to shake other people's cars awake. */
    private static final int DEAFENING = 140;
    private static final int RATTLES = 128;

    /** Runs its sound system for a tick, on the server, having gone {@code blocks} in it. */
    private void playSystem(double blocks) {
        if (sounds(SHOWING) && (!hasSomethingToShow() || blocks > 0.04 || isPassenger() || isOnDyno() || build().has(PartSlot.SUBWOOFER) && !CarRadio.on(radioState()))) {
            show(false);
        }
        SoundSystem sound = stats().sound;
        if (!sound.isFitted() || !CarRadio.on(radioState()) || !isShowing() && !(getPassengers().stream().anyMatch(rider -> rider instanceof Player))) {
            return;
        }
        double turned = CarRadio.volume(radioState()) / (double) CarRadio.MAX_VOLUME;
        double current = sound.current * (0.1 + 0.9 * turned * turned) * (isElectric() ? 1.0 : 100.0 / Math.max(50.0, stats().battery));
        if (current > 0.0 && !draw(current)) {
            setRadioState(radioState() & ~0x100); // that's the battery all but gone: it keeps what it takes to start
            if (sounds(SHOWING)) {
                show(false);
            }
            tell(Component.translatable("custom.reikocars.show_flat"));
            return;
        }
        if (tickCount % 20 == 0 && sound.hasBass() && turned > 0.0) {
            level().gameEvent(net.minecraft.world.level.gameevent.GameEvent.NOTE_BLOCK_PLAY, position(), net.minecraft.world.level.gameevent.GameEvent.Context.of(this));
            int loud = decibels();
            if (loud >= RATTLES && CarsConfig.get(CarsConfig.BASS_ALARMS)) {
                double reach = 3.0 + (loud - RATTLES) * 0.4;
                for (CarEntity car : level().getEntitiesOfClass(CarEntity.class, getBoundingBox().inflate(reach), car -> car != this && car.isLocked())) {
                    if (random.nextInt(6) == 0) {
                        com.reiko.cars.car.CarSignals.rattleAlarm(car);
                    }
                }
            }
        }
    }

    /** On a client: how far open its trunk is, 0 to 1. */
    public float trunkOpen(float partialTick) {
        return openings().of(Leaf.Opens.TRUNK, partialTick);
    }

    @Override
    public float hornPitch() {
        if (build().has(PartSlot.ROOF_EXTRA, "roofext_horns")) {
            return 0.55F;
        }
        CustomPart roof = build().part(PartSlot.ROOF_EXTRA);
        if (roof != null && roof.stat("horn") > 0.0F) {
            return roof.stat("horn") > 1.0F ? 0.5F : 0.6F;
        }
        return switch (carType()) {
            case MICRO_FRAME -> 1.4F;
            case TRIKE_FRAME -> 1.3F;
            case BUGGY_FRAME, COMPACT_FRAME -> 1.2F;
            case SPORT_FRAME, ROADSTER_FRAME -> 1.12F;
            case CRUISER_FRAME, LIMO_FRAME, HOT_ROD_FRAME, HIGHBOY_FRAME, LOWRIDER_FRAME -> 0.9F;
            case PICKUP_FRAME, VAN_FRAME, OFF_ROAD_FRAME -> 0.85F;
            case HAULER_FRAME, MULTI_AXLE_FRAME -> 0.7F;
            case MONSTER_FRAME -> 0.62F;
            case SCHOOL_BUS_FRAME, COACH_FRAME -> 0.6F;
            case DAY_CAB_FRAME, LONG_NOSE_FRAME, CABOVER_FRAME -> 0.57F;
            case CHOPPER_FRAME, TOURER_FRAME -> 1.05F;
            case MINI_BIKE_FRAME, YARD_KART_FRAME -> 1.7F;
            case KART_FRAME -> 1.9F;
            case CROSSKART_FRAME, SLED_FRAME, MOUNTAIN_SLED_FRAME, QUAD_FRAME -> 1.4F;
            case SANDRAIL_FRAME, BEACH_BUGGY_FRAME, UTILITY_QUAD_FRAME -> 1.2F;
            default -> carType().isBike() ? 1.3F : 1.0F;
        };
    }

    /** (A locomotive's can be heard from the next town.) */
    @Override
    protected float hornVolume() {
        CustomPart roof = build().part(PartSlot.ROOF_EXTRA);
        return roof == null || roof.stat("horn") <= 0.0F ? super.hornVolume() : roof.stat("horn") > 1.0F ? 8.0F : 4.0F;
    }

    /** (Trumpets on the roof blow by themselves, on air: they need no wiring.) */
    @Nullable
    @Override
    protected net.minecraft.sounds.SoundEvent otherHorn() {
        CustomPart roof = build().part(PartSlot.ROOF_EXTRA);
        return roof == null || roof.stat("horn") <= 0.0F ? null : roof.stat("horn") > 1.0F ? ModSounds.HORN_TRAIN_BLAST.get() : ModSounds.HORN_AIR_BLAST.get();
    }

    @Override
    public boolean openTop() {
        return open.isTopDown();
    }

    // ---- the weather ----

    @Override
    public boolean hasWipers() {
        return !carType().isLittle() && build().has(PartSlot.WINDSHIELD);
    }

    @Override
    public boolean hasCab() {
        return hasWipers() && build().has(PartSlot.ROOF) && !openTop() && (!carType().isFarmFrame() || build().part(PartSlot.ROOF).stat("cab") > 0.0F);
    }

    @Override
    public boolean hasWindshield() {
        return !carType().isBike() && build().has(PartSlot.WINDSHIELD);
    }

    /** (Through where a door's missing, or open, or the top's down.) */
    @Override
    public float airy() {
        if (openTop() || carType().isLittle() || !build().has(PartSlot.ROOF) || carType().isFarmFrame() && !hasCab()) {
            return 1.0F;
        }
        float airy = 0.0F;
        for (PartSlot door : PartSlot.DOORS) {
            airy += frame().has(door) && !build().has(door) ? 0.4F : 0.0F;
        }
        for (int door = 0; door < 4; door++) {
            airy += open.isOpen(Leaf.Opens.ALL[door]) ? 0.4F : 0.0F;
        }
        return Math.min(1.0F, airy);
    }

    @Override
    public com.reiko.cars.climate.ClimateUnit climateUnit() {
        return carType().isLittle() ? com.reiko.cars.climate.ClimateUnit.NONE : com.reiko.cars.climate.ClimateUnit.of(build());
    }

    @Override
    public float wiperReach() {
        CustomPart wipers = build().part(PartSlot.WIPERS);
        return wipers == null ? 1.0F : wipers.stat("sweep", 1.0F);
    }

    @Override
    public float wiperBite() {
        CustomPart wipers = build().part(PartSlot.WIPERS);
        return wipers == null ? 0.0F : wipers.stat("ice");
    }

    // ---- its doors, its top, headlights that hide and a wing that moves ----

    @Override
    public OpenState openings() {
        return open;
    }

    int openFlags() {
        return entityData.get(DATA_OPEN);
    }

    void setOpenFlags(int flags) {
        entityData.set(DATA_OPEN, flags);
    }

    /** From outside, somebody opens or shuts what's in {@code slot}. */
    void openPart(ServerPlayer player, PartSlot slot) {
        if (!canBeUsedBy(player)) {
            player.displayClientMessage(Component.translatable("car.reikocars.not_yours", ownerName()), true);
        } else if (!isOnDyno()) {
            open.use(player, slot);
        }
    }

    @Override
    protected boolean showsHeadlights() {
        return open.isLightUp();
    }

    @Override
    protected double crashShare() {
        return stats().crashShare;
    }

    @Override
    protected double crashShare(double angle) {
        return stats().crashShare(angle);
    }

    // ---- whether it goes ----

    @Override
    public boolean canRun() {
        return stats().canRun() && !isBatteryFlat() && symptoms().runs(heat()) && (security == null || !security.isCut()) && !trip.isFlooded();
    }

    @Override
    protected Component cantRunMessage() {
        List<BuildStats.Problem> problems = stats().problems;
        if (problems.isEmpty()) {
            if (trip.isFlooded()) {
                return Component.translatable("expedition.reikocars.water.drowned");
            }
            return Component.translatable(security.isCut() ? "security.reikocars.cut_off" : isBatteryFlat() ? "custom.reikocars.flat_battery" : symptoms().isTooCold(heat()) ? "service.reikocars.too_cold" : "service.reikocars.no_spark");
        }
        return BuildStats.message(problems);
    }

    /** An empty frame's called what its item is; with anything on it, it's somebody's custom car. */
    @Override
    public Component kindName() {
        return kindName(carType(), build(), past());
    }

    /** What a car like that is called: after both of the cars it's been made out of, if it has. */
    public static Component kindName(CarType type, Build build, Past past) {
        Metalwork.Form form = build.work().form();
        if (build.isEmpty() && form.isUncut()) {
            return form.design() != null ? form.design().displayName() : Component.translatable("item.reikocars." + type.id());
        }
        Component name = form.half() != Metalwork.Half.WHOLE ? Component.translatable("custom.reikocars.weld.half_" + form.half().getSerializedName(), shortName(form.design(), type))
                : form.rear() != null ? Component.translatable("custom.reikocars.weld.two_halves", shortName(form.design(), type), shortName(form.rearDesign(), form.rear()))
                : form.design() != null ? form.design().name.isEmpty() ? Component.translatable("chassis.reikocars." + (form.design().isBike() ? "bike" : form.design().isBus() ? "bus" : form.design().isHeavy() ? "rig" : "car")) : form.design().displayName()
                : Component.translatable("entity.reikocars." + type.id());
        return past == Past.WRECK ? Component.translatable("custom.reikocars.wreck", name) : name;
    }

    /** "Midsize", or what somebody's called a frame of their own. */
    public static Component shortName(@Nullable com.reiko.cars.chassis.FrameDesign design, CarType type) {
        return design == null ? shortName(type) : design.name.isEmpty() ? Component.translatable("chassis.reikocars.short") : design.displayName();
    }

    /** "Midsize". */
    public static Component shortName(CarType type) {
        return Component.translatable("custom.reikocars.weld.name." + type.id());
    }

    @Override
    protected Component getTypeName() {
        return past() == Past.WRECK || !build().work().form().isPlain() ? kindName() : super.getTypeName();
    }

    /** Whether it's moving too fast to work on. */
    public boolean isMoving() {
        return (level().isClientSide ? Math.abs(displaySpeed()) : moved) > 0.03;
    }

    /** How fast it's going along the road, in blocks a tick, on the server. */
    double roadSpeed() {
        return moved;
    }

    // ---- its dash screen (see the dash package) ----

    /** What its dashboard does, if that's one of somebody's own. */
    public com.reiko.cars.dashboard.CarDashboard ownDash() {
        return ownDash;
    }

    public int dashboardState() {
        return entityData.get(DATA_DASHBOARD);
    }

    public void setDashboardState(int state) {
        entityData.set(DATA_DASHBOARD, state);
    }

    public com.reiko.cars.dash.CarDash dash() {
        return dash;
    }

    public CompoundTag dashTag() {
        return entityData.get(DATA_DASH);
    }

    public void setDashTag(CompoundTag tag) {
        entityData.set(DATA_DASH, tag);
    }

    // ---- its alarm, and what stops it being driven off (see the security package) ----

    public com.reiko.cars.security.CarSecurity security() {
        return security;
    }

    public int securityFlags() {
        return entityData.get(DATA_SECURITY);
    }

    public void setSecurityFlags(int flags) {
        entityData.set(DATA_SECURITY, (byte) flags);
    }

    @Override
    public boolean isRunningAlone() {
        return (securityFlags() & com.reiko.cars.security.CarSecurity.REMOTE) != 0 || drivesItself();
    }

    // ---- what helps to drive it: see the assist package ----

    public com.reiko.cars.assist.CarAssists assists() {
        return assists;
    }

    public int assistFlags() {
        return entityData.get(DATA_ASSIST);
    }

    public void setAssistFlags(int flags) {
        entityData.set(DATA_ASSIST, (byte) flags);
    }

    @Override
    public boolean drivesItself() {
        return assistFlags() != 0;
    }

    @Override
    protected boolean hasWheel() {
        return assists.hasWheel();
    }

    @Override
    protected float helmed() {
        return assists.wheels();
    }

    @Override
    protected double governed(double before, double after) {
        return assists.hold(before, after);
    }

    /** Lets whatever's helping with the driving have a hand in it. */
    private void assisted() {
        com.reiko.cars.assist.Pedals pedals = new com.reiko.cars.assist.Pedals(inputForward, inputBack, inputLeft, inputRight, inputBrake);
        assists.drive(pedals, speed);
        setInput(pedals.gas, pedals.back, pedals.left, pedals.right, pedals.brake);
    }

    /** What's in its ignition, to be looked at: a key somebody's cut by hand, that they're driving it with. */
    public net.minecraft.world.item.ItemStack keyInIgnition() {
        return entityData.get(DATA_KEY);
    }

    @Override
    protected void turnedWith(net.minecraft.world.item.ItemStack key) {
        net.minecraft.world.item.ItemStack shown = net.minecraft.world.item.ItemStack.EMPTY;
        if (com.reiko.cars.key.KeyWork.of(key) != null) {
            // (Everybody near sees this, so it's got nothing on it about which locks it opens.)
            shown = new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.CAR_KEY.get());
            shown.set(ModDataComponents.KEY_WORK.get(), key.get(ModDataComponents.KEY_WORK.get()));
            com.reiko.cars.key.CarKey its = key.get(ModDataComponents.CAR_KEY.get());
            if (its != null) {
                shown.set(ModDataComponents.CAR_KEY.get(), its.withCode(0L));
            }
        }
        if (!net.minecraft.world.item.ItemStack.matches(shown, entityData.get(DATA_KEY))) {
            entityData.set(DATA_KEY, shown);
        }
    }

    @Override
    public double fobRange() {
        return security.fobRange();
    }

    /**
     * With an immobilizer that asks for one, it wants its key whatever the server says: a hidden switch lets those who know about it start it, but
     * a chip doesn't, once there's been a key cut for it.
     */
    @Override
    protected boolean startsWithout(net.minecraft.world.entity.player.Player driver) {
        int immobilizer = security.kind(PartSlot.IMMOBILIZER);
        return super.startsWithout(driver) && (owner() == null || switch (immobilizer) {
            case com.reiko.cars.security.CarSecurity.CHIP -> lockCode() == 0L && holdsKeyFor(driver);
            case com.reiko.cars.security.CarSecurity.KILL_SWITCH -> holdsKeyFor(driver);
            default -> true;
        });
    }

    // ---- on a dyno ----

    /** Whether it's strapped down on a dyno's rollers, with its engine running. */
    public boolean isOnDyno() {
        return entityData.get(DATA_DYNO) >= 0.0F;
    }

    /** Turns it on a dyno's rollers at {@code pace} of its top speed, for the next few ticks. */
    public void turnOnDyno(double pace) {
        entityData.set(DATA_DYNO, (float) Math.max(0.0, pace));
        dynoTicks = 3;
    }

    @Override
    public Workpiece workpiece() {
        return this;
    }

    @Override
    protected boolean isHeld() {
        return isOnDyno() || workshop.crane.isLoaded() || super.isHeld();
    }

    @Override
    protected Component heldBy() {
        return workshop.crane.isLoaded() ? Component.translatable("workshop.reikocars.crane.loaded") : super.heldBy();
    }

    @Override
    public boolean isEngineRunning() {
        return isOnDyno() || super.isEngineRunning() && !(gearbox.byHand() && gearbox.isStalled());
    }

    @Override
    public double enginePace() {
        return isOnDyno() ? entityData.get(DATA_DYNO) : gearbox.byHand() ? Math.max(0.0, gearbox.revs() * 1.15 - 0.1) : super.enginePace();
    }

    /** On a dyno, the wheels it drives turn and the rest stand still. */
    @Override
    protected double wheelSpeed() {
        return isOnDyno() ? enginePace() * topSpeed() : gearbox.byHand() && gearbox.isSpinning() ? topGear() * 0.3 : super.wheelSpeed();
    }

    /** Whether wheel {@code wheel} (0 front left, 1 front right, 2 rear left, 3 rear right) is turning now, if any is. */
    public boolean turns(int wheel) {
        return !isOnDyno() || stats().drives(wheel);
    }

    // ---- what's bolted on to it: its winch, its plow, what it tows with and its light bar ----

    public Winch winch() {
        return winch;
    }

    public WinchHook winchHook() {
        return entityData.get(DATA_WINCH_HOOK);
    }

    public void setWinchHook(WinchHook hook) {
        entityData.set(DATA_WINCH_HOOK, hook);
    }

    private boolean addOn(int flag) {
        return (entityData.get(DATA_ADD_ONS) & flag) != 0;
    }

    private void setAddOn(int flag, boolean on) {
        byte flags = entityData.get(DATA_ADD_ONS);
        entityData.set(DATA_ADD_ONS, (byte) (on ? flags | flag : flags & ~flag));
    }

    /** Whether its winch is winding in. */
    public boolean isReeling() {
        return addOn(REELING);
    }

    public void setReeling(boolean reeling) {
        setAddOn(REELING, reeling);
    }

    public boolean isPlowDown() {
        return addOn(PLOW_DOWN);
    }

    /** Lets its plow down, or lifts it. */
    public void movePlow() {
        setAddOn(PLOW_DOWN, !isPlowDown());
        Vec3 at = partPosition(PartSlot.PLOW);
        level().playSound(null, at.x, at.y, at.z, com.reiko.cars.registry.ModSounds.HYDRAULIC.get(), SoundSource.NEUTRAL, 0.5F, isPlowDown() ? 0.9F : 1.2F);
        if (isPlowDown()) {
            level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.15F, 0.7F);
        }
    }

    /** How far up its plow is: 0 with its blade on the road, 1 all the way up. */
    public float plowUp(float partialTick) {
        return plowUp < 0.0F ? isPlowDown() ? 0.0F : 1.0F : Mth.lerp(partialTick, plowUpO, plowUp);
    }

    @Override
    public float raised(PartSlot slot) {
        return slot == PartSlot.PLOW && !carType().isFarmFrame() ? Plow.UP * plowUp(1.0F) : 0.0F;
    }

    @Override
    protected double workPace() {
        return carType().isFarmFrame() ? com.reiko.cars.farm.FarmGear.pace(this, topSpeed()) : isPlowDown() ? Plow.PACE : 1.0;
    }

    /** (Auto-steer holds a tractor to its row, while its driver's hands are off the wheel.) */
    @Override
    protected float steersItself(double speed) {
        float helped = assists.steer(speed, turnNow);
        return Float.isNaN(helped) ? gear.guide(speed) : helped;
    }

    // ---- what a tractor or a combine does: see the farm package ----

    public com.reiko.cars.farm.FarmGear gear() {
        return gear;
    }

    public int farmFlags() {
        return entityData.get(DATA_FARM);
    }

    public void setFarmFlags(int flags) {
        entityData.set(DATA_FARM, flags);
    }

    public static boolean isBogged(CarEntity tractor) {
        return com.reiko.cars.farm.FarmGear.isBogged(tractor);
    }

    /** Whether its light bar's switched on, and has something to burn on. */
    public boolean isBarLit() {
        CustomPart bar = build().part(PartSlot.LIGHT_BAR);
        return (addOn(BAR_LIT) || isPowered(Device.LIGHT_BAR)) && (bar != null ? bar.stat("current") <= 0.0F || hasCurrent() : duty.hasFlashers() && hasCurrent());
    }

    /** Its light bar goes off by itself: the battery's flat. */
    public void putOut() {
        setAddOn(BAR_LIT, false);
    }

    /** Switches its light bar on or off, and any other lamps on it that flash. */
    public void switchLightBar(ServerPlayer player) {
        CustomPart bar = build().part(PartSlot.LIGHT_BAR);
        if (bar == null && !duty.hasFlashers()) {
            return;
        }
        boolean wired = bar == null || bar.stat("current") > 0.0F;
        boolean on = !isBarLit();
        if (on && wired && !hasCurrent()) {
            setAddOn(BAR_LIT, false);
            player.displayClientMessage(Component.translatable("custom.reikocars.bar_flat"), true);
            return;
        }
        setAddOn(BAR_LIT, on);
        Vec3 at = bar == null ? middle() : partPosition(PartSlot.LIGHT_BAR);
        level().playSound(null, at.x, at.y, at.z, wired ? SoundEvents.LEVER_CLICK : SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.6F, on ? 1.5F : 1.2F);
    }

    @Override
    protected float headlightPower() {
        Fitted lamps = build().get(PartSlot.HEADLIGHTS);
        return lamps == null || !(lamps.part().design() instanceof com.reiko.cars.glass.LampDesign) ? 1.0F
                : lamps.part().stat("beam_power") * lamps.craft().level().quality;
    }

    @Override
    public java.util.List<Vec3> workLights() {
        return workshop().glares();
    }

    @Override
    protected double longBeam() {
        double bar = isBarLit() && build().has(PartSlot.LIGHT_BAR) ? build().part(PartSlot.LIGHT_BAR).stat("beam") : 0.0;
        return isPowered(Device.LIGHTS) ? Math.max(bar, build().part(PartSlot.GADGET_LIGHTS).stat("beam")) : bar;
    }

    @Override
    protected boolean flashesAmber() {
        return isBarLit() && (duty.hasFlashers() || build().part(PartSlot.LIGHT_BAR).stat("amber") > 0.0F)
                || isPowered(Device.LIGHTS) && build().part(PartSlot.GADGET_LIGHTS).stat("beam") <= 0.0F;
    }

    /** Whether there's enough in its battery to run what's bolted on to it, and start it afterwards. */
    public boolean hasCurrent() {
        return isElectric() ? fuelFraction() > 0.02F : build().has(PartSlot.BATTERY) && (charge() > KEEPS || !CarsConfig.get(CarsConfig.CAR_BATTERIES));
    }

    /** Runs something that draws {@code current} for a tick, on the server; false if there's not enough for it. */
    public boolean draw(double current) {
        if (!hasCurrent()) {
            return false;
        }
        if (isElectric()) {
            setFuel(fuel() - tankCapacity() * current * DRAWS * 0.02); // a battery pack's a good many batteries
        } else if (CarsConfig.get(CarsConfig.CAR_BATTERIES)) {
            setCharge(charge - (float) (current * DRAWS));
        }
        return true;
    }

    // ---- what goes on in the back of it: see the home package ----

    public com.reiko.cars.home.Home home() {
        return home;
    }

    public int homeFlags() {
        return entityData.get(DATA_HOME);
    }

    public void setHomeFlags(int flags) {
        entityData.set(DATA_HOME, (byte) flags);
    }

    public CompoundTag menuTag() {
        return entityData.get(DATA_MENU);
    }

    public void setMenuTag(CompoundTag tag) {
        entityData.set(DATA_MENU, tag);
    }

    /** With anything to live among in the back, it's all on one screen; and it's no business of whoever's come to buy something. */
    @Override
    protected void openBed(ServerPlayer player) {
        openStorage(player);
    }

    public void openStorage(ServerPlayer player) {
        if (isShutTo(player)) {
            return;
        }
        if (workshop.isShop()) {
            if (build().has(PartSlot.PARTS_DRAWERS)) {
                com.reiko.cars.workshop.DrawersMenu.open(player, this);
            } else {
                super.openBed(player);
            }
            workshop.look();
            return;
        }
        if (home.isServing() && !home.isStaff(player)) {
            com.reiko.cars.home.CounterMenu.open(player, this);
        } else if (Room.isLivedIn(build()) || home.kitchen().isOut() && home.kitchen().burners() > 0) {
            com.reiko.cars.home.HomeMenu.open(player, this);
        } else {
            super.openBed(player);
        }
    }

    /** What it does on a long trip: its tent, its drawer, its cans and water, and how deep it can go. */
    public com.reiko.cars.expedition.Expedition trip() {
        return trip;
    }

    public int tripState() {
        return entityData.get(DATA_TRIP);
    }

    public void setTripState(int state) {
        entityData.set(DATA_TRIP, state);
    }

    /** What it does as a workshop on wheels: its crane, its drawers, its bench, its compressor and welder, its fuel and its lights. */
    public com.reiko.cars.workshop.Workshop workshop() {
        return workshop;
    }

    public int shopState() {
        return entityData.get(DATA_SHOP);
    }

    public void setShopState(int state) {
        entityData.set(DATA_SHOP, state);
    }

    public com.reiko.cars.workshop.Rigging rigging() {
        return entityData.get(DATA_RIGGING);
    }

    public void setRigging(com.reiko.cars.workshop.Rigging rigging) {
        entityData.set(DATA_RIGGING, rigging);
    }

    /** Somebody's bare hand on what's in {@code slot}: works it, or does the {@code other} thing it does. */
    void useAddOn(ServerPlayer player, PartSlot slot, boolean other) {
        if (!build().has(slot)) {
            return;
        }
        if (slot.isHome()) {
            home.use(player, slot, other);
            return;
        }
        if (!canBeUsedBy(player)) {
            player.displayClientMessage(Component.translatable("car.reikocars.not_yours", ownerName()), true);
            return;
        }
        switch (slot) {
            case WINCH -> winch.use(player, other);
            case PLOW -> movePlow();
            case LIGHT_BAR -> switchLightBar(player);
            case SUBWOOFER, PUMPS -> setShowing(player, !isShowing());
            case SLEEPER -> com.reiko.cars.trailer.CamperLife.sleep(player, this, 0, insideBeds());
            case ROOF_EXTRA, DRAWERS, WATER_TANK, CAN_RACK -> trip.use(player, slot, other);
            case SIREN, RESCUE, FIRE_PUMP -> duty.use(player, slot, other);
            case REAR_BODY, CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> workshop.use(player, slot, other);
            default -> {
            }
        }
    }

    // ---- what wants servicing: see the service package ----

    public com.reiko.cars.service.Service service() {
        return entityData.get(DATA_SERVICE);
    }

    public void setService(com.reiko.cars.service.Service service) {
        entityData.set(DATA_SERVICE, service);
    }

    /** What wears and goes wrong as it's driven, on the server. */
    public com.reiko.cars.service.Servicing servicing() {
        return servicing;
    }

    /** What all that makes it like to drive. */
    public com.reiko.cars.service.Symptoms symptoms() {
        com.reiko.cars.service.Service is = service();
        Build build = build();
        boolean matter = com.reiko.cars.service.Servicing.isOn();
        if (symptoms == null || symptomsOf != is || symptomsOn != build || symptomsMatter != matter) {
            symptoms = com.reiko.cars.service.Symptoms.of(this, is);
            symptomsOf = is;
            symptomsOn = build;
            symptomsMatter = matter;
        }
        return symptoms;
    }

    /** (What wears here follows from that, and its brakes are as good as the pads in them.) */
    @Override
    public void setCondition(CarCondition condition) {
        if (servicing != null) { // (the entity's own constructor may get here first)
            servicing.follow(condition(), condition);
        }
        super.setCondition(condition);
    }

    // ---- police cars, fire engines, ambulances and tow trucks: see the emergency package ----

    /** What it does as one of those. */
    public com.reiko.cars.emergency.Duty duty() {
        return duty;
    }

    public int dutyFlags() {
        return entityData.get(DATA_DUTY);
    }

    public void setDutyFlags(int flags) {
        entityData.set(DATA_DUTY, flags);
    }

    /** Who's on its water gun: one more than their id, or 0. */
    public int gunner() {
        return entityData.get(DATA_GUNNER);
    }

    public void setGunner(int gunner) {
        entityData.set(DATA_GUNNER, gunner);
    }

    /** Who's in the back of it, on a stretcher or in a cell. */
    public java.util.Optional<java.util.UUID> patient() {
        return entityData.get(DATA_PATIENT);
    }

    public void setPatient(java.util.Optional<java.util.UUID> patient) {
        entityData.set(DATA_PATIENT, patient);
    }

    @Override
    public boolean sirenOn() {
        return duty != null && duty.isSounding();
    }

    @Override
    public void setSiren(boolean on) {
        duty.setSiren(on);
    }

    @Override
    public int waterCapacity() {
        return duty == null ? 0 : duty.waterCapacity();
    }

    /** Where a fire hose comes out of its pump, on the side that {@code toward} is. */
    public Vec3 hoseOutlet(Vec3 toward) {
        Vec3 pump = partPosition(PartSlot.FIRE_PUMP);
        Vec3 right = new Vec3(-Mth.cos(getYRot() * Mth.DEG_TO_RAD), 0.0, -Mth.sin(getYRot() * Mth.DEG_TO_RAD));
        double side = toward.subtract(pump).dot(right) >= 0.0 ? 1.0 : -1.0;
        return pump.add(right.scale(side * (frame().width - 0.5) / 16.0));
    }

    @Override
    protected boolean isCargo(net.minecraft.world.entity.Entity passenger) {
        return super.isCargo(passenger) || duty != null && duty.patients.is(passenger);
    }

    @Override
    protected void positionRider(net.minecraft.world.entity.Entity passenger, MoveFunction callback) {
        if (passenger instanceof net.minecraft.world.entity.LivingEntity patient && duty.patients.is(passenger)) {
            duty.patients.position(patient, callback);
            return;
        }
        super.positionRider(passenger, callback);
    }

    @Override
    public void onPassengerTurned(net.minecraft.world.entity.Entity passenger) {
        if (!duty.patients.is(passenger)) {
            super.onPassengerTurned(passenger);
        }
    }

    @Override
    protected void removePassenger(net.minecraft.world.entity.Entity passenger) {
        super.removePassenger(passenger);
        if (duty != null) {
            duty.patients.gone(passenger);
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(net.minecraft.world.entity.LivingEntity passenger) {
        return duty.patients.is(passenger) ? duty.patients.outside(passenger) : super.getDismountLocationForPassenger(passenger);
    }

    /** On a client: whether whoever's being drawn is lying down, and shouldn't have their legs drawn sitting. */
    private boolean drawnLying;

    public void setDrawnLying(boolean lying) {
        drawnLying = lying;
    }

    @Override
    public boolean shouldRiderSit() {
        return !drawnLying;
    }

    // ---- what it's wired up to do: see the wiring package ----

    public com.reiko.cars.wiring.Wiring wiring() {
        return entityData.get(DATA_WIRING);
    }

    public void setWiring(com.reiko.cars.wiring.Wiring wiring) {
        entityData.set(DATA_WIRING, wiring);
    }

    /** Its switches, and what current gets where, on the server. */
    public com.reiko.cars.wiring.CarWiring electrics() {
        return electrics;
    }

    /** Whether {@code source} is on: a switch, or the brakes, say. */
    public boolean isOn(com.reiko.cars.wiring.Source source) {
        return (entityData.get(DATA_SOURCES) & source.bit()) != 0;
    }

    public void setSources(int on) {
        entityData.set(DATA_SOURCES, on);
    }

    /** Whether there's current to {@code device} right now, through one of its circuits. (What's no longer on it has none.) */
    public boolean isPowered(Device device) {
        return (entityData.get(DATA_POWERED) & device.bit()) != 0 && (device.slot == null || build().has(device.slot));
    }

    public void setPowered(int devices) {
        entityData.set(DATA_POWERED, devices);
    }

    /** Whether {@code device}, which moves, is out: open, up or on. */
    public boolean isOut(Device device) {
        return switch (device) {
            case HAZARDS -> signal() == com.reiko.cars.car.CarSignals.HAZARDS;
            case DOORS_LEFT -> open.isOpen(Leaf.Opens.DOOR_FL) || open.isOpen(Leaf.Opens.DOOR_RL);
            case DOORS_RIGHT -> open.isOpen(Leaf.Opens.DOOR_FR) || open.isOpen(Leaf.Opens.DOOR_RR);
            case TRUNK -> isShowing();
            case TOP -> open.isOpen(Leaf.Opens.TOP);
            case POP_UPS -> open.isOpen(Leaf.Opens.LIGHT_L);
            case WING -> open.isWingHeld();
            case VALVE -> isValveOpen();
            case PLOW -> isPlowDown();
            default -> false;
        };
    }

    /** Current gets to {@code device}, or stops, and it goes the way that has it, if it can right now. On the server. */
    public void work(Device device, boolean out) {
        switch (device) {
            case HAZARDS -> setSignal(out ? com.reiko.cars.car.CarSignals.HAZARDS : com.reiko.cars.car.CarSignals.OFF);
            case DOORS_LEFT, DOORS_RIGHT -> {
                if (out || build().part(PartSlot.DOOR_OPENERS).stat("shuts") > 0.0F) {
                    boolean left = device == Device.DOORS_LEFT;
                    open.motor(left ? Leaf.Opens.DOOR_FL : Leaf.Opens.DOOR_FR, out);
                    open.motor(left ? Leaf.Opens.DOOR_RL : Leaf.Opens.DOOR_RR, out);
                }
            }
            case TRUNK -> {
                if (out != isShowing() && !(out && (isMoving() || isPassenger() || isOnDyno()))) {
                    show(out);
                }
            }
            case TOP -> open.motor(Leaf.Opens.TOP, out);
            case POP_UPS -> open.motor(Leaf.Opens.LIGHT_L, out);
            case WING -> open.motor(Leaf.Opens.WING, out);
            case VALVE -> {
                setSounds(VALVE_OPEN, out);
                Vec3 at = partPosition(PartSlot.MUFFLER);
                level().playSound(null, at.x, at.y, at.z, SoundEvents.COPPER_TRAPDOOR_OPEN, SoundSource.NEUTRAL, 0.5F, out ? 1.6F : 1.2F);
            }
            case PLOW -> movePlow();
            case HOP_FRONT, HOP_BACK -> {
                if (out && canHop()) {
                    entityData.set(DATA_HOP, (entityData.get(DATA_HOP) >> 16) + 1 << 16 | (device == Device.HOP_FRONT ? Stance.FRONT : Stance.BACK) | Math.round(stance.nextHop(false) * 16.0F) << 8);
                    hopNoise(getControllingPassenger() instanceof Player driver ? driver : null, stance.nextHop(false));
                }
            }
            default -> {
            }
        }
    }

    /** Hops that come of a switch: its driver's client is the one that moves it, so that has to see them for itself. */
    private void hopByWire() {
        int now = entityData.get(DATA_POWERED);
        int came = now & ~poweredBefore;
        poweredBefore = now;
        for (Device device : new Device[] {Device.HOP_FRONT, Device.HOP_BACK}) {
            if ((came & device.bit()) != 0 && canHop()) {
                float power = stance.nextHop(false);
                stance.hop(device == Device.HOP_FRONT ? Stance.FRONT : Stance.BACK, power);
                hopNoise(getControllingPassenger() instanceof Player driver ? driver : null, power);
            }
        }
    }

    /** The button on the wheel. With other horns wired to that, it's them it sounds, and not the one it came with. */
    @Override
    public void honk() {
        if (!wiring().runs(this, Device.HORN, com.reiko.cars.wiring.Source.HORN_BUTTON) || !build().has(PartSlot.HORN) || !hasCurrent()) {
            soundOwnHorn();
        }
    }

    /** The one it came with, or what's on its roof. */
    public void soundOwnHorn() {
        super.honk();
        CustomPart roof = build().part(PartSlot.ROOF_EXTRA);
        if (roof != null && roof.stat("horn") > 1.0F && getControllingPassenger() instanceof ServerPlayer driver) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "train_horn");
        }
    }

    @Override
    public boolean toggleLock(ServerPlayer player) {
        boolean before = isLocked();
        boolean done = super.toggleLock(player);
        if (done && isLocked() != before) {
            electrics.fob(before);
            security.keyed(isLocked());
        }
        return done;
    }

    // ---- shifting it yourself ----

    /** Its gearbox, fitted to what's in it now: its driver's client works it, and everyone else's follows it. */
    public Gearbox gearbox() {
        gearbox.fit(stats().box);
        return gearbox;
    }

    @Override
    public boolean shiftsByHand() {
        return gearbox().byHand() && jet.push(1.0F) < 0.05F && !assists.hasWheel(); // (the jet does the work: the gearbox is out of it)
    }

    /** How fast it'd go at the redline in top gear. */
    public double topGear() {
        return Math.max(stats().gearSpeed, topSpeed()) * CarsConfig.get(CarsConfig.SPEED) * (footing().isLow() ? 1.0 / drivetrain().low() : 1.0);
    }

    /** What its engine ticks over at, as a share of its redline. */
    private double idle() {
        EnginePower engine = stats().engine;
        return engine.redline <= 0.0 ? 0.12 : Mth.clamp(engine.idle / engine.redline, 0.05, 0.3);
    }

    @Override
    protected double driveByHand(double speed, boolean gas, boolean brake, boolean handbrake, double accel, double brakes, double top, double grip, boolean engine) {
        EnginePower makes = stats().engine;
        double most = Math.max(1.0, makes.horsepower);
        double after = gearbox().drive(speed, new Gearbox.Feet(gas, brake, handbrake, clutchDown),
                new Gearbox.Car(accel, brakes, Math.max(top, 0.02), grip, topGear(), stats().spare, idle(), 1.0,
                        revs -> Math.min(1.0, makes.power(revs * makes.redline) / most) * makes.spooled(revs * makes.redline, turbo.spool()) * supply.gives()), engine);
        return onGround() ? after : speed * 0.995;
    }

    @Override
    public com.reiko.cars.drift.Slide.Drive slideDrive() {
        BuildStats stats = stats();
        return carType().isBike() ? com.reiko.cars.drift.Slide.Drive.BIKE : !stats.drives(2) ? com.reiko.cars.drift.Slide.Drive.FRONT
                : stats.drives(0) ? com.reiko.cars.drift.Slide.Drive.ALL : com.reiko.cars.drift.Slide.Drive.REAR;
    }

    @Override
    public com.reiko.cars.setup.Handling handling() {
        return stats().handling;
    }

    /** A clutch dropped with the revs up. */
    @Override
    protected boolean kicksLoose() {
        return gearbox.byHand() && gearbox.isKicked() && slideDrive().rear() || brakes.locked() < 0;
    }

    /** Its brakes: how hot they are, and how they share the work. */
    public com.reiko.cars.brakes.CarBrakes brakes() {
        return brakes;
    }

    /** How hot they are, as everybody's told. */
    public int brakeHeat() {
        return entityData.get(DATA_BRAKES);
    }

    public void setBrakeHeat(int packed) {
        entityData.set(DATA_BRAKES, packed);
    }

    /** The share of its stopping that its motors do instead. */
    public double motorShare() {
        return padsSpared();
    }

    @Override
    protected double bites(boolean pedal, double grip) {
        return brakes.bites(pedal, Math.abs(speedNow()), grip);
    }

    @Override
    protected double steersLocked() {
        return brakes.steers();
    }

    @Override
    protected boolean locksFront() {
        return brakes.locked() > 0;
    }

    @Override
    protected boolean locksRear() {
        return brakes.locked() < 0;
    }

    @Override
    protected void brakesWorked(double before, double after, boolean hand) {
        brakes.worked(before, after, hand);
    }

    @Override
    protected double padsWear() {
        return stats().stopping.wears;
    }

    @Override
    protected boolean spinsStanding() {
        return !gearbox.byHand() || gearbox.gear() != 0 && !gearbox.isStalled() && !gearbox.isClutchIn();
    }

    private boolean clutchDown;

    /** The driver's clutch pedal: on their client only, as the rest of their input is. */
    public void setClutch(boolean down) {
        clutchDown = down;
    }

    /** From the driver: what gear it's in, and whatever's just happened to it (an ordinal of {@link Gearbox.Event}, or -1). */
    public void shifted(ServerPlayer player, int state, int event, float amount) {
        if (stats().gears == 0) {
            return;
        }
        entityData.set(DATA_GEARS, state);
        gearbox().unpack(state);
        if (event < 0 || event >= Gearbox.Event.values().length || tickCount == gearNews) {
            return;
        }
        gearNews = tickCount;
        Gearbox.Event what = Gearbox.Event.values()[event];
        gearNoise(player, what);
        int gear = gearbox.gear();
        driveline.on(what);
        switch (what) {
            case SHIFTED -> {
                // Up through all of them, one after another, with your own foot on the clutch.
                cleanGears = gear == 1 ? 1 : gear != 0 && gear == cleanGears + 1 ? gear : gear == 0 ? cleanGears : 0;
                if (cleanGears == stats().gears && gearbox.mode() == Gearbox.Mode.CLUTCH && moved > 0.2) {
                    com.reiko.cars.advancement.CarAdvancements.award(player, "all_the_gears");
                }
            }
            case GROUND -> cleanGears = 0;
            case CRANKED -> {
                if (CarsConfig.get(CarsConfig.CAR_BATTERIES)) {
                    setCharge(charge - 0.01F);
                }
            }
            case SPUN, DROPPED -> {
                CarCondition worn = condition();
                setCondition(worn.with(Part.TIRES, worn.tires() - 0.002F * (float) CarsConfig.get(CarsConfig.WEAR)));
                smokeTires();
            }
            case OVER_REVVED -> overRevved(player, Mth.clamp(amount, 1.0F, 4.0F));
            default -> {
            }
        }
    }

    /** What's gone from {@code build} stops what it was doing. */
    private void dropAddOns(Build build) {
        if (!build.has(PartSlot.WINCH) && !winchHook().isStowed()) {
            winch.stow();
        }
        if (!build.has(PartSlot.PLOW)) {
            setAddOn(PLOW_DOWN, false);
        }
        if (!build.has(PartSlot.LIGHT_BAR) && !duty.hasFlashers()) {
            setAddOn(BAR_LIT, false);
        }
        duty.drop(build);
        gear.drop(build);
        if (towed() != null && towRig() == null) {
            towed().stopRiding();
        }
        if (trailer() != null && !canTow(trailer().trailerType())) {
            trailer().stopRiding();
        }
    }

    /** A crane lifts a car by its front wheels, as a wrecker does; on a strap it rolls along behind, all four on the road. */
    @Override
    @Nullable
    public Towing.Rig towRig() {
        double tail = frame().tail / 16.0;
        if (winchesUp()) {
            FrameKind.Place deck = frame().places("rollback").getFirst();
            double head = (deck.z() + 1.6) / 16.0;
            return new Towing.Rig(tail, 0.0, true, false, deck.y() / 16.0, head, (head + tail) / 2.0);
        }
        return hasGear("hoist") ? new Towing.Rig(tail + HOIST / 16.0, Towing.WRECKER.rise(), false, false)
                : hasGear("strap") ? new Towing.Rig(tail + STRAP / 16.0, 0.0, false, true) : null;
    }

    /** (A car up to half as heavy again as itself, as long as it has four wheels and isn't a bus.) */
    @Override
    public boolean picksUp(CarEntity car) {
        CarType kind = car.carType();
        if (winchesUp()) {
            return !kind.isTractor() && !kind.isMachine() && !kind.runsRoutes() && !kind.isHeavyFrame() && kind.length <= 5.3F;
        }
        if (hasGear("lifts")) {
            return !kind.isBike() && !kind.isSled() && !kind.isMachine(); // (there's nothing with a front axle that's too much for it)
        }
        return !kind.isBike() && !kind.isSled() && !kind.isTractor() && !kind.isMachine() && !kind.isTowTruck() && !kind.runsRoutes() && !kind.isHeavyFrame() && kind.length <= 6.0F && car.mass() <= mass() * 1.5;
    }

    /** Whether it has a deck of its own that a car's winched up onto. */
    @Override
    public boolean winchesUp() {
        CustomPart rear = build().part(PartSlot.REAR_BODY);
        return rear != null && rear.stat("hauls") > 0.0F && !frame().places("rollback").isEmpty();
    }

    @Override
    public double winchedUp() {
        return duty.winchedUp();
    }

    @Override
    public void tick() {
        winch.tick();
        afloat.look();
        jet.tick();
        super.tick();
        duty.tick();
        if (!level().isClientSide) {
            com.reiko.cars.trailer.CamperLife.tickSleepers(this);
        } else {
            home.clientTick();
            trip.clientTick();
            workshop.clientTick();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide) {
            com.reiko.cars.trailer.CamperLife.wakeAll(this);
            if (reason.shouldDestroy()) {
                home.spill();
                trip.spill();
                workshop.spill();
                ownDash.spill();
                gear.spill();
            }
        }
        super.remove(reason);
    }

    // ---- what's made for semis and buses: somewhere to sleep, and lights that say look out ----

    /** How high the top of a sleeper's mattress is, and the upper one over the cab's roof, if it has one. (The same as BED and UPPER in custom_rigs.py.) */
    private static final float BED = 25.0F;
    private static final float UPPER_BED = 3.0F;

    private final java.util.Map<Player, com.reiko.cars.trailer.CamperLife.Sleeper> sleepers = new java.util.HashMap<>();

    @Override
    public java.util.Map<Player, com.reiko.cars.trailer.CamperLife.Sleeper> sleepers() {
        return sleepers;
    }

    @Override
    public int beds() {
        return insideBeds() + (trip == null ? 0 : trip.beds());
    }

    /** How many of its beds are in it, rather than in the tent on top. The ones up there are numbered after them. */
    public int insideBeds() {
        CustomPart sleeper = build().part(PartSlot.SLEEPER);
        return sleeper == null ? Room.beds(frame(), build()) : (int) sleeper.stat("bunk");
    }

    /** Whether its beds are in a room in the back, rather than behind a semi's cab. */
    private boolean sleepsInBack() {
        return !build().has(PartSlot.SLEEPER) && build().has(PartSlot.BED);
    }

    /** Where one of the beds in its tent is, and which way it points, in pixels (see {@link Tents#beds}); or null if that's not where {@code bed} is. */
    @Nullable
    private float[] tentBed(int bed) {
        List<float[]> beds = bed < insideBeds() || !trip.isPitched() ? List.of() : Tents.beds(layout());
        return beds.isEmpty() ? null : beds.get(Math.min(bed - insideBeds(), beds.size() - 1));
    }

    /** (They lie across the back of it, heads to the left.) */
    @Override
    public Vec3 bedSpot(int bed) {
        float[] up = tentBed(bed);
        if (up != null) {
            return PartPicker.toWorld(this, new float[] {up[0], up[1], up[2]});
        }
        if (sleepsInBack()) {
            List<float[]> spots = Room.points(layout(), "bed_spots");
            float[] at = spots.get(Mth.clamp(bed, 0, spots.size() - 1));
            return PartPicker.toWorld(this, new float[] {at[0], at[1] + 0.6F, at[2]});
        }
        FrameKind frame = frame();
        float z = frame.bulkhead + frame.sleeper - 4.0F;
        return PartPicker.toWorld(this, new float[] {4.0F - frame.width, (bed == 0 ? BED : frame.roofAt(z) + UPPER_BED) + 0.6F + layout().rise(z), z});
    }

    @Override
    public Vec3 feetWay(int bed) {
        float[] up = tentBed(bed);
        if (up != null) {
            return forward().cross(new Vec3(0.0, 1.0, 0.0)).scale(up[3]).add(forward().scale(-up[4]));
        }
        return forward().cross(new Vec3(0.0, 1.0, 0.0));
    }

    @Override
    public Vec3 bedDoor() {
        if (sleepsInBack()) { // (out of the back)
            return position().add(forward().scale(-(frame().tail + 14.0F) / 16.0));
        }
        return position().add(feetWay(0).scale((frame().width + 11.0F) / 16.0)).add(forward().scale(-frame().bulkhead / 16.0));
    }

    /** (Down a tent's ladder, on its right. Out of bed by the time it's packed, they still get down there.) */
    @Override
    public Vec3 bedDoor(int bed) {
        float[] foot = bed < insideBeds() ? null : Tents.foot(layout());
        if (foot == null) {
            return bedDoor();
        }
        foot[0] = Math.max(foot[0], getBbWidth() * 8.0F + 6.0F); // (clear of the car, for whoever's put down there)
        return PartPicker.toWorld(this, foot);
    }

    @Override
    public float doorYaw() {
        return getYRot() + (sleepsInBack() ? 180.0F : 90.0F);
    }

    @Override
    public float doorYaw(int bed) {
        return bed < insideBeds() ? doorYaw() : getYRot() + 90.0F;
    }

    @Override
    public float headroom(int bed) {
        if (tentBed(bed) != null) {
            return 0.6F;
        }
        if (!sleepsInBack()) {
            return 1.0F;
        }
        List<float[]> spots = Room.points(layout(), "bed_spots");
        boolean under = bed == 0 && insideBeds() > 1 && spots.size() > 1;
        return ((under ? spots.get(1)[1] : Room.roof(frame(), build()) + layout().rise(spots.getFirst()[2])) - 2.2F - spots.get(under ? 0 : Mth.clamp(bed, 0, spots.size() - 1))[1]) / 16.0F;
    }

    /** (A van's narrower than somebody lying down is long.) */
    @Override
    public float bedLength() {
        return sleepsInBack() ? Mth.clamp((frame().width * 2.0F - 3.0F) / 30.0F, 0.75F, 1.0F) : 1.0F;
    }

    @Override
    public float bedLength(int bed) {
        float[] up = tentBed(bed);
        return up == null ? bedLength() : up[5];
    }

    @Override
    public boolean isRolling() {
        return !standingStill();
    }

    @Override
    public String noBed(boolean rolling, int bed) {
        return bed < insideBeds() ? noBed(rolling) : rolling ? "home.reikocars.bed.rolling" : trip.beds() > 1 ? "expedition.reikocars.tent.full" : "expedition.reikocars.tent.taken";
    }

    @Override
    public String nightIn(int bed) {
        return bed < insideBeds() ? nightIn() : "rooftop_tent";
    }

    @Override
    public String noBed(boolean rolling) {
        if (sleepsInBack()) {
            return rolling ? "home.reikocars.bed.rolling" : insideBeds() > 1 ? "home.reikocars.bed.full" : "home.reikocars.bed.taken";
        }
        return rolling ? "custom.reikocars.sleeper.rolling" : insideBeds() > 1 ? "custom.reikocars.sleeper.full" : "custom.reikocars.sleeper.taken";
    }

    @Override
    public String nightIn() {
        return sleepsInBack() ? "van_life" : "sleeper_cab";
    }

    @Override
    public void openForRiders() {
        open.letOn();
    }

    @Override
    public boolean warnsNow() {
        return build().slots().stream().anyMatch(slot -> {
            CustomPart part = build().part(slot);
            return part.stat("warns") > 0.0F && open.isBoarding() || part.stat("beacons") > 0.0F && (trailer() != null || towed() != null);
        });
    }

    /** What the sign over its windshield says, if it has one: its next stop, or its name; or null for what it said when it was new. */
    @Nullable
    public String signText() {
        String next = nextStopName();
        if (busRoute() > 0) {
            return (busRoute() + " " + (next.equals("?") ? "" : next)).trim();
        }
        return getCustomName() == null ? null : getCustomName().getString();
    }

    // ---- its wilder parts: monstrous wheels, tracks, a hull and a jet ----

    public Crushing crushing() {
        return crushing;
    }

    public com.reiko.cars.wild.Skimming skimming() {
        return skimming;
    }

    public Afloat afloat() {
        return afloat;
    }

    public JetRun jet() {
        return jet;
    }

    /** How it's sitting on what's under it, on a client. */
    public Ride ride() {
        return ride;
    }

    public boolean isJetLit() {
        return (entityData.get(DATA_JET) & JET_LIT) != 0;
    }

    /** Whether its driver has the jet's throttle open: their own client knows best. */
    public boolean isJetPushing() {
        return isControlledByLocalInstance() && level().isClientSide ? inputForward && getControllingPassenger() != null : (entityData.get(DATA_JET) & JET_PUSHING) != 0;
    }

    public void setJet(boolean lit) {
        if (lit == isJetLit()) {
            return;
        }
        entityData.set(DATA_JET, (byte) (lit ? JET_LIT : 0));
        Vec3 at = partPosition(PartSlot.JET);
        level().playSound(null, at.x, at.y, at.z, lit ? ModSounds.JET_LIGHT.get() : SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, lit ? 1.2F : 0.5F, lit ? 1.0F : 0.6F);
    }

    /** The driver's client opening the throttle, or letting it shut. */
    public void pushJet(boolean open) {
        if (isJetLit()) {
            entityData.set(DATA_JET, (byte) (JET_LIT | (open ? JET_PUSHING : 0)));
        }
    }

    /** The driver's jet key: lights it, or puts it out. */
    public void jetKey(ServerPlayer player) {
        if (stats().wild.jet == null) {
            return;
        }
        if (!isJetLit() && !isEngineRunning()) {
            player.displayClientMessage(fuel() <= 0.0 ? Component.translatable("custom.reikocars.jet_no_fuel") : cantRunMessage(), true);
            return;
        }
        setJet(!isJetLit());
        if (isJetLit()) {
            com.reiko.cars.advancement.CarAdvancements.award(player, "jet_car");
        }
    }

    @Override
    protected void go() {
        assisted();
        float yaw = getYRot();
        boolean engine = isEngineRunning();
        if (afloat.isAfloat()) {
            footing().elsewhere();
            endSlide();
            speed = afloat.pace(speed, inputForward, inputBack, inputBrake, engine);
            steering += ((inputLeft ? 1.0F : 0.0F) - (inputRight ? 1.0F : 0.0F) - steering) * 0.2F;
            setYRot(getYRot() - (float) afloat.turn(speed, steering, engine));
            pivotShift = Vec3.ZERO;
            Vec3 on = getDeltaMovement();
            Vec3 way = forward().scale(speed);
            setDeltaMovement(Mth.lerp(0.14, on.x, way.x), afloat.rise(on.y), Mth.lerp(0.14, on.z, way.z));
            setOnGround(true); // (so it goes up a bank as it would a curb)
        } else {
            double hold = skimming.hold(speed, engine && inputForward && !inputBrake);
            if (crushing.stand() || !Double.isNaN(hold)) {
                setOnGround(true);
            }
            super.go();
            if (!Double.isNaN(hold)) {
                setDeltaMovement(getDeltaMovement().x, hold, getDeltaMovement().z);
                speed = Math.min(speed, topSpeed() * 0.85); // (water's harder work than snow)
            }
            Vec3 on = getDeltaMovement();
            double up = crushing.climb(on.y, speed);
            if (up != on.y) {
                setDeltaMovement(on.x, up, on.z);
                if (up > 0.05) {
                    speed *= 0.985; // it's work, getting up there
                }
            }
        }
        assists.turned(Mth.wrapDegrees(yaw - getYRot()));
        double push = jet.thrust(speed);
        if (push > 0.0) {
            speed += push;
            setDeltaMovement(getDeltaMovement().add(forward().scale(push)));
        }
    }

    // ---- off the road ----

    @Override
    public com.reiko.cars.offroad.Drivetrain drivetrain() {
        BuildStats now = stats();
        if (drivetrain == null || drivetrainFor != now) {
            drivetrain = com.reiko.cars.offroad.Drivetrain.of(build(), now, carType().isBike());
            drivetrainFor = now;
        }
        return drivetrain;
    }

    /** (Big wheels get it up things too.) */
    @Override
    public double clearance() {
        return Mth.clamp((wheelRadius() - 0.34) * 0.8, -0.1, 0.25) + springs(build());
    }

    @Override
    public boolean floats() {
        return afloat.isAfloat() || crushing.isUp();
    }

    @Override
    public boolean hasAirOnBoard() {
        return stats().airOnBoard;
    }

    /** (By hand, it goes the way the gearbox's in, or nowhere.) */
    @Override
    protected int pushing() {
        return !gearbox.byHand() ? super.pushing() : !inputForward || !isEngineRunning() || clutchDown ? 0 : Integer.signum(gearbox.gear());
    }

    /** (A half-track's back end is on tracks, and that's what would do the sliding.) */
    @Override
    public boolean isOnTires() {
        return super.isOnTires() && !com.reiko.cars.wild.Tracks.any(build());
    }

    @Override
    protected boolean steersByTracks() {
        return stats().wild.tracked;
    }

    /** (Monstrous wheels and tracks go on along the bottom where most would stall, and so does what's meant for the water.) */
    @Override
    protected double wades() {
        return carType().isSled() ? 0.05 : stats().wild.rides ? 0.35 : stats().wild.afloat ? Math.max(0.25, stats().wild.swims) : trip.hasSnorkel() ? com.reiko.cars.expedition.Expedition.WADES : super.wades();
    }

    @Override
    protected double creeps() {
        return trip.creeps();
    }

    @Override
    protected double overspeedDrag() {
        // (With its jet out, it coasts down from what that got it to.)
        return jet.push(1.0F) > 0.1F ? 0.0 : stats().wild.jet != null ? 0.012 : super.overspeedDrag();
    }

    @Override
    public float maxUpStep() {
        return stats != null && stats.wild.rides ? 1.5F : super.maxUpStep();
    }

    @Override
    public boolean canCollideWith(net.minecraft.world.entity.Entity entity) {
        return super.canCollideWith(entity) && !Crushing.goesOver(this, entity);
    }

    /** (Up on a car, there's nothing under it as far as the server can see: it isn't flying.) */
    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || crushing != null && crushing.isUp() && !level().isClientSide && getControllingPassenger() instanceof Player;
    }

    /** How far round track {@code side} has gone, in the model's pixels. */
    public float trackRun(int side, float partialTick) {
        return Mth.lerp(partialTick, trackRunO[side], trackRun[side]);
    }

    /** How far round its propeller is, in radians. */
    public float screw(float partialTick) {
        return Mth.lerp(partialTick, screwO, screw);
    }

    /** Turns its tracks and its propeller, and has it sit on what's under it. On a client, once a tick. */
    private void runWild() {
        ride.tick();
        double turned = -Math.toRadians(Mth.wrapDegrees(getYRot() - yRotO)); // (to its left)
        for (int side = 0; side < 2; side++) {
            trackRunO[side] = trackRun[side];
            Tracks.Loop loop = Tracks.loop(frame(), build(), side);
            if (loop != null) {
                double wide = stats().wild.tracked ? loop.x / 16.0 : 0.0;
                trackRun[side] += (float) ((wheelSpeed() + (side == 0 ? -1 : 1) * turned * wide) * 16.0);
            }
        }
        screwO = screw;
        if (build().has(PartSlot.WATER_DRIVE)) {
            boolean paddle = build().has(PartSlot.WATER_DRIVE, "waterdrive_paddle");
            double pace = Math.abs(displaySpeed());
            screw += (float) (afloat.isAfloat() && isEngineRunning() ? (paddle ? 0.03 + 0.55 * displaySpeed() : 0.25 + 2.2 * pace) : 0.0);
        }
        afloat.splash();
        skimming.splash();
        if (Math.abs(trackRun[0]) > 1.0E5F || Math.abs(trackRun[1]) > 1.0E5F) {
            java.util.Arrays.fill(trackRun, 0.0F); // (floats only go so far)
            java.util.Arrays.fill(trackRunO, 0.0F);
        }
    }

    /** It's drawn for as long as its rope is in sight, too. */
    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        net.minecraft.world.phys.AABB box = super.getBoundingBoxForCulling();
        if (Room.isLivedIn(build())) { // (a box, a sign on it and an awning out beside it all stick out a good way)
            box = box.inflate(home.isCamped() ? 2.2 : 0.6, 0.0, home.isCamped() ? 2.2 : 0.6).expandTowards(0.0, 2.2, 0.0);
        }
        if (trip.isPitched() || trip.isDrawn()) { // (a tent folds out over the side, and stands on top)
            box = box.inflate(1.6, 0.0, 1.6).expandTowards(0.0, 1.6, 0.0);
        } else if (Tents.on(build()) != null || trip.canRoom() > 0 || trip.hasSnorkel()) {
            box = box.inflate(0.5, 0.0, 0.5).expandTowards(0.0, 1.1, 0.0);
        }
        if (workshop.isSpreadOut()) {
            box = box.inflate(1.4, 0.0, 1.4).expandTowards(0.0, 2.6, 0.0);
            Vec3 rigged = workshop.crane.hook(1.0F);
            box = rigged == null ? box : box.minmax(new net.minecraft.world.phys.AABB(rigged, rigged).inflate(1.5));
        }
        Vec3 hook = winchHook().isStowed() ? null : winch.hookPoint(1.0F);
        return hook == null ? box : box.minmax(new net.minecraft.world.phys.AABB(hook, hook).inflate(0.5));
    }

    /** The wheels turned the engine {@code times} as fast as it ought to go. */
    private void overRevved(ServerPlayer player, float times) {
        if (times < Gearbox.HURTS || moved < 0.05) {
            return;
        }
        if (times > Gearbox.WRECKS) {
            com.reiko.cars.advancement.CarAdvancements.award(player, "money_shift");
            if (CarsConfig.get(CarsConfig.ENGINE_FAILURES) && random.nextFloat() < 0.35F + (times - Gearbox.WRECKS)) {
                blowEngine();
                return;
            }
        }
        CarCondition worn = condition();
        setCondition(worn.with(Part.ENGINE, worn.engine() - Math.min(0.3F, (times - 1.0F) * 0.12F) * (float) CarsConfig.get(CarsConfig.WEAR)));
        tell(Component.translatable("custom.reikocars.over_revved"));
    }

    /** What that sounds like: to the driver, on their own client, at once; and to everybody else from the server. */
    public void gearNoise(Player driver, Gearbox.Event event) {
        net.minecraft.sounds.SoundEvent sound = switch (event) {
            case SHIFTED, REFUSED -> ModSounds.GEAR_SHIFT.get();
            case GROUND -> ModSounds.GEAR_GRIND.get();
            case STALLED -> ModSounds.STALL.get();
            case CRANKED -> ModSounds.ENGINE_START.get();
            case SPUN, DROPPED -> ModSounds.BRAKE_SQUEAL.get();
            case OVER_REVVED -> ModSounds.OVER_REV.get();
        };
        float volume = event == Gearbox.Event.SHIFTED || event == Gearbox.Event.REFUSED ? 0.45F : 0.8F;
        float pitch = event == Gearbox.Event.REFUSED ? 0.7F : event == Gearbox.Event.SPUN ? 1.25F : stats().sequential ? 1.3F : 0.95F + random.nextFloat() * 0.1F;
        level().playSound(driver, getX(), getY() + 0.5, getZ(), sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** Tire smoke, off the wheels it drives. */
    private void smokeTires() {
        if (level() instanceof net.minecraft.server.level.ServerLevel server) {
            for (int wheel = 0; wheel < 4; wheel++) {
                float[] hub = layout().hub(wheel);
                if (hub != null && stats().drives(wheel)) {
                    Vec3 at = PartPicker.toWorld(this, hub);
                    server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, getY() + 0.15, at.z, 5, 0.15, 0.05, 0.15, 0.012);
                    server.sendParticles(ParticleTypes.CLOUD, at.x, getY() + 0.1, at.z, 6, 0.2, 0.05, 0.2, 0.03);
                }
            }
        }
    }

    /** Keeps up with a car somebody else is driving, going {@code speed}. */
    private void followGears(double speed) {
        int state = entityData.get(DATA_GEARS);
        if (!level().isClientSide && state != 0 && getControllingPassenger() == null) {
            entityData.set(DATA_GEARS, state = 0);
        }
        gearbox().unpack(state);
        if (state != 0) {
            gearbox.follow(speed, topGear(), idle(), 1.0);
        }
    }

    // ---- raising, dropping and bouncing it ----

    /** How it's sitting, on what suspension it has now: its driver's client moves it, and everyone else's follows. */
    public Stance stance() {
        BuildStats stats = stats();
        if (stanceFor != stats) {
            stanceFor = stats;
            stance.fit(frame(), stats.front, stats.back, stats.punch);
        }
        return stance;
    }

    /** Whether there's what it takes to work it: something in the battery. */
    public boolean canMoveStance() {
        return stance().moves() && (isElectric() ? hasFuel() : !isBatteryFlat());
    }

    /** Hopping, it'd shake a trailer (or what's on its bed) to pieces. */
    public boolean canHop() {
        return canMoveStance() && stance.canHop() && trailer() == null && towed() == null && !isHeld();
    }

    /** From the driver: where it's to sit; and a hop, if {@code hop} isn't 0: which way in its low byte, and how hard above that. */
    public void setStance(ServerPlayer player, int packed, int hop) {
        if (!canMoveStance()) {
            return;
        }
        float before = stance.height();
        stance.unpack(packed);
        if (stance.pack() != entityData.get(DATA_STANCE)) {
            entityData.set(DATA_STANCE, stance.pack());
            stanceNoise(player, stance.height() - before);
            drain(0.0015F);
        }
        if (hop != 0 && stance.hops() && trailer() == null && towed() == null && !isHeld() && tickCount - lastHop >= 6) {
            lastHop = tickCount;
            float power = Mth.clamp((hop >> 8) / 16.0F, 0.0F, stance.hardest());
            entityData.set(DATA_HOP, (entityData.get(DATA_HOP) >> 16) + 1 << 16 | hop & 255 | Math.round(power * 16.0F) << 8);
            hopNoise(player, power);
            drain(0.02F * stats().pumpThirst);
            if (power >= Stance.HARDEST) {
                com.reiko.cars.advancement.CarAdvancements.award(player, "hop");
            }
        }
    }

    private void drain(float share) {
        if (!isElectric() && CarsConfig.get(CarsConfig.CAR_BATTERIES)) {
            setCharge(charge - share);
        }
    }

    /** The pump, or the bags filling or emptying; to the driver on their own client, and everybody else from the server. */
    public void stanceNoise(Player driver, float up) {
        if (Math.abs(tickCount - stanceNoise) < (stance.hops() ? 9 : 16)) {
            return;
        }
        stanceNoise = tickCount;
        net.minecraft.sounds.SoundEvent sound = stance.hops() ? ModSounds.PUMP_UP.get() : up < 0.0F ? ModSounds.AIR_OUT.get() : ModSounds.AIR_UP.get();
        level().playSound(driver, getX(), getY() + 0.3, getZ(), sound, SoundSource.NEUTRAL, 0.6F, stance.hops() && up < 0.0F ? 0.8F : 1.0F);
    }

    public void hopNoise(Player driver, float power) {
        level().playSound(driver, getX(), getY() + 0.3, getZ(), ModSounds.HOP.get(), SoundSource.NEUTRAL, 0.7F + 0.06F * power, 0.85F + 0.04F * power);
    }

    private final com.reiko.cars.setup.BodyMotion motion = new com.reiko.cars.setup.BodyMotion();

    /** One tick of it on its springs. {@code own} if it's this player's to move. */
    private void swing(boolean own) {
        Stance stance = stance();
        if (!own) {
            stance.unpack(entityData.get(DATA_STANCE));
            int hop = entityData.get(DATA_HOP);
            if (hopped >= 0 && hop >> 16 != hopped) {
                stance.hop(hop & 255, (hop >> 8 & 255) / 16.0F);
            }
        }
        hopped = entityData.get(DATA_HOP) >> 16;
        stance.tick();
        if (level().isClientSide) {
            motion.tick(this, com.reiko.cars.client.CarsClientConfig.bodiesSway());
        }
    }

    /** What it sounds and looks like coming down, and dragging its belly along the road. */
    private void scrape() {
        if (stance.landing() > 2.5F) {
            level().playLocalSound(getX(), getY(), getZ(), ModSounds.HOP.get(), SoundSource.NEUTRAL, 0.12F * stance.landing(), 0.55F + random.nextFloat() * 0.1F, false);
            dust();
        }
        if (stance.moves() && Math.abs(displaySpeed()) > 0.3 && onGround()) {
            boolean front = stance.front() - Math.abs(stance.roll()) < 0.7F - stats().front.drop();
            boolean back = stance.back() - Math.abs(stance.roll()) < 0.7F - stats().back.drop();
            if ((front || back) && random.nextInt(4) == 0) {
                FrameKind frame = frame();
                float side = Math.abs(stance.roll()) > 1.0F ? -Math.signum(stance.roll()) : random.nextBoolean() ? 1.0F : -1.0F;
                Vec3 at = PartPicker.toWorld(this, new float[] {side * frame.width * 0.4F, 0.0F, back && (!front || random.nextBoolean()) ? frame.tail - 4.0F : frame.nose + 6.0F});
                for (int i = 0; i < 4; i++) {
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, getY() + 0.06, at.z, -getDeltaMovement().x * 0.5 + (random.nextDouble() - 0.5) * 0.3,
                            0.12 + random.nextDouble() * 0.2, -getDeltaMovement().z * 0.5 + (random.nextDouble() - 0.5) * 0.3);
                }
            }
        }
    }

    /** A bit of the road, knocked up from under each wheel. */
    private void dust() {
        var ground = new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn());
        for (int wheel = 0; wheel < (layout().hasExtraAxles() ? 8 : 4) && !getBlockStateOn().isAir(); wheel++) {
            Vec3 at = PartPicker.toWorld(this, layout().hub(wheel));
            for (int i = 0; i < 6; i++) {
                level().addParticle(ground, at.x + (random.nextDouble() - 0.5) * 0.4, getY() + 0.1, at.z + (random.nextDouble() - 0.5) * 0.4, 0.0, 0.1, 0.0);
            }
        }
    }

    // ---- driving it, on the server ----

    @Override
    protected void afterDriving(double blocks) {
        moved = blocks;
        trip.tick(blocks);
        workshop.tick(blocks);
        open.tick(blocks);
        home.tick(blocks);
        electrics.tick();
        duty.serverTick();
        security.tick();
        assists.serverTick();
        brakes.serverTick(blocks);
        dash.tick();
        followGears(blocks);
        swing(false);
        if (stance.moves() && blocks > 0.08 && !stance.isFlying() && driver() != null && stance.footing() < 1.0F) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "three_wheel");
        }
        if (dynoTicks > 0 && --dynoTicks == 0) {
            entityData.set(DATA_DYNO, -1.0F);
        }
        BuildStats stats = stats();
        boolean running = isEngineRunning();
        boolean own = spraying.isOwn();
        if (getControllingPassenger() == null) {
            holdNitrous(false);
        }
        boolean sprays = spraying.tick(blocks, running && !electricDrive.isSilent());
        boolean boosting = own ? sprays : running && nitrousHeld && nitrous > 0.0F && stats.nitrous > 0 && blocks > 0.02;
        if (sounds(REVVING)) {
            if (getControllingPassenger() == null || !running || isMoving()) {
                setSounds(REVVING, false);
            } else {
                setFuel(fuel() - fuelPerBlock() * 0.15);
            }
        }
        if (boosting != isBoosting()) {
            entityData.set(DATA_BOOSTING, boosting);
            if (boosting) {
                if (!own) {
                    level().playSound(null, getX(), getY() + 0.4, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.7F);
                }
                com.reiko.cars.advancement.CarAdvancements.award(driver(), "nitrous");
            }
        }
        if (boosting && !own) {
            setNitrous(nitrous - 1.0F / stats.nitrous);
        }
        if (tickCount % 20 == 0) {
            checkRestored();
        }
        crushing.press(blocks);
        jet.burn();
        if (isJetLit() && blocks > 1.565) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "jet_fast");
        }
        if (afloat.isAfloat() && running && blocks > 0.05) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "amphibious");
        }
        if (carType().isSled() && skimming.crossed(blocks)) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "sled_on_water");
        }
        servicing.tick(blocks, running && !electricDrive.isSilent(), boosting);
        electricDrive.tick(blocks, running);
        driveline.tick(blocks, running && !electricDrive.isSilent());
        turbo.tick(blocks, running && !electricDrive.isSilent());
        blower.tick(blocks, running && !electricDrive.isSilent());
        supply.tick(blocks, running && !electricDrive.isSilent());
        if (running && blocks > 0.08 && tickCount % 20 == 0 && build().part(PartSlot.ENGINE) != null && build().part(PartSlot.ENGINE).design() != null) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "drove_own_block");
        }
        if (blocks > 0.78 && tickCount % 20 == 5 && isDrawnHeavy() && frame().shell.lines.slips() > 0.6) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "slippery_heavy");
        }
        if (running && blocks > 0.08 && tickCount % 20 == 10 && isElectric() && com.reiko.cars.electric.hand.HandDesign.isAllOf(build())) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "drove_own_electric");
        }
        circuit.tick(blocks, running && !electricDrive.isSilent());
        warmUp(stats, running && !electricDrive.isSilent(), boosting, blocks);
        gear.serverTick(blocks);
        if (isPlowDown() && driver() != null && build().part(PartSlot.PLOW).stat("clear") > 0.0F) {
            plow.tick(driver());
        }
        if (addOn(BAR_LIT) && build().has(PartSlot.LIGHT_BAR)) {
            float current = build().part(PartSlot.LIGHT_BAR).stat("current");
            if (current > 0.0F && !draw(current)) {
                setAddOn(BAR_LIT, false);
            }
        }
        playSystem(blocks);
        if (running && !isElectric() && CarsConfig.get(CarsConfig.CAR_BATTERIES) && stats.battery > 0.0) {
            setCharge(charge + (float) (0.008 * (stats.charging - stats.alternator * (1.0 - symptoms().charging)) / stats.battery));
            if (charge <= 0.0F) {
                tell(Component.translatable("custom.reikocars.flat_battery"));
            }
        }
        if (blocks > 0.08 && tickCount % 20 == 0) {
            shakeLoose(blocks);
            if (running && !electricDrive.isSilent()) {
                double load = Math.min(1.0, blocks / Math.max(0.1, stats.topSpeed * CarsConfig.get(CarsConfig.SPEED)));
                hearEngine(gearbox.byHand() ? gearbox.isGasDown() ? gearbox.revs() : 0.0 : load < 0.3 ? 0.0 : 0.45 + 0.55 * random.nextDouble());
                strainEngine(0.05 * load * load);
            }
        }
    }

    /**
     * An engine making more than the weakest part in it takes may break it, and so may one that's been tuned badly: {@code chance} is how likely that is this
     * time, for each whole part too much. True if it did.
     */
    public boolean strainEngine(double chance) {
        EnginePower.Risk risk = stats().engine.risk();
        if (risk == null || !CarsConfig.get(CarsConfig.ENGINE_FAILURES) || random.nextDouble() >= risk.over() * chance) {
            return false;
        }
        Engines.blow(this, this, stats().engine, risk);
        return true;
    }

    /** Something in the engine lets go. */
    public void blowEngine() {
        EnginePower engine = stats().engine;
        Engines.blow(this, this, engine, engine.managed == null ? null : new EnginePower.Risk(1.0, null, EnginePower.Cause.REVS, engine.redline * 1.3));
    }

    /**
     * What there is to hear of an engine working hard at {@code revs} of its redline: whether it's knocking. A computer with a sensor for that writes down
     * where on its maps it was.
     */
    public void hearEngine(double revs) {
        EnginePower engine = stats().engine;
        double rpm = revs * engine.redline;
        if (revs < 0.1 || engine.knockAt(rpm) <= 1.0) {
            return;
        }
        level().playSound(null, getX(), getY() + 0.6, getZ(), ModSounds.KNOCK.get(), SoundSource.NEUTRAL, (float) Math.min(1.0, 0.35 + engine.knockAt(rpm) - 1.0), 0.94F + random.nextFloat() * 0.12F);
        Fitted computer = build().get(PartSlot.ENGINE_COMPUTER);
        if (computer == null || engine.managed == null) {
            return;
        }
        if (driver() != null) {
            com.reiko.cars.advancement.CarAdvancements.award(driver(), "engine_knocked");
        }
        long heard = computer.tune().heard() | 1L << com.reiko.cars.tune.Table.nearest(engine.mapAt(rpm), engine.loadAt(rpm));
        if (computer.part().stat("hears") > 0.0F && heard != computer.tune().heard()) {
            setBuild(build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(computer.tune().withHeard(heard))));
        }
    }

    @Nullable
    public ServerPlayer driver() {
        return getControllingPassenger() instanceof ServerPlayer player ? player : null;
    }

    private void tell(Component message) {
        if (driver() != null) {
            driver().displayClientMessage(message, true);
        }
    }

    /** The engine warms toward what it settles at, working as hard as it is; an idle one cools off. */
    private void warmUp(BuildStats stats, boolean running, boolean boosting, double blocks) {
        // (Left alone, it's as warm as the air is; that's how cold the coolant in it gets.)
        float rests = CarsConfig.get(CarsConfig.TEMPERATURE) > 0.0 ? climate().air() : COLD;
        if (!CarsConfig.get(CarsConfig.OVERHEATING) || !running && Math.abs(heat - rests) <= 0.5F) {
            return;
        }
        float before = heat;
        double share = Math.min(1.0, blocks / Math.max(0.1, stats.topSpeed * CarsConfig.get(CarsConfig.SPEED)));
        // (With something on it that somebody's built, it's all in how much air there is, and how fast the water goes round.)
        double works = stats.cooling != null ? circuit.runs(share) : stats.heat * (0.25 + 0.75 * share);
        if (trailer() != null) {
            works *= 1.2;
        }
        boolean own = com.reiko.cars.cooling.CoolingSystem.core(build()) != null;
        double crawls = own ? 0.0 : symptoms().crawlHeat * Mth.clamp((0.45 - blocks) / 0.2, 0.0, 1.0); // (fast enough, and the wind does what a fan would)
        double target = running ? 40.0 + crawls + 60.0 * works * symptoms().heat * (boosting ? 1.3 : 1.0) * com.reiko.cars.climate.Coolant.heating(this)
                + climate().heatsEngine(build().has(PartSlot.RADIATOR) ? build().part(PartSlot.RADIATOR).stat("hot") : 0.0F) + climate().loadsEngine() : rests;
        if (running && stats.cooling != null) {
            // A thermostat that's shut keeps it as warm as it's meant to be.
            target = Math.max(target, com.reiko.cars.cooling.CoolingSystem.keepsAt(build()));
        }
        boolean fanned = !running && heat > 60.0F && com.reiko.cars.cooling.CoolingSystem.runsOn(build()) && !isBatteryFlat();
        setHeat((float) (heat + (target - heat) * (target > heat ? 0.0025 : fanned ? 0.004 : 0.0015)));
        float hot = hotAt();
        float boils = boilsAt();
        if (before < hot && heat >= hot) {
            tell(Component.translatable("custom.reikocars.hot"));
        } else if (before < boils && heat >= boils) {
            tell(Component.translatable("custom.reikocars.overheated"));
            com.reiko.cars.climate.Coolant.boiledOver(this, driver());
            circuit.boiled(share);
            level().playSound(null, getX(), getY() + 0.5, getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.NEUTRAL, 0.8F, 0.8F);
        }
        if (running && heat > boils) {
            CarCondition worn = condition();
            setCondition(worn.with(Part.ENGINE, worn.engine() - Math.min(40.0F, heat - boils) * 1.0E-5F * (float) CarsConfig.get(CarsConfig.WEAR)));
        }
    }

    /** Once a second on the road: parts with loose bolts rattle, and now and then one falls off. */
    private void shakeLoose(double blocks) {
        double chance = CarsConfig.get(CarsConfig.LOOSE_PARTS);
        if (chance <= 0.0) {
            return;
        }
        PartSlot rattles = null;
        for (PartSlot slot : build().slots()) {
            float loose = build().get(slot).looseness();
            if (loose < 0.3F || !slot.falls()) {
                continue;
            }
            rattles = slot;
            if (rattleCooldown > 0 && random.nextDouble() < chance * 0.05 * (loose - 0.2) * Math.min(1.5, blocks / 0.6)) {
                fall(slot);
                return;
            }
        }
        if (rattleCooldown > 0) {
            rattleCooldown--;
        } else if (rattles != null) {
            rattleCooldown = 12;
            Vec3 at = partPosition(rattles);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 1.0F, 0.6F);
            tell(Component.translatable("custom.reikocars.rattling", build().part(rattles).displayName()));
        }
    }

    private void fall(PartSlot slot) {
        tell(Component.translatable("custom.reikocars.fell_off", build().part(slot).displayName()));
        com.reiko.cars.advancement.CarAdvancements.award(driver(), "part_fell_off");
        Assembly.fallOff(this, slot);
    }

    /** A crash works bolts loose on the side it hit, and a hard one knocks parts clean off. */
    @Override
    protected void crashed(double impact, double angle) {
        double ahead = Math.cos(angle);
        double left = Math.sin(angle);
        List<PartSlot> hit = carType().isBike() ? ahead > 0.6 ? List.of(PartSlot.FENDERS, PartSlot.HEADLIGHTS, PartSlot.FRONT_END, PartSlot.RADIATOR)
                : ahead < -0.6 ? List.of(PartSlot.TAILLIGHTS, PartSlot.REAR_BODY, PartSlot.SPOILER, PartSlot.ROOF_EXTRA)
                : List.of(PartSlot.MIRRORS, PartSlot.PEGS, PartSlot.SKIRTS, PartSlot.EXHAUST)
                : carType().isToy() ? ahead > 0.6 ? List.of(PartSlot.ROLL_CAGE, PartSlot.FRONT_END, PartSlot.HEADLIGHTS, PartSlot.WINDSHIELD, PartSlot.FENDERS)
                        : ahead < -0.6 ? List.of(PartSlot.TAILLIGHTS, PartSlot.REAR_BODY, PartSlot.SPOILER, PartSlot.ROOF_EXTRA, PartSlot.EXHAUST)
                        : List.of(PartSlot.MIRRORS, PartSlot.PEGS, PartSlot.SKIRTS, PartSlot.FENDERS)
                : carType().isFarmFrame() ? ahead > 0.6 ? List.of(PartSlot.PLOW, PartSlot.FRONT_BUMPER, PartSlot.FRONT_END, PartSlot.HEADLIGHTS, PartSlot.HOOD)
                : ahead < -0.6 ? List.of(PartSlot.TOW_GEAR, PartSlot.TAILLIGHTS, PartSlot.BAGGER, PartSlot.STRAW_GEAR)
                : List.of(PartSlot.MIRRORS, PartSlot.SKIRTS, PartSlot.FENDERS, PartSlot.EXHAUST, left > 0.0 ? PartSlot.DOOR_FL : PartSlot.DOOR_FR)
                : ahead > 0.6 ? List.of(PartSlot.FRONT_BUMPER, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.HOOD, PartSlot.FENDERS, PartSlot.RADIATOR)
                : ahead < -0.6 ? List.of(PartSlot.REAR_BUMPER, PartSlot.TAILLIGHTS, PartSlot.SPOILER, PartSlot.TRUNK_LID, PartSlot.EXHAUST_TIPS,
                        PartSlot.EXHAUST)
                : left > 0.0 ? List.of(PartSlot.DOOR_FL, PartSlot.DOOR_RL, PartSlot.MIRRORS, PartSlot.SKIRTS)
                : List.of(PartSlot.DOOR_FR, PartSlot.DOOR_RR, PartSlot.MIRRORS, PartSlot.SKIRTS);
        double hard = impact * (0.4 + 0.6 * stats().crashShare(angle));
        for (PartSlot slot : hit) {
            Fitted fitted = build().get(slot);
            if (fitted == null || random.nextDouble() > (hard - 0.25) * 1.2) {
                continue;
            }
            int bolts = fitted.bolts() - 1 - random.nextInt(2);
            if (bolts < 0 && slot.falls() && CarsConfig.get(CarsConfig.LOOSE_PARTS) > 0.0) {
                fall(slot);
            } else {
                setBuild(build().with(slot, fitted.withBolts(Math.max(0, bolts))));
            }
        }
        if (CarsConfig.get(CarsConfig.WELD_FAILURES) && com.reiko.cars.welding.Welding.breaks(this, hard, random.nextDouble())) {
            com.reiko.cars.welding.Welding.snap(this);
        }
    }

    /** Steam from under the hood of an engine that's too hot, and flames out of the back on nitrous. */
    @Override
    protected void braked(double lost) {
        open.braked(lost);
        com.reiko.cars.service.Service is = service();
        double pull = (build().has(PartSlot.BRAKES_FR) ? is.pad(1) : 0.0) - (build().has(PartSlot.BRAKES_FL) ? is.pad(0) : 0.0);
        if (!carType().isBike() && Math.abs(pull) > 0.35 && com.reiko.cars.service.Servicing.isOn()) {
            setYRot(getYRot() + (float) (pull * Math.min(lost, 0.05) * 26.0)); // (it pulls towards the side that still has some)
        }
        braking = 4;
    }

    /** Ticks for which its brakes have been on, for its own driver's client. */
    private int braking;

    /** Whether they are, near enough. */
    public boolean isBraking() {
        return braking > 0;
    }

    @Override
    protected void afterClientTick() {
        float up = isPlowDown() ? 0.0F : 1.0F;
        plowUpO = plowUp < 0.0F ? up : plowUp;
        plowUp = plowUp < 0.0F ? up : Mth.approach(plowUp, up, 0.08F);
        open.clientTick();
        gear.clientTick();
        com.reiko.cars.axles.Axles axles = stats().axles;
        if (axles.count > 0 || axles.hasModes()) {
            wheels = wheels == null ? new com.reiko.cars.axles.Wheels(this) : wheels;
            wheels.tick(rearWheelAngle(1.0F) - rearWheelAngle(0.0F), Mth.wrapDegrees(yRotO - getYRot()));
        } else {
            wheels = null;
        }
        braking = Math.max(0, braking - 1);
        electricDrive.read();
        boolean own = isControlledByLocalInstance() && getControllingPassenger() instanceof Player;
        brakes.clientTick(own);
        if (!own) {
            followGears(displaySpeed());
        }
        if (own) {
            hopByWire();
        }
        swing(own);
        scrape();
        runWild();
        if (heat() > hotAt() + 4.0F && tickCount % (heat() > boilsAt() ? 2 : 5) == 0) {
            Vec3 at = partPosition(com.reiko.cars.cooling.CoolingSystem.core(build()) != null && tickCount % 4 != 0 ? PartSlot.RADIATOR : PartSlot.ENGINE); // (out from under its cap)
            level().addParticle(ParticleTypes.CLOUD, at.x + (random.nextDouble() - 0.5) * 0.6, at.y + 0.5, at.z + (random.nextDouble() - 0.5) * 0.6,
                    getDeltaMovement().x * 0.5, 0.08, getDeltaMovement().z * 0.5);
        }
        turnEngine();
        spinTurbo(own);
        rockEngine();
        if (isBoosting()) {
            spit(ParticleTypes.SOUL_FIRE_FLAME, 0.12);
        }
        if (carType().isBike() || carType().isToy() && frame().toy != FrameKind.Toy.KART) {
            lift();
        }
        backfire();
    }

    /** A motorcycle that gathers speed hard enough gets its front wheel off the ground: the longer it is, the harder that has to be. */
    private void lift() {
        double pace = displaySpeed();
        gaining += (pace - gainedFrom - gaining) * 0.35;
        gainedFrom = pace;
        double takes = 0.0145 * (frame().rearAxle - layout().hub(0)[2]) / 24.0;
        // (Four wheels don't go over as far as two: and a snowmobile only takes the weight off its skis.)
        double most = frame().toy == null ? 27.0 : switch (frame().toy) {
            case QUAD -> 21.0;
            case KART -> 0.0;
            case BUGGY -> 11.0;
            case SLED -> 9.0;
        };
        float target = isVehicle() && pace > 0.05 && onGround() | frame().toy == null ? (float) Mth.clamp((gaining - takes) * 2400.0, 0.0, most) : 0.0F;
        wheelieBefore = wheelie;
        wheelie += (target - wheelie) * (target > wheelie ? 0.22F : 0.14F);
        if (target == 0.0F && wheelie < 0.05F) {
            wheelie = 0.0F;
        }
        if (wheelie > WHEELIE && carType().isBike() && !toldOfWheelie && isControlledByLocalInstance()) {
            toldOfWheelie = true; // (only a client can see how smoothly it's going)
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.CarActionPayload(com.reiko.cars.network.CarActionPayload.WHEELIE));
        }
    }

    @Override
    public float wheelie(float partialTick) {
        return Mth.lerp(partialTick, wheelieBefore, wheelie);
    }

    @Override
    public double rearWheel() {
        return frame().rearAxle / 16.0;
    }

    /** Upright while something else holds it up, or there's something under it; or over as far as its kickstand has it. */
    @Override
    protected float parkedLean() {
        return isOnDyno() || isPassenger() || Math.abs(displaySpeed()) > 0.1 ? 0.0F : layout().leans();
    }

    /** (It takes less and less turning of the bars, the faster a motorcycle's going: it leans instead.) */
    @Override
    public float steerAngle(float partialTick) {
        float angle = super.steerAngle(partialTick);
        return carType().isBike() ? angle * (float) (1.0 - 0.7 * Math.min(1.0, Math.abs(displaySpeed()) / 0.35)) : angle;
    }

    /** Exhaust tips with a spark in them light what's left in the pipes when the driver lifts off, going fast, after pulling hard. */
    private void backfire() {
        double pace = Math.abs(displaySpeed());
        CustomPart tips = build().part(PartSlot.EXHAUST_TIPS);
        if (tips == null || tips.stat("flames") <= 0.0F || !isEngineRunning() || isElectric() || electricDrive.isSilent()) {
            pulling = 0;
        } else if (pace > paceBefore + 1.0E-4) {
            pulling = Math.min(pulling + 1, 40);
        } else if (pace < paceBefore - 0.002 && pulling >= 10 && pace > 0.3 * topSpeed()) {
            pulling = 0;
            burst();
        } else if (pace < 0.02 && revs.hasLifted() && revs.rpm() > 0.55 * stats().engine.redline) {
            burst(); // revved up where it stands, and let go
        }
        paceBefore = pace;
        if (flames > 0) {
            flames--;
            for (int i = 0; i < 3; i++) {
                spit(ParticleTypes.FLAME, 0.10 + 0.08 * i);
            }
        }
    }

    private void burst() {
        flames = 5 + random.nextInt(5);
        level().playLocalSound(getX(), getY() + 0.4, getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.7F, 0.6F + random.nextFloat() * 0.2F, false);
        level().playLocalSound(getX(), getY() + 0.4, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.35F, 1.5F, false);
    }

    /** One {@code particle} out of each exhaust pipe, the way it points, at {@code speed} blocks a tick. */
    private void spit(net.minecraft.core.particles.ParticleOptions particle, double speed) {
        for (float[] end : layout().pipes()) {
            Vec3 at = PartPicker.toWorld(this, end);
            Vec3 way = (end[3] > 0.0F ? new Vec3(0.0, 1.0, 0.0) : forward().scale(-1.0)).scale(speed).add(getDeltaMovement());
            level().addParticle(particle, at.x, at.y, at.z, way.x + (random.nextDouble() - 0.5) * 0.02, way.y + 0.01, way.z + (random.nextDouble() - 0.5) * 0.02);
        }
    }

    /** Whether its underglow is lit: while the engine runs, and parked from sunset on (or in a dark garage), as long as there's something to run it on. */
    public boolean isGlowing() {
        if (!build().has(PartSlot.UNDERGLOW)) {
            return false;
        }
        if (wiring().runs(this, Device.UNDERGLOW)) {
            return isPowered(Device.UNDERGLOW); // (on a switch, it's that that says)
        }
        if (isEngineRunning()) {
            return true;
        }
        return (isElectric() ? hasFuel() : build().has(PartSlot.BATTERY) && charge() > 0.0F) && daylight() < 0.55F;
    }

    /** How bright the sky makes it where the car is: 1 out in the sun, 0 at night or under a roof. */
    public float daylight() {
        float sun = Mth.clamp(Mth.cos(level().getSunAngle(1.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
        return level().getBrightness(LightLayer.SKY, blockPosition().above()) / 15.0F * sun;
    }

    // ---- working on it ----

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = level().isClientSide;
        InteractionResult plugged = com.reiko.cars.electric.HomeCharger.useOn(this, player, hand);
        if (plugged != null) {
            return plugged;
        }
        if (CustomPartItem.of(held) != null || WrenchItem.isWrench(held) || held.getItem() instanceof DyeItem || held.getItem() instanceof WireBrushItem
                || held.getItem() instanceof com.reiko.cars.paint.SprayGunItem || com.reiko.cars.glass.PaneItem.isForWindows(held)) {
            return InteractionResult.sidedSuccess(client); // the client says which part they're pointing at: see CustomCarActionPayload
        }
        if (com.reiko.cars.service.ServiceItem.isFor(player.getMainHandItem(), this) || player.getMainHandItem().getItem() instanceof com.reiko.cars.welding.HeldToolItem || com.reiko.cars.care.CareToolItem.isHandTool(player.getMainHandItem())) {
            return InteractionResult.PASS; // that's up to the tool: see HeldToolItem.use (and an empty other hand gets nobody in)
        }
        if (held.getItem() instanceof BlueprintItem) {
            return BlueprintItem.useOn(this, player, hand);
        }
        if (held.is(Items.REDSTONE) && build().has(PartSlot.BATTERY) && !isElectric() && charge() < 0.99F) {
            if (!client) {
                setCharge(charge + 0.25F);
                held.consume(1, player);
                top(player, "custom.reikocars.charged", charge, PartSlot.BATTERY);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(Items.BLAZE_POWDER) && build().has(PartSlot.NITROUS) && nitrous() < 0.99F) {
            if (!client) {
                Fitted bottles = build().get(PartSlot.NITROUS);
                setNitrous(nitrous + (float) (bottles.part().isOwnBottle() ? com.reiko.cars.nitrous.Spraying.POWDER / com.reiko.cars.nitrous.BottleShape.of(bottles).pounds() : 0.25));
                held.consume(1, player);
                top(player, "custom.reikocars.nitrous_filled", nitrous, PartSlot.NITROUS);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (home.isServing() && !home.isStaff(player) && !isForSale() && !hasPassenger(player) && !(held.getItem() instanceof com.reiko.cars.license.TicketBookItem)) {
            if (player instanceof ServerPlayer customer && hand == InteractionHand.MAIN_HAND) { // anywhere on it'll do, whatever they've got in their hand
                com.reiko.cars.home.CounterMenu.open(customer, this);
            }
            return InteractionResult.sidedSuccess(client);
        }
        InteractionResult result = super.interact(player, hand);
        if (result == InteractionResult.PASS && seatCount() == 0 && hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive()) {
            if (!client) {
                player.displayClientMessage(Component.translatable(frame().isHalf() ? "custom.reikocars.weld.no_ride" : "custom.reikocars.no_seats"), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        return result;
    }

    private void top(Player player, String key, float share, PartSlot slot) {
        Vec3 at = partPosition(slot);
        level().playSound(null, at.x, at.y, at.z, SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.7F, 1.4F);
        player.displayClientMessage(Component.translatable(key, Math.round(share * 100.0F)), true);
    }

    // ---- as an item, and saved ----

    @Override
    public ItemStack toItem() {
        ItemStack stack = super.toItem();
        dress(stack);
        if (build().has(PartSlot.BATTERY)) {
            stack.set(ModDataComponents.CHARGE.get(), charge());
        }
        if (build().has(PartSlot.NITROUS)) {
            stack.set(ModDataComponents.NITROUS.get(), nitrous());
        }
        if (electricDrive.capacity() > 0.0) {
            stack.set(ModDataComponents.RESERVE.get(), electricDrive.reserveFraction());
        }
        return stack;
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = super.getPickResult();
        dress(stack);
        if (color() != carType().defaultColor) {
            Paint.put(stack, color());
        }
        return stack;
    }

    private void dress(ItemStack stack) {
        if (!build().isEmpty() || !build().work().isNone()) {
            stack.set(ModDataComponents.BUILD.get(), build());
        }
        if (frameRust() > Rust.CLEAN) {
            stack.set(ModDataComponents.RUST.get(), frameRust());
        }
        if (past() != Past.NEW) {
            stack.set(ModDataComponents.PAST.get(), past());
        }
        if (!wiring().isNone()) {
            stack.set(ModDataComponents.WIRING.get(), wiring());
        }
        if (!service().withPan(com.reiko.cars.service.Service.NO_PAN).isNew()) {
            stack.set(ModDataComponents.SERVICE.get(), service().withPan(com.reiko.cars.service.Service.NO_PAN));
        }
        if (water() > 0) {
            com.reiko.cars.car.CarItem.withWater(stack, water());
        }
        if (electricDrive.settings() != ElectricDrive.NEW) {
            stack.set(ModDataComponents.DRIVE_SETTINGS.get(), electricDrive.settings());
        }
        CompoundTag songs = dash.kept();
        if (!songs.isEmpty()) {
            stack.set(ModDataComponents.DASH.get(), net.minecraft.world.item.component.CustomData.of(songs));
        }
        CompoundTag menu = home.menu();
        if (!menu.isEmpty()) {
            stack.set(ModDataComponents.FOOD_MENU.get(), net.minecraft.world.item.component.CustomData.of(menu));
        }
    }

    /** Puts on what {@code stack} was picked up with. Before its fuel, which needs a tank to go in. */
    public void setUpFrom(ItemStack stack) {
        setBuild(stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY));
        setFrameRust(stack.getOrDefault(ModDataComponents.RUST.get(), Rust.CLEAN));
        setPast(stack.getOrDefault(ModDataComponents.PAST.get(), Past.NEW));
        setWiring(stack.getOrDefault(ModDataComponents.WIRING.get(), com.reiko.cars.wiring.Wiring.NONE));
        setService(stack.has(ModDataComponents.SERVICE.get()) ? stack.get(ModDataComponents.SERVICE.get()) : com.reiko.cars.service.Service.asWornAs(condition()));
        if (stack.has(ModDataComponents.DASH.get())) {
            dash.keep(stack.get(ModDataComponents.DASH.get()).copyTag());
        }
        if (stack.has(ModDataComponents.FOOD_MENU.get())) {
            home.load(stack.get(ModDataComponents.FOOD_MENU.get()).copyTag());
        }
        if (build().has(PartSlot.BATTERY)) {
            setCharge(stack.getOrDefault(ModDataComponents.CHARGE.get(), 1.0F));
        }
        if (build().has(PartSlot.NITROUS)) {
            setNitrous(stack.getOrDefault(ModDataComponents.NITROUS.get(), 1.0F));
        }
        setDriveState(stack.getOrDefault(ModDataComponents.DRIVE_SETTINGS.get(), ElectricDrive.NEW));
        electricDrive.setReserve(electricDrive.capacity() * stack.getOrDefault(ModDataComponents.RESERVE.get(), 1.0F));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        Build.CODEC.encodeStart(NbtOps.INSTANCE, build()).result().ifPresent(saved -> tag.put("Build", saved));
        tag.putFloat("Heat", heat);
        tag.putFloat("Coolant", coolant());
        tag.putFloat("Antifreeze", antifreeze());
        tag.putFloat("Charge", charge);
        tag.putFloat("Nitrous", nitrous);
        if (spraying.isOwn()) {
            tag.putDouble("BottleDegrees", spraying.degrees());
        }
        if (entityData.get(DATA_AXLES) != 0) {
            tag.putByte("Axles", entityData.get(DATA_AXLES));
        }
        if (frameRust() > Rust.CLEAN) {
            tag.putInt("FrameRust", frameRust());
        }
        if (past() != Past.NEW) {
            tag.putString("Past", past().getSerializedName());
        }
        tag.putBoolean("PlowDown", isPlowDown());
        tag.putBoolean("BarLit", addOn(BAR_LIT));
        gear.save(tag, registryAccess());
        if (dutyFlags() != 0) {
            tag.putInt("Duty", dutyFlags());
        }
        patient().ifPresent(patient -> tag.putUUID("Patient", patient));
        if (sounds(VALVE_OPEN)) {
            tag.putBoolean("ValveOpen", true);
        }
        if (entityData.get(DATA_STANCE) != 0) {
            tag.putInt("Stance", entityData.get(DATA_STANCE));
        }
        if (openFlags() != 0) {
            tag.putInt("Open", openFlags());
        }
        if (!wiring().isNone()) {
            com.reiko.cars.wiring.Wiring.CODEC.encodeStart(NbtOps.INSTANCE, wiring()).result().ifPresent(saved -> tag.put("Wiring", saved));
        }
        if (electrics.thrown() != 0) {
            tag.putInt("Switches", electrics.thrown());
        }
        com.reiko.cars.service.Service.save(tag, service());
        tag.putInt("Drive", electricDrive.settings());
        if (electricDrive.capacity() > 0.0) {
            tag.putDouble("Reserve", electricDrive.reserve());
        }
        CompoundTag inside = home.save();
        if (!inside.isEmpty()) {
            tag.put("Home", inside);
        }
        CompoundTag guarded = security.save();
        if (!guarded.isEmpty()) {
            tag.put("Security", guarded);
        }
        CompoundTag shown = dash.save();
        if (!shown.isEmpty()) {
            tag.put("Dash", shown);
        }
        CompoundTag onTrip = trip.save();
        if (!onTrip.isEmpty()) {
            tag.put("Trip", onTrip);
        }
        CompoundTag inShop = workshop.save();
        if (!inShop.isEmpty()) {
            tag.put("Workshop", inShop);
        }
        CompoundTag onDash = ownDash.save();
        if (!onDash.isEmpty()) {
            tag.put("Dashboard", onDash);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Build")) {
            // First: what it can hold comes from it. (A part that's gone from the mod since is left out, not the whole car.)
            entityData.set(DATA_BUILD, Build.CODEC.parse(NbtOps.INSTANCE, tag.get("Build")).resultOrPartial().orElse(Build.EMPTY));
        }
        super.readAdditionalSaveData(tag);
        heat = tag.contains("Heat") ? tag.getFloat("Heat") : COLD;
        if (tag.contains("Coolant")) {
            setCoolant(tag.getFloat("Coolant"), tag.getFloat("Antifreeze"));
        }
        entityData.set(DATA_HEAT, heat);
        setCharge(tag.getFloat("Charge"));
        setNitrous(tag.getFloat("Nitrous"));
        if (tag.contains("BottleDegrees")) {
            spraying.setDegrees(tag.getDouble("BottleDegrees"));
        }
        entityData.set(DATA_AXLES, tag.getByte("Axles"));
        setFrameRust(tag.getInt("FrameRust"));
        setPast(Past.CODEC.byName(tag.getString("Past"), Past.NEW));
        setAddOn(PLOW_DOWN, tag.getBoolean("PlowDown"));
        setAddOn(BAR_LIT, tag.getBoolean("BarLit"));
        gear.load(tag, registryAccess());
        setDutyFlags(tag.getInt("Duty"));
        setPatient(tag.hasUUID("Patient") ? java.util.Optional.of(tag.getUUID("Patient")) : java.util.Optional.empty());
        setSounds(VALVE_OPEN, tag.getBoolean("ValveOpen"));
        entityData.set(DATA_STANCE, tag.getInt("Stance"));
        setOpenFlags(tag.getInt("Open"));
        setWiring(tag.contains("Wiring") ? com.reiko.cars.wiring.Wiring.CODEC.parse(NbtOps.INSTANCE, tag.get("Wiring")).resultOrPartial().orElse(com.reiko.cars.wiring.Wiring.NONE)
                : com.reiko.cars.wiring.Wiring.NONE);
        electrics.setThrown(tag.getInt("Switches"));
        setService(tag.contains("Service") ? com.reiko.cars.service.Service.load(tag) : com.reiko.cars.service.Service.asWornAs(condition()));
        setDriveState(tag.contains("Drive") ? tag.getInt("Drive") : ElectricDrive.NEW);
        electricDrive.setReserve(tag.getDouble("Reserve"));
        home.load(tag.getCompound("Home"));
        security.load(tag.getCompound("Security"));
        dash.load(tag.getCompound("Dash"));
        trip.load(tag.getCompound("Trip"));
        workshop.load(tag.getCompound("Workshop"));
        ownDash.load(tag.getCompound("Dashboard"));
    }
}
