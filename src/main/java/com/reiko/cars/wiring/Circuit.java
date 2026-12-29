package com.reiko.cars.wiring;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

/**
 * One circuit out of a car's fuse box: what turns it on, a fuse, and what it works ({@code devices}, a bit for each {@link Device}). The
 * wire's thin or {@code heavy}. {@code fuse} is how many amps blow it, 0 if there's none in, or {@link #COIN}.
 */
public record Circuit(@Nullable Source source, int devices, int color, boolean heavy, int fuse, State state, boolean flash) {
    public enum State {
        OK,
        /** Its fuse has blown, or its breaker tripped. */
        BLOWN,
        /** Its wires have burned through: they have to come out. */
        BURNT;

        static State of(int index) {
            return values()[Mth.clamp(index, 0, 2)];
        }
    }

    /** The fuses there are. */
    public static final int[] FUSES = {5, 10, 15, 20, 30, 40};
    /** A copper coin where the fuse should be. It never blows, and that's what's wrong with it. */
    public static final int COIN = 999;
    /** What a wire can take without getting hot, in amps. */
    public static final int THIN = 15;
    public static final int HEAVY = 40;

    public static final Circuit EMPTY = new Circuit(null, 0, DyeColor.RED.getId(), false, 0, State.OK, false);

    public static final Codec<Circuit> CODEC = RecordCodecBuilder.create(in -> in.group(
            Codec.INT.optionalFieldOf("source", -1).forGetter(circuit -> circuit.source == null ? -1 : circuit.source.ordinal()),
            Codec.INT.optionalFieldOf("devices", 0).forGetter(Circuit::devices),
            Codec.INT.optionalFieldOf("color", 0).forGetter(Circuit::color),
            Codec.BOOL.optionalFieldOf("heavy", false).forGetter(Circuit::heavy),
            Codec.INT.optionalFieldOf("fuse", 0).forGetter(Circuit::fuse),
            Codec.INT.optionalFieldOf("state", 0).forGetter(circuit -> circuit.state.ordinal()),
            Codec.BOOL.optionalFieldOf("flash", false).forGetter(Circuit::flash)).apply(in, Circuit::made));

    public static final StreamCodec<ByteBuf, Circuit> STREAM_CODEC = StreamCodec.of((buffer, circuit) -> {
        VarInt.write(buffer, circuit.source == null ? 0 : circuit.source.ordinal() + 1);
        VarInt.write(buffer, circuit.devices);
        buffer.writeByte(circuit.color | (circuit.heavy ? 16 : 0) | (circuit.flash ? 32 : 0) | circuit.state.ordinal() << 6);
        VarInt.write(buffer, circuit.fuse);
    }, buffer -> {
        int source = VarInt.read(buffer) - 1;
        int devices = VarInt.read(buffer);
        int flags = buffer.readUnsignedByte();
        return made(source, devices, flags & 15, (flags & 16) != 0, VarInt.read(buffer), flags >> 6, (flags & 32) != 0);
    });

    private static Circuit made(int source, int devices, int color, boolean heavy, int fuse, int state, boolean flash) {
        return new Circuit(source < 0 || source >= Source.ALL.length ? null : Source.ALL[source], devices & (1 << Device.ALL.length) - 1, color & 15, heavy,
                fuse == COIN ? COIN : Mth.clamp(fuse, 0, 40), State.of(state), flash);
    }

    public boolean isEmpty() {
        return source == null && devices == 0 && fuse == 0 && state == State.OK;
    }

    /** Whether there's any wire in it. */
    public boolean isWired() {
        return source != null || devices != 0;
    }

    public boolean works(Device device) {
        return (devices & device.bit()) != 0;
    }

    /** How many lengths of wire are in it. */
    public int wires() {
        return Integer.bitCount(devices) + (source == null ? 0 : 1);
    }

    /** What its wire takes without getting hot, in amps. */
    public int rating() {
        return heavy ? HEAVY : THIN;
    }

    /** Whether current gets through it: it's joined up at both ends, with a good fuse in. */
    public boolean isLive() {
        return source != null && devices != 0 && fuse > 0 && state == State.OK;
    }

    public DyeColor dye() {
        return DyeColor.byId(color);
    }

    public Circuit withSource(@Nullable Source source) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    public Circuit withDevices(int devices) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    public Circuit withColor(int color) {
        return new Circuit(source, devices, color & 15, heavy, fuse, state, flash);
    }

    public Circuit withHeavy(boolean heavy) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    public Circuit withFuse(int fuse) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    public Circuit withState(State state) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    public Circuit withFlash(boolean flash) {
        return new Circuit(source, devices, color, heavy, fuse, state, flash);
    }

    /** The smallest fuse that {@code amps} won't blow. */
    public static int fuseFor(int amps) {
        for (int fuse : FUSES) {
            if (fuse >= amps) {
                return fuse;
            }
        }
        return FUSES[FUSES.length - 1];
    }
}
