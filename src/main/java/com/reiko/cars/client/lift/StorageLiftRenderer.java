package com.reiko.cars.client.lift;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.lift.StorageLiftBlock;
import com.reiko.cars.lift.StorageLiftBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * A storage lift's decks, each in two halves, and the ramps at their ends: tipped down to the floor while there's a car to drive on or off,
 * and up when the deck's off the ground, so nothing rolls off it. The pieces are models of their own ({@code tools/models/collection.py}).
 */
public final class StorageLiftRenderer implements BlockEntityRenderer<StorageLiftBlockEntity> {
    private static final ModelResourceLocation DECK = piece("storage_lift_deck");
    private static final ModelResourceLocation RAMP = piece("storage_lift_ramp");

    // By the models, in sixteenths: how thick a deck is, how far from the middle its ramps turn, and how long they are.
    private static final float THICK = 3.0F;
    private static final float END = 48.0F;
    private static final float LONG = 12.0F;
    /** How far back a ramp's tipped when it's up, in degrees, and how far a deck's gone up by then, in blocks. */
    private static final float UP = 80.0F;
    private static final float FOLDS = 0.9F;

    public StorageLiftRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation piece(String name) {
        return ModelResourceLocation.standalone(ReikoCars.id("block/" + name));
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(DECK);
        event.register(RAMP);
    }

    @Override
    public void render(StorageLiftBlockEntity lift, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(lift.getBlockState().getBlock() instanceof StorageLiftBlock) || lift.getLevel() == null) {
            return;
        }
        Vec3 middle = lift.middle();
        for (int deck = 0; deck < lift.decks(); deck++) {
            float top = (float) lift.top(deck, partialTick);
            float up = (float) (top - (deck + 1) * StorageLiftBlockEntity.THICK);
            int lit = LevelRenderer.getLightColor(lift.getLevel(), BlockPos.containing(middle.x, middle.y + top + 0.3, middle.z));
            pose.pushPose();
            pose.translate(middle.x - lift.getBlockPos().getX(), top, middle.z - lift.getBlockPos().getZ());
            pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            pose.mulPose(Axis.YP.rotationDegrees(-lift.along().toYRot()));
            float down = (float) Math.toDegrees(Math.asin(Math.min(1.0F, (deck + 1) * THICK / LONG)));
            float fold = Mth.clamp(up / FOLDS, 0.0F, 1.0F);
            for (int half = 0; half < 2; half++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(half * 180.0F));
                pose.translate(0.0F, -THICK, 0.0F);
                CarLiftRenderer.draw(DECK, pose, buffers, lit);
                pose.translate(0.0F, THICK, END);
                pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(fold * fold * (3.0F - 2.0F * fold), down, -UP)));
                CarLiftRenderer.draw(RAMP, pose, buffers, lit);
                pose.popPose();
            }
            pose.popPose();
        }
    }

    /** All that's between its posts, and its ramps. */
    @Override
    public AABB getRenderBoundingBox(StorageLiftBlockEntity lift) {
        BlockPos far = StorageLiftBlock.corner(lift.getBlockPos(), lift.along(), 3).above(lift.decks() * StorageLiftBlock.TIERS);
        return AABB.encapsulatingFullBlocks(lift.getBlockPos(), far).inflate(1.0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
