package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ReikoCars.MODID);

    /** Off a tire that's sliding or spinning: it comes up thick and white, spreads out and hangs there. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> TIRE_SMOKE = PARTICLES.register("tire_smoke", () -> new SimpleParticleType(false));

    private ModParticles() {
    }
}
