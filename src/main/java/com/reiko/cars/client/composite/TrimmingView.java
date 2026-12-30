package com.reiko.cars.client.composite;

import com.reiko.cars.composite.Bed;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.composite.Trimming;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** A panel fresh out of its mold, with cloth sticking out all round it, and a little saw to take that off with. */
final class TrimmingView extends WorkView {
    private static final float MARGIN = 1.6F;
    private final Tracing line;
    private final Bed bed;
    private final ResourceLocation raw;
    private final int thread;
    private final List<float[]> dust = new ArrayList<>();
    private float middleX;
    private float middleY;
    private float scale = 100.0F;

    TrimmingView(CompositeScreen screen, Trimming trimming, Mold mold, @Nullable Fitted part) {
        super(screen);
        this.line = trimming.line;
        this.bed = mold.bed();
        Mold.Layup layup = mold.layup();
        this.raw = ClothTexture.raw(bed, MARGIN, layup.composite(), layup.gel().isPresent(), layup.paint());
        this.thread = WeaveArt.across(layup.composite());
    }

    @Override
    void started() {
        screen.hum(ModSounds.TRIM_CUT.get(), () -> screen.holding ? line.isUsed() ? 0.6 : 0.35 : 0.0, () -> screen.holding && line.isUsed() ? 0.95 : 1.15);
        net.minecraft.client.Minecraft.getInstance().player.playSound(ModSounds.PANEL_RELEASE.get(), 0.7F, 1.0F);
    }

    @Override
    int input() {
        return screen.holding ? Tracing.pack((float) (screen.pointerX - middleX) / scale, (float) (screen.pointerY - middleY) / scale) : Tracing.NOTHING;
    }

    @Override
    void stepped() {
        dust.removeIf(each -> --each[4] <= 0.0F);
        dust.forEach(each -> {
            each[0] += each[2];
            each[1] += each[3];
            each[3] += 0.12F;
        });
        if (screen.holding && line.isUsed()) {
            var random = net.minecraft.client.Minecraft.getInstance().level.random;
            for (int i = 0; i < 3; i++) {
                dust.add(new float[] {(float) screen.pointerX, (float) screen.pointerY, (random.nextFloat() - 0.5F) * 2.6F, -random.nextFloat() * 1.5F, 8.0F + random.nextInt(8)});
            }
        }
    }

    @Override
    double[] onScreen(double x, double y) {
        return new double[] {middleX + x * scale, middleY + y * scale};
    }

    @Override
    void close() {
        ClothTexture.release(raw);
    }

    @Override
    void draw(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        float wide = Math.min(1.0F, bed.aspect);
        float tall = Math.min(1.0F, 1.0F / bed.aspect);
        float marginX = wide * MARGIN / bed.columns;
        float marginY = tall * MARGIN / bed.rows;
        scale = Math.min((x1 - x0 - 16.0F) / (wide + marginX * 2.0F), (y1 - y0 - 34.0F) / (tall + marginY * 2.0F));
        middleX = (x0 + x1) / 2.0F;
        middleY = (y0 + y1) / 2.0F;
        // (A bench to lie on.)
        for (int y = y0; y < y1; y += 14) {
            graphics.fill(x0, y, x1, y + 13, (y / 14 & 1) == 0 ? 0xFF6B5539 : 0xFF735C3E);
            graphics.fill(x0, y + 13, x1, y + 14, 0xFF4A3A26);
        }
        RollingView.picture(graphics, raw, middleX - (wide / 2.0F + marginX) * scale + 2.0F, middleY - (tall / 2.0F + marginY) * scale + 3.0F, (wide + marginX * 2.0F) * scale, (tall + marginY * 2.0F) * scale);
        var consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        int takes = line.takes();
        int done = line.done();
        int dots = 220;
        for (int i = 0; i < dots; i++) {
            float share = (float) i / dots;
            int step = Math.min(takes - 1, (int) (share * takes));
            boolean cut = step < done;
            if (!cut && i % 4 > 1) {
                continue;
            }
            float[] at = line.at(share);
            float mark = cut ? line.mark(step) : 0.0F;
            int color = !cut ? 0xC0FFFFFF : mark < 0.0F ? 0xFF6A7078 : mark > 0.75F ? CompositeScreen.GREEN : mark > 0.35F ? CompositeScreen.AMBER : CompositeScreen.RED;
            RollingView.spot(consumer, graphics.pose().last().pose(), middleX + at[0] * scale, middleY + at[1] * scale, cut ? 1.6F : 0.9F, color, color);
        }
        graphics.flush();
        for (float[] each : dust) {
            RollingView.fill(graphics, each[0], each[1], each[0] + 1.0F, each[1] + 1.0F, 0xFF000000 | WeaveArt.dimmed(thread | 0x303030, 1.2F));
        }
        graphics.flush();
        if (screen.phase == CompositeScreen.Phase.WORKING) {
            float[] target = line.target(partialTick);
            float tx = middleX + target[0] * scale;
            float ty = middleY + target[1] * scale;
            float beat = 5.0F + Mth.sin((net.minecraft.Util.getMillis() % 100_000L) / 120.0F);
            ring(graphics, tx, ty, beat, 0xFFFFE08A);
            drawSaw(graphics);
            screen.say(graphics, text(line.isUsed() ? "hint.follow" : "hint.saw"), (x0 + x1) / 2, y1 - 13, line.isUsed() ? CompositeScreen.PALE : CompositeScreen.AMBER);
        }
        bar(graphics, x0 + 8, y0 + 6, x1 - 8, y0 + 10, (float) done / takes, 0xFF5BBF6B);
    }

    private static void ring(GuiGraphics graphics, float x, float y, float size, int color) {
        for (int i = 0; i < 24; i++) {
            float angle = i * Mth.TWO_PI / 24.0F;
            float px = x + Mth.cos(angle) * size;
            float py = y + Mth.sin(angle) * size;
            RollingView.fill(graphics, px - 0.6F, py - 0.6F, px + 0.6F, py + 0.6F, color);
        }
        graphics.flush();
    }

    private void drawSaw(GuiGraphics graphics) {
        graphics.pose().pushPose();
        graphics.pose().translate((float) screen.pointerX, (float) screen.pointerY, 220.0F);
        RollingView.fill(graphics, 5.0F, 5.0F, 9.0F, 9.0F, 0xFF6C737D);
        graphics.pose().pushPose();
        graphics.pose().translate(7.0F, 7.0F, 0.0F);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-45.0F));
        RollingView.fill(graphics, -4.0F, 1.0F, 4.0F, 24.0F, 0xFF17181A);
        RollingView.fill(graphics, -3.0F, 2.0F, 3.0F, 23.0F, 0xFF2F6DB5);
        RollingView.fill(graphics, -3.0F, 2.0F, -1.0F, 23.0F, 0xFF5C98DB);
        RollingView.fill(graphics, -3.0F, 9.0F, 3.0F, 12.0F, 0xFF17181A);
        graphics.pose().popPose();
        if (screen.holding) {
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(net.minecraft.Util.getMillis() % 360L * 3.0F));
        }
        var consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        RollingView.spot(consumer, graphics.pose().last().pose(), 0.0F, 0.0F, 6.5F, 0xFFE6EAEE, 0xFF8A919B);
        RollingView.fill(graphics, -6.0F, -0.4F, 6.0F, 0.4F, 0x90505860);
        RollingView.spot(consumer, graphics.pose().last().pose(), 0.0F, 0.0F, 1.8F, 0xFF3A3F46, 0xFF3A3F46);
        graphics.flush();
        graphics.pose().popPose();
    }
}
