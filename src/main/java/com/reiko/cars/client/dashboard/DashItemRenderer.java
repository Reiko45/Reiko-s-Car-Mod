package com.reiko.cars.client.dashboard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashShapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws dashboards that people have made themselves, as items. */
public final class DashItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private DashItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new DashItemRenderer();
            }
            return renderer;
        }
    };

    /** How wide it is in an item frame, of which it'd only fill a strip otherwise. */
    private static final float WALL = 1.6F;

    private DashItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof DashDesign design)) {
            return;
        }
        PartMesh mesh = PartMesh.of(part.shape(), DashShapes.MODEL);
        float wide = mesh.max[0] - mesh.min[0];
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        boolean slot = context == ItemDisplayContext.GUI;
        if (context == ItemDisplayContext.FIXED) { // (on a wall, all of it's in front of that)
            pose.translate(0.0F, 0.0F, 0.01F - mesh.min[2] * WALL / wide);
        } else if (slot) {
            // (It's far too wide for a slot: from beside the driver, there's more of it to see.)
            pose.mulPose(Axis.XP.rotationDegrees(24.0F));
            pose.mulPose(Axis.YP.rotationDegrees(38.0F));
        }
        float scale = (slot ? 1.2F : context == ItemDisplayContext.FIXED ? WALL : 0.98F) / wide;
        pose.scale(scale, scale, scale);
        pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, context == ItemDisplayContext.FIXED ? 0.0F : -(mesh.max[2] + mesh.min[2]) / 2.0F);
        DashModel.draw(design, TryOut.STILL, com.reiko.cars.paint.Paint.rgb(CustomPartItem.color(stack)), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), pose, buffers,
                slot ? DashPen.Lit.SLOT : DashPen.Lit.WORLD, light, overlay);
        pose.popPose();
    }
}
