package com.reiko.cars.weather;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Season;
import com.reiko.cars.config.CarsConfig;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Whose weather it is. With <a href="https://github.com/Reiko45/Reiko-s-Terrain-and-Weather">Reiko's Terrain and Weather</a> installed it's that
 * mod's: its calendar, its temperature, its snow in winter, and its storms, which can be over one place and not another; and cars go by them all.
 * Without it (or with its weather turned off, in its settings) it's the game's own, with this mod's {@link com.reiko.cars.climate.Seasons}.
 *
 * <p>With Serene Seasons installed it's that mod's year instead of this one's, and its snow. The two get on: the weather mod goes by Serene
 * Seasons' calendar too, but leaves it to say how cold a winter is.
 *
 * <p>Everything that asks either of them anything goes through here, so there's one place that knows whether they're there. Should a later version
 * of one not have what's asked for, cars go back to doing without.
 */
public final class Outside {
    public static final String TERRAIN_AND_WEATHER = "reikos_weather";
    public static final String SERENE_SEASONS = "sereneseasons";
    /** What a snowfall's never warmer than, in degrees C. */
    private static final float SNOWY = -1.0F;
    /** What the weather mod makes of a whole one of the game's own degrees, in degrees C. */
    private static final float ITS_DEGREES = 16.0F;
    @Nullable
    private static OtherWeather other = find();
    @Nullable
    private static OtherSeasons year = findYear();
    /** The thread that's having them left out, for now: see {@link #without}. */
    @Nullable
    private static volatile Thread alone;

    private Outside() {
    }

    @Nullable
    private static OtherWeather find() {
        if (!has(TERRAIN_AND_WEATHER)) {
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

    @Nullable
    private static OtherSeasons findYear() {
        if (!has(SERENE_SEASONS)) {
            return null;
        }
        try {
            return new com.reiko.cars.compat.seasons.SereneYear();
        } catch (LinkageError e) {
            return lostYear(e);
        }
    }

    @Nullable
    private static OtherSeasons lostYear(LinkageError why) {
        ReikoCars.LOGGER.warn("Couldn't make sense of this version of Serene Seasons: cars will go by their own year", why);
        year = null;
        return null;
    }

    private static boolean has(String mod) {
        return ModList.get() != null && ModList.get().isLoaded(mod);
    }

    /** The same, of whoever else has a year. */
    private static <T> T askYear(Function<OtherSeasons, T> question, T otherwise) {
        OtherSeasons seasons = year;
        if (seasons == null || alone == Thread.currentThread()) {
            return otherwise;
        }
        try {
            return question.apply(seasons);
        } catch (LinkageError e) {
            lostYear(e);
            return otherwise;
        }
    }

    /** Whether the other mod's there at all. */
    public static boolean isInstalled() {
        return other != null;
    }

    /** Whether it's another mod's year, whichever that is. */
    public static boolean hasYear() {
        return isShared() || askYear(seasons -> true, false);
    }

    /** Whether it's the other mod's weather. */
    public static boolean isShared() {
        return ask(weather -> true, false);
    }

    @Nullable
    public static Season season(Level level) {
        Season season = ask(weather -> weather.season(level), null);
        return season != null ? season : askYear(seasons -> seasons.season(level), null);
    }

    /** What the other mod calls the time of year at {@code pos}, or null if it has no name of its own for it. */
    @Nullable
    public static Component seasonName(Level level, BlockPos pos) {
        return askYear(seasons -> seasons.name(level, pos), null);
    }

    /** Whether {@code pos} is somewhere another mod's year has no spring or winter. */
    public static boolean isTropical(Level level, BlockPos pos) {
        return askYear(seasons -> seasons.isTropical(level, pos), false);
    }

    /** How much warmer (or colder) another mod's year makes it at {@code pos}, in degrees C, or NaN if that's for this mod to say. */
    public static float warmer(Level level, BlockPos pos) {
        return askYear(seasons -> seasons.warmer(level, pos), Float.NaN);
    }

    /** What comes down at {@code pos} when anything does, or null if that's as the biome has it. */
    @Nullable
    public static Biome.Precipitation precipitation(Level level, BlockPos pos) {
        return askYear(seasons -> seasons.precipitation(level, pos), null);
    }

    /** How warm it is at {@code pos}, in degrees C, or NaN if that's for this mod to say. */
    public static float air(Level level, BlockPos pos) {
        float air = ask(weather -> weather.air(level, pos), Float.NaN);
        if (Float.isNaN(air) || !ask(OtherWeather::leavesYearOut, false)) {
            return air;
        }
        air += askYear(seasons -> seasons.shift(level, pos), 0.0F) * ITS_DEGREES;
        return air > SNOWY && precipitation(level, pos) == Biome.Precipitation.SNOW && falling(level, pos) ? SNOWY : air;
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

    /** Does {@code what} as if no other mod were there. (For trying things out: this mod's own seasons still have to work.) */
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
