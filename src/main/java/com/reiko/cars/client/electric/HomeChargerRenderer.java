package com.reiko.cars.client.electric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.electric.HomeCharger;
import com.reiko.cars.electric.HomeChargerBlock;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What a home charger says on its front, and its cable, to the hand that has the plug or to the car that's on the end of it. */
public final class HomeChargerRenderer implements BlockEntityRenderer<HomeChargerBlockEntity> {
    private static final float[] RUBBER = {0.13F, 0.14F, 0.16F};
    private static final float[] PLUG = {0.05F, 0.05F, 0.06F};
    private final Font font;

    public HomeChargerRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(HomeChargerBlockEntity charger, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(charger.getBlockState().getBlock() instanceof HomeChargerBlock) || charger.getLevel() == null) {
            return;
        }
        if (charger.hasCar()) {
            write(charger, pose, buffers);
        }
        Vec3 origin = Vec3.atLowerCornerOf(charger.getBlockPos());
        Vec3 from = charger.socket();
        Vec3 to = null;
        Vec3 into = Vec3.ZERO;
        if (charger.carrier() != null) {
            Player holder = charger.getLevel().getPlayerByUUID(charger.carrier());
            if (holder != null) {
                to = FireHoseLines.hand(holder, holder.getMainArm(), partialTick);
                into = Vec3.directionFromRotation(0.0F, holder.yBodyRot).scale(0.22);
            }
        } else if (charger.hasCar()) {
            for (CarEntity car : charger.getLevel().getEntitiesOfClass(CarEntity.class, new AABB(charger.getBlockPos()).inflate(HomeCharger.reach() + 4.0),
                    car -> charger.getBlockPos().equals(car.pluggedIn()))) {
                to = car.plugPoint().subtract(car.position()).add(car.getPosition(partialTick));
                Vec3 side = to.subtract(car.getPosition(partialTick)).multiply(1.0, 0.0, 1.0);
                Vec3 out = car.forward().cross(new Vec3(0.0, 1.0, 0.0));
                into = out.scale(side.dot(out) > 0.0 ? 0.2 : -0.2); // straight out of its side
            }
        }
        if (to == null) {
            return;
        }
        boolean held = charger.carrier() != null;
        Vec3 grip = held ? to : to.add(into).add(0.0, -0.03, 0.0);
        Vec3 nose = held ? to.add(into) : to;
        int near = FireHoseLines.light(charger.getLevel(), from);
        int far = FireHoseLines.light(charger.getLevel(), grip);
        double reach = from.distanceTo(grip);
        float thick = charger.isFast() ? 0.034F : 0.022F;
        // It lies on the ground, if there's enough of it to.
        float sag = (float) Math.min(Math.min(from.y, grip.y) - charger.getLevel().getMinBuildHeight(), 0.12 + 0.55 * Math.max(0.0, 1.0 - reach / (HomeCharger.reach() + 1.0)));
        FireHoseLines.hose(pose, buffers, origin, from, grip, near, far, RUBBER, sag, thick);
        FireHoseLines.hose(pose, buffers, origin, grip, nose, far, far, PLUG, 0.0F, charger.isFast() ? 0.085F : 0.06F);
    }

    /** How full the car is, on the fast one's screen, or under the plain one's green line. */
    private void write(HomeChargerBlockEntity charger, PoseStack pose, MultiBufferSource buffers) {
        Direction facing = charger.getBlockState().getValue(HomeChargerBlock.FACING);
        boolean fast = charger.isFast();
        String text = charger.percent() + "%";
        int color = switch (charger.status()) {
            case CHARGING, DONE -> fast ? 0xFFBFE9FF : 0xFF1E8E52;
            case WAITING, IDLE -> fast ? 0xFFFFE082 : 0xFF6A6F77;
            default -> 0xFFE53935;
        };
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        // The box is a bit to one side of the middle, the holster being on the other. (From in front, the model's left is on the right.)
        pose.translate((fast ? 1.7F : 0.8F) / 16.0F, (fast ? -0.0F : -2.4F) / 16.0F, -(fast ? 3.25F : 5.05F) / 16.0F + 0.5F);
        float scale = fast ? 0.0125F : 0.0105F;
        pose.scale(scale, -scale, scale);
        font.drawInBatch(text, -font.width(text) / 2.0F, -font.lineHeight / 2.0F, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HomeChargerBlockEntity charger) {
        return new AABB(charger.getBlockPos()).inflate(HomeCharger.reach() + 2.0);
    }
}
