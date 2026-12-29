package com.reiko.cars.client.wheels;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wheels.Curing;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.TreadPattern;
import com.reiko.cars.wheels.WheelDesign;
import com.reiko.cars.wheels.WheelMenu;
import com.reiko.cars.wheels.WheelShop;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Tire Press's screen: a tread to draw, a square at a time or starting from one there is already, with the tire turning beside it and
 * what it's good at; then the press, shut on it, and the steam to keep an eye on.
 */
public final class PressScreen extends WheelScreen<TireDesign> {
    private static final int CELL = 7;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 18;
    private static final int GRID = CELL * TreadPattern.SIZE;
    private static final int TOOLS_Y = GRID_Y + GRID + 3;
    private static final int PRESET_Y = TOOLS_Y + 17;
    private static final int VIEW_X = GRID_X + GRID + 6;
    private static final int VIEW_WIDTH = 74;
    private static final int VIEW_HEIGHT = 92;
    private static final int ROWS_X = VIEW_X + VIEW_WIDTH + 6;
    private static final int NAME_Y = GRID_Y + VIEW_HEIGHT + 4;
    private static final int BARS_Y = NAME_Y + 18;
    private static final int BAR = 11;
    /** Where each tool's button starts, and the last one ends. */
    private static final int[] TOOLS = {0, 20, 39, 62, 83, GRID + 1};
    /** What the bars go up to. */
    private static final String[] BARS = {"dry", "wet", "snow", "mud", "sand", "rock", "life", "speed"};
    /** How many squares' worth of undoing there is. */
    private static final int UNDO = 40;

    private EditBox name;
    private Button open;
    private Button sign;
    private final java.util.List<Button> tools = new java.util.ArrayList<>();
    private static boolean signed = true;
    /** Whether whoever's here has drawn on one yet: till then they're told how. */
    private static boolean drawn;
    /** Whether what's drawn on one half's drawn on the other too. */
    private static int mirror = 1;
    private final Deque<TreadPattern> undo = new ArrayDeque<>();
    /** What's being drawn while the mouse is held down: rubber, a groove, or nothing. */
    @Nullable
    private Boolean drawing;
    private boolean opening;
    private final float[] was = new float[600];
    private int points;
    private float heatBefore;
    private float shut;

