package com.reiko.cars.client.casting;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.tuning.Livery;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** What's drawn up at an Engine Foundry, turned any way round: the block by itself, or with everything a stock one has in it. And blocks in a hand, or anywhere else there are items. */
public final class CastingView {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    /** How long the longest there is comes out, in the models' pixels: what's drawn is to scale with that, more or less. */
    private static final float LONGEST = 9.0F;

    float yaw = -38.0F;
    float pitch = 20.0F;
    private float zoom = 1.0F;
    @Nullable
    private BlockDesign last;
    private boolean lastWhole;
    private Fitted engine;

    static CustomPart part(BlockDesign design) {
        return CustomParts.get(BlockDesign.PART).with(design);
    }

    void turn(float byYaw, float byPitch) {
        yaw += byYaw;
        pitch = Mth.clamp(pitch + byPitch, -70.0F, 90.0F);
    }

    void zoom(float by) {
        zoom = Mth.clamp(zoom * by, 0.7F, 3.0F);
    }

    void look(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    /** Draws {@code design} about ({@code cx}, {@code cy}), as big as there's room for in that much of the screen; and a small one smaller than a big one, but not by as much as it is. */
    void draw(GuiGraphics graphics, BlockDesign design, boolean whole, float cx, float cy, float wide, float tall) {
        if (!design.equals(last) || whole != lastWhole) {
            last = design;
            lastWhole = whole;
            engine = whole ? Engines.stock(part(design), Grade.STOCK) : Fitted.tight(part(design));
        }
        EngineSize size = design.size();
        double sin = Math.abs(Math.sin(Math.toRadians(yaw)));
        double cos = Math.abs(Math.cos(Math.toRadians(yaw)));
        double up = Math.toRadians(pitch);
        double across = 2.0 * (size.side() * cos + size.half() * sin);
        double deep = 2.0 * (size.side() * sin + size.half() * cos);
        double high = size.top() * Math.cos(up) + deep * Math.abs(Math.sin(up));
        float scale = (float) Math.min(wide / across, tall / high) * (size.half() > LONGEST * 0.8F ? 0.86F : 0.94F);
        scale *= (float) Math.pow(Mth.clamp(size.half() / LONGEST, 0.2F, 1.0F), 0.22) * 1.1F * zoom;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        pose.scale(scale * 16.0F, scale * 16.0F, -scale * 16.0F);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.translate(0.0F, -size.top() / 32.0F, 0.0F);
        Lighting.setupForEntityInInventory();
        CustomLook.of(engine).draw(pose, graphics.bufferSource(), engine.inside(), engine.color(), Livery.PLAIN, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 2.0, false);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** The shape of it from its side (or from in front, for a motorcycle's), all in one color: the hole there is in the sand, or the metal in that. */
    static void shape(GuiGraphics graphics, BlockDesign design, float cx, float cy, float wide, float tall, float deep, int color) {
        PartMesh mesh = PartMesh.of(part(design).shape(), design.model(part(design)));
        boolean front = design.layout().isBike();
        int along = front ? 0 : 2;
        float scale = Math.min(wide / (mesh.max[along] - mesh.min[along]), tall / (mesh.max[1] - mesh.min[1]));
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, deep);
        pose.scale(scale, scale, -scale * 0.3F);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.YP.rotationDegrees(front ? 180.0F : 90.0F));
        pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(WHITE));
        PoseStack.Pose last = pose.last();
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color).setUv(0.5F, 0.5F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** One as an item, about the middle of its slot, with everything that's in it. */
    public static void item(Fitted engine, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(engine.part().design() instanceof BlockDesign design)) {
            return;
        }
        EngineSize size = design.size();
        float across = 1.5F * (size.side() + size.half());
        float high = size.top() + 0.7F * (size.side() + size.half());
        float scale = 15.0F / Math.max(across, high);
        pose.scale(scale, scale, scale); // (which way round it is in a slot, its model says)
        pose.translate(0.0F, -size.top() / 32.0F, 0.0F);
        CustomLook.of(engine).draw(pose, buffers, engine.inside(), engine.color(), Livery.PLAIN, light, overlay, 2.0, false);
    }
}
