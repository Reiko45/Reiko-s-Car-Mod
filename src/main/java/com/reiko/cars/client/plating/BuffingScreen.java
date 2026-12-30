package com.reiko.cars.client.plating;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.plating.Buffing;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.PlatingMenu;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** The Buffing Wheel's screen: a part held up to the wheel, and how shiny it is from one end to the other. */
public final class BuffingScreen extends PlatingScreen {
    private static final int CELL = 13;
    private static final int RADIUS = 38;

    /** Where the wheel's to be on the part, 0 to 1. */
    private float at = 0.5F;
    private float atBefore = 0.5F;
    private float press;
    private float pressBefore;
    private float spin;

    BuffingScreen(PlatingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected Plating wanted() {
        return Plating.POLISHED;
    }

    private Buffing buffing() {
        return (Buffing) forming;
    }

    @Override
    protected void started() {
        press = pressBefore = 0.0F;
        minecraft.getSoundManager().play(new WheelSound(ModSounds.PLATING_BUFF.get(), place(), () -> !isGoing() ? -1.0 : holding ? 0.9 : 0.22,
                () -> holding ? 0.94 : 1.08, () -> { }));
    }

    /** Where the strip of places starts. */
    private int stripX() {
        return leftPos + (WIDTH - CELL * Buffing.PLACES) / 2;
    }

    @Override
    protected int input() {
        double mouse = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        atBefore = at;
        at = Mth.clamp((float) (mouse - stripX()) / (CELL * Buffing.PLACES), 0.0F, 1.0F);
        pressBefore = press;
        press = Mth.approach(press, holding ? 1.0F : 0.0F, 0.35F);
        spin += holding ? 0.8F : 1.1F;
        return buffing().isShiny() ? Buffing.FINISHED : holding ? Math.round(at * Buffing.END) : Buffing.LIFTED;
    }

    @Override
    protected void drawPicking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos + LEFT;
        int y = topPos + TOP;
        for (int i = 1; i <= 3; i++) {
            y = write(graphics, Component.translatable("gui.reikocars.plating.buffing." + i), x, y, LEFT_WIDTH, i == 1 ? LABEL_COLOR : DIM) + 4;
        }
        Plating now = menu.carried(slot).get(ModDataComponents.PLATING.get());
        int rx = leftPos + ROWS_X;
        int ry = write(graphics, Component.translatable("gui.reikocars.plating.buffing.now"), rx, topPos + TOP, WIDTH - LEFT - ROWS_X, LABEL_COLOR) + 2;
        int much = now == null ? 0 : now.polish();
        graphics.fill(rx, ry, rx + 112, ry + 9, 0xFF373737);
        graphics.fill(rx + 1, ry + 1, rx + 1 + Math.round(1.1F * much), ry + 8, 0xFFDDE3EA);
        ry = write(graphics, now == null ? Component.translatable("gui.reikocars.plating.buffing.never") : Component.translatable("gui.reikocars.plating.buffing.much", much), rx, ry + 13, 112, DIM) + 6;
        write(graphics, Component.translatable("gui.reikocars.plating.buffing.next"), rx, ry, 112, DIM);
    }

    @Override
    protected void drawWorking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        Buffing buffing = buffing();
        float cx = (x0 + x1) / 2.0F;
        float at = Mth.lerp(partialTick, atBefore, this.at);
        float press = Mth.lerp(partialTick, pressBefore, this.press);
        // The part, under the wheel, moved along so that the place that's being buffed is right there.
        float wide = 210.0F;
        Plating plating = phase == Phase.DONE ? finished() : PlatingMenu.after(menu.shop, working, wanted, 30 + Math.round(buffing.done() * 67.0F));
        PartPreview.draw(graphics, fitted(working, plating), cx + (0.5F - at) * 96.0F, y0 + 114.0F - 7.0F * press, wide, 62.0F, -78.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 240.0F);
        drawWheel(graphics, Math.round(cx), y0 + 42, spin + partialTick * 1.1F, buffing.isFine());
        graphics.pose().popPose();

