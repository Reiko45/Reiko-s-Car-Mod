package com.reiko.cars.client.badge;

import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import com.reiko.cars.badge.Canvas;
import com.reiko.cars.badge.Ink;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.network.BadgeDesignPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Badge Designer: a badge, 24 pixels square, to draw on with the mouse; its tools down the left, and its colors, shapes and emblems
 * on the right, over what it looks like on a grille, a wheel and a plate. The left button draws in the first color and the right one in
 * the second. Typing a letter picks it up to be stamped like an emblem. It's kept however the screen's closed.
 */
public final class BadgeScreen extends Screen {
    private static final int HEIGHT = 202;
    private static final int TOOLS_X = 6;
    private static final int TOOL = 16;
    private static final int GRID_X = TOOLS_X + TOOL + 4;
    private static final int GRID_Y = 18;
    private static final int RIGHT_WIDTH = 132;
    private static final int SWATCH = 13;
    private static final int ICON = 16;
    private static final int LABEL = 0xFF404040;
    private static final int GREEN = 0xFF2E7D32;
    private static final int RED = 0xFFB3261E;
    private static final float[] SCALES = {0.5F, 0.75F, 1.0F, 1.25F, 1.5F, 2.0F, 3.0F};

    private enum Tool {
        PEN("........#", ".......#.", "......#..", ".....#...", "....#....", "...#.....", ".##......", ".##......", "#........"),
        LINE("#........", "##.......", "..#......", "...#.....", "....#....", ".....#...", "......#..", ".......##", "........#"),
        FILL("...#.....", "..#.#....", ".#...#...", "#.....#..", "#######.#", ".#####..#", "..###...#", "...#....#", "........."),
        ERASE("....####.", "...#...#.", "..#...#..", ".#...#...", "#####....", "#...#....", "#..#.....", "###......", "........."),
        PICK("......##.", ".....####", "....####.", "...#.##..", "..#.#.#..", ".#.#.....", "#.#......", "##.......", "........."),
        LETTERS("...#.....", "..#.#....", "..#.#....", ".#...#...", ".#####...", "#.....#..", "#.....#.#", "........#", ".......##"),
        FLIP("....#....", "..#.#.#..", ".##.#.##.", "###.#.###", ".##.#.##.", "..#.#.#..", "....#....", "....#....", "........."),
        MIRROR("#...#...#", "##..#..##", "###.#.###", "###.#.###", "##..#..##", "#...#...#", "....#....", "....#....", "........."),
        UNDO("..#......", ".##......", "#######..", ".##....#.", "..#.....#", "........#", ".......#.", "...####..", "........."),
        REDO("......#..", "......##.", "..#######", ".#....##.", "#.....#..", "#........", ".#.......", "..####...", "........."),
        CLEAR("...###...", "#########", ".........", ".#######.", ".#.#.#.#.", ".#.#.#.#.", ".#.#.#.#.", ".#.#.#.#.", ".#######.");

        private final String[] picture;

        Tool(String... picture) {
            this.picture = picture;
        }

        /** Whether it stays in the hand until another's picked. */
        private boolean isHeld() {
            return ordinal() <= PICK.ordinal();
        }

        private Component title() {
            return Component.translatable("gui.reikocars.badge.tool." + name().toLowerCase(Locale.ROOT));
        }
    }

    private static char first = Ink.CHROME;
    private static char second = Ink.of(net.minecraft.world.item.DyeColor.BLUE);

    private final InteractionHand hand;
    private final Canvas canvas;
    private String name;
    private Stamps stamps;
    private Tool tool = Tool.PEN;
    private int brush = 1;
    /** What's to be stamped, as it is on its sheet, or null: then it's {@link #tool}'s turn. */
    @Nullable
    private Stamp stamp;
    private int picked = -1;
    private boolean flipped;
    private int scale = 2;
    /** The button that's drawing, or -1; where it was last, and where it went down. */
    private int drawing = -1;
    private int lastX;
    private int lastY;
    private int fromX;
    private int fromY;
    private int cell;
    private int left;
    private int top;
    private int wide;
    private EditBox nameBox;
    @Nullable
    private Component status;
    private int statusColor;
    private boolean cancelled;

