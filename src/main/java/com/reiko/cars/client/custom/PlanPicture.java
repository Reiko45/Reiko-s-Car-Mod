package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A planned car, drawn on a screen: turned and tilted any way, with a place on it lit up through whatever's in front of that, and to be pointed at. */
public final class PlanPicture {
    /** (Drawn over the car, and adding to what's there, so that it's seen through a fender.) */
    private static final RenderType MARK = RenderType.create("reikocars_plan_mark", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
            RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader)).setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.NO_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));

    /** How it's looked at: where its middle is on the screen, how long it is there, and how it's turned and tilted, in degrees. */
    public record View(float x, float y, float width, float yaw, float pitch) {
        private void pose(PoseStack pose, FrameKind frame) {
            float scale = width / Math.max(frame.bike ? 1.75F : 2.4F, frame.length() * 0.94F);
            pose.translate(x, y, 0.0F);
            pose.scale(scale, scale, -scale);
            pose.mulPose(Axis.ZP.rotation((float) Math.PI));
            pose.mulPose(Axis.XP.rotationDegrees(-pitch));
            pose.translate(0.0F, -frame.type.height * 0.5F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            pose.translate(0.0F, 0.0F, -(frame.nose + frame.tail) / 32.0F);
        }
    }

    private PlanPicture() {
    }

    /** Draws {@code plan}, with {@code build} on it instead of its own. */
    public static void draw(GuiGraphics graphics, Blueprint plan, Build build, View view) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 200.0F);
        view.pose(pose, frame(plan, build));
        Lighting.setupForEntityInInventory();
        CustomLook.of(plan.frame(), build).draw(pose, graphics.bufferSource(), build, plan.color(), plan.livery(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private static FrameKind frame(Blueprint plan, Build build) {
        return FrameKind.of(plan.frame()).shaped(build.work());
    }

    /** Lights up what's in {@code slots}, or if there's nothing there, where {@code usual} would be, in {@code argb}. */
    public static void mark(GuiGraphics graphics, Blueprint plan, Build build, List<PartSlot> slots, java.util.function.Function<PartSlot, Fitted> usual, int argb, View view) {
        Layout layout = CustomLook.of(plan.frame(), build).layout;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 200.0F);
        view.pose(pose, frame(plan, build));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        PoseStack.Pose last = pose.last();
        VertexConsumer consumer = graphics.bufferSource().getBuffer(MARK);
        float[] at = new float[3];
        for (PartSlot slot : slots) {
            Fitted fitted = build.has(slot) ? build.get(slot) : usual.apply(slot);
            for (Piece piece : fitted == null ? List.<Piece>of() : layout.pieces(slot, fitted)) {
                for (int face = 0; face < piece.mesh.faces; face++) {
                    if (layout.hides(piece, face)) {
                        continue;
                    }
                    for (int i = 0; i < 4; i++) {
                        layout.corner(piece, face, i, at);
                        consumer.addVertex(last, at[0], at[1], at[2]).setColor(argb);
                    }
                }
            }
        }
        graphics.flush();
        pose.popPose();
    }

    /** Which of its parts is at ({@code x}, {@code y}) on the screen, the nearest of them, or null. */
    @Nullable
    public static PartSlot at(Blueprint plan, Build build, View view, double x, double y) {
        Layout layout = CustomLook.of(plan.frame(), build).layout;
        PoseStack pose = new PoseStack();
        view.pose(pose, frame(plan, build));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        Matrix4f matrix = pose.last().pose();
        PartSlot best = null;
        float nearest = -Float.MAX_VALUE;
        float[] at = new float[3];
        Vector3f[] corners = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
        for (Piece piece : layout.pieces) {
            for (int face = 0; piece.slot != null && face < piece.mesh.faces; face++) {
                if (layout.hides(piece, face)) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    matrix.transformPosition(at[0], at[1], at[2], corners[i]);
                }
                float depth = (corners[0].z + corners[1].z + corners[2].z + corners[3].z) / 4.0F;
                if (depth > nearest && isIn(corners, (float) x, (float) y)) {
                    nearest = depth;
                    best = piece.slot;
                }
            }
        }
        return best;
    }

    /** Whether ({@code x}, {@code y}) is inside a face as it's seen, whichever way round that goes. */
    private static boolean isIn(Vector3f[] corners, float x, float y) {
        boolean left = false;
        boolean right = false;
        for (int i = 0; i < 4; i++) {
            Vector3f a = corners[i];
            Vector3f b = corners[(i + 1) % 4];
            float side = (b.x - a.x) * (y - a.y) - (b.y - a.y) * (x - a.x);
            left |= side < 0.0F;
            right |= side > 0.0F;
        }
        return left != right;
    }

    /** Draws a little picture of {@code plan}, {@code size} across, once there's been time to make one. */
    public static void icon(GuiGraphics graphics, CarType type, Build build, int color, com.reiko.cars.tuning.Livery livery, int x, int y, int size) {
        ResourceLocation icon = CustomCarIcons.of(CustomCarIcons.Subject.of(type, build, Rust.CLEAN, color, livery, null, null), size);
        if (icon != null) {
            graphics.blit(icon, x, y, size, size, 0.0F, 0.0F, 16, 16, 16, 16);
        }
    }
}
