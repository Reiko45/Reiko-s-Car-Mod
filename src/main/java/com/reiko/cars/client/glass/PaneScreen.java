package com.reiko.cars.client.glass;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.glass.GlassDesign;
import com.reiko.cars.glass.GlassMenu;
import com.reiko.cars.glass.LampColor;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.PaneArt;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PanePreset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/** The Glass Bench's screen: a window drawn up, tinted, and etched or stained; and then its edge ground by hand. */
public final class PaneScreen extends GlassScreen<PaneDesign> {
    private static final String[] TABS = {"pane", "glass", "etching"};
    private static final int GLASS = 1;
    private static final int ETCHING = 2;
    private static final int PAINT = 0xE6E8EC;
    private static final int CHIP = 9;
    private static final int LETTERS = 16;
    private static PaneDesign last = PanePreset.SUNROOF.design;

    /** What a press on the glass does. */
    private enum Tool {
        BRUSH, BUCKET, LINE, STAMP, TEXT
    }

    private final Stamps stamps = Stamps.read();
    private final List<Stamp> all = new ArrayList<>();
    private Tool tool = Tool.BRUSH;
    private int ink = PaneArt.Ink.FROST.ordinal();
    private int brush = 1;
    private int stamp = Stamp.SHAPES.length;
    /** How big stamps are, in quarters of how they come. */
    private int scale = 4;
    private boolean both;
    private EditBox letters;
    /** What it was when the button went down, and where that was: for a line that isn't let go of yet. */
    private PaneArt before;
    private int fromX;
    private int fromY;

