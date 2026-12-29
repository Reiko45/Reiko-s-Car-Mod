package com.reiko.cars.client.electric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.electric.HomeCharger;
import com.reiko.cars.electric.HomeChargerBlock;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What a home charger says on its front, and its cable, to the hand that has the plug or to the car that's on the end of it. */
public final class HomeChargerRenderer implements BlockEntityRenderer<HomeChargerBlockEntity> {
    private static final float[] RUBBER = {0.13F, 0.14F, 0.16F};
    private static final float[] PLUG = {0.05F, 0.05F, 0.06F};
    private final Font font;

    public HomeChargerRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(HomeChargerBlockEntity charger, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(charger.getBlockState().getBlock() instanceof HomeChargerBlock) || charger.getLevel() == null) {
            return;
        }
        if (charger.hasCar()) {
            write(charger, pose, buffers);
        }
        Vec3 origin = Vec3.atLowerCornerOf(charger.getBlockPos());
        Vec3 from = charger.socket();
        Vec3 to = null;
        Vec3 into = Vec3.ZERO;
        CarEntity plugged = null;
        if (charger.carrier() != null) {
            Player holder = charger.getLevel().getPlayerByUUID(charger.carrier());
            if (holder != null) {
                to = FireHoseLines.hand(holder, holder.getMainArm(), partialTick);
                into = Vec3.directionFromRotation(0.0F, holder.yBodyRot).scale(0.22);
            }
        } else if (charger.hasCar()) {
            for (CarEntity car : charger.getLevel().getEntitiesOfClass(CarEntity.class, new AABB(charger.getBlockPos()).inflate(HomeCharger.reach() + 4.0),
                    car -> charger.getBlockPos().equals(car.pluggedIn()))) {
                plugged = car;
                to = car.plugPoint().subtract(car.position()).add(car.getPosition(partialTick));
                Vec3 side = to.subtract(car.getPosition(partialTick)).multiply(1.0, 0.0, 1.0);
                Vec3 out = car.forward().cross(new Vec3(0.0, 1.0, 0.0));
                into = out.scale(side.dot(out) > 0.0 ? 0.2 : -0.2); // straight out of its side
            }
        }
        if (to == null) {
            return;
        }
        if (plugged != null) {
            Vec3 at = plugged.getPosition(partialTick);
            FireHoseLines.cable(pose, buffers, charger.getLevel(), origin, around(plugged, at, from, to, into), RUBBER, charger.isFast() ? 0.034F : 0.022F);
            Vec3 grip = to.add(into).add(0.0, -0.03, 0.0);
            int there = FireHoseLines.light(charger.getLevel(), grip);
            FireHoseLines.hose(pose, buffers, origin, grip, to, there, there, PLUG, 0.0F, charger.isFast() ? 0.085F : 0.06F);
            return;
        }
        int near = FireHoseLines.light(charger.getLevel(), from);
        int far = FireHoseLines.light(charger.getLevel(), to);
        double reach = from.distanceTo(to);
        // It hangs lower, the more of it there is to spare.
        float sag = (float) (0.12 + 0.55 * Math.max(0.0, 1.0 - reach / (HomeCharger.reach() + 1.0)));
        FireHoseLines.hose(pose, buffers, origin, from, to, near, far, RUBBER, sag, charger.isFast() ? 0.034F : 0.022F);
        FireHoseLines.hose(pose, buffers, origin, to, to.add(into), far, far, PLUG, 0.0F, charger.isFast() ? 0.085F : 0.06F);
    }

    /** The way its cable lies: down to the ground, round whichever corners of the car are in the way, and up to where it goes in. */
    private static List<Vec3> around(CarEntity car, Vec3 at, Vec3 from, Vec3 port, Vec3 into) {
        Vec3 ahead = car.forward();
        Vec3 out = into.normalize();
        double ground = Math.min(at.y + 0.03, Math.min(from.y, port.y) - 0.05);
        double lane = port.subtract(at).dot(out) + 0.38;
        double half = car.length() / 2.0 + 0.3;
        Vec3 box = from.subtract(at);
        double x = box.dot(out);
        double z = box.dot(ahead);
        List<Vec3> way = new ArrayList<>();
        way.add(from);
        Function<double[], Vec3> on = spot -> new Vec3(at.x + out.x * spot[0] + ahead.x * spot[1], ground, at.z + out.z * spot[0] + ahead.z * spot[1]);
        double along = port.subtract(at).dot(ahead);
        if (Math.abs(z) > half) {
            double end = Math.signum(z) * half;
            way.add(on.apply(new double[] {x + (Math.clamp(x, -lane, lane) - x) * 0.3, z + (end - z) * 0.4}));
            if (x < lane) {
                way.add(on.apply(new double[] {lane, end}));
            }
        } else if (x < -lane) { // it's on the car's other side: round the nearer end of it
            double end = (z + along < 0.0 ? -1.0 : 1.0) * half;
            way.add(on.apply(new double[] {-lane, end}));
            way.add(on.apply(new double[] {lane, end}));
        } else {
            way.add(on.apply(new double[] {Math.max(lane, x * 0.7 + lane * 0.3), z + (along - z) * 0.25}));
        }
        way.add(on.apply(new double[] {lane + 0.06, along + (z < along ? -0.35 : 0.35)}));
        way.add(port.add(into).add(0.0, -0.03, 0.0));
        return way;
    }

    /** How full the car is, on the fast one's screen, or under the plain one's green line. */
    private void write(HomeChargerBlockEntity charger, PoseStack pose, MultiBufferSource buffers) {
        Direction facing = charger.getBlockState().getValue(HomeChargerBlock.FACING);
        boolean fast = charger.isFast();
        String text = charger.percent() + "%";
        int color = switch (charger.status()) {
            case CHARGING, DONE -> fast ? 0xFFBFE9FF : 0xFF1E8E52;
            case WAITING, IDLE -> fast ? 0xFFFFE082 : 0xFF6A6F77;
            default -> 0xFFE53935;
        };
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        // The box is a bit to one side of the middle, the holster being on the other. (From in front, the model's left is on the right.)
        pose.translate((fast ? 0.55F : 0.8F) / 16.0F, (fast ? 4.2F : -1.75F) / 16.0F, -(fast ? 3.36F : 5.16F) / 16.0F);
        float scale = fast ? 0.011F : 0.0105F;
        pose.scale(scale, -scale, scale);
        font.drawInBatch(text, -font.width(text) / 2.0F, -font.lineHeight / 2.0F, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HomeChargerBlockEntity charger) {
        return new AABB(charger.getBlockPos()).inflate(HomeCharger.reach() + 2.0);
    }
}
