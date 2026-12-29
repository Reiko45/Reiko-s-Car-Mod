package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ReikoCars.MODID);

    /** Hot metal, off a grinder or a welder: a streak that falls, bounces and goes dark. */
    public static final Supplier<SimpleParticleType> METAL_SPARK = PARTICLES.register("metal_spark", () -> new SimpleParticleType(false));

    /** Off a tire that's sliding or spinning: it comes up thick and white, spreads out and hangs there. */
    public static final Supplier<SimpleParticleType> TIRE_SMOKE = PARTICLES.register("tire_smoke", () -> new SimpleParticleType(false));

    /** Out of a bubble machine: it drifts about, and pops. */
    public static final Supplier<SimpleParticleType> SOAP_BUBBLE = PARTICLES.register("soap_bubble", () -> new SimpleParticleType(false));

    private ModParticles() {
    }
}
