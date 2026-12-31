package com.reiko.cars.client.key;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.key.KeyDesign;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jetbrains.annotations.Nullable;

/** Draws keys on screens, in the round. */
public final class KeyView {
    /** How far in front of a screen one's drawn, and what's written over it. */
    public static final float FAR = 160.0F;
    public static final float OVER = 360.0F;

    private KeyView() {
    }

    /** What one's drawn with: a blade cut like that, that badge on it, and the color of its car. */
    public record Dress(String blade, @Nullable Badge badge, int paint) {
    }

    /** With the middle of its board at (cx, cy), {@code point} of the screen's pixels to a point of that, turned to the left and tipped forward by so many degrees. */
    public static void draw(GuiGraphics graphics, KeyDesign design, Dress dress, float cx, float cy, float point, float yaw, float pitch, float roll, KeyModel.Hang hang, KeyModel.Press press) {
        PoseStack pose = graphics.pose();
        graphics.flush();
        pose.pushPose();
        pose.translate(cx, cy, FAR);
        pose.scale(point, -point, point);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        Lighting.setupForEntityInInventory();
        KeyModel.draw(design, dress.blade, dress.badge, dress.paint, hang, press, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** All of it, what hangs on it too, in the middle of a box that's {@code tall} high: how far from the middle of that the board's is, and how many pixels there are to a point. */
    public static float[] fitted(KeyDesign design, float tall) {
        float top = KeyModel.top(design) + 4.0F;
        float bottom = KeyModel.bottom(design) - (design.charm == com.reiko.cars.key.Keychain.NONE || design.join == KeyDesign.Join.RING ? 6.0F : 32.0F);
        float point = Math.min(tall / (top - bottom), 1.7F);
        return new float[] {(top + bottom) / 2.0F * point, point};
    }
}
