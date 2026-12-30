package com.reiko.cars.client.composite;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.composite.Bed;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Rolling;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Cloth in a mold, and a roller in somebody's hand: how wet it is wherever it is, what air's still under it, and the tray to dip the roller in. */
final class RollingView extends WorkView {
    private static final int DRY = 0x9CECEBE4;
    private static final int CLEAR = 0x0CECEBE4;
    private static final int GOOD = 0x18E0A848;
    private static final int FLOODED = 0xA8C8801A;
    private static final int RESIN = 0xFFD39A35;

    private final Rolling rolling;
    private final Bed bed;
    private final int layers;
    private final boolean overPart;
    private final ResourceLocation cloth;
    private final ResourceLocation mold;
    private float left;
    private float top;
    private float square = 6.0F;
    private int round;
    private double lastX;
    private double lastY;
    private float speed;

    RollingView(CompositeScreen screen, Rolling rolling, Composite plan, boolean overPart) {
        super(screen);
        this.rolling = rolling;
        this.bed = rolling.bed;
        this.layers = overPart ? 3 : plan.layers();
        this.overPart = overPart;
        this.cloth = ClothTexture.sheet(bed, plan);
        this.mold = ClothTexture.mold(bed, Rolling.ROOM, overPart ? 0x8E939B : ClothTexture.TOOLING);
    }

    @Override
    void started() {
        screen.hum(ModSounds.RESIN_ROLL.get(), () -> speed <= 0.02F ? 0.0 : 0.25 + 0.5 * speed, () -> 0.85 + 0.3 * speed);
    }

    @Override
    int input() {
        double x = (screen.pointerX - left) / square;
        double y = (screen.pointerY - top) / square;
        boolean on = screen.holding && !rolling.isTray((float) x);
        speed = Mth.lerp(0.35F, speed, on ? (float) Math.min(1.0, Math.hypot(x - lastX, y - lastY) / 2.0) : 0.0F);
        lastX = x;
        lastY = y;
        if (screen.pressing && canPress()) {
            return Rolling.NEXT;
        }
        return screen.holding ? rolling.pack((float) x, (float) y) : Rolling.LIFTED;
    }

    @Override
    void stepped() {
        if (rolling.round() != round) {
            round = rolling.round();
            net.minecraft.client.Minecraft.getInstance().player.playSound(SoundEvents.WOOL_PLACE, 0.5F, 1.1F);
        }
    }

    @Override
    Component button() {
        return text(rolling.round() + 1 < rolling.rounds ? "next_layers" : "that_will_do");
    }

    @Override
    boolean canPress() {
        return rolling.runny() < 0.97F;
    }

    @Override
    double[] onScreen(double x, double y) {
        return new double[] {left + x * square, top + y * square};
    }

    @Override
    void close() {
        ClothTexture.release(cloth);
        ClothTexture.release(mold);
    }

    @Override
    void draw(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        float room = Rolling.ROOM;
        square = Math.min((x1 - x0 - 10.0F) / (bed.columns + room * 2.0F + Rolling.TRAY + 0.6F), (y1 - y0 - 32.0F) / (bed.rows + room * 2.0F));
        float wide = (bed.columns + room * 2.0F + Rolling.TRAY + 0.6F) * square;
        left = x0 + (x1 - x0 - wide) / 2.0F + room * square;
        top = y0 + 17.0F + (y1 - y0 - 32.0F - (bed.rows + room * 2.0F) * square) / 2.0F + room * square;

        picture(graphics, cloth, left, top, bed.columns * square, bed.rows * square);
        drawWet(graphics);
        drawAir(graphics);
        picture(graphics, mold, left - room * square, top - room * square, (bed.columns + room * 2.0F) * square, (bed.rows + room * 2.0F) * square);
        int tx0 = Math.round(left + (bed.columns + room + 0.6F) * square);
        int tx1 = Math.round(left + (bed.columns + room + Rolling.TRAY + 0.6F) * square);
        int middle = Math.round(top + bed.rows * square / 2.0F);
        int half = Mth.clamp(Math.round(bed.rows * square * 0.42F), 22, 46);
        drawTray(graphics, tx0, middle - half, tx1, middle + half);

        // How long there's left before it's set, which layers these are, and how it's coming on.
        float[] now = rolling.now();
        var font = screen.font();
        int first = rolling.round() * 3 + 1;
        int last = Math.min(layers, first + 2);
        Component which = overPart ? text("coating") : last > first ? text("layers_of", first, last, layers) : text("layer_of", first, layers);
        graphics.drawString(font, which, x0 + 5, y0 + 4, CompositeScreen.PALE, false);
        float runny = rolling.runny();
        int bx = x0 + 150;
        graphics.drawString(font, text("sets"), bx - 6 - font.width(text("sets")), y0 + 4, CompositeScreen.MUTED, false);
        bar(graphics, bx, y0 + 5, x1 - 6, y0 + 10, runny, runny > 0.35F ? 0xFFD39A35 : runny > 0.15F ? CompositeScreen.AMBER : CompositeScreen.RED);
        int y = y1 - 11;
        int x = x0 + 5;
        x = fact(graphics, x, y, "dry", now[1], 0.08F, 0.25F);
        x = fact(graphics, x, y, "bubbles", now[3], 0.08F, 0.25F);
        fact(graphics, x, y, "flooded", now[2], 0.06F, 0.2F);
        if (screen.phase == CompositeScreen.Phase.WORKING) {
            if (!rolling.isUsed()) {
                screen.say(graphics, text(overPart ? "hint.mold" : "hint.roll"), (x0 + x1) / 2, y1 - 28, CompositeScreen.PALE);
            } else if (rolling.load() < 0.12F) {
                screen.say(graphics, text("hint.dip"), (x0 + x1) / 2, y1 - 28, CompositeScreen.AMBER);
            }
            drawRoller(graphics, partialTick);
        }
    }

