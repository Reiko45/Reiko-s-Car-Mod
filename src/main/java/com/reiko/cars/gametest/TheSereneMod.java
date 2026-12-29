package com.reiko.cars.gametest;

import com.reiko.cars.climate.Air;
import com.reiko.cars.compat.seasons.SereneYear;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import sereneseasons.api.season.Season.SubSeason;
import sereneseasons.init.ModTags;
import sereneseasons.season.SeasonHandler;
import sereneseasons.season.SeasonHooks;
import sereneseasons.season.SeasonSavedData;
import sereneseasons.season.SeasonTime;

/** Serene Seasons, for {@link SereneSeasonsGameTests} to turn the year of. Only touched when it's there. */
final class TheSereneMod {
    /** A twelfth of its year each, by its own names. */
    static final List<String> YEAR = java.util.Arrays.stream(SubSeason.VALUES).map(Enum::name).toList();

    private TheSereneMod() {
    }

    /** Does {@code step} so many days into the {@code when}th twelfth of the year. (All in one go, so nothing else sees it.) */
    static void in(ServerLevel level, String when, float days, Runnable step) {
        SeasonSavedData year = SeasonHandler.getSeasonSavedData(level);
        int before = year.seasonCycleTicks;
        year.seasonCycleTicks = ticks(SubSeason.valueOf(when), days);
        try {
            step.run();
        } finally {
            year.seasonCycleTicks = before;
        }
    }

    private static int ticks(SubSeason when, float days) {
        return when.ordinal() * SeasonTime.ZERO.getSubSeasonDuration() + (int) (days * SeasonTime.ZERO.getDayDuration());
    }

    /** The biomes and times of the year where it snows and it's not freezing as far as cars know, or the other way about. (There shouldn't be any.) */
    static List<String> disagreements(ServerLevel level) {
        List<String> all = new ArrayList<>();
        BlockPos low = new BlockPos(0, 60, 0);
        level.registryAccess().registryOrThrow(Registries.BIOME).holders().forEach(biome -> {
            // (It leaves rivers and beaches out of its winters, and cars don't: see SereneYear.)
            if (!biome.is(BiomeTags.IS_OVERWORLD) || biome.is(ModTags.Biomes.BLACKLISTED_BIOMES)) {
                return;
            }
            for (SubSeason when : SubSeason.VALUES) {
                float degrees = Air.ofBiome(biome.value().getBaseTemperature()) + SereneYear.warmer(biome, new SeasonTime(ticks(when, 2.0F)));
                boolean freezes = SeasonHooks.getBiomeTemperatureInSeason(when, biome, low) < 0.15F;
                if (freezes != degrees < 0.0F) {
                    all.add(biome.key().location().getPath() + " in " + when + ": " + degrees);
                }
            }
        });
        return all;
    }

    /** How warm it makes a biome that's {@code id}, in degrees C, {@code days} into {@code when}. */
    static float degrees(ServerLevel level, String id, String when, float days) {
        var biome = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(
                net.minecraft.resources.ResourceKey.create(Registries.BIOME, net.minecraft.resources.ResourceLocation.withDefaultNamespace(id)));
        return Air.ofBiome(biome.value().getBaseTemperature()) + SereneYear.warmer(biome, new SeasonTime(ticks(SubSeason.valueOf(when), days)));
    }
}
