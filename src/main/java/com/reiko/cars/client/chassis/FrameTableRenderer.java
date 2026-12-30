package com.reiko.cars.client.chassis;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTableBlock;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.tuning.Livery;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** The little model of a frame that stands on a Frame Table: the one that's drawn up there. */
public final class FrameTableRenderer implements BlockEntityRenderer<FrameTableBlockEntity> {
    /** How high the table is, by its model, and how long a model there's room for, in blocks. */
    private static final float TABLE = 13.2F / 16.0F;
    private static final float LONG = 0.92F;

    public FrameTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FrameTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        FrameDesign design = table.design();
        if (design.tubes.isEmpty()) {
            return;
        }
        FrameKind frame = FrameKind.of(design);
        Build build = table.shown();
        pose.pushPose();
        pose.translate(0.5F, TABLE, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-table.getBlockState().getValue(FrameTableBlock.FACING).toYRot() + 90.0F));
        float scale = LONG / ((frame.tail - frame.nose) / 16.0F);
        pose.scale(scale, scale, scale);
        int low = design.joints.stream().mapToInt(FrameDesign.Joint::y).min().orElse(0);
        pose.translate(0.0F, 0.05F - low / 32.0F, -(frame.nose + frame.tail) / 32.0F);
        CustomLook.of(design.type(), build).draw(pose, buffers, build, 0xE8ECF0, Livery.PLAIN, light, overlay, 60.0, false);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FrameTableBlockEntity table) {
        return new AABB(table.getBlockPos()).inflate(0.5);
    }
}
