package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.trailer.BedsAboard;
import com.reiko.cars.trailer.CamperLife;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Sleeping in a camper, or in a semi, as the client sees it. Minecraft draws a sleeper lying the way their bed block points; a
 * camper's beds aren't blocks, so this lies them along the camper's mattress instead, holds the local sleeper there
 * (there's no bed block under them to lie on), and points their view along the bed.
 */
public final class CamperClient {
    /** Sleepers turned this frame, and which way they were facing, so that both are put back after. */
    private static final Map<Integer, Facing> TURNED = new HashMap<>();

    /** Which way somebody's body and head face. Minecraft turns a sleeper with no bed block by the first, and their head by the difference. */
    private record Facing(float body, float bodyBefore, float head, float headBefore) {
        static Facing of(LivingEntity entity) {
            return new Facing(entity.yBodyRot, entity.yBodyRotO, entity.yHeadRot, entity.yHeadRotO);
        }

        void put(LivingEntity entity) {
            entity.yBodyRot = body;
            entity.yBodyRotO = bodyBefore;
            entity.yHeadRot = head;
            entity.yHeadRotO = headBefore;
        }
    }

    private CamperClient() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CamperClient::holdSleeper);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, false, CamperClient::layDown);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, false, CamperClient::standUp);
        NeoForge.EVENT_BUS.addListener(CamperClient::lookAlongBed);
    }

    /** A camper and one of its beds. */
    private record InBed(BedsAboard camper, int bed) {
        Vec3 head() {
            return camper.bedSpot(bed);
        }

        Vec3 feet() {
            return camper.feetWay(bed);
        }
    }

    /** The camper bed {@code sleeper} is asleep in, if they are: the bed at their sleeping spot nearest them. */
    @Nullable
    private static InBed bedOf(LivingEntity sleeper) {
        BlockPos at = sleeper.getSleepingPos().orElse(null);
        if (at == null || !(sleeper instanceof Player)) {
            return null;
        }
        InBed best = null;
        double nearest = Double.MAX_VALUE;
        for (BedsAboard camper : CamperLife.near(sleeper)) {
            for (int bed = 0; bed < camper.beds(); bed++) {
                // (Not just the same block: one on an edge between two can be in the other here.)
                if (camper.bedSpot(bed).distanceToSqr(Vec3.atCenterOf(at)) < 1.2) {
                    double distance = camper.bedSpot(bed).distanceToSqr(sleeper.position());
                    if (distance < nearest) {
                        nearest = distance;
                        best = new InBed(camper, bed);
                    }
                }
            }
        }
        return best;
    }

    /** How far down the local sleeper's held so that they look out from under the roof: Minecraft has their eyes half a block over the bed. */
    private static float low(InBed bed) {
        return Mth.clamp(0.6F - bed.camper().headroom(bed.bed()), 0.0F, 0.4F);
    }

    /** Keeps the local sleeper on the mattress: with no bed block under them, they'd fall through the camper's floor. */
    private static void holdSleeper(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide || player != Minecraft.getInstance().player || !player.isSleeping()) {
            return;
        }
        InBed bed = bedOf(player);
        if (bed != null) {
            Vec3 head = bed.head();
            player.setPos(head.x, head.y - low(bed), head.z);
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    /**
     * Turns a sleeper drawn as Minecraft draws someone in a bed with no direction (head to the west of where they lie,
     * feet where they are) so that they lie head on the pillow, feet along the bed, as a real bed's sleeper does.
     */
    private static void layDown(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity sleeper = event.getEntity();
        if (!sleeper.isSleeping()) {
            return;
        }
        InBed bed = bedOf(sleeper);
        if (bed == null) {
            return;
        }
        Vec3 feet = bed.feet();
        float reach = sleeper.getEyeHeight(net.minecraft.world.entity.Pose.STANDING) - 0.1F;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        float length = bed.camper().bedLength(bed.bed());
        pose.translate(feet.x * reach * length, sleeper == Minecraft.getInstance().player ? low(bed) : 0.0F, feet.z * reach * length);
        pose.mulPose(Axis.YP.rotation((float) Math.atan2(-feet.z, feet.x)));
        pose.scale(length, length, length);
        TURNED.put(sleeper.getId(), Facing.of(sleeper));
        new Facing(0.0F, 0.0F, 0.0F, 0.0F).put(sleeper); // (or they'd lie at whatever angle they were standing at)
    }

    private static void standUp(RenderLivingEvent.Post<?, ?> event) {
        Facing was = TURNED.remove(event.getEntity().getId());
        if (was != null) {
            was.put(event.getEntity());
            event.getPoseStack().popPose();
        }
    }

    /** In first person, a camper's sleeper looks along the bed toward their feet, as in a real bed. */
    private static void lookAlongBed(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.isSleeping() || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        InBed bed = bedOf(minecraft.player);
        if (bed != null) {
            Vec3 feet = bed.feet();
            event.setYaw((float) (Mth.atan2(-feet.x, feet.z) * Mth.RAD_TO_DEG));
            event.setPitch(15.0F);
        }
    }
}
