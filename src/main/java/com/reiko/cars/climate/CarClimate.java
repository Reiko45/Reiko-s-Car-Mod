package com.reiko.cars.climate;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Glass.Climate;
import com.reiko.cars.climate.Glass.WiperSetting;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.weather.RoadWeather;
import com.reiko.cars.weather.Sky;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The weather, as one car has it: how warm it is out, and what that does to its tires; what's on its windows, which fog up with people
 * breathing in the cold and the rain, frost over standing out on a cold night, and get muddy; and what its wipers, its heater and its air
 * conditioning do about that. The server works it out and tells the clients (see {@link Glass}); the temperature they each work out themselves.
 */
public final class CarClimate {
    /** Every so many ticks, and what share of a second that is. */
    private static final int STEP = 10;
    private static final float SECONDS = STEP / 20.0F;
    /** At this much on the glass and over, there's next to nothing to be seen through it. */
    private static final float BLIND = 0.75F;

    private final CarEntity car;
    private float air = Air.MILD;
    private long airAt = Long.MIN_VALUE;
    @Nullable
    private Sky sky;
    private long skyAt = Long.MIN_VALUE;
    // On the server:
    private float fog;
    private float frost;
    private float mess;
    private float rest;
    private float fluid = 1.0F;
    private WiperSetting wipers = WiperSetting.AUTO;
    private Climate climate = Climate.OFF;
    private int washing;
    /** How warm it is inside, in degrees C, and how warm a finished car's engine is, 0 to 1. */
    private float cabin = Air.MILD;
    private float engine;
    private boolean fogged;
    /** How long it's been since it was too hot, in ticks, for as long as the heater's been on: see {@link #heaterHelps}. */
    private float hottest;
    /** The black ice under it was looked for on this tick, and whether there was any. */
    private int iceTick = -1;
    private boolean ice;
    private int aheadTick = -1;
    private boolean ahead;

    public CarClimate(CarEntity car) {
        this.car = car;
    }

    // ---- how warm it is out ----

    /** The temperature outside it, in degrees C. */
    public float air() {
        long now = car.level().getGameTime();
        if (airAt == Long.MIN_VALUE || now - airAt >= 40 || now < airAt) {
            boolean first = airAt == Long.MIN_VALUE;
            airAt = now;
            float is = Air.at(car.level(), BlockPos.containing(car.getX(), car.getY() + 1.0, car.getZ()));
            // (Under a bridge, or through a doorway, it isn't warm and cold by turns.)
            air = first || Math.abs(is - air) > 40.0F ? is : air + (is - air) * 0.35F;
        }
        return air;
    }

    /** What the sky's throwing at it besides the rain, or null when it's the game's own weather. */
    @Nullable
    public Sky sky() {
        long now = car.level().getGameTime();
        if (skyAt == Long.MIN_VALUE || now - skyAt >= 20 || now < skyAt) {
            skyAt = now;
            sky = Outside.sky(car.level(), BlockPos.containing(car.getX(), car.getY() + 1.0, car.getZ()));
        }
        return sky;
    }

    /** For trying things out: that's what it's like, until it's next looked at, {@code ticks} from now. */
    public void setSky(@Nullable Sky is, int ticks) {
        sky = is;
        skyAt = car.level().getGameTime() - 20 + Math.min(20, ticks);
    }

    /** For trying things out: the temperature's {@code degrees}, until it's next looked at, {@code ticks} from now. */
    public void setAir(float degrees, int ticks) {
        air = degrees;
        airAt = car.level().getGameTime() - 40 + ticks;
    }

    /** What the cold (or the heat) leaves the tires of their grip: rubber made for summer goes hard in the cold, and winter's goes soft in the heat. */
    public double tires() {
        double much = CarsConfig.get(CarsConfig.TEMPERATURE);
        if (much <= 0.0 || !car.isOnTires()) {
            return 1.0;
        }
        return Math.max(0.5, 1.0 - much * lost(car.tireKind(), air()));
    }

