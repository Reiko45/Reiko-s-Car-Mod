package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A car's underglow at one moment: how bright it is and what color, anywhere round the car, for its own lamps and for the light they
 * throw on the ground. Places are in the layout's pixels, from the car's middle.
 */
final class Underglow {
    /** What the parts' "glow" number means; 1 is steady. */
    private static final int PULSE = 2;
    private static final int CHASE = 3;
    private static final int RAINBOW = 4;
    private static final int SPEED = 5;

    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    /** How far past the car the light on the ground reaches, in pixels; how fine it's drawn; and how near (in blocks) you see it. */
    private static final float REACH = 17.0F;
    private static final int PIECES = 4;
    private static final double GROUND_DISTANCE = 40.0;

    private final Layout layout;
    private final int mode;
    /** The light's color: see {@link Fitted#glow}. */
    private final float red;
    private final float green;
    private final float blue;
    private final float time;
    private final float pace;

    /** At {@code time} ticks, in a car going {@code pace} of its top speed. */
    Underglow(Layout layout, Build build, float time, float pace) {
        this(layout, build.get(PartSlot.UNDERGLOW), time, pace);
    }

    private Underglow(Layout layout, Fitted fitted, float time, float pace) {
        int light = Fitted.glow(fitted.color());
        this.layout = layout;
        this.mode = (int) fitted.part().stat("glow");
        this.red = (light >> 16 & 255) / 255.0F;
        this.green = (light >> 8 & 255) / 255.0F;
        this.blue = (light & 255) / 255.0F;
        this.time = time;
        this.pace = pace;
    }

    static Underglow of(CustomCar car, float partialTick) {
        float pace = (float) Mth.clamp(Math.abs(car.displaySpeed()) / Math.max(0.1, car.topSpeed()), 0.0, 1.0);
        return new Underglow(car.layout(), car.build(), (car.level().getGameTime() + car.getId() * 7L) % 24000L + partialTick, pace);
    }

    /** How bright it is at (x, z), 0 to 1. */
    private float bright(float x, float z) {
        return switch (mode) {
            case PULSE -> 0.55F + 0.45F * Mth.sin(time * 0.09F);
            case CHASE -> {
                float round = (float) Mth.atan2(x / layout.frame.width, z / layout.frame.tail);
                float behind = 0.5F + 0.5F * Mth.cos(round - time * 0.22F);
                yield 0.14F + 0.86F * behind * behind * behind;
            }
            case SPEED -> 0.25F + 0.75F * pace;
            default -> 1.0F;
        };
    }

    /** Its color at (x, z), {@code share} as bright, with {@code white} mixed in. */
    private int color(float x, float z, float share, float white) {
        float r = red;
        float g = green;
        float b = blue;
        if (mode == RAINBOW) {
            int hue = Mth.hsvToRgb(Mth.positiveModulo(z / 70.0F - time * 0.012F, 1.0F), 0.92F, 1.0F);
            r = (hue >> 16 & 255) / 255.0F;
            g = (hue >> 8 & 255) / 255.0F;
            b = (hue & 255) / 255.0F;
        }
        float k = 255.0F * share * bright(x, z);
        return (int) (k * Mth.lerp(white, r, 1.0F)) << 16 | (int) (k * Mth.lerp(white, g, 1.0F)) << 8 | (int) (k * Mth.lerp(white, b, 1.0F));
    }

    /** The color of a lamp at (x, z). */
    int lamp(float x, float z) {
        return color(x, z, 1.0F, 0.3F);
    }

    /** How much of the light falls on the ground at (x, z): all of it by the car's edges, and less and less further out. */
    private float fall(float x, float z) {
        float middle = (layout.frame.nose + layout.frame.tail) / 2.0F;
        float outX = Math.abs(x) - layout.frame.width + 1.0F;
        float outZ = Math.abs(z - middle) - (layout.frame.tail - layout.frame.nose) / 2.0F + 1.5F;
        float out = (float) Math.sqrt(Mth.square(Math.max(0.0F, outX)) + Mth.square(Math.max(0.0F, outZ)));
        float left = Math.max(0.0F, 1.0F - out / REACH);
        return left * left * (outX < 0.0F && outZ < 0.0F ? 1.0F - 0.4F * Math.min(1.0F, -Math.max(outX, outZ) / 9.0F) : 1.0F);
    }

