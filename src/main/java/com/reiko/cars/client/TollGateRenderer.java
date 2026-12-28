package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.toll.TollGateBlock;
import com.reiko.cars.toll.TollGateBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A toll gate's barrier arm, drawn from its pole: red and white stripes three and a half blocks long, with a red lamp
 * at the tip, swinging up when the gate opens and down when it shuts.
 */
public final class TollGateRenderer implements BlockEntityRenderer<TollGateBlockEntity> {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/entity/white.png");
    /** The arm's length, from the pole's middle, and its cross-section, in pixels. */
    private static final float LENGTH = 56.0F;
    private static final float HEIGHT = 3.0F;
    private static final float DEPTH = 2.0F;
    /** Where it pivots: the top of the pole, in pixels. */
    private static final float PIVOT_Y = 17.0F;
    private static final int RED = 0xD32F2F;
    private static final int WHITE_PAINT = 0xF2F2EE;
    private static final int RUBBER = 0x232326;
    private static final int IRON = 0x5A5D64;

    public TollGateRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TollGateBlockEntity gate, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = gate.getBlockState();
        if (!(state.getBlock() instanceof TollGateBlock)) {
            return;
        }
        Direction arm = TollGateBlock.armDirection(state);
        poseStack.pushPose();
        poseStack.translate(0.5F, PIVOT_Y / 16.0F, 0.5F);
        // Face the arm along +x, then swing it up about the axis across the road.
        poseStack.mulPose(Axis.YP.rotationDegrees(-arm.toYRot() - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(gate.lift(partialTick) * 85.0F));
        VertexConsumer buffer = buffers.getBuffer(RenderType.entitySolid(WHITE));
        PoseStack.Pose pose = poseStack.last();
        float h = HEIGHT / 32.0F;
        float d = DEPTH / 32.0F;
        int stripes = 14;
        float step = LENGTH / 16.0F / stripes;
        for (int i = 0; i < stripes; i++) {
            bar(buffer, pose, i * step, (i + 1) * step, h, d, i == stripes - 1, i % 2 == 0 ? WHITE_PAINT : RED, light);
        }
        // The rubber along its foot, the clamp that holds it to the pivot, and a lamp at every other red stripe.
        float tip = LENGTH / 16.0F;
        box(buffer, pose, 0.3F, -h - 0.025F, -d * 0.35F, tip - 0.02F, -h, d * 0.35F, RUBBER, light);
        box(buffer, pose, -0.1F, -h * 1.15F, -d * 1.12F, 0.16F, h * 1.15F, d * 1.12F, IRON, light);
        for (int i = 3; i < stripes; i += 4) {
            float x = (i + 0.5F) * step;
            box(buffer, pose, x - 0.05F, h, -0.035F, x + 0.05F, h + 0.015F, 0.035F, RUBBER, light);
            box(buffer, pose, x - 0.035F, h + 0.015F, -0.025F, x + 0.035F, h + 0.06F, 0.025F, 0xFF5252, LightTexture.FULL_BRIGHT);
        }
        box(buffer, pose, tip, -h * 0.5F, -d * 0.5F, tip + 0.02F, h * 0.5F, d * 0.5F, 0xFF5252, LightTexture.FULL_BRIGHT);
        // The counterweight behind the pivot: three iron plates bolted together.
        for (int i = 0; i < 3; i++) {
            float x = -0.36F + i * 0.09F;
            box(buffer, pose, x, -h * 1.5F, -d * (i == 1 ? 1.2F : 1.05F), x + 0.08F, h * 1.5F, d * (i == 1 ? 1.2F : 1.05F), 0x2B2B30, light);
        }
        box(buffer, pose, -0.38F, -0.03F, -0.03F, -0.1F, 0.03F, 0.03F, 0x8A8E96, light);
        poseStack.popPose();
    }

    /** A piece of the arm along x, its long edges cut off at an angle, with its end closed if it's the {@code last}. */
    private static void bar(VertexConsumer buffer, PoseStack.Pose pose, float x0, float x1, float h, float d, boolean last, int rgb, int light) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        float c = 0.022F;
        float[][] ring = {{h, -d + c}, {h, d - c}, {h - c, d}, {-h + c, d}, {-h, d - c}, {-h, -d + c}, {-h + c, -d}, {h - c, -d}};
        for (int i = 0; i < ring.length; i++) {
            float[] p = ring[i];
            float[] q = ring[(i + 1) % ring.length];
            float ny = q[1] - p[1];
            float nz = p[0] - q[0];
            float length = Mth.sqrt(ny * ny + nz * nz);
            ny /= length;
            nz /= length;
            float shade = 0.8F * nz * nz + (ny > 0 ? 1.0F : 0.5F) * ny * ny;
            quad(buffer, pose, light, r, g, b, shade, 0, ny, nz, x0, p[0], p[1], x0, q[0], q[1], x1, q[0], q[1], x1, p[0], p[1]);
        }
        if (last) {
            quad(buffer, pose, light, r, g, b, 0.6F, 1, 0, 0, x1, -h + c, -d, x1, h - c, -d, x1, h - c, d, x1, -h + c, d);
            quad(buffer, pose, light, r, g, b, 0.6F, 1, 0, 0, x1, -h, -d + c, x1, -h + c, -d + c, x1, -h + c, d - c, x1, -h, d - c);
            quad(buffer, pose, light, r, g, b, 0.6F, 1, 0, 0, x1, h - c, -d + c, x1, h, -d + c, x1, h, d - c, x1, h - c, d - c);
        }
    }

    /** A solid-coloured box from (x0, y0, z0) to (x1, y1, z1), in blocks. */
    static void box(VertexConsumer buffer, PoseStack.Pose pose, float x0, float y0, float z0, float x1, float y1, float z1, int rgb, int light) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        // top, bottom, and the four sides, each a little darker than the last, as the game shades faces
        quad(buffer, pose, light, r, g, b, 1.0F, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(buffer, pose, light, r, g, b, 0.5F, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(buffer, pose, light, r, g, b, 0.8F, 0, 0, -1, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(buffer, pose, light, r, g, b, 0.8F, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(buffer, pose, light, r, g, b, 0.6F, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(buffer, pose, light, r, g, b, 0.6F, 1, 0, 0, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(VertexConsumer buffer, PoseStack.Pose pose, int light, int r, int g, int b, float shade, float nx, float ny, float nz,
                             float... corners) {
        int sr = Math.round(r * shade);
        int sg = Math.round(g * shade);
        int sb = Math.round(b * shade);
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++) {
            buffer.addVertex(pose, corners[i * 3], corners[i * 3 + 1], corners[i * 3 + 2])
                    .setColor(sr, sg, sb, 255)
                    .setUv(uv[i][0], uv[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(TollGateBlockEntity gate) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(TollGateBlockEntity gate) {
        return new AABB(gate.getBlockPos()).inflate(4.0);
    }
}
