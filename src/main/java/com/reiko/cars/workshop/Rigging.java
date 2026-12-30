package com.reiko.cars.workshop;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.PartSlot;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

/**
 * Where the hook of a truck's crane is, and what's on it: {@code holder} is whoever has it in their hand (an entity's id, or -1),
 * {@code vehicle} is the car that's hanging from it (the same), {@code engine} an engine that is, with all that's bolted to that, and
 * {@code at} is where the hook hangs if it's in nobody's hand, in the truck's own pixels. {@code turned} is which way round an engine is.
 */
public record Rigging(int holder, int vehicle, Build engine, Vec3 at, float turned) {
    private static final int NOBODY = -1;
    public static final Rigging STOWED = new Rigging(NOBODY, NOBODY, Build.EMPTY, Vec3.ZERO, 0.0F);

    private static final StreamCodec<ByteBuf, Vec3> POINT = StreamCodec.composite(ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y, ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, Rigging> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Rigging::holder, ByteBufCodecs.VAR_INT, Rigging::vehicle,
            Build.STREAM_CODEC, Rigging::engine, POINT, Rigging::at, ByteBufCodecs.FLOAT, Rigging::turned, Rigging::new);

    /** In the hand of whoever has that id. */
    public Rigging heldBy(int id) {
        return new Rigging(id, NOBODY, engine, at, turned);
    }

    /** Let go of, and hanging there. */
    public Rigging hanging(Vec3 where) {
        return new Rigging(NOBODY, vehicle, engine, where, turned);
    }

    public Rigging lifting(int car, Vec3 where) {
        return new Rigging(NOBODY, car, Build.EMPTY, where, 0.0F);
    }

    public Rigging with(Build load, float way) {
        return new Rigging(holder, vehicle, load, at, way);
    }

    public boolean isInHand() {
        return holder != NOBODY;
    }

    public boolean hasCar() {
        return vehicle != NOBODY;
    }

    public boolean hasEngine() {
        return engine.has(PartSlot.ENGINE);
    }

    /** With nothing on it, and nobody holding it: folded away. */
    public boolean isStowed() {
        return !isInHand() && !hasCar() && !hasEngine();
    }
}
