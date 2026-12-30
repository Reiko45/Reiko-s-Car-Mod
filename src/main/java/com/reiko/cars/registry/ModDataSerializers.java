package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** How a car's wear and tear travels to clients with the rest of its entity data. */
public final class ModDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, ReikoCars.MODID);

    /** Made here, before any car is, since entity data ids are handed out when the car class loads. */
    /** What's on a truck's crane. */
    public static final EntityDataSerializer<com.reiko.cars.workshop.Rigging> RIGGING = EntityDataSerializer.forValueType(com.reiko.cars.workshop.Rigging.STREAM_CODEC);
    public static final EntityDataSerializer<CarCondition> CONDITION = EntityDataSerializer.forValueType(CarCondition.STREAM_CODEC);

    /** What's fitted to a custom car. */
    public static final EntityDataSerializer<com.reiko.cars.custom.Build> BUILD = EntityDataSerializer.forValueType(com.reiko.cars.custom.Build.STREAM_CODEC);

    /** Where a truck's winch hook is. */
    public static final EntityDataSerializer<com.reiko.cars.addon.WinchHook> WINCH_HOOK = EntityDataSerializer.forValueType(com.reiko.cars.addon.WinchHook.STREAM_CODEC);

    /** The badges on a car. */
    public static final EntityDataSerializer<com.reiko.cars.badge.Badges> BADGES = EntityDataSerializer.forValueType(com.reiko.cars.badge.Badges.STREAM_CODEC);

    /** How a custom car's wired up. */
    public static final EntityDataSerializer<com.reiko.cars.wiring.Wiring> WIRING = EntityDataSerializer.forValueType(com.reiko.cars.wiring.Wiring.STREAM_CODEC);

    /** The lines painted on a car by hand. */
    public static final EntityDataSerializer<com.reiko.cars.stripe.Stripes> STRIPES = EntityDataSerializer.forValueType(com.reiko.cars.stripe.Stripes.STREAM_CODEC);
    /** What wants servicing on a custom car. */
    public static final EntityDataSerializer<com.reiko.cars.service.Service> SERVICE = EntityDataSerializer.forValueType(com.reiko.cars.service.Service.STREAM_CODEC);

    /** The wrap on a car. */
    public static final EntityDataSerializer<com.reiko.cars.wrap.Wrap> WRAP = EntityDataSerializer.forValueType(com.reiko.cars.wrap.Wrap.STREAM_CODEC);

    /** What's been done for a car's paint by hand. */
    public static final EntityDataSerializer<com.reiko.cars.care.Care> CARE = EntityDataSerializer.forValueType(com.reiko.cars.care.Care.STREAM_CODEC);

    static {
        SERIALIZERS.register("rigging", () -> RIGGING);
        SERIALIZERS.register("care", () -> CARE);
        SERIALIZERS.register("service", () -> SERVICE);
        SERIALIZERS.register("wiring", () -> WIRING);
        SERIALIZERS.register("wrap", () -> WRAP);
        SERIALIZERS.register("stripes", () -> STRIPES);
        SERIALIZERS.register("badges", () -> BADGES);
        SERIALIZERS.register("winch_hook", () -> WINCH_HOOK);
        SERIALIZERS.register("custom_build", () -> BUILD);
        SERIALIZERS.register("car_condition", () -> CONDITION);
    }

    private ModDataSerializers() {
    }
}
