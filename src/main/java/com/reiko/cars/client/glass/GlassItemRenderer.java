package com.reiko.cars.client.glass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.LampState;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PaneItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Draws lights and panes of glass that people have made themselves, as items. */
public final class GlassItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private GlassItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new GlassItemRenderer();
            }
            return renderer;
        }
    };

    private GlassItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        PaneDesign pane = PaneItem.of(stack);
        if (pane != null) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            float size = 0.92F / (Math.max(pane.wide, pane.tall) + 1.0F);
            pose.scale(size, size, size);
            PaneLook.draw(pane, PaneItem.craft(stack).level(), pose, buffers, light, overlay, 0xE6E8EC);
            pose.popPose();
            return;
        }
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !(part.design() instanceof LampDesign design)) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        PartMesh mesh = PartMesh.of(part.shape(), LampShapes.ALONE);
        float scale = 0.98F / Math.max(mesh.max[0] - mesh.min[0], mesh.max[1] - mesh.min[1]);
        if (context == ItemDisplayContext.FIXED) { // (on a wall, all of it's in front of that)
            pose.translate(0.0F, 0.0F, (design.rear ? -mesh.min[2] : mesh.max[2]) * scale + 0.01F);
        }
        if (!design.rear) {
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
        }
        pose.scale(scale, scale, scale);
        // (On, so there's something to see of what color they are.)
        lamps(design, mesh, CustomPartItem.color(stack), 0xFF000000 | Rust.tint(CustomPartItem.rust(stack)), LampState.ON, pose, buffers, context == ItemDisplayContext.GUI, light, overlay);
        pose.popPose();
    }

    /** Draws one side's lights about their middle, in the model's pixels, each lamp as {@code now} has it. They look ahead, toward -z, or if they're for the back, behind. */
    public static void lamps(LampDesign design, PartMesh mesh, int paint, int tint, LampState now, PoseStack pose, MultiBufferSource buffers, boolean flat, int light, int overlay) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(Dressed.texture(mesh, null)));
        VertexConsumer shining = flat ? Shining.flat(consumer) : Shining.out(consumer);
        PoseStack.Pose last = pose.last();
        int painted = FastColor.ARGB32.multiply(0xFF000000 | paint, tint);
        for (int face = 0; face < mesh.faces; face++) {
            int bone = mesh.bone(face);
            int color = bone == PartMesh.LAMP ? LampClock.color(design, mesh.tag(face), now) : bone == PartMesh.BODY ? painted : tint;
            int bright = bone == PartMesh.LAMP ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : light;
            VertexConsumer to = bone == PartMesh.LAMP ? shining : consumer;
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(bright).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }
}