    PressScreen(WheelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, held(inventory), ROWS_X, GRID_Y, WIDTH - 8 - ROWS_X);
        row("rubber", () -> design.rubber().displayName(), by -> design = design.withRubber(next(TireDesign.Rubber.values(), design.rubber(), by)));
        row("grooves", () -> design.depth().displayName(), by -> design = design.withDepth(next(TireDesign.Depth.values(), design.depth(), by)));
        row("wide", () -> Component.translatable("gui.reikocars.wheels.wide." + design.width()), by -> design = design.withWidth(design.width() + by));
        row("fits", () -> design.size().displayName(), by -> design = design.withSize(next(com.reiko.cars.wheels.Size.values(), design.size(), by)));
        row("studs", () -> Component.translatable(design.studs() ? "gui.yes" : "gui.no"), by -> design = design.withStuds(!design.studs()));
        row("wall", () -> design.wall().displayName(), by -> design = design.withWall(next(TireDesign.Wall.values(), design.wall(), by)));
    }

    private static TireDesign held(Inventory inventory) {
        CustomPart part = CustomPartItem.of(inventory.player.getMainHandItem());
        return part != null && part.design() instanceof TireDesign tire && inventory.player.getMainHandItem().has(com.reiko.cars.registry.ModDataComponents.WHEEL_DESIGN.get()) ? tire : lastTire;
    }

    @Override
    protected void init() {
        String written = name == null ? design.name() : name.getValue();
        super.init();
        name = addRenderableWidget(new EditBox(font, leftPos + VIEW_X, topPos + NAME_Y, WIDTH - 8 - VIEW_X, 13, Component.translatable("gui.reikocars.wheels.name")));
        name.setMaxLength(TireDesign.LONGEST);
        name.setHint(Component.translatable("gui.reikocars.wheels.name").withColor(0xFF7A828C));
        name.setFilter(text -> text.length() <= TireDesign.LONGEST);
        name.setValue(written);
        name.setResponder(text -> design = design.withName(text));
        tools.clear();
        tool(0, "mirror", () -> {
            mirror = (mirror + 1) % 3;
            showMirror();
        });
        tool(1, "up", () -> draw(design.tread().moved(1)));
        tool(2, "invert", () -> draw(design.tread().inverted()));
        tool(3, "fill", () -> draw(TreadPattern.Preset.SLICK.pattern));
        tool(4, "undo", () -> {
            if (!undo.isEmpty()) {
                design = design.withTread(undo.pop());
            }
        });
        int x = leftPos + GRID_X;
        int y = topPos + PRESET_Y;
        tools.add(addRenderableWidget(Button.builder(Component.literal("<"), button -> preset(-1)).bounds(x, y, 14, 14).build()));
        tools.add(addRenderableWidget(Button.builder(Component.literal(">"), button -> preset(1)).bounds(x + GRID - 14, y, 14, 14).build()));
        sign = addRenderableWidget(Button.builder(Component.empty(), button -> {
            signed = !signed;
            showSign();
        }).bounds(leftPos + ROWS_X, topPos + COST_Y, WIDTH - 8 - ROWS_X, 16).build());
        sign.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.wheels.sign.hint")));
        open = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.open"), button -> open()).bounds(leftPos + 8, topPos + BUTTONS_Y, 120, 18).build());
        showMirror();
        showSign();
        refresh();
    }

    private void tool(int place, String what, Runnable does) {
        Button button = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wheels.tool." + what), pressed -> does.run())
                .bounds(leftPos + GRID_X + TOOLS[place], topPos + TOOLS_Y, TOOLS[place + 1] - TOOLS[place] - 1, 14).build());
        button.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.wheels.tool." + what + ".hint")));
        tools.add(button);
    }

    private void showMirror() {
        tools.getFirst().setMessage(Component.translatable("gui.reikocars.wheels.tool.mirror." + mirror));
    }

    private void showSign() {
        sign.setMessage(Component.translatable(signed ? "gui.reikocars.wheels.signed" : "gui.reikocars.wheels.unsigned"));
    }

    @Override
    protected void refresh() {
        super.refresh();
        if (open != null) {
            boolean up = phase == Phase.DRAWING;
            tools.forEach(button -> button.visible = up);
            name.visible = up;
            sign.visible = up;
            open.visible = phase == Phase.MAKING;
        }
    }

    @Override
    protected boolean isSigned() {
        return signed;
    }

    @Override
    public void removed() {
        super.removed();
        lastTire = design;
    }

    @Override
    protected void take(TireDesign design) {
        undo.push(this.design.tread());
        this.design = design;
        if (name != null) {
            name.setValue(design.name());
        }
    }

    @Nullable
    @Override
    protected TireDesign mine(@Nullable WheelDesign design) {
        return design instanceof TireDesign tire ? tire : null;
    }

    @Override
    protected boolean overPicture(double x, double y) {
        return x >= VIEW_X && x < VIEW_X + VIEW_WIDTH && y >= GRID_Y && y < GRID_Y + VIEW_HEIGHT;
    }

    // ---- the tread ----

    private void draw(TreadPattern tread) {
        if (!tread.equals(design.tread())) {
            undo.push(design.tread());
            while (undo.size() > UNDO) {
                undo.removeLast();
            }
            design = design.withTread(tread);
        }
    }

    /** Which of the ready ones it is, or -1. */
    private int preset() {
        TreadPattern.Preset[] all = TreadPattern.Preset.values();
        for (int i = 0; i < all.length; i++) {
            if (all[i].pattern.equals(design.tread())) {
                return i;
            }
        }
        return -1;
    }

    private void preset(int by) {
        TreadPattern.Preset[] all = TreadPattern.Preset.values();
        int now = preset();
        draw(all[Math.floorMod(now < 0 ? by > 0 ? 0 : -1 : now + by, all.length)].pattern);
    }

    /** Draws at the square the mouse is on, if it's on one. */
    private boolean drawAt(double mouseX, double mouseY, boolean first) {
        int x = Mth.floor((mouseX - leftPos - GRID_X) / CELL);
        int y = Mth.floor((mouseY - topPos - GRID_Y) / CELL);
        if (x < 0 || y < 0 || x >= TreadPattern.SIZE || y >= TreadPattern.SIZE || drawing == null) {
            return false;
        }
        TreadPattern tread = design.tread().with(x, y, drawing);
        if (mirror > 0) {
            // Straight across, or half a turn on from it, as most are.
            tread = tread.with(TreadPattern.SIZE - 1 - x, mirror == 1 ? y : (y + TreadPattern.SIZE / 2) % TreadPattern.SIZE, drawing);
        }
        if (first) {
            draw(tread);
        } else {
            design = design.withTread(tread);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (name.isFocused() && !name.isMouseOver(mouseX, mouseY)) {
            name.setFocused(false);
            setFocused(null);
        }
        if (phase == Phase.DRAWING && button <= 1) {
            drawing = button == 1;
            if (drawAt(mouseX, mouseY, true)) {
                drawn = true;
                return true;
            }
            drawing = null;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (drawing != null) {
            drawAt(mouseX, mouseY, false);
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
        if (phase == Phase.DRAWING && name.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            // (So a tire can have an E on it.)
            return name.keyPressed(key, scan, modifiers) || name.canConsumeInput() || super.keyPressed(key, scan, modifiers);
        }
        if (phase == Phase.MAKING && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            open();
            return true;
        }
        if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && !undo.isEmpty()) {
            design = design.withTread(undo.pop());
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    // ---- drawing it up ----

    @Override
    protected void drawDrawing(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int gx = leftPos + GRID_X;
        int gy = topPos + GRID_Y;
        sunken(graphics, gx, gy, gx + GRID, gy + GRID, 0xFF101114);
        TreadPattern tread = design.tread();
        for (int y = 0; y < TreadPattern.SIZE; y++) {
            for (int x = 0; x < TreadPattern.SIZE; x++) {
                int left = gx + x * CELL;
                int top = gy + y * CELL;
                boolean dark = (x / 4 + y / 4) % 2 == 0;
                graphics.fill(left, top, left + CELL, top + CELL, tread.is(x, y) ? dark ? 0xFF5C6068 : 0xFF656972 : dark ? 0xFF17181B : 0xFF1C1E22);
                if (tread.is(x, y)) { // (a light edge on the blocks, from above)
                    if (!tread.is(x, y - 1)) {
                        graphics.fill(left, top, left + CELL, top + 1, 0xFF8A8F99);
                    }
                    if (x == 0 || !tread.is(x - 1, y)) {
                        graphics.fill(left, top, left + 1, top + CELL, 0xFF7C818B);
                    }
                }
            }
        }
        int cx = Mth.floor((float) (mouseX - gx) / CELL);
        int cy = Mth.floor((float) (mouseY - gy) / CELL);
        if (mouseX >= gx && mouseY >= gy && cx < TreadPattern.SIZE && cy < TreadPattern.SIZE) {
            graphics.renderOutline(gx + cx * CELL, gy + cy * CELL, CELL, CELL, 0xFFFFFFFF);
            if (mirror > 0) {
                graphics.renderOutline(gx + (TreadPattern.SIZE - 1 - cx) * CELL, gy + (mirror == 1 ? cy : (cy + 8) % 16) * CELL, CELL, CELL, 0x80FFFFFF);
            }
        }
        Component named = preset() < 0 ? Component.translatable("gui.reikocars.wheels.own") : TreadPattern.Preset.values()[preset()].displayName();
        named = fit(named, GRID - 34);
        graphics.drawString(font, named, gx + (GRID - font.width(named)) / 2, topPos + PRESET_Y + 3, LABEL_COLOR, false);

        int x0 = leftPos + VIEW_X;
        sunken(graphics, x0, gy, x0 + VIEW_WIDTH, gy + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, gy, x0 + VIEW_WIDTH, gy + VIEW_HEIGHT, 0xFF7C858F, 0xFF3A4048);
        graphics.enableScissor(x0, gy, x0 + VIEW_WIDTH, gy + VIEW_HEIGHT);
        wheel(graphics, lastRim.withSize(design.size()), design, x0 + VIEW_WIDTH / 2.0F, gy + VIEW_HEIGHT / 2.0F, 33.0F, Mth.lerp(partialTick, yawBefore, yaw), 14.0F, -1);
        graphics.disableScissor();
        drawBars(graphics);
    }

    /** What it's good at, each against an ordinary tire: the mark's where one of those is. */
    private void drawBars(GuiGraphics graphics) {
        float[] value = {(design.dry() - 0.6F) / 0.8F, (design.wet() + 0.4F) / 0.6F, (design.snow() + 0.35F) / 0.85F, (design.mud() - 0.2F) / 0.95F, (design.sand() - 0.35F) / 0.85F, design.rock(),
            Mth.clamp((float) (Math.log(1.0F / design.wear()) / Math.log(2.0)) / 3.0F + 0.55F, 0.0F, 1.0F), 0.5F + (part(design).stat("rough")) * 2.0F};
        float[] plain = {0.5F, 0.4F / 0.6F, 0.35F / 0.85F, 0.25F / 0.95F, 0.15F / 0.85F, 0.0F, 0.55F, 0.5F};
        int column = (WIDTH - 8 - VIEW_X) / 2;
        int bar = column - 50;
        for (int i = 0; i < BARS.length; i++) {
            int x = leftPos + VIEW_X + i % 2 * (column + 2);
            int y = topPos + BARS_Y + i / 2 * BAR;
            graphics.drawString(font, Component.translatable("gui.reikocars.wheels.bar." + BARS[i]), x, y, LABEL_COLOR, false);
            graphics.fill(x + 44, y, x + 46 + bar, y + 8, 0xFF555555);
            graphics.fill(x + 45, y + 1, x + 45 + bar, y + 7, 0xFF23272D);
            float at = Mth.clamp(value[i], 0.0F, 1.0F);
            graphics.fill(x + 45, y + 1, x + 45 + Math.max(1, Math.round(bar * at)), y + 7, at >= plain[i] + 0.015F ? 0xFF55B96C : at < plain[i] - 0.015F ? 0xFFD9694F : 0xFFB9BEC6);
            int mark = x + 45 + Math.round(bar * plain[i]);
            graphics.fill(mark, y, mark + 1, y + 8, 0xFFFFFFFF);
        }
    }

    @Override
    protected void hover(GuiGraphics graphics, int mouseX, int mouseY) {
        int y = Mth.floor((double) (mouseY - topPos - BARS_Y) / BAR);
        int x = mouseX - leftPos - VIEW_X;
        int column = (WIDTH - 8 - VIEW_X) / 2;
        if (y >= 0 && y < 4 && x >= 0 && x < column * 2) {
            graphics.renderTooltip(font, font.split(Component.translatable("gui.reikocars.wheels.bar." + BARS[y * 2 + x / (column + 1)] + ".hint"), 180), mouseX, mouseY);
        }
        if (!drawn && mouseX >= leftPos + GRID_X && mouseX < leftPos + GRID_X + GRID && mouseY >= topPos + GRID_Y && mouseY < topPos + GRID_Y + GRID) {
            graphics.renderTooltip(font, font.split(Component.translatable("gui.reikocars.wheels.draw.hint"), 180), mouseX, mouseY);
        }
    }

    // ---- curing it ----

    private Curing rubber() {
        return (Curing) forming;
    }

    @Override
    protected void started() {
        opening = false;
        points = 0;
        heatBefore = 0.0F;
        shut = 0.0F;
        minecraft.getSoundManager().play(new WheelSound(ModSounds.WHEEL_STEAM.get(), place(), () -> !isGoing() ? -1.0 : 0.05 + 0.7 * rubber().steam(),
                () -> 0.85 + 0.25 * rubber().steam(), () -> { }));
    }

    private void open() {
        if (phase == Phase.MAKING) {
            opening = true;
        }
    }

    @Override
    protected int input() {
        return opening ? Curing.OPEN : holding ? Curing.STEAM : Curing.OFF;
    }

    @Override
    protected void containerTick() {
        if (phase == Phase.MAKING) {
            heatBefore = rubber().heat();
            if (points < was.length) {
                was[points++] = rubber().heat();
            }
        }
        shut = Mth.approach(shut, phase == Phase.MAKING ? 1.0F : 0.0F, 0.1F);
        super.containerTick();
    }

    @Override
    protected void drawMaking(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        Curing rubber = rubber();
        drawHeat(graphics, x0 + 16, y0 + 26, 118, 1.5F);
        drawPress(graphics, x0 + 112, y0 + 84, rubber);
        drawClock(graphics, x0 + 252, y0 + 48, rubber);
        drawPast(graphics, x0 + 194, y0 + 92, x1 - 12, y0 + 140, rubber);
        if (phase != Phase.MAKING) {
            return;
        }
        boolean hot = rubber.heat() > rubber.high();
        String say = rubber.done() > 1.07F ? "burning" : rubber.isReady() ? "open" : hot ? "ease" : rubber.heat() < rubber.low() ? "steam" : "hold";
        caption(graphics, Component.translatable("gui.reikocars.wheels.say." + say), x0, x1, y1, say.equals("open") || say.equals("hold") ? GREEN : say.equals("burning") || hot ? RED : PALE);
    }

    /** The press, with the tire between its plates; they glow a little as they get hot, and there's steam. */
    private void drawPress(GuiGraphics graphics, int cx, int cy, Curing rubber) {
        int glow = net.minecraft.util.FastColor.ARGB32.lerp(Mth.clamp(rubber.heat() * 0.35F, 0.0F, 0.5F), 0xFF6C737E, 0xFFE0602A);
        int gap = Math.round(24.0F + 26.0F * (1.0F - shut));
        graphics.fill(cx - 58, cy - 72, cx - 50, cy + 60, 0xFF2F5C94);
        graphics.fill(cx + 50, cy - 72, cx + 58, cy + 60, 0xFF2F5C94);
        graphics.fill(cx - 62, cy - 78, cx + 62, cy - 68, 0xFF3B70B2);
        graphics.fill(cx - 62, cy + 50, cx + 62, cy + 62, 0xFF3B70B2);
        graphics.fill(cx - 7, cy - 68, cx + 7, cy - gap - 18, 0xFFB8BEC8);
        graphics.fill(cx - 3, cy - 68, cx, cy - gap - 18, 0xFFE4E8EE);
        graphics.flush();
        graphics.enableScissor(cx - 48, cy - gap - 6, cx + 48, cy + 34);
        wheelFlat(graphics, cx, cy + 6);
        graphics.disableScissor();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 220.0F);
        graphics.fill(cx - 46, cy - gap - 18, cx + 46, cy - gap - 4, glow);
        graphics.fill(cx - 46, cy - gap - 18, cx + 46, cy - gap - 16, Ink.shade(glow, 1.3F));
        graphics.fill(cx - 46, cy + 34, cx + 46, cy + 50, glow);
        graphics.fill(cx - 46, cy + 34, cx + 46, cy + 36, Ink.shade(glow, 1.3F));
        float steam = phase == Phase.MAKING ? rubber.steam() : 0.0F;
        long now = net.minecraft.Util.getMillis();
        graphics.drawManaged(() -> {
            for (int i = 0; i < 10; i++) {
                float t = ((now + i * 173L) % 1300L) / 1300.0F;
                int side = i % 2 == 0 ? -1 : 1;
                float x = cx + side * (44.0F + t * 26.0F);
                float y = cy + (i % 5 - 2) * 13.0F - t * 22.0F;
                int alpha = Math.round(110.0F * steam * (1.0F - t));
                if (alpha > 4) {
                    Ink.disc(graphics, x, y, 3.0F + t * 9.0F, alpha << 24 | 0xE8ECF0);
                }
            }
        });
        graphics.pose().popPose();
    }

    /** The tire lying on its side, seen from a little above. */
    private void wheelFlat(GuiGraphics graphics, int cx, int cy) {
        com.mojang.blaze3d.vertex.PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0.0F);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
        wheel(graphics, null, design, 0.0F, 0.0F, 44.0F, 90.0F, 0.0F, -1);
        pose.popPose();
    }

    /** How done it is, round a clock, with where it ought to be let out. */
    private void drawClock(GuiGraphics graphics, int cx, int cy, Curing rubber) {
        float full = 0.78F;
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, 31.0F, 0xFF0B0C0E);
            Ink.disc(graphics, cx, cy, 29.0F, 0xFFB9BEC6);
            Ink.disc(graphics, cx, cy, 27.0F, 0xFF20242A);
            Ink.arc(graphics, cx, cy, 18.0F, 27.0F, 0.96F * full, 1.07F * full, 0xFF3B9A55);
            Ink.arc(graphics, cx, cy, 18.0F, 27.0F, 1.07F * full, 1.4F * full, 0xFF7A2A22);
            Ink.arc(graphics, cx, cy, 20.0F, 25.0F, 0.0F, Math.min(1.4F, rubber.done()) * full, rubber.done() > 1.07F ? RED : AMBER);
        });
        Component much = Component.literal(Math.min(140, Math.round(rubber.done() * 100.0F)) + "%");
        graphics.drawString(font, much, cx - font.width(much) / 2, cy - 3, PALE, false);
        Component name = Component.translatable("gui.reikocars.wheels.cured");
        graphics.drawString(font, name, cx - font.width(name) / 2, cy + 33, MUTED_ON_DARK, false);
    }

    /** How hot it's been all along, against how hot it should be. */
    private void drawPast(GuiGraphics graphics, int x0, int y0, int x1, int y1, Curing rubber) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF0B0C0E);
        graphics.fill(x0, y0, x1, y1, 0xFF20242A);
        float most = 1.5F;
        int tall = y1 - y0;
        graphics.fill(x0, y1 - Math.round(rubber.high() / most * tall), x1, y1 - Math.round(rubber.low() / most * tall), 0xFF3B7A4C);
        int wide = x1 - x0;
        float each = Math.max(1.0F, (rubber.needs() * 20.0F * 1.45F) / wide);
        for (int x = 0; x < wide; x++) {
            int i = (int) (x * each);
            if (i >= points) {
                break;
            }
            int y = y1 - Math.round(Math.min(most, was[i]) / most * tall);
            boolean right = was[i] >= rubber.low() && was[i] <= rubber.high();
            graphics.fill(x0 + x, Math.max(y0, y - 1), x0 + x + 1, y + 1, right ? 0xFFFFE9B0 : 0xFFE58A6A);
        }
    }

    /** For pictures of it. */
    public void show(TireDesign tire) {
        take(tire);
    }
}