    /** The share of their grip that {@code tires} lose at {@code air} degrees C. */
    public static double lost(Upgrades.Tires tires, float air) {
        return switch (tires) {
            case STOCK -> Mth.clamp((5.0 - air) * 0.010, 0.0, 0.12);
            case SPORT -> Mth.clamp((10.0 - air) * 0.014, 0.0, 0.25);
            case OFF_ROAD -> Mth.clamp((2.0 - air) * 0.006, 0.0, 0.06);
            case WINTER -> Mth.clamp((air - 20.0) * 0.008, 0.0, 0.12);
        };
    }

    /** How many degrees hotter the air makes an engine that's working: nothing till it's hotter out than most places get. */
    public double heatsEngine(float bears) {
        // (Another mod's deserts aren't as hot as this one's, for people's sake. Engines boil in them all the same.)
        double over = !Outside.isShared() ? air() - 28.0 : (car.level().dimensionType().ultraWarm() ? Math.max(air(), 50.0F) : air()) - 23.0;
        return Math.max(0.0, over) * 1.8 * CarsConfig.get(CarsConfig.TEMPERATURE) * (1.0 - bears);
    }

    /** Whether it's on ice nobody can see: on a bridge, in the cold, at night or in the wet. Patches of it. */
    public boolean onBlackIce() {
        if (car.tickCount != iceTick) {
            iceTick = car.tickCount;
            ice = CarsConfig.get(CarsConfig.BLACK_ICE) && air() <= 1.0F && car.onGround() && isBlackIce(car.level(), car.getOnPos());
        }
        return ice;
    }

    /** Whether the road at {@code pos} would have it, were it cold enough: there's nothing under it to keep it warm, and it's dark, or wet. */
    static boolean isBlackIce(Level level, BlockPos pos) {
        BlockState road = level.getBlockState(pos);
        if (road.isAir() || Mth.cos(level.getTimeOfDay(1.0F) * Mth.TWO_PI) > 0.1F && !Outside.falling(level, pos.above()) || level.getBrightness(LightLayer.SKY, pos.above()) < 12
                || !isOpen(level, pos.below(2)) || !isOpen(level, pos.below()) && !isOpen(level, pos.below(3))) {
            return false;
        }
        return isPatch(pos.getX(), pos.getZ());
    }

    /** Three blocks by three of it here, and none there: about half of a bridge, and always the same places. */
    public static boolean isPatch(int x, int z) {
        long spot = Math.floorDiv(x, 3) * 73_428_767L ^ Math.floorDiv(z, 3) * 912_931L;
        spot = (spot ^ spot >>> 13) * 0x5BD1E995L;
        return ((spot ^ spot >>> 15) & 7) < 4;
    }

