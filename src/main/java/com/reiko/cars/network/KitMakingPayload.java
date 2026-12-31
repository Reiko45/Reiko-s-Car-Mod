package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.Rivets;
import com.reiko.cars.glass.Tracing;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: what's done at a Body Kit Bench. {@code design} is its code; once it's done, {@code trace} is where the hand was as it was cut, two bytes a tick,
 * and {@code rivets} how long the gun was held down for each of those.
 */
public record KitMakingPayload(int action, String design, boolean signed, byte[] trace, byte[] rivets) implements CustomPacketPayload {
    /** Starting on something. */
    public static final int START = 0;
    /** It's been cut into: there's no going back. */
    public static final int USED = 1;
    /** It's finished. */
    public static final int DONE = 2;
    /** Leaving off. */
    public static final int STOP = 3;

    public static final Type<KitMakingPayload> TYPE = new Type<>(ReikoCars.id("kit_making"));
    public static final StreamCodec<ByteBuf, KitMakingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, KitMakingPayload::action,
            ByteBufCodecs.stringUtf8(KitDesign.LONGEST), KitMakingPayload::design,
            ByteBufCodecs.BOOL, KitMakingPayload::signed,
            ByteBufCodecs.byteArray((Tracing.LONGEST + Tracing.LEAD * 4) * 2), KitMakingPayload::trace,
            ByteBufCodecs.byteArray(Rivets.MOST), KitMakingPayload::rivets,
            KitMakingPayload::new);

    public static KitMakingPayload of(int action) {
        return new KitMakingPayload(action, "", false, new byte[0], new byte[0]);
    }

    public static KitMakingPayload start(KitDesign design, boolean signed) {
        return new KitMakingPayload(START, design.code(), signed, new byte[0], new byte[0]);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
