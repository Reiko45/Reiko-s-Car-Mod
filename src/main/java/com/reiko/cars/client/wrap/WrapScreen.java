package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.Ink;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.network.WrapDesignPayload;
import com.reiko.cars.network.WrapPlacePayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.wrap.Motif;
import com.reiko.cars.wrap.Pattern;
import com.reiko.cars.wrap.Picture;
import com.reiko.cars.wrap.Sketch;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.Wrap;
import com.reiko.cars.wrap.WrapItem;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * The Wrap Designer: a car, big, to draw on with the mouse: all round it, or straight from one side with every pixel of that side to be seen.
 * Its tools are down the left; its colors, emblems, words and patterns on the right. The left button draws in the first color and the right
 * one in the second. It's kept however the screen's closed.
 */
public final class WrapScreen extends Screen {
    private static final int EDGE = 4;
    private static final int TOOL = 16;
    private static final int TOOLS = 2 * TOOL + 1;
    private static final int RIGHT = 112;
    private static final int TAB = 13;
    private static final int SWATCH_X = 14;
    private static final int SWATCH_Y = 12;
    private static final int SWATCHES = 8;
    private static final int TRACK = 64;
    private static final int SIZE_TRACK = 92;
    private static final int ICON = 14;
    private static final int ICON_Y = 13;
    private static final int PATTERN_X = 28;
    private static final int PATTERN_Y = 14;
    private static final int LABEL = 0xFF404040;
    private static final int GOOD = 0xFFB9F5C0;
    private static final int BAD = 0xFFFFB4AB;
    private static final int ON = 0xFF3C6EA8;
    private static final int BIGGEST_BRUSH = 16;
    private static final int SMALLEST_STAMP = 5;
    private static final int BIGGEST_STAMP = 96;
    private static final ResourceLocation PATTERNS = ReikoCars.id("dynamic/wrap/patterns.png");

    private enum Tool {
        PEN("........#", ".......#.", "......#..", ".....#...", "....#....", "...#.....", ".##......", ".##......", "#........"),
        ERASE("....####.", "...#...#.", "..#...#..", ".#...#...", "#####....", "#...#....", "#..#.....", "###......", "........."),
        LINE("#........", "##.......", "..#......", "...#.....", "....#....", ".....#...", "......#..", ".......##", "........#"),
        FILL("...#.....", "..#.#....", ".#...#...", "#.....#..", "#######.#", ".#####..#", "..###...#", "...#....#", "........."),
        BOX(".........", "#########", "#.......#", "#.......#", "#.......#", "#.......#", "#.......#", "#########", "........."),
        OVAL("..#####..", ".#.....#.", "#.......#", "#.......#", "#.......#", "#.......#", "#.......#", ".#.....#.", "..#####.."),
        SPRAY("#.#..##..", ".#.#####.", "#.#..##..", "....####.", "...######", "...######", "...######", "...######", "...######"),
        PICK("......##.", ".....####", "....####.", "...#.##..", "..#.#.#..", ".#.#.....", "#.#......", "##.......", "........."),
        MOVE("....#....", "...###...", "....#....", ".#..#..#.", "#########", ".#..#..#.", "....#....", "...###...", "....#...."),
        TURN("..####.#.", ".#....##.", "#....###.", "#........", "#........", "#.......#", ".#.....#.", "..#####..", "........."),
        FLIP("....#....", "..#.#.#..", ".##.#.##.", "###.#.###", ".##.#.##.", "..#.#.#..", "....#....", "....#....", "........."),
        BOTH("#...#...#", "##..#..##", "###.#.###", "###.#.###", "##..#..##", "#...#...#", "....#....", "....#....", "........."),
        UNDO("..#......", ".##......", "#######..", ".##....#.", "..#.....#", "........#", ".......#.", "...####..", "........."),
        REDO("......#..", "......##.", "..#######", ".#....##.", "#.....#..", "#........", ".#.......", "..####...", "........."),
        GRID("#########", "#...#...#", "#...#...#", "#...#...#", "#########", "#...#...#", "#...#...#", "#...#...#", "#########"),
        CLEAR("...###...", "#########", ".........", ".#######.", ".#.#.#.#.", ".#.#.#.#.", ".#.#.#.#.", ".#.#.#.#.", ".#######.");

        private static final Tool[] ALL = values();
        private final String[] picture;

        Tool(String... picture) {
            this.picture = picture;
        }

        /** Whether it stays in the hand until another's picked. */
        private boolean isHeld() {
            return ordinal() <= MOVE.ordinal();
        }

        /** Whether it's drawn from where the button goes down to where it comes up. */
        private boolean isShape() {
            return this == LINE || this == BOX || this == OVAL;
        }

        private Component title() {
            return Component.translatable("gui.reikocars.wrap.tool." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** What the mouse has hold of. */
    private enum Hold {
        NOTHING, DRAW, CAR, HUE, COLORFUL, BRIGHT, SIZE
    }

    /** What's to be stamped, if anything. */
    private enum Held {
        NOTHING, EMBLEM, WORD, PICTURE
    }

    /** A pixel of the wrap, or a place past the edge of one of its views. */
    private record At(View view, int x, int y) {
    }

    private static int first = 15;
    private static int second = 1;
    private static boolean grid = true;

    private final InteractionHand hand;
    @Nullable
    private final CarEntity beside;
    private final Showroom cars;
    private final Sketch sketch;
    /** The sketch as it'd be if the button went down now. */
    private final Sketch shown;
    /** What was opened or pasted, and by whom: while nothing's changed on it, it's still theirs. */
    private Wrap opened;
    private String name;
    @Nullable
    private WrapLook.Trial trial;
    private final Random random = new Random();

    private Tool tool = Tool.PEN;
    private boolean filled = true;
    private int brush = 3;
    private Held held = Held.NOTHING;
    private int emblem = -1;
    private String word = "";
    @Nullable
    private Picture picture;
    private int stampSize = 28;
    private int quarters;
    private boolean flipped;

    /** Straight from which side the car's seen, or null: then it's turned any way. */
    @Nullable
    private View facing;
    private float yaw = -128.0F;
    private float pitch = 20.0F;
    private float zoom = 1.0F;
    private float panX;
    private float panY;

    private Hold hold = Hold.NOTHING;
    private int button;
    @Nullable
    private At from;
    @Nullable
    private At was;
    private double wasX;
    private double wasY;
    @Nullable
    private Sketch before;

    private float hue;
    private float colorful;
    private float bright;

    private int left;
    private int top;
    private int wide;
    private int tall;
    private Stamps stamps;
    private EditBox nameBox;
    private EditBox wordBox;
    private EditBox hexBox;
    private Button putOn;
    private Button finishButton;
    private boolean typing = true;
    @Nullable
    private Component status;
    private int statusColor;
    private long statusUntil;
    private boolean cancelled;
    @Nullable
    private DynamicTexture patterns;
    private long patternColors = -1L;

    private WrapScreen(InteractionHand hand, Wrap wrap, @Nullable CarEntity beside) {
        super(Component.translatable("gui.reikocars.wrap.title"));
        this.hand = hand;
        this.beside = beside;
        this.cars = new Showroom(beside);
        this.sketch = new Sketch(wrap);
        this.shown = sketch.copy();
        this.opened = wrap;
        this.name = wrap.name;
        take(first);
    }

    /** Opens it for the wraps in {@code hand}, with {@code car} to see it on if that isn't null (and if they're blank, starting from the one it has on). */
    public static void open(InteractionHand hand, @Nullable CarEntity car) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.getItemInHand(hand).getItem() instanceof WrapItem)) {
            return;
        }
        Wrap wrap = WrapItem.of(minecraft.player.getItemInHand(hand));
        CarEntity on = car != null && WrapItem.takes(car.carType()) ? car : null;
        if (wrap == null) {
            wrap = on != null && on.canManage(minecraft.player) ? on.wrap() : Wrap.BLANK;
        }
        minecraft.setScreen(new WrapScreen(hand, wrap, on));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- where things are ----

