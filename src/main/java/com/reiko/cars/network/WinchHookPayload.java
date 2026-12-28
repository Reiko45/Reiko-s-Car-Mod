package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** Client to server: the winch hook in the player's hand goes on a vehicle, or on a block, where they're pointing at it. */
public record WinchHookPayload(int truckId, int vehicleId, BlockPos block, Vec3 at) implements CustomPacketPayload {
    private static final int NO_VEHICLE = -1;

    public static final Type<WinchHookPayload> TYPE = new Type<>(ReikoCars.id("winch_hook"));
    private static final StreamCodec<ByteBuf, Vec3> POINT = StreamCodec.composite(ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new);
    public static final StreamCodec<ByteBuf, WinchHookPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, WinchHookPayload::truckId,
            ByteBufCodecs.VAR_INT, WinchHookPayload::vehicleId, BlockPos.STREAM_CODEC, WinchHookPayload::block, POINT, WinchHookPayload::at, WinchHookPayload::new);

    public static WinchHookPayload onVehicle(int truckId, int vehicleId, Vec3 at) {
        return new WinchHookPayload(truckId, vehicleId, BlockPos.ZERO, at);
    }

    public static WinchHookPayload onBlock(int truckId, BlockPos block, Vec3 at) {
        return new WinchHookPayload(truckId, NO_VEHICLE, block, at);
    }

    public boolean onBlock() {
        return vehicleId == NO_VEHICLE;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
