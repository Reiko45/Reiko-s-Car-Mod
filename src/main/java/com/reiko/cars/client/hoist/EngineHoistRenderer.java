package com.reiko.cars.client.hoist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.hoist.EngineHoist;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.tuning.Livery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** An Engine Hoist: its boom up as far as it is, the ram that holds it there, and its hook, with whatever's hanging from it. */
public final class EngineHoistRenderer extends EntityRenderer<EngineHoist> {
    private static final ModelResourceLocation BASE = piece("engine_hoist_base");
    private static final ModelResourceLocation BOOM = piece("engine_hoist_boom");
    private static final ModelResourceLocation RAM = piece("engine_hoist_ram");
    private static final ModelResourceLocation ROD = piece("engine_hoist_rod");
    private static final ModelResourceLocation HOOK = piece("engine_hoist_hook");

    // By the models, in pixels: where the ram's foot is on the mast, and the pin its rod's on, under the boom.
    private static final float FOOT_HEIGHT = 10.0F;
    private static final float FOOT_BACK = 3.4F;
    private static final float LUG_DOWN = -1.5F;
    private static final float LUG_OUT = 8.5F;

    public EngineHoistRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.6F;
    }

    private static ModelResourceLocation piece(String name) {
        return ModelResourceLocation.standalone(ReikoCars.id("block/" + name));
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (ModelResourceLocation piece : new ModelResourceLocation[] {BASE, BOOM, RAM, ROD, HOOK}) {
            event.register(piece);
        }
    }

    @Override
    public void render(EngineHoist hoist, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(hoist, entityYaw, partialTick, pose, buffers, light);
        float angle = hoist.boom(partialTick);
        float sin = Mth.sin(angle * Mth.DEG_TO_RAD);
        float cos = Mth.cos(angle * Mth.DEG_TO_RAD);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTick, hoist.yRotO, hoist.getYRot())));
        float hurt = hoist.getHurtTime() - partialTick;
        if (hurt > 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0.0F, hoist.getDamage() - partialTick) / 30.0F * hoist.getHurtDir()));
        }
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        // From here on it's in the models' own measure, its front to the north.
        draw(BASE, pose, buffers, light);
        pose.pushPose();
        pose.translate(0.0F, EngineHoist.PIN_HEIGHT, EngineHoist.PIN_BACK);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        draw(BOOM, pose, buffers, light);
        pose.popPose();
        // The ram leans to wherever the pin on the boom's got to.
        float lugY = EngineHoist.PIN_HEIGHT + LUG_DOWN * cos + LUG_OUT * sin;
        float lugZ = EngineHoist.PIN_BACK + LUG_DOWN * sin - LUG_OUT * cos;
        float lean = (float) Mth.atan2(lugZ - FOOT_BACK, lugY - FOOT_HEIGHT) * Mth.RAD_TO_DEG;
        pose.pushPose();
        pose.translate(0.0F, FOOT_HEIGHT, FOOT_BACK);
        pose.mulPose(Axis.XP.rotationDegrees(lean));
        draw(RAM, pose, buffers, light);
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0F, lugY, lugZ);
        pose.mulPose(Axis.XP.rotationDegrees(lean));
        draw(ROD, pose, buffers, light);
        pose.popPose();
        // The hook hangs straight down, and what's on it with it.
        pose.translate(0.0F, EngineHoist.PIN_HEIGHT + EngineHoist.BOOM * sin, EngineHoist.PIN_BACK - EngineHoist.BOOM * cos);
        pose.mulPose(Axis.YP.rotationDegrees(-hoist.turn(partialTick)));
        hook(pose, buffers, light);
        EngineSwap load = hoist.load();
        if (!load.isEmpty()) {
            engine(load, pose, buffers, light, Math.sqrt(entityRenderDispatcher.distanceToSqr(hoist)));
        }
        pose.popPose();
    }

    /** Its hook, hanging from where {@code pose} is, in pixels. */
    public static void hook(PoseStack pose, MultiBufferSource buffers, int light) {
        draw(HOOK, pose, buffers, light);
    }

    /** And {@code load} on that. */
    public static void engine(EngineSwap load, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        pose.pushPose();
        pose.translate(0.0F, -EngineHoist.SLING - load.top(), 0.0F);
        pose.scale(16.0F, 16.0F, 16.0F);
        CustomLook.of(FrameKind.HOIST, load.load(), Rust.CLEAN).draw(pose, buffers, load.load(), 0xFFFFFF, Livery.PLAIN, light, OverlayTexture.NO_OVERLAY, distance, false);
        pose.popPose();
    }

    /** Draws one of the pieces where it's made to be, about where {@code pose} has the hoist's middle. */
    private static void draw(ModelResourceLocation piece, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getModelManager().getModel(piece);
        pose.pushPose();
        pose.translate(-8.0F, 0.0F, -8.0F);
        pose.scale(16.0F, 16.0F, 16.0F);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, model, 1.0F, 1.0F, 1.0F,
                light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EngineHoist hoist) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
