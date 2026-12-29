package com.reiko.cars.weather;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.tuning.Upgrades;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * What the weather does to the road under a car. Rain makes it wet ({@code weather.rainGrip} of the grip), a
 * thunderstorm worse ({@code weather.stormGrip}), and falling snow or snow underfoot worse again ({@code
 * weather.snowGrip}); ice is as slippery as its block makes it. Grip is what gets a car going, stops it and keeps it
 * pointing where it's steered, so with less of it a car takes longer to stop and slides wide in hard turns. Winter tires
 * get most of it back on snow and ice and some in the rain; off-road tires help a little in snow; sport tires are worse
 * in the wet.
 */
public final class RoadWeather {
    /** What's left of the grip on black ice. */
    private static final double BLACK_ICE_GRIP = 0.35;

    /** Snow and the like, lying on the ground in layers; ice that's no more than a skin on what's under it; and standing water. */
    public static final TagKey<Block> SNOW_COVER = BlockTags.create(ReikoCars.id("snow_cover"));
    public static final TagKey<Block> THIN_ICE = BlockTags.create(ReikoCars.id("thin_ice"));
    public static final TagKey<Block> PUDDLES = BlockTags.create(ReikoCars.id("puddles"));

    private RoadWeather() {
    }

    /** The state of the road under a car. */
    public enum Condition {
        DRY(ChatFormatting.GRAY),
        WET(ChatFormatting.AQUA),
        STORM(ChatFormatting.BLUE),
        SNOW(ChatFormatting.WHITE),
        ICE(ChatFormatting.AQUA),
        /** A film of it on a bridge, that nobody sees coming: see {@link com.reiko.cars.climate.CarClimate#onBlackIce}. */
        BLACK_ICE(ChatFormatting.AQUA);

        public final ChatFormatting color;

        Condition(ChatFormatting color) {
            this.color = color;
        }

        public Component displayName() {
            return Component.translatable("weather.reikocars.road." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** The road under {@code car} now. */
    public static Condition at(CarEntity car) {
        Level level = car.level();
        BlockState ground = level.getBlockState(car.getOnPos());
        BlockState here = level.getBlockState(car.blockPosition());
        if (ground.is(BlockTags.ICE) || ground.is(THIN_ICE) || here.is(THIN_ICE)) {
            return Condition.ICE;
        }
        if (ground.is(BlockTags.SNOW) || ground.is(SNOW_COVER) || here.is(SNOW_COVER) || here.is(Blocks.POWDER_SNOW)) {
            return Condition.SNOW;
        }
        if (car.climate().onBlackIce()) {
            return Condition.BLACK_ICE;
        }
        BlockPos top = BlockPos.containing(car.getX(), car.getY() + car.carType().height, car.getZ());
        if (Outside.falling(level, top)) {
            if (snowingAt(level, top)) {
                return Condition.SNOW;
            }
            if (rainingAt(level, top) || rainingAt(level, top.above())) {
                return isStorming(car) ? Condition.STORM : Condition.WET;
            }
        }
        return here.is(PUDDLES) || ground.is(PUDDLES) ? Condition.WET : Condition.DRY;
    }

    /** The friction of what {@code car} is on, that's {@code under} by the block: a skin of ice makes a road what ice is, and frozen crust on snow doesn't. */
    public static float film(CarEntity car, float under) {
        BlockState ground = car.level().getBlockState(car.getOnPos());
        if (ground.is(THIN_ICE) || car.level().getBlockState(car.blockPosition()).is(THIN_ICE)) {
            return Math.max(under, 0.98F);
        }
        return ground.is(SNOW_COVER) ? Math.min(under, 0.6F) : under;
    }

    /** Whether there's a thunderstorm where {@code car} is. */
    public static boolean isStorming(CarEntity car) {
        Sky sky = car.climate().sky();
        return sky == null ? car.level().isThundering() : sky.isStorm();
    }

    /** Whether its driver wants the lights on whatever time it is: it's raining or snowing, or there's no seeing far for fog, snow or sand. */
    public static boolean wantsLights(CarEntity car) {
        if (precipitation(car)) {
            return true;
        }
        Sky sky = car.climate().sky();
        return sky != null && sky.isMurky();
    }

    /** Whether snow's falling on {@code pos}: as {@link Level#isRainingAt}, but for snow. */
    public static boolean snowingAt(Level level, BlockPos pos) {
        return fallsOn(level, pos, Biome.Precipitation.SNOW);
    }

    /** Whether rain's falling on {@code pos}: {@link Level#isRainingAt}, and storms that are only over some places, which that doesn't always know of. */
    public static boolean rainingAt(Level level, BlockPos pos) {
        return level.isRainingAt(pos) || !level.isRaining() && fallsOn(level, pos, Biome.Precipitation.RAIN);
    }

    private static boolean fallsOn(Level level, BlockPos pos, Biome.Precipitation what) {
        return Outside.falling(level, pos) && level.canSeeSky(pos) && level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() <= pos.getY()
                && com.reiko.cars.climate.Seasons.precipitation(level, pos) == what;
    }

    /** Whether rain or snow is falling on {@code car}. */
    public static boolean precipitation(CarEntity car) {
        Level level = car.level();
        BlockPos top = BlockPos.containing(car.getX(), car.getY() + car.carType().height, car.getZ());
        if (!Outside.falling(level, top)) {
            return false;
        }
        return rainingAt(level, top) || rainingAt(level, top.above()) || snowingAt(level, top) || snowingAt(level, top.above());
    }

    /** What's left of a car's grip on {@code road} with {@code tires} (1 on a dry road). Ice is {@link #iceGrip}. */
    public static double gripFactor(Condition road, Upgrades.Tires tires) {
        double base = switch (road) {
            case WET -> CarsConfig.get(CarsConfig.RAIN_GRIP);
            case STORM -> CarsConfig.get(CarsConfig.STORM_GRIP);
            case SNOW -> CarsConfig.get(CarsConfig.SNOW_GRIP);
            case BLACK_ICE -> BLACK_ICE_GRIP;
            default -> 1.0;
        };
        if (base >= 1.0) {
            return 1.0;
        }
        boolean snow = road == Condition.SNOW;
        if (road == Condition.BLACK_ICE) {
            return tires == Upgrades.Tires.WINTER ? base + (1.0 - base) * 0.45 : base;
        }
        // How much of the lost grip the tires win back (or, for sport tires in the wet, lose more of).
        double back = switch (tires) {
            case WINTER -> snow ? 0.8 : 0.5;
            case OFF_ROAD -> snow ? 0.35 : 0.2;
            case SPORT -> snow ? 0.0 : -0.25;
            default -> 0.0;
        };
        return Mth.clamp(base + (1.0 - base) * back, 0.1, 1.0);
    }

    /** A car's grip on a slippery block (ice: {@code surface} from the block), with winter tires' studs biting into it. */
    public static double iceGrip(double surface, Upgrades.Tires tires) {
        double gap = 1.0 - surface;
        return switch (tires) {
            case WINTER -> surface + gap * 0.45;
            case OFF_ROAD -> surface + gap * 0.12;
            default -> surface;
        };
    }
}
