package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

/**
 * What a destination sign says, over the words that are on it when it's new: amber letters on black, lit while the engine runs. Where
 * the sign is comes from the faces of the part that light up.
 */
final class SignText {
    private static final int AMBER = 0xFFFFBE3C;
    private static final int DARK = 0xFF6B5630;
    private static final int BLACK = 0xFF16140F;
    /** How much of the sign's height the letters take up, and how much of its width at the most. */
    private static final float TALL = 0.72F;
    private static final float WIDE = 0.94F;

    /** The sign's edges, in the layout's pixels: left and right, bottom and top, and how far forward it is. */
    private float x0 = Float.MAX_VALUE;
    private float x1 = -Float.MAX_VALUE;
    private float y0 = Float.MAX_VALUE;
    private float y1 = -Float.MAX_VALUE;
    private float z = Float.MAX_VALUE;

    /** One of its corners. */
    void add(float[] at) {
        x0 = Math.min(x0, at[0]);
        x1 = Math.max(x1, at[0]);
        y0 = Math.min(y0, at[1]);
        y1 = Math.max(y1, at[1]);
        z = Math.min(z, at[2]);
    }

    void draw(String text, boolean lit, PoseStack pose, MultiBufferSource buffers, int light) {
        Font font = Minecraft.getInstance().font;
        String says = text.toUpperCase(Locale.ROOT);
        float wide = (x1 - x0) / 16.0F;
        float tall = (y1 - y0) / 16.0F;
        float letters = tall * TALL / 7.0F; // (capitals are seven pixels high)
        float room = wide * WIDE / letters;
        if (font.width(says) > room * 1.6F) {
            says = font.plainSubstrByWidth(says, (int) (room * 1.6F));
        }
        // Longer ones are narrower.
        float narrow = Math.min(1.0F, room / Math.max(1, font.width(says)));
        pose.pushPose();
        pose.translate(-(x0 + x1) / 32.0F, 1.5F - (y0 + y1) / 32.0F, z / 16.0F - 0.004F); // (the model's x and y go the other way)
        int shine = lit ? LightTexture.FULL_BRIGHT : light;
        Matrix4f at = pose.last().pose();
        VertexConsumer board = buffers.getBuffer(RenderType.textBackground());
        for (float[] corner : new float[][] {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}}) {
            board.addVertex(at, corner[0] * wide / 2.0F, corner[1] * tall / 2.0F, 0.0F).setColor(BLACK).setLight(light);
        }
        pose.translate(0.0F, 0.0F, -0.004F);
        pose.scale(letters * narrow, letters, letters);
        font.drawInBatch(says, -(font.width(says) - 1) / 2.0F, -3.5F, lit ? AMBER : DARK, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, shine);
        pose.popPose();
    }
}
