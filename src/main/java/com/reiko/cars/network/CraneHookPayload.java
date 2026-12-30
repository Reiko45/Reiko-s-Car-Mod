package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: the hook of a truck's crane that's in the player's hand goes on a car, or on the Engine Stand at {@code block}.
 * {@code whole} is for all of a car, though its engine's ready to come out.
 */
public record CraneHookPayload(int truckId, int vehicleId, BlockPos block, boolean whole) implements CustomPacketPayload {
    private static final int NO_VEHICLE = -1;

    public static final Type<CraneHookPayload> TYPE = new Type<>(ReikoCars.id("crane_hook"));
    public static final StreamCodec<ByteBuf, CraneHookPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, CraneHookPayload::truckId,
            ByteBufCodecs.VAR_INT, CraneHookPayload::vehicleId, BlockPos.STREAM_CODEC, CraneHookPayload::block, ByteBufCodecs.BOOL, CraneHookPayload::whole, CraneHookPayload::new);

    public static CraneHookPayload onVehicle(int truckId, int vehicleId, boolean whole) {
        return new CraneHookPayload(truckId, vehicleId, BlockPos.ZERO, whole);
    }

    public static CraneHookPayload onBlock(int truckId, BlockPos block) {
        return new CraneHookPayload(truckId, NO_VEHICLE, block, false);
    }

    public boolean onBlock() {
        return vehicleId == NO_VEHICLE;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
