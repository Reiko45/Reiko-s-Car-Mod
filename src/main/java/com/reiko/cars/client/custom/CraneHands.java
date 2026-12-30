package com.reiko.cars.client.custom;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.CraneHookPayload;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.workshop.Crane;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Walking about with the hook of a truck's crane, on the player's side: whose it is, what it'd go on, and putting it there. */
final class CraneHands {
    /** What they're pointing at: a car, or if that's null the Engine Stand at {@code pos}. {@code no} is why the hook does nothing there. */
    record Aim(@Nullable CarEntity car, BlockPos pos, Component what, @Nullable Component no) {
    }

    /** How far off a truck may be whose hook somebody's carrying, in blocks. */
    private static final double FURTHEST = 16.0;

    private CraneHands() {
    }

    /** The truck whose hook {@code player} has in their hand, or null; with something else in that hand, they're busy with that. */
    @Nullable
    static CustomCar truck(LocalPlayer player) {
        if (!player.getMainHandItem().isEmpty() || player.isPassenger()) {
            return null;
        }
        List<CustomCar> trucks = player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(FURTHEST), car -> car.rigging().holder() == player.getId());
        return trucks.isEmpty() ? null : trucks.getFirst();
    }

    /** What {@code truck}'s hook would go on, or null if they aren't pointing at anything of the sort. */
    @Nullable
    static Aim aim(LocalPlayer player, CustomCar truck) {
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = player.blockInteractionRange() + 1.0;
        BlockHitResult block = player.level().clip(new ClipContext(eye, eye.add(way.scale(reach)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        boolean hit = block.getType() != HitResult.Type.MISS;
        double nearest = hit ? block.getLocation().distanceTo(eye) : reach;
        CarEntity car = null;
        for (CarEntity other : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(reach + 9.0), entity -> entity != truck)) {
            double away = WinchHands.through(other, eye, way, nearest);
            if (away < nearest) {
                nearest = away;
                car = other;
            }
        }
        if (car != null) {
            return new Aim(car, BlockPos.ZERO, car.getDisplayName(), truck.workshop().crane.refusal(player, car, player.isShiftKeyDown()));
        }
        if (hit && player.level().getBlockEntity(block.getBlockPos()) instanceof EngineStandBlockEntity stand) {
            boolean loaded = truck.rigging().hasEngine();
            Component no = !loaded && stand.engine() == null ? Component.translatable("workshop.reikocars.crane.empty_stand") : null;
            return new Aim(null, block.getBlockPos(), player.level().getBlockState(block.getBlockPos()).getBlock().getName(), no);
        }
        return null;
    }

    /** The use key, with a hook in hand: puts it on what they're pointing at. False if there's no hook, or nothing there. */
    static boolean use(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        CustomCar truck = player == null ? null : truck(player);
        if (truck == null) {
            return player != null && takeHanging(player);
        }
        Aim aim = aim(player, truck);
        if (aim == null) {
            return false;
        }
        if (aim.no != null) {
            player.displayClientMessage(aim.no, true);
        } else {
            PacketDistributor.sendToServer(aim.car == null ? CraneHookPayload.onBlock(truck.getId(), aim.pos) : CraneHookPayload.onVehicle(truck.getId(), aim.car.getId(), player.isShiftKeyDown()));
        }
        return true;
    }

    /** An engine that's been left hanging from a crane, if that's what they're looking at: a hand on it's as good as one on the crane. */
    @Nullable
    static CustomCar hanging(LocalPlayer player) {
        if (!player.getMainHandItem().isEmpty() || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 to = eye.add(player.getLookAngle().scale(player.blockInteractionRange() + 1.0));
        for (CustomCar truck : player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(FURTHEST), car -> car.rigging().hasEngine() && !car.rigging().isInHand())) {
            Crane crane = truck.workshop().crane;
            Vec3 hook = crane.hook(1.0F);
            if (hook != null && new AABB(hook, hook.subtract(0.0, crane.slung(), 0.0)).inflate(0.45, 0.1, 0.45).clip(eye, to).isPresent()) {
                return truck;
            }
        }
        return null;
    }

    private static boolean takeHanging(LocalPlayer player) {
        CustomCar truck = hanging(player);
        if (truck == null) {
            return false;
        }
        PacketDistributor.sendToServer(new CustomCarActionPayload(truck.getId(), player.isShiftKeyDown() ? CustomCarActionPayload.USE_OTHER : CustomCarActionPayload.USE, PartSlot.CRANE));
        return true;
    }

    /** What the keys do with that hook in hand, for beside the crosshair: the first of them is what it'd do now. */
    static List<Component> lines(LocalPlayer player, CustomCar truck, @Nullable Aim aim) {
        Crane crane = truck.workshop().crane;
        boolean loaded = truck.rigging().hasEngine();
        List<Component> lines = new ArrayList<>();
        if (aim == null) {
            lines.add(Component.translatable(loaded ? "custom.reikocars.panel.crane_engine_where" : crane.isByHand() ? "custom.reikocars.panel.crane_davit_where" : "custom.reikocars.panel.crane_where"));
        } else if (aim.no != null) {
            lines.add(aim.no);
        } else if (aim.car == null) {
            lines.add(Component.translatable(loaded ? "custom.reikocars.panel.crane_on_stand" : "custom.reikocars.panel.crane_off_stand"));
        } else if (loaded) {
            lines.add(Component.translatable("custom.reikocars.panel.crane_in", aim.what));
        } else if (!player.isShiftKeyDown() && Crane.engineIsLoose(player, aim.car)) {
            lines.add(Component.translatable("custom.reikocars.panel.crane_out", aim.what));
            if (!crane.isByHand()) {
                lines.add(Component.translatable("custom.reikocars.panel.crane_whole"));
            }
        } else {
            lines.add(Component.translatable("custom.reikocars.panel.crane_lift", aim.what));
        }
        return lines;
    }
}
