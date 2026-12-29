package com.reiko.cars.gametest;

import com.reiko.cars.climate.Season;
import com.reiko.cars.compat.weather.TerrainAndWeather;
import com.reiko.weather.entity.TornadoEntity;
import com.reiko.weather.registry.ModEntities;
import com.reiko.weather.temperature.Temperature;
import com.reiko.weather.weather.Seasons;
import com.reiko.weather.weather.StormCell;
import com.reiko.weather.weather.WeatherHazards;
import com.reiko.weather.weather.WeatherManager;
import com.reiko.weather.weather.WeatherState;
import com.reiko.weather.weather.WeatherType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Reiko's Terrain and Weather, for {@link OtherWeatherGameTests} to make weather with. Only touched when it's there. */
final class TheOtherMod {
    private TheOtherMod() {
    }

    /** Does {@code step} in {@code season}. (All in one go, so nothing else sees it.) */
    static void in(ServerLevel level, Season season, Runnable step) {
        WeatherState state = WeatherManager.state(level);
        com.reiko.weather.weather.Season before = WeatherManager.seasonInfo().season();
        Seasons.setSeason(level, state, com.reiko.weather.weather.Season.valueOf(season.name()));
        WeatherManager.refreshSeason(level, state);
        try {
            step.run();
        } finally {
            Seasons.setSeason(level, state, before);
            WeatherManager.refreshSeason(level, state);
        }
    }

    /** Does {@code step} with one of its storms, of the {@code type} it calls that, right over {@code pos}. */
    static void under(ServerLevel level, BlockPos pos, String type, Runnable step) {
        WeatherState state = WeatherManager.state(level);
        StormCell cell = new StormCell(-7, WeatherType.valueOf(type), pos.getX(), pos.getZ(), 300.0F, 0.1, 0.0, 100_000);
        cell.age = 50_000;
        state.cells.add(cell);
        try {
            step.run();
        } finally {
            state.cells.remove(cell);
        }
    }

    static float air(ServerLevel level, BlockPos pos) {
        return Temperature.ambient(level, pos, WeatherManager.local(level, pos));
    }

    static float felt(ServerPlayer player) {
        return Temperature.felt(player.level(), player, WeatherManager.local(player.level(), player.blockPosition()));
    }

    /** How much {@code ticks} of the weather hurt {@code who}. */
    static float hurts(LivingEntity who, int ticks) {
        float all = 0.0F;
        for (int i = 0; i < ticks; i++) {
            who.setHealth(who.getMaxHealth());
            who.invulnerableTime = 0;
            who.tickCount++;
            WeatherHazards.onEntityTick(new EntityTickEvent.Post(who));
            all += who.getMaxHealth() - who.getHealth();
        }
        who.setHealth(who.getMaxHealth());
        return all;
    }

    /** One of its tornadoes at its height. */
    static Entity tornado(ServerLevel level, Vec3 at, int rating) {
        TornadoEntity tornado = new TornadoEntity(ModEntities.TORNADO.get(), level);
        CompoundTag tag = new CompoundTag();
        tornado.saveWithoutId(tag);
        tag.putInt("Age", 1000);
        tag.putInt("Lifetime", 2000);
        tag.putByte("Rating", (byte) rating);
        tag.putFloat("Intensity", rating);
        tag.putFloat("Width", new float[] {3.0F, 4.25F, 6.0F, 8.25F, 11.0F, 14.25F}[rating]);
        tag.putString("Kind", "tornado");
        tornado.load(tag);
        tornado.moveTo(at);
        level.addFreshEntity(tornado);
        TerrainAndWeather.lookAgain();
        return tornado;
    }

    /** Whether {@code tornado} would leave {@code car} be, as far as its own mod's concerned. */
    static boolean leavesAlone(Entity tornado, Entity car) {
        return TornadoEntity.suction((TornadoEntity) tornado, car, 1.0F) == null;
    }
}
