package com.reiko.cars.client.sheet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.CustomCarIcons;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.SheetWorkPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.sheet.Handwork;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetBenchBlockEntity;
import com.reiko.cars.sheet.SheetBenchMenu;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import com.reiko.cars.tuning.Livery;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * A Sheet Metal Bench's screen: the panel's pattern laid out flat, to be worked with the mouse, and beside it a car with the panel on, as it is at that
 * moment. Its tools are down the left. Those that are drawn along the metal want a steady pace; the others are laid on from corner to corner, and
 * then there's a needle to stop. With nothing on it, it's where the sheets are picked.
 */
public final class SheetBenchScreen extends ShopScreenBase<SheetBenchMenu> {
    private static final int EDGE = 8;
    private static final int TOP = 18;
    private static final int CELL = 19;
    private static final int LEFT = EDGE + 2 * CELL + 5;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int BAD = 0xFFB3261E;
    private static final int GOLD = 0xFFFFC83D;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int DARK = 0xFF1B1F25;
    private static final int LIT = 0xFF7FD1FF;
    /** How near a car has to be to try the panel on. */
    private static final double NEAR = 12.0;
    /** How long how something came out is up for, in milliseconds. */
    private static final int SHOWN = 2200;
    /** What to try it on without one. */
    private static final List<CarType> FRAMES = List.of(CarType.CRUISER_FRAME, CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.HOT_ROD_FRAME, CarType.HIGHBOY_FRAME,
            CarType.ROADSTER_FRAME, CarType.COMPACT_FRAME, CarType.LOWRIDER_FRAME, CarType.OFF_ROAD_FRAME, CarType.VAN_FRAME, CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME);

    /** What's in the hand: one of the tools, or the hammer that sets right what they did. */
    private enum Hand {
        WHEEL(SheetTool.WHEEL, "...###...", "..#...#..", "..#...#..", "...###...", "#########", "...###...", "..#...#..", "..#...#..", "...###..."),
        BRAKE(SheetTool.BRAKE, ".........", "....#....", "...###...", "..##.##..", ".##...##.", "##.....##", "#.......#", ".........", "#########"),
        BEAD(SheetTool.BEAD, "...###...", "...###...", "....#....", "....#....", "###...###", "...###...", ".........", "...###...", "...###..."),
        SNIPS(SheetTool.SNIPS, "##.....##", ".##...##.", "..##.##..", "...###...", "....#....", "..##.##..", ".#..#..#.", ".#..#..#.", "..##.##.."),
        SCOOP(SheetTool.SCOOP, ".........", "..#######", ".#......#", "#.......#", "#..####.#", "#.#######", "#########", ".........", "........."),
        LOUVERS(SheetTool.LOUVERS, ".#######.", "#########", ".........", ".#######.", "#########", ".........", ".#######.", "#########", "........."),
        FIN(SheetTool.FIN, ".......#.", "......##.", ".....###.", "....####.", "...#####.", "..######.", ".#######.", "#########", "........."),
        RIVETS(SheetTool.RIVETS, ".........", ".##...##.", ".##...##.", ".........", ".........", ".........", ".##...##.", ".##...##.", "........."),
        HAMMER(null, ".#####...", "#######..", ".#####.#.", "...#.....", "...#.....", "...#.....", "...#.....", "...#.....", "...#.....");

        private static final Hand[] ALL = values();
        @Nullable
        private final SheetTool tool;
        private final String[] picture;

        Hand(@Nullable SheetTool tool, String... picture) {
            this.tool = tool;
            this.picture = picture;
        }

        private Component title() {
            return tool == null ? Component.translatable("gui.reikocars.sheet_bench.hammer") : tool.displayName();
        }

        private Component about() {
            return tool == null ? Component.translatable("gui.reikocars.sheet_bench.hammer.about") : tool.about();
        }
    }

    /** What the mouse is in the middle of. */
    private enum Doing {
        NOTHING, DRAWING, LAYING, NEEDLE, TURNING
    }

    /** A car to see the panel on. */
    private record Shown(Component name, CarType type, Build build, int color, Livery livery) {
    }

    // What was last picked, for the next time.
    private static Hand hand = Hand.WHEEL;
    private static final float[] HIGH = new float[SheetTool.values().length];
    private static final float[] WIDE = new float[SheetTool.values().length];
    private static final float[] FADE = new float[SheetTool.values().length];
    private static int round = 3;
    private static boolean both = true;
    private static boolean backward;
    private static boolean painted;
    private static Panel panel = Panel.HOOD;
    private static SheetMetal metal = SheetMetal.STEEL;
    /** How many doors to clamp down together. */
    private static int alike = 2;

    static {
        for (SheetTool tool : SheetTool.values()) {
            HIGH[tool.ordinal()] = tool.height;
            WIDE[tool.ordinal()] = tool.width;
            FADE[tool.ordinal()] = tool == SheetTool.FIN ? 0.4F : 1.0F;
        }
    }

    private final PatternView front = new PatternView(Stroke.FRONT);
    private final PatternView rear = new PatternView(Stroke.REAR);
    private final List<Shown> cars = new ArrayList<>();
    private int car;
    private float yaw = 216.0F;
    /** What the car was last turned to show, so that it's only turned by itself when that changes. */
    @Nullable
    private Panel faces;
    private float zoom = 1.0F;

    private Doing doing = Doing.NOTHING;
    /** Which end of the car the pattern that's being worked on is for. */
    private int end = Stroke.FRONT;
    /** Where the mouse has been over the metal: x, y, and how far it had come, in the pattern's pixels. */
    private final List<float[]> path = new ArrayList<>();
    private float pace;
    private float good;
    private float counted;
    private long began;
    private long lastFrame = Util.getNanos();
    @Nullable
    private SheetSound noise;

    /** What this side's done that the server hasn't said it knows of, and what there was before that. */
    @Nullable
    private PanelShape ahead;
    @Nullable
    private PanelShape before;
    private long aheadUntil;
    /** What's being worked as it would come out, and when that was last worked out. */
    @Nullable
    private PanelShape trying;
    private long tried;
    private int scored = -1;
    private long scoredAt;

    private int canvasWidth;
    private int canvasHeight;
    private Dial height;
    private Dial width;
    private Dial fade;
    private Dial roundness;
    private Button mirror;
    private Button facing;
    private Button undo;
    private Button flatten;
    private Button sign;
    private Button takeOff;
    private Button start;
    private Button paint;
    private Button earlier;
    private Button later;
    private EditBox shop;

