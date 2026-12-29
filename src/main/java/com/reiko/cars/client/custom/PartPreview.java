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
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.trailer.TrailerType;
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
    private record Shape(List<Piece> pieces, Layout layout, float[] middle, float[] extent, float size) {
    }

    private static final Map<CustomPart, Shape> SHAPES = new HashMap<>();

    private PartPreview() {
    }

    private static Shape shape(CustomPart part) {
        return SHAPES.computeIfAbsent(part, key -> {
            if (key.kind().group == PartKind.Group.TRAILER) {
                return shape(key, PartSlot.of(key.kind()).getFirst(), Layout.of(trailerFor(key), Build.EMPTY));
            }
            FrameKind frame = FrameKind.of(key.isBike() ? CarType.CAFE_FRAME : key.kind().group == PartKind.Group.ADDONS || key.kind().group == PartKind.Group.WILD ? CarType.PICKUP_FRAME : CarType.MIDSIZE_FRAME);
            PartSlot slot = PartSlot.of(key.kind()).stream().filter(each -> frame.takes(each, key)).findFirst().orElseThrow();
            // An engine for the ones that bolt to it, pipes for exhaust tips, and whatever else it goes by where it is.
            Build under = Build.EMPTY;
            for (PartSlot need : frame.needs(slot)) {
                String with = switch (need) {
                    case ENGINE -> key.isBike() ? "engine_parallel_twin" : "engine_v8";
                    case EXHAUST -> "exhaust_stock";
                    case STEERING_WHEEL -> key.isBike() ? "bars_street" : null;
                    case REAR_BODY -> key.isBike() ? "tail_classic" : null;
                    case ROLLERS_LEFT, ROLLERS_RIGHT -> "rollers_tank";
                    default -> null;
                };
                under = with == null ? under : under.with(need, Fitted.tight(CustomParts.get(with)));
            }
            return shape(key, slot, Layout.of(frame, under));
        });
    }

    private static Shape shape(CustomPart key, PartSlot slot, Layout layout) {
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
        return new Shape(pieces, layout, new float[] {(min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2}, new float[] {x, y, z}, size);
    }

    /** A trailer to see {@code part} on: a short one if it's any use there. */
    private static TrailerFrame trailerFor(CustomPart part) {
        TrailerFrame tandem = TrailerFrame.of(TrailerType.TANDEM_TRAILER_FRAME);
        return tandem.goesOn(part) ? tandem : TrailerFrame.of(TrailerType.GOOSENECK_TRAILER_FRAME);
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
        mesh(shape, part, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private static void mesh(Shape shape, CustomPart part, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float[] at = new float[3];
        for (Piece piece : shape.pieces) {
            PartMesh mesh = piece.mesh;
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(ReikoCars.id(mesh.picture())));
            PoseStack.Pose last = pose.last();
            for (int face = 0; face < mesh.faces; face++) {
                int color = mesh.bone(face) == PartMesh.BODY || mesh.bone(face) == PartMesh.MOVE_PAINT ? 0xFF000000 | part.factoryColor() : -1;
                for (int i = 0; i < 4; i++) {
                    shape.layout.corner(piece, face, i, at);
                    consumer.addVertex(last, at[0], at[1], at[2]).setColor(color)
                            .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                            .setOverlay(overlay).setLight(light)
                            .setNormal(last, piece.normalX(face), piece.normalY(face), piece.normalZ(face));
                }
            }
        }
    }

    /** Which way through {@code part} a lathe would turn it: along its length, or for a disc, through it. 0 is across the car, 1 up, 2 along it. */
    private static int axle(Shape shape) {
        float[] size = shape.extent;
        int longest = size[0] >= size[1] && size[0] >= size[2] ? 0 : size[1] >= size[2] ? 1 : 2;
        int shortest = size[0] <= size[1] && size[0] <= size[2] ? 0 : size[1] <= size[2] ? 1 : 2;
        int other = longest == shortest ? (longest + 1) % 3 : 3 - longest - shortest;
        return size[other] > 0.75F * size[longest] && size[shortest] < 0.6F * size[other] ? shortest : longest;
    }

    /**
     * Draws {@code part} in the world about where {@code pose} is, for a machine that's working on it: no more than {@code length}
     * along x, and on a lathe, no wider than {@code across} all the way round that; on a mill, no wider than that along z nor taller than
     * {@code high}, and standing on {@code pose}'s floor. Says how long it came out.
     */
    public static float drawAt(CustomPart part, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float length, float across, float high, boolean lathe) {
        Shape shape = shape(part);
        float[] size = shape.extent;
        pose.pushPose();
        float scale;
        float along;
        if (lathe) {
            int axle = axle(shape);
            float round = (float) Math.hypot(size[(axle + 1) % 3], size[(axle + 2) % 3]);
            scale = Math.min(length / size[axle], across / round);
            along = size[axle] * scale;
            pose.translate(along / 2.0F, 0.0F, 0.0F);
            if (axle == 1) {
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            } else if (axle == 2) {
                pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
        } else {
            boolean turned = size[2] > size[0];
            float x = turned ? size[2] : size[0];
            float z = turned ? size[0] : size[2];
            scale = Math.min(Math.min(length / x, across / z), high / size[1]);
            along = x * scale;
            pose.translate(0.0F, size[1] * scale / 2.0F, 0.0F);
            if (turned) {
                pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
        }
        pose.scale(scale, scale, scale);
        pose.translate(-shape.middle[0], -shape.middle[1], -shape.middle[2]);
        mesh(shape, part, pose, buffers, light, overlay);
        pose.popPose();
        return along;
    }

    /** Draws a trailer on {@code type}'s frame with {@code build} on it, the same way. */
    public static void draw(GuiGraphics graphics, TrailerType type, Build build, int color, float cx, float cy, float width, float yaw) {
        CustomCarIcons.Subject subject = CustomCarIcons.Subject.of(type, build, color);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        subject.pose(pose, width, yaw);
        Lighting.setupForEntityInInventory();
        subject.look().draw(pose, graphics.bufferSource(), build, color, Livery.PLAIN, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Draws a car on {@code type}'s frame with {@code build} on it, the same way. */
    public static void draw(GuiGraphics graphics, CarType type, Build build, int color, Livery livery, float cx, float cy, float width, float yaw) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        CustomCarIcons.pose(pose, FrameKind.of(type).shaped(build.work()), build, width, yaw);
        Lighting.setupForEntityInInventory();
        CustomLook.of(type, build).draw(pose, graphics.bufferSource(), build, color, livery, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
