package com.reiko.cars.compat.seasons;

import com.reiko.cars.climate.Air;
import com.reiko.cars.climate.Season;
import com.reiko.cars.weather.OtherSeasons;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season.SubSeason;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;
import sereneseasons.season.SeasonHooks;

/**
 * Serene Seasons' year, as cars see it. Nothing but {@link com.reiko.cars.weather.Outside} goes near this, and only when that mod's there.
 *
 * <p>It has no degrees, only so much off a biome's own temperature in each twelfth of the year, and it snows where that comes to under 0.15:
 * just what {@link Air} calls freezing. So what it takes off is turned into degrees the way a biome's own is, and the roads freeze when its
 * ponds do. Summers and falls it leaves alone, so those are as warm and as cool as this mod's.
 */
public final class SereneYear implements OtherSeasons {
    /** Biomes warmer than this it leaves out of the year. */
    private static final float WARMEST = 0.8F;
    /** And colder than this it snows, and ponds freeze. */
    private static final float FREEZES = 0.15F;
    /** What it's at least so far off freezing, in degrees C, on whichever side. */
    private static final float THAWS = 0.5F;
    /** What's left of a winter where it doesn't make one. */
    private static final float MILD_WINTER = 0.2F;

    private static boolean isIn(Level level) {
        return ModConfig.seasons.isDimensionWhitelisted(level.dimension());
    }

    @Nullable
    @Override
    public Season season(Level level) {
        return isIn(level) ? of(SeasonHelper.getSeasonState(level).getSubSeason()) : null;
    }

    private static Season of(SubSeason when) {
        return Season.valueOf(when.getSeason().name());
    }

    /** "Early Winter", as its calendar has it; and in the tropics, which have no winter, whether it's the wet season or the dry one. */
    @Nullable
    @Override
    public Component name(Level level, BlockPos pos) {
        if (!isIn(level)) {
            return null;
        }
        ISeasonState now = SeasonHelper.getSeasonState(level);
        if (isTropical(level, pos)) {
            return Component.translatable(isDry(now) ? "season.reikocars.dry" : "season.reikocars.wet");
        }
        return Component.translatable("desc.sereneseasons." + now.getSubSeason().name().toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean isTropical(Level level, BlockPos pos) {
        return isIn(level) && SeasonHelper.usesTropicalSeasons(level.getBiome(pos));
    }

    private static boolean isDry(ISeasonState now) {
        return switch (now.getTropicalSeason()) {
            case EARLY_DRY, MID_DRY, LATE_DRY -> true;
            case EARLY_WET, MID_WET, LATE_WET -> false;
        };
    }

    @Override
    public float warmer(Level level, BlockPos pos) {
        return isIn(level) ? warmer(level.getBiome(pos), SeasonHelper.getSeasonState(level)) : 0.0F;
    }

    /** The same for a {@code biome}, at whatever time of its year. */
    public static float warmer(Holder<Biome> biome, ISeasonState now) {
        if (SeasonHelper.usesTropicalSeasons(biome)) {
            return switch (now.getTropicalSeason()) {
                case MID_DRY -> 3.0F;
                case EARLY_DRY, LATE_DRY -> 1.5F;
                case EARLY_WET, LATE_WET -> -1.0F;
                case MID_WET -> -2.0F;
            };
        }
        float usual = biome.value().getBaseTemperature();
        return through(now, when -> warmer(usual, when));
    }

    private static float warmer(float usual, SubSeason when) {
        float degrees = Air.ofBiome(usual);
        float less = shift(usual, when);
        Season season = of(when);
        float own = season != Season.WINTER ? season.warmer * Air.swing(degrees) : less == 0.0F ? season.warmer * MILD_WINTER : 0.0F;
        float is = Air.ofBiome(usual + less) + own;
        // (However this mod's share of it comes out, it's freezing where that one has it freeze, and not where it doesn't.)
        return (usual + less < FREEZES ? Math.min(is, -THAWS) : Math.max(is, THAWS)) - degrees;
    }

    @Override
    public float shift(Level level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        if (!isIn(level) || SeasonHelper.usesTropicalSeasons(biome)) {
            return 0.0F;
        }
        float usual = biome.value().getBaseTemperature();
        return through(SeasonHelper.getSeasonState(level), when -> shift(usual, when));
    }

    /** (It leaves rivers and beaches out of it, so that they don't freeze over. The air's as cold there as it is on the banks, and so are the bridges.) */
    private static float shift(float usual, SubSeason when) {
        return usual > WARMEST ? 0.0F : Mth.clamp(usual + ModConfig.seasons.getSeasonProperties(when).biomeTempAdjustment(), -0.5F, 2.0F) - Math.max(usual, -0.5F);
    }

    /** What {@code what} comes to now: the change from one twelfth of the year to the next takes a day. */
    private static float through(ISeasonState now, ToDoubleFunction<SubSeason> what) {
        SubSeason is = now.getSubSeason();
        SubSeason was = SubSeason.VALUES[(is.ordinal() + SubSeason.VALUES.length - 1) % SubSeason.VALUES.length];
        float into = now.getSeasonCycleTicks() % Math.max(1, now.getSubSeasonDuration()) / (float) Math.max(1, now.getDayDuration());
        return (float) Mth.lerp(Math.min(1.0F, into), what.applyAsDouble(was), what.applyAsDouble(is));
    }

    @Override
    public Biome.Precipitation precipitation(Level level, BlockPos pos) {
        return SeasonHooks.getPrecipitationAtSeasonal(level, level.getBiome(pos), pos);
    }
}
