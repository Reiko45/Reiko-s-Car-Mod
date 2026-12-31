package com.reiko.cars.client.sheet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.sheet.SheetBenchBlock;
import com.reiko.cars.sheet.SheetBenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** The panel that's on a Sheet Metal Bench, or the few of them, lying on its table under the wheel. */
public final class SheetBenchRenderer implements BlockEntityRenderer<SheetBenchBlockEntity> {
    /** How high the table is, by its model, in blocks. */
    private static final float TABLE = 13.2F / 16.0F;

    public SheetBenchRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SheetBenchBlockEntity bench, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Fitted panel = bench.panel();
        if (panel == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, TABLE, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-bench.getBlockState().getValue(SheetBenchBlock.FACING).toYRot() + 180.0F));
        pose.translate(0.0F, 0.0F, -0.08F);
        // (Doors that are made together lie on top of each other.)
        for (int i = bench.count(); i > 0; i--) {
            PartPreview.drawPanel(panel, pose, buffers, light, overlay, 0.98F);
            pose.translate(0.0F, 0.035F, 0.0F);
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SheetBenchBlockEntity bench) {
        return new AABB(bench.getBlockPos()).inflate(0.5);
    }
}
