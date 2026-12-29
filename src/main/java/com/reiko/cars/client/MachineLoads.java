package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.construction.Crane;
import com.reiko.cars.construction.Earthworks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What a construction machine's holding: the heap in its bucket or before its blade, and what's on the crane's hook. */
public final class MachineLoads {
    private MachineLoads() {
    }

    /** The heap in a digger's bucket or a dump truck's bed, drawn with what's mostly in it. {@code poseStack} is the model's own. */
    static void drawHeap(CarEntity car, CarModel model, PoseStack poseStack, MultiBufferSource buffers, int light) {
        boolean truck = car.carType() == CarType.DUMP_TRUCK;
        int capacity = truck ? car.carType().storageRows * 9 * 64 : Earthworks.capacity(car.carType());
        BlockState block = car.machineLoadBlock();
        if (capacity <= 0 || car.machineLoad() <= 0 || block.isAir()) {
            return;
        }
        float full = Mth.clamp((float) car.machineLoad() / capacity, 0.05F, 1.0F);
        Heap heap = heapOf(car, block, poseStack, buffers, light);
        // Each part's own space, in pixels: -z the way it points, y down.
        switch (car.carType()) {
            case EXCAVATOR -> model.onMachinePart("bucket", poseStack,
                    () -> heap.draw(8.6F, -15.5F, -1.5F, -7.0F, 1.0F + 7.5F * Math.min(1.0F, full * 1.6F), 6.0F * full, 1.0F));
            case WHEEL_LOADER -> model.onMachinePart("bucket", poseStack,
                    () -> heap.draw(27.0F, -20.0F, -5.0F, 5.0F, 1.0F + 7.0F * Math.min(1.0F, full * 1.6F), 6.0F * full, -1.0F));
            case BULLDOZER -> {
                float size = 0.45F + 0.55F * full;
                model.onMachinePart("blade", poseStack,
                        () -> heap.draw(29.0F * size, -50.0F - 17.0F * size, -47.0F, 10.0F, 5.0F * size, 11.0F * size, -1.0F));
            }
            case DUMP_TRUCK -> {
                // A bucketful shows, though the bed holds many: it fills fast at first.
                float deep = Mth.sqrt(full);
                model.onBed(poseStack, () -> heap.draw(15.6F, -61.0F, -1.0F, -1.7F, 1.0F + 13.0F * deep, 10.0F * deep, -1.0F));
            }
            default -> {
            }
        }
    }

