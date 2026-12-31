package com.reiko.cars.client.grips;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.grips.GripDesign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws steering wheels and gear levers that people have made themselves, as items. */
public final class GripItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private GripItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new GripItemRenderer();
            }
            return renderer;
        }
    };

    private GripItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof GripDesign design)) {
            return;
        }
        PartMesh mesh = GripLook.mesh(part);
        float wide = mesh.max[0] - mesh.min[0];
        float tall = mesh.max[1] - mesh.min[1];
        boolean wall = context == ItemDisplayContext.FIXED;
        // (Wheels are all about as big as each other in a slot, and so are levers; it's only on a wall that they're as big as they are.)
        float scale = wall ? 0.2F : design.isWheel() ? 0.92F / Math.max(wide, tall) : 1.02F / Math.max(6.4F, tall);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(design.isWheel() ? 14.0F : 20.0F));
            pose.mulPose(Axis.YP.rotationDegrees(design.isWheel() ? 20.0F : 40.0F));
        }
        pose.scale(scale, scale, scale);
        if (wall) { // (all of it's in front of that)
            pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, 0.05F - mesh.min[2]);
        } else {
            pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, -(mesh.max[2] + mesh.min[2]) / 2.0F);
        }
        GripLook.draw(mesh, 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), pose.last(), buffers, light, overlay);
        pose.popPose();
    }
}
