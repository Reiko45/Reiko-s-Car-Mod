package com.reiko.cars.client.lift;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.lift.CarLiftBlock;
import com.reiko.cars.lift.CarLiftBlockEntity;
import com.reiko.cars.lift.LiftPoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * What moves on a car lift: a carriage on each post, with two arms on it. They fold back along the car till they're wanted; then they
 * swing in under it and slide out to where it's strong enough to lift by ({@link LiftPoints}), and their pads screw up to meet it.
 * The pieces are models of their own ({@code tools/models/garage.py}).
 */
public final class CarLiftRenderer implements BlockEntityRenderer<CarLiftBlockEntity> {
    private static final ModelResourceLocation CARRIAGE = piece("car_lift_carriage");
    private static final ModelResourceLocation ARM = piece("car_lift_arm");
    private static final ModelResourceLocation SLIDER = piece("car_lift_slider");
    private static final ModelResourceLocation PAD = piece("car_lift_pad");

    // By the models, in sixteenths: where the arms' pins are on a post, how far out along the slider its cup is, how far the slider
    // comes out of the arm, how high the top of the pad is when it's right down, and how far it screws up.
    private static final float PIN_X = 5.0F;
    private static final float PIN_Z = 3.2F;
    private static final float CUP = 12.2F;
    private static final float OUT = 12.0F;
    private static final float PAD_TOP = 3.0F;
    private static final float SCREW = 4.5F;
    /** How much of the time the arms take is for swinging in; the rest's for the pads. */
    private static final float SWINGING = 0.65F;

    public CarLiftRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation piece(String name) {
        return ModelResourceLocation.standalone(ReikoCars.id("block/" + name));
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (ModelResourceLocation piece : new ModelResourceLocation[] {CARRIAGE, ARM, SLIDER, PAD}) {
            event.register(piece);
        }
    }

    @Override
    public void render(CarLiftBlockEntity lift, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(lift.getBlockState().getBlock() instanceof CarLiftBlock) || lift.getLevel() == null) {
            return;
        }
        CarEntity car = lift.car();
        float arms = car == null ? 0.0F : lift.arms(partialTick);
        LiftPoints points = car == null ? null : LiftPoints.of(car);
        float up = car == null ? 0.0F : (float) Math.max(0.0, car.getPosition(partialTick).y - lift.getBlockPos().getY()) * 16.0F;
        // Which way round the car is on it: whether its front's to the right, looking from the main post to the other.
        float yaw = lift.across().toYRot();
        boolean right = car != null && Mth.wrapDegrees(car.getYRot() - yaw) > 0.0F;
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        // From here on it's in the models' own measure, the other post to the north.
        post(pose, buffers, light, arms, points, up, right);
        BlockPos other = lift.getBlockPos().relative(lift.across(), CarLiftBlock.SPAN);
        pose.translate(0.0F, 0.0F, -16.0F * CarLiftBlock.SPAN);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        post(pose, buffers, LevelRenderer.getLightColor(lift.getLevel(), other), arms, points, up, !right);
        pose.popPose();
    }

    private static void post(PoseStack pose, MultiBufferSource buffers, int light, float arms, LiftPoints points, float up, boolean right) {
        float swing = smooth(arms / SWINGING);
        float reach = smooth((arms - SWINGING) / (1.0F - SWINGING));
        float screw = points == null ? 0.0F : Mth.clamp(points.y() - PAD_TOP, 0.0F, SCREW);
        float height = points == null ? 0.0F : (points.y() - PAD_TOP - screw) * reach + up;
        pose.pushPose();
        pose.translate(0.0F, height, 0.0F);
        draw(CARRIAGE, pose, buffers, light);
        for (int side = -1; side <= 1; side += 2) {
            float turn = side > 0 ? 0.0F : 180.0F;
            float length = CUP;
            if (points != null) {
                float along = side * (side > 0 == right ? points.front() : points.rear()) - side * PIN_X;
                float across = CarLiftBlock.SPAN * 8.0F - points.x() - PIN_Z;
                float there = (float) Math.toDegrees(Mth.atan2(across, along));
                turn = Mth.lerp(swing, turn, there);
                length = Mth.lerp(swing, CUP, Mth.clamp(Mth.sqrt(along * along + across * across), CUP, CUP + OUT));
            }
            pose.pushPose();
            pose.translate(side * PIN_X, 0.0F, -PIN_Z);
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            draw(ARM, pose, buffers, light);
            pose.translate(length - CUP, 0.0F, 0.0F);
            draw(SLIDER, pose, buffers, light);
            pose.translate(CUP, screw * reach, 0.0F);
            draw(PAD, pose, buffers, light);
            pose.popPose();
        }
        pose.popPose();
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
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

    /** Both posts, and all that's between them. */
    @Override
    public AABB getRenderBoundingBox(CarLiftBlockEntity lift) {
        return AABB.encapsulatingFullBlocks(lift.getBlockPos(), lift.getBlockPos().relative(lift.across(), CarLiftBlock.SPAN).above(3)).inflate(2.0);
    }
}