    private static Heap heapOf(CarEntity car, BlockState block, PoseStack poseStack, MultiBufferSource buffers, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(block);
        int tint = Minecraft.getInstance().getBlockColors().getColor(block, car.level(), car.blockPosition(), 0);
        return new Heap(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)), sprite, tint == -1 ? 0xFFFFFFFF : 0xFF000000 | tint, light);
    }

    /** A mound of {@code block} in something else that carries it: see {@link Heap#draw}. */
    public static void heap(CarEntity car, BlockState block, PoseStack poseStack, MultiBufferSource buffers, int light, float half, float front, float back, float floor, float rim, float peak, float up) {
        heapOf(car, block, poseStack, buffers, light).draw(half, front, back, floor, rim, peak, up);
    }

    /** A rounded mound of a block, lying in some part of a vehicle. */
    private record Heap(PoseStack poseStack, VertexConsumer consumer, TextureAtlasSprite sprite, int color, int light) {
        /** The size of its facets, in pixels, or a little more. */
        private static final float FACET = 8.0F;

        /**
         * {@code half} wide each side, from {@code front} to {@code back}, on a floor at {@code floor}, its edge {@code rim}
         * above that and its top {@code peak} higher still. {@code up} is -1 where up is -y.
         */
        void draw(float half, float front, float back, float floor, float rim, float peak, float up) {
            int across = Math.max(3, Mth.ceil(half * 2.0F / FACET));
            int along = Math.max(3, Mth.ceil((back - front) / FACET));
            PoseStack.Pose pose = poseStack.last();
            for (int i = -1; i <= across; i++) {
                for (int j = -1; j <= along; j++) {
                    // Each facet is a piece of the block's texture, a different piece from its neighbours'.
                    float u = Mth.positiveModulo(i, 2) * 0.5F;
                    float v = Mth.positiveModulo(j, 2) * 0.5F;
                    for (int k = 0; k < 4; k++) {
                        int di = k == 1 || k == 2 ? 1 : 0;
                        int dj = k >= 2 ? 1 : 0;
                        corner(pose, half, front, back, floor, rim, peak, up, i + di, j + dj, across, along, u + di * 0.5F, v + dj * 0.5F);
                    }
                }
            }
        }

        /** A point of the surface, {@code i} of {@code across} and {@code j} of {@code along}; one step beyond, it's the foot of its side. */
        private void corner(PoseStack.Pose pose, float half, float front, float back, float floor, float rim, float peak, float up, int i, int j,
                int across, int along, float tu, float tv) {
            boolean foot = i < 0 || j < 0 || i > across || j > along;
            float u = Mth.clamp((float) i / across, 0.0F, 1.0F);
            float v = Mth.clamp((float) j / along, 0.0F, 1.0F);
            float x = (u * 2.0F - 1.0F) * half;
            float z = Mth.lerp(v, front, back);
            float bump = 0.75F + 0.25F * Mth.sin(i * 2.3F + j * 4.1F); // not too smooth
            float high = foot ? 0.0F : rim + peak * Mth.sin(u * Mth.PI) * Mth.sin((0.12F + v * 0.76F) * Mth.PI) * bump;
            float y = floor + up * high;
            float nx = foot ? (i < 0 ? -1.0F : i > across ? 1.0F : 0.0F) : (u - 0.5F) * 0.8F;
            float nz = foot ? (j < 0 ? -1.0F : j > along ? 1.0F : 0.0F) : (v - 0.5F) * 0.8F;
            float ny = foot ? 0.0F : up;
            float length = Math.max(0.001F, Mth.sqrt(nx * nx + ny * ny + nz * nz));
            consumer.addVertex(pose, x / 16.0F, y / 16.0F, z / 16.0F).setColor(color).setUv(sprite.getU(tu), sprite.getV(tv))
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx / length, ny / length, nz / length);
        }
    }

    /** What's on the crane's hook: the block hung there, and the slings round it. {@code poseStack} is at the crane, square to the world. */
    static void drawHook(CarEntity car, float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
        if (!(car.machine() instanceof Crane crane) || !crane.carrying()) {
            return;
        }
        float yaw = (Mth.rotLerp(partialTick, car.yRotO, car.getYRot()) + crane.swing(partialTick)) * Mth.DEG_TO_RAD;
        float reach = crane.reach(partialTick);
        Vec3 hook = new Vec3(-Mth.sin(yaw) * reach, crane.height(partialTick), Mth.cos(yaw) * reach);
        Vec3 world = car.getPosition(partialTick).add(hook);
        int light = LevelRenderer.getLightColor(car.level(), BlockPos.containing(world));
        CarEntity hung = crane.vehicle();
        double top;
        double halfX;
        double halfZ;
        float turned = 0.0F;
        if (hung != null) {
            top = -Crane.SLINGS;
            halfX = hung.carType().width * 0.36;
            halfZ = hung.carType().length * 0.3;
            turned = hung.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        } else {
            top = -Crane.BLOCK_SLINGS;
            halfX = 0.5;
            halfZ = 0.5;
            poseStack.pushPose();
            poseStack.translate(hook.x - 0.5, hook.y + top - 1.0, hook.z - 0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(crane.block(), poseStack, buffers, light, OverlayTexture.NO_OVERLAY,
                    net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            poseStack.popPose();
        }
        VertexConsumer rope = buffers.getBuffer(RenderType.leash());
        for (int corner = 0; corner < 4; corner++) {
            Vec3 at = new Vec3(corner % 2 == 0 ? halfX : -halfX, top + 0.02, corner < 2 ? halfZ : -halfZ).yRot(-turned);
            sling(poseStack, rope, hook.add(0.0, 0.05, 0.0), hook.add(at), light);
        }
    }

    /** A taut rope, as the game draws a lead: a cross of two thin ribbons. */
    private static void sling(PoseStack poseStack, VertexConsumer consumer, Vec3 from, Vec3 to, int light) {
        org.joml.Matrix4f pose = poseStack.last().pose();
        Vec3 along = to.subtract(from).normalize();
        Vec3 side = along.cross(new Vec3(0.0, 1.0, 0.0));
        side = side.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        for (Vec3 across : new Vec3[] {side.scale(0.022), along.cross(side).scale(0.022)}) {
            // (The leash's buffer is one long strip, so each ribbon starts and ends with a point given twice.)
            for (int i = 0; i <= 1; i++) {
                Vec3 at = i == 0 ? from : to;
                Vec3 a = at.add(across);
                Vec3 b = at.subtract(across);
                if (i == 0) {
                    vertex(consumer, pose, a, light);
                }
                vertex(consumer, pose, a, light);
                vertex(consumer, pose, b, light);
                if (i == 1) {
                    vertex(consumer, pose, b, light);
                }
            }
        }
    }

    private static void vertex(VertexConsumer consumer, org.joml.Matrix4f pose, Vec3 at, int light) {
        consumer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(0xFF5A5244).setLight(light);
    }
}
