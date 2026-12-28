package com.reiko.cars.addon;

import com.reiko.cars.custom.PartPicker;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Where a winch's hook is: on its winch, in somebody's hand, on a vehicle or on a block. {@code target} is the player's or the
 * vehicle's id; {@code at} is the point it's on, in the world for a block, and in the model's pixels for a vehicle.
 */
public record WinchHook(int target, BlockPos block, Vec3 at) {
    private static final int STOWED_AWAY = -1;
    private static final int ON_A_BLOCK = -2;

    public static final WinchHook STOWED = new WinchHook(STOWED_AWAY, BlockPos.ZERO, Vec3.ZERO);

    private static final StreamCodec<ByteBuf, Vec3> POINT = StreamCodec.composite(ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new);
    public static final StreamCodec<ByteBuf, WinchHook> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, WinchHook::target,
            BlockPos.STREAM_CODEC, WinchHook::block, POINT, WinchHook::at, WinchHook::new);

    public static WinchHook inHandOf(Player player) {
        return new WinchHook(player.getId(), BlockPos.ZERO, Vec3.ZERO);
    }

    public static WinchHook on(BlockPos block, Vec3 at) {
        return new WinchHook(ON_A_BLOCK, block.immutable(), at);
    }

    /** On {@code vehicle}'s nose, or on its tail. */
    public static WinchHook on(Entity vehicle, Vec3 end) {
        return new WinchHook(vehicle.getId(), BlockPos.ZERO, end);
    }

    /** In somebody's hand, on its way to something. */
    public boolean isInHand() {
        return target >= 0 && at.equals(Vec3.ZERO);
    }

    public boolean isStowed() {
        return target == STOWED_AWAY;
    }

    public boolean isOnBlock() {
        return target == ON_A_BLOCK;
    }

    /** Where it is in the world, when it's on {@code vehicle}, which stands at {@code spot}. */
    Vec3 onVehicle(PartPicker.Spot spot) {
        return spot.toWorld(new float[] {(float) at.x, (float) at.y, (float) at.z});
    }
}
