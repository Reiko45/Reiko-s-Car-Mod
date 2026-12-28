package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.tuning.Livery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws a frame or a custom car as an item: with whatever's been built on it, in its own colors. */
public final class CustomCarItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private CustomCarItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new CustomCarItemRenderer();
            }
            return renderer;
        }
    };

    private CustomCarItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof CustomCarItem item)) {
            return;
        }
        CarType type = item.carType();
        Build build = CustomCarItem.build(stack);
        int rust = CustomCarItem.rust(stack);
        int color = CarItem.colorOf(stack, type);
        Livery livery = stack.getOrDefault(ModDataComponents.LIVERY.get(), Livery.PLAIN);
        if (context == ItemDisplayContext.GUI) {
            ResourceLocation icon = CustomCarIcons.of(type, build, rust, color, livery);
            if (icon != null) {
                VertexConsumer consumer = buffers.getBuffer(RenderType.text(icon));
                PoseStack.Pose last = pose.last();
                consumer.addVertex(last, 0.0F, 1.0F, 0.5F).setColor(-1).setUv(0.0F, 0.0F).setLight(LightTexture.FULL_BRIGHT);
                consumer.addVertex(last, 0.0F, 0.0F, 0.5F).setColor(-1).setUv(0.0F, 1.0F).setLight(LightTexture.FULL_BRIGHT);
                consumer.addVertex(last, 1.0F, 0.0F, 0.5F).setColor(-1).setUv(1.0F, 1.0F).setLight(LightTexture.FULL_BRIGHT);
                consumer.addVertex(last, 1.0F, 1.0F, 0.5F).setColor(-1).setUv(1.0F, 0.0F).setLight(LightTexture.FULL_BRIGHT);
            }
            return;
        }
        FrameKind frame = FrameKind.of(type);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        float scale = 1.0F / type.length;
        pose.scale(scale, scale, scale);
        pose.translate(0.0F, -type.height * 0.5F, -(frame.nose + frame.tail) / 32.0F);
        CustomLook.of(type, build, rust).draw(pose, buffers, build, color, livery, light, overlay,
                context.firstPerson() || context == ItemDisplayContext.FIXED ? 30.0 : 60.0, false);
        pose.popPose();
    }
}
