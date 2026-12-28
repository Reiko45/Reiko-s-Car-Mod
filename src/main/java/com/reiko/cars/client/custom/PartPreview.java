package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Livery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws a custom car's frame or a part on a screen, turning, as it is on a middling sort of car: for the Parts Bench and JEI. */
public final class PartPreview {
    /** One of {@link #at} for each corner: where it is about the part's middle, in units of its size, y up. */
    private record Shape(List<Piece> pieces, Layout layout, float[] middle, float size) {
    }

    private static final Map<CustomPart, Shape> SHAPES = new HashMap<>();

    private PartPreview() {
    }

    private static Shape shape(CustomPart part) {
        return SHAPES.computeIfAbsent(part, key -> {
            FrameKind frame = FrameKind.of(key.isBike() ? CarType.CAFE_FRAME : CarType.MIDSIZE_FRAME);
            PartSlot slot = PartSlot.of(key.kind()).stream().filter(each -> frame.takes(each, key)).findFirst().orElseThrow();
            // An engine for the ones that bolt to it, pipes for exhaust tips, and whatever else it goes by where it is.
            Build under = Build.EMPTY;
            for (PartSlot need : frame.needs(slot)) {
                String with = switch (need) {
                    case ENGINE -> key.isBike() ? "engine_parallel_twin" : "engine_v8";
                    case EXHAUST -> "exhaust_stock";
                    case STEERING_WHEEL -> key.isBike() ? "bars_street" : null;
                    case REAR_BODY -> key.isBike() ? "tail_classic" : null;
                    default -> null;
                };
                under = with == null ? under : under.with(need, Fitted.tight(CustomParts.get(with)));
            }
            Layout layout = Layout.of(frame, under);
            List<Piece> pieces = layout.pieces(slot, key);
            float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
            float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            float[] at = new float[3];
            for (Piece piece : pieces) {
                for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
                    layout.corner(piece, corner / 4, corner % 4, at);
                    for (int i = 0; i < 3; i++) {
                        min[i] = Math.min(min[i], at[i]);
                        max[i] = Math.max(max[i], at[i]);
                    }
                }
            }
            float x = max[0] - min[0];
            float y = max[1] - min[1];
            float z = max[2] - min[2];
            // As big as it gets, turning: wide enough lying down, tall enough standing up.
            float size = Math.max((float) Math.sqrt(x * x + z * z) * 0.55F, y * 1.05F + 0.3F * Math.max(x, z));
            return new Shape(pieces, layout, new float[] {(min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2}, size);
        });
    }

    /** Draws {@code part} about (cx, cy), no more than {@code width} by {@code height}, turned to {@code yaw} degrees. */
    public static void draw(GuiGraphics graphics, CustomPart part, float cx, float cy, float width, float height, float yaw) {
        Shape shape = shape(part);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        float scale = Math.min(height, width * 0.55F) / shape.size;
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-22.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.translate(-shape.middle[0], -shape.middle[1], -shape.middle[2]);
        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource buffers = graphics.bufferSource();
        float[] at = new float[3];
        for (Piece piece : shape.pieces) {
            PartMesh mesh = piece.mesh;
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(ReikoCars.id(mesh.picture())));
            PoseStack.Pose last = pose.last();
            for (int face = 0; face < mesh.faces; face++) {
                int color = mesh.bone(face) == PartMesh.BODY ? 0xFF000000 | part.factoryColor() : -1;
                for (int i = 0; i < 4; i++) {
                    shape.layout.corner(piece, face, i, at);
                    consumer.addVertex(last, at[0], at[1], at[2]).setColor(color)
                            .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                            .setNormal(last, piece.normalX(face), piece.normalY(face), piece.normalZ(face));
                }
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Draws a car on {@code type}'s frame with {@code build} on it, the same way. */
    public static void draw(GuiGraphics graphics, CarType type, Build build, int color, Livery livery, float cx, float cy, float width, float yaw) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        CustomCarIcons.pose(pose, FrameKind.of(type), width, yaw);
        Lighting.setupForEntityInInventory();
        CustomLook.of(type, build).draw(pose, graphics.bufferSource(), build, color, livery, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
