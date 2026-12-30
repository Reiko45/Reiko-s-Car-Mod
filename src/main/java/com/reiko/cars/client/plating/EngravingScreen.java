package com.reiko.cars.client.plating;

import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Graving;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.PlatingMenu;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** The Engraver's Bench's screen: a pattern to draw, square by square, and where it goes; then the graver to be kept on its line. */
public final class EngravingScreen extends PlatingScreen {
    private static final int CELL = 3;
    private static final int GRID = CELL * EngravingPattern.SIZE;
    private static final int TOOLS_Y = TOP + GRID + 3;
    private static final int PRESET_Y = TOOLS_Y + 16;
    private static final int UNDO = 60;
    private static final int WORDS_Y = TOP + 4 * ROW + 4;
    private static Engraving last = Engraving.PLAIN;

    private Engraving design = last;
    /** What's shown on the part: a little behind what's being drawn, as that takes some working out. */
    private Engraving shown = design;
    private int still;
    private EditBox words;
    private final List<Button> tools = new ArrayList<>();
    /** What's drawn is drawn on the other side too: not, left and right, or all four ways. */
    private static int mirror;
    private final Deque<EngravingPattern> undo = new ArrayDeque<>();
    @Nullable
    private Boolean drawing;
    private float doneBefore;
    private float handBefore;
    private final float[] cut = new float[1024];
    private int points;

    EngravingScreen(PlatingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        row("place", () -> design.place().displayName(), by -> design = design.withPlace(next(Engraving.Place.values(), design.place(), by)), () -> true);
        row("size", () -> Component.translatable("gui.reikocars.plating.size." + design.size()), by -> design = design.withSize(design.size() + by), () -> true);
        row("fill", () -> design.fill().displayName(), by -> design = design.withFill(next(Engraving.Fill.values(), design.fill(), by), design.enamel()), () -> true);
        row("enamel", () -> design.fill() != Engraving.Fill.ENAMEL ? Component.literal("-") : Component.translatable("color.minecraft." + design.enamel().getName()),
                by -> design = design.withFill(design.fill(), next(DyeColor.values(), design.enamel(), by)), () -> design.fill() == Engraving.Fill.ENAMEL);
    }

    @Override
    protected Plating wanted() {
        return Plating.POLISHED.withEngraving(design);
    }

    @Override
    protected Plating shown(Plating plating) {
        return plating.withEngraving(shown);
    }

    private Graving graving() {
        return (Graving) forming;
    }

    /** What's drawn up. (For showing it off.) */
    public void take(Engraving engraving) {
        undo.push(design.pattern());
        design = engraving.withCut(100);
        if (words != null) {
            words.setValue(design.words());
        }
        refresh();
    }

    // ---- buttons ----

