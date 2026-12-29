package com.reiko.cars.weather;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Season;
import com.reiko.cars.config.CarsConfig;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Whose weather it is. With <a href="https://github.com/Reiko45/Reiko-s-Terrain-and-Weather">Reiko's Terrain and Weather</a> installed it's that
 * mod's: its calendar, its temperature, its snow in winter, and its storms, which can be over one place and not another; and cars go by them all.
 * Without it (or with its weather turned off, in its settings) it's the game's own, with this mod's {@link com.reiko.cars.climate.Seasons}.
 *
 * <p>Everything that asks the other mod anything goes through here, so there's one place that knows whether it's there. Should a later version
 * of it not have what's asked for, cars go back to doing without.
 */
public final class Outside {
    public static final String TERRAIN_AND_WEATHER = "reikos_weather";
    @Nullable
    private static OtherWeather other = find();
    /** The thread that's having it left out, for now: see {@link #without}. */
    @Nullable
    private static volatile Thread alone;

    private Outside() {
    }

    @Nullable
    private static OtherWeather find() {
        if (ModList.get() == null || !ModList.get().isLoaded(TERRAIN_AND_WEATHER)) {
            return null;
        }
        try {
            return new com.reiko.cars.compat.weather.TerrainAndWeather();
        } catch (LinkageError e) {
            return lost(e);
        }
    }

    @Nullable
    private static OtherWeather lost(LinkageError why) {
        ReikoCars.LOGGER.warn("Couldn't make sense of this version of Reiko's Terrain and Weather: cars will go by the game's own weather", why);
        other = null;
        return null;
    }

    /** What it says to {@code question}, or {@code otherwise} if it isn't doing the weather. */
    private static <T> T ask(Function<OtherWeather, T> question, T otherwise) {
        OtherWeather weather = other;
        if (weather == null || alone == Thread.currentThread()) {
            return otherwise;
        }
        try {
            return CarsConfig.get(CarsConfig.TERRAIN_AND_WEATHER) && weather.runs() ? question.apply(weather) : otherwise;
        } catch (LinkageError e) {
            lost(e);
            return otherwise;
        }
    }

    /** Whether the other mod's there at all. */
    public static boolean isInstalled() {
        return other != null;
    }

    /** Whether it's the other mod's weather. */
    public static boolean isShared() {
        return ask(weather -> true, false);
    }

    @Nullable
    public static Season season(Level level) {
        return ask(weather -> weather.season(level), null);
    }

    /** How warm it is at {@code pos}, in degrees C, or NaN if that's for this mod to say. */
    public static float air(Level level, BlockPos pos) {
        return ask(weather -> weather.air(level, pos), Float.NaN);
    }

    /** Whether it's raining, or snowing, as far as the sky over {@code pos} goes: as {@link Level#isRaining}, but for storms that are only over some places. */
    public static boolean falling(Level level, BlockPos pos) {
        return level.isRaining() || ask(weather -> weather.stormOver(level, pos), false);
    }

    /** What else is going on in the sky there, or null if it's the game's own weather. */
    @Nullable
    public static Sky sky(Level level, BlockPos pos) {
        return ask(weather -> weather.sky(level, pos), null);
    }

    /** Whether there's a thunderstorm over {@code pos}. */
    public static boolean storming(Level level, BlockPos pos) {
        Sky sky = sky(level, pos);
        return sky == null ? level.isThundering() : sky.isStorm();
    }

    public static boolean warmsPeople() {
        return ask(OtherWeather::warmsPeople, false);
    }

    @Nullable
    public static OtherWeather.Pull twister(CarEntity car) {
        return ask(weather -> weather.twister(car), null);
    }

    /** Does {@code what} as if the other mod weren't there. (For trying things out: this mod's own seasons still have to work.) */
    public static void without(Runnable what) {
        Thread before = alone;
        alone = Thread.currentThread();
        try {
            what.run();
        } finally {
            alone = before;
        }
    }
}
