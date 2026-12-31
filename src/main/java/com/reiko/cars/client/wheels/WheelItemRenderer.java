package com.reiko.cars.client.wheels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.wheels.Mounting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/** Draws rims, tires, brakes, exhaust headers, gas tanks, handlebars, springs, shocks, forks, engine blocks, electric motors' insides and battery modules of people's own, and wheels that have been put together, as items and in the machines that make them. */
public final class WheelItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** What the items' extensions hand out. (It can't be made until the game's further on.) */
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private WheelItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new WheelItemRenderer();
            }
            return renderer;
        }
    };
    /** The size of wheel to show one as, and how many of the model's pixels its tire is across. */
    public static final String MODEL = "6";
    public static final float ACROSS = 12.0F;

    /** A size that each sort comes in. */
    private static final java.util.function.Function<CustomPart, String> MODEL_OF = part -> part.design() instanceof com.reiko.cars.springs.SpringDesign ? com.reiko.cars.springs.SpringShapes.SHOWN
            : part.kind() == PartKind.HEADERS ? com.reiko.cars.headers.HeaderShapes.MODEL
            : part.kind() == PartKind.MUFFLER ? com.reiko.cars.mufflers.MufflerShapes.BACK : part.design() instanceof com.reiko.cars.electric.hand.HandDesign ? com.reiko.cars.electric.hand.HandShapes.ALONE : part.kind() == PartKind.TANK ? com.reiko.cars.bikeparts.BikePartShapes.TANK : part.kind() == PartKind.STEERING_WHEEL ? com.reiko.cars.bikeparts.BikePartShapes.BARS : part.isToyOnly() ? "x48" : part.isBike() ? "x55" : MODEL;

    private WheelItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null) {
            return;
        }
        if (part.isBlock()) { // (an engine that somebody's cast, with whatever's in it)
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            com.reiko.cars.client.casting.CastingView.item(CustomPartItem.fitted(stack, 0), pose, buffers, light, overlay);
            pose.popPose();
            return;
        }
        Fitted tire = Mounting.tire(stack);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        float scale = 0.94F / ACROSS;
        if (part.kind() == PartKind.RIM && tire == null) {
            scale *= 1.3F; // (a rim by itself is smaller)
        } else if (part.kind() == PartKind.BRAKE) {
            scale *= 1.7F; // (and a brake smaller still)
        }
        if (part.design() instanceof com.reiko.cars.springs.SpringDesign) { // (tall and thin: it leans across the corners)
            PartMesh mesh = PartMesh.of(part.shape(), MODEL_OF.apply(part));
            float tall = mesh.max[1] - mesh.min[1];
            float wide = Math.max(mesh.max[0] - mesh.min[0], mesh.max[2] - mesh.min[2]);
            scale = 1.12F / (tall + 0.55F * wide);
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-32.0F));
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(200.0F));
            pose.scale(scale, scale, scale);
            pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        } else if (part.kind() == PartKind.HEADERS || part.kind() == PartKind.MUFFLER || part.kind() == PartKind.TANK || part.kind() == PartKind.STEERING_WHEEL) { // (long and low, and not about their own middle)
            PartMesh mesh = PartMesh.of(part.shape(), MODEL_OF.apply(part));
            float[] size = {mesh.max[0] - mesh.min[0], mesh.max[1] - mesh.min[1], mesh.max[2] - mesh.min[2]};
            scale = part.kind() == PartKind.STEERING_WHEEL ? 1.1F / Math.max(size[0] * 0.92F, size[1] * 1.2F) : 1.2F / Math.max(size[2] + size[0] * 0.5F, size[1] * 1.3F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
            pose.scale(scale, scale, scale);
            pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        } else if (part.design() instanceof com.reiko.cars.bikeparts.ShapedDesign) { // (seen from a corner, and all of it's in the slot)
            PartMesh mesh = PartMesh.of(part.shape(), MODEL_OF.apply(part));
            float[] size = {mesh.max[0] - mesh.min[0], mesh.max[1] - mesh.min[1], mesh.max[2] - mesh.min[2]};
            scale = 1.1F / Math.max(size[0] * 0.5F + size[2] * 0.87F, size[1] * 0.94F + size[0] * 0.3F + size[2] * 0.17F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
            pose.scale(scale, scale, scale);
            pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        } else if (part.design() instanceof com.reiko.cars.electric.hand.HandDesign made) { // (from in front and a bit above, whatever it is)
            boolean cells = made.bench() == com.reiko.cars.electric.hand.HandBench.CELL;
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(cells ? 0.0F : 150.0F));
            scale = cells ? 0.19F : 0.155F;
            pose.scale(scale, scale, scale);
            pose.translate(0.0F, cells ? -0.8F : -2.6F, 0.0F);
        } else {
            pose.scale(scale, scale, scale);
        }
        int rust = 0xFF000000 | Rust.tint(CustomPartItem.rust(stack));
        draw(part, MODEL_OF.apply(part), CustomPartItem.color(stack), rust, CustomPartItem.fitted(stack, 0), pose, buffers, light, overlay);
        if (tire != null) {
            draw(tire.part(), tire.color(), -1, pose, buffers, light, overlay);
        }
        pose.popPose();
    }

    /** Draws a rim or a tire about its middle, in the model's pixels: its outside towards -x. */
    public static void draw(CustomPart part, int paint, int tint, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(part, MODEL_OF.apply(part), paint, tint, pose, buffers, light, overlay);
    }

    public static void draw(CustomPart part, String model, int paint, int tint, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(part, model, paint, tint, null, pose, buffers, light, overlay);
    }

    public static void draw(CustomPart part, String model, int paint, int tint, @Nullable Fitted plated, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        PartMesh mesh = PartMesh.of(part.shape(), model);
        java.util.BitSet done = plated == null ? new java.util.BitSet() : com.reiko.cars.client.plating.PlateSkins.draw(mesh, plated, pose, buffers, light, overlay);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, plated == null || !mesh.isUpholstered() ? null : plated.cover())));
        PoseStack.Pose last = pose.last();
        int painted = FastColor.ARGB32.multiply(0xFF000000 | paint, tint);
        for (int face = done.nextClearBit(0); face < mesh.faces; face = done.nextClearBit(face + 1)) {
            int color = mesh.bone(face) == PartMesh.BODY ? painted : tint;
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                consumer.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(light).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }

    /** The same for a wheel: a rim and, unless it's null, the tire on it. */
    public static void draw(@Nullable Fitted rim, @Nullable Fitted tire, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (rim != null) {
            draw(rim.part(), MODEL_OF.apply(rim.part()), rim.color(), 0xFF000000 | Rust.tint(rim.rust()), rim, pose, buffers, light, overlay);
        }
        if (tire != null) {
            draw(tire.part(), tire.color(), -1, pose, buffers, light, overlay);
        }
    }
}