    @Override
    protected void init() {
        String written = words == null ? design.words() : words.getValue();
        super.init();
        words = addRenderableWidget(new EditBox(font, leftPos + ROWS_X, topPos + WORDS_Y + 10, WIDTH - LEFT - ROWS_X, 14, Component.translatable("gui.reikocars.plating.words")));
        words.setMaxLength(Engraving.LONGEST);
        words.setHint(Component.translatable("gui.reikocars.plating.words.none").withColor(0xFF7A828C));
        words.setValue(written);
        words.setResponder(text -> design = design.withWords(text));
        tools.clear();
        String[] names = {"mirror", "invert", "clear", "undo"};
        Runnable[] does = {() -> {
            mirror = (mirror + 1) % 3;
            showMirror();
        }, () -> draw(design.pattern().inverted()), () -> draw(EngravingPattern.NOTHING), this::undo};
        for (int i = 0; i < names.length; i++) {
            Runnable run = does[i];
            Button button = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.plating.tool." + names[i]), pressed -> run.run())
                    .bounds(leftPos + LEFT + i * 24, topPos + TOOLS_Y, 23, 14).build());
            button.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.plating.tool." + names[i] + ".hint")));
            tools.add(button);
        }
        tools.add(addRenderableWidget(Button.builder(Component.literal("<"), button -> preset(-1)).bounds(leftPos + LEFT, topPos + PRESET_Y, 14, 14).build()));
        tools.add(addRenderableWidget(Button.builder(Component.literal(">"), button -> preset(1)).bounds(leftPos + LEFT + GRID - 14, topPos + PRESET_Y, 14, 14).build()));
        Button copy = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.copy"), button -> {
            minecraft.keyboardHandler.setClipboard(Plating.share(design));
            showFeedback(Component.translatable("gui.reikocars.wheels.copied"), true);
        }).bounds(leftPos + WIDTH - 146, topPos + BUTTONS_Y, 67, 18).build());
        copy.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.plating.copy.hint")));
        tools.add(copy);
        tools.add(addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.paste"), button -> {
            Engraving shared = Plating.shared(minecraft.keyboardHandler.getClipboard());
            showFeedback(Component.translatable(shared == null ? "gui.reikocars.plating.no_code" : "gui.reikocars.wheels.pasted"), shared != null);
            if (shared != null) {
                take(shared);
            }
        }).bounds(leftPos + WIDTH - 75, topPos + BUTTONS_Y, 67, 18).build()));
        showMirror();
        refresh();
    }

    private void showMirror() {
        tools.getFirst().setMessage(Component.translatable("gui.reikocars.plating.tool.mirror." + mirror));
    }

    @Override
    protected void refresh() {
        super.refresh();
        if (words != null) {
            tools.forEach(button -> button.visible = phase == Phase.PICKING);
            words.visible = phase == Phase.PICKING;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        still = drawing == null && design.equals(shown) ? 0 : still + 1;
        if (drawing == null || still >= 8) {
            shown = design;
            still = 0;
        }
    }

    @Override
    public void removed() {
        super.removed();
        last = design;
    }

    // ---- the pattern ----

    private void draw(EngravingPattern pattern) {
        if (!pattern.equals(design.pattern())) {
            undo.push(design.pattern());
            while (undo.size() > UNDO) {
                undo.removeLast();
            }
            design = design.withPattern(pattern);
        }
    }

    private void undo() {
        if (!undo.isEmpty()) {
            design = design.withPattern(undo.pop());
        }
    }

    private void preset(int by) {
        int now = design.pattern().ready();
        draw(EngravingPattern.READY.get(Math.floorMod(now < 0 ? by > 0 ? 0 : -1 : now + by, EngravingPattern.READY.size())).pattern());
    }

    /** Draws at the square the mouse is on, if it's on one. */
    private boolean drawAt(double mouseX, double mouseY, boolean first) {
        int x = Mth.floor((mouseX - leftPos - LEFT) / CELL);
        int y = Mth.floor((mouseY - topPos - TOP) / CELL);
        int far = EngravingPattern.SIZE - 1;
        if (x < 0 || y < 0 || x > far || y > far || drawing == null) {
            return false;
        }
        EngravingPattern pattern = design.pattern().with(x, y, drawing);
        if (mirror > 0) {
            pattern = pattern.with(far - x, y, drawing);
        }
        if (mirror == 2) {
            pattern = pattern.with(x, far - y, drawing).with(far - x, far - y, drawing);
        }
        if (first) {
            draw(pattern);
        } else {
            design = design.withPattern(pattern);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (words.isFocused() && !words.isMouseOver(mouseX, mouseY)) {
            words.setFocused(false);
            setFocused(null);
        }
        if (phase == Phase.PICKING && button <= 1) {
            drawing = button == 0;
            if (drawAt(mouseX, mouseY, true)) {
                return true;
            }
            drawing = null;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (drawing != null) {
            // (A quick hand mustn't leave gaps.)
            int points = Math.max(1, Mth.ceil(Math.max(Math.abs(dragX), Math.abs(dragY)) / CELL));
            for (int i = 0; i < points; i++) {
                drawAt(mouseX - dragX * i / points, mouseY - dragY * i / points, false);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        drawing = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.PICKING && words.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            // (So there can be an E in it.)
            return words.keyPressed(key, scan, modifiers) || words.canConsumeInput() || super.keyPressed(key, scan, modifiers);
        }
        if (phase == Phase.PICKING && key == GLFW.GLFW_KEY_Z && hasControlDown()) {
            undo();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    protected void drawPicking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int gx = leftPos + LEFT;
        int gy = topPos + TOP;
        sunken(graphics, gx, gy, gx + GRID, gy + GRID, 0xFFC9CED6);
        int cut = 0xFF000000 | (design.fill() == Engraving.Fill.BARE ? 0x4A4F58 : Plating.fillColor(design));
        EngravingPattern pattern = design.pattern();
        for (int y = 0; y < EngravingPattern.SIZE; y++) {
            for (int x = 0; x < EngravingPattern.SIZE; x++) {
                int left = gx + x * CELL;
                int top = gy + y * CELL;
                if (pattern.is(x, y)) {
                    graphics.fill(left, top, left + CELL, top + CELL, cut);
                } else if ((x / 8 + y / 8) % 2 == 0) {
                    graphics.fill(left, top, left + CELL, top + CELL, 0xFFD6DAE1);
                }
            }
        }
        int cx = Mth.floor((float) (mouseX - gx) / CELL);
        int cy = Mth.floor((float) (mouseY - gy) / CELL);
        int far = EngravingPattern.SIZE - 1;
        if (mouseX >= gx && mouseY >= gy && cx <= far && cy <= far) {
            for (int i = 0; i < (mirror == 2 ? 4 : mirror + 1); i++) {
                int x = (i & 1) == 0 ? cx : far - cx;
                int y = i < 2 ? cy : far - cy;
                graphics.renderOutline(gx + x * CELL - 1, gy + y * CELL - 1, CELL + 2, CELL + 2, i == 0 ? 0xFF000000 : 0x80000000);
            }
        }
        int ready = pattern.ready();
        Component named = fit(ready < 0 ? Component.translatable("plating.reikocars.pattern.own") : EngravingPattern.READY.get(ready).displayName(), GRID - 32);
        graphics.drawString(font, named, gx + (GRID - font.width(named)) / 2, topPos + PRESET_Y + 3, LABEL_COLOR, false);
        graphics.drawString(font, Component.translatable("gui.reikocars.plating.words"), leftPos + ROWS_X, topPos + WORDS_Y, LABEL_COLOR, false);
        write(graphics, Component.translatable(design.words().isEmpty() ? "gui.reikocars.plating.words.hint" : "gui.reikocars.plating.words.instead"), leftPos + ROWS_X, topPos + WORDS_Y + 28, WIDTH - LEFT - ROWS_X, DIM);
        if (design.fill() == Engraving.Fill.ENAMEL) {
            graphics.fill(leftPos + ROWS_X + 28, topPos + TOP + 3 * ROW + 3, leftPos + ROWS_X + 34, topPos + TOP + 3 * ROW + 9, 0xFF000000 | Paint.rgb(design.enamel()));
        }
    }

    // ---- engraving ----

    @Override
    protected void started() {
        points = 0;
        doneBefore = 0.0F;
        handBefore = 0.0F;
        minecraft.getSoundManager().play(new WheelSound(ModSounds.PLATING_GRAVE.get(), place(), () -> !isGoing() ? -1.0 : graving().isPushing() ? 0.8 : 0.0,
                () -> 0.92 + 0.1 * graving().hand(), () -> { }));
    }

    /** How far up and down the line goes, on the screen. */
    private static final int HIGH = 52;

    @Override
    protected int input() {
        Graving graving = graving();
        if (points < cut.length && graving.isPushing()) {
            cut[points++] = graving.hand();
        }
        doneBefore = graving.done();
        handBefore = graving.hand();
        double mouse = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
        float to = Mth.clamp((float) (mouse - topPos - 90) / HIGH, -1.0F, 1.0F);
        return Math.round((to + 1.0F) / 2.0F * Graving.TOP) + (holding ? 0 : Graving.IDLE);
    }

    @Override
    protected void drawWorking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        Graving graving = graving();
        int rgb = finished().metal().rgb;
        int cy = topPos + 90;
        int plate = HIGH + 14;
        int tool = x0 + (x1 - x0) * 2 / 5;
        float wide = 34.0F; // (a second's worth)
        float done = Mth.lerp(partialTick, doneBefore, graving.done()) * graving.length();
        // The metal, going by.
        graphics.fillGradient(x0, cy - plate, x1, cy, mix(0.1F, rgb, 0x8FA4C0), mix(0.45F, rgb, 0xFFFFFF));
        graphics.fillGradient(x0, cy, x1, cy + plate, mix(0.45F, rgb, 0xFFFFFF), mix(0.45F, rgb, 0x3C3630));
        for (int x = x0; x < x1; x++) {
            float at = done + (x - tool) / wide;
            if (Mth.positiveModulo(Mth.floor(at * 34.0F), 23) == 0) {
                graphics.fill(x, cy - plate, x + 1, cy + plate, 0x14000000);
            }
            if (at < -0.3F || at > graving.length()) {
                graphics.fill(x, cy - plate, x + 1, cy + plate, 0x90101215);
                continue;
            }
            int line = cy + Math.round(HIGH * graving.line(at / graving.length()));
            if (x >= tool) { // still to be cut: the line that's scribed, and how near will do
                int easy = Math.round(HIGH * Graving.EASY);
                graphics.fill(x, line - easy, x + 1, line + easy + 1, 0x30205080);
                if (x % 6 < 4) {
                    graphics.fill(x, line, x + 1, line + 1, 0xFF20344F);
                }
            } else {
                graphics.fill(x, line, x + 1, line + 1, 0x60205080);
            }
        }
        // What's been cut.
        int fill = 0xFF000000 | (wanted.engraving() == null || wanted.engraving().fill() == Engraving.Fill.BARE ? 0x33363C : Plating.fillColor(wanted.engraving()));
        for (int i = 0; i < points; i++) {
            int x = tool - Math.round((points - i) * 0.05F * wide);
            if (x >= x0 - 2) {
                int y = cy + Math.round(HIGH * cut[i]);
                int then = i + 1 < points ? cy + Math.round(HIGH * cut[i + 1]) : y;
                graphics.fill(x, Math.min(y, then) - 1, x + 2, Math.max(y, then) + 2, fill);
                graphics.fill(x, Math.max(y, then) + 2, x + 2, Math.max(y, then) + 3, 0xA0FFFFFF);
            }
        }
        // The graver, and the curl it takes off.
        int ty = cy + Math.round(HIGH * Mth.lerp(partialTick, handBefore, graving.hand()));
        for (int i = 0; i < 46; i++) {
            int half = i < 14 ? i / 5 : i < 18 ? 3 : 5;
            int color = i < 14 ? 0xFF8D949E : i < 18 ? 0xFFC9A24A : 0xFF7A4A28;
            graphics.fill(tool - i, ty - i / 2 - half - 1, tool - i + 1, ty - i / 2 + half, color);
            graphics.fill(tool - i, ty - i / 2 - half - 1, tool - i + 1, ty - i / 2 - half, mix(0.4F, color & 0xFFFFFF, 0xFFFFFF));
        }
        if (graving.isPushing() && phase == Phase.WORKING) {
            for (int i = 0; i < 10; i++) {
                float turn = i * 0.62F + forming.steps() * 0.5F;
                graphics.fill(tool + 4 + Math.round(Mth.cos(turn) * (1 + i * 0.4F)), ty - 5 + Math.round(Mth.sin(turn) * (1 + i * 0.4F)), tool + 6 + Math.round(Mth.cos(turn) * (1 + i * 0.4F)), ty - 4 + Math.round(Mth.sin(turn) * (1 + i * 0.4F)), 0xFF000000 | rgb);
            }
        }
        graphics.fill(x0 + 10, y1 - 22, x1 - 10, y1 - 17, 0xFF0B0C0E);
        graphics.fill(x0 + 11, y1 - 21, x0 + 11 + Math.round((x1 - x0 - 22) * Math.min(1.0F, graving.done())), y1 - 18, GREEN);
        boolean on = Math.abs(graving.hand() - graving.line(graving.done())) <= Graving.EASY * 1.6F;
        String what = phase != Phase.WORKING ? "done" : !graving.isPushing() ? "push" : on ? "good" : "off";
        say(graphics, Component.translatable("gui.reikocars.plating.graving." + what), (x0 + x1) / 2, y1 - 11, what.equals("off") ? AMBER : PALE);
    }
}
