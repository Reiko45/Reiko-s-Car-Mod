package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.client.interior.Needles;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.client.plating.PlateSkins;
import com.reiko.cars.client.sheet.PanelSkins;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Showing;
import com.reiko.cars.interior.Upholstery;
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
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** Draws a custom car's frame or a part on a screen, turning, as it is on a middling sort of car: for the Parts Bench and JEI. */
public final class PartPreview {
    /** One of {@link #at} for each corner: where it is about the part's middle, in units of its size, y up. */
    private record Shape(List<Piece> pieces, Layout layout, float[] middle, float[] extent, float size, Needles needles, @Nullable com.reiko.cars.dashboard.DashMount dash, boolean half) {
    }

    private static final PaintShine SHINE = new PaintShine();
    private static final Map<CustomPart, Shape> SHAPES = new HashMap<>();
    /** Rims, tires and lights of people's own: there's no end of those, so only the last few. */
    private static final Map<CustomPart, Shape> OWN = new java.util.LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<CustomPart, Shape> oldest) {
            return size() > 24;
        }
    };

    /** How lights of people's own are while they're drawn on a screen. */
    static com.reiko.cars.glass.LampState lamps = com.reiko.cars.glass.LampState.OFF;

    private PartPreview() {
    }

    /** Has lights of people's own drawn as {@code now} has them, on parts and on whole cars, for as long as {@code draw} takes. */
    public static void lit(com.reiko.cars.glass.LampState now, Runnable draw) {
        lamps = now;
        try {
            draw.run();
        } finally {
            lamps = com.reiko.cars.glass.LampState.OFF;
        }
    }

    /** What color a face of {@code mesh} is drawn over its picture. */
    private static int color(Piece piece, PartMesh mesh, int face, int paint) {
        int bone = mesh.bone(face);
        if (bone == PartMesh.LAMP && piece.fitted != null && piece.fitted.part().design() instanceof com.reiko.cars.glass.LampDesign own) {
            return com.reiko.cars.client.glass.LampClock.color(own, mesh.tag(face), lamps);
        }
        return bone == PartMesh.BODY || bone == PartMesh.MOVE_PAINT ? 0xFF000000 | paint : -1;
    }

    private static Shape shape(CustomPart part) {
        return (part.isHandmade() ? OWN : SHAPES).computeIfAbsent(part, key -> {
            Showing on = Showing.of(key);
            List<Piece> gathered = Layout.gathered(key);
            return shape(gathered.isEmpty() ? on.layout().pieces(on.slot(), key) : gathered, on.layout(), key, false);
        });
    }

    /** Or a panel that's been made by hand, which is a shape of its own; {@code lone} for just one, if it's a set. */
    private static Shape shape(Fitted fitted, boolean lone) {
        return fitted.shape() == null ? shape(fitted.part().listed()) : fitted.shape().made(lone ? "alone" : "preview", () -> {
            Showing on = Showing.of(fitted.part());
            List<Piece> pieces = on.layout().pieces(on.slot(), Fitted.tight(fitted.part()).withShape(fitted.shape()));
            boolean half = lone && fitted.shape().panel == com.reiko.cars.sheet.Panel.FENDERS;
            return shape(half ? pieces.subList(0, 1) : pieces, on.layout(), fitted.part(), half);
        });
    }

    private static Shape shape(List<Piece> pieces, Layout layout, CustomPart key, boolean half) {
        float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        float[] at = new float[3];
        for (Piece piece : pieces) {
            for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
                if (half && !isLeft(piece.mesh, corner / 4)) {
                    continue;
                }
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
        Needles needles = new Needles();
        if (key.kind() == com.reiko.cars.custom.PartKind.DASHBOARD || key.kind() == com.reiko.cars.custom.PartKind.GAUGES) {
            pieces.forEach(piece -> needles.add(layout, piece));
        }
        return new Shape(pieces, layout, new float[] {(min[0] + max[0]) / 2, (min[1] + max[1]) / 2, (min[2] + max[2]) / 2}, new float[] {x, y, z}, size, needles,
                key.design() instanceof com.reiko.cars.dashboard.DashDesign ? com.reiko.cars.dashboard.DashMount.of(layout) : null, half);
    }

    /** Whether a face is on the one side of the car, going by all of its corners. */
    private static boolean isLeft(PartMesh mesh, int face) {
        return mesh.corners[face * 12] + mesh.corners[face * 12 + 3] + mesh.corners[face * 12 + 6] + mesh.corners[face * 12 + 9] > 0.0F;
    }

    /** Draws {@code part} about (cx, cy), no more than {@code width} by {@code height}, turned to {@code yaw} degrees. */
    public static void draw(GuiGraphics graphics, CustomPart part, float cx, float cy, float width, float height, float yaw) {
        draw(graphics, part, part.factoryColor(), part.cover(), cx, cy, width, height, yaw);
    }

    /** The same, painted {@code color} and covered in {@code cover} (or null, for one that isn't upholstered). */
    public static void draw(GuiGraphics graphics, CustomPart part, int color, @Nullable Upholstery cover, float cx, float cy, float width, float height, float yaw) {
        draw(graphics, shape(part), color, cover, null, cx, cy, width, height, yaw);
    }

    /** The same, as it is: painted, covered or plated, and whatever shape it's been worked into. */
    public static void draw(GuiGraphics graphics, Fitted fitted, float cx, float cy, float width, float height, float yaw) {
        draw(graphics, shape(fitted, false), com.reiko.cars.paint.Paint.rgb(fitted.color()), fitted.covering(), fitted, cx, cy, width, height, yaw);
    }

    private static void draw(GuiGraphics graphics, Shape shape, int color, @Nullable Upholstery cover, @Nullable Fitted plated, float cx, float cy, float width, float height, float yaw) {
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
        mesh(shape, color, cover, plated, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Draws a {@code part} that goes across a car, like its lights, seen from nearly straight on: as wide as there's room for, not turning. */
    public static void drawAcross(GuiGraphics graphics, CustomPart part, int color, float cx, float cy, float width, float height, float yaw) {
        Shape shape = shape(part);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        float scale = Math.min(width / (shape.extent[0] + 0.3F * shape.extent[2]), height / (shape.extent[1] + 0.2F * shape.extent[2]));
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-8.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.translate(-shape.middle[0], -shape.middle[1], -shape.middle[2]);
        Lighting.setupForEntityInInventory();
        mesh(shape, color, null, null, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private static void mesh(Shape shape, int paint, @Nullable Upholstery cover, @Nullable Fitted plated, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float[] at = new float[3];
        if (plated != null && plated.isBare()) {
            plate(shape, plated, pose, buffers, light, overlay);
        }
        for (Piece piece : shape.pieces) {
            PartMesh mesh = piece.mesh;
            PlateSkins.Skin skin = PlateSkins.of(mesh, plated, piece.isMirrored());
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(mesh.shape() != null ? PanelSkins.of(mesh) : Dressed.texture(mesh, cover)));
            VertexConsumer shining = com.reiko.cars.client.glass.Shining.shown(consumer);
            PoseStack.Pose last = pose.last();
            for (int face = 0; face < mesh.faces; face++) {
                if (shape.half && !isLeft(mesh, face) || skin != null && skin.faces().get(face)) {
                    continue;
                }
                int color = color(piece, mesh, face, paint);
                VertexConsumer to = mesh.bone(face) == PartMesh.LAMP ? shining : consumer;
                for (int i = 0; i < 4; i++) {
                    shape.layout.corner(piece, face, i, at);
                    to.addVertex(last, at[0], at[1], at[2]).setColor(color)
                            .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                            .setOverlay(overlay).setLight(light)
                            .setNormal(last, piece.normalX(face), piece.normalY(face), piece.normalZ(face));
                }
            }
        }
        if (!shape.needles.isEmpty()) {
            pose.pushPose();
            pose.mulPose(CustomCarModel.TO_PIXELS);
            shape.needles.draw(pose.last(), buffers, Needles.Reading.STILL, light, overlay);
            pose.popPose();
        }
        if (shape.dash != null) {
            com.reiko.cars.client.dashboard.InCar.show(shape.dash, pose, buffers, light);
        }
    }

    /** Draws what of it is plated, in all its glory. */
    private static void plate(Shape shape, Fitted fitted, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float[] size = shape.extent;
        SHINE.shape(shape.middle[0], shape.middle[1], shape.middle[2], size[0], size[1], size[2]);
        SHINE.begin(pose.last(), light);
        SHINE.use(fitted.color());
        for (Piece piece : shape.pieces) {
            PlateSkins.Skin skin = PlateSkins.of(piece.mesh, fitted, piece.isMirrored());
            plate(shape, piece, skin, pose.last(), SHINE.paint(buffers.getBuffer(RenderType.entityCutoutNoCull(skin.metal()))), light, overlay);
            if (skin.inlay() != null) {
                plate(shape, piece, skin, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(skin.inlay())), light, overlay);
            }
        }
        for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
            if (PaintShine.isOn() && PaintShine.wears(fitted.color(), coat)) {
                VertexConsumer consumer = SHINE.coat(coat, buffers.getBuffer(coat.type));
                for (Piece piece : shape.pieces) {
                    plate(shape, piece, PlateSkins.of(piece.mesh, fitted, piece.isMirrored()), pose.last(), consumer, light, overlay);
                }
            }
        }
    }

    private static void plate(Shape shape, Piece piece, PlateSkins.Skin skin, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        PartMesh mesh = piece.mesh;
        float[] at = new float[3];
        Vector3f point = new Vector3f();
        Vector3f normal = new Vector3f();
        for (int face = skin.faces().nextSetBit(0); face >= 0; face = skin.faces().nextSetBit(face + 1)) {
            if (shape.half && !isLeft(mesh, face)) {
                continue;
            }
            pose.transformNormal(piece.normalX(face), piece.normalY(face), piece.normalZ(face), normal);
            for (int i = 0; i < 4; i++) {
                shape.layout.corner(piece, face, i, at);
                pose.pose().transformPosition(at[0], at[1], at[2], point);
                consumer.addVertex(point.x, point.y, point.z, -1, mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight,
                        overlay, light, normal.x, normal.y, normal.z);
            }
        }
    }

    /**
     * Draws a hand-made panel in the world, lying flat with its outside up and its middle where {@code pose} is, no more than {@code across} blocks
     * wide: a hood, or one of a set of fenders. Says how thick it came out.
     */
    public static float drawPanel(Fitted panel, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float across) {
        Shape shape = shape(panel, true);
        float[] size = shape.extent;
        boolean hood = panel.shape() != null && panel.shape().panel == com.reiko.cars.sheet.Panel.HOOD;
        float scale = across / (hood ? Math.max(size[0], size[2]) : Math.max(size[1], size[2]));
        float thick = (hood ? size[1] : size[0]) * scale;
        pose.pushPose();
        pose.translate(0.0F, thick / 2.0F, 0.0F);
        if (!hood) { // (whichever side of the car it's for)
            pose.mulPose(Axis.ZP.rotationDegrees(shape.middle[0] > 0.0F ? 90.0F : -90.0F));
        }
        pose.scale(scale, scale, scale);
        pose.translate(-shape.middle[0], -shape.middle[1], -shape.middle[2]);
        mesh(shape, com.reiko.cars.paint.Paint.rgb(panel.color()), null, panel, pose, buffers, light, overlay);
        pose.popPose();
        return thick;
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
        return drawAt(Fitted.tight(part), pose, buffers, light, overlay, length, across, high, lathe);
    }

    /** The same, as it is: painted or plated. */
    public static float drawAt(Fitted fitted, PoseStack pose, MultiBufferSource buffers, int light, int overlay, float length, float across, float high, boolean lathe) {
        CustomPart part = fitted.part();
        Shape shape = shape(fitted, false);
        float[] size = shape.extent;
        pose.pushPose();
        float scale;
        float along;
        if (lathe) {
            int axle = part.kind() == com.reiko.cars.custom.PartKind.RIM ? 0 : axle(shape);
            float round = (float) Math.hypot(size[(axle + 1) % 3], size[(axle + 2) % 3]);
            scale = Math.min(length / size[axle], across / round);
            along = size[axle] * scale;
            pose.translate(along / 2.0F, 0.0F, 0.0F);
            if (axle == 1) {
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            } else if (axle == 2) {
                pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
        } else if (part.kind() == com.reiko.cars.custom.PartKind.RIM) {
            // Lying on its back.
            scale = Math.min(Math.min(length / size[2], across / size[2]), high / size[0]);
            along = size[2] * scale;
            pose.translate(0.0F, size[0] * scale / 2.0F, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-90.0F));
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
        mesh(shape, com.reiko.cars.paint.Paint.rgb(fitted.color()), fitted.covering(), fitted, pose, buffers, light, overlay);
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
        draw(graphics, type, build, color, livery, null, null, cx, cy, width, yaw);
    }

    /** The same, with {@code wrap} on it. */
    static void draw(GuiGraphics graphics, CarType type, Build build, int color, Livery livery, @org.jetbrains.annotations.Nullable com.reiko.cars.wrap.Wrap wrap,
            @org.jetbrains.annotations.Nullable com.reiko.cars.stripe.Stripes stripes, float cx, float cy, float width,
            float yaw) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        CustomCarIcons.pose(pose, FrameKind.of(type).shaped(build.work()), build, width, yaw);
        Lighting.setupForEntityInInventory();
        CustomLook.of(type, build).draw(pose, graphics.bufferSource(), build, color, livery, wrap, stripes, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 10.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
