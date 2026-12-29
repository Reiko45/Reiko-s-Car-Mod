package com.reiko.cars.weather;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.climate.Season;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Another mod that does the weather, as cars ask about it: see {@link Outside}, which does the asking. */
public interface OtherWeather {
    /** Whether it's doing the weather, the seasons and how warm it is. (It can be turned off in its own settings.) */
    boolean runs();

    /** The season it is in {@code level}, or null if it has none there. */
    @Nullable
    Season season(Level level);

    /** How warm it is at {@code pos}, in degrees C. */
    float air(Level level, BlockPos pos);

    /** Whether that leaves the time of year out of it, because it's somebody else's calendar: see {@link OtherSeasons}. */
    boolean leavesYearOut();

    /** Whether one of its own storms is raining (or snowing) over {@code pos}, wherever else it's dry. */
    boolean stormOver(Level level, BlockPos pos);

    /** What else it's got going on there, or null if that's not a place it does the weather for. */
    @Nullable
    Sky sky(Level level, BlockPos pos);

    /** Whether it sees to how warm and cold people get for itself. */
    boolean warmsPeople();

    /** What the nearest tornado's doing to {@code car}, or null if there's none near enough to. */
    @Nullable
    Pull twister(CarEntity car);

    /**
     * A tornado's pull on a car.
     *
     * @param way   how it would have something with no weight to speak of going, in blocks a tick
     * @param force how strong it is there and then, as the Enhanced Fujita scale has it: 0 to 5
     */
    record Pull(Vec3 way, float force) {
    }
}
