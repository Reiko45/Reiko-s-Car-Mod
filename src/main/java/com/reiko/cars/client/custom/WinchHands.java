package com.reiko.cars.client.custom;

import com.reiko.cars.addon.Winch;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.network.WinchHookPayload;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Walking about with a winch's hook, on the player's side: whose it is, what it'd go on, and putting it there. */
final class WinchHands {
    /** What they're pointing at: a vehicle, or if that's null the block at {@code pos}. {@code no} is why the hook can't go there. */
    record Aim(CustomCar truck, @Nullable Entity vehicle, BlockPos pos, Vec3 at, Component what, @Nullable Component no) {
    }

    /** How far off a truck may be whose hook somebody's carrying, in blocks. */
    private static final double FURTHEST = 40.0;

    private WinchHands() {
    }

    /** The truck whose hook {@code player} has in their hand, or null. */
    @Nullable
    static CustomCar truck(LocalPlayer player) {
        List<CustomCar> trucks = player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(FURTHEST), car -> car.winchHook().target() == player.getId());
        return trucks.isEmpty() ? null : trucks.getFirst();
    }

    /** What {@code truck}'s hook would go on, or null if they aren't pointing at anything near enough. */
    @Nullable
    static Aim aim(LocalPlayer player, CustomCar truck) {
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = player.blockInteractionRange() + 1.0;
        BlockHitResult block = player.level().clip(new ClipContext(eye, eye.add(way.scale(reach)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        boolean hit = block.getType() != HitResult.Type.MISS;
        double nearest = hit ? block.getLocation().distanceTo(eye) : reach;
        Entity vehicle = null;
        for (Entity other : player.level().getEntitiesOfClass(Entity.class, new AABB(eye, eye).inflate(reach + 9.0), entity -> entity != truck && (entity instanceof CarEntity || entity instanceof TrailerEntity))) {
            double away = through(other, eye, way, nearest);
            if (away < nearest) {
                nearest = away;
                vehicle = other;
            }
        }
        if (vehicle != null) {
            Vec3 at = eye.add(way.scale(nearest));
            return new Aim(truck, vehicle, BlockPos.ZERO, at, vehicle.getDisplayName(), truck.winch().refusal(player, vehicle));
        }
        if (!hit) {
            return null;
        }
        BlockPos pos = block.getBlockPos();
        return new Aim(truck, null, pos, block.getLocation(), player.level().getBlockState(pos).getBlock().getName(),
                Winch.holds(player.level(), pos) ? null : Component.translatable("winch.reikocars.wont_hold"));
    }

    /** How far along the line it comes to {@code vehicle}, turned as it is; or {@code most} if it's not within that. */
    private static double through(Entity vehicle, Vec3 eye, Vec3 way, double most) {
        double length = vehicle instanceof CarEntity car ? car.carType().length : ((TrailerEntity) vehicle).trailerType().length;
        double width = vehicle instanceof CarEntity car ? car.carType().width : ((TrailerEntity) vehicle).trailerType().width;
        double height = vehicle instanceof CarEntity car ? car.carType().height : ((TrailerEntity) vehicle).trailerType().height;
        Vec3 from = PartPicker.toModel(vehicle, eye);
        AABB box = new AABB(-width * 8.0, 0.0, -length * 8.0, width * 8.0, height * 16.0, length * 8.0);
        if (box.contains(from)) {
            return 0.0;
        }
        Optional<Vec3> at = box.clip(from, from.add(PartPicker.turn(vehicle, way).scale(most * 16.0)));
        return at.map(point -> point.distanceTo(from) / 16.0).orElse(most);
    }

    /** The use key, with a hook in hand: puts it on what they're pointing at. False if there's no hook, or nothing there. */
    static boolean use(Minecraft minecraft) {
        CustomCar truck = minecraft.player == null || minecraft.player.isPassenger() ? null : truck(minecraft.player);
        Aim aim = truck == null ? null : aim(minecraft.player, truck);
        if (aim == null) {
            return false;
        }
        if (aim.no != null) {
            minecraft.player.displayClientMessage(aim.no, true);
        } else {
            PacketDistributor.sendToServer(aim.vehicle == null ? WinchHookPayload.onBlock(truck.getId(), aim.pos, aim.at) : WinchHookPayload.onVehicle(truck.getId(), aim.vehicle.getId(), aim.at));
        }
        return true;
    }
}
