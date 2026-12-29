package com.reiko.cars.client.machining;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Cutting;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.MachineBlock;
import com.reiko.cars.machining.MachineBlockEntity;
import com.reiko.cars.machining.Rank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * What moves on a lathe and a milling machine, and the work that's on them: a bare billet to start with, and the part it's going to be
 * once it's been cut. The moving pieces are models of their own ({@code tools/models/machining.py}), made in the place they stand.
 */
public final class MachineRenderer implements BlockEntityRenderer<MachineBlockEntity> {
    private static final ModelResourceLocation CHUCK = piece("lathe_chuck");
    private static final ModelResourceLocation CARRIAGE = piece("lathe_carriage");
    private static final ModelResourceLocation TOOL = piece("lathe_tool");
    private static final ModelResourceLocation TABLE = piece("milling_table");
    private static final ModelResourceLocation SPINDLE = piece("milling_spindle");
    private static final RenderType BILLET = RenderType.entitySolid(ResourceLocation.withDefaultNamespace("textures/block/iron_block.png"));

    // By the models, in sixteenths: the lathe's spindle's height, its chuck's face and its center's tip; how far the tool's tip is
    // from the spindle at rest; the most there's room for round it; the vise's floor, and how far over that the cutter's kept.
    private static final float AXIS = 13.5F;
    private static final float FACE = -6.3F;
    private static final float TIP = -15.2F;
    private static final float TOOL_OUT = 3.6F;
    private static final float ROUND = 7.0F;
    private static final float FLOOR = 14.9F;
    private static final float CUTTER = 18.4F;
    private static final float MILL_Z = -1.5F;

    public MachineRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation piece(String name) {
        return ModelResourceLocation.standalone(ReikoCars.id("block/" + name));
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (ModelResourceLocation piece : new ModelResourceLocation[] {CHUCK, CARRIAGE, TOOL, TABLE, SPINDLE}) {
            event.register(piece);
        }
    }

