package com.reiko.cars.client.bodykit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitShapes;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws grilles, bumpers and spoilers people have made in the hand, in a slot and on the ground: as they are on an everyday car. */
public final class KitItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private KitItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new KitItemRenderer();
            }
            return renderer;
        }
    };

    private KitItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof KitDesign design)) {
            return;
        }
        String model = KitShapes.model(design.what);
        PartMesh mesh = PartMesh.of(part.shape(), model);
        float wide = mesh.max[0] - mesh.min[0];
        float high = mesh.max[1] - mesh.min[1];
        float deep = mesh.max[2] - mesh.min[2];
        boolean ahead = KitView.isAhead(design.what);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        float scale;
        if (context == ItemDisplayContext.FIXED) { // (on a wall, all of it's in front of that)
            scale = 0.98F / Math.max(wide, high);
            pose.translate(0.0F, 0.0F, deep / 2.0F * scale);
        } else if (context == ItemDisplayContext.GUI) {
            // Turned a little, so it can be told from a plank.
            scale = 1.0F / Math.max(wide * 0.88F + deep * 0.3F, high + deep * 0.4F);
            pose.mulPose(Axis.XP.rotationDegrees(24.0F));
            pose.mulPose(Axis.YP.rotationDegrees(-28.0F));
        } else {
            scale = 0.95F / Math.max(wide, high);
        }
        if (ahead) {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        pose.scale(scale, scale, scale);
        pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        WheelItemRenderer.draw(part, model, CustomPartItem.color(stack), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), CustomPartItem.fitted(stack, 0), pose, buffers, light, overlay);
        pose.popPose();
    }
}
