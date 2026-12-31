package com.reiko.cars.client.key;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.interior.Cabin;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyWork;
import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;

/**
 * The key in a custom car's ignition while somebody drives it: to the right of the steering column, with whatever hangs on it swinging about. Only one that somebody's
 * cut themselves, and only if it has a blade to turn: with a hidden one, the car just hears it's there.
 */
public final class Ignition {
    private static final double NEAR = 12.0;
    /** How big it is, in the car's pixels to a point of its drawing. */
    private static final float SIZE = 0.036F;
    /** How far under the column it is, where the spokes of the wheel aren't in the way of it, and how far down it points. */
    private static final float DROP = 1.45F;
    private static final float DOWN = 24.0F;
    /** How far out from the middle of the column its lock comes. */
    private static final float LOCK = 1.35F;

    private Ignition() {
    }

    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        ItemStack key = car.keyInIgnition();
        KeyWork work = distance > NEAR || key.isEmpty() ? null : KeyWork.of(key);
        List<FrameKind.Place> places = car.frame().places("shifter_column");
        if (work == null || work.design().join == KeyDesign.Join.HIDDEN || places.isEmpty() || !car.build().has(PartSlot.STEERING_WHEEL)) {
            return;
        }
        KeyDesign design = work.design();
        CarKey its = key.get(ModDataComponents.CAR_KEY.get());
        FrameKind.Place column = places.getFirst();
        Cabin cabin = Cabin.of(car, partialTick);
        float side = cabin == null ? 0.0F : cabin.side(partialTick);
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        pose.translate(column.x(), column.y() - DROP, column.z() + 0.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(-DOWN));
        lock(pose, buffers, light);
        pose.translate(LOCK, 0.0F, 0.0F);
        pose.scale(SIZE, SIZE, SIZE);
        KeyModel.Hang hang;
        if (design.join == KeyDesign.Join.RING) {
            // Only the key's in it: the fob and what else is on the ring swing.
            pose.translate(KeyModel.shoulder(design) - KeyModel.ring(design), 0.0F, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(DOWN + side));
            pose.translate(0.0F, -KeyModel.ring(design), 0.0F);
            hang = new KeyModel.Hang(24.0F, 12.0F, 90.0F - side - DOWN);
        } else {
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            pose.translate(0.0F, -KeyModel.shoulder(design), 0.0F);
            hang = new KeyModel.Hang(DOWN + side - 90.0F, DOWN + side - 90.0F, 0.0F);
        }
        KeyModel.draw(design, work.blade(), work.badge().orElse(null), its == null ? KeyModel.usual() : its.color(), hang, KeyModel.Press.NONE, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** What it goes into: a barrel on the side of a block under the column, with a bright rim. */
    private static void lock(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        new KeyPen(pose, buffers, KeyPen.SOLID, light, OverlayTexture.NO_OVERLAY).box(-0.75F, -0.62F, -0.6F, 0.45F, 1.5F, 0.55F, 0xFF1F2226);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        KeyPen pen = new KeyPen(pose, buffers, KeyPen.SOLID, light, OverlayTexture.NO_OVERLAY);
        pen.disc(0.0F, 0.0F, 0.52F, 0.3F, LOCK - 0.12F, 14, 0xFF2A2D33, 0xFF24272C);
        pen.disc(0.0F, 0.0F, 0.42F, LOCK - 0.12F, LOCK, 14, 0xFFC4C9D1, 0xFFA2A8B2);
        pose.popPose();
    }
}
