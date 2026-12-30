package com.reiko.cars.client.workshop;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.client.hoist.EngineHoistRenderer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.hoist.EngineHoist;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.workshop.Crane;
import com.reiko.cars.workshop.Rigging;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** The rope off the end of a truck's crane, its hook, and what's on that: an engine, or the slings round a car. */
public final class CraneLines {
    private static final float[] STEEL = {0.30F, 0.31F, 0.33F};
    private static final float[] SLING = {0.93F, 0.48F, 0.08F};
    private static final float THIN = 0.03F;
    private static final float WEBBING = 0.026F;
    /** How far the hook hangs under the end of the boom while that's on its way, in blocks. */
    private static final double SWINGING = 0.3;

    private CraneLines() {
    }

    /** In the pose the truck's renderer was given: its position, not yet turned. */
    public static void draw(CustomCar truck, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        Crane crane = truck.workshop().crane;
        if (!truck.build().has(PartSlot.CRANE) || !crane.isShowing()) {
            return;
        }
        Vec3 tip = crane.tip(partialTick);
        if (tip == null) {
            return;
        }
        Level level = truck.level();
        Vec3 origin = truck.getPosition(partialTick);
        Rigging rigging = truck.rigging();
        Vec3 hook = crane.hook(partialTick);
        if (hook != null && rigging.isInHand() && !rigging.hasEngine() && level.getEntity(rigging.holder()) instanceof Player player) {
            hook = FireHoseLines.hand(player, player.getMainArm(), partialTick).add(0.0, 0.12, 0.0);
        }
        boolean held = rigging.isInHand() && !rigging.hasEngine();
        hook = hook == null ? tip.subtract(0.0, SWINGING, 0.0) : hook;
        float slack = held ? (float) Math.min(0.7, 0.05 * hook.distanceTo(tip)) : 0.0F;
        if (slack > 0.0F) {
            FireHoseLines.hose(pose, buffers, origin, tip, hook, FireHoseLines.light(level, tip), FireHoseLines.light(level, hook), STEEL, slack, THIN);
        } else {
            line(level, origin, tip, hook, STEEL, THIN / 2.0F, pose, buffers);
        }

        int light = FireHoseLines.light(level, hook);
        EngineSwap load = crane.engine();
        pose.pushPose();
        pose.translate(hook.x - origin.x, hook.y - origin.y, hook.z - origin.z);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - (load.isEmpty() ? truck.getYRot() : crane.heading(partialTick))));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        EngineHoistRenderer.hook(pose, buffers, light);
        if (!load.isEmpty()) {
            EngineHoistRenderer.engine(load, pose, buffers, light, distance);
        }
        pose.popPose();
        if (rigging.hasCar() && level.getEntity(rigging.vehicle()) instanceof CarEntity car) {
            slings(car, hook.subtract(0.0, (EngineHoist.SLING - 0.6) / 16.0, 0.0), partialTick, level, origin, pose, buffers);
        }
    }

    /** Four of them, from the hook down past the roof on either side to the sills, ahead of the middle and behind it. */
    private static void slings(CarEntity car, Vec3 from, float partialTick, Level level, Vec3 origin, PoseStack pose, MultiBufferSource buffers) {
        PartPicker.Spot spot = new PartPicker.Spot(car.getPosition(partialTick), Mth.rotLerp(partialTick, car.yRotO, car.getYRot()), 1.0 / 16.0, 0.0F, 0.0F);
        float wide = car.across() * 8.0F + 0.5F;
        float tall = car.tall() * 16.0F;
        // (Round the outside of one that's a box on wheels, and in at the top with the windows of any other.)
        float bend = Mth.clampedMap(car.tall() / car.across(), 0.98F, 1.06F, 0.62F, 1.01F);
        for (int corner = 0; corner < 4; corner++) {
            float side = corner % 2 == 0 ? -1.0F : 1.0F;
            float back = (corner < 2 ? -1.0F : 1.0F) * car.length() * 16.0F * 0.27F;
            Vec3 edge = spot.toWorld(new float[] {side * wide, tall * bend, back});
            Vec3 sill = spot.toWorld(new float[] {side * (wide - 0.6F), 4.5F, back});
            Vec3 under = spot.toWorld(new float[] {0.0F, 4.0F, back});
            line(level, origin, from, edge, SLING, WEBBING, pose, buffers);
            line(level, origin, edge, sill, SLING, WEBBING, pose, buffers);
            line(level, origin, sill, under, SLING, WEBBING, pose, buffers);
        }
    }

    /** Something pulled tight, {@code thick} to each side of its middle: as square as a rod, so that it's the same from everywhere. */
    private static void line(Level level, Vec3 origin, Vec3 from, Vec3 to, float[] rgb, float thick, PoseStack pose, MultiBufferSource buffers) {
        Vec3 along = to.subtract(from);
        Vec3 side = along.cross(new Vec3(0.0, 1.0, 0.0));
        side = (side.lengthSqr() < 1.0E-5 ? new Vec3(1.0, 0.0, 0.0) : side.normalize()).scale(thick);
        Vec3 up = side.cross(along).normalize().scale(thick);
        VertexConsumer consumer = buffers.getBuffer(RenderType.leash());
        Matrix4f at = pose.last().pose();
        Vec3 start = from.subtract(origin);
        Vec3 end = to.subtract(origin);
        int lightFrom = FireHoseLines.light(level, from);
        int lightTo = FireHoseLines.light(level, to);
        for (int i = 0; i <= 4; i++) {
            Vec3 off = side.scale(i % 4 == 0 || i == 3 ? -1.0 : 1.0).add(up.scale(i % 4 < 2 ? 1.0 : -1.0));
            float shade = i % 4 < 2 ? 1.0F : 0.72F;
            corner(consumer, at, start.add(off), rgb, shade, lightFrom);
            corner(consumer, at, end.add(off), rgb, shade * 0.94F, lightTo);
        }
    }

    private static void corner(VertexConsumer consumer, Matrix4f pose, Vec3 at, float[] rgb, float shade, int light) {
        consumer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(rgb[0] * shade, rgb[1] * shade, rgb[2] * shade, 1.0F).setLight(light);
    }
}