    public SheetBenchScreen(SheetBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 320, 230);
        List<CustomCar> near = inventory.player.level().getEntitiesOfClass(CustomCar.class, inventory.player.getBoundingBox().inflate(NEAR), one -> !one.frame().bike);
        near.sort(Comparator.comparingDouble(one -> one.distanceToSqr(inventory.player)));
        near.stream().limit(4).forEach(one -> cars.add(new Shown(one.getDisplayName(), one.carType(), one.build(), one.color(), one.livery())));
        for (CarType type : FRAMES) {
            cars.add(new Shown(Component.translatable("item.reikocars." + type.id()), type, Examples.of(type), 0x2B5FA8, Livery.PLAIN));
        }
    }

    // ---- where things are ----

    @Override
    protected void init() {
        imageWidth = Mth.clamp(width() - 10, 316, 412);
        imageHeight = Mth.clamp(height() - 8, 230, 252);
        super.init();
        canvasWidth = (imageWidth - LEFT - EDGE - 4) * 52 / 100;
        canvasHeight = imageHeight - 137;
        int x = leftPos + EDGE;
        int y = topPos + TOP + canvasHeight + 16;
        int third = (imageWidth - 2 * EDGE - 8) / 3;
        height = addRenderableWidget(new Dial(x, y, third, "height", at -> size(at), () -> tool().lowest, () -> tool().highest, HIGH));
        width = addRenderableWidget(new Dial(x + third + 4, y, third, "width", at -> size(at), () -> tool().narrowest, () -> tool().widest, WIDE));
        fade = addRenderableWidget(new Dial(x + 2 * (third + 4), y, third, "far_end", at -> Math.round(at * 100.0) + "%", () -> 0.0F, () -> 1.0F, FADE));
        roundness = addRenderableWidget(new Dial(x + third + 4, y, third, "round", at -> Math.round(at * 100.0) + "%", () -> 0.0F, () -> 1.0F, null));
        y += 18;
        int quarter = (imageWidth - 2 * EDGE - 12) / 4;
        mirror = addRenderableWidget(Button.builder(Component.empty(), button -> both = !both).bounds(x, y, quarter, 16).build());
        facing = addRenderableWidget(Button.builder(Component.empty(), button -> backward = !backward).bounds(x + quarter + 4, y, quarter, 16).build());
        undo = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sheet_bench.undo"), button -> undo()).bounds(x + 2 * (quarter + 4), y, quarter, 16).build());
        flatten = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sheet_bench.flatten"), button -> send(SheetWorkPayload.FLATTEN, 0))
                .bounds(x + 3 * (quarter + 4), y, quarter, 16).build());
        flatten.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.sheet_bench.flatten.hint")));

        int bottom = topPos + imageHeight - 24;
        String name = shop == null ? menu.shop() : shop.getValue();
        sign = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sheet_bench.sign"), button -> PacketDistributor.sendToServer(SheetWorkPayload.sign(Craft.tidy(shop.getValue()))))
                .bounds(x, bottom, 96, 18).build());
        shop = addRenderableWidget(new EditBox(font, x + 101, bottom + 2, imageWidth - 2 * EDGE - 101 - 91, 14, Component.translatable("gui.reikocars.machine.shop")));
        shop.setMaxLength(Craft.LONGEST);
        shop.setHint(Component.translatable("gui.reikocars.machine.shop.hint").withColor(0xFF7A828C));
        shop.setValue(name);
        takeOff = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.machine.take_off"), button -> send(SheetWorkPayload.TAKE_OFF, 0))
                .bounds(leftPos + imageWidth - EDGE - 86, bottom, 86, 18).build());
        takeOff.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.sheet_bench.take_off.hint")));
        start = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sheet_bench.start"), button -> PacketDistributor.sendToServer(SheetWorkPayload.start(panel, metal, many(panel))))
                .bounds(x, bottom, 140, 18).build());

        int vx = leftPos + viewLeft();
        int vy = topPos + TOP + canvasHeight + 2;
        int vw = imageWidth - EDGE - viewLeft();
        earlier = addRenderableWidget(Button.builder(Component.literal("<"), button -> car = Math.floorMod(car - 1, cars.size())).bounds(vx, vy, 12, 12).build());
        later = addRenderableWidget(Button.builder(Component.literal(">"), button -> car = Math.floorMod(car + 1, cars.size())).bounds(vx + vw - 12, vy, 12, 12).build());
        paint = addRenderableWidget(Button.builder(Component.empty(), button -> painted = !painted).bounds(vx + vw - 58, vy, 44, 12).build());
        paint.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.sheet_bench.paint.hint")));
        refresh();
    }

    private int width() {
        return minecraft.getWindow().getGuiScaledWidth();
    }

    private int height() {
        return minecraft.getWindow().getGuiScaledHeight();
    }

    private int viewLeft() {
        return LEFT + canvasWidth + 4;
    }

    /** Where the pattern for {@code end} is on the screen: left, top, width and height. */
    private int[] pattern(Panel of, int end) {
        int room = canvasHeight - 6;
        if (!of.hasEnds()) {
            int scaled = Math.min((canvasWidth - 6) * of.height, room * of.width);
            int w = scaled / of.height;
            int h = scaled / of.width;
            return new int[] {leftPos + LEFT + (canvasWidth - w) / 2, topPos + TOP + (canvasHeight - h) / 2, w, h};
        }
        int w = canvasWidth - 8;
        int h = Math.min(w * of.height / of.width * 5 / 4, (room - 24) / 2); // (a little taller than it really is: it's a narrow thing to draw on)
        int each = room / 2;
        return new int[] {leftPos + LEFT + 4, topPos + TOP + 3 + (end == Stroke.REAR ? each : 0) + 11, w, h};
    }

    private static int[] ends(Panel of) {
        return of.hasEnds() ? new int[] {Stroke.FRONT, Stroke.REAR} : new int[] {Stroke.FRONT};
    }

    /** Which end's pattern is under the mouse, or 0. */
    private int endAt(Panel of, double x, double y) {
        for (int one : ends(of)) {
            int[] at = pattern(of, one);
            if (x >= at[0] - 2 && x < at[0] + at[2] + 2 && y >= at[1] - 2 && y < at[1] + at[3] + 2) {
                return one;
            }
        }
        return 0;
    }

    /** Where on the pattern the mouse is, in its pixels. */
    private float[] onPattern(Panel of, int end, double x, double y) {
        int[] at = pattern(of, end);
        return new float[] {(float) Mth.clamp((x - at[0]) / at[2], 0.0, 1.0) * of.width, (float) Mth.clamp((y - at[1]) / at[3], 0.0, 1.0) * of.height};
    }

    private boolean isOverView(double x, double y) {
        return x >= leftPos + viewLeft() && x < leftPos + imageWidth - EDGE && y >= topPos + TOP && y < topPos + TOP + canvasHeight;
    }

    // ---- what's on it ----

    @Nullable
    private SheetBenchBlockEntity bench() {
        return minecraft.level != null && minecraft.level.getBlockEntity(menu.pos()) instanceof SheetBenchBlockEntity bench ? bench : null;
    }

    /** What's on it, with what's been done here that the server's yet to say. */
    @Nullable
    private PanelShape shape() {
        SheetBenchBlockEntity bench = bench();
        PanelShape shape = bench == null ? null : bench.shape();
        if (ahead != null && (shape != before || Util.getMillis() > aheadUntil)) {
            ahead = null;
        }
        return ahead != null ? ahead : shape;
    }

    /** How many are clamped down together. */
    private int count() {
        SheetBenchBlockEntity bench = bench();
        return bench == null ? 1 : Math.max(1, bench.count());
    }

    private SheetTool tool() {
        return hand.tool == null ? SheetTool.WHEEL : hand.tool;
    }

    private static String size(double pixels) {
        return String.format(Locale.ROOT, "%.0f cm", pixels * 100.0 / 16.0);
    }

    private static void send(int action, int value) {
        PacketDistributor.sendToServer(SheetWorkPayload.of(action, value));
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    /** How many of a panel would be clamped down. */
    private static int many(Panel of) {
        return Math.min(alike, of.most);
    }

    private boolean hasSheets(SheetMetal of, int count) {
        return minecraft.player.hasInfiniteMaterials() || menu.inventory().countItem(of.item()) >= count;
    }

    /** Why nothing can be done to {@code shape} with what's in the hand, or null. */
    @Nullable
    private Component refusal(PanelShape shape) {
        if (hand.tool != null && shape.isFull()) {
            return Component.translatable("gui.reikocars.sheet_bench.full");
        }
        if (hand.tool != null && hand.tool.isWelded() && !hasSheets(shape.metal, count())) {
            return count() > 1 ? Component.translatable("gui.reikocars.sheet_bench.needs_sheets", count(), shape.metal.item().getDescription()) : Component.translatable("gui.reikocars.sheet_bench.needs_sheet", shape.metal.item().getDescription());
        }
        return null;
    }

    // ---- working it ----

    private void begin(PanelShape shape, int at, double x, double y) {
        end = at;
        path.clear();
        float[] here = onPattern(shape.panel, end, x, y);
        path.add(new float[] {here[0], here[1], 0.0F});
        began = Util.getMillis();
        pace = 0.0F;
        good = 0.0F;
        counted = 0.0F;
        doing = tool().drawn ? Doing.DRAWING : Doing.LAYING;
        if (doing == Doing.DRAWING) {
            SoundEvent sound = tool() == SheetTool.FIN ? ModSounds.ARC.get() : ModSounds.SHEET_ROLL.get();
            noise = SheetSound.start(sound, menu.pos(), tool() == SheetTool.BEAD ? 1.25F : tool() == SheetTool.BRAKE ? 0.85F : 1.0F);
        }
    }

    /** Brings what's being drawn up to where the mouse is now, {@code seconds} after it last was. */
    private void advance(PanelShape shape, float seconds) {
        if (posing) {
            return;
        }
        double x = minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        double y = minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
        reach(shape, onPattern(shape.panel, end, x, y), seconds);
    }

    /** Takes what's being drawn or laid to {@code here}. */
    private void reach(PanelShape shape, float[] here, float seconds) {
        if (doing == Doing.LAYING) {
            if (path.size() > 1) {
                path.removeLast();
            }
            path.add(new float[] {here[0], here[1], 0.0F});
            return;
        }
        float[] last = path.getLast();
        float step = Mth.sqrt((here[0] - last[0]) * (here[0] - last[0]) + (here[1] - last[1]) * (here[1] - last[1]));
        pace = Mth.lerp(1.0F - (float) Math.exp(-seconds / 0.12F), pace, step / Math.max(0.001F, seconds));
        if (noise != null) {
            noise.pace = pace / Handwork.pace(tool());
        }
        if (Util.getMillis() - began > 180L) { // (there's no getting going at once)
            float share = Math.max(step, seconds * 0.5F); // (and standing still counts against it too)
            good += share * Handwork.score(tool(), pace, menu.rank());
            counted += share;
        }
        if (step > 0.04F) {
            path.add(new float[] {here[0], here[1], last[2] + step});
        }
    }

    /** What's been drawn or laid so far as a stroke that came out {@code even}, or null if there isn't enough of it. */
    @Nullable
    private Stroke stroke(Panel of, int even) {
        if (path.size() < 2) {
            return null;
        }
        float[] a = path.getFirst().clone();
        float[] b = path.getLast().clone();
        float[] middle = {(a[0] + b[0]) / 2.0F, (a[1] + b[1]) / 2.0F};
        SheetTool tool = tool();
        if (tool.drawn && !hasShiftDown()) {
            float half = b[2] / 2.0F;
            for (int i = 1; i < path.size(); i++) {
                if (path.get(i)[2] >= half) {
                    middle = new float[] {path.get(i)[0], path.get(i)[1]};
                    break;
                }
            }
        }
        boolean mirrored = of.top && both;
        float center = of.width / 2.0F;
        if (mirrored && tool.drawn && Math.abs(a[0] - center) < 0.8F && Math.abs(b[0] - center) < 0.8F && Math.abs(middle[0] - center) < 1.2F) {
            a[0] = middle[0] = b[0] = center; // right down the middle
            mirrored = false;
        } else if (mirrored && !tool.drawn && (a[0] - center) * (b[0] - center) < 0.0F) {
            float out = Math.max(Math.abs(a[0] - center), Math.abs(b[0] - center)); // across the middle: as far on one side as the other
            a[0] = center - out;
            b[0] = center + out;
            mirrored = false;
        }
        for (float[] point : new float[][] {a, middle, b}) {
            point[0] /= of.width;
            point[1] /= of.height;
        }
        int which = tool.ordinal();
        float high = tool.lowest == tool.highest ? 0.0F : HIGH[which];
        boolean fades = tool == SheetTool.WHEEL || tool == SheetTool.BRAKE || tool == SheetTool.FIN;
        Stroke made = Stroke.of(tool, !of.hasEnds() ? Stroke.FRONT : both ? Stroke.BOTH : end, mirrored, backward, round, a, middle, b, WIDE[which], high,
                fades ? Math.max(high * FADE[which], tool.lowest) : high, even);
        return Handwork.isEnough(of, made) ? made : null;
    }

    private int drawnEven() {
        return counted <= 0.01F ? 40 : Math.round(good / counted);
    }

    /** Ends a stroke that's been drawn, or starts the needle for what's been laid on. */
    private void release(PanelShape shape) {
        if (noise != null) {
            noise.end();
            noise = null;
        }
        if (doing == Doing.DRAWING) {
            finish(shape, stroke(shape.panel, drawnEven()));
        } else if (doing == Doing.LAYING) {
            doing = stroke(shape.panel, 100) == null ? Doing.NOTHING : Doing.NEEDLE;
            began = Util.getMillis();
        } else {
            doing = Doing.NOTHING;
        }
        if (doing == Doing.NOTHING) {
            path.clear();
            trying = null;
        }
    }

    private float needle() {
        return Handwork.needle(Util.getMillis() - began, menu.rank());
    }

    private void stopNeedle(PanelShape shape) {
        SheetTool tool = tool();
        play(tool == SheetTool.SNIPS ? ModSounds.SHEET_SNIP.get() : tool == SheetTool.SCOOP ? ModSounds.ARC.get() : ModSounds.SHEET_PRESS.get(), 0.8F, 1.0F);
        finish(shape, stroke(shape.panel, Math.round(Handwork.needleScore(needle(), menu.rank()))));
        path.clear();
        trying = null;
    }

    private void finish(PanelShape shape, @Nullable Stroke made) {
        doing = Doing.NOTHING;
        if (made == null || shape.isFull()) {
            return;
        }
        expect(shape, shape.with(made));
        scored = made.even();
        scoredAt = Util.getMillis();
        PacketDistributor.sendToServer(SheetWorkPayload.of(made));
    }

    /** Goes ahead as if the server's agreed that it's {@code now}. */
    private void expect(PanelShape was, PanelShape now) {
        SheetBenchBlockEntity bench = bench();
        before = bench == null ? was : bench.shape();
        ahead = now;
        aheadUntil = Util.getMillis() + 1500L;
    }

    private void letGo() {
        posing = false;
        if (noise != null) {
            noise.end();
            noise = null;
        }
        doing = Doing.NOTHING;
        path.clear();
        trying = null;
    }

    private void undo() {
        PanelShape shape = shape();
        if (doing != Doing.NOTHING) {
            letGo();
        } else if (shape != null && !shape.strokes.isEmpty()) {
            send(SheetWorkPayload.REMOVE, shape.strokes.size() - 1);
        }
    }

    // ---- the mouse and the keys ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        PanelShape shape = shape();
        if (doing == Doing.NEEDLE && shape != null) {
            if (button == 0) {
                stopNeedle(shape);
            } else {
                letGo();
            }
            return true;
        }
        if (shape == null) {
            if (button == 0 && pick(mouseX, mouseY)) {
                return true;
            }
        } else {
            for (Hand one : Hand.ALL) {
                if (button == 0 && isOver(one, mouseX, mouseY)) {
                    hand = one;
                    letGo();
                    refresh();
                    play(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.0F);
                    return true;
                }
            }
            int at = endAt(shape.panel, mouseX, mouseY);
            if (at != 0) {
                float[] here = onPattern(shape.panel, at, mouseX, mouseY);
                int index = shape.at(here[0], here[1], at);
                if (button == 1 && index >= 0) {
                    send(SheetWorkPayload.REMOVE, index);
                } else if (button == 0 && hand == Hand.HAMMER && index >= 0) {
                    send(SheetWorkPayload.PLANISH, index);
                } else if (button == 0 && hand != Hand.HAMMER && refusal(shape) == null) {
                    begin(shape, at, mouseX, mouseY);
                }
                setFocused(null);
                return true;
            }
        }
        if (button == 0 && isOverView(mouseX, mouseY)) {
            doing = Doing.TURNING;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (doing == Doing.TURNING) {
            yaw = (yaw + (float) dragX) % 360.0F;
            return true;
        }
        return doing != Doing.NOTHING || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        PanelShape shape = shape();
        if (button == 0 && (doing == Doing.DRAWING || doing == Doing.LAYING || doing == Doing.TURNING)) {
            if (shape == null || doing == Doing.TURNING) {
                letGo();
            } else {
                release(shape);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isOverView(mouseX, mouseY)) {
            zoom = Mth.clamp(zoom * (float) Math.pow(1.15, scrollY), 0.6F, 3.0F);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        PanelShape shape = shape();
        if (doing == Doing.NEEDLE && shape != null && (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER)) {
            stopNeedle(shape);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && doing != Doing.NOTHING) {
            letGo();
            return true;
        }
        if (shop.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            return shop.keyPressed(key, scan, modifiers) || true; // (the key that closes it is a letter too)
        }
        if (shape != null && key == GLFW.GLFW_KEY_Z && hasControlDown()) {
            undo();
            return true;
        }
        if (shape != null && key >= GLFW.GLFW_KEY_1 && key < GLFW.GLFW_KEY_1 + Hand.ALL.length) {
            hand = Hand.ALL[key - GLFW.GLFW_KEY_1];
            letGo();
            refresh();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void removed() {
        super.removed();
        letGo();
        front.close();
        rear.close();
    }

    // ---- buttons ----

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        PanelShape shape = shape();
        boolean on = shape != null;
        SheetTool tool = hand.tool;
        boolean steep = tool != null && tool.lowest != tool.highest;
        height.show(on && steep);
        width.show(on && tool != null && tool.narrowest != tool.widest);
        fade.show(on && (tool == SheetTool.WHEEL || tool == SheetTool.BRAKE || tool == SheetTool.FIN));
        roundness.show(on && tool == SheetTool.SCOOP);
        mirror.visible = on && (shape.panel.top || shape.panel.hasEnds()); // (there's another side to those)
        mirror.active = tool != null;
        mirror.setMessage(Component.translatable("gui.reikocars.sheet_bench." + (on && shape.panel.hasEnds() ? both ? "front_and_back" : "one_end" : both ? "both_sides" : "one_side")));
        facing.visible = on;
        facing.active = tool != null && tool.faces();
        facing.setMessage(Component.translatable("gui.reikocars.sheet_bench." + (backward ? "faces_back" : "faces_front")));
        undo.visible = on;
        flatten.visible = on;
        undo.active = on && !shape.strokes.isEmpty();
        flatten.active = undo.active;
        sign.visible = on;
        shop.visible = on;
        takeOff.visible = on;
        SheetBenchBlockEntity bench = bench();
        Fitted fitted = bench == null ? null : bench.panel();
        sign.active = on && !shape.strokes.isEmpty() && fitted != null && !fitted.craft().isSigned();
        sign.setTooltip(on && fitted != null && fitted.craft().isSigned() ? Tooltip.create(fitted.craft().signature()) : null);
        start.visible = !on;
        start.active = hasSheets(metal, panel.sheets * many(panel));
        paint.setMessage(Component.translatable(painted ? "gui.reikocars.sheet_bench.painted" : "gui.reikocars.sheet_bench.bare"));
    }

    /** One of the sliders: for how high, how wide... each tool remembers its own. */
    private final class Dial extends AbstractSliderButton {
        private final String name;
        private final DoubleFunction<String> says;
        private final java.util.function.Supplier<Float> least;
        private final java.util.function.Supplier<Float> most;
        @Nullable
        private final float[] values;

        Dial(int x, int y, int width, String name, DoubleFunction<String> says, java.util.function.Supplier<Float> least, java.util.function.Supplier<Float> most, @Nullable float[] values) {
            super(x, y, width, 16, Component.empty(), 0.0);
            this.name = name;
            this.says = says;
            this.least = least;
            this.most = most;
            this.values = values;
        }

        void show(boolean visible) {
            this.visible = visible;
            if (visible) {
                float at = values == null ? (float) round / Stroke.ROUND : values[tool().ordinal()];
                value = Mth.clamp((at - least.get()) / Math.max(0.01F, most.get() - least.get()), 0.0F, 1.0F);
                updateMessage();
            }
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.reikocars.sheet_bench." + name, says.apply(Mth.lerp(value, least.get(), most.get()))));
        }

        @Override
        protected void applyValue() {
            float at = Mth.lerp((float) value, least.get(), most.get());
            if (values == null) {
                round = Math.round(at * Stroke.ROUND);
            } else {
                values[tool().ordinal()] = at;
            }
        }
    }

    // ---- picking what to make ----

    private boolean over(int[] box, double x, double y) {
        return x >= box[0] && y >= box[1] && x < box[0] + box[2] && y < box[1] + box[3];
    }

    private int[] metalBox(SheetMetal of) {
        int wide = (canvasWidth + LEFT - EDGE - 8) / 3;
        return new int[] {leftPos + EDGE + of.ordinal() * (wide + 4), topPos + TOP + 12, wide, 38};
    }

    private int[] panelBox(int which) {
        int wide = (canvasWidth + LEFT - EDGE - 8) / 3;
        return new int[] {leftPos + EDGE + which % 3 * (wide + 4), topPos + TOP + 62 + which / 3 * 25, wide, 22};
    }

    /** Where to click for {@code count} of them at once: that's after the last of the panels. */
    private int[] countBox(int count) {
        int[] room = panelBox(Panel.values().length);
        return new int[] {room[0] + (count - 1) * 13, room[1] + 10, 12, 12};
    }

    /** The slots of the panels the player's carrying, to go on with. */
    private List<Integer> carried() {
        List<Integer> out = new ArrayList<>();
        for (int slot = 0; slot < menu.inventory().items.size() && out.size() < 9; slot++) {
            if (SheetBenchBlockEntity.isPanel(menu.inventory().items.get(slot))) {
                out.add(slot);
            }
        }
        return out;
    }

    private int[] carriedBox(int i) {
        return new int[] {leftPos + EDGE + i * 20, topPos + TOP + canvasHeight + 28, 18, 18};
    }

    private boolean pick(double x, double y) {
        for (SheetMetal one : SheetMetal.ALL) {
            if (over(metalBox(one), x, y)) {
                metal = one;
                play(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.0F);
                refresh();
                return true;
            }
        }
        for (Panel one : Panel.values()) {
            if (over(panelBox(one.ordinal()), x, y)) {
                panel = one;
                play(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.0F);
                refresh();
                return true;
            }
        }
        for (int count = 1; count <= panel.most && panel.most > 1; count++) {
            if (over(countBox(count), x, y)) {
                alike = count;
                play(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, 1.0F);
                refresh();
                return true;
            }
        }
        List<Integer> slots = carried();
        for (int i = 0; i < slots.size(); i++) {
            if (over(carriedBox(i), x, y)) {
                send(SheetWorkPayload.PUT_ON, slots.get(i));
                return true;
            }
        }
        return false;
    }

    private void drawPicking(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + EDGE;
        graphics.drawString(font, Component.translatable("gui.reikocars.sheet_bench.which_metal"), x, topPos + TOP + 1, LABEL_COLOR, false);
        for (SheetMetal one : SheetMetal.ALL) {
            int[] box = metalBox(one);
            box(graphics, box, one == metal, over(box, mouseX, mouseY));
            int count = menu.inventory().countItem(one.item());
            graphics.renderItem(new ItemStack(one.item()), box[0] + box[2] / 2 - 8, box[1] + 3);
            centered(graphics, one.displayName(), box[0] + box[2] / 2, box[1] + 20, PALE);
            centered(graphics, Component.translatable("gui.reikocars.sheet_bench.have", count), box[0] + box[2] / 2, box[1] + 29, count >= panel.sheets * many(panel) ? 0xFF8FD6A4 : MUTED_ON_DARK);
        }
        graphics.drawString(font, Component.translatable("gui.reikocars.sheet_bench.which_panel"), x, topPos + TOP + 53, LABEL_COLOR, false);
        for (Panel one : Panel.values()) {
            int[] box = panelBox(one.ordinal());
            box(graphics, box, one == panel, over(box, mouseX, mouseY));
            int sheets = one.sheets * many(one);
            centered(graphics, one.displayName(), box[0] + box[2] / 2, box[1] + 3, PALE);
            centered(graphics, Component.translatable("gui.reikocars.sheet_bench.takes", sheets), box[0] + box[2] / 2, box[1] + 12, hasSheets(metal, sheets) ? 0xFF8FD6A4 : 0xFFFFA79C);
        }
        if (panel.most > 1) {
            int[] room = panelBox(Panel.values().length);
            graphics.drawString(font, Component.translatable("gui.reikocars.sheet_bench.how_many"), room[0], room[1], LABEL_COLOR, false);
            for (int count = 1; count <= panel.most; count++) {
                int[] box = countBox(count);
                box(graphics, box, count == many(panel), over(box, mouseX, mouseY));
                centered(graphics, Component.literal(String.valueOf(count)), box[0] + 6, box[1] + 2, PALE);
            }
        }
        List<Integer> slots = carried();
        int y = topPos + TOP + canvasHeight + 17;
        if (slots.isEmpty()) {
            wrapped(graphics, Component.translatable("gui.reikocars.sheet_bench.about"), x, y + 2, imageWidth - 2 * EDGE, DIM, 4);
            return;
        }
        graphics.drawString(font, Component.translatable("gui.reikocars.sheet_bench.or_these"), x, y, LABEL_COLOR, false);
        for (int i = 0; i < slots.size(); i++) {
            int[] box = carriedBox(i);
            box(graphics, box, false, over(box, mouseX, mouseY));
            graphics.renderItem(menu.inventory().items.get(slots.get(i)), box[0] + 1, box[1] + 1);
        }
    }

    private static void box(GuiGraphics graphics, int[] at, boolean on, boolean over) {
        graphics.fill(at[0], at[1], at[0] + at[2], at[1] + at[3], on ? GOLD : over ? 0xFF8791A0 : 0xFF3A414C);
        graphics.fill(at[0] + 1, at[1] + 1, at[0] + at[2] - 1, at[1] + at[3] - 1, on ? 0xFF2D3644 : DARK);
    }

    private void centered(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, false);
    }

    private void wrapped(GuiGraphics graphics, Component text, int x, int y, int width, int color, int most) {
        List<FormattedCharSequence> lines = font.split(text, width);
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), x, y + i * 9, color, false);
        }
    }

    // ---- drawing it all ----

    private int[] toolBox(Hand one) {
        return new int[] {leftPos + EDGE + one.ordinal() % 2 * CELL, topPos + TOP + one.ordinal() / 2 * CELL, CELL - 1, CELL - 1};
    }

    private boolean isOver(Hand one, double x, double y) {
        return over(toolBox(one), x, y);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        long now = Util.getNanos();
        float seconds = Math.min(0.1F, (now - lastFrame) / 1.0E9F);
        lastFrame = now;
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        PanelShape shape = shape();
        if (shape == null) {
            letGo();
            drawPicking(graphics, mouseX, mouseY);
            drawCar(graphics, PanelShape.of(panel, metal, List.of()));
            return;
        }
        if (doing == Doing.DRAWING || doing == Doing.LAYING) {
            advance(shape, seconds);
            if (Util.getMillis() - tried > 90L) {
                Stroke soFar = stroke(shape.panel, 100);
                trying = soFar == null ? null : shape.with(soFar);
                tried = Util.getMillis();
            }
        }
        for (Hand one : Hand.ALL) {
            int[] at = toolBox(one);
            box(graphics, at, one == hand, isOver(one, mouseX, mouseY));
            picture(graphics, one, at[0] + 5, at[1] + 5, one == hand ? GOLD : PALE);
        }
        drawPatterns(graphics, shape, mouseX, mouseY);
        drawGauge(graphics);
        drawCar(graphics, shape);
        drawWords(graphics, shape);
    }

    private static void picture(GuiGraphics graphics, Hand one, int x, int y, int color) {
        for (int row = 0; row < one.picture.length; row++) {
            String line = one.picture[row];
            for (int i = 0; i < line.length(); i++) {
                if (line.charAt(i) == '#') {
                    int from = i;
                    while (i + 1 < line.length() && line.charAt(i + 1) == '#') {
                        i++;
                    }
                    graphics.fill(x + from, y + row, x + i + 1, y + row + 1, color);
                }
            }
        }
    }

    private void drawPatterns(GuiGraphics graphics, PanelShape shape, int mouseX, int mouseY) {
        graphics.fill(leftPos + LEFT, topPos + TOP, leftPos + LEFT + canvasWidth, topPos + TOP + canvasHeight, DARK);
        PanelShape shown = trying != null && doing != Doing.NOTHING ? trying : shape;
        for (int one : ends(shape.panel)) {
            int[] at = pattern(shape.panel, one);
            (one == Stroke.REAR ? rear : front).draw(graphics, shown, at[0], at[1], at[2], at[3]);
            if (shape.panel.top) {
                if (both) {
                    for (int y = at[1]; y < at[1] + at[3]; y += 6) { // what's on one side of this is on the other too
                        graphics.fill(at[0] + at[2] / 2, y, at[0] + at[2] / 2 + 1, Math.min(at[1] + at[3], y + 3), 0x70FFFFFF);
                    }
                }
                if (shape.panel == Panel.HOOD) { // where there's an engine under it
                    float half = 3.5F / shape.panel.width;
                    dashed(graphics, at, 0.5F - half, 0.35F, 0.5F + half, 0.8F);
                }
            } else if (shape.panel == Panel.DOOR) { // about where its handle goes, which says which way round it is
                dashed(graphics, at, 0.75F, 0.18F, 0.89F, 0.27F);
            } else {
                graphics.drawString(font, Component.translatable(one == Stroke.FRONT ? "gui.reikocars.sheet_bench.front_wheels" : "gui.reikocars.sheet_bench.back_wheels"), at[0], at[1] - 10,
                        MUTED_ON_DARK, false);
                graphics.fill(at[0], at[1] + at[3], at[0] + at[2], at[1] + at[3] + 1, 0xFF6B7480); // the edge over the wheel
            }
        }
        if (doing == Doing.DRAWING) {
            int[] at = pattern(shape.panel, end);
            float[] last = path.getLast();
            int x = Math.round(at[0] + last[0] / shape.panel.width * at[2]);
            int y = Math.round(at[1] + last[1] / shape.panel.height * at[3]);
            int color = color(Handwork.score(tool(), pace, menu.rank()));
            graphics.fill(x - 3, y, x + 4, y + 1, color);
            graphics.fill(x, y - 3, x + 1, y + 4, color);
        } else if (doing == Doing.LAYING || doing == Doing.NEEDLE) {
            Stroke laid = stroke(shape.panel, 100);
            if (laid != null) {
                outline(graphics, shape.with(laid), shape.strokes.size(), end, GOLD);
            }
        } else {
            int over = endAt(shape.panel, mouseX, mouseY);
            float[] here = over == 0 ? null : onPattern(shape.panel, over, mouseX, mouseY);
            int index = over == 0 ? -1 : shape.at(here[0], here[1], over);
            if (index >= 0) {
                outline(graphics, shape, index, over, hand == Hand.HAMMER ? GOLD : 0x907FD1FF);
            }
        }
    }

    /** A box in a broken line, from one place on a pattern to another, as shares of it. */
    private static void dashed(GuiGraphics graphics, int[] at, float u0, float v0, float u1, float v1) {
        int x0 = Math.round(at[0] + at[2] * u0);
        int x1 = Math.round(at[0] + at[2] * u1);
        int y0 = Math.round(at[1] + at[3] * v0);
        int y1 = Math.round(at[1] + at[3] * v1);
        for (int x = x0; x < x1; x += 5) {
            graphics.fill(x, y0, Math.min(x1, x + 2), y0 + 1, 0x60202020);
            graphics.fill(x, y1, Math.min(x1, x + 2), y1 + 1, 0x60202020);
        }
        for (int y = y0; y < y1; y += 5) {
            graphics.fill(x0, y, x0 + 1, Math.min(y1, y + 2), 0x60202020);
            graphics.fill(x1, y, x1 + 1, Math.min(y1, y + 2), 0x60202020);
        }
    }

    /** Marks where stroke {@code index} is. */
    private void outline(GuiGraphics graphics, PanelShape shape, int index, int on, int color) {
        int[] at = pattern(shape.panel, on);
        Stroke stroke = shape.strokes.get(index);
        for (boolean over : PanelShape.sides(stroke)) {
            if (stroke.tool().drawn) {
                float[] curve = shape.curve(index, over);
                for (int i = 0; i + 3 < curve.length; i += 2) {
                    for (int step = 0; step < 8; step++) {
                        int x = Math.round(at[0] + Mth.lerp(step / 8.0F, curve[i], curve[i + 2]) / shape.panel.width * at[2]);
                        int y = Math.round(at[1] + Mth.lerp(step / 8.0F, curve[i + 1], curve[i + 3]) / shape.panel.height * at[3]);
                        graphics.fill(x, y, x + 1, y + 1, color);
                    }
                }
            } else {
                float[] box = shape.corners(index, over);
                graphics.renderOutline(Math.round(at[0] + box[0] / shape.panel.width * at[2]) - 1, Math.round(at[1] + box[1] / shape.panel.height * at[3]) - 1,
                        Math.round((box[2] - box[0]) / shape.panel.width * at[2]) + 2, Math.round((box[3] - box[1]) / shape.panel.height * at[3]) + 2, color);
            }
        }
    }

    private static int color(float score) {
        return score >= 85.0F ? 0xFF6FE08C : score >= 55.0F ? GOLD : 0xFFFF7A66;
    }

    /** The bar under the pattern: the pace, or the needle. */
    private void drawGauge(GuiGraphics graphics) {
        int x0 = leftPos + LEFT;
        int x1 = x0 + canvasWidth;
        int y0 = topPos + TOP + canvasHeight + 3;
        int y1 = y0 + 10;
        graphics.fill(x0, y0, x1, y1, DARK);
        Rank rank = menu.rank();
        if (doing == Doing.LAYING || doing == Doing.NEEDLE || doing != Doing.DRAWING && hand.tool != null && !hand.tool.drawn) {
            float middle = (x0 + x1) / 2.0F;
            float half = (x1 - x0) / 2.0F - 3.0F;
            float room = Handwork.needleRoom(rank);
            graphics.fill(Math.round(middle - half * (room + 0.35F)), y0 + 2, Math.round(middle + half * (room + 0.35F)), y1 - 2, 0xFF5A4A1E);
            graphics.fill(Math.round(middle - half * room), y0 + 2, Math.round(middle + half * room), y1 - 2, GOLD);
            if (doing == Doing.NEEDLE) {
                int x = Math.round(middle + half * needle());
                graphics.fill(x - 1, y0, x + 1, y1, 0xFFFFFFFF);
            }
            return;
        }
        if (hand == Hand.HAMMER) {
            return;
        }
        // From standing still at the left to twice as fast as it should be at the right.
        float room = Handwork.room(rank);
        float wide = x1 - x0 - 4;
        graphics.fill(Math.round(x0 + 2 + wide * (0.5F - room * 0.5F - 0.17F)), y0 + 2, Math.round(x0 + 2 + wide * (0.5F + room * 0.5F + 0.17F)), y1 - 2, 0xFF5A4A1E);
        graphics.fill(Math.round(x0 + 2 + wide * (0.5F - room * 0.5F)), y0 + 2, Math.round(x0 + 2 + wide * (0.5F + room * 0.5F)), y1 - 2, GOLD);
        if (doing == Doing.DRAWING) {
            int x = Math.round(x0 + 2 + wide * Mth.clamp(pace / Handwork.pace(tool()) * 0.5F, 0.0F, 1.0F));
            graphics.fill(x - 1, y0, x + 1, y1, 0xFFFFFFFF);
        }
    }

    private void drawCar(GuiGraphics graphics, PanelShape shape) {
        int x0 = leftPos + viewLeft();
        int y0 = topPos + TOP;
        int x1 = leftPos + imageWidth - EDGE;
        int y1 = y0 + canvasHeight;
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B323C, 0xFF14171C);
        Shown on = cars.get(car);
        Fitted fitted = Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape).withColor(painted ? on.color : shape.metal.bare);
        FrameKind frame = FrameKind.of(on.type).shaped(on.build.work());
        Build build = wearing(on.build, frame, shape.panel, fitted);
        if (faces != shape.panel) {
            faces = shape.panel;
            yaw = faces == Panel.TRUNK ? 324.0F : faces == Panel.DOOR ? 245.0F : 216.0F;
        }
        graphics.enableScissor(x0, y0, x1, y1);
        if (build != null) {
            // Near enough to see it, and with it in the middle: a hood's at the front, a trunk lid's at the back, and the rest is somewhere between.
            float size = (x1 - x0) * zoom * switch (shape.panel) {
                case HOOD, TRUNK -> 1.75F;
                case FENDERS -> 1.12F;
                case DOOR -> 1.6F;
                case ROOF -> 1.4F;
            };
            PoseStack probe = new PoseStack();
            CustomCarIcons.pose(probe, frame, build, size, yaw);
            float z = switch (shape.panel) {
                case HOOD -> frame.nose + 13.0F;
                case TRUNK -> frame.tail - 11.0F;
                default -> (frame.nose + frame.tail) / 2.0F;
            } / 16.0F;
            float y = switch (shape.panel) {
                case HOOD -> 0.8F;
                case TRUNK -> frame.belt / 16.0F;
                case ROOF -> frame.roof / 16.0F - 0.3F;
                default -> 0.6F;
            };
            Vector3f at = probe.last().pose().transformPosition(new Vector3f(0.0F, y, z));
            PartPreview.draw(graphics, on.type, build, on.color, on.livery, (x0 + x1) / 2.0F - at.x, (y0 + y1) / 2.0F - at.y, size, yaw);
        } else {
            List<FormattedCharSequence> lines = font.split(Component.translatable("gui.reikocars.sheet_bench.not_on_this." + shape.panel.name().toLowerCase(Locale.ROOT)), x1 - x0 - 12);
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x0 + 6, (y0 + y1) / 2 - 8 + i * 9, MUTED_ON_DARK, false);
            }
        }
        graphics.disableScissor();
        String name = font.plainSubstrByWidth(on.name.getString(), x1 - x0 - 74);
        graphics.drawString(font, name, x0 + 15, y1 + 4, DIM, false);
    }

    /** A car with the panel on it, wherever it's got a place for one, or null if it hasn't. */
    @Nullable
    private static Build wearing(Build build, FrameKind frame, Panel panel, Fitted fitted) {
        if (panel == Panel.TRUNK && com.reiko.cars.custom.Layout.lidOf(build.part(PartSlot.REAR_BODY)) == null) {
            return null;
        }
        Build out = null;
        for (PartSlot slot : panel.slots()) {
            if (frame.takes(slot, fitted.part())) {
                out = (out == null ? build : out).with(slot, fitted);
            }
        }
        return out;
    }

    /** What the panel does for a car, and what to do next. */
    private void drawWords(GuiGraphics graphics, PanelShape shape) {
        int x = leftPos + EDGE;
        int y = topPos + TOP + canvasHeight + 53;
        int wide = imageWidth - 2 * EDGE;
        MutableComponent line = Component.empty().append(shape.metal.displayName());
        if (count() > 1) {
            line.append(Component.translatable("gui.reikocars.sheet_bench.comma")).append(Component.translatable("gui.reikocars.sheet_bench.alike", count()));
        }
        if (!shape.strokes.isEmpty()) {
            Workmanship level = SheetBenchBlockEntity.level(shape, menu.rank().best);
            line.append(Component.translatable("gui.reikocars.sheet_bench.comma")).append(Component.translatable("gui.reikocars.sheet_bench.even", shape.evenness(), level.displayName()));
        }
        for (Component stat : PartText.stats(shape.tailored(CustomParts.get(shape.panel.part)), com.reiko.cars.custom.Grade.STOCK)) {
            line.append(Component.translatable("gui.reikocars.sheet_bench.comma")).append(stat);
        }
        wrapped(graphics, line, x, y, wide, LABEL_COLOR, 2);
        boolean up = scored >= 0 && Util.getMillis() - scoredAt < SHOWN && doing == Doing.NOTHING;
        Component no = refusal(shape);
        Component hint = up ? Component.translatable("gui.reikocars.sheet_bench.came_out", scored) : no != null ? no
                : doing == Doing.NEEDLE ? Component.translatable("gui.reikocars.sheet_bench.stop_needle")
                : hand.tool == null ? hand.about()
                : Component.empty().append(hand.about()).append(" ").append(Component.translatable("gui.reikocars.sheet_bench." + (hand.tool.drawn ? "draw_it" : "lay_it")));
        wrapped(graphics, hint, x, y + 19, wide, up ? scored >= 85 ? GOOD : scored >= 55 ? 0xFF8A6A12 : BAD : no != null ? BAD : DIM, 2);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component rank = menu.rank().displayName();
        graphics.drawString(font, rank, imageWidth - EDGE - font.width(rank), titleLabelY, DIM, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        PanelShape shape = shape();
        if (shape == null) {
            List<Integer> slots = carried();
            for (int i = 0; i < slots.size(); i++) {
                if (over(carriedBox(i), mouseX, mouseY)) {
                    graphics.renderTooltip(font, menu.inventory().items.get(slots.get(i)), mouseX, mouseY);
                }
            }
            return;
        }
        for (Hand one : Hand.ALL) {
            if (isOver(one, mouseX, mouseY)) {
                graphics.renderTooltip(font, one.title(), mouseX, mouseY);
            }
        }
        int over = doing == Doing.NOTHING && hand == Hand.HAMMER ? endAt(shape.panel, mouseX, mouseY) : 0;
        if (over != 0) {
            float[] here = onPattern(shape.panel, over, mouseX, mouseY);
            int index = shape.at(here[0], here[1], over);
            if (index >= 0) {
                Stroke stroke = shape.strokes.get(index);
                graphics.renderTooltip(font, Component.translatable("gui.reikocars.sheet_bench.stroke", stroke.tool().displayName(), stroke.even()), mouseX, mouseY);
            }
        }
    }

    // ---- for showing it off ----

    private boolean posing;

    /** Has {@code count} of {@code which} picked, to start. */
    public void pick(Panel which, int count) {
        panel = which;
        alike = count;
    }

    /** Works the metal by itself: along {@code points} (shares of the pattern) with {@code tool}, at the pace it should be. */
    public void demo(SheetTool tool, float[]... points) {
        PanelShape shape = shape();
        if (shape == null) {
            return;
        }
        hand = Hand.ALL[tool.ordinal()];
        path.clear();
        posing = true;
        doing = Doing.DRAWING;
        end = Stroke.FRONT;
        good = 100.0F;
        counted = 1.0F;
        float come = 0.0F;
        for (float[] point : points) {
            float[] here = {point[0] * shape.panel.width, point[1] * shape.panel.height, 0.0F};
            if (!path.isEmpty()) {
                float[] last = path.getLast();
                come += Mth.sqrt((here[0] - last[0]) * (here[0] - last[0]) + (here[1] - last[1]) * (here[1] - last[1]));
            }
            here[2] = come;
            path.add(here);
        }
        pace = Handwork.pace(tool) * 1.05F;
    }
}