    private int fact(GuiGraphics graphics, int x, int y, String key, float much, float fine, float bad) {
        Component what = text(key, Math.round(much * 100.0F));
        graphics.drawString(screen.font(), what, x, y, much <= fine ? CompositeScreen.GREEN : much <= bad ? CompositeScreen.AMBER : CompositeScreen.RED, false);
        return x + screen.font().width(what) + 12;
    }

    static void picture(GuiGraphics graphics, ResourceLocation id, float x, float y, float wide, float tall) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(wide / 256.0F, tall / 256.0F, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        graphics.blit(id, 0, 0, 256, 256, 0.0F, 0.0F, 256, 256, 256, 256);
        graphics.pose().popPose();
    }

    /** What cloth that wet has over it: dry and pale, or with resin standing on it. */
    private static int wet(float resin) {
        return resin < Rolling.WET ? mix(resin / Rolling.WET, DRY, CLEAR) : resin < Rolling.FLOODED ? mix((resin - Rolling.WET) / (Rolling.FLOODED - Rolling.WET), CLEAR, GOOD)
                : mix((resin - Rolling.FLOODED) / 0.6F, GOOD, FLOODED);
    }

    /** How much of something there is at a corner between four squares. */
    private float corner(int c, int r) {
        float sum = 0.0F;
        int count = 0;
        for (int k = 0; k < 4; k++) {
            int cc = c - (k & 1);
            int rr = r - (k >> 1);
            if (bed.has(cc, rr)) {
                sum += rolling.resin(cc, rr);
                count++;
            }
        }
        return count == 0 ? 0.0F : sum / count;
    }

    private void drawWet(GuiGraphics graphics) {
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        Matrix4f pose = graphics.pose().last().pose();
        for (int r = 0; r < bed.rows; r++) {
            for (int c = 0; c < bed.columns; c++) {
                float x = left + c * square;
                float y = top + r * square;
                consumer.addVertex(pose, x, y, 0.0F).setColor(wet(corner(c, r)));
                consumer.addVertex(pose, x, y + square, 0.0F).setColor(wet(corner(c, r + 1)));
                consumer.addVertex(pose, x + square, y + square, 0.0F).setColor(wet(corner(c + 1, r + 1)));
                consumer.addVertex(pose, x + square, y, 0.0F).setColor(wet(corner(c + 1, r)));
            }
        }
        graphics.flush();
    }

    private static final int CORNERS = 32;
    private static final float[][] ROUND = new float[CORNERS + 1][2];

    static {
        for (int i = 0; i <= CORNERS; i++) {
            ROUND[i][0] = Mth.cos(i * Mth.TWO_PI / CORNERS);
            ROUND[i][1] = Mth.sin(i * Mth.TWO_PI / CORNERS);
        }
    }

    /** A round spot, that color in its middle and that at its edge. */
    static void spot(VertexConsumer consumer, Matrix4f pose, float x, float y, float size, int middle, int edge) {
        int step = size < 9.0F ? 4 : 1;
        for (int i = 0; i < CORNERS; i += step * 2) {
            consumer.addVertex(pose, x, y, 0.0F).setColor(middle);
            consumer.addVertex(pose, x + ROUND[i + step * 2][0] * size, y + ROUND[i + step * 2][1] * size, 0.0F).setColor(edge);
            consumer.addVertex(pose, x + ROUND[i + step][0] * size, y + ROUND[i + step][1] * size, 0.0F).setColor(edge);
            consumer.addVertex(pose, x + ROUND[i][0] * size, y + ROUND[i][1] * size, 0.0F).setColor(edge);
        }
    }

