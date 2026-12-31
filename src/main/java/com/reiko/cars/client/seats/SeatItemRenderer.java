package com.reiko.cars.client.seats;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatShapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws seats that people have made themselves, as items. */
public final class SeatItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private SeatItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new SeatItemRenderer();
            }
            return renderer;
        }
    };

    private SeatItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof SeatDesign design)) {
            return;
        }
        PartMesh mesh = PartMesh.of(part.shape(), SeatShapes.SHOWN);
        float wide = mesh.max[0] - mesh.min[0];
        float tall = mesh.max[1] - mesh.min[1];
        float deep = mesh.max[2] - mesh.min[2];
        // (On a wall it's as big as it is; anywhere else, it fills what there is.)
        float scale = context == ItemDisplayContext.FIXED ? 1.0F / 16.0F : design.isBench() ? 1.12F / (wide * 0.82F + deep * 0.57F) : 1.0F / Math.max(13.0F, tall);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(16.0F));
            pose.mulPose(Axis.YP.rotationDegrees(design.isBench() ? 212.0F : 218.0F));
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        pose.scale(scale, scale, scale);
        pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, context == ItemDisplayContext.FIXED ? -mesh.max[2] : -(mesh.max[2] + mesh.min[2]) / 2.0F);
        SeatLook.draw(mesh, stack.get(ModDataComponents.UPHOLSTERY.get()), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), pose.last(), buffers, light, overlay);
        pose.popPose();
    }
}