    public PaneScreen(GlassMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, last);
        all.addAll(stamps.shapes);
        all.addAll(stamps.emblems);
    }

    @Override
    protected String[] tabNames() {
        return TABS;
    }

    @Override
    @Nullable
    protected PaneDesign mine(@Nullable GlassDesign design) {
        return design instanceof PaneDesign pane ? pane : null;
    }

    private void edit(Consumer<PaneDesign.Draft> how) {
        PaneDesign.Draft draft = design.draft();
        how.accept(draft);
        change(draft.done());
    }

    @Override
    protected PaneDesign withOutline(Outline outline) {
        PaneDesign.Draft draft = design.draft();
        draft.outline = outline;
        return draft.done();
    }

    // ---- what there is to pick ----

    @Override
    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        switch (tab) {
            case GLASS -> {
                out.add(row("finish", () -> design.finish.displayName(), by -> edit(d -> d.finish = next(PaneDesign.Finish.values(), d.finish, by))));
                out.add(row("tint", () -> design.tint.displayName(), by -> edit(d -> {
                    d.tint = next(LampColor.values(), d.tint, by);
                    d.strength = Math.max(1, d.strength);
                }), () -> design.tint.rgb));
                out.add(row("strength", () -> much(design.strength, PaneDesign.STRONGEST), by -> edit(d -> d.strength += by)));
                out.add(row("dark", () -> much(design.smoke, PaneDesign.DARKEST), by -> edit(d -> d.smoke += by)));
                out.add(row("strip", () -> much(design.strip, PaneDesign.DEEPEST), by -> edit(d -> d.strip += by)));
            }
            case ETCHING -> {
                out.add(row("tool", () -> say("with." + name(tool)), by -> {
                    tool = next(Tool.values(), tool, by);
                    refresh();
                }));
                if (tool == Tool.BRUSH || tool == Tool.LINE) {
                    out.add(row("thick", () -> say("squares", brush), by -> brush = Math.clamp(brush + by, 1, 6)));
                } else if (tool == Tool.STAMP) {
                    out.add(row("stamp", this::stampName, by -> stamp = Math.floorMod(stamp + by, all.size())));
                    out.add(row("scale", () -> say("percent", scale * 25), by -> scale = Math.clamp(scale + by, 1, 8)));
                } else if (tool == Tool.TEXT) {
                    out.add(row("scale", () -> say("percent", scale * 25), by -> scale = Math.clamp(scale + by, 2, 8)));
                }
                if (tool != Tool.BUCKET && tool != Tool.TEXT) {
                    out.add(row("both", () -> yes(both), by -> both = !both));
                }
            }
            default -> {
                out.add(row("start", this::presetName, this::preset));
                out.add(shapeRow());
                out.add(cornersRow());
                out.add(row("wide", () -> say("pixels", design.wide), by -> edit(d -> d.wide += by)));
                out.add(row("tall", () -> say("pixels", design.tall), by -> edit(d -> d.tall += by)));
                out.add(row("dome", () -> much(design.bulge, PaneDesign.ROUNDEST), by -> edit(d -> d.bulge += by)));
                out.add(row("trim", () -> design.trim.displayName(), by -> edit(d -> d.trim = next(PaneDesign.Trim.values(), d.trim, by))));
                out.add(row("opens", () -> yes(design.opens), by -> edit(d -> d.opens = !d.opens)));
            }
        }
        return out;
    }

    private static String name(Enum<?> which) {
        return which.name().toLowerCase(Locale.ROOT);
    }

    private Component stampName() {
        int shapes = Stamp.SHAPES.length;
        return Component.translatable(stamp < shapes ? "badge.reikocars.shape." + Stamp.SHAPES[stamp] : "badge.reikocars.emblem." + Stamp.EMBLEMS[stamp - shapes]);
    }

    @Nullable
    private PanePreset presetNow() {
        return Arrays.stream(PanePreset.values()).filter(preset -> preset.design.equals(design)).findFirst().orElse(null);
    }

    private Component presetName() {
        PanePreset now = presetNow();
        return now == null ? say("own") : now.displayName();
    }

    private void preset(int by) {
        PanePreset[] all = PanePreset.values();
        PanePreset now = presetNow();
        change(now == null ? all[by > 0 ? 0 : all.length - 1].design : next(all, now, by).design);
        corner = -1;
    }

    // ---- the tools ----

    @Override
    protected void init() {
        super.init();
        String was = letters == null ? "" : letters.getValue();
        letters = addRenderableWidget(new EditBox(font, leftPos + ROWS_X, topPos + ROWS_Y + 2 * ROW + 2, ROWS_WIDTH, 14, say("letters")));
        letters.setMaxLength(LETTERS);
        letters.setValue(was);
        letters.setHint(say("letters.hint").copy().withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        refresh();
    }

    @Override
    protected void addTools(int tab) {
        if (tab == 0) {
            shapeTools();
        } else if (tab == ETCHING) {
            tool(ETCHING, "cover", 0, 44, () -> edit(d -> {
                byte[] cells = design.art.copy();
                Arrays.fill(cells, (byte) ink);
                d.art = design.art.with(cells);
            }));
            tool(ETCHING, "flip", 46, 40, () -> edit(d -> d.art = design.art.mirrored()));
            tool(ETCHING, "clear", 88, 44, () -> edit(d -> d.art = null));
            tool(ETCHING, "undo", 134, 46, this::undo);
        }
    }

    @Override
    protected void refresh() {
        super.refresh();
        last = design;
        if (letters != null) {
            letters.visible = phase == Phase.DRAWING && tab == ETCHING && tool == Tool.TEXT;
            if (!letters.visible) {
                letters.setFocused(false);
            }
        }
    }

    @Override
    protected boolean isWriting() {
        return letters != null && letters.visible && letters.isFocused();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        // (So that writing an E doesn't shut the screen.)
        return isWriting() && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE ? letters.keyPressed(key, scan, modifiers) || letters.canConsumeInput() : super.keyPressed(key, scan, modifiers);
    }

    public void take(PaneDesign design) {
        change(design);
    }

    /** Has a stamp ready to put on, for pictures. */
    public void stamp(int which, int ink, int scale) {
        this.tool = Tool.STAMP;
        this.stamp = which;
        this.ink = ink;
        this.scale = scale;
        refresh();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int chip = tab == ETCHING ? chipAt(mouseX, mouseY, CHIP, PaneArt.INKS.length) : -1;
        if (chip >= 0) {
            ink = chip;
            click();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // ---- the board ----

    /** What's there to put on at a press: a stamp, or some letters; or null if it isn't that. */
    @Nullable
    private Stamp ready() {
        if (tool == Tool.STAMP) {
            // (They come 24 across, which is half of the finest glass.)
            Stamp out = all.get(stamp);
            return scale == 4 ? out : out.scaled(scale / 4.0F);
        }
        return tool == Tool.TEXT && letters != null ? written(letters.getValue()) : null;
    }

    @Nullable
    private Stamp written(String text) {
        List<Stamp> parts = new ArrayList<>();
        int width = 0;
        for (char c : text.toCharArray()) {
            Stamp letter = c == ' ' ? null : stamps.letter(c);
            parts.add(letter);
            width += (letter == null ? 3 : letter.width()) + 1;
        }
        if (width <= 1 || parts.stream().allMatch(java.util.Objects::isNull)) {
            return null;
        }
        width--;
        // (Letters are trimmed: the ones that hang down or don't reach up go by how they stand on a line.)
        int height = 8;
        byte[] pixels = new byte[width * height];
        int x = 0;
        for (int i = 0; i < parts.size(); i++) {
            Stamp letter = parts.get(i);
            if (letter == null) {
                x += 4;
                continue;
            }
            char c = text.charAt(i);
            int low = "gjpqy,;_".indexOf(c) >= 0 ? 8 : "'\"^`*".indexOf(c) >= 0 ? letter.height() : "-~=+".indexOf(c) >= 0 ? 5 : 7;
            int top = Math.max(0, low - letter.height());
            for (int j = 0; j < letter.pixels().length; j++) {
                int py = top + j / letter.width();
                if (letter.pixels()[j] != 0 && py < height) {
                    pixels[py * width + x + j % letter.width()] = Stamp.FILL;
                }
            }
            x += letter.width() + 1;
        }
        Stamp out = new Stamp(width, height, pixels);
        return scale == 4 ? out : out.scaled(scale / 4.0F);
    }

    @Override
    protected boolean press(float u, float v, int button, boolean first) {
        if (tab == 0) {
            return pressShape(u, v, button, first);
        }
        if (tab != ETCHING) {
            return false;
        }
        PaneArt art = design.art;
        int x = Mth.floor(u * art.cols);
        int y = Mth.floor(v * art.rows);
        int with = button == 1 ? PaneArt.CLEAR : ink;
        if (first) {
            remember();
            before = art;
            fromX = x;
            fromY = y;
        }
        byte[] cells = tool == Tool.LINE ? before.copy() : art.copy();
        switch (tool) {
            case BRUSH -> dab(cells, x, y, with);
            case LINE -> {
                int steps = Math.max(1, Math.max(Math.abs(x - fromX), Math.abs(y - fromY)));
                for (int i = 0; i <= steps; i++) {
                    dab(cells, Math.round(Mth.lerp((float) i / steps, fromX, x)), Math.round(Mth.lerp((float) i / steps, fromY, y)), with);
                }
            }
            case BUCKET -> {
                if (!first || x < 0 || y < 0 || x >= art.cols || y >= art.rows) {
                    return true;
                }
                flood(cells, art.cols, art.rows, x, y, with);
            }
            default -> {
                Stamp ready = ready();
                if (!first || ready == null) {
                    return true;
                }
                PaneArt.stamp(cells, art.cols, art.rows, ready, x, y, with);
                if (both && tool == Tool.STAMP) {
                    PaneArt.stamp(cells, art.cols, art.rows, ready.flipped(), art.cols - 1 - x, y, with);
                }
            }
        }
        if (!Arrays.equals(cells, art.copy())) {
            PaneDesign.Draft draft = design.draft();
            draft.art = art.with(cells);
            design = draft.done();
        }
        return true;
    }

    private void dab(byte[] cells, int x, int y, int with) {
        int cols = design.art.cols;
        for (int dy = 0; dy < brush; dy++) {
            for (int dx = 0; dx < brush; dx++) {
                int px = x - brush / 2 + dx;
                int py = y - brush / 2 + dy;
                // (A big brush is round.)
                if (brush > 2 && Math.hypot(dx - (brush - 1) / 2.0, dy - (brush - 1) / 2.0) > brush / 2.0 || px < 0 || py < 0 || px >= cols || py >= design.art.rows) {
                    continue;
                }
                cells[py * cols + px] = (byte) with;
                if (both) {
                    cells[py * cols + cols - 1 - px] = (byte) with;
                }
            }
        }
    }

    private static void flood(byte[] cells, int cols, int rows, int x, int y, int with) {
        int was = cells[y * cols + x];
        if (was == with) {
            return;
        }
        ArrayDeque<Integer> todo = new ArrayDeque<>();
        todo.push(y * cols + x);
        while (!todo.isEmpty()) {
            int i = todo.pop();
            if (cells[i] != was) {
                continue;
            }
            cells[i] = (byte) with;
            if (i % cols > 0) {
                todo.push(i - 1);
            }
            if (i % cols < cols - 1) {
                todo.push(i + 1);
            }
            if (i >= cols) {
                todo.push(i - cols);
            }
            if (i < cols * (rows - 1)) {
                todo.push(i + cols);
            }
        }
    }

    /** Something to look at through it: hills and trees on a fine day. */
    private void scene(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        int horizon = y0 + (y1 - y0) * 6 / 10;
        graphics.fillGradient(x0, y0, x1, horizon, 0xFF6FA6DC, 0xFFCFE4F4);
        int seed = 7;
        for (int x = x0; x < x1; x += 6) {
            int hill = Math.round(9.0F + 6.0F * Mth.sin((x - x0) * 0.045F));
            graphics.fill(x, horizon - hill, Math.min(x1, x + 6), horizon, 0xFF7FA68C);
        }
        graphics.fillGradient(x0, horizon, x1, y1, 0xFF7DB256, 0xFF578A3C);
        for (int x = x0 + 5; x < x1 - 10; x += 23) {
            seed = seed * 31 + 11;
            int high = 10 + (seed >>> 5 & 7);
            graphics.fill(x + 5, horizon - 2, x + 8, horizon + 6, 0xFF6B4A2A);
            graphics.fill(x, horizon - high, x + 13, horizon, 0xFF3F7A34);
            graphics.fill(x + 2, horizon - high - 4, x + 11, horizon - high, 0xFF4B8A3E);
        }
    }

    @Override
    protected void drawGlass(GuiGraphics graphics, float x, float y, float width, float height, float partialTick) {
        pane(graphics, x + width / 2.0F, y + height / 2.0F, width / design.wide, 0.0F, 0.0F);
    }

    private void pane(GuiGraphics graphics, float cx, float cy, float scale, float yaw, float pitch) {
        PoseStack pose = graphics.pose();
        graphics.flush();
        pose.pushPose();
        pose.translate(cx, cy, 100.0F);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        Lighting.setupForFlatItems();
        PaneLook.draw(design, Workmanship.SOUND, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, PAINT);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    @Override
    protected void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x0 = leftPos + BOARD_X;
        int y0 = topPos + BOARD_Y;
        scene(graphics, x0, y0, x0 + BOARD_WIDTH, y0 + BOARD_HEIGHT);
        float[] room = room();
        if (design.outline.isValid()) {
            drawGlass(graphics, room[0], room[1], room[2], room[3], partialTick);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 250.0F);
        if (tab == 0) {
            drawCorners(graphics, mouseX, mouseY);
        } else if (tab == ETCHING) {
            drawReady(graphics, mouseX, mouseY, room);
        }
        graphics.pose().popPose();
        if (tab == ETCHING) {
            graphics.disableScissor();
            for (int i = 0; i < PaneArt.INKS.length; i++) {
                chip(graphics, i, CHIP, i == 0 ? 0x9FB8C8 : PaneArt.INKS[i].isStain() ? PaneArt.INKS[i].rgb : LampClock.mix(0x5D7F96, PaneArt.INKS[i].rgb, PaneArt.INKS[i].thick), i == ink);
            }
            graphics.enableScissor(x0, y0, x0 + BOARD_WIDTH, y0 + BOARD_HEIGHT);
        }
    }

    /** What a press would put there. */
    private void drawReady(GuiGraphics graphics, int mouseX, int mouseY, float[] room) {
        PaneArt art = design.art;
        int x = Mth.floor((mouseX - room[0]) / room[2] * art.cols);
        int y = Mth.floor((mouseY - room[1]) / room[3] * art.rows);
        if (!overBoard(mouseX, mouseY) || x < 0 || y < 0 || x >= art.cols || y >= art.rows) {
            return;
        }
        Stamp ready = ready();
        byte[] cells = new byte[art.cols * art.rows];
        if (ready != null) {
            PaneArt.stamp(cells, art.cols, art.rows, ready, x, y, 1);
            if (both && tool == Tool.STAMP) {
                PaneArt.stamp(cells, art.cols, art.rows, ready.flipped(), art.cols - 1 - x, y, 1);
            }
        } else if (tool == Tool.BUCKET) {
            cells[y * art.cols + x] = 1;
        } else if (tool != Tool.TEXT) {
            dab(cells, x, y, 1);
        }
        int color = 0xB0000000 | (ink == 0 ? 0xFFFFFF : PaneArt.INKS[ink].rgb);
        float w = room[2] / art.cols;
        float h = room[3] / art.rows;
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != 0) {
                float px = room[0] + i % art.cols * w;
                float py = room[1] + i / art.cols * h;
                com.reiko.cars.client.machining.Ink.patch(graphics, px, py, px + w, py, px + w, py + h, px, py + h, color);
            }
        }
    }

    @Override
    protected void hover(GuiGraphics graphics, int mouseX, int mouseY) {
        int chip = tab == ETCHING ? chipAt(mouseX, mouseY, CHIP, PaneArt.INKS.length) : -1;
        if (chip >= 0) {
            graphics.renderTooltip(font, PaneArt.INKS[chip].displayName(), mouseX, mouseY);
        }
    }

    // ---- how it'll look ----

    @Override
    protected void drawPreview(GuiGraphics graphics, float cx, float cy, float width, float height, float partialTick) {
        int x0 = Math.round(cx - width / 2.0F);
        int y0 = Math.round(cy - height / 2.0F);
        if (letters != null && letters.visible) {
            y0 += 16;
            cy += 8.0F;
            height -= 16.0F;
        }
        scene(graphics, x0, y0, Math.round(cx + width / 2.0F), Math.round(cy + height / 2.0F));
        if (design.isWhole()) {
            float turn = 24.0F * Mth.sin((ticks + partialTick) * 0.04F);
            pane(graphics, cx, cy, Math.min((width - 24.0F) / design.wide, (height - 14.0F) / design.tall), turn, 12.0F);
        }
    }
}
