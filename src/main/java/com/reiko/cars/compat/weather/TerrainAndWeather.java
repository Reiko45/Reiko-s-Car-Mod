package com.reiko.cars.compat.weather;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Season;
import com.reiko.cars.weather.OtherWeather;
import com.reiko.cars.weather.Sky;
import com.reiko.weather.config.WeatherConfig;
import com.reiko.weather.entity.TornadoEntity;
import com.reiko.weather.network.SyncedWeather;
import com.reiko.weather.registry.ModEntities;
import com.reiko.weather.temperature.Temperature;
import com.reiko.weather.temperature.TemperatureEffects;
import com.reiko.weather.weather.Breezes;
import com.reiko.weather.weather.Climate;
import com.reiko.weather.weather.CustomWeathers;
import com.reiko.weather.weather.LocalWeather;
import com.reiko.weather.weather.Microclimate;
import com.reiko.weather.weather.Precip;
import com.reiko.weather.weather.RegionalWeather;
import com.reiko.weather.weather.StormLength;
import com.reiko.weather.weather.WeatherManager;
import com.reiko.weather.weather.WeatherProfile;
import com.reiko.weather.weather.WeatherState;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Reiko's Terrain and Weather, as cars see it. Nothing but {@link com.reiko.cars.weather.Outside} goes near this, and only when that mod's there. */
public final class TerrainAndWeather implements OtherWeather {
    /** How far off a tornado can be and still be worth asking about, in blocks. */
    private static final double REACH = 80.0;
    private static final int LOOKS_EVERY = 20;
    /** The thread that's asking what a tornado does to a car. (Any other time, tornadoes leave cars to {@link com.reiko.cars.weather.Blown}.) */
    @Nullable
    private static volatile Thread asking;
    /** The tornadoes there are in each level, as of a moment ago. */
    private static final Map<Level, Seen> SEEN = new WeakHashMap<>();

    private record Seen(long when, List<? extends TornadoEntity> all) {
    }

    @Override
    public boolean runs() {
        return WeatherConfig.SPEC.isLoaded() && WeatherConfig.ENABLED.get();
    }

    @Nullable
    @Override
    public Season season(Level level) {
        if (!level.dimensionType().natural() || !level.dimensionType().hasSkyLight()) {
            return null;
        }
        com.reiko.weather.weather.Season season = level.isClientSide ? SyncedWeather.season() : WeatherManager.seasonInfo().season();
        return season == null ? null : Season.valueOf(season.name());
    }

    @Override
    public float air(Level level, BlockPos pos) {
        return Temperature.ambient(level, pos, local(level, pos));
    }

    /** (It takes Serene Seasons to have made the biomes themselves colder, which it doesn't.) */
    @Override
    public boolean leavesYearOut() {
        return com.reiko.weather.weather.Seasons.temperatureShift() == 0.0F;
    }

    @Override
    public boolean stormOver(Level level, BlockPos pos) {
        return RegionalWeather.cellRainsAt(level, pos);
    }

    /** What the weather is at {@code pos}: the server knows, and a client works it out from what it's been told, as that mod does for the camera. */
    @Nullable
    private static LocalWeather local(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            return WeatherManager.local(level, pos);
        }
        if (!SyncedWeather.managed() || !WeatherManager.handles(level)) {
            return null;
        }
        Climate climate = Climate.at(level, pos);
        return Microclimate.apply(level, climate, pos.getX(), pos.getZ(), SyncedWeather.windAngle(), LocalWeather.resolve(SyncedWeather.type(),
                CustomWeathers.client(SyncedWeather.custom()), 1.0F, StormLength.pulse(SyncedWeather.type(), SyncedWeather.elapsed(), SyncedWeather.remaining()),
                SyncedWeather.cells(), climate, pos.getX() + 0.5, pos.getZ() + 0.5));
    }

    @Nullable
    @Override
    public Sky sky(Level level, BlockPos pos) {
        LocalWeather local = local(level, pos);
        if (local == null) {
            return null; // (another world, or it hasn't said yet: the game's own, then)
        }
        WeatherProfile is = local.profile();
        float much = local.intensity();
        WeatherState state = WeatherManager.activeState(level);
        float[] wind = Breezes.adjust(level, pos.getX(), pos.getZ(), state != null ? state.windAngle : SyncedWeather.windAngle(), is.wind * much);
        return new Sky(is.thunder * much, is.fog * much, wind[1], wind[0], is.hail ? much : 0.0F,
                Math.max(is.glazeGround ? 0.8F : 0.0F, 0.5F * is.rateOf(Precip.SLEET)) * much,
                (is.rateOf(Precip.SAND) + 0.4F * is.rateOf(Precip.DUST)) * much * 0.5F, is.rateOf(Precip.ASH) * much);
    }

    @Override
    public boolean warmsPeople() {
        return TemperatureEffects.enabled();
    }

    @Nullable
    @Override
    public Pull twister(CarEntity car) {
        TornadoEntity worst = null;
        double nearest = Double.MAX_VALUE;
        for (TornadoEntity each : twisters(car)) {
            double off = Math.hypot(each.getX() - car.getX(), each.getZ() - car.getZ());
            // (Dust devils and the like are nothing to a car.)
            if (each.isAlive() && !each.kind().small() && each.strength() > 0.05F && off < nearest && off < each.influenceRadius()) {
                worst = each;
                nearest = off;
            }
        }
        if (worst == null) {
            return null;
        }
        Thread before = asking;
        asking = Thread.currentThread();
        try {
            Vec3 way = TornadoEntity.suction(worst, car, worst.strength());
            return way == null ? null : new Pull(way, worst.rating() < 0 ? 0.5F * worst.strength() : worst.intensity() * worst.strength());
        } finally {
            asking = before;
        }
    }

    private List<? extends TornadoEntity> twisters(CarEntity car) {
        Level level = car.level();
        long now = level.getGameTime();
        synchronized (SEEN) {
            Seen last = SEEN.get(level);
            if (last == null || now - last.when >= LOOKS_EVERY || now < last.when) {
                // (On a client only the car its player's driving asks, so round that will do.)
                last = new Seen(now, level instanceof net.minecraft.server.level.ServerLevel server ? server.getEntities(ModEntities.TORNADO.get(), each -> true)
                        : level.getEntities(ModEntities.TORNADO.get(), car.getBoundingBox().inflate(REACH, 400.0, REACH), each -> true));
                SEEN.put(level, last);
            }
            return last.all;
        }
    }

    /** For trying things out: there's a new tornado, to be noticed straight away. */
    public static void lookAgain() {
        synchronized (SEEN) {
            SEEN.clear();
        }
    }

    /** What {@code degrees} C feels like to somebody dressed as {@code who} is, as that mod has it: warm things help in the cold, and don't in the heat. */
    public static float dressed(LivingEntity who, float degrees) {
        float wears = Temperature.insulation(who);
        float feels = degrees + (degrees < 18.0F ? Math.min(wears, 18.0F - degrees) : wears * 0.5F);
        return who.hasEffect(MobEffects.FIRE_RESISTANCE) ? Math.min(feels, 30.0F) : feels;
    }

    /** Whether it's this that's asking what a tornado does to something, and not that mod about to do it. */
    public static boolean isAsking() {
        return asking == Thread.currentThread();
    }
}
