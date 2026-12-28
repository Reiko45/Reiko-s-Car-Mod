package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModDataSerializers;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.weather.RoadWeather;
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
public final class CustomCar extends CarEntity {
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

    /** An engine that's been left alone, one that's getting hot, and one that's too hot to pull properly. */
    public static final float COLD = 20.0F;
    public static final float HOT = 104.0F;
    public static final float OVERHEATED = 112.0F;
    /** What nitrous adds to its top speed and its acceleration. */
    private static final double NITROUS_SPEED = 1.15;
    private static final double NITROUS_PULL = 1.5;

    // Worked out again whenever the build changes. (Not set here: the entity's own constructor asks for some of them first.)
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
    /** The part a brush was last on (-1 for the frame), and how many strokes it's had since it last lost any rust. */
    private int brushed = -2;
    private int strokes;
    // On a client, for exhaust tips that spit flames: how fast it was going, how long it's been pulling, and the flames left to come.
    private double paceBefore;
    private int pulling;
    private int flames;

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
    }

    // ---- what's on it ----

    public FrameKind frame() {
        return FrameKind.of(carType());
    }

    public Build build() {
        return entityData.get(DATA_BUILD);
    }

    /** Puts {@code build} on the frame in place of what's there. Fuel, or bags in the trunk, that it's no room for is lost or spilled. */
    public void setBuild(Build build) {
        FuelType fuelBefore = fuelType();
        entityData.set(DATA_BUILD, build);
        if (level().isClientSide) {
            return;
        }
        setFuel(fuelType() == fuelBefore ? fuel() : 0.0);
        if (!build.has(PartSlot.BATTERY)) {
            setCharge(0.0F);
        }
        if (!build.has(PartSlot.NITROUS)) {
            setNitrous(0.0F);
        }
        for (int slot = storageRows() * 9; slot < bed().getContainerSize(); slot++) {
            ItemStack spilled = bed().removeItemNoUpdate(slot);
            if (!spilled.isEmpty()) {
                spawnAtLocation(spilled, 0.6F);
            }
        }
    }

    /** Where everything on it is. */
    public Layout layout() {
        Build build = build();
        if (layout == null || layout.build != build) {
            layout = Layout.of(frame(), build);
        }
        return layout;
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

    /** The middle of what's in {@code slot}, in the world; or the car's own, if there's nothing there. */
    public Vec3 partPosition(PartSlot slot) {
        CustomPart part = build().part(slot);
        float[] middle = part == null ? null : layout().middle(slot, part);
        return middle == null ? position().add(0.0, 0.5, 0.0) : PartPicker.toWorld(this, middle);
    }

    // ---- rust, and bringing a wreck back ----

    /** How rusty its frame is, 0 to 3 (see {@link Rust}). */
    public int frameRust() {
        return entityData.get(DATA_FRAME_RUST);
    }

    public void setFrameRust(int rust) {
        entityData.set(DATA_FRAME_RUST, (byte) Rust.clamp(rust));
    }

    /** How rusty what's in {@code slot} is, or the frame if that's null. */
    public int rust(@Nullable PartSlot slot) {
        if (slot == null) {
            return frameRust();
        }
        Fitted fitted = build().get(slot);
        return fitted == null ? Rust.CLEAN : fitted.rust();
    }

    /** How many of its parts are rusty or grimy, the frame among them. */
    public int rustLeft() {
        return build().rusty() + (frameRust() > Rust.CLEAN ? 1 : 0);
    }

    /** One stroke of a wire brush on what's in {@code slot}, or on the frame. Enough of them take off a level of rust: true if that did. */
    boolean brush(@Nullable PartSlot slot, boolean atOnce) {
        int at = slot == null ? -1 : slot.ordinal();
        strokes = at == brushed ? strokes + 1 : 1;
        brushed = at;
        if (!atOnce && strokes < Rust.STROKES) {
            return false;
        }
        strokes = 0;
        int left = atOnce ? Rust.CLEAN : rust(slot) - 1;
        if (slot == null) {
            setFrameRust(left);
        } else {
            setBuild(build().with(slot, build().get(slot).withRust(left)));
        }
        return true;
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
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.9, getZ(), 40, carType().width * 0.6, 0.5, carType().width * 0.6, 0.0);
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
        nitrousHeld = held;
    }

    /** How much of its power an engine this hot still gives: all of it, until it overheats. */
    private double cooked() {
        return CarsConfig.get(CarsConfig.OVERHEATING) ? 1.0 - 0.45 * Mth.clamp((heat() - OVERHEATED) / 14.0, 0.0, 1.0) : 1.0;
    }

    /** An engine that burns fuel needs something in the battery to turn it over and keep its spark going. */
    public boolean isBatteryFlat() {
        return !isElectric() && build().has(PartSlot.BATTERY) && charge() <= 0.0F && CarsConfig.get(CarsConfig.CAR_BATTERIES);
    }

    // ---- what the parts make of it ----

    @Override
    public double topSpeed() {
        return stats().topSpeed * cooked() * (isBoosting() ? NITROUS_SPEED : 1.0);
    }

    @Override
    public double acceleration() {
        return stats().acceleration * cooked() * (isBoosting() ? NITROUS_PULL : 1.0);
    }

    @Override
    public double braking() {
        return stats().braking;
    }

    @Override
    public double turnRate() {
        return stats().turnRate;
    }

    @Override
    public double fuelPerBlock() {
        return stats().fuelPerBlock * (isBoosting() ? 1.6 : 1.0);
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

    @Override
    protected double offRoadSpeed() {
        double rough = CarsConfig.get(CarsConfig.OFF_ROAD_SPEED);
        return rough + (1.0 - rough) * stats().rough;
    }

    /** What most of its tires are, for the weather. */
    @Override
    public Upgrades.Tires tireKind() {
        int[] count = new int[Upgrades.Tires.values().length];
        for (PartSlot slot : PartSlot.TIRES) {
            CustomPart tire = build().part(slot);
            if (tire != null) {
                count[(switch (tire.id()) {
                    case "tire_sport", "tire_slick" -> Upgrades.Tires.SPORT;
                    case "tire_winter" -> Upgrades.Tires.WINTER;
                    case "tire_mud", "tire_all_terrain" -> Upgrades.Tires.OFF_ROAD;
                    default -> Upgrades.Tires.STOCK;
                }).ordinal()]++;
            }
        }
        for (Upgrades.Tires kind : Upgrades.Tires.values()) {
            if (count[kind.ordinal()] >= 3) {
                return kind;
            }
        }
        return Upgrades.Tires.STOCK;
    }

    /** (What the tires grip with on a dry road is in its braking, turning and acceleration already.) */
    @Override
    protected double tireGrip() {
        BuildStats stats = stats();
        double wet = switch (RoadWeather.at(this)) {
            case WET, STORM -> 1.0 + stats.wet;
            case SNOW, ICE -> 1.0 + stats.snow * (stats.snow > 0.0 ? 0.35 : 1.0);
            default -> 1.0;
        };
        return Math.max(0.3, wet) * (1.0 + stats.downforce * Math.min(1.0, sqr(getDeltaMovement().horizontalDistance())));
    }

    private static double sqr(double n) {
        return n * n;
    }

    @Override
    protected double tireWear() {
        return 0.6 + 0.4 * Math.max(0.0, stats().grip); // the stickier, the sooner they're gone
    }

    @Override
    protected double engineWear() {
        Fitted engine = build().get(PartSlot.ENGINE);
        return engine == null ? 1.0 : engine.grade().wear * (isBoosting() ? 3.0 : 1.0);
    }

    @Override
    public boolean hasPart(Part part) {
        Build build = build();
        return switch (part) {
            case OIL -> build.has(PartSlot.ENGINE) && !isElectric();
            case ENGINE -> build.has(PartSlot.ENGINE);
            case TIRES -> PartSlot.TIRES.stream().anyMatch(build::has);
            case BRAKES -> PartSlot.BRAKES.stream().anyMatch(build::has);
            case GLASS -> build.has(PartSlot.WINDSHIELD);
            case LIGHTS -> build.has(PartSlot.HEADLIGHTS) || build.has(PartSlot.TAILLIGHTS);
            default -> true;
        };
    }

    @Override
    public int seatCount() {
        return build().has(PartSlot.SEATS) ? frame().seats.size() : 0;
    }

    @Override
    public Vec3 seatOffset(int index) {
        List<float[]> seats = frame().seats;
        float[] hips = seats.get(Mth.clamp(index, 0, seats.size() - 1));
        // A seated player hangs 1.65 pixels below where they're attached.
        return new Vec3(-hips[0] / 16.0, (hips[1] + layout().rise(hips[2]) - 1.65) / 16.0, -hips[2] / 16.0);
    }

    @Override
    public int storageRows() {
        return stats().storageRows;
    }

    @Override
    public String storageKey() {
        CustomPart rear = build().part(PartSlot.REAR_BODY);
        return switch (rear == null ? "" : rear.id()) {
            case "rear_bed", "rear_flatbed" -> "container.reikocars.truck_bed";
            case "rear_wagon", "rear_panel" -> "container.reikocars.cargo_area";
            case "", "rear_tube" -> "container.reikocars.roof_rack";
            default -> "container.reikocars.trunk";
        };
    }

    @Override
    public double wheelRadius() {
        return frame().frontWheel / 16.0;
    }

    @Override
    public boolean hasTowBall() {
        return stats().towBall;
    }

    @Override
    protected double towedSpeed() {
        return 0.84 + 0.16 * stats().carry;
    }

    @Override
    protected double towedAcceleration() {
        return 0.6 + 0.4 * stats().carry;
    }

    @Override
    public Vec3 hitchOffset() {
        float back = frame().tail + (carType() == CarType.HAULER_FRAME ? 2.8F : 4.0F);
        return new Vec3(0.0, TrailerType.BALL_HEIGHT / 16.0, -back / 16.0);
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

    @Override
    public float enginePitch() {
        return stats().pitch;
    }

    @Override
    public float engineVolume() {
        return stats().loudness;
    }

    @Override
    public float hornPitch() {
        if (build().has(PartSlot.ROOF_EXTRA, "roofext_horns")) {
            return 0.55F;
        }
        return switch (carType()) {
            case MICRO_FRAME -> 1.4F;
            case TRIKE_FRAME -> 1.3F;
            case BUGGY_FRAME, COMPACT_FRAME -> 1.2F;
            case SPORT_FRAME, ROADSTER_FRAME -> 1.12F;
            case CRUISER_FRAME, LIMO_FRAME, HOT_ROD_FRAME -> 0.9F;
            case PICKUP_FRAME, VAN_FRAME, OFF_ROAD_FRAME -> 0.85F;
            case HAULER_FRAME -> 0.7F;
            default -> 1.0F;
        };
    }

    @Override
    public boolean openTop() {
        return !build().isCovered();
    }

    @Override
    protected double crashShare() {
        return stats().crashShare;
    }

    // ---- whether it goes ----

    @Override
    public boolean canRun() {
        return stats().canRun() && !isBatteryFlat();
    }

    @Override
    protected Component cantRunMessage() {
        List<BuildStats.Problem> problems = stats().problems;
        if (problems.isEmpty()) {
            return Component.translatable("custom.reikocars.flat_battery");
        }
        return problems.size() == 1 ? problems.getFirst().text()
                : Component.translatable("custom.reikocars.problem.and_more", problems.getFirst().text(), problems.size() - 1);
    }

    /** An empty frame's called what its item is; with anything on it, it's somebody's custom car. */
    @Override
    public Component kindName() {
        return build().isEmpty() ? Component.translatable("item.reikocars." + carType().id())
                : past() == Past.WRECK ? Component.translatable("custom.reikocars.wreck", super.kindName()) : super.kindName();
    }

    @Override
    protected Component getTypeName() {
        return past() == Past.WRECK ? kindName() : super.getTypeName();
    }

    /** Whether it's moving too fast to work on. */
    public boolean isMoving() {
        return (level().isClientSide ? Math.abs(displaySpeed()) : moved) > 0.03;
    }

    /** How fast it's going along the road, in blocks a tick, on the server. */
    double roadSpeed() {
        return moved;
    }

    // ---- driving it, on the server ----

    @Override
    protected void afterDriving(double blocks) {
        moved = blocks;
        BuildStats stats = stats();
        boolean running = isEngineRunning();
        boolean boosting = running && nitrousHeld && nitrous > 0.0F && stats.nitrous > 0 && blocks > 0.02;
        if (getControllingPassenger() == null) {
            nitrousHeld = false;
        }
        if (boosting != isBoosting()) {
            entityData.set(DATA_BOOSTING, boosting);
            if (boosting) {
                level().playSound(null, getX(), getY() + 0.4, getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5F, 1.7F);
                com.reiko.cars.advancement.CarAdvancements.award(driver(), "nitrous");
            }
        }
        if (boosting) {
            setNitrous(nitrous - 1.0F / stats.nitrous);
        }
        if (tickCount % 20 == 0) {
            checkRestored();
        }
        warmUp(stats, running, boosting, blocks);
        if (running && !isElectric() && CarsConfig.get(CarsConfig.CAR_BATTERIES) && stats.battery > 0.0) {
            setCharge(charge + (float) (0.008 * stats.charging / stats.battery));
            if (charge <= 0.0F) {
                tell(Component.translatable("custom.reikocars.flat_battery"));
            }
        }
        if (blocks > 0.08 && tickCount % 20 == 0) {
            shakeLoose(blocks);
        }
    }

    @Nullable
    private ServerPlayer driver() {
        return getControllingPassenger() instanceof ServerPlayer player ? player : null;
    }

    private void tell(Component message) {
        if (driver() != null) {
            driver().displayClientMessage(message, true);
        }
    }

    /** The engine warms toward what it settles at, working as hard as it is; an idle one cools off. */
    private void warmUp(BuildStats stats, boolean running, boolean boosting, double blocks) {
        if (!CarsConfig.get(CarsConfig.OVERHEATING) || !running && heat <= COLD + 0.5F) {
            return;
        }
        float before = heat;
        double load = 0.25 + 0.75 * Math.min(1.0, blocks / Math.max(0.1, stats.topSpeed * CarsConfig.get(CarsConfig.SPEED)));
        if (trailer() != null) {
            load *= 1.2;
        }
        double target = running ? 40.0 + 60.0 * stats.heat * load * (boosting ? 1.3 : 1.0) : COLD;
        setHeat((float) (heat + (target - heat) * (target > heat ? 0.0025 : 0.0015)));
        if (before < HOT && heat >= HOT) {
            tell(Component.translatable("custom.reikocars.hot"));
        } else if (before < OVERHEATED && heat >= OVERHEATED) {
            tell(Component.translatable("custom.reikocars.overheated"));
            level().playSound(null, getX(), getY() + 0.5, getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.NEUTRAL, 0.8F, 0.8F);
        }
        if (running && heat > OVERHEATED) {
            CarCondition worn = condition();
            setCondition(worn.with(Part.ENGINE, worn.engine() - Math.min(40.0F, heat - OVERHEATED) * 1.0E-5F * (float) CarsConfig.get(CarsConfig.WEAR)));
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
        List<PartSlot> hit = ahead > 0.6 ? List.of(PartSlot.FRONT_BUMPER, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.HOOD, PartSlot.FENDERS, PartSlot.RADIATOR)
                : ahead < -0.6 ? List.of(PartSlot.REAR_BUMPER, PartSlot.TAILLIGHTS, PartSlot.SPOILER, PartSlot.EXHAUST_TIPS,
                        PartSlot.EXHAUST)
                : left > 0.0 ? List.of(PartSlot.DOOR_FL, PartSlot.DOOR_RL, PartSlot.MIRRORS, PartSlot.SKIRTS)
                : List.of(PartSlot.DOOR_FR, PartSlot.DOOR_RR, PartSlot.MIRRORS, PartSlot.SKIRTS);
        double hard = impact * (0.4 + 0.6 * stats().crashShare);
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
    }

    /** Steam from under the hood of an engine that's too hot, and flames out of the back on nitrous. */
    @Override
    protected void afterClientTick() {
        if (heat() > HOT + 4.0F && tickCount % (heat() > OVERHEATED ? 2 : 5) == 0) {
            Vec3 at = partPosition(PartSlot.ENGINE);
            level().addParticle(ParticleTypes.CLOUD, at.x + (random.nextDouble() - 0.5) * 0.6, at.y + 0.5, at.z + (random.nextDouble() - 0.5) * 0.6,
                    getDeltaMovement().x * 0.5, 0.08, getDeltaMovement().z * 0.5);
        }
        if (isBoosting()) {
            spit(ParticleTypes.SOUL_FIRE_FLAME, 0.12);
        }
        backfire();
    }

    /** Exhaust tips with a spark in them light what's left in the pipes when the driver lifts off, going fast, after pulling hard. */
    private void backfire() {
        double pace = Math.abs(displaySpeed());
        CustomPart tips = build().part(PartSlot.EXHAUST_TIPS);
        if (tips == null || tips.stat("flames") <= 0.0F || !isEngineRunning() || isElectric()) {
            pulling = 0;
        } else if (pace > paceBefore + 1.0E-4) {
            pulling = Math.min(pulling + 1, 40);
        } else if (pace < paceBefore - 0.002 && pulling >= 10 && pace > 0.3 * topSpeed()) {
            pulling = 0;
            flames = 5 + random.nextInt(5);
            level().playLocalSound(getX(), getY() + 0.4, getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.7F, 0.6F + random.nextFloat() * 0.2F, false);
            level().playLocalSound(getX(), getY() + 0.4, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.35F, 1.5F, false);
        }
        paceBefore = pace;
        if (flames > 0) {
            flames--;
            for (int i = 0; i < 3; i++) {
                spit(ParticleTypes.FLAME, 0.10 + 0.08 * i);
            }
        }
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
        if (CustomPartItem.of(held) != null || WrenchItem.isWrench(held) || held.getItem() instanceof DyeItem || held.getItem() instanceof WireBrushItem) {
            return InteractionResult.sidedSuccess(client); // the client says which part they're pointing at: see CustomCarActionPayload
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
                setNitrous(nitrous + 0.25F);
                held.consume(1, player);
                top(player, "custom.reikocars.nitrous_filled", nitrous, PartSlot.NITROUS);
            }
            return InteractionResult.sidedSuccess(client);
        }
        InteractionResult result = super.interact(player, hand);
        if (result == InteractionResult.PASS && seatCount() == 0 && hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive()) {
            if (!client) {
                player.displayClientMessage(Component.translatable("custom.reikocars.no_seats"), true);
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
        return stack;
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = super.getPickResult();
        dress(stack);
        if (color() != carType().defaultColor) {
            stack.set(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(color(), false));
        }
        return stack;
    }

    private void dress(ItemStack stack) {
        if (!build().isEmpty()) {
            stack.set(ModDataComponents.BUILD.get(), build());
        }
        if (frameRust() > Rust.CLEAN) {
            stack.set(ModDataComponents.RUST.get(), frameRust());
        }
        if (past() != Past.NEW) {
            stack.set(ModDataComponents.PAST.get(), past());
        }
    }

    /** Puts on what {@code stack} was picked up with. Before its fuel, which needs a tank to go in. */
    public void setUpFrom(ItemStack stack) {
        setBuild(stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY));
        setFrameRust(stack.getOrDefault(ModDataComponents.RUST.get(), Rust.CLEAN));
        setPast(stack.getOrDefault(ModDataComponents.PAST.get(), Past.NEW));
        if (build().has(PartSlot.BATTERY)) {
            setCharge(stack.getOrDefault(ModDataComponents.CHARGE.get(), 1.0F));
        }
        if (build().has(PartSlot.NITROUS)) {
            setNitrous(stack.getOrDefault(ModDataComponents.NITROUS.get(), 1.0F));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        Build.CODEC.encodeStart(NbtOps.INSTANCE, build()).result().ifPresent(saved -> tag.put("Build", saved));
        tag.putFloat("Heat", heat);
        tag.putFloat("Charge", charge);
        tag.putFloat("Nitrous", nitrous);
        if (frameRust() > Rust.CLEAN) {
            tag.putInt("FrameRust", frameRust());
        }
        if (past() != Past.NEW) {
            tag.putString("Past", past().getSerializedName());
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
        entityData.set(DATA_HEAT, heat);
        setCharge(tag.getFloat("Charge"));
        setNitrous(tag.getFloat("Nitrous"));
        setFrameRust(tag.getInt("FrameRust"));
        setPast(Past.CODEC.byName(tag.getString("Past"), Past.NEW));
    }
}