    /** Lights up the ground under and around {@code car}, if its underglow's on. {@code pose} is at the car's place, not turned. */
    static void drawOnGround(CustomCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        if (distance > GROUND_DISTANCE) {
            return;
        }
        if (car.build().has(PartSlot.UNDERGLOW) && car.isGlowing()) {
            drawOnGround(of(car, partialTick), car, yaw, partialTick, pose, buffers, distance);
        }
        // Rock lights do the same, from under the sills.
        if (car.isPowered(com.reiko.cars.wiring.Device.LIGHTS) && car.build().has(PartSlot.GADGET_LIGHTS, "glight_rock")) {
            drawOnGround(new Underglow(car.layout(), car.build().get(PartSlot.GADGET_LIGHTS), 0.0F, 0.0F), car, yaw, partialTick, pose, buffers, distance);
        }
    }

    private static void drawOnGround(Underglow glow, CustomCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        Level level = car.level();
        double cx = Mth.lerp(partialTick, car.xOld, car.getX());
        double cy = Mth.lerp(partialTick, car.yOld, car.getY());
        double cz = Mth.lerp(partialTick, car.zOld, car.getZ());
        // It's there in the daytime too, but the sun, or a lamp, all but drowns it.
        float light = Math.max(car.daylight(), 0.8F * level.getBrightness(LightLayer.BLOCK, car.blockPosition().above()) / 15.0F);
        float strength = (1.0F - 0.72F * light) * 0.62F * (float) Math.min(1.0, (GROUND_DISTANCE - distance) / 8.0);
        float sin = Mth.sin(yaw * Mth.DEG_TO_RAD);
        float cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
        double reach = Math.hypot(car.frame().width + REACH, Math.max(car.frame().tail, -car.frame().nose) + REACH) / 16.0;
        VertexConsumer consumer = buffers.getBuffer(RenderType.eyes(WHITE));
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int bx = Mth.floor(cx - reach); bx <= Mth.floor(cx + reach); bx++) {
            for (int bz = Mth.floor(cz - reach); bz <= Mth.floor(cz + reach); bz++) {
                if (glow.misses(bx + 0.5 - cx, bz + 0.5 - cz, sin, cos)) {
                    continue;
                }
                double ground = ground(level, at.set(bx, 0, bz), cy);
                if (Double.isNaN(ground)) {
                    continue;
                }
                float near = strength * (float) Mth.clamp(1.0 - (cy - ground) / 1.2, 0.0, 1.0);
                for (int piece = 0; piece < PIECES * PIECES; piece++) {
                    double x = bx - cx + (double) (piece % PIECES) / PIECES;
                    double z = bz - cz + (double) (piece / PIECES) / PIECES;
                    glow.tile(consumer, pose.last(), x, ground - cy + 0.012, z, 1.0 / PIECES, sin, cos, near);
                }
            }
        }
    }

    /** Whether no light gets to the block whose middle is (dx, dz) from the car. */
    private boolean misses(double dx, double dz, float sin, float cos) {
        float x = (float) (-dx * cos - dz * sin) * 16.0F;
        float z = (float) (dx * sin - dz * cos) * 16.0F;
        float over = REACH + 11.4F; // half a block's diagonal
        return Math.abs(x) > layout.frame.width + over || z > layout.frame.tail + over || z < layout.frame.nose - over;
    }

    /** The top of the ground in {@code at}'s column, near {@code y}; or NaN if there's a wall there, or a drop. */
    private static double ground(Level level, BlockPos.MutableBlockPos at, double y) {
        int from = Mth.floor(y + 0.55);
        for (int by = from; by >= Mth.floor(y - 1.2); by--) {
            VoxelShape shape = level.getBlockState(at.setY(by)).getCollisionShape(level, at);
            if (!shape.isEmpty()) {
                double top = by + shape.max(Direction.Axis.Y);
                return top > y + 0.6 ? Double.NaN : top;
            }
        }
        return Double.NaN;
    }

    private void tile(VertexConsumer consumer, PoseStack.Pose pose, double x, double y, double z, double size, float sin, float cos, float strength) {
        int[] colors = new int[4];
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            double dx = x + (i >= 2 ? size : 0.0);
            double dz = z + (i == 1 || i == 2 ? size : 0.0);
            float px = (float) (-dx * cos - dz * sin) * 16.0F;
            float pz = (float) (dx * sin - dz * cos) * 16.0F;
            colors[i] = color(px, pz, strength * fall(px, pz), 0.0F);
            any |= colors[i] != 0;
        }
        for (int i = 0; any && i < 4; i++) {
            consumer.addVertex(pose, (float) (x + (i >= 2 ? size : 0.0)), (float) y, (float) (z + (i == 1 || i == 2 ? size : 0.0))).setColor(0xFF000000 | colors[i])
                    .setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }
}
