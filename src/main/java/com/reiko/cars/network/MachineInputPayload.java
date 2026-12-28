package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: which mouse buttons a construction machine's driver is holding
 * ({@link com.reiko.cars.construction.Machine#PRIMARY} and {@link com.reiko.cars.construction.Machine#SECONDARY}).
 */
public record MachineInputPayload(int buttons) implements CustomPacketPayload {
    public static final Type<MachineInputPayload> TYPE = new Type<>(ReikoCars.id("machine_input"));
    public static final StreamCodec<ByteBuf, MachineInputPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(MachineInputPayload::new, MachineInputPayload::buttons);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
