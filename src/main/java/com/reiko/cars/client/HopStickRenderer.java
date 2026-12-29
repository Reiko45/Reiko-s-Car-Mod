package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.hop.HopStickBlock;
import com.reiko.cars.hop.HopStickBlockEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** On a hop stick: the slider a wheel pushes up its ruler, a pin where the record is, and what's on its board. */
public final class HopStickRenderer implements BlockEntityRenderer<HopStickBlockEntity> {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    /** How high the ruler goes, in pixels. */
    private static final float RULER = 47.0F;
    /** The front of the ruler and of the board, in pixels out from the middle. */
    private static final float RULER_FRONT = 1.2F;
    private static final float BOARD_FRONT = 1.9F;
    private static final int SHOWN = 3;
    private final Font font;

    public HopStickRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(HopStickBlockEntity stick, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-stick.getBlockState().getValue(HopStickBlock.FACING).toYRot()));
        poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        BlockPos at = stick.getBlockPos();
        VertexConsumer paint = buffers.getBuffer(RenderType.entitySolid(WHITE));
        if (!stick.best().isEmpty()) {
            float pin = Math.min(RULER, stick.best().getFirst().height());
            int there = LevelRenderer.getLightColor(stick.getLevel(), at.above((int) (pin / 16.0F)));
            box(poseStack.last(), paint, -3.7F, pin - 0.12F, -0.2F, 3.7F, pin + 0.12F, RULER_FRONT + 0.35F, 0xFFE8B93E, there);
        }
        float slider = Math.max(0.9F, Math.min(RULER, stick.slider(partialTick)));
        int there = LevelRenderer.getLightColor(stick.getLevel(), at.above((int) (slider / 16.0F)));
        // A collar round the ruler, with a tongue out to the side for the wheel.
        box(poseStack.last(), paint, -3.4F, slider - 0.9F, -0.9F, 3.4F, slider, RULER_FRONT + 0.5F, 0xFFC4231F, there);
        box(poseStack.last(), paint, -2.7F, slider - 0.62F, RULER_FRONT + 0.5F, 2.7F, slider - 0.28F, RULER_FRONT + 0.55F, 0xFFF4EEE0, there);

        poseStack.translate(0.0F, (HopStickBlock.TALL - 1) * 16.0F, BOARD_FRONT + 0.03F);
        boolean metric = CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.KMH;
        String unit = metric ? "hop.reikocars.cm" : "hop.reikocars.in";
        float by = metric ? HopStickBlockEntity.CENTIMETRES : HopStickBlockEntity.INCHES;
        write(poseStack, buffers, Component.translatable(unit, Math.round(stick.last() * by)), 0.0F, 10.35F, 0.44F, 0.5F, 0xFFFF9A2E);
        for (int i = 0; i < Math.min(SHOWN, stick.best().size()); i++) {
            HopStickBlockEntity.Best best = stick.best().get(i);
            float y = 6.6F - i * 1.95F;
            write(poseStack, buffers, Component.literal(font.plainSubstrByWidth((i + 1) + " " + best.name(), 55)), -5.6F, y, 0.125F, 0.0F, i == 0 ? 0xFFFFD95C : 0xFFE8E4D8);
            write(poseStack, buffers, Component.translatable(unit, Math.round(best.height() * by)), 5.6F, y, 0.125F, 1.0F, i == 0 ? 0xFFFFD95C : 0xFFE8E4D8);
        }
        poseStack.popPose();
    }

    /** Lit-up letters, {@code size} of a pixel to one of the font's; {@code side} of them to the left of {@code x}. */
    private void write(PoseStack poseStack, MultiBufferSource buffers, Component text, float x, float y, float size, float side, int color) {
        poseStack.pushPose();
        poseStack.translate(x, y, 0.0F);
        poseStack.scale(size, -size, size);
        font.drawInBatch(text, -font.width(text) * side, -font.lineHeight / 2.0F, color, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    private static void box(PoseStack.Pose pose, VertexConsumer into, float x0, float y0, float z0, float x1, float y1, float z1, int color, int light) {
        face(pose, into, color, light, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        face(pose, into, color, light, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        face(pose, into, color, light, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        face(pose, into, color, light, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        face(pose, into, color, light, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        face(pose, into, color, light, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    private static void face(PoseStack.Pose pose, VertexConsumer into, int color, int light, float nx, float ny, float nz, float... at) {
        for (int i = 0; i < 12; i += 3) {
            into.addVertex(pose, at[i], at[i + 1], at[i + 2]).setColor(color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    @Override
    public AABB getRenderBoundingBox(HopStickBlockEntity stick) {
        return new AABB(stick.getBlockPos()).expandTowards(0.0, HopStickBlock.TALL - 1, 0.0);
    }
}
