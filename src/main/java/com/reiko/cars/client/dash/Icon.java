package com.reiko.cars.client.dash;

import com.mojang.blaze3d.systems.RenderSystem;
import com.reiko.cars.ReikoCars;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** The little pictures on a dash screen's buttons and a key's, white ones that take any color. They're all on one sheet, in this order (tools/dash/assets.py). */
public enum Icon {
    LOCK, UNLOCK, POWER, BELL, FIND, MAP, PHONE, MUSIC,
    CAMERA, SHIELD, PLAY, PAUSE, NEXT, PREVIOUS, SHUFFLE, PLUS,
    MINUS, COMPASS, PIN, STAR, HANG_UP, TRASH, BACK, CAR,
    ARROW, RECORD, TALK, ADD_CALL, SOUND, DISC, FLAG, WHEEL,
    PARK, CALL_CAR, LANE, DOOR, TRUNK, TOP, LIGHTS;

    public static final ResourceLocation SHEET = ReikoCars.id("textures/gui/dash_icons.png");
    public static final int ACROSS = 8;
    private static final int DOWN = 5;
    public static final int SIZE = 64;

    /** {@code size} across, its top left corner there. */
    public void draw(GuiGraphics graphics, float x, float y, float size, int color) {
        float alpha = (color >>> 24) / 255.0F;
        graphics.flush(); // (what's under it goes first)
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, alpha == 0.0F ? 1.0F : alpha);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(size / SIZE, size / SIZE, 1.0F);
        graphics.blit(SHEET, 0, 0, ordinal() % ACROSS * SIZE, (float) (ordinal() / ACROSS * SIZE), SIZE, SIZE, ACROSS * SIZE, DOWN * SIZE);
        graphics.pose().popPose();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** With its middle there. */
    public void drawAt(GuiGraphics graphics, float x, float y, float size, int color) {
        draw(graphics, x - size / 2.0F, y - size / 2.0F, size, color);
    }
}
