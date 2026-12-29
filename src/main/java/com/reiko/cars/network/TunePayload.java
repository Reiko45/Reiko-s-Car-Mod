package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.TuneFile;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: something done on a Tuning Laptop plugged into {@code car}. */
public record TunePayload(int car, int action, int index, int value, String name, EngineTune tune) implements CustomPacketPayload {
    /** Puts {@code tune}'s maps and limits in the car's computer. */
    public static final int WRITE = 0;
    /** Puts the wire for lead {@code index} on pin {@code value}, or on none. */
    public static final int WIRE = 1;
    /** Keeps {@code tune} on the laptop as {@code name}, or throws file {@code index} away. */
    public static final int SAVE = 2;
    public static final int DELETE = 3;

    public static final Type<TunePayload> TYPE = new Type<>(ReikoCars.id("tune"));
    public static final StreamCodec<ByteBuf, TunePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TunePayload::car,
            ByteBufCodecs.VAR_INT, TunePayload::action,
            ByteBufCodecs.VAR_INT, TunePayload::index,
            ByteBufCodecs.VAR_INT, TunePayload::value,
            ByteBufCodecs.stringUtf8(TuneFile.NAME_LENGTH * 4), TunePayload::name,
            EngineTune.STREAM_CODEC, TunePayload::tune,
            TunePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