    private static boolean isOpen(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Whether there's any on the road a little way ahead, for its driver to be told. */
    public boolean icyAhead() {
        if (car.tickCount != aheadTick) {
            aheadTick = car.tickCount;
            ahead = false;
            net.minecraft.world.phys.Vec3 going = car.getDeltaMovement().multiply(1.0, 0.0, 1.0);
            if (CarsConfig.get(CarsConfig.BLACK_ICE) && air() <= 1.0F && car.isOnTires() && going.lengthSqr() > 0.01) {
                going = going.normalize();
                BlockPos road = car.getOnPos();
                for (int far = 6; far <= 24 && !ahead; far += 3) {
                    ahead = isBlackIce(car.level(), road.offset(Mth.floor(going.x * far), 0, Mth.floor(going.z * far)));
                }
            }
        }
        return ahead;
    }

    // ---- its windows ----

    /** What's on them, as everyone knows it. */
    public Glass glass() {
        return Glass.unpack(car.glassState());
    }

    private void send() {
        int packed = new Glass(fog, frost, mess, rest, fluid, washing > 0, wipers, climate).pack();
        if (packed != car.glassState()) {
            car.setGlassState(packed);
        }
    }

    /** Whether it has a windshield for anything to be on. (One with no roof over it doesn't fog up, but it does get muddy.) */
    private boolean glazed() {
        return car.hasWipers() && CarsConfig.get(CarsConfig.FOGGY_WINDOWS);
    }

    /** A tick of it on the server, going {@code moved} blocks. */
    public void tick(double moved) {
        Chains.tick(car, moved);
        if (washing > 0) {
            washing--;
        }
        if ((car.tickCount + car.getId()) % STEP == 0) {
            step(moved);
        }
        send();
    }

    /** Half a second of it. */
    public void step(double moved) {
        float out = air();
        boolean running = car.isEngineRunning();
        boolean second = (car.tickCount + car.getId()) % 20 == 0;
        ClimateUnit unit = car.climateUnit();
        if (!unit.has(climate)) {
            climate = Climate.OFF;
        }
        CustomCar custom = car instanceof CustomCar built ? built : null;
        engine = Mth.approach(engine, running ? 1.0F : 0.0F, SECONDS / (running ? 45.0F : 200.0F));
        float warm = !running ? 0.0F : car.isElectric() ? 1.0F : custom != null && CarsConfig.get(CarsConfig.OVERHEATING) ? Mth.clamp((custom.heat() - 32.0F) / 25.0F, 0.0F, 1.0F) : engine;
        Climate doing = running ? doing(unit) : Climate.OFF;
        cabin(out, doing, unit, warm);
        if (custom != null && second) {
            Coolant.second(custom, running);
            heaterHelps(custom, doing);
        }
        if (!glazed()) {
            fog = frost = mess = rest = 0.0F;
            fogged = false;
            return;
        }
        boolean falling = RoadWeather.precipitation(car);
        int riders = car.getPassengers().size();
        // The heater needs a warm engine; a fan and the air conditioning don't.
        float blows = doing == Climate.WARM ? unit.warms() * vents(unit) * (unit.fan() ? 1.0F : 0.15F + 0.85F * warm) : 0.0F;
        float dries = doing == Climate.COOL && !unit.dry() ? unit.cools() * vents(unit) : 0.0F;
        float airy = car.airy();
        Sky sky = sky();
        fog(out, falling || sky != null && sky.fog() > 0.5F && sky.grit() <= 0.0F && sky.ash() <= 0.0F, riders, blows, dries, airy);
        frost(out, moved, running, blows * (unit.fan() ? 0.1F : 1.0F), sky == null ? 0.0F : sky.sleet());
        wipe(falling, running);
        driver();
    }

    /** How much of what it blows gets out of the vents, for one that blows through a dashboard: see {@link com.reiko.cars.dashboard.DashDesign#air}. */
    private float vents(ClimateUnit unit) {
        return !unit.fan() && !unit.dry() && car instanceof CustomCar custom ? custom.ownDash().air() : 1.0F;
    }

    /** What it's really doing, set as it is: an automatic one clears the windows first, and then sees to whoever's inside. */
    private Climate doing(ClimateUnit unit) {
        if (climate != Climate.AUTO) {
            return climate;
        }
        float out = air();
        return frost > 0.0F || out < 14.0F || fog > 0.0F && out < 20.0F ? Climate.WARM : fog > 0.0F || out > 25.0F ? Climate.COOL : Climate.OFF;
    }

    private void cabin(float out, Climate doing, ClimateUnit unit, float warm) {
        boolean sun = out > 18.0F && car.level().isDay() && !car.level().isRaining() && car.level().canSeeSky(car.blockPosition().above(2));
        // (Where the heat's something people can die of, they'll have wound the windows down.)
        boolean theirs = Outside.warmsPeople();
        float settles = out + (sun ? theirs ? 3.0F : 8.0F : 1.0F) * (1.0F - car.airy());
        if (doing == Climate.COOL) {
            boolean damp = unit.dry() && Seasons.precipitation(car.level(), car.blockPosition()) != net.minecraft.world.level.biome.Biome.Precipitation.NONE;
            settles = Mth.lerp(Math.min(1.0F, unit.cools() * vents(unit) * (damp ? 0.15F : 0.9F)), settles, Math.min(settles, 20.0F));
        } else if (doing == Climate.WARM && !unit.fan()) {
            settles += 25.0F * warm * Math.min(1.0F, unit.warms() * vents(unit)) * (out > 24.0F ? 0.5F : 1.0F);
            settles = out < 24.0F ? Math.min(settles, 24.0F) : settles;
        }
        cabin += (settles - cabin) * 0.03F;
        // Sitting in an oven's hard work.
        if (cabin > 40.0F && !theirs && car.hasCab() && car.tickCount % 40 < STEP && CarsConfig.get(CarsConfig.TEMPERATURE) > 0.0) {
            for (Entity rider : car.getPassengers()) {
                if (rider instanceof Player player && !player.getAbilities().invulnerable) {
                    player.causeFoodExhaustion(0.10F + 0.012F * (cabin - 40.0F));
                }
            }
        }
    }

    private void fog(float out, boolean falling, int riders, float blows, float dries, float airy) {
        float cold = Mth.clamp((15.0F - out) / 20.0F, 0.0F, 1.0F);
        float damp = falling ? 0.4F : 0.0F;
        float most = Math.min(1.0F, cold * 1.15F + damp * 1.4F) * (1.0F - airy);
        if (riders > 0 && fog < most) {
            fog = Math.min(most, fog + SECONDS * (0.012F + 0.005F * Math.min(4, riders)) * (0.35F + cold + damp));
        } else if (fog > most) {
            fog = Math.max(most, fog - SECONDS * 0.03F);
        }
        fog = Math.max(0.0F, fog - SECONDS * (0.16F * blows + 0.22F * dries + 0.10F * airy));
    }

    /** ({@code sleet} is rain that freezes where it lands, and that's on the windshield, driving or not.) */
    private void frost(float out, double moved, boolean running, float blows, float sleet) {
        boolean open = car.level().getBrightness(LightLayer.SKY, BlockPos.containing(car.getX(), car.getY() + 1.0, car.getZ())) > 11;
        if (!running && moved < 0.01 && out <= 1.0F && open) {
            float most = Mth.clamp(0.45F - out * 0.09F, 0.0F, 1.0F);
            if (frost < most) {
                frost = Math.min(most, frost + SECONDS * 0.006F * Mth.clamp(0.4F - out / 12.0F, 0.4F, 1.2F));
            }
        }
        if (sleet > 0.0F && open && out <= 3.0F) {
            frost = Math.max(frost, Math.min(0.9F, frost + SECONDS * 0.03F * sleet));
        }
        float thaws = Math.max(0.0F, out - 1.0F) * 0.004F + (running ? 0.004F : 0.0F) + 0.055F * blows + (washing > 0 && fluid > 0.0F ? 0.03F : 0.0F);
        frost = Math.max(0.0F, frost - SECONDS * thaws);
        if (isWiping() && car.wiperBite() > 0.0F) {
            frost = Math.max(0.0F, frost - SECONDS * 0.05F * car.wiperBite());
        }
    }

    /** What the wipers do about the mud. */
    private void wipe(boolean falling, boolean running) {
        boolean squirts = washing > 0 && fluid > 0.0F && running;
        if (squirts) {
            fluid = Math.max(0.0F, fluid - SECONDS * 0.035F);
        }
        if (falling) {
            rest = Math.max(0.0F, rest - SECONDS * 0.006F);
            mess = Math.max(0.0F, mess - SECONDS * 0.006F);
        }
        if (isWiping() && mess > 0.0F) {
            mess = Math.max(0.0F, mess - SECONDS * car.wiperReach() * (squirts ? 0.5F : falling ? 0.3F : 0.03F));
        }
    }

    /** Whether the blades are going: they need the engine running, and glass that isn't frozen to them. */
    public boolean isWiping() {
        Glass glass = car.level().isClientSide ? glass() : null;
        WiperSetting set = glass == null ? wipers : glass.wipers();
        boolean wash = glass == null ? washing > 0 : glass.washing();
        float ice = glass == null ? frost : glass.frost();
        if (!car.isEngineRunning() || ice > 0.5F && car.wiperBite() <= 0.0F) {
            return false;
        }
        return wash || set == WiperSetting.SLOW || set == WiperSetting.FAST || set == WiperSetting.AUTO && RoadWeather.precipitation(car);
    }

    /** What the driver gets for it. */
    private void driver() {
        if (!(car.getControllingPassenger() instanceof ServerPlayer player)) {
            return;
        }
        float hides = Math.max(fog, frost);
        if (hides > BLIND) {
            fogged = true;
        } else if (hides < 0.1F && fogged) {
            fogged = false;
            CarAdvancements.award(player, "windows_cleared");
        }
        if (car.tickCount % 200 < STEP) {
            Season season = Seasons.of(car.level());
            if (season != null) {
                CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
                int seen = kept.getInt("reikocars_seasons") | 1 << season.ordinal();
                if (seen != kept.getInt("reikocars_seasons")) {
                    kept.putInt("reikocars_seasons", seen);
                    player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
                }
                CarAdvancements.reach(player, "seasons", Integer.bitCount(seen));
            }
        }
    }

    /** An old trick: with the engine boiling, the heater on full takes some of it into your lap. */
    private void heaterHelps(CustomCar custom, Climate doing) {
        float heat = custom.heat();
        if (doing != Climate.WARM || custom.climateUnit().fan()) {
            hottest = 0.0F;
        } else if (heat > CustomCar.OVERHEATED) {
            hottest = heat;
        } else if (hottest > 0.0F && heat < CustomCar.HOT) {
            hottest = 0.0F;
            if (Coolant.isHot(air()) && custom.getControllingPassenger() instanceof ServerPlayer driver) {
                CarAdvancements.award(driver, "heater_trick");
            }
        }
    }

    /** How many degrees what it's doing adds to a working engine's heat (or takes off it). */
    public double loadsEngine() {
        ClimateUnit unit = car.climateUnit();
        return switch (car.isEngineRunning() ? doing(unit) : Climate.OFF) {
            case WARM -> unit.fan() ? 0.0 : -9.0 * unit.warms();
            case COOL -> unit.dry() ? 0.0 : 6.0 * unit.cools();
            default -> 0.0;
        };
    }

    // ---- what's done to it ----

    /** Mud's been thrown up at it: {@code dirt} more on the whole car. */
    public void splatter(float dirt) {
        if (glazed()) {
            mess = Math.min(1.0F, mess + dirt * 4.0F);
            rest = Math.min(1.0F, rest + dirt * 4.0F);
        }
    }

    /** So much {@code dirt}'s been washed off the car, by the rain or by hand, and whether that's all there was. */
    public void washed(float dirt, boolean all) {
        mess = all ? 0.0F : Math.max(0.0F, mess - dirt * 3.0F);
        rest = all ? 0.0F : Math.max(0.0F, rest - dirt * 3.0F);
        if (all && dirt > 0.05F) {
            fluid = 1.0F; // (a car wash tops up the washers)
        }
    }

    /** What somebody's done with an ice scraper: true if there was anything to scrape. */
    boolean scrape() {
        if (frost <= 0.0F && car.snow() <= 0.0F) {
            return false;
        }
        frost = Math.max(0.0F, frost - 0.34F);
        if (car.snow() > 0.0F) {
            car.setSnow(car.snow() - 0.25F);
        }
        send();
        return true;
    }

    public float frost() {
        return car.level().isClientSide ? glass().frost() : frost;
    }

    boolean fillWashers() {
        if (fluid > 0.9F) {
            return false;
        }
        fluid = 1.0F;
        send();
        return true;
    }

    /** For trying things out. */
    public void set(float fog, float frost, float mess, float rest) {
        this.fog = fog;
        this.frost = frost;
        this.mess = mess;
        this.rest = rest;
        send();
    }

    public void setFluid(float fluid) {
        this.fluid = fluid;
        send();
    }

    public float cabin() {
        return cabin;
    }

    // ---- the driver's switches ----

    public void turnWipers(ServerPlayer player) {
        if (!car.hasWipers()) {
            return;
        }
        setWipers(wipers.next());
        player.displayClientMessage(Component.translatable("climate.reikocars.wipers." + wipers.name().toLowerCase(java.util.Locale.ROOT)), true);
        click(0.9F);
    }

    public void setWipers(WiperSetting setting) {
        wipers = setting;
        send();
    }

    /** The washers squirt for a moment longer: told every few ticks, for as long as the key's held. */
    public void squirt(ServerPlayer player) {
        if (!car.hasWipers() || !car.isEngineRunning()) {
            return;
        }
        if (fluid <= 0.0F) {
            player.displayClientMessage(Component.translatable("climate.reikocars.no_fluid"), true);
            return;
        }
        if (washing <= 0) {
            car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 0.5F, 1.7F);
        }
        washing = 25;
        send();
    }