    private void drawAir(GuiGraphics graphics) {
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        Matrix4f pose = graphics.pose().last().pose();
        for (int r = 0; r < bed.rows; r++) {
            for (int c = 0; c < bed.columns; c++) {
                float air = rolling.air(c, r);
                if (air > 0.07F) {
                    float size = square * (0.28F + 0.42F * Math.min(1.0F, air));
                    float x = left + (c + 0.5F) * square;
                    float y = top + (r + 0.5F) * square;
                    int much = (int) (90 + 120 * Math.min(1.0F, air));
                    spot(consumer, pose, x + size * 0.18F, y + size * 0.18F, size * 1.12F, 0x60000000, 0x00000000);
                    spot(consumer, pose, x, y, size, much << 24 | 0xF3F1EA, much / 2 << 24 | 0xBDBBB2);
                    spot(consumer, pose, x - size * 0.3F, y - size * 0.3F, size * 0.36F, 0xE0FFFFFF, 0x20FFFFFF);
                }
            }
        }
        graphics.flush();
    }

    private void drawTray(GuiGraphics graphics, int tx0, int ty0, int tx1, int ty1) {
        graphics.fill(tx0, ty0, tx1, ty1, 0xFF101113);
        graphics.fill(tx0 + 1, ty0 + 1, tx1 - 1, ty1 - 1, 0xFFB9BFC7);
        graphics.fill(tx0 + 2, ty0 + 2, tx1 - 1, ty1 - 1, 0xFF7B828C);
        graphics.fillGradient(tx0 + 4, ty0 + 4, tx1 - 4, ty1 - 4, 0xFFE4B352, 0xFFAE741C);
        graphics.fill(tx0 + 6, ty0 + 6, tx0 + 9, ty1 - 14, 0x70FFF3D0);
        for (int y = ty1 - 12; y < ty1 - 5; y += 2) { // (what it's rolled off on)
            graphics.fill(tx0 + 4, y, tx1 - 4, y + 1, 0x60402505);
        }
        Component what = text("resin");
        int wide = screen.font().width(what);
        if (wide < tx1 - tx0 + 14) {
            graphics.drawString(screen.font(), what, (tx0 + tx1 - wide) / 2, ty0 - 10, CompositeScreen.MUTED, false);
        }
    }

    private void drawRoller(GuiGraphics graphics, float partialTick) {
        float half = Math.max(8.0F, 2.6F * square);
        float high = Math.max(3.0F, square * 0.95F);
        graphics.pose().pushPose();
        graphics.pose().translate((float) screen.pointerX, (float) screen.pointerY - (screen.holding ? 0.0F : 2.0F), 200.0F);
        if (!screen.holding) {
            fill(graphics, -half + 2, high - 1, half + 2, high + 3, 0x50000000); // (it's off the cloth)
        }
        fill(graphics, half, -1, half + 4, 1, 0xFF9AA1AA);
        fill(graphics, half + 3, -1, half + 5, high + 7, 0xFF9AA1AA);
        fill(graphics, half + 1.5F, high + 7, half + 6.5F, high + 24, 0xFF26292E);
        fill(graphics, half + 2.5F, high + 8, half + 4, high + 23, 0xFF4B5058);
        fill(graphics, -half - 1, -high - 1, half + 1, high + 1, 0xFF17181A);
        int soaked = mix(rolling.load(), 0xFFE9E6DC, RESIN);
        float strips = 6.0F;
        for (int i = 0; i < strips; i++) {
            float light = 1.1F - 0.55F * Math.abs((i + 0.5F) / strips * 2.0F - 0.75F);
            fill(graphics, -half, Mth.lerp(i / strips, -high, high), half, Mth.lerp((i + 1) / strips, -high, high), 0xFF000000 | WeaveArt.dimmed(soaked, light));
        }
        graphics.flush();
        graphics.pose().popPose();
    }

    static void fill(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        Matrix4f pose = graphics.pose().last().pose();
        consumer.addVertex(pose, x0, y0, 0.0F).setColor(color);
        consumer.addVertex(pose, x0, y1, 0.0F).setColor(color);
        consumer.addVertex(pose, x1, y1, 0.0F).setColor(color);
        consumer.addVertex(pose, x1, y0, 0.0F).setColor(color);
    }
}
