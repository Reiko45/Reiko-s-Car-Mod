package com.reiko.cars.client.cage;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageShapes;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws roll cages that people have made themselves, as items. */
public final class CageItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private CageItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new CageItemRenderer();
            }
            return renderer;
        }
    };

    private CageItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof CageDesign design)) {
            return;
        }
        PartMesh mesh = PartMesh.of(part.shape(), CageShapes.SHOWN);
        float wide = mesh.max[0] - mesh.min[0];
        float deep = mesh.max[2] - mesh.min[2];
        // (On a wall it's as big as it is; anywhere else, it fills what there is, turned the way it's shown below.)
        float across = wide * 0.82F + deep * 0.57F;
        float tall = (mesh.max[1] - mesh.min[1]) * 0.94F + (wide * 0.57F + deep * 0.82F) * 0.34F;
        float scale = context == ItemDisplayContext.FIXED ? 1.0F / 16.0F : 1.04F / Math.max(across, tall);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(20.0F));
            pose.mulPose(Axis.YP.rotationDegrees(215.0F));
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        pose.scale(scale, scale, scale);
        pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, context == ItemDisplayContext.FIXED ? -mesh.max[2] : -(mesh.max[2] + mesh.min[2]) / 2.0F);
        CageLook.draw(mesh, CustomPartItem.color(stack), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), stack.get(ModDataComponents.UPHOLSTERY.get()), CustomPartItem.fitted(stack, 0), pose, buffers, light, overlay);
        pose.popPose();
    }
}
