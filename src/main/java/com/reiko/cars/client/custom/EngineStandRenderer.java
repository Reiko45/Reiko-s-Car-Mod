package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartPicker.Spot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the engine on an Engine Stand, with everything that's in it so far, rolled over as far as it's been turned. */
public final class EngineStandRenderer implements BlockEntityRenderer<EngineStandBlockEntity> {
    public EngineStandRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EngineStandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Fitted engine = stand.engine();
        if (engine == null) {
            return;
        }
        Spot spot = stand.spot(partialTick);
        Vec3 at = spot.at().subtract(Vec3.atLowerCornerOf(stand.getBlockPos()));
        double distance = Math.sqrt(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(spot.at()));
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - spot.yaw()));
        pose.mulPose(Axis.ZP.rotationDegrees(spot.roll()));
        float size = (float) spot.pixel() * 16.0F;
        pose.scale(size, size, size);
        pose.translate(0.0F, -spot.axis() / 16.0F, 0.0F);
        CustomLook.of(engine).draw(pose, buffers, engine.inside(), engine.color(), com.reiko.cars.tuning.Livery.PLAIN, light, overlay, distance, false);
        pose.popPose();
    }

    /** An engine's bigger than its stand's block. */
    @Override
    public AABB getRenderBoundingBox(EngineStandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(0.6);
    }
}
