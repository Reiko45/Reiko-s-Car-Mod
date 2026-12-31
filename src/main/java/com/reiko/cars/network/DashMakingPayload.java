package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.Loom;
import com.reiko.cars.glass.Tracing;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: what's done at a Dashboard Bench. {@code design} is its code; once it's done, {@code trace} is where the hand was as it was cut, two bytes a tick,
 * and {@code plugs} which wire was tried in which socket.
 */
public record DashMakingPayload(int action, String design, boolean signed, byte[] trace, byte[] plugs) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** It's been cut into: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<DashMakingPayload> TYPE = new Type<>(ReikoCars.id("dash_making"));
    public static final StreamCodec<ByteBuf, DashMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DashMakingPayload::action,
            ByteBufCodecs.stringUtf8(DashDesign.LONGEST), DashMakingPayload::design,
            ByteBufCodecs.BOOL, DashMakingPayload::signed,
            ByteBufCodecs.byteArray((Tracing.LONGEST + Tracing.LEAD * 4) * 2), DashMakingPayload::trace,
            ByteBufCodecs.byteArray(Loom.TRIES), DashMakingPayload::plugs,
            DashMakingPayload::new);

    public static DashMakingPayload of(int action) {
        return new DashMakingPayload(action, "", false, new byte[0], new byte[0]);
    }

    public static DashMakingPayload start(DashDesign design, boolean signed) {
        return new DashMakingPayload(START, design.code(), signed, new byte[0], new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
