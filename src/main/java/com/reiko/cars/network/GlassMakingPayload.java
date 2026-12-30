package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.glass.GlassDesign;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.Tracing;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: what's done at a Lamp Bench or a Glass Bench. {@code design} is its code; {@code trace} is where the hand was, two bytes a tick, once it's done. */
public record GlassMakingPayload(int action, String design, boolean signed, byte[] trace) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** The glass has been touched: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<GlassMakingPayload> TYPE = new Type<>(ReikoCars.id("glass_making"));
    public static final StreamCodec<ByteBuf, GlassMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GlassMakingPayload::action,
            ByteBufCodecs.stringUtf8(PaneDesign.LONGEST), GlassMakingPayload::design,
            ByteBufCodecs.BOOL, GlassMakingPayload::signed,
            ByteBufCodecs.byteArray((Tracing.LONGEST + Tracing.LEAD * 4) * 2), GlassMakingPayload::trace,
            GlassMakingPayload::new);

    public static GlassMakingPayload of(int action) {
        return new GlassMakingPayload(action, "", false, new byte[0]);
    }

    public static GlassMakingPayload start(GlassDesign design, boolean signed) {
        return new GlassMakingPayload(START, design.code(), signed, new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
