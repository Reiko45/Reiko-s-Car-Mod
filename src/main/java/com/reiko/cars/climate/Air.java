package com.reiko.cars.climate;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.weather.Outside;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;

/**
 * How warm the air is somewhere, in degrees C: by the biome, the season, the time of day, how high up it is, and what's coming down. Server and
 * client work out the same.
 */
public final class Air {
    /** What the game's own temperature for a biome comes to on a spring day there, in pairs. */
    private static final float[][] BIOMES = {{-0.7F, -22.0F}, {0.0F, -6.0F}, {0.15F, 0.0F}, {0.5F, 11.0F}, {0.8F, 18.0F}, {0.95F, 26.0F}, {1.2F, 30.0F}, {2.0F, 35.0F}};
    /** Ordinary weather, which makes no difference to anything. */
    public static final float MILD = 20.0F;

    private Air() {
    }

    /** What a biome the game calls {@code warm} comes to. */
    public static float ofBiome(float warm) {
        if (warm <= BIOMES[0][0]) {
            return BIOMES[0][1];
        }
        for (int i = 1; i < BIOMES.length; i++) {
            if (warm <= BIOMES[i][0]) {
                return Mth.map(warm, BIOMES[i - 1][0], BIOMES[i][0], BIOMES[i - 1][1], BIOMES[i][1]);
            }
        }
        return BIOMES[BIOMES.length - 1][1];
    }

    /** How much of the year there is to notice where it's {@code usual} degrees in spring: a desert's hot and a glacier's cold whatever month it is. */
    public static float swing(float usual) {
        return usual >= 28.0F ? 0.35F : usual >= 24.0F ? 0.2F : usual <= -4.0F ? 0.4F : 1.0F;
    }

    /** How warm it is at {@code pos}: what another mod that does the weather says, if there's one. */
    public static float at(Level level, BlockPos pos) {
        float shared = Outside.air(level, pos);
        if (!Float.isNaN(shared)) {
            return shared;
        }
        if (level.dimensionType().ultraWarm()) {
            return 58.0F; // (the Nether)
        }
        if (!level.dimensionType().natural()) {
            return 4.0F;
        }
        var where = level.getBiome(pos);
        Biome biome = where.value();
        float degrees = ofBiome(biome.getBaseTemperature());
        if (where.is(BiomeTags.IS_SAVANNA)) {
            degrees -= 5.0F;
        }
        // (Not what the biome itself says: with Serene Seasons there, that's one thing on the client and another on the server.)
        Biome.Precipitation falls = Seasons.precipitation(level, pos);
        boolean dry = falls == Biome.Precipitation.NONE && degrees > 25.0F;
        degrees += Seasons.warmer(level, pos, degrees);
        degrees -= Math.max(0, pos.getY() - 80) * 0.08F;
        degrees += Mth.cos(level.getTimeOfDay(1.0F) * Mth.TWO_PI) * (dry ? 11.0F : 5.0F);
        if (level.isRaining() && falls != Biome.Precipitation.NONE) {
            degrees -= level.isThundering() ? 6.0F : 4.0F;
            if (falls == Biome.Precipitation.SNOW) {
                degrees = Math.min(degrees, -1.0F);
            }
        }
        // Under a roof, and underground, it's nearer the same all year.
        float shelter = 1.0F - level.getBrightness(LightLayer.SKY, pos) / 15.0F;
        return shelter <= 0.0F ? degrees : Mth.lerp(shelter * 0.7F, degrees, 14.0F);
    }

    /** "104°F", or "40°C", going by which speed the player reads. */
    public static Component describe(float degrees) {
        boolean miles = CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.MPH;
        return Component.literal(Math.round(miles ? degrees * 1.8F + 32.0F : degrees) + (miles ? "\u00B0F" : "\u00B0C"));
    }

    /** Both of them, for the server to say: it doesn't know which its players read. */
    public static Component describeBoth(float degrees) {
        return Component.literal(Math.round(degrees * 1.8F + 32.0F) + "\u00B0F (" + Math.round(degrees) + "\u00B0C)");
    }
}
