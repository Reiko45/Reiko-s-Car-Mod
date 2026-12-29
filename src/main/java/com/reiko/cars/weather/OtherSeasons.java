package com.reiko.cars.weather;

import com.reiko.cars.climate.Season;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

/** Another mod with a year of its own, that leaves the rest of the weather to the game (or to {@link OtherWeather}). {@link Outside} does the asking. */
public interface OtherSeasons {
    /** The season it is in {@code level}, or null if it has none there. */
    @Nullable
    Season season(Level level);

    /** What it calls the time of year at {@code pos}, or null if it has none there. */
    @Nullable
    Component name(Level level, BlockPos pos);

    /** Whether it's all the same warm year there, but for the rain. */
    boolean isTropical(Level level, BlockPos pos);

    /** How much warmer (or colder) the time of year makes it at {@code pos}, in degrees C, going by what {@link com.reiko.cars.climate.Air} makes of biomes. */
    float warmer(Level level, BlockPos pos);

    /** The same as the game counts a biome's temperature, where plains are 0.8 and it snows under 0.15. */
    float shift(Level level, BlockPos pos);

    /** What comes down on {@code pos} when anything does. */
    Biome.Precipitation precipitation(Level level, BlockPos pos);
}
