package com.reiko.cars.client.badge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws a badge that's been designed as an item: its own picture, front and back. (A blank one is an ordinary flat item.) */
public final class BadgeItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private BadgeItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new BadgeItemRenderer();
            }
            return renderer;
        }
    };

    private BadgeItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Badge badge = BadgeItem.of(stack);
        if (badge == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            var consumer = buffers.getBuffer(RenderType.text(BadgeArt.bare(badge)));
            PoseStack.Pose last = pose.last();
            float half = 0.47F;
            consumer.addVertex(last, -half, half, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(LightTexture.FULL_BRIGHT);
            consumer.addVertex(last, -half, -half, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(LightTexture.FULL_BRIGHT);
            consumer.addVertex(last, half, -half, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(LightTexture.FULL_BRIGHT);
            consumer.addVertex(last, half, half, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(LightTexture.FULL_BRIGHT);
        } else {
            BadgeArt.draw(pose, buffers, BadgeArt.bare(badge), 0.5F, 0.05F, light);
        }
        pose.popPose();
    }
}
