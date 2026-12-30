package com.reiko.cars.client.composite;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.composite.CompositeShopBlock;
import com.reiko.cars.composite.LayupTableBlockEntity;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** What somebody's working on, lying on the table. */
public final class LayupTableRenderer implements BlockEntityRenderer<LayupTableBlockEntity> {
    public LayupTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LayupTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack stack = table.shown();
        if (stack.isEmpty()) {
            return;
        }
        Mold mold = Mold.of(stack);
        Fitted fitted = mold == null ? CustomPartItem.of(stack) == null ? null : CustomPartItem.fitted(stack, 0)
                : mold.layup() == null ? Fitted.tight(mold.part()).withShape(mold.shape()).withColor(ClothTexture.TOOLING) : mold.cast(mold.layup().composite(), mold.layup().paint());
        if (fitted == null) {
            return;
        }
        Direction front = table.getBlockState().getValue(CompositeShopBlock.FACING);
        pose.pushPose();
        pose.translate(0.5F, 13.0F / 16.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - front.toYRot()));
        switch (fitted.part().kind()) {
            case DOOR, FENDERS, SKIRTS, HOOD -> PartPreview.drawPanel(fitted, pose, buffers, light, overlay, 0.86F); // (lying down)
            default -> PartPreview.drawAt(fitted, pose, buffers, light, overlay, 0.9F, 0.8F, 0.5F, false);
        }
        pose.popPose();
    }
}