        int sx = stripX();
        int sy = y1 - 27;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 280.0F);
        graphics.fill(sx - 2, sy - 2, sx + CELL * Buffing.PLACES + 2, sy + 14, 0xFF0B0C0E);
        for (int i = 0; i < Buffing.PLACES; i++) {
            int color = mix(buffing.shine(i), 0x3F3A33, 0xE6EDF5);
            color = mix(buffing.burnt(i) * 0.9F, color, 0x2A1410);
            float heat = Mth.clamp((buffing.heat(i) - 0.45F) / 0.6F, 0.0F, 1.0F);
            graphics.fill(sx + i * CELL, sy, sx + (i + 1) * CELL - 1, sy + 12, color);
            if (heat > 0.0F) {
                graphics.fill(sx + i * CELL, sy + 12 - Math.round(12 * heat), sx + (i + 1) * CELL - 1, sy + 12, (int) (190 * heat) << 24 | (heat > 0.85F ? 0xFF3A1E : 0xFF9A2E));
            }
            if (!buffing.isFine() && buffing.shine(i) >= Buffing.CUT * 0.96F || buffing.shine(i) >= 0.985F) {
                graphics.fill(sx + i * CELL + 4, sy + 14, sx + i * CELL + 8, sy + 16, GREEN);
            }
        }
        int mark = sx + Math.round(at * CELL * Buffing.PLACES);
        for (int i = 0; i < 5; i++) {
            graphics.fill(mark - i, sy - 4 - i, mark + i + 1, sy - 3 - i, holding ? AMBER : 0xFFFFFFFF);
        }
        graphics.pose().popPose();

        boolean hot = buffing.isPressed() && buffing.heat() > 0.8F;
        say(graphics, Component.translatable("gui.reikocars.plating.buffing." + (phase != Phase.WORKING ? "done" : hot ? "hot" : buffing.isFine() ? "fine" : "cut")), Math.round(cx), y1 - 11, hot ? RED : PALE);
    }

    /** A wheel sewn together out of cotton, spinning. */
    private void drawWheel(GuiGraphics graphics, int cx, int cy, float turn, boolean fine) {
        int compound = fine ? 0xD98A8A : 0x8A5A34;
        for (int dy = -RADIUS; dy <= RADIUS; dy++) {
            int half = (int) Math.sqrt(RADIUS * RADIUS - dy * dy);
            graphics.fill(cx - half, cy + dy, cx + half, cy + dy + 1, mix(0.25F + 0.35F * (dy + RADIUS) / (2.0F * RADIUS), 0xF1E9D8, 0x8F8370));
            int inside = (int) Math.sqrt(Math.max(0, (RADIUS - 4) * (RADIUS - 4) - dy * dy));
            graphics.fill(cx - half, cy + dy, cx - inside, cy + dy + 1, 0xFF000000 | compound);
            graphics.fill(cx + inside, cy + dy, cx + half, cy + dy + 1, 0xFF000000 | compound);
        }
        for (int ring = 0; ring < 3; ring++) {
            float radius = 12.0F + ring * 8.0F;
            int stitches = 10 + ring * 6;
            for (int i = 0; i < stitches; i++) {
                float angle = turn + i * Mth.TWO_PI / stitches;
                int x = cx + Math.round(Mth.cos(angle) * radius);
                int y = cy + Math.round(Mth.sin(angle) * radius);
                graphics.fill(x, y, x + 2, y + 1, 0xC05E5546);
            }
        }
        graphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFF3C4048);
        graphics.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xFFAEB5BF);
        graphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF5B616B);
        if (holding && phase == Phase.WORKING) { // lint, flying off
            for (int i = 0; i < 7; i++) {
                float gone = (spin * 0.17F + i * 0.143F) % 1.0F;
                int x = cx + Math.round((6 + gone * 62) * (i % 2 == 0 ? 1 : 0.8F)) + i * 2;
                int y = cy + RADIUS - 2 - Math.round(gone * 14 * Mth.sin(i * 1.7F)) + Math.round(gone * gone * 16);
                graphics.fill(x, y, x + 2, y + 1, (int) (220 * (1.0F - gone)) << 24 | (i % 3 == 0 ? compound : 0xF1E9D8));
            }
        }
    }
}