    @Override
    public void render(MachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(machine.getBlockState().getBlock() instanceof MachineBlock)) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - machine.getBlockState().getValue(MachineBlock.FACING).toYRot()));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        // From here on it's in the models' own measure, their front to the north.
        if (machine.machine() == Machine.LATHE) {
            lathe(machine, partialTick, pose, buffers, light);
        } else {
            mill(machine, partialTick, pose, buffers, light);
        }
        pose.popPose();
    }

    /** Draws one of the pieces where it's made to be, about where {@code pose} has the block's middle. */
    private static void draw(ModelResourceLocation piece, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getModelManager().getModel(piece);
        pose.pushPose();
        pose.translate(-8.0F, 0.0F, -8.0F);
        pose.scale(16.0F, 16.0F, 16.0F);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, model, 1.0F, 1.0F, 1.0F,
                light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    private static void lathe(MachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Blank blank = machine.blank();
        float spin = machine.spin(partialTick);
        float round = 0.0F;
        float along = 0.0F;
        pose.pushPose();
        pose.translate(0.0F, AXIS, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(spin));
        if (blank != null) {
            pose.pushPose();
            pose.translate(FACE + 0.6F, 0.0F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            if (blank.isUncut() && !blank.isCast()) {
                round = 2.2F + 0.006F * machine.left();
                along = 7.4F;
                billet(pose, buffers, light, round, along);
            } else {
                along = PartPreview.drawAt(blank.part(), pose, buffers, light, OverlayTexture.NO_OVERLAY, FACE + 0.6F - TIP, ROUND, 0.0F, true);
                round = Math.min(ROUND / 2.0F, 2.6F);
            }
            pose.popPose();
        }
        pose.translate(0.0F, -AXIS, 0.0F);
        draw(CHUCK, pose, buffers, light);
        pose.popPose();
        // The tool goes in to the work, and up and down it as it cuts.
        boolean cutting = machine.doing() != MachineBlockEntity.Doing.NOTHING;
        float ticks = machine.ticks(partialTick);
        float slide = cutting && along > 0.0F ? Mth.clamp(11.0F - along / 2.0F - 6.9F, -1.0F, 3.0F) * Mth.sin(ticks * 0.035F) : 0.0F;
        pose.pushPose();
        pose.translate(slide, 0.0F, 0.0F);
        draw(CARRIAGE, pose, buffers, light);
        pose.translate(0.0F, 0.0F, blank == null ? -1.0F : cutting ? Math.max(0.0F, TOOL_OUT - round) : -0.6F);
        draw(TOOL, pose, buffers, light);
        pose.popPose();
    }

    private static void mill(MachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Blank blank = machine.blank();
        MachineBlockEntity.Doing doing = machine.doing();
        float ticks = machine.ticks(partialTick);
        float slide = 0.0F;
        float across = 0.0F;
        if (doing == MachineBlockEntity.Doing.CUTTING) {
            slide = 1.6F * Mth.sin(ticks * 0.06F);
        } else if (doing == MachineBlockEntity.Doing.TRACING) {
            float along = Mth.clamp(ticks / 20.0F / Cutting.travel(Rank.MACHINIST.pace), 0.0F, 1.0F);
            slide = Mth.lerp(along, 2.4F, -2.4F);
            across = 0.5F * Mth.sin(along * 14.0F);
        }
        float top = FLOOR + 1.3F;
        pose.pushPose();
        pose.translate(slide, 0.0F, across);
        draw(TABLE, pose, buffers, light);
        if (blank != null) {
            pose.translate(0.0F, FLOOR, MILL_Z);
            if (blank.isUncut() && !blank.isCast()) {
                block(pose, buffers, light, 3.4F, 2.6F + 0.004F * machine.left(), 1.4F);
                top = FLOOR + 2.6F;
            } else {
                PartPreview.drawAt(blank.part(), pose, buffers, light, OverlayTexture.NO_OVERLAY, 9.0F, 5.4F, 3.0F, false);
                top = FLOOR + 2.7F;
            }
        }
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0F, doing == MachineBlockEntity.Doing.NOTHING ? 0.4F : top - CUTTER, MILL_Z);
        pose.mulPose(Axis.YP.rotationDegrees(-machine.spin(partialTick)));
        pose.translate(0.0F, 0.0F, -MILL_Z);
        draw(SPINDLE, pose, buffers, light);
        pose.popPose();
    }

    // ---- what's not been cut yet ----

    private static void corner(VertexConsumer to, PoseStack.Pose pose, float x, float y, float z, float u, float v, float nx, float ny, float nz, int light) {
        to.addVertex(pose, x, y, z).setColor(0xFFC8CDD3).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /** A length of round bar, from where {@code pose} is along x. */
    private static void billet(PoseStack pose, MultiBufferSource buffers, int light, float radius, float length) {
        VertexConsumer to = buffers.getBuffer(BILLET);
        PoseStack.Pose at = pose.last();
        int sides = 14;
        for (int i = 0; i < sides; i++) {
            float a = Mth.TWO_PI * i / sides;
            float b = Mth.TWO_PI * (i + 1) / sides;
            float m = (a + b) / 2.0F;
            float ya = Mth.cos(a) * radius;
            float za = Mth.sin(a) * radius;
            float yb = Mth.cos(b) * radius;
            float zb = Mth.sin(b) * radius;
            float u0 = i % 4 / 4.0F;
            float u1 = u0 + 0.25F;
            corner(to, at, 0.0F, ya, za, u0, 0.0F, 0.0F, Mth.cos(m), Mth.sin(m), light);
            corner(to, at, 0.0F, yb, zb, u1, 0.0F, 0.0F, Mth.cos(m), Mth.sin(m), light);
            corner(to, at, length, yb, zb, u1, 0.9F, 0.0F, Mth.cos(m), Mth.sin(m), light);
            corner(to, at, length, ya, za, u0, 0.9F, 0.0F, Mth.cos(m), Mth.sin(m), light);
            // A slice of its end.
            corner(to, at, length, 0.0F, 0.0F, 0.5F, 0.5F, 1.0F, 0.0F, 0.0F, light);
            corner(to, at, length, ya, za, 0.4F, 0.6F, 1.0F, 0.0F, 0.0F, light);
            corner(to, at, length, yb, zb, 0.6F, 0.6F, 1.0F, 0.0F, 0.0F, light);
            corner(to, at, length, 0.0F, 0.0F, 0.5F, 0.5F, 1.0F, 0.0F, 0.0F, light);
        }
    }

    /** A block of metal standing on where {@code pose} is: this much either side along x and z. */
    private static void block(PoseStack pose, MultiBufferSource buffers, int light, float x, float high, float z) {
        VertexConsumer to = buffers.getBuffer(BILLET);
        PoseStack.Pose at = pose.last();
        float u = Math.min(1.0F, x / 8.0F);
        float v = Math.min(1.0F, high / 8.0F);
        corner(to, at, -x, high, -z, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, light);
        corner(to, at, -x, high, z, 0.0F, 0.3F, 0.0F, 1.0F, 0.0F, light);
        corner(to, at, x, high, z, u, 0.3F, 0.0F, 1.0F, 0.0F, light);
        corner(to, at, x, high, -z, u, 0.0F, 0.0F, 1.0F, 0.0F, light);
        for (int side = -1; side <= 1; side += 2) {
            corner(to, at, -x * side, 0.0F, z * side, 0.0F, v, 0.0F, 0.0F, side, light);
            corner(to, at, x * side, 0.0F, z * side, u, v, 0.0F, 0.0F, side, light);
            corner(to, at, x * side, high, z * side, u, 0.0F, 0.0F, 0.0F, side, light);
            corner(to, at, -x * side, high, z * side, 0.0F, 0.0F, 0.0F, 0.0F, side, light);
            corner(to, at, x * side, 0.0F, z * side, 0.0F, v, side, 0.0F, 0.0F, light);
            corner(to, at, x * side, 0.0F, -z * side, 0.3F, v, side, 0.0F, 0.0F, light);
            corner(to, at, x * side, high, -z * side, 0.3F, 0.0F, side, 0.0F, 0.0F, light);
            corner(to, at, x * side, high, z * side, 0.0F, 0.0F, side, 0.0F, 0.0F, light);
        }
    }

    /** A lathe's in the block beside this one too, and a milling machine's in the one over it. */
    @Override
    public AABB getRenderBoundingBox(MachineBlockEntity machine) {
        return new AABB(machine.getBlockPos()).inflate(1.0);
    }
}
