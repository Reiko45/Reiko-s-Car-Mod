package com.reiko.cars.client.speaker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.speaker.BoxDesign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws speaker boxes that people have built themselves, as items. */
public final class BoxItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private BoxItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new BoxItemRenderer();
            }
            return renderer;
        }
    };

    private BoxItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof BoxDesign design)) {
            return;
        }
        PartMesh mesh = BoxLook.mesh(part);
        float wide = mesh.max[0] - mesh.min[0];
        float tall = mesh.max[1] - mesh.min[1];
        float deep = mesh.max[2] - mesh.min[2];
        boolean flat = context == ItemDisplayContext.GUI;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        float scale;
        if (flat) {
            // (Its speakers are what there is to see of it: from a bit to one side, or down on them.)
            float yaw = 28.0F;
            float pitch = design.isUp() ? 48.0F : 18.0F;
            float cos = (float) Math.cos(Math.toRadians(yaw));
            float sin = (float) Math.sin(Math.toRadians(yaw));
            float across = wide * cos + deep * sin;
            float up = tall * (float) Math.cos(Math.toRadians(pitch)) + (deep * cos + wide * sin) * (float) Math.sin(Math.toRadians(pitch));
            scale = 0.96F / Math.max(across, up);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
        } else {
            scale = context == ItemDisplayContext.FIXED ? 0.94F / Math.max(wide, tall) : 0.8F / Math.max(Math.max(wide, tall), deep);
        }
        pose.scale(scale, scale, scale);
        pose.translate(-(mesh.max[0] + mesh.min[0]) / 2.0F, -(mesh.max[1] + mesh.min[1]) / 2.0F, context == ItemDisplayContext.FIXED ? -mesh.min[2] : -(mesh.max[2] + mesh.min[2]) / 2.0F);
        BoxLook.draw(mesh, design, 0.0F, 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), pose.last(), buffers, light, overlay);
        pose.popPose();
    }
}
