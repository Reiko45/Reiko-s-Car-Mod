package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.trailer.TrailerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Draws a trailer somebody's built by its {@link CustomLook}, with what moves on it where it is: its gate, its jack, and the hitch
 * it's on. What's in an open one can be seen, standing on its deck.
 */
public final class CustomTrailerRenderer extends EntityRenderer<TrailerEntity> {
    /** How far off what's on the deck is still drawn, in blocks. */
    private static final double LOAD_DISTANCE = 72.0;

    public CustomTrailerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.6F;
    }

    @Override
    public void render(TrailerEntity entity, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        CustomTrailer trailer = (CustomTrailer) entity;
        if (trailer.isInvisible()) {
            return;
        }
        TrailerFrame frame = trailer.frame();
        CarEntity tractor = trailer.tractor();
        CustomLook look = CustomLook.of(trailer.trailerType(), trailer.build());
        pose.pushPose();
        CarRenderer.unmirrorInGui(pose); // the right way round in the Car Manual
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        float hurt = trailer.getHurtTime() - partialTick;
        float damage = Math.max(0.0F, trailer.getDamage() - partialTick);
        if (hurt > 0.0F) {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 80.0F * trailer.getHurtDir()));
        }
        float sway = trailer.sway(partialTick);
        if (sway != 0.0F) {
            pose.translate(0.0F, 0.0F, frame.coupler / 16.0F);
            pose.mulPose(Axis.YP.rotationDegrees(-sway));
            pose.translate(0.0F, 0.0F, -frame.coupler / 16.0F);
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);

        float open = trailer.deployAmount(partialTick);
        open = open * open * (3.0F - 2.0F * open);
        // The ball's bar points into the truck, which may be turned from the trailer.
        float mount = tractor == null ? 0.0F : Mth.wrapDegrees(Mth.rotLerp(partialTick, tractor.yRotO, tractor.getYRot()) - entityYaw) * Mth.DEG_TO_RAD;
        double distance = Math.sqrt(entityRenderDispatcher.distanceToSqr(trailer));
        look.drawTrailer(pose, buffers, trailer.build(), trailer.color(), distance, tractor == null, new Moving(frame, open, trailer.jackUp(partialTick), tractor != null, mount, trailer, partialTick),
                trailer.wheelAngle(partialTick), trailer.lightsOn(), tractor != null && CarSignals.lit(tractor, true), tractor != null && CarSignals.lit(tractor, false), light);
        if (trailer.trailerType().isImplement()) {
            if (distance < LOAD_DISTANCE) {
                drawBales(trailer.implement().bales(), frame, pose, buffers, light);
            }
        } else if (trailer.full() > 0.0F && distance < LOAD_DISTANCE && trailer.showsLoad()) {
            drawLoad(trailer, frame, pose, buffers, light);
        }
        SeamLines.draw(trailer, partialTick, pose, buffers, light, distance);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffers, light);
    }

    /** How its moving pieces are: its gate {@code open} (0 to 1), its jack up (0 to 1), and the ball it's on turned by {@code mount}. */
    private record Moving(TrailerFrame frame, float open, float jack, boolean hitched, float mount, CustomTrailer trailer, float partialTick) implements CustomCarModel.Moves {
        @Override
        public float open(com.reiko.cars.custom.Leaf.Opens what) {
            return what.isFarm() ? trailer.implement().of(what, partialTick) : 0.0F;
        }

        @Override
        public boolean pose(CustomCarModel.Mover mover, PoseStack pose) {
            switch (mover.slot()) {
                case COUPLER -> {
                    if (!hitched || !frame.ball) {
                        return false;
                    }
                    pose.mulPose(Axis.YP.rotation(mount));
                }
                case JACK -> pose.translate(0.0F, -jack * frame.legs / 16.0F, 0.0F);
                case GATE -> swing(mover.part(), mover.side(), pose);
                default -> {
                }
            }
            return true;
        }

        private void swing(CustomPart gate, int side, PoseStack pose) {
            switch (gate.id()) {
                case "gate_doors" -> pose.mulPose(Axis.YP.rotationDegrees(-side * 105.0F * open));
                case "gate_bar" -> pose.mulPose(Axis.YP.rotationDegrees(100.0F * open));
                case "gate_roller" -> pose.scale(1.0F, 1.0F - 0.92F * open, 1.0F);
                case "gate_drop" -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F * open));
                case "gate_ramp_door" -> pose.mulPose(Axis.XP.rotation(-open * slope(frame.floor - 1.0F, frame.tall - 2.2F)));
                default -> pose.mulPose(Axis.XP.rotation(-open * slope(frame.sill, frame.ramp)));
            }
        }

        /** From standing up to its end on the ground: a ramp {@code length} long, hinged {@code height} up. */
        private static float slope(float height, float length) {
            return (float) (Math.PI / 2.0 + Math.asin(Math.min(1.0F, height / length)));
        }
    }

    // ---- what's on it ----

    private static final PartMesh CRATE = PartMesh.of("load_crate", "one");
    private static final PartMesh BARREL = PartMesh.of("load_barrel", "one");
    private static final PartMesh SACKS = PartMesh.of("load_sacks", "one");
    private static final PartMesh LOG = PartMesh.of("load_log", "one");
    /** Pixels from the middle of one crate to the next, and how high one is. */
    private static final float STEP = 10.6F;
    private static final float CRATE_HIGH = 9.0F;
    private static final float LOG_WIDE = 6.1F;

    /** As much on its deck as there is in it: crates, barrels and sacks from the front back, or logs, one layer on another. */
    private static void drawLoad(CustomTrailer trailer, TrailerFrame frame, PoseStack pose, MultiBufferSource buffers, int light) {
        CustomPart sides = trailer.build().part(PartSlot.SIDES);
        boolean logs = sides != null && sides.stat("logs") > 0.0F;
        float front = frame.deckFrom(logs ? 0.85F : 0.4F);
        float wide = frame.width * 2.0F - 3.0F;
        float length = frame.back - front - 3.0F;
        if (logs) {
            int across = (int) (wide / LOG_WIDE);
            int along = Math.max(1, (int) (length / 31.0F));
            int most = 0;
            for (int row = across; row > across - 3 && row > 0; row--) {
                most += row * along;
            }
            int left = Math.max(1, Math.round(most * trailer.full()));
            for (int layer = 0; layer < 3; layer++) {
                for (int i = 0; i < across - layer; i++) {
                    for (int j = 0; j < along && left > 0; j++, left--) {
                        float z = front + 1.5F + length * (j + 0.5F) / along;
                        draw(LOG, (i - (across - layer - 1) / 2.0F) * LOG_WIDE, frame.floor(z - 14.0F, z + 14.0F, true) + layer * LOG_WIDE * 0.87F, z, 0.0F, pose, buffers, light);
                    }
                }
            }
            return;
        }
        int along = Math.max(1, (int) (length / STEP));
        java.util.List<float[]> places = new java.util.ArrayList<>(); // x, y, z
        for (int row = 0; row < along; row++) {
            float z = front + 1.5F + (row + 0.5F) * length / along;
            int across = Math.max(1, (int) ((Math.min(frame.widthAt(z - 4.0F), frame.widthAt(z + 4.0F)) * 2.0F - 3.0F) / STEP));
            for (int i = 0; i < across; i++) {
                places.add(new float[] {(i - (across - 1) / 2.0F) * STEP, frame.floor(z - 4.0F, z + 4.0F, true), z});
            }
        }
        int spots = places.size();
        int count = Mth.clamp(Math.round(trailer.full() * spots * 1.6F), 1, spots * 2);
        boolean[] crates = new boolean[spots];
        for (int i = 0; i < count; i++) {
            int spot = i % spots;
            int random = Mth.murmurHash3Mixer(trailer.getId() * 31 + i * 7919);
            int sort = Math.floorMod(random, 20);
            PartMesh mesh = i >= spots || sort < 11 ? CRATE : sort < 16 ? BARREL : SACKS;
            if (i >= spots && !crates[spot]) {
                continue; // nothing flat to stand on
            }
            crates[spot] = mesh == CRATE;
            float[] at = places.get(spot);
            draw(mesh, at[0], at[1] + (i >= spots ? CRATE_HIGH : 0.0F), at[2], (random >> 8 & 15) - 7.5F, pose, buffers, light);
        }
    }

    /** What's on a bale wagon: two across and three along, and as high as it takes. */
    private static void drawBales(java.util.List<net.minecraft.world.level.block.state.BlockState> bales, TrailerFrame frame, PoseStack pose, MultiBufferSource buffers, int light) {
        for (int i = 0; i < bales.size(); i++) {
            pose.pushPose();
            pose.translate((i % 2 == 0 ? 15.3F : -0.2F) / 16.0F, 1.5F - (frame.floor + 1.0F + i / 6 * 15.0F) / 16.0F, (-20.6F + i / 2 % 3 * 15.8F) / 16.0F);
            pose.scale(-15.1F / 16.0F, -15.1F / 16.0F, 15.1F / 16.0F);
            net.minecraft.client.Minecraft.getInstance().getBlockRenderer().renderSingleBlock(bales.get(i), pose, buffers, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            pose.popPose();
        }
    }

    private static void draw(PartMesh mesh, float x, float y, float z, float turned, PoseStack stack, MultiBufferSource buffers, int light) {
        stack.pushPose();
        stack.translate(-x / 16.0F, 1.5F - y / 16.0F, z / 16.0F);
        stack.mulPose(Axis.YP.rotationDegrees(turned));
        PoseStack.Pose pose = stack.last();
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(ReikoCars.id(mesh.picture())));
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int c = face * 12 + i * 3;
                consumer.addVertex(pose, -mesh.corners[c] / 16.0F, -mesh.corners[c + 1] / 16.0F, mesh.corners[c + 2] / 16.0F).setColor(-1)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                        .setNormal(pose, -mesh.normals[face * 3], -mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        stack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TrailerEntity trailer) {
        return ReikoCars.id("textures/misc/white.png");
    }
}
