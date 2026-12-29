package com.reiko.cars.climate;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModAttachments;
import com.reiko.cars.weather.Outside;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The year, by the world's own count of days: {@code weather.seasonDays} of each season, from spring on the first. In winter it snows
 * where it'd rain otherwise, but for the warm places ({@code weather.winterSnow}): the few places the game asks what's coming down ask
 * {@link #precipitation} (see the {@code mixin} package). That snow lies like any other, and each chunk keeps count of where it fell, so
 * that in spring it goes again, and no snow somebody put there, or that was there all along, goes with it. Ponds don't freeze.
 *
 * <p>With another mod that does the weather or the seasons it's that one's year (see {@link Outside}), and its snow. What this one laid before that came goes.
 */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class Seasons {
    private static final long DAY = 24_000L;
    /** Biomes with a base temperature between these get a winter's snow: not the ones that have snow of their own anyway, nor jungles and deserts. */
    private static final float COLDEST = 0.15F;
    private static final float WARMEST = 0.94F;
    /** The season players were last told of. */
    @Nullable
    private static Season told;

    private Seasons() {
    }

    /** What season it is in {@code level}, or null where there are none: other dimensions, and with them turned off. */
    @Nullable
    public static Season of(Level level) {
        Season.Rule rule = CarsConfig.seasons();
        if (rule != Season.Rule.OFF && Outside.hasYear()) {
            return Outside.season(level);
        }
        if (rule == Season.Rule.OFF || !level.dimensionType().natural() || !level.dimensionType().hasSkyLight()) {
            return null;
        }
        return rule != Season.Rule.CHANGING ? Season.valueOf(rule.name()) : at(day(level), CarsConfig.get(CarsConfig.SEASON_DAYS));
    }

    public static long day(Level level) {
        return Math.max(0L, level.getDayTime() / DAY);
    }

    /** The season on {@code day}, with so many days to each. */
    public static Season at(long day, int days) {
        return Season.values()[(int) (day / Math.max(1, days) % 4)];
    }

    /** What the time of year's called at {@code pos}, or null where there isn't one. (Another mod may have more to say than "Winter".) */
    @Nullable
    public static Component name(Level level, BlockPos pos) {
        Season season = of(level);
        if (season == null) {
            return null;
        }
        Component theirs = Outside.seasonName(level, pos);
        return theirs != null ? theirs : season.displayName();
    }

    /** How much warmer (or colder) the time of year makes it at {@code pos}, in degrees C, in a biome where it's {@code usual} on a spring day. */
    public static float warmer(Level level, BlockPos pos, float usual) {
        float theirs = CarsConfig.seasons() == Season.Rule.OFF ? Float.NaN : Outside.warmer(level, pos);
        return Float.isNaN(theirs) ? warmer(level) * Air.swing(usual) : theirs;
    }

    /** How much warmer (or colder) it makes it, in degrees C: the change from one to the next takes a day. */
    public static float warmer(Level level) {
        Season now = of(level);
        if (now == null) {
            return 0.0F;
        }
        if (CarsConfig.seasons() != Season.Rule.CHANGING || level.getDayTime() < DAY) {
            return now.warmer;
        }
        long into = level.getDayTime() - day(level) / days() * days() * DAY;
        float share = Math.min(1.0F, into / (float) DAY);
        return now.before().warmer + (now.warmer - now.before().warmer) * share;
    }

    private static int days() {
        return Math.max(1, CarsConfig.get(CarsConfig.SEASON_DAYS));
    }

    /** Whether it's winter in {@code level}, and that makes snow of what'd be rain in {@code biome}. (Another mod's winter sees to its own snow.) */
    public static boolean snowsIn(Level level, Biome biome) {
        return !Outside.hasYear() && of(level) == Season.WINTER && CarsConfig.get(CarsConfig.WINTER_SNOW) && biome.hasPrecipitation()
                && biome.getBaseTemperature() >= COLDEST && biome.getBaseTemperature() <= WARMEST;
    }

    /** What comes down on {@code pos} when anything does: what the biome says, but for winter's snow. */
    public static Biome.Precipitation precipitation(Level level, BlockPos pos) {
        Biome.Precipitation theirs = Outside.precipitation(level, pos);
        if (theirs != null) {
            return theirs;
        }
        Biome biome = level.getBiome(pos).value();
        return precipitation(level, biome, biome.getPrecipitationAt(pos));
    }

    public static Biome.Precipitation precipitation(Level level, Biome biome, Biome.Precipitation usual) {
        return usual == Biome.Precipitation.RAIN && snowsIn(level, biome) ? Biome.Precipitation.SNOW : usual;
    }

    // ---- winter's snow, on the ground ----

    /** The weather's come round to the column at {@code at} (as the game's own snow and ice do): lays winter's snow on it, or takes it away again. */
    public static void weather(ServerLevel level, BlockPos at) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4);
        if (chunk == null) {
            return;
        }
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at);
        Biome biome = level.getBiome(top).value();
        int column = at.getX() & 15 | (at.getZ() & 15) << 4;
        if (snowsIn(level, biome)) {
            if (level.isRaining() && level.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT) > 0 && level.getBlockState(top).isAir()
                    && level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, top) < 10 && Blocks.SNOW.defaultBlockState().canSurvive(level, top)) {
                level.setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
                chunk.setData(ModAttachments.WINTER_SNOW.get(), chunk.getData(ModAttachments.WINTER_SNOW.get()).with(column, true));
                chunk.setUnsaved(true);
            }
            return;
        }
        if (chunk.hasData(ModAttachments.WINTER_SNOW.get())) {
            WinterSnow fell = chunk.getData(ModAttachments.WINTER_SNOW.get());
            if (fell.has(column)) {
                BlockState there = level.getBlockState(top);
                if (there.is(Blocks.SNOW) && there.getValue(SnowLayerBlock.LAYERS) == 1) {
                    level.removeBlock(top, false);
                }
                WinterSnow left = fell.with(column, false);
                if (left.isNone()) {
                    chunk.removeData(ModAttachments.WINTER_SNOW.get());
                } else {
                    chunk.setData(ModAttachments.WINTER_SNOW.get(), left);
                }
                chunk.setUnsaved(true);
            }
        }
    }

    // ---- telling players ----

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 != 0) {
            return;
        }
        Season now = of(event.getServer().overworld());
        if (now != told) {
            boolean turned = told != null && now != null;
            told = now;
            if (turned) {
                event.getServer().getPlayerList().getPlayers().forEach(player -> tell(player, now));
            }
        }
    }

    private static void tell(ServerPlayer player, Season season) {
        if (Outside.isTropical(player.level(), player.blockPosition())) {
            return; // (what snow?)
        }
        player.displayClientMessage(Component.translatable("season.reikocars.turned." + season.name().toLowerCase(java.util.Locale.ROOT)).withColor(season.color & 0xFFFFFF), true);
    }

    /** (The next world starts from scratch.) */
    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getServer() != null && event.getEntity().getServer().getPlayerCount() <= 1) {
            told = null;
        }
    }
}
