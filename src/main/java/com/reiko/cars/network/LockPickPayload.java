package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: how it's going with a car's lock. {@code result} is what the last push did (see {@link com.reiko.cars.security.LockPicking}),
 * {@code set} how many pins are, {@code order} which goes when, {@code heights} where each one clicks, and {@code lies} where it pretends to.
 */
public record LockPickPayload(int carId, int result, int set, int[] order, float[] heights, float[] lies) implements CustomPacketPayload {
    private static final int MOST = 16;

    public static final Type<LockPickPayload> TYPE = new Type<>(ReikoCars.id("lock_pick"));
    public static final StreamCodec<ByteBuf, LockPickPayload> STREAM_CODEC = StreamCodec.of((buffer, payload) -> {
        ByteBufCodecs.VAR_INT.encode(buffer, payload.carId);
        buffer.writeByte(payload.result);
        buffer.writeByte(payload.set);
        buffer.writeByte(payload.order.length);
        for (int i = 0; i < payload.order.length; i++) {
            buffer.writeByte(payload.order[i]);
            buffer.writeFloat(payload.heights[i]);
            buffer.writeFloat(payload.lies[i]);
        }
    }, buffer -> {
        int car = ByteBufCodecs.VAR_INT.decode(buffer);
        int result = buffer.readByte();
        int set = buffer.readByte();
        int pins = Math.min(MOST, buffer.readUnsignedByte());
        int[] order = new int[pins];
        float[] heights = new float[pins];
        float[] lies = new float[pins];
        for (int i = 0; i < pins; i++) {
            order[i] = buffer.readByte();
            heights[i] = buffer.readFloat();
            lies[i] = buffer.readFloat();
        }
        return new LockPickPayload(car, result, set, order, heights, lies);
    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
