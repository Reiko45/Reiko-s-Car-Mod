package com.reiko.cars.client.electric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.electric.HomeCharger;
import com.reiko.cars.electric.HomeChargerBlock;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** What a home charger says on its front, and its cable, to the hand that has the plug or to the car that's on the end of it. */
public final class HomeChargerRenderer implements BlockEntityRenderer<HomeChargerBlockEntity> {
    private static final float[] RUBBER = {0.13F, 0.14F, 0.16F};
    private static final ResourceLocation PLUG = ResourceLocation.withDefaultNamespace("textures/block/black_concrete.png");
    /** How far round a ring port its light is, in pixels: RING in tools/models/custom_electric.py. */
    private static final double RING = 1.25;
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
            plug(pose, buffers, to.subtract(origin), into.normalize(), there, charger.isFast());
            if (plugged instanceof CustomCar custom && custom.build().has(PartSlot.CHARGE_PORT, "port_ring")) {
                ring(pose, buffers, to.subtract(origin), into.normalize(), charger, partialTick);
            }
            return;
        }
        int near = FireHoseLines.light(charger.getLevel(), from);
        int far = FireHoseLines.light(charger.getLevel(), to);
        double reach = from.distanceTo(to);
        // It hangs lower, the more of it there is to spare.
        float sag = (float) (0.12 + 0.55 * Math.max(0.0, 1.0 - reach / (HomeCharger.reach() + 1.0)));
        FireHoseLines.hose(pose, buffers, origin, from, to, near, far, RUBBER, sag, charger.isFast() ? 0.034F : 0.022F);
        plug(pose, buffers, to.add(into).subtract(origin), into.normalize().scale(-1.0), far, charger.isFast());
    }

    /** The plug itself, its nose at {@code at}, and its cable's end {@code back} of there: a fat collar, and a grip that droops. */
    private static void plug(PoseStack pose, MultiBufferSource buffers, Vec3 at, Vec3 back, int light, boolean fast) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entitySolid(PLUG));
        double r = fast ? 0.066 : 0.052;
        Vec3 collar = at.add(back.scale(0.085));
        tube(pose, consumer, at, collar, r, r, light);
        tube(pose, consumer, collar, at.add(back.scale(0.21)).add(0.0, -0.035, 0.0), r * 0.8, r * 0.5, light);
    }

    /** An eight-sided tube from {@code from}, {@code r0} round, to {@code to}, {@code r1} round, with a lid on each end. */
    private static void tube(PoseStack pose, VertexConsumer consumer, Vec3 from, Vec3 to, double r0, double r1, int light) {
        Vec3 along = to.subtract(from).normalize();
        Vec3 across = along.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = across.cross(along);
        for (int i = 0; i < 8; i++) {
            Vec3 a = across.scale(Math.cos(i * Math.PI / 4.0)).add(up.scale(Math.sin(i * Math.PI / 4.0)));
            Vec3 b = across.scale(Math.cos((i + 1) * Math.PI / 4.0)).add(up.scale(Math.sin((i + 1) * Math.PI / 4.0)));
            Vec3 normal = a.add(b).normalize();
            corner(pose, consumer, from.add(a.scale(r0)), i / 8.0F, 0.0F, normal, light);
            corner(pose, consumer, from.add(b.scale(r0)), (i + 1) / 8.0F, 0.0F, normal, light);
            corner(pose, consumer, to.add(b.scale(r1)), (i + 1) / 8.0F, 1.0F, normal, light);
            corner(pose, consumer, to.add(a.scale(r1)), i / 8.0F, 1.0F, normal, light);
            if (i % 2 == 0) { // two eighths of each lid
                Vec3 c = across.scale(Math.cos((i + 2) * Math.PI / 4.0)).add(up.scale(Math.sin((i + 2) * Math.PI / 4.0)));
                lid(pose, consumer, from, b, a, c, r0, along.scale(-1.0), light);
                lid(pose, consumer, to, b, c, a, r1, along, light);
            }
        }
    }

    private static void lid(PoseStack pose, VertexConsumer consumer, Vec3 middle, Vec3 between, Vec3 first, Vec3 last, double r, Vec3 normal, int light) {
        corner(pose, consumer, middle, 0.5F, 0.5F, normal, light);
        corner(pose, consumer, middle.add(last.scale(r)), 1.0F, 0.0F, normal, light);
        corner(pose, consumer, middle.add(between.scale(r)), 1.0F, 1.0F, normal, light);
        corner(pose, consumer, middle.add(first.scale(r)), 0.0F, 1.0F, normal, light);
    }

    private static void corner(PoseStack pose, VertexConsumer consumer, Vec3 at, float u, float v, Vec3 normal, int light) {
        consumer.addVertex(pose.last(), (float) at.x, (float) at.y, (float) at.z).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose.last(), (float) normal.x, (float) normal.y, (float) normal.z);
    }

    /** The light round a ring port: it breathes while it's charging, fills up as the pack does, and stays on when that's done. */
    private static void ring(PoseStack pose, MultiBufferSource buffers, Vec3 at, Vec3 out, HomeChargerBlockEntity charger, float partialTick) {
        int[] rgb = switch (charger.status()) {
            case CHARGING -> new int[] {92, 236, 150};
            case DONE -> new int[] {92, 200, 255};
            case WAITING, IDLE -> new int[] {255, 214, 92};
            default -> new int[] {255, 72, 60};
        };
        float breath = charger.status() == HomeChargerBlockEntity.Status.CHARGING
                ? 0.72F + 0.28F * Mth.sin((charger.getLevel().getGameTime() % 720 + partialTick) * Mth.TWO_PI / 48.0F) : 1.0F;
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f matrix = pose.last().pose();
        Vec3 across = out.cross(new Vec3(0.0, 1.0, 0.0));
        int steps = 24;
        for (int i = 0; i < steps; i++) {
            float alpha = (i * 100 < charger.percent() * steps ? 1.0F : 0.22F) * breath;
            for (int corner = 0; corner < 4; corner++) {
                double angle = Mth.TWO_PI * (i + (corner == 1 || corner == 2 ? 1 : 0)) / steps;
                double far = (corner < 2 ? RING - 0.16 : RING + 0.16) / 16.0;
                Vec3 spot = at.add(out.scale(0.26 / 16.0)).add(across.scale(Math.sin(angle) * far)).add(0.0, Math.cos(angle) * far, 0.0);
                consumer.addVertex(matrix, (float) spot.x, (float) spot.y, (float) spot.z).setColor(rgb[0] / 255.0F, rgb[1] / 255.0F, rgb[2] / 255.0F, alpha);
            }
        }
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