    @Override
    protected void init() {
        if (stamps == null) {
            stamps = Stamps.read();
        }
        wide = Math.min(width - 4, 800);
        tall = Math.min(height - 4, 460);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
        int y = top + tall - EDGE - 15;
        int each = wide < 400 ? 32 : 40;
        int put = wide < 400 ? 40 : 52;
        int x = right() - 4 - put;
        putOn = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wrap.put_on"), press -> putOn()).bounds(x, y, put, 15).build());
        x -= each + 2;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), press -> onClose()).bounds(x, y, each, 15).build());
        x -= each + 2;
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.badge.paste"), press -> paste()).bounds(x, y, each, 15)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wrap.paste.about"))).build());
        x -= each + 2;
        addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.badge.copy"), press -> copy()).bounds(x, y, each, 15)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wrap.copy.about"))).build());
        nameBox = addRenderableWidget(new EditBox(font, left + EDGE, y, x - 3 - left - EDGE, 15, Component.translatable("gui.reikocars.wrap.name")));
        nameBox.setMaxLength(Wrap.LONGEST_NAME);
        nameBox.setHint(Component.translatable("gui.reikocars.wrap.name").withStyle(ChatFormatting.DARK_GRAY));
        nameBox.setValue(name);
        nameBox.setResponder(text -> name = text);

        hexBox = addRenderableWidget(new EditBox(font, right() + TRACK + 3, slidersY() + 14, RIGHT - TRACK - 3, 12, Component.translatable("gui.reikocars.paint_booth.hex")));
        hexBox.setMaxLength(7);
        hexBox.setFilter(text -> text.matches("#?[0-9a-fA-F]*"));
        hexBox.setResponder(text -> {
            String digits = text.startsWith("#") ? text.substring(1) : text;
            if (typing && digits.length() == 6 && first != Wrap.CLEAR) {
                sketch.begin();
                sketch.recolor(first, Integer.parseInt(digits, 16));
                mix(first);
            }
        });
        wordBox = addRenderableWidget(new EditBox(font, right(), wordY(), RIGHT, 13, Component.translatable("gui.reikocars.wrap.word")));
        wordBox.setMaxLength(32);
        wordBox.setHint(Component.translatable("gui.reikocars.wrap.word").withStyle(ChatFormatting.DARK_GRAY));
        wordBox.setValue(word);
        wordBox.setResponder(text -> {
            word = text;
            pickUp(text.isBlank() ? Held.NOTHING : Held.WORD);
        });
        finishButton = addRenderableWidget(Button.builder(Component.empty(), press -> {
            sketch.begin();
            sketch.setFinish(Wrap.FINISHES.get((Wrap.FINISHES.indexOf(sketch.finish()) + (hasShiftDown() ? Wrap.FINISHES.size() - 1 : 1)) % Wrap.FINISHES.size()));
        }).bounds(right(), patternsY() + 4 * PATTERN_Y + 2, RIGHT, 15).tooltip(Tooltip.create(Component.translatable("gui.reikocars.wrap.finish.about"))).build());
        showHex();
        refresh();
    }

    private int right() {
        return left + wide - EDGE - RIGHT;
    }

    private int carLeft() {
        return left + EDGE + TOOLS + 3;
    }

    private int carTop() {
        return top + EDGE + TAB + 2;
    }

    private int carRight() {
        return right() - 4;
    }

    private int carBottom() {
        return top + tall - EDGE - 15 - 3;
    }

    private int slidersY() {
        return top + EDGE + 4 * SWATCH_Y + 3;
    }

    private int sizeY() {
        return slidersY() + 29;
    }

    private int iconsY() {
        return sizeY() + 11;
    }

    private int wordY() {
        return iconsY() + 3 * ICON_Y + 2;
    }

    private int patternsY() {
        return wordY() + 16;
    }

    private boolean isOnCar(double x, double y) {
        return x >= carLeft() && x < carRight() && y >= carTop() && y < carBottom();
    }

    @Nullable
    private Tool toolAt(double x, double y) {
        int column = Mth.floor((x - left - EDGE) / TOOL);
        int row = Mth.floor((y - top - EDGE) / TOOL);
        return column >= 0 && column < 2 && row >= 0 && row * 2 + column < Tool.ALL.length ? Tool.ALL[row * 2 + column] : null;
    }

    /** Which tab's there: 0 for all round it, 1 on for each of the sides, or -1. */
    private int tabAt(double x, double y) {
        if (y < top + EDGE || y >= top + EDGE + TAB) {
            return -1;
        }
        int at = carLeft();
        for (int i = 0; i <= View.ALL.length; i++) {
            int across = font.width(tabTitle(i)) + tabRoom();
            if (x >= at && x < at + across) {
                return i;
            }
            at += across + 1;
        }
        return -1;
    }

    private int tabRoom() {
        return wide < 400 ? 4 : 8;
    }

    private static Component tabTitle(int tab) {
        return tab == 0 ? Component.translatable("gui.reikocars.wrap.view.round") : View.ALL[tab - 1].title();
    }

    /** Which color's there: its number, 0 for none at all; or -1. */
    private int swatchAt(double x, double y) {
        int column = Mth.floor((x - right()) / SWATCH_X);
        int row = Mth.floor((y - top - EDGE) / SWATCH_Y);
        return column >= 0 && column < SWATCHES && row >= 0 && row < 4 ? (row * SWATCHES + column + 1) % (Wrap.COLORS + 1) : -1;
    }

    private int emblemAt(double x, double y) {
        int column = Mth.floor((x - right()) / ICON);
        int row = Mth.floor((y - iconsY()) / ICON_Y);
        return column >= 0 && column < 8 && row >= 0 && row < 3 ? row * 8 + column : -1;
    }

    @Nullable
    private Pattern patternAt(double x, double y) {
        int column = Mth.floor((x - right()) / PATTERN_X);
        int row = Mth.floor((y - patternsY()) / PATTERN_Y);
        return column >= 0 && column < 4 && row >= 0 && row < 4 ? Pattern.ALL[row * 4 + column] : null;
    }

    private Hold sliderAt(double x, double y) {
        int row = Mth.floor((y - slidersY()) / 9);
        if (x >= right() - 1 && x < right() + TRACK + 1 && row >= 0 && row < 3) {
            return new Hold[] {Hold.HUE, Hold.COLORFUL, Hold.BRIGHT}[row];
        }
        return x >= right() - 1 && x < right() + SIZE_TRACK + 1 && y >= sizeY() && y < sizeY() + 9 ? Hold.SIZE : Hold.NOTHING;
    }

    /** Whether it's the arrow back or on in the row of cars: -1 or 1, or 0 for neither. */
    private int stepAt(double x, double y) {
        if (y < carTop() + 2 || y >= carTop() + 14) {
            return 0;
        }
        return x >= carRight() - 14 && x < carRight() - 2 ? 1 : x >= carRight() - 126 && x < carRight() - 114 ? -1 : 0;
    }

    // ---- keeping it ----

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        name = nameBox.getValue();
        super.resize(minecraft, width, height);
    }

    private Wrap wrap() {
        Wrap now = sketch.wrap(name, "");
        // (Whoever only gives a friend's a name, or passes it on, didn't draw it.)
        return opened.author.isEmpty() || !java.util.Arrays.equals(now.pixels(), opened.pixels()) ? now : now.by(opened.author);
    }

    /** Sends what's drawn, if it's not what's on the wraps in their hand already. */
    private void send() {
        if (minecraft.player != null && minecraft.player.getItemInHand(hand).getItem() instanceof WrapItem) {
            Wrap now = wrap();
            Wrap was = WrapItem.of(minecraft.player.getItemInHand(hand));
            if (was == null ? !now.isBlank() : !now.equals(was)) {
                PacketDistributor.sendToServer(new WrapDesignPayload(hand == InteractionHand.MAIN_HAND, now));
            }
        }
    }

    /** Kept whether it's closed with the button or with Escape. */
    @Override
    public void removed() {
        if (!cancelled) {
            send();
            cancelled = true;
        }
        if (patterns != null) {
            minecraft.getTextureManager().release(PATTERNS);
            patterns = null;
        }
        super.removed();
    }

    @Override
    public void tick() {
        super.tick();
        if (minecraft.player == null || !(minecraft.player.getItemInHand(hand).getItem() instanceof WrapItem)) {
            cancelled = true;
            onClose(); // it's gone out of their hand
            return;
        }
        refresh();
    }

    private void refresh() {
        Component no = minecraft.player == null || beside == null || beside.isRemoved() || beside.distanceToSqr(minecraft.player) > WrapItem.REACH * WrapItem.REACH
                ? Component.translatable("gui.reikocars.wrap.put_on.none") : WrapItem.refusal(minecraft.player, beside);
        putOn.active = no == null;
        putOn.setTooltip(Tooltip.create(no != null ? no : Component.translatable("gui.reikocars.wrap.put_on.about", beside.getName())));
        finishButton.setMessage(Component.translatable("gui.reikocars.wrap.finish", sketch.finish().displayName()));
    }

    private void putOn() {
        if (sketch.isBlank()) {
            say("gui.reikocars.badge.nothing", BAD);
        } else if (beside != null) {
            onClose(); // (which sends it)
            PacketDistributor.sendToServer(new WrapPlacePayload(beside.getId(), false, hand == InteractionHand.MAIN_HAND));
        }
    }

    private void copy() {
        if (sketch.isBlank()) {
            say("gui.reikocars.badge.nothing", BAD);
            return;
        }
        Wrap wrap = wrap();
        String code = (wrap.author.isEmpty() && minecraft.player != null ? wrap.by(minecraft.player.getGameProfile().getName()) : wrap).code();
        minecraft.keyboardHandler.setClipboard(code);
        say(Component.translatable("gui.reikocars.wrap.copied", code.length()), GOOD);
    }

    private void paste() {
        String text = minecraft.keyboardHandler.getClipboard();
        Wrap read = Wrap.read(text);
        Badge badge = read == null ? Badge.read(text) : null;
        if (badge != null) {
            String art = badge.art();
            Picture of = Picture.of(Badge.SIZE, Badge.SIZE, (x, y) -> {
                char ink = art.charAt(y * Badge.SIZE + x);
                return ink == Badge.CLEAR ? 0 : 0xFF000000 | Ink.rgb(ink);
            });
            stamp(of);
            return;
        }
        if (read == null) {
            say("gui.reikocars.wrap.not_a_code", BAD);
            return;
        }
        sketch.begin();
        sketch.replace(read);
        opened = read;
        nameBox.setValue(read.name);
        take(first);
        refresh();
        say(read.author.isEmpty() ? Component.translatable("gui.reikocars.badge.pasted") : Component.translatable("gui.reikocars.wrap.pasted_by", read.title(), read.author), GOOD);
    }

    private void say(String key, int color) {
        say(Component.translatable(key), color);
    }

    private void say(Component text, int color) {
        status = text;
        statusColor = color;
        statusUntil = Util.getMillis() + 6000;
    }

    // ---- pictures ----

    /** A picture dropped on the window: it's picked up as a stamp. */
    @Override
    public void onFilesDrop(List<Path> files) {
        for (Path file : files) {
            Picture read = read(file);
            if (read != null) {
                stamp(read);
                return;
            }
        }
        say("gui.reikocars.wrap.not_a_picture", BAD);
    }

    private void stamp(@Nullable Picture of) {
        if (of == null) {
            say("gui.reikocars.badge.nothing", BAD);
            return;
        }
        sketch.begin();
        of.lend(sketch);
        take(first);
        picture = of;
        pickUp(Held.PICTURE);
        stampSize = 48;
        say("gui.reikocars.wrap.picture", GOOD);
    }

    @Nullable
    private static Picture read(Path file) {
        ByteBuffer in = null;
        try {
            if (Files.size(file) > 32_000_000L) {
                return null;
            }
            byte[] bytes = Files.readAllBytes(file);
            in = MemoryUtil.memAlloc(bytes.length);
            in.put(bytes).flip();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer width = stack.mallocInt(1);
                IntBuffer height = stack.mallocInt(1);
                IntBuffer channels = stack.mallocInt(1);
                if (!STBImage.stbi_info_from_memory(in, width, height, channels) || (long) width.get(0) * height.get(0) > 50_000_000L) {
                    return null;
                }
                ByteBuffer pixels = STBImage.stbi_load_from_memory(in, width, height, channels, 4);
                if (pixels == null) {
                    return null;
                }
                try {
                    int wide = width.get(0);
                    return Picture.of(wide, height.get(0), (x, y) -> {
                        int at = (y * wide + x) * 4;
                        return (pixels.get(at + 3) & 255) << 24 | (pixels.get(at) & 255) << 16 | (pixels.get(at + 1) & 255) << 8 | pixels.get(at + 2) & 255;
                    });
                } finally {
                    STBImage.stbi_image_free(pixels);
                }
            }
        } catch (IOException e) {
            return null;
        } finally {
            MemoryUtil.memFree(in);
        }
    }

    // ---- colors ----

    /** Takes color {@code number} in hand as the first one. */
    private void take(int number) {
        first = number;
        mix(number);
        showHex();
    }

    /** Puts the sliders where color {@code number} is. */
    private void mix(int number) {
        if (number != Wrap.CLEAR) {
            int rgb = sketch.color(number);
            float[] hsv = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
            hue = hsv[1] <= 0.0F ? hue : hsv[0];
            colorful = hsv[1];
            bright = hsv[2];
        }
    }

    private void showHex() {
        if (hexBox != null && !hexBox.isFocused()) {
            typing = false;
            hexBox.setValue(first == Wrap.CLEAR ? "" : Paint.hex(sketch.color(first)));
            typing = true;
        }
    }

    private int rgb(int number) {
        return 0xFF000000 | sketch.color(number);
    }

    // ---- what's in the hand ----

    private void pickUp(Held what) {
        held = what;
        if (what != Held.EMBLEM) {
            emblem = -1;
        }
        quarters = 0;
        flipped = false;
        if (what == Held.WORD) {
            stampSize = Math.min(stampSize, 48);
        }
    }

    /** What'd be stamped now, in color {@code number}; or null if it's a tool's turn. */
    @Nullable
    private Motif motif(int number) {
        return switch (held) {
            case NOTHING -> null;
            case PICTURE -> picture == null ? null : picture.motif(sketch, stampSize, quarters, flipped);
            case EMBLEM -> {
                Stamp stamp = stamps.emblems.get(emblem);
                yield Motif.of(Motif.sized(flipped ? stamp.flipped() : stamp, (float) stampSize / Math.max(stamp.width(), stamp.height())), number, quarters);
            }
            case WORD -> {
                List<Stamp> letters = new ArrayList<>();
                for (char c : word.strip().toCharArray()) {
                    letters.add(stamps.letter(c));
                }
                Stamp all = Motif.word(letters);
                yield Motif.of(Motif.sized(flipped ? all.flipped() : all, stampSize / 8.0F), number, quarters);
            }
        };
    }

    private void size(int by) {
        if (held != Held.NOTHING) {
            stampSize = Math.clamp(stampSize + by * Math.max(1, stampSize / 12), SMALLEST_STAMP, BIGGEST_STAMP);
        } else {
            brush = Math.clamp(brush + by, 1, BIGGEST_BRUSH);
        }
    }

    private void take(Tool taken) {
        if (taken.isHeld()) {
            if ((taken == Tool.BOX || taken == Tool.OVAL) && tool == taken && held == Held.NOTHING) {
                filled = !filled;
            }
            tool = taken;
            pickUp(Held.NOTHING);
            return;
        }
        switch (taken) {
            case TURN -> quarters = quarters + 1 & 3;
            case FLIP -> flipped = !flipped;
            case BOTH -> sketch.bothSides = !sketch.bothSides;
            case UNDO -> undo(false);
            case REDO -> undo(true);
            case GRID -> grid = !grid;
            default -> {
                sketch.begin();
                sketch.clear(hasShiftDown() ? null : facing);
            }
        }
    }

    private boolean undo(boolean redo) {
        boolean any = hold == Hold.NOTHING && (redo ? sketch.redo() : sketch.undo());
        if (any) {
            take(first);
            refresh();
        }
        return any;
    }

    private void face(@Nullable View view) {
        facing = view;
        zoom = 1.0F;
        panX = panY = 0.0F;
    }

    // ---- where the mouse is on the car ----

    /** Where {@code view}'s corners are on the screen: left, top, right and bottom; or null if the car hasn't been drawn yet. */
    private float @Nullable [] area(View view) {
        if (trial == null || trial.map == null) {
            return null;
        }
        Vector3f from = onScreen(trial.map.bounds().place(view, 0.0F, 0.0F));
        Vector3f to = onScreen(trial.map.bounds().place(view, 1.0F, 1.0F));
        return new float[] {from.x, from.y, to.x, to.y};
    }

    /** From the pixels a car's made in to the screen. */
    private Vector3f onScreen(Vector3f place) {
        return trial.pose.transformPosition(-place.x / 16.0F, 1.5F - place.y / 16.0F, place.z / 16.0F, new Vector3f());
    }

    /** The wrap's pixel under the mouse. Straight from a side it may be past that side's edge; or null if there's none. */
    @Nullable
    private At at(double x, double y) {
        if (trial == null || trial.map == null) {
            return null;
        }
        if (facing != null) {
            float[] area = area(facing);
            return new At(facing, Mth.floor((x - area[0]) / (area[2] - area[0]) * facing.width), Mth.floor((y - area[1]) / (area[3] - area[1]) * facing.height));
        }
        Matrix4f back = trial.pose.invert(new Matrix4f());
        Vector3f eye = back.transformPosition(new Vector3f((float) x, (float) y, 10000.0F));
        Vector3f way = back.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F));
        WrapMap.Hit hit = trial.map.hit(eye, way);
        if (hit == null) {
            return null;
        }
        int on = hit.index() - hit.view().start();
        return new At(hit.view(), on % hit.view().width, on / hit.view().width);
    }

    /** Whether a press at {@code at} draws there, and doesn't turn the car. */
    private static boolean isThere(@Nullable At at) {
        return at != null && at.view.has(at.x, at.y);
    }

    private boolean isTurning() {
        return getFocused() == null && InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_SPACE);
    }

    // ---- the mouse ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (stepAt(x, y) != 0) {
            click();
            step(stepAt(x, y));
            return true;
        }
        if (super.mouseClicked(x, y, button)) {
            return true;
        }
        setFocused(null);
        showHex();
        if (isOnCar(x, y)) {
            press(x, y, button);
            return true;
        }
        Tool on = toolAt(x, y);
        if (on != null) {
            click();
            take(on);
            return true;
        }
        int tab = tabAt(x, y);
        if (tab >= 0) {
            click();
            face(tab == 0 ? null : View.ALL[tab - 1]);
            return true;
        }
        int swatch = swatchAt(x, y);
        if (swatch >= 0) {
            click();
            if (button == 1) {
                second = swatch;
            } else {
                take(swatch);
                tool = tool == Tool.ERASE ? Tool.PEN : tool;
            }
            return true;
        }
        Hold slider = sliderAt(x, y);
        if (slider != Hold.NOTHING && (slider == Hold.SIZE || first != Wrap.CLEAR)) {
            hold = slider;
            this.button = button;
            if (slider != Hold.SIZE) {
                sketch.begin();
            }
            slide(x);
            return true;
        }
        int icon = emblemAt(x, y);
        if (icon >= 0 && icon < stamps.emblems.size()) {
            click();
            pickUp(Held.EMBLEM);
            emblem = icon;
            flipped = button == 1;
            return true;
        }
        Pattern pattern = patternAt(x, y);
        if (pattern != null) {
            click();
            sketch.begin();
            // The other button has the colors the other way round.
            sketch.pattern(pattern, hasShiftDown() ? facing : null, button == 1 ? second : first, button == 1 ? first : second);
            return true;
        }
        return false;
    }

    private void step(int by) {
        cars.step(by);
        trial = null;
    }

    private void press(double x, double y, int button) {
        At at = at(x, y);
        wasX = x;
        wasY = y;
        this.button = button;
        if (button >= 2 || isTurning() || !isThere(at)) {
            hold = Hold.CAR;
            return;
        }
        if (tool == Tool.PICK && held == Held.NOTHING || hasAltDown()) {
            int number = sketch.at(at.view, at.x, at.y);
            if (button == 1) {
                second = number;
            } else {
                take(number);
            }
            tool = tool == Tool.PICK && !hasAltDown() ? Tool.PEN : tool;
            return;
        }
        sketch.begin();
        int number = button == 1 ? second : first;
        Motif motif = motif(number);
        if (motif != null) {
            stamp(sketch, motif, at);
            return;
        }
        if (tool == Tool.FILL) {
            sketch.fill(at.view, at.x, at.y, number);
            return;
        }
        hold = Hold.DRAW;
        from = was = at;
        before = tool == Tool.MOVE ? sketch.copy() : null;
        dab(sketch, at, number);
    }

    private void stamp(Sketch on, Motif motif, At at) {
        on.stamp(motif, at.view, at.x - motif.width() / 2, at.y - motif.height() / 2, held != Held.EMBLEM);
    }

    /** What the pen, the eraser and the spray do at one place; or nothing, for the others. */
    private void dab(Sketch on, At at, int number) {
        switch (tool) {
            case PEN -> on.dab(at.view, at.x, at.y, brush, number);
            case ERASE -> on.dab(at.view, at.x, at.y, brush, Wrap.CLEAR);
            case SPRAY -> on.spray(at.view, at.x, at.y, brush * 2 + 1, number, random);
            default -> {
            }
        }
    }

    private void shape(Sketch on, At from, At to, int number) {
        switch (tool) {
            case LINE -> on.line(from.view, from.x, from.y, to.x, to.y, brush, number);
            case BOX -> on.box(from.view, from.x, from.y, to.x, to.y, filled, brush, number);
            case OVAL -> on.oval(from.view, from.x, from.y, to.x, to.y, filled, brush, number);
            default -> {
            }
        }
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
        if (hold == Hold.NOTHING || button != this.button) {
            return super.mouseDragged(x, y, button, dragX, dragY);
        }
        switch (hold) {
            case CAR -> {
                if (facing != null || hasShiftDown()) {
                    panX += (float) (x - wasX);
                    panY += (float) (y - wasY);
                } else {
                    yaw = Mth.wrapDegrees(yaw - (float) (x - wasX) * 0.8F);
                    pitch = Mth.clamp(pitch + (float) (y - wasY) * 0.6F, -30.0F, 89.0F);
                }
            }
            case DRAW -> draw(x, y);
            default -> slide(x);
        }
        wasX = x;
        wasY = y;
        return true;
    }

    /** Goes on drawing, from where the mouse was to where it is now. */
    private void draw(double x, double y) {
        int number = button == 1 ? second : first;
        if (tool == Tool.MOVE) {
            At to = at(x, y);
            if (to != null && to.view == from.view) {
                sketch.copyFrom(before);
                sketch.slide(from.view, to.x - from.x, to.y - from.y);
            }
            return;
        }
        if (tool.isShape()) {
            At to = at(x, y);
            was = to != null && to.view == from.view ? to : was;
            return;
        }
        // Round a car's corners it goes a little at a time, to find what's under it.
        int steps = facing != null ? 1 : Math.clamp(Mth.ceil(Math.max(Math.abs(x - wasX), Math.abs(y - wasY)) / 2.0), 1, 60);
        for (int i = 1; i <= steps; i++) {
            At to = at(Mth.lerp((double) i / steps, wasX, x), Mth.lerp((double) i / steps, wasY, y));
            if (to == null || to.equals(was)) {
                was = to;
                continue;
            }
            boolean near = was != null && was.view == to.view && (facing != null || Math.abs(was.x - to.x) + Math.abs(was.y - to.y) < 10);
            if (tool == Tool.SPRAY || !near) {
                dab(sketch, to, number);
            } else {
                sketch.line(to.view, was.x, was.y, to.x, to.y, brush, tool == Tool.ERASE ? Wrap.CLEAR : number);
            }
            was = to;
        }
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (hold != Hold.NOTHING && button == this.button) {
            if (hold == Hold.DRAW && tool.isShape()) {
                draw(x, y);
                shape(sketch, from, was, button == 1 ? second : first);
            }
            if (hold != Hold.SIZE) {
                showHex();
            }
            hold = Hold.NOTHING;
            before = null;
            return true;
        }
        return super.mouseReleased(x, y, button);
    }

    /** Moves the slider that's held to the mouse. */
    private void slide(double x) {
        float to = (float) Mth.clamp((x - right()) / (hold == Hold.SIZE ? SIZE_TRACK : TRACK), 0.0, 1.0);
        switch (hold) {
            case HUE -> hue = Math.min(to, 0.9999F);
            case COLORFUL -> colorful = to;
            case BRIGHT -> bright = to;
            default -> {
                if (held != Held.NOTHING) {
                    stampSize = Math.round(Mth.lerp(to, SMALLEST_STAMP, BIGGEST_STAMP));
                } else {
                    brush = Math.round(Mth.lerp(to, 1.0F, BIGGEST_BRUSH));
                }
                return;
            }
        }
        sketch.recolor(first, Mth.hsvToRgb(hue, colorful, bright));
        showHex();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double across, double up) {
        double by = up != 0.0 ? up : across; // (a Mac turns it sideways while Shift's held)
        if (by == 0.0) {
            return super.mouseScrolled(x, y, across, up);
        }
        if (stepAt(x, y) != 0 || y < carTop() + 14 && y >= carTop() && x >= carRight() - 126 && x < carRight()) {
            step(by > 0.0 ? -1 : 1);
        } else if (hasShiftDown() || !isOnCar(x, y)) {
            size(by > 0.0 ? 1 : -1);
        } else {
            float old = zoom;
            zoom = Mth.clamp(zoom * (float) Math.pow(1.18, by), 0.6F, 24.0F);
            // What's under the mouse stays under it.
            float mx = (float) x - middleX();
            float my = (float) y - middleY();
            panX = mx - (mx - panX) * zoom / old;
            panY = my - (my - panY) * zoom / old;
            if (zoom <= 1.0F) {
                panX = panY = 0.0F;
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        boolean writing = getFocused() instanceof EditBox;
        if (writing && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            setFocused(null);
            showHex();
            return true;
        }
        if (!writing) {
            if (hasControlDown()) {
                if (key == GLFW.GLFW_KEY_Z) {
                    return undo(hasShiftDown());
                } else if (key == GLFW.GLFW_KEY_Y) {
                    return undo(true);
                } else if (isCopy(key)) {
                    copy();
                    return true;
                } else if (isPaste(key)) {
                    paste();
                    return true;
                }
            }
            switch (key) {
                case GLFW.GLFW_KEY_SPACE -> {
                    setFocused(null); // (it'd press whichever button was clicked last)
                    return true;
                }
                case GLFW.GLFW_KEY_LEFT_BRACKET -> size(-1);
                case GLFW.GLFW_KEY_RIGHT_BRACKET -> size(1);
                case GLFW.GLFW_KEY_R -> quarters = quarters + (hasShiftDown() ? 3 : 1) & 3;
                case GLFW.GLFW_KEY_F -> flipped = !flipped;
                case GLFW.GLFW_KEY_X -> {
                    int was = second;
                    second = first;
                    take(was);
                }
                case GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5, GLFW.GLFW_KEY_6 -> face(
                        key == GLFW.GLFW_KEY_1 ? null : View.ALL[key - GLFW.GLFW_KEY_2]);
                default -> {
                    return super.keyPressed(key, scan, modifiers);
                }
            }
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, wide, tall);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        preview(mouseX, mouseY);
        drawTabs(graphics, mouseX, mouseY);
        graphics.fill(carLeft() - 1, carTop() - 1, carRight() + 1, carBottom() + 1, 0xFF373737);
        graphics.fillGradient(carLeft(), carTop(), carRight(), carBottom(), 0xFF93A4B4, 0xFF56636F);
        graphics.enableScissor(carLeft(), carTop(), carRight(), carBottom());
        drawCar(graphics, partialTick);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        if (facing != null) {
            graphics.drawManaged(() -> drawPixels(graphics, mouseX, mouseY));
        }
        drawChooser(graphics, mouseX, mouseY);
        drawStatus(graphics);
        graphics.pose().popPose();
        graphics.disableScissor();
        drawTools(graphics, mouseX, mouseY);
        drawColors(graphics);
        drawStamps(graphics, mouseX, mouseY);
        tooltip(graphics, mouseX, mouseY);
    }

    /** Puts what the next click would do on {@link #shown}. */
    private void preview(int mouseX, int mouseY) {
        shown.copyFrom(sketch);
        if (hold == Hold.DRAW && tool.isShape()) {
            shape(shown, from, was, button == 1 ? second : first);
        } else if (hold == Hold.NOTHING && isOnCar(mouseX, mouseY) && stepAt(mouseX, mouseY) == 0 && !isTurning() && !hasAltDown()) {
            At at = at(mouseX, mouseY);
            Motif motif = at == null ? null : motif(first);
            if (motif != null) {
                stamp(shown, motif, at);
            } else if (at != null && (tool == Tool.PEN || tool == Tool.ERASE)) {
                dab(shown, at, first);
            } else if (at != null && tool.isShape()) {
                shown.dab(at.view, at.x, at.y, brush, first);
            }
        }
    }

    private float middleX() {
        return (carLeft() + carRight()) / 2.0F;
    }

    private float middleY() {
        return (carTop() + 14 + carBottom() - 23) / 2.0F; // between the row of cars and the hint
    }

    private void drawCar(GuiGraphics graphics, float partialTick) {
        CarEntity car = cars.car();
        if (car == null) {
            return;
        }
        if (trial == null || trial.car != car) {
            trial = new WrapLook.Trial(car, shown);
        }
        // How big it is, and where its middle is, from its bodywork once that's known.
        float length = car.length();
        float width = car.carType().width;
        float height = car.carType().height;
        float up = height / 2.0F;
        float back = 0.0F;
        if (trial.map != null) {
            WrapMap.Bounds bounds = trial.map.bounds();
            length = (bounds.tail() - bounds.nose()) / 16.0F;
            width = bounds.half() / 8.0F;
            height = (bounds.high() - bounds.low()) / 16.0F;
            up = (bounds.high() + bounds.low()) / 32.0F;
            back = (bounds.tail() + bounds.nose()) / 32.0F;
        }
        float across = facing == null ? Math.max(length, width) * 1.02F : facing == View.FRONT || facing == View.BACK ? width : length;
        float down = facing == null ? up * 2.0F + 0.42F * length : facing == View.TOP ? width : height;
        float scale = zoom * Math.min((carRight() - carLeft() - 16) / across, (carBottom() - carTop() - 43) / down);
        float turned = facing == null ? yaw : switch (facing) {
            case LEFT, TOP -> -90.0F;
            case RIGHT -> 90.0F;
            case FRONT -> 180.0F;
            case BACK -> 0.0F;
        };
        PoseStack pose = graphics.pose();
        graphics.flush();
        pose.pushPose();
        pose.translate(middleX() + panX, middleY() + panY, 0.0F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(facing == null ? -pitch : facing == View.TOP ? -90.0F : 0.0F));
        float yawed = turned * Mth.DEG_TO_RAD;
        pose.translate(-Mth.sin(yawed) * back, -up, Mth.cos(yawed) * back);
        // (However big it is, it mustn't come out through what's drawn over it, or go in behind the screen.)
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.translate(0.0F, 0.0F, 150.0F);
        view.scale(1.0F, 1.0F, Math.min(1.0F, 130.0F / (scale * (length + width))));
        RenderSystem.applyModelViewMatrix();
        Lighting.setupForEntityInInventory();
        WrapLook.trying(trial, () -> {
            minecraft.getEntityRenderDispatcher().getRenderer(car).render(car, turned, 1.0F, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT);
            graphics.flush();
        });
        view.popMatrix();
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Over a side of the car: the wrap's pixels there, faintly where there's no bodywork for them, and a grid once they're big enough. */
    private void drawPixels(GuiGraphics graphics, int mouseX, int mouseY) {
        float[] area = area(facing);
        if (area == null) {
            return;
        }
        float cell = (area[2] - area[0]) / facing.width;
        float cellY = (area[3] - area[1]) / facing.height;
        for (int y = 0; y < facing.height; y++) {
            int y0 = Math.round(area[1] + y * cellY);
            int y1 = Math.round(area[1] + (y + 1) * cellY);
            if (y1 < carTop() || y0 > carBottom()) {
                continue;
            }
            for (int x = 0; x < facing.width; x++) {
                int color = ghost(x, y);
                int start = x;
                while (color != Wrap.CLEAR && x + 1 < facing.width && ghost(x + 1, y) == color) {
                    x++;
                }
                if (color != Wrap.CLEAR) {
                    graphics.fill(Math.round(area[0] + start * cell), y0, Math.round(area[0] + (x + 1) * cell), y1, 0x58000000 | sketch.color(color));
                }
            }
        }
        int x0 = Math.round(area[0]);
        int y0 = Math.round(area[1]);
        int x1 = Math.round(area[2]);
        int y1 = Math.round(area[3]);
        if (grid) {
            for (int x = 1; x < facing.width; x++) {
                if (x % 8 == 0 || Math.min(cell, cellY) >= 3.5F) {
                    int at = Math.round(area[0] + x * cell);
                    graphics.fill(at, y0, at + 1, y1, x % 8 == 0 ? 0x38FFFFFF : 0x16FFFFFF);
                }
            }
            for (int y = 1; y < facing.height; y++) {
                if (y % 8 == 0 || Math.min(cell, cellY) >= 3.5F) {
                    int at = Math.round(area[1] + y * cellY);
                    graphics.fill(x0, at, x1, at + 1, y % 8 == 0 ? 0x38FFFFFF : 0x16FFFFFF);
                }
            }
        }
        graphics.renderOutline(x0 - 1, y0 - 1, x1 - x0 + 2, y1 - y0 + 2, 0xA0FFFFFF);
        if (sketch.bothSides && facing == View.TOP) {
            graphics.fill(x0, (y0 + y1) / 2, x1, (y0 + y1) / 2 + 1, 0xA0FFD34A);
        } else if (sketch.bothSides && facing.other() == facing) {
            graphics.fill((x0 + x1) / 2, y0, (x0 + x1) / 2 + 1, y1, 0xA0FFD34A);
        }
        At at = at(mouseX, mouseY);
        if (isThere(at) && isOnCar(mouseX, mouseY) && held == Held.NOTHING && hold != Hold.CAR) {
            int wide = tool == Tool.SPRAY ? brush * 2 + 1 : tool == Tool.FILL || tool == Tool.PICK || tool == Tool.MOVE ? 1 : brush;
            int bx = at.x - (wide - 1) / 2;
            int by = at.y - (wide - 1) / 2;
            int left = Math.round(area[0] + bx * cell);
            int top = Math.round(area[1] + by * cellY);
            graphics.renderOutline(left - 1, top - 1, Math.round(area[0] + (bx + wide) * cell) - left + 2, Math.round(area[1] + (by + wide) * cellY) - top + 2, 0xE0FFFFFF);
        }
    }

    /** The color of a pixel that isn't on the car itself; or none. */
    private int ghost(int x, int y) {
        int index = facing.index(x, y);
        return trial.map.has(index) ? Wrap.CLEAR : shown.at(index);
    }

    private void drawChooser(GuiGraphics graphics, int mouseX, int mouseY) {
        int over = stepAt(mouseX, mouseY);
        int x1 = carRight() - 2;
        int x0 = carRight() - 126;
        int y = carTop() + 2;
        graphics.fill(x0, y, x1, y + 12, 0x90101418);
        graphics.drawString(font, "<", x0 + 4, y + 2, over < 0 ? 0xFFFFE08A : 0xFFFFFFFF, false);
        graphics.drawString(font, ">", x1 - 8, y + 2, over > 0 ? 0xFFFFE08A : 0xFFFFFFFF, false);
        String name = font.plainSubstrByWidth(cars.name().getString(), x1 - x0 - 26);
        graphics.drawString(font, name, (x0 + x1 - font.width(name)) / 2, y + 2, cars.isBeside() ? 0xFFB9F5C0 : 0xFFE8EDF2, false);
    }

    private void drawStatus(GuiGraphics graphics) {
        boolean said = status != null && Util.getMillis() < statusUntil;
        Component line = said ? status : Component.translatable("gui.reikocars.wrap.hint." + (held != Held.NOTHING ? "stamp" : facing == null ? "round" : "flat"));
        int room = carRight() - carLeft() - 8;
        var lines = font.split(line, room);
        int y = carBottom() - 2 - lines.size() * 10;
        graphics.fill(carLeft(), y - 2, carRight(), carBottom(), 0x70101418);
        for (var each : lines) {
            graphics.drawString(font, each, carLeft() + 4, y, said ? statusColor : 0xFFD5DCE3, false);
            y += 10;
        }
    }

    private void drawTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = carLeft();
        int over = tabAt(mouseX, mouseY);
        for (int i = 0; i <= View.ALL.length; i++) {
            Component title = tabTitle(i);
            int across = font.width(title) + tabRoom();
            boolean on = i == 0 ? facing == null : facing == View.ALL[i - 1];
            graphics.fill(x, top + EDGE, x + across, top + EDGE + TAB, on ? ON : i == over ? 0xFFDCE6F2 : 0xFFB4B4B4);
            graphics.renderOutline(x, top + EDGE, across, TAB, 0xFF6B6B6B);
            graphics.drawString(font, title, x + tabRoom() / 2, top + EDGE + 3, on ? 0xFFFFFFFF : LABEL, false);
            x += across + 1;
        }
    }

    private void drawTools(GuiGraphics graphics, int mouseX, int mouseY) {
        Tool over = toolAt(mouseX, mouseY);
        for (Tool each : Tool.ALL) {
            int x = left + EDGE + each.ordinal() % 2 * TOOL;
            int y = top + EDGE + each.ordinal() / 2 * TOOL;
            boolean on = each == tool && held == Held.NOTHING || each == Tool.BOTH && sketch.bothSides || each == Tool.GRID && grid
                    || each == Tool.FLIP && flipped && held != Held.NOTHING;
            graphics.fill(x, y, x + TOOL - 1, y + TOOL - 1, on ? ON : over == each ? 0xFFDCE6F2 : 0xFFB4B4B4);
            graphics.renderOutline(x, y, TOOL - 1, TOOL - 1, 0xFF6B6B6B);
            boolean full = filled && (each == Tool.BOX || each == Tool.OVAL);
            for (int row = 0; row < 9; row++) {
                String line = each.picture[row];
                for (int column = 0; column < 9; column++) {
                    if (line.charAt(column) == '#' || full && line.indexOf('#') >= 0 && column > line.indexOf('#') && column < line.lastIndexOf('#')) {
                        graphics.fill(x + 3 + column, y + 3 + row, x + 4 + column, y + 4 + row, on ? 0xFFFFFFFF : 0xFF303030);
                    }
                }
            }
        }
    }

    private void drawColors(GuiGraphics graphics) {
        for (int i = 0; i <= Wrap.COLORS; i++) {
            int number = (i + 1) % (Wrap.COLORS + 1);
            int x = right() + i % SWATCHES * SWATCH_X;
            int y = top + EDGE + i / SWATCHES * SWATCH_Y;
            graphics.fill(x, y, x + SWATCH_X - 1, y + SWATCH_Y - 1, number == first ? 0xFFFFFFFF : number == second ? 0xFF000000 : 0xFF8B8B8B);
            swatch(graphics, number, x + 1, y + 1, SWATCH_X - 3, SWATCH_Y - 3);
            if (number == first || number == second) {
                graphics.drawString(font, number == first ? "1" : "2", x + 4, y + 2, 0xFFFFFFFF, true);
            }
        }
        int x = right();
        int y = slidersY();
        for (int i = 0; i < TRACK; i++) {
            float at = (float) i / TRACK;
            graphics.fill(x + i, y, x + i + 1, y + 7, 0xFF000000 | Mth.hsvToRgb(at, 1.0F, 1.0F));
            graphics.fill(x + i, y + 9, x + i + 1, y + 16, 0xFF000000 | Mth.hsvToRgb(hue, at, Math.max(bright, 0.25F)));
            graphics.fill(x + i, y + 18, x + i + 1, y + 25, 0xFF000000 | Mth.hsvToRgb(hue, colorful, at));
        }
        if (first != Wrap.CLEAR) {
            knob(graphics, x + Math.round(hue * TRACK), y);
            knob(graphics, x + Math.round(colorful * TRACK), y + 9);
            knob(graphics, x + Math.round(bright * TRACK), y + 18);
        }
        // The two in hand, big.
        int bx = right() + TRACK + 3;
        graphics.fill(bx + 20, y, bx + 45, y + 12, 0xFF000000);
        swatch(graphics, second, bx + 21, y + 1, 23, 10);
        graphics.fill(bx, y, bx + 29, y + 12, 0xFFFFFFFF);
        swatch(graphics, first, bx + 1, y + 1, 27, 10);

        int sy = sizeY();
        graphics.fill(x, sy + 3, x + SIZE_TRACK, sy + 5, 0xFF6B6B6B);
        float at = held != Held.NOTHING ? (float) (stampSize - SMALLEST_STAMP) / (BIGGEST_STAMP - SMALLEST_STAMP) : (brush - 1.0F) / (BIGGEST_BRUSH - 1);
        knob(graphics, x + Math.round(at * SIZE_TRACK), sy);
        String size = Integer.toString(held != Held.NOTHING ? stampSize : brush);
        graphics.drawString(font, size, right() + RIGHT - font.width(size), sy, LABEL, false);
    }

    /** A color, or for none at all, squares. */
    private void swatch(GuiGraphics graphics, int number, int x, int y, int wide, int high) {
        if (number != Wrap.CLEAR) {
            graphics.fill(x, y, x + wide, y + high, rgb(number));
            return;
        }
        graphics.fill(x, y, x + wide, y + high, 0xFFE6E9EC);
        for (int py = 0; py < high; py += 3) {
            for (int px = py / 3 % 2 * 3; px < wide; px += 6) {
                graphics.fill(x + px, y + py, x + Math.min(wide, px + 3), y + Math.min(high, py + 3), 0xFFA9B2BB);
            }
        }
    }

    private static void knob(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 2, y - 1, x + 2, y + 8, 0xFF202428);
        graphics.fill(x - 1, y, x + 1, y + 7, 0xFFFFFFFF);
    }

    private void drawStamps(GuiGraphics graphics, int mouseX, int mouseY) {
        int over = emblemAt(mouseX, mouseY);
        for (int i = 0; i < stamps.emblems.size(); i++) {
            int x = right() + i % 8 * ICON;
            int y = iconsY() + i / 8 * ICON_Y;
            graphics.fill(x, y, x + ICON - 1, y + ICON_Y - 1, i == emblem ? ON : i == over ? 0xFFA9B6C6 : 0xFF8B8B8B);
            int on = i + Stamp.SHAPES.length;
            graphics.blit(Stamps.SHEET, x + 1, y + 1, 11, 10, on % Stamp.COLUMNS * Stamp.CELL, on / Stamp.COLUMNS * Stamp.CELL, Stamp.CELL, Stamp.CELL,
                    Stamp.CELL * Stamp.COLUMNS, Stamp.CELL * 5);
        }
        drawPatternPictures();
        Pattern pointed = patternAt(mouseX, mouseY);
        for (Pattern pattern : Pattern.ALL) {
            int x = right() + pattern.ordinal() % 4 * PATTERN_X;
            int y = patternsY() + pattern.ordinal() / 4 * PATTERN_Y;
            graphics.fill(x, y, x + PATTERN_X - 1, y + PATTERN_Y - 1, pattern == pointed ? 0xFFFFFFFF : 0xFF6B6B6B);
            graphics.blit(PATTERNS, x + 1, y + 1, PATTERN_X - 3, PATTERN_Y - 3, pattern.ordinal() % 4 * 64, pattern.ordinal() / 4 * 32, 64, 28, 256, 128);
        }
    }

    /** What each pattern looks like on a car's side (or the stripes, on its top) in the two colors in hand, done over when those change. */
    private void drawPatternPictures() {
        int one = first == Wrap.CLEAR ? 0xFFA9B2BB : rgb(first);
        int two = second == Wrap.CLEAR ? 0xFFA9B2BB : rgb(second);
        long now = (long) one << 32 | two & 0xFFFFFFFFL;
        if (patterns != null && now == patternColors) {
            return;
        }
        patternColors = now;
        if (patterns == null) {
            patterns = new DynamicTexture(new NativeImage(256, 128, true));
            minecraft.getTextureManager().register(PATTERNS, patterns);
        }
        for (Pattern pattern : Pattern.ALL) {
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 64; x++) {
                    int is = pattern.at(pattern == Pattern.STRIPES ? View.TOP : View.LEFT, x * 2, y * 2);
                    int color = is == 0 ? 0xFFDDE2E7 : is == 1 ? one : two;
                    patterns.getPixels().setPixelRGBA(pattern.ordinal() % 4 * 64 + x, pattern.ordinal() / 4 * 32 + y,
                            color & 0xFF00FF00 | (color & 255) << 16 | color >> 16 & 255);
                }
            }
        }
        patterns.upload();
    }

    private void tooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hold != Hold.NOTHING) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        Tool on = toolAt(mouseX, mouseY);
        int swatch = swatchAt(mouseX, mouseY);
        int icon = emblemAt(mouseX, mouseY);
        int tab = tabAt(mouseX, mouseY);
        Pattern pattern = patternAt(mouseX, mouseY);
        Hold slider = sliderAt(mouseX, mouseY);
        if (on != null) {
            lines.add(on.title());
            lines.add(Component.translatable("gui.reikocars.wrap.tool." + on.name().toLowerCase(Locale.ROOT) + ".about").withStyle(ChatFormatting.GRAY));
        } else if (tab >= 0) {
            lines.add(Component.translatable("gui.reikocars.wrap.view." + (tab == 0 ? "round" : "side") + ".about"));
        } else if (swatch >= 0) {
            lines.add(swatch == Wrap.CLEAR ? Component.translatable("gui.reikocars.wrap.clear") : Component.literal(Paint.hex(sketch.color(swatch))));
            lines.add(Component.translatable("gui.reikocars.badge.ink.about").withStyle(ChatFormatting.GRAY));
        } else if (slider != Hold.NOTHING) {
            lines.add(Component.translatable("gui.reikocars.wrap.slider." + slider.name().toLowerCase(Locale.ROOT)));
            lines.add(Component.translatable("gui.reikocars.wrap.slider." + (slider == Hold.SIZE ? "size" : "color") + ".about").withStyle(ChatFormatting.GRAY));
        } else if (icon >= 0 && icon < stamps.emblems.size()) {
            lines.add(Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[icon]));
            lines.add(Component.translatable("gui.reikocars.wrap.emblem.about").withStyle(ChatFormatting.GRAY));
        } else if (pattern != null) {
            lines.add(pattern.title());
            lines.add(Component.translatable("gui.reikocars.wrap.pattern.about").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.reikocars.wrap.pattern.about2").withStyle(ChatFormatting.GRAY));
        } else if (stepAt(mouseX, mouseY) != 0) {
            lines.add(Component.translatable("gui.reikocars.wrap.car.about"));
        }
        if (!lines.isEmpty()) {
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    // ---- for taking pictures of it ----

    /** Where pixel (x, y) of {@code view} is on the screen, seen straight from that side. */
    public double[] spot(View view, int x, int y) {
        float[] area = area(view);
        return area == null ? new double[2] : new double[] {Mth.lerp((x + 0.5) / view.width, area[0], area[2]), Mth.lerp((y + 0.5) / view.height, area[1], area[3])};
    }

    /** Has it show {@code wrap} on a car of this sort, from {@code view} or turned to {@code yaw}. */
    public void show(@Nullable Wrap wrap, com.reiko.cars.car.CarType type, @Nullable View view, float yaw) {
        if (wrap != null) {
            sketch.begin();
            sketch.replace(wrap);
            nameBox.setValue(wrap.name);
        }
        cars.show(type);
        trial = null;
        face(view);
        this.yaw = yaw;
    }
}
