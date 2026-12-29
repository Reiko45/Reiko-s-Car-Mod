package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What the mod keeps count of among each player's statistics (Esc, Statistics). */
public final class ModStats {
    public static final DeferredRegister<ResourceLocation> STATS = DeferredRegister.create(Registries.CUSTOM_STAT, ReikoCars.MODID);

    /** The highest drift score they've banked, and how far they've gone sideways, in centimetres. */
    public static final DeferredHolder<ResourceLocation, ResourceLocation> BEST_DRIFT = register("best_drift");
    public static final DeferredHolder<ResourceLocation, ResourceLocation> DRIFT_DISTANCE = register("drift_distance");

    private ModStats() {
    }

    private static DeferredHolder<ResourceLocation, ResourceLocation> register(String name) {
        return STATS.register(name, () -> ReikoCars.id(name));
    }

    /** How each is shown: once they're registered. */
    public static void setUp() {
        Stats.CUSTOM.get(BEST_DRIFT.get(), StatFormatter.DEFAULT);
        Stats.CUSTOM.get(DRIFT_DISTANCE.get(), StatFormatter.DISTANCE);
    }
}
