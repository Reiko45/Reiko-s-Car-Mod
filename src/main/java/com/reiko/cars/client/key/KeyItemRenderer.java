package com.reiko.cars.client.key;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyWork;
import com.reiko.cars.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws keys that people have made themselves, as items: from corner to corner, like the ones that they haven't. */
public final class KeyItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private KeyItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new KeyItemRenderer();
            }
            return renderer;
        }
    };

    private KeyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** How much of a block there is to a point of its drawing, hung on a rack. */
    private static final float HUNG = 0.00205F;

    /** One that hangs by its ring from a hook, which is where {@code pose} is, with its buttons to the room. */
    public static void hung(ItemStack stack, KeyWork work, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        KeyDesign design = work.design();
        CarKey key = stack.get(ModDataComponents.CAR_KEY.get());
        boolean both = design.join == KeyDesign.Join.RING;
        pose.pushPose();
        pose.scale(HUNG, HUNG, HUNG);
        pose.translate(0.0F, -4.5F, 0.0F); // (it's the inside of the ring that's on the hook)
        if (!both) {
            pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
        pose.translate(0.0F, -KeyModel.ring(design), 0.0F);
        KeyModel.draw(design, work.blade(), work.badge().orElse(null), key == null ? KeyModel.usual() : key.color(), both ? KeyModel.Hang.BOTH : KeyModel.Hang.HOOK, KeyModel.Press.NONE, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        KeyWork work = KeyWork.of(stack);
        if (work == null) {
            return;
        }
        KeyDesign design = work.design();
        CarKey key = stack.get(ModDataComponents.CAR_KEY.get());
        float top = KeyModel.top(design);
        float bottom = KeyModel.bottom(design);
        boolean slot = context == ItemDisplayContext.GUI;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        if (slot) {
            pose.mulPose(Axis.XP.rotationDegrees(10.0F));
            pose.mulPose(Axis.YP.rotationDegrees(-16.0F));
        }
        pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
        float scale = 1.26F / (top - bottom);
        pose.translate(0.0F, -(top + bottom) / 2.0F * scale, 0.0F);
        pose.scale(scale, scale, scale);
        KeyModel.draw(design, work.blade(), work.badge().orElse(null), key == null ? KeyModel.usual() : key.color(), KeyModel.Hang.SLOT, KeyModel.Press.NONE,
                pose, buffers, light, overlay);
        pose.popPose();
    }
}