    /** The heater and the air conditioning, one after the other; or with neither, the driver's sleeve on the windshield. */
    public void turnClimate(ServerPlayer player) {
        ClimateUnit unit = car.climateUnit();
        if (unit.isNone()) {
            climate = Climate.OFF;
            if (!car.hasCab()) {
                return;
            }
            if (fog <= 0.05F) {
                player.displayClientMessage(Component.translatable("climate.reikocars.no_heater"), true);
                return;
            }
            fog = Math.max(0.0F, fog - 0.4F);
            car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.WOOL_HIT, SoundSource.NEUTRAL, 0.6F, 1.4F);
            player.displayClientMessage(Component.translatable("climate.reikocars.sleeve"), true);
            send();
            return;
        }
        setClimate(unit.next(climate));
        String name = climate == Climate.WARM && unit.fan() ? "fan" : climate == Climate.COOL && unit.dry() ? "swamp" : climate.name().toLowerCase(java.util.Locale.ROOT);
        player.displayClientMessage(Component.translatable("climate.reikocars.climate." + name), true);
        click(1.2F);
    }

    public void setClimate(Climate setting) {
        climate = setting;
        send();
    }

    private void click(float pitch) {
        car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.LEVER_CLICK, SoundSource.NEUTRAL, 0.3F, pitch);
    }

    // ---- saving ----

    public void save(CompoundTag tag) {
        CompoundTag out = new CompoundTag();
        out.putFloat("Fog", fog);
        out.putFloat("Frost", frost);
        out.putFloat("Mess", mess);
        out.putFloat("Rest", rest);
        out.putFloat("Fluid", fluid);
        out.putByte("Wipers", (byte) wipers.ordinal());
        out.putByte("Setting", (byte) climate.ordinal());
        tag.put("Climate", out);
        if (car.chains() != 0) {
            tag.putInt("Chains", car.chains());
        }
    }

    public void load(CompoundTag tag) {
        CompoundTag in = tag.getCompound("Climate");
        fog = in.getFloat("Fog");
        frost = in.getFloat("Frost");
        mess = in.getFloat("Mess");
        rest = in.getFloat("Rest");
        fluid = in.contains("Fluid") ? in.getFloat("Fluid") : 1.0F;
        wipers = WiperSetting.values()[Math.floorMod(in.getByte("Wipers"), 4)];
        climate = Climate.values()[Math.floorMod(in.getByte("Setting"), 4)];
        car.setChains(tag.getInt("Chains"));
        send();
    }
}
