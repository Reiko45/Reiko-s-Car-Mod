package com.reiko.cars.client.farm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.client.MachineLoads;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FarmLeaves;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.farm.FarmGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/** What's in a front loader: a heap in its bucket, or bales on its spears. */
public final class LoaderLoad {
    private LoaderLoad() {
    }

    /** ({@code pose} is where the car's drawn, turned the way it faces.) */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        BlockState block = car.machineLoadBlock();
        int count = car.machineLoad();
        Matrix4f bucket = count <= 0 || block.isAir() ? null : FarmLeaves.bucket(car, partialTick);
        if (bucket == null) {
            return;
        }
        FrameKind frame = car.frame();
        float k = frame.farmScale();
        float half = frame.type == com.reiko.cars.car.CarType.GARDEN_TRACTOR_FRAME ? 9.6F : 15.0F;
        float back = frame.farmEnd() - 2.6F; // (its back, and all of it: loader in farm_front.py)
        pose.pushPose();
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        Matrix4f body = car.stance().body(partialTick);
        if (body != null) {
            pose.mulPose(body);
        }
        pose.mulPose(bucket);
        if (FarmGear.isBale(block)) {
            int across = half > 14.0F && count > 1 ? 2 : 1;
            for (int i = 0; i < Math.min(count, across * 2); i++) {
                pose.pushPose();
                pose.translate(across == 1 ? -7.5F : i % 2 == 0 ? -15.4F : 0.4F, 0.8F + i / across * 15.0F, back - 15.6F);
                pose.scale(15.0F, 15.0F, 15.0F);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block, pose, buffers, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
                pose.popPose();
            }
        } else {
            float full = Mth.clamp((float) count / FarmGear.BUCKET, 0.05F, 1.0F);
            pose.scale(16.0F, 16.0F, 16.0F);
            MachineLoads.heap(car, block, pose, buffers, light, half - 0.5F, back - 7.4F * k, back - 0.8F * k, 0.5F, 1.0F + 4.2F * k * Math.min(1.0F, full * 1.5F), 4.5F * k * full, 1.0F);
        }
        pose.popPose();
    }
}