    private BadgeScreen(InteractionHand hand, @Nullable Badge badge) {
        super(Component.translatable("gui.reikocars.badge.title"));
        this.hand = hand;
        this.canvas = new Canvas(badge == null ? "" : badge.art());
        this.name = badge == null ? "" : badge.name();
    }

    public static void open(InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getItemInHand(hand).getItem() instanceof BadgeItem) {
            minecraft.setScreen(new BadgeScreen(hand, BadgeItem.of(minecraft.player.getItemInHand(hand))));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        if (stamps == null) {
            stamps = Stamps.read();
        }
        cell = width >= 352 && height >= 240 ? 7 : 6;
        wide = GRID_X + cell * Badge.SIZE + 6 + RIGHT_WIDTH + 6;
        left = (width - wide) / 2;
        top = (height - height()) / 2;
        int y = top + GRID_Y + cell * Badge.SIZE + 6;
        int grid = cell * Badge.SIZE;
        nameBox = addRenderableWidget(new EditBox(font, left + GRID_X, y, grid, 16, Component.translatable("gui.reikocars.badge.name")));
        nameBox.setMaxLength(Badge.LONGEST_NAME);
        nameBox.setHint(Component.translatable("gui.reikocars.badge.name").withStyle(ChatFormatting.DARK_GRAY));
        nameBox.setValue(name);
        nameBox.setResponder(text -> name = text);
        int third = (RIGHT_WIDTH - 4) / 3;
        int x = right();
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.badge.copy"), button -> copy()).bounds(x, y, third, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.badge.copy.about"))).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.badge.paste"), button -> paste()).bounds(x + third + 2, y, third, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.badge.paste.about"))).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(x + 2 * third + 4, y, third, 16).build());
    }

    private int height() {
        return HEIGHT + (cell - 6) * Badge.SIZE;
    }

    private int right() {
        return left + GRID_X + cell * Badge.SIZE + 6;
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        name = nameBox.getValue();
        super.resize(minecraft, width, height);
    }

    private Badge badge() {
        return new Badge(name, canvas.art());
    }

    /** Kept whether it's closed with the button or with Escape. */
    @Override
    public void removed() {
        if (!cancelled && minecraft.player != null && minecraft.player.getItemInHand(hand).getItem() instanceof BadgeItem) {
            Badge now = badge();
            Badge was = BadgeItem.of(minecraft.player.getItemInHand(hand));
            if (!now.equals(was) && !(was == null && now.isBlank())) {
                PacketDistributor.sendToServer(new BadgeDesignPayload(hand == InteractionHand.MAIN_HAND, now));
            }
        }
        super.removed();
    }

    @Override
    public void tick() {
        super.tick();
        if (minecraft.player == null || !(minecraft.player.getItemInHand(hand).getItem() instanceof BadgeItem)) {
            cancelled = true;
            onClose(); // it's gone out of their hand
        }
    }

    private void copy() {
        if (badge().isBlank()) {
            say("gui.reikocars.badge.nothing", RED);
            return;
        }
        minecraft.keyboardHandler.setClipboard(badge().code());
        say("gui.reikocars.badge.copied", GREEN);
    }

    private void paste() {
        Badge read = Badge.read(minecraft.keyboardHandler.getClipboard());
        if (read == null) {
            say("gui.reikocars.badge.not_a_code", RED);
            return;
        }
        canvas.begin();
        canvas.replace(read);
        nameBox.setValue(read.name());
        say("gui.reikocars.badge.pasted", GREEN);
    }

    private void say(String key, int color) {
        status = Component.translatable(key);
        statusColor = color;
    }

    // ---- the mouse ----

    private int cellX(double x) {
        return Mth.floor((x - left - GRID_X) / cell);
    }

    private int cellY(double y) {
        return Mth.floor((y - top - GRID_Y) / cell);
    }

    /** The stamp as it'd go on now: flipped, and as big as it's been made. */
    @Nullable
    private Stamp inHand() {
        return stamp == null ? null : (flipped ? stamp.flipped() : stamp).scaled(SCALES[scale]);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) {
            return true;
        }
        setFocused(null); // letters go on the badge again, not in its name
        int gx = cellX(x);
        int gy = cellY(y);
        if (Canvas.inside(gx, gy)) {
            press(gx, gy, button);
            return true;
        }
        Tool on = toolAt(x, y);
        if (on != null) {
            click();
            take(on);
            return true;
        }
        int color = swatchAt(x, y);
        if (color >= 0) {
            click();
            if (button == 1) {
                second = Ink.of(color);
            } else {
                first = Ink.of(color);
                if (tool == Tool.ERASE) {
                    tool = Tool.PEN;
                }
            }
            return true;
        }
        int icon = iconAt(x, y);
        if (icon >= 0 && icon < stamps.shapes.size() + stamps.emblems.size()) {
            click();
            if (icon < stamps.shapes.size()) {
                canvas.begin();
                canvas.clear();
                canvas.stamp(stamps.shapes.get(icon), 0, 0, button == 1 ? first : second, button == 1 ? second : first);
            } else {
                stamp = stamps.emblems.get(icon - stamps.shapes.size());
                picked = icon;
                flipped = button == 1;
                scale = 2;
            }
            return true;
        }
        return false;
    }

    private void press(int x, int y, int button) {
        if (button == 2) {
            pick(x, y, false);
            return;
        }
        if (button > 2) {
            return;
        }
        char ink = button == 1 ? second : first;
        Stamp held = inHand();
        if (held != null) {
            canvas.begin();
            canvas.stamp(held, x - held.width() / 2, y - held.height() / 2, ink, ink);
            return;
        }
        if (tool == Tool.PICK) {
            pick(x, y, button == 1);
            return;
        }
        canvas.begin();
        if (tool == Tool.FILL) {
            canvas.fill(x, y, ink);
            return;
        }
        drawing = button;
        lastX = fromX = x;
        lastY = fromY = y;
        if (tool != Tool.LINE) {
            canvas.dab(x, y, brush, tool == Tool.ERASE ? Badge.CLEAR : ink);
        }
    }

    private void pick(int x, int y, boolean other) {
        char ink = canvas.at(x, y);
        if (ink != Badge.CLEAR) {
            if (other) {
                second = ink;
            } else {
                first = ink;
            }
            tool = tool == Tool.PICK ? Tool.PEN : tool;
        }
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
        if (drawing == button) {
            int gx = cellX(x);
            int gy = cellY(y);
            if (tool != Tool.LINE) {
                canvas.line(lastX, lastY, gx, gy, brush, tool == Tool.ERASE ? Badge.CLEAR : button == 1 ? second : first);
            }
            lastX = gx;
            lastY = gy;
            return true;
        }
        return super.mouseDragged(x, y, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (drawing == button) {
            if (tool == Tool.LINE) {
                canvas.line(fromX, fromY, cellX(x), cellY(y), brush, button == 1 ? second : first);
            }
            drawing = -1;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double up) {
        if (up != 0.0) {
            int by = up > 0.0 ? 1 : -1;
            if (stamp != null) {
                scale = Math.clamp(scale + by, 0, SCALES.length - 1);
            } else {
                brush = Math.clamp(brush + by, 1, 5);
            }
            return true;
        }
        return super.mouseScrolled(x, y, across, up);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!nameBox.isFocused() && hasControlDown()) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_Z) {
                return hasShiftDown() ? canvas.redo() : canvas.undo();
            } else if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_Y) {
                return canvas.redo();
            } else if (isCopy(key)) {
                copy();
                return true;
            } else if (isPaste(key)) {
                paste();
                return true;
            }
        }
        if (nameBox.isFocused() && (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || key == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER)) {
            setFocused(null);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    /** A letter's picked up, to be stamped. */
    @Override
    public boolean charTyped(char c, int modifiers) {
        if (nameBox.isFocused()) {
            return super.charTyped(c, modifiers);
        }
        Stamp letter = stamps.letter(c);
        if (letter == null) {
            return false;
        }
        if (picked != -2) {
            scale = 2;
        }
        stamp = letter;
        picked = -2;
        flipped = false;
        return true;
    }

    private void take(Tool taken) {
        if (taken.isHeld()) {
            tool = taken;
            stamp = null;
            picked = -1;
            return;
        }
        switch (taken) {
            case LETTERS -> say("gui.reikocars.badge.type", LABEL);
            case FLIP -> flipped = !flipped;
            case MIRROR -> canvas.mirrored = !canvas.mirrored;
            case UNDO -> canvas.undo();
            case REDO -> canvas.redo();
            default -> {
                canvas.begin();
                canvas.clear();
            }
        }
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- where things are ----

    private int toolY(Tool tool) {
        return top + GRID_Y + tool.ordinal() * TOOL;
    }

    @Nullable
    private Tool toolAt(double x, double y) {
        int row = Mth.floor((y - top - GRID_Y) / TOOL);
        return x >= left + TOOLS_X && x < left + TOOLS_X + TOOL && row >= 0 && row < Tool.values().length ? Tool.values()[row] : null;
    }

    private int swatchAt(double x, double y) {
        int column = Mth.floor((x - right()) / SWATCH);
        int row = Mth.floor((y - top - GRID_Y) / SWATCH);
        return column >= 0 && column < 10 && row >= 0 && row < 2 ? row * 10 + column : -1;
    }

    private int iconsY() {
        return top + GRID_Y + 2 * SWATCH + 6;
    }

    private int iconAt(double x, double y) {
        int column = Mth.floor((x - right() - 2) / ICON);
        int row = Mth.floor((y - iconsY()) / ICON);
        return column >= 0 && column < Stamp.COLUMNS && row >= 0 && row < 5 ? row * Stamp.COLUMNS + column : -1;
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, wide, height());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, title, left + GRID_X, top + 6, LABEL, false);
        if (status != null) {
            graphics.drawString(font, status, left + GRID_X, top + height() - 13, statusColor, false);
        } else {
            graphics.drawString(font, Component.translatable("gui.reikocars.badge.hint"), left + GRID_X, top + height() - 13, 0xFF6B6B6B, false);
        }
        drawTools(graphics, mouseX, mouseY);
        drawGrid(graphics, mouseX, mouseY);
        drawPalette(graphics, mouseX, mouseY);
        drawLooks(graphics);
        tooltip(graphics, mouseX, mouseY);
    }

    private void drawTools(GuiGraphics graphics, int mouseX, int mouseY) {
        for (Tool each : Tool.values()) {
            int x = left + TOOLS_X;
            int y = toolY(each);
            boolean on = each == tool && stamp == null || each == Tool.MIRROR && canvas.mirrored || each == Tool.FLIP && flipped && stamp != null
                    || each == Tool.LETTERS && picked == -2;
            boolean over = toolAt(mouseX, mouseY) == each;
            graphics.fill(x, y, x + TOOL - 1, y + TOOL - 1, on ? 0xFF3C6EA8 : over ? 0xFFDCE6F2 : 0xFFB4B4B4);
            graphics.renderOutline(x, y, TOOL - 1, TOOL - 1, 0xFF6B6B6B);
            for (int row = 0; row < 9; row++) {
                for (int column = 0; column < 9; column++) {
                    if (each.picture[row].charAt(column) == '#') {
                        graphics.fill(x + 3 + column, y + 3 + row, x + 4 + column, y + 4 + row, on ? 0xFFFFFFFF : 0xFF303030);
                    }
                }
            }
        }
    }

    private void drawGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = left + GRID_X;
        int y0 = top + GRID_Y;
        int side = cell * Badge.SIZE;
        graphics.fill(x0 - 1, y0 - 1, x0 + side + 1, y0 + side + 1, 0xFF373737);
        for (int y = 0; y < Badge.SIZE; y++) {
            for (int x = 0; x < Badge.SIZE; x++) {
                char ink = canvas.at(x, y);
                cell(graphics, x, y, ink == Badge.CLEAR ? (x + y) % 2 == 0 ? 0xFF7E8894 : 0xFF747E8A : 0xFF000000 | Ink.rgb(ink));
                if (Ink.isMetal(ink)) {
                    // A glint, so metal doesn't look like enamel.
                    graphics.fill(x0 + x * cell, y0 + y * cell, x0 + (x + 1) * cell - 1, y0 + y * cell + 2, 0x60FFFFFF);
                }
            }
        }
        int middle = x0 + side / 2;
        graphics.fill(middle, y0, middle + 1, y0 + side, canvas.mirrored ? 0xC0FFD34A : 0x30FFFFFF);
        int gx = cellX(mouseX);
        int gy = cellY(mouseY);
        if (!Canvas.inside(gx, gy) && drawing < 0) {
            return;
        }
        // What the next click would do.
        Canvas next = new Canvas(canvas.art());
        next.mirrored = canvas.mirrored;
        char ink = drawing == 1 ? second : first;
        Stamp held = inHand();
        if (held != null) {
            next.stamp(held, gx - held.width() / 2, gy - held.height() / 2, ink, ink);
        } else if (tool == Tool.LINE && drawing >= 0) {
            next.line(fromX, fromY, gx, gy, brush, ink);
        } else if (tool == Tool.PEN || tool == Tool.LINE) {
            next.dab(gx, gy, brush, ink);
        } else {
            graphics.renderOutline(x0 + gx * cell - 1, y0 + gy * cell - 1, cell + 2, cell + 2, 0xFFFFFFFF);
            return;
        }
        for (int y = 0; y < Badge.SIZE; y++) {
            for (int x = 0; x < Badge.SIZE; x++) {
                if (next.at(x, y) != canvas.at(x, y)) {
                    cell(graphics, x, y, 0xD0000000 | Ink.rgb(next.at(x, y)));
                }
            }
        }
    }

    private void cell(GuiGraphics graphics, int x, int y, int color) {
        int x0 = left + GRID_X + x * cell;
        int y0 = top + GRID_Y + y * cell;
        graphics.fill(x0, y0, x0 + cell, y0 + cell, color);
    }

    private void drawPalette(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = right();
        int y0 = top + GRID_Y;
        for (int i = 0; i < Ink.COUNT; i++) {
            char ink = Ink.of(i);
            int x = x0 + i % 10 * SWATCH;
            int y = y0 + i / 10 * SWATCH;
            graphics.fill(x, y, x + SWATCH - 1, y + SWATCH - 1, ink == first ? 0xFFFFFFFF : ink == second ? 0xFF000000 : 0xFF8B8B8B);
            graphics.fill(x + 1, y + 1, x + SWATCH - 2, y + SWATCH - 2, 0xFF000000 | Ink.rgb(ink));
            if (Ink.isMetal(ink)) {
                graphics.fill(x + 1, y + 1, x + SWATCH - 2, y + 4, 0x70FFFFFF);
                graphics.fill(x + 1, y + 7, x + SWATCH - 2, y + 8, 0x60000000);
            }
            if (ink == first || ink == second) {
                graphics.drawString(font, ink == first ? "1" : "2", x + 4, y + 2, ink == first ? 0xFFFFFFFF : 0xFFE0E0E0, true);
            }
        }
        int over = iconAt(mouseX, mouseY);
        for (int i = 0; i < stamps.shapes.size() + stamps.emblems.size(); i++) {
            int x = x0 + 2 + i % Stamp.COLUMNS * ICON;
            int y = iconsY() + i / Stamp.COLUMNS * ICON;
            boolean on = i == picked;
            graphics.fill(x, y, x + ICON - 1, y + ICON - 1, on ? 0xFF3C6EA8 : i == over ? 0xFFA9B6C6 : 0xFF8B8B8B);
            Stamp picture = i < stamps.shapes.size() ? null : stamps.emblems.get(i - stamps.shapes.size());
            if (picture != null) { // an emblem's 16 pixels at most: as it is, but for its edges
                for (int py = 0; py < picture.height(); py++) {
                    for (int px = 0; px < picture.width(); px++) {
                        if (picture.at(px, py) != 0) {
                            float at = (ICON - 3.0F) / 16.0F;
                            float px0 = x + 7.5F + (px - picture.width() / 2.0F) * at;
                            float py0 = y + 7.5F + (py - picture.height() / 2.0F) * at;
                            graphics.fill(Math.round(px0), Math.round(py0), Math.round(px0 + at), Math.round(py0 + at), 0xFFFFFFFF);
                        }
                    }
                }
            } else {
                graphics.blit(Stamps.SHEET, x + 1, y + 1, 13, 13, i % Stamp.COLUMNS * Stamp.CELL, i / Stamp.COLUMNS * Stamp.CELL, Stamp.CELL, Stamp.CELL,
                        Stamp.CELL * Stamp.COLUMNS, Stamp.CELL * 5);
            }
        }
    }

    /** The badge on a grille, on a wheel and on a plate. */
    private void drawLooks(GuiGraphics graphics) {
        Badge badge = badge();
        int x = right();
        int y = iconsY() + 5 * ICON + 3;
        int tall = Math.min(42, top + GRID_Y + cell * Badge.SIZE - y);
        int each = RIGHT_WIDTH / 3;
        for (int i = 0; i < 3; i++) {
            graphics.fill(x + i * each, y, x + (i + 1) * each - 2, y + tall, i == 0 ? 0xFF15181C : 0xFF9AA3AD);
        }
        for (int bar = 0; bar < tall; bar += 5) {
            graphics.fill(x, y + bar, x + each - 2, y + bar + 2, 0xFF4B535C);
        }
        int size = tall - 6;
        picture(graphics, BadgeArt.bare(badge), x + (each - 2 - size) / 2, y + 3, size);
        int wheel = tall - 4;
        disc(graphics, x + each + (each - 2) / 2, y + tall / 2, wheel / 2, 0xFF1B1D20);
        disc(graphics, x + each + (each - 2) / 2, y + tall / 2, wheel / 2 - 3, 0xFFC4CCD4);
        int cap = tall * 5 / 9;
        picture(graphics, BadgeArt.cap(badge), x + each + (each - 2 - cap) / 2, y + (tall - cap) / 2, cap);
        int plateX = x + 2 * each + 1;
        int plateY = y + tall / 2 - 8;
        graphics.fill(plateX, plateY, plateX + each - 4, plateY + 17, 0xFF2B2E33);
        graphics.fill(plateX + 1, plateY + 1, plateX + each - 5, plateY + 16, 0xFFEDEFE9);
        picture(graphics, BadgeArt.bare(badge), plateX + 2, plateY + 3, 11);
        graphics.pose().pushPose();
        graphics.pose().translate(plateX + 15.0F, plateY + 4.0F, 0.0F);
        graphics.pose().scale(0.62F, 1.15F, 1.0F);
        graphics.drawString(font, "ABC 12", 0, 0, 0xFF1E2A6E, false);
        graphics.pose().popPose();
    }

    private static void disc(GuiGraphics graphics, int cx, int cy, int radius, int color) {
        for (int y = -radius; y < radius; y++) {
            int half = (int) Math.round(Math.sqrt(radius * radius - (y + 0.5) * (y + 0.5)));
            graphics.fill(cx - half, cy + y, cx + half, cy + y + 1, color);
        }
    }

    private static void picture(GuiGraphics graphics, net.minecraft.resources.ResourceLocation id, int x, int y, int size) {
        graphics.blit(id, x, y, size, size, 0.0F, 0.0F, 1, 1, 1, 1);
    }

    private void tooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        Tool on = toolAt(mouseX, mouseY);
        int color = swatchAt(mouseX, mouseY);
        int icon = iconAt(mouseX, mouseY);
        if (on != null) {
            lines.add(on.title());
            lines.add(Component.translatable("gui.reikocars.badge.tool." + on.name().toLowerCase(Locale.ROOT) + ".about").withStyle(ChatFormatting.GRAY));
        } else if (color >= 0) {
            lines.add(Ink.name(Ink.of(color)));
            lines.add(Component.translatable("gui.reikocars.badge.ink.about").withStyle(ChatFormatting.GRAY));
        } else if (icon >= 0 && icon < stamps.shapes.size()) {
            lines.add(Component.translatable("badge.reikocars.shape." + Stamp.SHAPES[icon]));
            lines.add(Component.translatable("gui.reikocars.badge.shape.about").withStyle(ChatFormatting.GRAY));
        } else if (icon >= 0 && icon < stamps.shapes.size() + stamps.emblems.size()) {
            lines.add(Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[icon - stamps.shapes.size()]));
            lines.add(Component.translatable("gui.reikocars.badge.emblem.about").withStyle(ChatFormatting.GRAY));
        }
        if (!lines.isEmpty()) {
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }
}
