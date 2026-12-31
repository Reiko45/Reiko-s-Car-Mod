package com.reiko.cars.client.chassis;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.Drafting;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Line;
import com.reiko.cars.chassis.FrameDesign.Measure;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Size;
import com.reiko.cars.chassis.FrameDesign.Stance;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.chassis.FrameTest.Fault;
import com.reiko.cars.chassis.Mount;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.client.chassis.FrameView.From;
import com.reiko.cars.client.chassis.FrameView.Hit;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.RigLines;
import com.reiko.cars.custom.Shell;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * A Frame Table's screen: a frame of somebody's own on a drawing board, over a faint picture of the car that goes on it. With the tools down
 * the left its joints are pulled about, tubes run between them and rubbed out again; at the right, there's what it's made of, the car's lines
 * and sizes, and how it does when it's tested. Whatever's drawn on one side is on the other as well.
 */
public final class FrameTableScreen extends ShopScreenBase<FrameTableMenu> {
    private static final int EDGE = 8;
    private static final int TOP = 20;
    private static final int CELL = 19;
    private static final int BOARD = EDGE + CELL + 4;
    /** How close to a dot on the body's lines the mouse has to be. */
    private static final float NEAR_DOT = 8.0F;
    private static final int ROW = 13;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int BAD = 0xFFB3261E;
    private static final int FAIR = 0xFF8A6A12;
    private static final int PALE = 0xFFE8EBEF;
    private static final int PAPER = 0x15304A;
    private static final int PENCIL = 0x24FFFFFF;
    private static final int STRONG = 0x60BFE3FF;
    private static final int PICKED = 0x6FE3FF;
    private static final int POINTED = 0xFFE07A;
    private static final int WRONG = 0xFF6A58;
    /** How far the frame's bent for show when it's tested, against how far it really goes. */
    private static final float SHOWN = 22.0F;
    private static final int UNDOS = 60;

    /** What's in the hand. */
    private enum Tool {
        MOVE("....#....", "...###...", "..#.#.#..", ".#..#..#.", "#########", ".#..#..#.", "..#.#.#..", "...###...", "....#...."),
        TUBE(".......##", "......###", ".....###.", "....###..", "...###...", "..###....", ".###.....", "###......", "##......."),
        THICKEN("..#...#..", "..#...#..", "..#...#..", "#.#...#.#", "###...###", "#.#...#.#", "..#...#..", "..#...#..", "..#...#.."),
        CUT("##.....##", ".##...##.", "..##.##..", "...###...", "....#....", "..##.##..", ".#..#..#.", ".#..#..#.", "..##.##..");

        private static final Tool[] ALL = values();
        private final String[] picture;

        Tool(String... picture) {
            this.picture = picture;
        }

        private String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private enum Page {
        TUBES, BODY, SIZES, TEST,
        /** Only for big rigs and buses: the lines of their bodies. */
        LINES;

        private static final List<Page> USUAL = List.of(TUBES, BODY, SIZES, TEST);
        private static final List<Page> HEAVY = List.of(TUBES, BODY, SIZES, LINES, TEST);
    }

    /** What sorts of things frames are drawn for here, but for trailers, which come after the last and before the first. */
    enum Kind {
        CAR(CarType.MIDSIZE_FRAME), BIKE(CarType.BOBBER_FRAME), RIG(CarType.DAY_CAB_FRAME), BUS(CarType.SCHOOL_BUS_FRAME);

        private final CarType first;

        Kind(CarType first) {
            this.first = first;
        }

        static Kind of(FrameDesign design) {
            return design.isBike() ? BIKE : design.isBus() ? BUS : design.isHeavy() ? RIG : CAR;
        }

        /** One to start with. */
        FrameDesign fresh() {
            FrameDesign blank = FrameDesign.blank(first);
            return FrameTemplate.usual(blank).on(blank);
        }
    }

    /** A dot on the body that's pulled about to change its lines: up and down, or in and out; and {@code lean}, if there's one, back and forth. Where that is. */
    private record Dot(Line line, @Nullable Line lean, float[] at) {
    }

    /** How much of the car's shown behind the frame. */
    private enum Behind {
        CAR, WORKS, NOTHING
    }

    /** Something at the right that's picked from a few, or slid along: what it's called, what it is, and what clicking on it does. */
    private record Row(Component label, Supplier<Component> value, IntConsumer step, @Nullable IntSupplier chip, @Nullable Measure size, @Nullable Component hint) {
    }

    // What was last picked, for the next time.
    private static Tool tool = Tool.MOVE;
    private static Page page = Page.TUBES;
    private static Behind behind = Behind.CAR;
    private static Gauge gauge = Gauge.STANDARD;
    private static FrameTemplate template = FrameTemplate.SPACE;

    private FrameDesign design;
    /** The car it's for, by itself, and what's on that. */
    private FrameDesign bare;
    private FrameKind body;
    private Build build;
    private Build works;
    private FrameTest test;
    private boolean stale;
    private long tested;

    /** What there was of each other sort before it was made one of these. */
    private final Map<Kind, FrameDesign> others = new EnumMap<>(Kind.class);

    private final Deque<FrameDesign> undone = new ArrayDeque<>();
    private final Deque<FrameDesign> redone = new ArrayDeque<>();
    /** How it was before whatever the mouse is in the middle of. */
    @Nullable
    private FrameDesign before;
    private boolean dirty;
    private int sinceSent;

    private final FrameView view = new FrameView();
    private Hit over = Hit.NOTHING;
    /** What's been picked out, a joint or a tube; and which joint a new tube starts from, and on which side. */
    private int joint = -1;
    private int tube = -1;
    private int start = -1;
    private boolean startLeft;
    private float[] grabbed;
    private Joint grabbedA;
    private Joint grabbedB;
    private boolean dragging;
    private boolean turning;
    private boolean pushing;
    private int sliding = -1;
    /** The dot on its lines that's being pulled about, where it was, and where the mouse took hold. */
    @Nullable
    private Dot pulled;
    private float[] pulledFrom;
    /** Laying out something big again takes a moment: how long the last took, when that was, and whether there's more to do. */
    private long carriedAt;
    private long carrying;
    private boolean owed;
    private double lastX;
    private double lastY;
    /** What's wrong that's being pointed out. */
    private int fault = -1;

    /** Whether it's being twisted (1) or loaded (2) for show, and since when. */
    private int showing;
    private long shownSince;

    private final List<Row> rows = new ArrayList<>();
    private EditBox name;
    private Button undo;
    private Button redo;
    private Button copy;
    private Button paste;
    private Button cut;
    private Button first;
    private Button second;

    public FrameTableScreen(FrameTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 410, 226);
        take(menu.lastFrame != null ? menu.lastFrame : menu.design());
        startFrom();
    }

    /** One that goes on with {@code now}, after there was a trailer on it. */
    static FrameTableScreen with(FrameTableMenu menu, Inventory inventory, Component title, FrameDesign now) {
        menu.lastFrame = now;
        return new FrameTableScreen(menu, inventory, title);
    }

    /** Puts this away for one that's about trailers: the one that was being drawn before, or {@code now}. */
    private void trailers(@Nullable TrailerDesign now) {
        menu.lastFrame = design;
        minecraft.setScreen(TrailerTableScreen.with(menu, minecraft.player.getInventory(), title, now));
    }

    /** Has what "Lay It Out" would lay out be what's there already, if that's one of those. */
    private void startFrom() {
        FrameTemplate laid = Drafting.template(design);
        template = laid == null || laid == FrameTemplate.BLANK ? template : laid;
        suit();
    }

    /** Has it be one of those there are for what's being drawn, car or motorcycle. */
    private void suit() {
        if (!FrameTemplate.of(design).contains(template)) {
            template = FrameTemplate.usual(design);
        }
    }

    // ---------------------------------------------------------------- the design

    private void take(FrameDesign now) {
        boolean reshaped = design == null || !design.isShapedLike(now);
        design = now;
        if (reshaped) {
            bare = Drafting.bare(now);
            body = FrameKind.of(bare);
            build = null;
        }
        joint = joint < now.joints.size() ? joint : -1;
        tube = tube < now.tubes.size() ? tube : -1;
        start = start < now.joints.size() ? start : -1;
        stale = true;
        dirty = true;
        fault = -1;
        if (template != null) {
            suit();
        }
        if (page == Page.LINES && !now.isHeavy()) {
            page = Page.SIZES;
        }
        if (name != null && laidWide != wide()) { // (there's more to say about something big)
            rebuildWidgets();
        }
    }

    private int laidWide;

    /** How wide what's at the right is. */
    private int wide() {
        return design.isHeavy() ? 150 : 124;
    }

    private List<Page> pages() {
        return design.isHeavy() ? Page.HEAVY : Page.USUAL;
    }

    /** Has it as {@code now} from here on; what it was can be had back. */
    private void change(FrameDesign now) {
        if (!now.equals(design)) {
            remember(design);
            take(now);
        }
    }

    private void remember(FrameDesign was) {
        undone.push(was);
        if (undone.size() > UNDOS) {
            undone.removeLast();
        }
        redone.clear();
    }

    private void back(Deque<FrameDesign> from, Deque<FrameDesign> to) {
        if (!from.isEmpty()) {
            to.push(design);
            take(from.pop());
            name.setValue(design.name);
            click(1.0F);
        }
    }

    /** How it does, as near to now as there's time for. */
    private FrameTest test() {
        long now = Util.getMillis();
        if (test == null || stale && (before == null || now - tested > 120L)) {
            test = FrameKind.of(design).test();
            stale = false;
            tested = now;
        }
        return test;
    }

    private Build build() {
        if (build == null) {
            Build all = Examples.over(bare, 0xE8ECF0, "");
            Set<PartSlot> in = EnumSet.of(PartSlot.ENGINE, PartSlot.TRANSMISSION, PartSlot.DRIVETRAIN, PartSlot.DIFFERENTIAL, PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION, PartSlot.STEERING,
                    PartSlot.RADIATOR, PartSlot.FUEL_TANK, PartSlot.SEATS, PartSlot.STEERING_WHEEL);
            in.addAll(PartSlot.RIMS);
            in.addAll(PartSlot.TIRES);
            Build some = all;
            for (PartSlot slot : all.slots()) {
                some = in.contains(slot) ? some : some.without(slot);
            }
            build = all;
            works = some;
        }
        return behind == Behind.CAR ? build : works;
    }

    private void send(boolean cut) {
        PacketDistributor.sendToServer(new FrameWorkPayload(design, cut));
        dirty = false;
        sinceSent = 0;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        catchUp(false);
        sinceSent++;
        if (dirty && sinceSent > 10 && before == null) {
            send(false);
        }
        refresh();
    }

    @Override
    public void onClose() {
        if (dirty) {
            send(false);
        }
        super.onClose();
    }

    // ---------------------------------------------------------------- what's on it

    private int boardRight() {
        return leftPos + imageWidth - EDGE - wide() - 5;
    }

    private int boardBottom() {
        return topPos + imageHeight - 43;
    }

    private int pageX() {
        return leftPos + imageWidth - EDGE - wide();
    }

    private int rowsY() {
        return topPos + TOP + 16;
    }

    @Override
    protected void init() {
        // As big as there's room for: it's a drawing.
        imageWidth = Mth.clamp(width - 10, 330, 560);
        imageHeight = Mth.clamp(height - 8, 222, 350);
        super.init();
        laidWide = wide();
        int nameWide = Math.min(140, imageWidth - 2 * EDGE - font.width(title) - 12);
        name = addRenderableWidget(new EditBox(font, leftPos + imageWidth - EDGE - nameWide, topPos + 4, nameWide, 13, Component.translatable("gui.reikocars.frame_table.name")));
        name.setMaxLength(FrameDesign.NAME);
        name.setValue(design.name);
        name.setHint(Component.translatable("gui.reikocars.frame_table.name").withStyle(ChatFormatting.DARK_GRAY));
        name.setResponder(text -> {
            FrameDesign named = design.named(text);
            if (!named.equals(design)) {
                take(named);
            }
        });
        int y = topPos + imageHeight - 24;
        int x = leftPos + EDGE;
        undo = small(x, y, 20, "undo", button -> back(undone, redone));
        redo = small(x + 21, y, 20, "redo", button -> back(redone, undone));
        copy = small(x + 44, y, 40, "copy", button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            showFeedback(Component.translatable("gui.reikocars.wheels.copied"), true);
        });
        paste = small(x + 85, y, 40, "paste", button -> paste(minecraft.keyboardHandler.getClipboard()));
        cut = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.frame_table.cut_it"), button -> {
            send(true);
            play(SoundEvents.SMITHING_TABLE_USE, 1.2F);
            showFeedback(Component.translatable("gui.reikocars.frame_table.done"), true);
        }).bounds(pageX(), y, wide(), 18).build());
        int half = (wide() - 2) / 2;
        first = addRenderableWidget(Button.builder(Component.empty(), button -> press(0)).bounds(pageX(), topPos + imageHeight - 45, half, 16).build());
        second = addRenderableWidget(Button.builder(Component.empty(), button -> press(1)).bounds(pageX() + half + 2, topPos + imageHeight - 45, half, 16).build());
        fill();
        refresh();
    }

    private Button small(int x, int y, int wide, String key, Button.OnPress press) {
        Button button = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.frame_table." + key), press).bounds(x, y, wide, 18).build());
        button.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.frame_table." + key + ".hint")));
        return button;
    }

    private void refresh() {
        undo.active = !undone.isEmpty();
        redo.active = !redone.isEmpty();
        FrameTest now = test();
        cut.active = now.isSound() && !stale && (minecraft.player.hasInfiniteMaterials() || menu.carried(design.metal) >= now.tubing);
        first.setMessage(Component.translatable("gui.reikocars.frame_table." + (page == Page.TUBES ? "lay_out" : page == Page.TEST ? showing == 1 ? "stop" : "twist" : "ordinary")));
        second.setMessage(Component.translatable("gui.reikocars.frame_table." + (page == Page.TUBES ? "wipe" : page == Page.TEST ? showing == 2 ? "stop" : "load" : "surprise")));
        first.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.frame_table." + (page == Page.TUBES ? "lay_out" : page == Page.TEST ? "twist" : "ordinary") + ".hint")));
        second.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.frame_table." + (page == Page.TUBES ? "wipe" : page == Page.TEST ? "load" : "surprise") + ".hint")));
    }

    /** One of the two buttons under what's at the right. */
    private void press(int which) {
        switch (page) {
            case TUBES -> {
                suit();
                change((which == 0 ? template : FrameTemplate.BLANK).on(design));
                joint = -1;
                tube = -1;
                start = -1;
                if (which == 1) {
                    pick(Tool.TUBE);
                }
            }
            case BODY, SIZES -> change(which == 0 ? Drafting.carry(design, design.ordinary()) : surprise());
            case TEST -> {
                showing = showing == which + 1 ? 0 : which + 1;
                shownSince = Util.getMillis();
            }
        }
        refresh();
    }

    /** Some car nobody's seen before, on a frame that'll carry it. */
    private FrameDesign surprise() {
        var random = minecraft.level.random;
        FrameDesign out = design;
        if (design.isHeavy()) {
            return surpriseHeavy();
        }
        if (design.isBike()) {
            for (int tries = 0; tries < 12; tries++) {
                FrameDesign shape = design.lines(FrameDesign.BIKES.get(random.nextInt(FrameDesign.BIKES.size())), null, null).ordinary();
                for (Measure size : shape.measures()) {
                    int[] range = shape.range(size);
                    if (random.nextInt(size.isWheel() ? 4 : 2) == 0 && range[1] > range[0]) {
                        float share = (random.nextFloat() + random.nextFloat()) / 2.0F;
                        shape = shape.with(size, size.isWheel() ? random.nextInt(range[0], range[1] + 1) : Math.round(Mth.lerp(share, range[0] * 0.8F, range[1] * 0.6F)));
                    }
                }
                List<FrameTemplate> ways = FrameTemplate.of(design);
                out = ways.get(random.nextInt(ways.size() - 1)).on(shape);
                if (FrameKind.of(out).test().faults.isEmpty()) {
                    return out;
                }
            }
            return out;
        }
        for (int tries = 0; tries < 12; tries++) {
            FrameDesign shape = design.lines(FrameDesign.NOSES.get(random.nextInt(FrameDesign.NOSES.size())), FrameDesign.CABINS.get(random.nextInt(FrameDesign.CABINS.size())),
                    FrameDesign.TAILS.get(random.nextInt(FrameDesign.TAILS.size()))).engineBehind(random.nextInt(6) == 0).with(new int[Size.values().length]);
            for (Size size : Size.values()) {
                int[] range = shape.range(size);
                if (random.nextInt(3) == 0 && range[1] > range[0]) {
                    // (Mostly near what it'd be.)
                    float share = (random.nextFloat() + random.nextFloat()) / 2.0F;
                    shape = shape.with(size, Math.round(Mth.lerp(share, range[0] * 0.7F, range[1] * 0.7F)));
                }
            }
            FrameTemplate laid = Drafting.template(design);
            out = (laid == null || laid == FrameTemplate.BLANK ? FrameTemplate.SPACE : laid).on(shape);
            if (FrameKind.of(out).test().isSound()) {
                return out;
            }
        }
        return out;
    }

    /** The same for a big rig, or a bus if that's what there is. */
    private FrameDesign surpriseHeavy() {
        var random = minecraft.level.random;
        FrameDesign out = design;
        for (int tries = 0; tries < 8; tries++) {
            CarType cabin = design.isBus() ? random.nextBoolean() ? CarType.SCHOOL_BUS_FRAME : CarType.COACH_FRAME : random.nextInt(3) == 0 ? CarType.CABOVER_FRAME : CarType.DAY_CAB_FRAME;
            List<CarType> noses = FrameDesign.HEAVY_NOSES.stream().filter(nose -> FrameDesign.isFlat(nose) == FrameDesign.isFlat(cabin)).toList();
            // (Mostly with a back that's of the same sort.)
            List<CarType> tails = FrameDesign.HEAVY_TAILS.stream().filter(tail -> tail.isBusFrame() == cabin.isBusFrame() || random.nextInt(5) == 0).toList();
            FrameDesign shape = FrameDesign.of(design.name, design.metal, design.finish, noses.get(random.nextInt(noses.size())), cabin, tails.get(random.nextInt(tails.size())), false, new int[0], List.of(), List.of());
            for (Measure size : shape.measures()) {
                int[] range = shape.range(size);
                if (random.nextInt(size instanceof Line ? 2 : 3) == 0 && range[1] > range[0]) {
                    float share = (random.nextFloat() + random.nextFloat()) / 2.0F;
                    shape = shape.with(size, Math.round(Mth.lerp(share, range[0] * 0.8F, range[1] * 0.8F)));
                }
            }
            FrameTemplate laid = Drafting.template(design);
            out = (laid == null || laid == FrameTemplate.BLANK ? FrameTemplate.LADDER : laid).on(shape);
            if (FrameKind.of(out).test().faults.isEmpty()) {
                return out;
            }
        }
        return out;
    }

    // ---- what's at the right ----

    private void fill() {
        rows.clear();
        switch (page) {
            case TUBES -> {
                row("template", template::displayName, by -> {
                    List<FrameTemplate> ways = FrameTemplate.of(design); // (the last of them's none at all)
                    template = ways.get(Math.floorMod(ways.indexOf(template) + by, ways.size() - 1));
                });
                row("gauge", () -> (tube >= 0 ? design.tubes.get(tube).gauge() : gauge).displayName(), by -> {
                    gauge = next(Gauge.values(), tube >= 0 ? design.tubes.get(tube).gauge() : gauge, by, null);
                    if (tube >= 0) {
                        change(Drafting.thicken(design, tube, gauge));
                    }
                });
                row("metal", () -> design.metal.displayName(), by -> change(Drafting.of(design, next(Metal.values(), design.metal, by, null))));
                rows.add(new Row(label("finish"), this::finish, by -> change(design.finished(Math.floorMod(design.finish + by, FrameDesign.COLORS))),
                        () -> design.finish == FrameDesign.CAR_COLOR ? 0xE8ECF0 : design.finish == FrameDesign.BARE ? design.metal.light : design.color(), null, hint("finish")));
            }
            case BODY -> {
                row("kind", () -> Component.translatable("gui.reikocars.frame_table.kind." + Kind.of(design).name().toLowerCase(Locale.ROOT)), by -> {
                    int to = Kind.of(design).ordinal() + by;
                    if (to < 0 || to >= Kind.values().length) { // (cars, motorcycles, big rigs, buses, trailers)
                        trailers(null);
                        return;
                    }
                    // (Whatever there was of those, if it's only just been changed; or one to start with.)
                    FrameDesign was = design;
                    others.put(Kind.of(was), was);
                    FrameDesign next = others.containsKey(Kind.values()[to]) ? others.get(Kind.values()[to]) : Kind.values()[to].fresh();
                    change(Drafting.of(next, was.metal).named(was.name).finished(was.finish));
                    startFrom();
                    fill();
                });
                if (design.isBike()) {
                    row("style", () -> CustomCar.shortName(design.type()), by -> reshape(design.lines(next(FrameDesign.BIKES, design.type(), by), null, null)));
                    row("front_wheel", () -> wheel(design.stance.front), by -> turn(Stance.FRONT_WHEEL, by));
                    row("rear_wheel", () -> wheel(design.stance.rear), by -> turn(Stance.REAR_WHEEL, by));
                    row("back", () -> Component.translatable("gui.reikocars.frame_table.back." + (design.stance.hard ? "rigid" : "sprung")), by -> turn(Stance.RIGID, by));
                    row("room", () -> Component.translatable("gui.reikocars.frame_table.room", design.stance.bay), by -> turn(Stance.ROOM, by));
                    row("behind", () -> Component.translatable("gui.reikocars.frame_table.behind." + behind.name().toLowerCase(Locale.ROOT) + (behind == Behind.CAR ? ".bike" : "")), by -> behind = next(Behind.values(), behind, by, null));
                    return;
                }
                row("nose", () -> CustomCar.shortName(design.nose), by -> reshape(design.lines(next(design.noses(), design.nose, by), design.cabin, design.tail)));
                row("cabin", () -> CustomCar.shortName(design.cabin), by -> reshape(design.lines(design.nose, next(design.cabins(), design.cabin, by), design.tail)));
                row("tail", () -> CustomCar.shortName(design.tail), by -> reshape(design.lines(design.nose, design.cabin, next(design.tails(), design.tail, by))));
                if (design.canMoveEngine()) {
                    row("engine", () -> Component.translatable("gui.reikocars.frame_table.engine." + (design.rearEngine ? "rear" : "front")), by -> reshape(design.engineBehind(!design.rearEngine)));
                }
                row("behind", () -> Component.translatable("gui.reikocars.frame_table.behind." + behind.name().toLowerCase(Locale.ROOT)), by -> behind = next(Behind.values(), behind, by, null));
            }
            case LINES -> {
                row("corners", () -> Component.translatable("gui.reikocars.frame_table.corners." + (design.size(Line.SHARP) > 0 ? "sharp" : "round")), by -> reshape(design.with(Line.SHARP, 1 - design.size(Line.SHARP))));
                for (Line line : Line.values()) {
                    if (line != Line.SHARP && design.range(line)[1] > design.range(line)[0] && body.shell.lines.bends(line)) {
                        rows.add(new Row(line.displayName(), () -> size(line), by -> reshape(design.with(line, design.size(line) + by)), null, line, null));
                    }
                }
            }
            case SIZES -> {
                for (Measure size : design.measures()) {
                    if (!(size instanceof Line) && (!design.isBike() || !size.isWheel())) {
                        rows.add(new Row(design.nameOf(size), () -> size(size), by -> {
                            reshape(design.with(size, design.size(size) + by));
                        }, null, size,
                                design.isBike() ? Component.translatable("chassis.reikocars.stance." + size.id() + ".hint") : null));
                    }
                }
            }
            case TEST -> {
            }
        }
    }

    private static Component label(String key) {
        return Component.translatable("gui.reikocars.frame_table.row." + key);
    }

    private static Component hint(String key) {
        return Component.translatable("gui.reikocars.frame_table.row." + key + ".hint");
    }

    private void row(String key, Supplier<Component> value, IntConsumer step) {
        rows.add(new Row(label(key), value, step, null, null, hint(key)));
    }

    private static <T extends Enum<T>> T next(T[] all, T now, int by, @Nullable T but) {
        T out = all[Math.floorMod(now.ordinal() + by, all.length)];
        return out == but ? all[Math.floorMod(out.ordinal() + (by < 0 ? -1 : 1), all.length)] : out;
    }

    private static CarType next(List<CarType> all, CarType now, int by) {
        return all.get(Math.floorMod(all.indexOf(now) + by, all.size()));
    }

    private Component finish() {
        return design.finish < 2 ? Component.translatable("gui.reikocars.frame_table.finish." + (design.finish == FrameDesign.BARE ? "bare" : "car"))
                : Component.translatable("color.minecraft." + DyeColor.byId(design.finish - 2).getName());
    }

    /** Another body, with the tubes brought along to where that goes. */
    private void reshape(FrameDesign to) {
        change(Drafting.carry(design, to));
    }

    /** The next one of those there are of something on a motorcycle that's picked and not slid along. */
    private void turn(Stance which, int by) {
        int[] range = design.range(which);
        reshape(design.with(which, range[0] + Math.floorMod(design.size(which) + by - range[0], range[1] - range[0] + 1)));
    }

    /** "Tall", for a motorcycle's wheel, and so on. */
    private static Component wheel(BikeStance.Wheel wheel) {
        return Component.translatable("gui.reikocars.frame_table.wheel." + wheel.id());
    }

    /** A size as it'd be said: a wheel's across, a fork's lean in degrees, and anything else by how much it's more or less than it'd be, in blocks. */
    private Component size(Measure size) {
        int is = design.size(size);
        if (size == Stance.RAKE) {
            return Component.literal(Math.round(design.stance.rake) + "\u00b0");
        }
        if (size == Size.CABIN && design.isBus()) {
            return Component.literal(is == 0 ? "0" : String.format(Locale.ROOT, "%+d", is));
        }
        return size.isWheel() ? Component.literal(String.format(Locale.ROOT, "%.2f", is / 8.0F))
                : Component.literal(is == 0 ? "0" : String.format(Locale.ROOT, "%+.2f", is / 32.0F));
    }

    // ---------------------------------------------------------------- the mouse

    private int rowAt(double x, double y) {
        int i = Mth.floor((y - rowsY()) / rowHigh());
        return x < pageX() || x >= pageX() + wide() || i < 0 || i >= rows.size() ? -1 : i;
    }

    /** As high as there's room for between the pages' names and the two buttons. */
    private int rowHigh() {
        return page == Page.SIZES || page == Page.LINES ? Math.min(ROW, (imageHeight - 48 - TOP - 16) / Math.max(1, rows.size())) : ROW;
    }

    private static Component name(Page page) {
        return Component.translatable("gui.reikocars.frame_table.page." + page.name().toLowerCase(Locale.ROOT));
    }

    /** Where page {@code i}'s name starts, from the first's: each has as much room round it as the others. */
    private int pageFrom(int i) {
        int all = 0;
        int before = 0;
        List<Page> pages = pages();
        for (int j = 0; j < pages.size(); j++) {
            all += font.width(name(pages.get(j)));
            before += j < i ? font.width(name(pages.get(j))) : 0;
        }
        return before + (wide() + 1 - all) * i / pages.size();
    }

    private int pageAt(double x, double y) {
        if (x < pageX() || x >= pageX() + wide() || y < topPos + TOP || y >= topPos + TOP + 13) {
            return -1;
        }
        int i = pages().size() - 1;
        while (i > 0 && x < pageX() + pageFrom(i)) {
            i--;
        }
        return i;
    }

    private int toolAt(double x, double y) {
        int i = Mth.floor((y - topPos - TOP) / CELL);
        return x < leftPos + EDGE || x >= leftPos + EDGE + CELL - 1 || i < 0 || i >= Tool.ALL.length ? -1 : i;
    }

    /** The four ways to look at it, along the top of the board; and how much of the car's there, at the end of that. */
    private int cornerAt(double x, double y) {
        if (y < topPos + TOP + 2 || y >= topPos + TOP + 14) {
            return -1;
        }
        int i = Mth.floor((x - leftPos - BOARD - 2) / 32.0);
        return x >= boardRight() - 14 && x < boardRight() - 2 ? 4 : i >= 0 && i < 4 ? i : -1;
    }

    private boolean onBoard(double x, double y) {
        return x >= leftPos + BOARD && x < boardRight() && y >= topPos + TOP && y < boardBottom();
    }

    private void play(net.minecraft.sounds.SoundEvent sound, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.6F));
    }

    private void click(float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    private void pick(Tool which) {
        tool = which;
        start = -1;
        if (which != Tool.MOVE) {
            joint = -1;
            tube = -1;
        }
    }

    private void look(From from) {
        view.look(from);
    }

    /** Where the mouse is as a place for a joint, as far away as {@code through}: on the car's {@code left}, its mirror image. To a whole pixel, or with shift to half of one. */
    private Joint place(double mouseX, double mouseY, float[] through, boolean left) {
        float[] at = view.under(mouseX, mouseY, new float[] {left ? -through[0] : through[0], through[1], through[2]});
        float x = left ? -at[0] : at[0];
        // (Near the middle, that's where it's meant to be.)
        return snapped(x < 1.2F ? 0.0F : x, at[1], at[2], view.away());
    }

    private Joint snapped(float x, float y, float z, int kept) {
        float grid = hasShiftDown() ? 0.5F : 1.0F;
        float at = z - body.origin;
        int half = Math.round(FrameDesign.HALF);
        return new Joint(Math.max(0, kept == 0 ? Math.round(x * half) : Math.round(Math.round(x / grid) * grid * half)),
                Math.max(1, kept == 1 ? Math.round(y * half) : Math.round(Math.round(y / grid) * grid * half)),
                kept == 2 ? Math.round(at * half) : Math.round(Math.round(at / grid) * grid * half));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (name.isFocused() && !name.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
            name.setFocused(false);
        }
        int at = pageAt(mouseX, mouseY);
        if (at >= 0) {
            page = pages().get(at);
            if (page == Page.LINES && view.from == From.FRONT) {
                look(From.SIDE); // (from the front there aren't any)
            }
            showing = 0;
            fault = -1;
            fill();
            refresh();
            click(1.0F);
            return true;
        }
        at = toolAt(mouseX, mouseY);
        if (at >= 0) {
            pick(Tool.ALL[at]);
            click(1.0F);
            return true;
        }
        at = rowAt(mouseX, mouseY);
        if (at >= 0 && button <= 1) {
            Row row = rows.get(at);
            if (row.size != null && button == 0) {
                sliding = at;
                before = design;
                slide(mouseX);
            } else {
                boolean left = mouseX < pageX() + valueX() + 10 && mouseX >= pageX() + valueX();
                row.step.accept(button == 1 || left ? -1 : 1);
                click(1.0F);
            }
            refresh();
            return true;
        }
        if (page == Page.TEST && button == 0) {
            int pressed = faultAt(mouseX, mouseY);
            if (pressed >= 0) {
                fault = fault == pressed ? -1 : pressed;
                click(1.0F);
                return true;
            }
        }
        if (!onBoard(mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        at = cornerAt(mouseX, mouseY);
        if (at >= 0) {
            if (at == 4) {
                behind = next(Behind.values(), behind, 1, null);
            } else {
                look(new From[] {From.SIDE, From.TOP, From.FRONT, From.FREE}[at]);
            }
            click(1.0F);
            return true;
        }
        if (button != 0) {
            start = -1;
            turning = button == 1 && view.from == From.FREE;
            pushing = !turning;
            return true;
        }
        if (page == Page.LINES) {
            pulled = dotAt(mouseX, mouseY);
            if (pulled == null) {
                turning = view.from == From.FREE;
                pushing = !turning;
            } else {
                before = design;
                pulledFrom = view.under(mouseX, mouseY, pulled.at);
                click(1.3F);
            }
            return true;
        }
        use(view.at(design, body.origin, mouseX, mouseY), mouseX, mouseY);
        return true;
    }

    /** Does what the tool in the hand does to what's there. */
    private void use(Hit hit, double mouseX, double mouseY) {
        switch (tool) {
            case MOVE -> {
                joint = hit.joint();
                tube = hit.tube();
                if (!hit.isSomething()) {
                    turning = view.from == From.FREE;
                    pushing = !turning;
                    return;
                }
                before = design;
                dragging = false;
                startLeft = hit.left();
                grabbed = hit.at();
                if (tube >= 0) {
                    grabbedA = design.joints.get(design.tubes.get(tube).a());
                    grabbedB = design.joints.get(design.tubes.get(tube).b());
                }
                click(1.3F);
            }
            case TUBE -> draw(hit, mouseX, mouseY);
            case THICKEN -> {
                if (hit.tube() >= 0) {
                    change(Drafting.thicken(design, hit.tube(), gauge));
                    play(SoundEvents.CHAIN_PLACE, 1.0F + gauge.ordinal() * -0.12F);
                }
            }
            case CUT -> {
                if (hit.joint() >= 0) {
                    change(Drafting.rubOut(design, hit.joint()));
                    play(SoundEvents.CHAIN_BREAK, 1.2F);
                } else if (hit.tube() >= 0) {
                    change(Drafting.cut(design, hit.tube()));
                    play(SoundEvents.CHAIN_BREAK, 1.4F);
                }
            }
        }
    }

    /** Starts a tube where the mouse is, or runs it to there: to a joint, to a new one along another tube, or to one where there's nothing yet. */
    private void draw(Hit hit, double mouseX, double mouseY) {
        FrameDesign was = design;
        Drafting.Placed placed;
        boolean left = hit.left();
        if (hit.joint() >= 0) {
            placed = new Drafting.Placed(design, hit.joint());
        } else if (hit.tube() >= 0) {
            // (Along a tube that goes to the other side, it might be over there.)
            boolean past = hit.at()[0] < 0.0F;
            Joint joint = snapped(Math.abs(hit.at()[0]) < 1.2F && design.tubes.get(hit.tube()).across() ? 0.0F : Math.abs(hit.at()[0]), hit.at()[1], hit.at()[2], -1);
            placed = Drafting.split(design, hit.tube(), joint, past);
            left ^= past;
        } else {
            Joint from = start >= 0 ? design.joints.get(start) : null;
            float[] through = from == null ? new float[] {body.width * 0.6F, body.floor, body.origin} : new float[] {from.px(), from.py(), from.pz() + body.origin};
            float[] on = view.under(mouseX, mouseY, new float[] {startLeft && from != null ? -through[0] : through[0], through[1], through[2]});
            left = on[0] < 0.0F;
            placed = Drafting.place(design, place(mouseX, mouseY, through, left));
        }
        if (placed.joint() < 0) {
            showFeedback(Component.translatable("gui.reikocars.frame_table.full"), false);
            return;
        }
        if (start < 0) {
            begin(was, placed, left);
            return;
        }
        FrameDesign now = placed.design();
        boolean across = startLeft != left;
        if (start == placed.joint() && !across) {
            if (view.from != From.SIDE || now.joints.get(start).isMiddle()) {
                start = -1; // (clicked twice: that's the end of it)
                return;
            }
            across = true; // seen from the side, that's how to go straight across
        }
        if (now.tubes.size() >= FrameDesign.TUBES) {
            showFeedback(Component.translatable("gui.reikocars.frame_table.full"), false);
            return;
        }
        change(Drafting.join(now, start, placed.joint(), across, gauge));
        play(SoundEvents.CHAIN_PLACE, 1.0F);
        boolean straight = start == placed.joint();
        start = straight ? -1 : placed.joint();
        startLeft = left;
    }

    private void begin(FrameDesign was, Drafting.Placed placed, boolean left) {
        if (!placed.design().equals(was)) {
            change(placed.design());
        }
        start = placed.joint();
        startLeft = left;
        click(1.5F);
    }

    private void slide(double mouseX) {
        if (isBusy(mouseX, 0.0)) {
            return;
        }
        Measure size = rows.get(sliding).size;
        int[] range = design.range(size);
        float t = Mth.clamp((float) (mouseX - pageX() - 3) / (wide() - 6), 0.0F, 1.0F);
        int to = Math.round(Mth.lerp(t, range[0], range[1]));
        // (It catches where it'd be if nobody'd touched it.)
        to = !size.isWheel() && range[1] - range[0] > 12 && Math.abs(to) <= 1 ? 0 : to;
        if (to != design.size(size)) {
            carryOver(before.with(size, to));
        }
    }

    /** Whether it's too soon to lay it all out again, since the last time took as long as it did: if so, that's done in a moment. */
    private boolean isBusy(double mouseX, double mouseY) {
        lastX = mouseX;
        lastY = mouseY;
        owed = Util.getMillis() - carriedAt < 3L * carrying;
        return owed;
    }

    private void carryOver(FrameDesign to) {
        long start = Util.getMillis();
        take(Drafting.carry(before, to));
        carriedAt = Util.getMillis();
        carrying = carriedAt - start;
    }

    /** Does what there wasn't time for while the mouse was moving. */
    private void catchUp(boolean now) {
        if (owed && before != null) {
            carriedAt = now ? 0L : carriedAt;
            if (sliding >= 0) {
                slide(lastX);
            } else if (pulled != null) {
                pull(lastX, lastY);
            }
        }
    }

    // ---- the lines of something big ----

    /** The dots there are to pull about, from wherever it's being looked at. */
    private List<Dot> dots() {
        RigLines lines = body.shell == null ? null : body.shell.lines;
        if (lines == null) {
            return List.of();
        }
        int away = view.away();
        List<Dot> out = new ArrayList<>();
        for (Line line : Line.values()) {
            if (line == Line.SHARP || line == Line.LEAN_FRONT || line == Line.LEAN_BACK || design.range(line)[1] <= design.range(line)[0] || !lines.bends(line)) {
                continue;
            }
            float[] at = lines.dot(line);
            if (!line.isSide() && away != 1) {
                // (Leaning the front or the back of it is done with the end of its roof.)
                Line lean = line == Line.ROOF_FRONT ? Line.LEAN_FRONT : line == Line.ROOF_TAIL ? Line.LEAN_BACK : null;
                lean = lean == null || away == 2 || design.range(lean)[1] <= design.range(lean)[0] ? null : lean;
                out.add(new Dot(line, lean, new float[] {0.0F, at[0], lean == null ? at[1] : lines.dot(lean)[1]}));
            } else if (line.isSide() && away != 0) {
                out.add(new Dot(line, null, new float[] {at[0], body.belt, at[1]}));
                out.add(new Dot(line, null, new float[] {-at[0], body.belt, at[1]}));
            }
        }
        return out;
    }

    @Nullable
    private Dot dotAt(double mouseX, double mouseY) {
        Dot out = null;
        double best = NEAR_DOT;
        for (Dot dot : dots()) {
            Vector3f at = view.onScreen(dot.at);
            double far = Math.hypot(at.x - mouseX, at.y - mouseY);
            if (far < best) {
                best = far;
                out = dot;
            }
        }
        return out;
    }

    /** Has the dot that's been taken hold of go where the mouse is. */
    private void pull(double mouseX, double mouseY) {
        if (isBusy(mouseX, mouseY)) {
            return;
        }
        float[] to = view.under(mouseX, mouseY, pulled.at);
        float by = pulled.line.isSide() ? (to[0] - pulledFrom[0]) * Math.signum(pulled.at[0]) : to[1] - pulledFrom[1];
        FrameDesign now = before.with(pulled.line, before.size(pulled.line) + caught(before.size(pulled.line), Math.round(by * FrameDesign.HALF)));
        if (pulled.lean != null) {
            now = now.with(pulled.lean, before.size(pulled.lean) + caught(before.size(pulled.lean), Math.round((to[2] - pulledFrom[2]) * FrameDesign.HALF)));
        }
        if (!now.isShapedLike(design)) {
            carryOver(now);
        }
    }

    /** {@code by}, but for where that's as good as where it'd be if nobody'd touched it. */
    private static int caught(int from, int by) {
        return Math.abs(from + by) <= 1 ? -from : by;
    }

    private void drawLines(GuiGraphics graphics, int mouseX, int mouseY) {
        RigLines lines = body.shell == null ? null : body.shell.lines;
        if (lines == null) {
            return;
        }
        int away = view.away();
        if (away != 1) {
            for (Boolean ofHood : FrameDesign.isFlat(design.nose) ? new Boolean[] {false} : new Boolean[] {true, false}) {
                drawLine(graphics, lines.trace(false, ofHood), 0);
            }
        }
        if (away != 0) {
            drawLine(graphics, lines.trace(true, null), 1);
            drawLine(graphics, lines.trace(true, null), -1);
        }
        Dot near = pulled != null ? null : onBoard(mouseX, mouseY) ? dotAt(mouseX, mouseY) : null;
        for (Dot dot : dots()) {
            boolean held = pulled != null && pulled.line == dot.line && Math.signum(pulled.at[0]) == Math.signum(dot.at[0]);
            boolean here = near != null && near.line == dot.line && Math.signum(near.at[0]) == Math.signum(dot.at[0]);
            dot(graphics, view.onScreen(dot.at), held || here ? 3.0F : 2.0F, held ? PICKED : here ? POINTED : 0xFFFFFF);
        }
        if (near != null) {
            pointedAt = Component.translatable("gui.reikocars.frame_table.dot", near.line.displayName(), size(near.line));
        }
    }

    /** {@code side} is 1 or -1 for one that's seen from above, on that side; or 0 for one down the middle. */
    private void drawLine(GuiGraphics graphics, List<float[]> line, int side) {
        Vector3f last = null;
        for (float[] at : line) {
            Vector3f on = side == 0 ? view.onScreen(0.0F, at[0], at[1]) : view.onScreen(at[0] * side, body.belt, at[1]);
            if (last != null) {
                Ink.line(graphics, last.x, last.y, on.x, on.y, 1.2F, 0xE0000000 | PICKED);
            }
            last = on;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (sliding >= 0) {
            slide(mouseX);
            return true;
        }
        if (turning) {
            view.turn((float) dragX * 0.9F, (float) dragY * 0.7F);
            return true;
        }
        if (pushing) {
            view.push((float) dragX, (float) dragY);
            return true;
        }
        if (pulled != null) {
            pull(mouseX, mouseY);
            return true;
        }
        if (before != null && tool == Tool.MOVE && page != Page.LINES) {
            if (joint >= 0 && !dragging || tube >= 0 && !dragging) {
                dragging = true;
            }
            Joint to = place(mouseX, mouseY, grabbed, startLeft);
            if (joint >= 0) {
                FrameDesign moved = with(joint, to, -1, null);
                if (!moved.equals(design)) {
                    take(moved);
                }
            } else if (tube >= 0) {
                Joint from = snapped(Math.abs(grabbed[0]), grabbed[1], grabbed[2], view.away());
                int dx = grabbed[0] < 0.0F ? 0 : to.x() - from.x();
                int dy = to.y() - from.y();
                int dz = to.z() - from.z();
                Tube which = before.tubes.get(tube);
                FrameDesign moved = with(which.a(), by(grabbedA, dx, dy, dz), which.b(), by(grabbedB, dx, dy, dz));
                if (!moved.equals(design)) {
                    take(moved);
                }
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private static Joint by(Joint joint, int dx, int dy, int dz) {
        return new Joint(joint.isMiddle() ? 0 : Math.max(0, joint.x() + dx), Math.max(1, joint.y() + dy), joint.z() + dz);
    }

    /** What there was before, with one joint or two somewhere else. */
    private FrameDesign with(int a, Joint toA, int b, @Nullable Joint toB) {
        List<Joint> joints = new ArrayList<>(before.joints);
        joints.set(a, toA);
        if (b >= 0 && toB != null) {
            joints.set(b, toB);
        }
        return before.with(joints, before.tubes);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        catchUp(true);
        if (sliding < 0 && pulled == null && before != null && joint >= 0 && dragging) {
            // Let go of on top of another, it's one with that from then on.
            Drafting.Placed placed = Drafting.move(design, joint, design.joints.get(joint));
            if (!placed.design().equals(design)) {
                take(placed.design());
                joint = placed.joint();
                play(SoundEvents.CHAIN_PLACE, 1.3F);
            }
        }
        if (before != null) {
            if (!before.equals(design)) {
                remember(before);
            }
            before = null;
            stale = true;
        }
        sliding = -1;
        pulled = null;
        owed = false;
        turning = false;
        pushing = false;
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            rows.get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        if (onBoard(mouseX, mouseY)) {
            view.zoom((float) Math.pow(1.18, scrollY), mouseX, mouseY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!name.isFocused()) {
            if (Screen.hasControlDown() && (key == GLFW.GLFW_KEY_Z || key == GLFW.GLFW_KEY_Y)) {
                boolean again = key == GLFW.GLFW_KEY_Y || hasShiftDown();
                back(again ? redone : undone, again ? undone : redone);
                refresh();
                return true;
            }
            if (Screen.isCopy(key)) {
                copy.onPress();
                return true;
            }
            if (Screen.isPaste(key)) {
                paste.onPress();
                return true;
            }
            if ((key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) && (joint >= 0 || tube >= 0)) {
                change(joint >= 0 ? Drafting.rubOut(design, joint) : Drafting.cut(design, tube));
                joint = -1;
                tube = -1;
                play(SoundEvents.CHAIN_BREAK, 1.3F);
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE && start >= 0) {
                start = -1;
                return true;
            }
            if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_4) {
                look(new From[] {From.SIDE, From.TOP, From.FRONT, From.FREE}[key - GLFW.GLFW_KEY_1]);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void paste(@Nullable String text) {
        String code = text == null ? "" : text;
        FrameDesign shared = FrameDesign.shared(code);
        if (shared == null) {
            // A blueprint's code has the frame of the car on it.
            Blueprint blueprint = Blueprint.read(code).blueprint();
            TrailerDesign trailer = blueprint == null ? TrailerDesign.shared(code) : blueprint.build().work().form().trailer();
            if (trailer != null) {
                trailers(trailer);
                return;
            }
            shared = blueprint == null ? null : blueprint.build().work().form().design();
        }
        if (shared == null) {
            showFeedback(Component.translatable("gui.reikocars.frame_table.no_code"), false);
            return;
        }
        change(shared);
        startFrom();
        name.setValue(design.name);
        showFeedback(Component.translatable("gui.reikocars.wheels.pasted"), true);
        refresh();
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        for (Tool each : Tool.ALL) {
            int x = leftPos + EDGE;
            int y = topPos + TOP + each.ordinal() * CELL;
            boolean on = each == tool;
            graphics.fill(x, y, x + CELL - 1, y + CELL - 1, 0xFF373737);
            graphics.fill(x + 1, y + 1, x + CELL - 2, y + CELL - 2, on ? 0xFF2F5D86 : toolAt(mouseX, mouseY) == each.ordinal() ? 0xFFD7DCE3 : 0xFFAEB4BC);
            for (int j = 0; j < 9; j++) {
                for (int i = 0; i < 9; i++) {
                    if (each.picture[j].charAt(i) == '#') {
                        graphics.fill(x + 5 + i - 1, y + 5 + j - 1, x + 5 + i, y + 5 + j, on ? 0xFFFFFFFF : 0xFF25292E);
                    }
                }
            }
        }
        drawBoard(graphics, mouseX, mouseY);
        drawPage(graphics, mouseX, mouseY);
        drawCost(graphics);
    }

    private void drawBoard(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + BOARD;
        int y0 = topPos + TOP;
        int x1 = boardRight();
        int y1 = boardBottom();
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF000000 | PAPER, 0xFF0E2033);
        graphics.enableScissor(x0, y0, x1, y1);
        view.frame(body, x0, y0, x1, y1);
        if (view.from != From.FREE) {
            view.grid(graphics, PENCIL, STRONG);
        }
        if (behind != Behind.NOTHING) {
            view.body(graphics, bare, build(), 0xE8ECF0, PAPER, behind == Behind.CAR ? 0xA8 : 0x70);
        } else if (view.from == From.FREE) {
            view.grid(graphics, PENCIL, STRONG);
        }
        FrameTest now = test();
        over = before != null || page == Page.LINES || !onBoard(mouseX, mouseY) || cornerAt(mouseX, mouseY) >= 0 ? Hit.NOTHING : view.at(design, body.origin, mouseX, mouseY);
        Fault shown = page == Page.TEST && fault >= 0 && fault < now.faults.size() ? now.faults.get(fault) : null;
        boolean fits = now.design.tubes.equals(design.tubes) && now.design.joints.size() == design.joints.size();
        IntUnaryOperator colors = i -> i == tube || i == over.tube() ? i == tube ? PICKED : tool == Tool.CUT ? WRONG : POINTED
                : shown != null && fits && isAt(now, shown, i) ? WRONG
                : page == Page.TEST && fits && now.isSound() ? FrameTest.color(now.loads[i]) : color(design.tubes.get(i).gauge());
        float[] moved = null;
        boolean twisted = showing == 1;
        if (showing != 0 && fits && now.isSound()) {
            float[] whole = twisted ? now.twisted : now.loaded;
            float t = (Util.getMillis() - shownSince) / 1000.0F;
            float share = (twisted ? Mth.sin(t * 3.0F) : 0.5F - 0.5F * Mth.cos(t * 3.0F)) * SHOWN;
            moved = new float[whole.length];
            for (int i = 0; i < whole.length; i++) {
                moved[i] = Mth.clamp(whole[i] * share, -7.0F, 7.0F);
            }
        }
        view.tubes(graphics, design, body.origin, colors, moved, twisted);
        if (moved == null) {
            view.legs(graphics, now, 0x7F8894);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, FrameView.OVER);
        if (moved == null) {
            drawMounts(graphics, now, shown, mouseX, mouseY);
            if (page == Page.LINES) {
                drawLines(graphics, mouseX, mouseY);
            } else {
                drawJoints(graphics, now, shown);
            }
            if (tool == Tool.TUBE && start >= 0 && onBoard(mouseX, mouseY)) {
                drawNext(graphics, mouseX, mouseY);
            }
        }
        drawCorners(graphics, mouseX, mouseY);
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    /** What thick and thin tubes look like on the drawing. */
    private static int color(Gauge gauge) {
        return switch (gauge) {
            case THIN -> 0xF2F6FA;
            case STANDARD -> 0xC9DDF0;
            case HEAVY -> 0x9FC4E8;
            case BOX -> 0x7FAEDB;
        };
    }

    /** Whether tube {@code i} has something to do with what's wrong. */
    private static boolean isAt(FrameTest test, Fault fault, int i) {
        return switch (fault.what()) {
            case WEAK, SOMEBODY, ENGINE, WHEEL, TANK, FORK -> fault.where() == i;
            case LOOSE -> test.design.tubes.get(i).a() == fault.where() || test.design.tubes.get(i).b() == fault.where();
            default -> false;
        };
    }

    private void dot(GuiGraphics graphics, Vector3f at, float half, int color) {
        int x = Math.round(at.x - half);
        int y = Math.round(at.y - half);
        int wide = Math.round(half * 2.0F);
        graphics.fill(x - 1, y - 1, x + wide + 1, y + wide + 1, 0xFF0B1722);
        graphics.fill(x, y, x + wide, y + wide, 0xFF000000 | color);
    }

    private void drawJoints(GuiGraphics graphics, FrameTest now, @Nullable Fault shown) {
        for (int i = 0; i < design.joints.size(); i++) {
            Joint at = design.joints.get(i);
            for (int side = 1; side >= (at.isMiddle() ? 1 : -1); side -= 2) {
                Vector3f on = view.onScreen(at.px() * side, at.py(), at.pz() + body.origin);
                boolean here = over.joint() == i && over.left() == side < 0;
                boolean from = start == i && (startLeft == side < 0 || at.isMiddle());
                boolean wrong = shown != null && shown.what() == Fault.What.LOOSE && shown.where() == i;
                boolean picked = joint == i && (startLeft == side < 0 || at.isMiddle());
                dot(graphics, on, here || from || picked ? 2.5F : 1.5F, wrong || here && tool == Tool.CUT ? WRONG : from || picked ? PICKED : here ? POINTED : side < 0 ? 0xAFC3D6 : 0xFFFFFF);
            }
        }
    }

    /** What has to be held up, for as long as something doesn't, or while it's being tested. */
    private void drawMounts(GuiGraphics graphics, FrameTest now, @Nullable Fault shown, int mouseX, int mouseY) {
        for (int i = 0; i < now.mounts.size(); i++) {
            Mount mount = now.mounts.get(i);
            int which = i;
            boolean held = now.faults.stream().noneMatch(each -> each.what() == Fault.What.MOUNT && each.where() == which);
            if (held && page != Page.TEST) {
                continue;
            }
            for (int side = 1; side >= -1; side -= 2) {
                Vector3f at = view.onScreen(mount.x() * side, mount.y(), mount.z());
                float half = !held && Util.getMillis() / 350L % 2L == 0L ? 3.5F : 2.5F;
                int color = held ? 0xFF7BD88F : 0xFF000000 | WRONG;
                Ink.patch(graphics, at.x, at.y - half - 1, at.x - half - 1, at.y, at.x, at.y + half + 1, at.x + half + 1, at.y, 0xFF0B1722);
                Ink.patch(graphics, at.x, at.y - half, at.x - half, at.y, at.x, at.y + half, at.x + half, at.y, color);
                if (Math.hypot(at.x - mouseX, at.y - mouseY) < 5.0) {
                    pointedAt = Component.translatable("gui.reikocars.frame_table.mount." + (held ? "held" : "loose"), mount.what().displayName());
                }
            }
        }
    }

    @Nullable
    private Component pointedAt;

    /** The tube that's being run, to where the mouse is. */
    private void drawNext(GuiGraphics graphics, int mouseX, int mouseY) {
        Joint from = design.joints.get(start);
        Vector3f a = view.onScreen(from.px() * (startLeft ? -1 : 1), from.py(), from.pz() + body.origin);
        Vector3f b = new Vector3f(mouseX, mouseY, 0.0F);
        if (over.joint() >= 0) {
            Joint to = design.joints.get(over.joint());
            b = view.onScreen(to.px() * (over.left() ? -1 : 1), to.py(), to.pz() + body.origin);
        } else if (over.tube() < 0) {
            float[] through = {from.px(), from.py(), from.pz() + body.origin};
            boolean left = view.under(mouseX, mouseY, new float[] {startLeft ? -through[0] : through[0], through[1], through[2]})[0] < 0.0F;
            Joint to = place(mouseX, mouseY, through, left);
            b = view.onScreen(to.px() * (left ? -1 : 1), to.py(), to.pz() + body.origin);
            dot(graphics, b, 1.5F, PICKED);
        }
        Ink.line(graphics, a.x, a.y, b.x, b.y, Math.max(1.0F, design.half(gauge) * view.scale()), 0xC0000000 | PICKED);
    }

    private void drawCorners(GuiGraphics graphics, int mouseX, int mouseY) {
        int at = cornerAt(mouseX, mouseY);
        String[] names = {"side", "top", "front", "free"};
        From[] ways = {From.SIDE, From.TOP, From.FRONT, From.FREE};
        for (int i = 0; i < 4; i++) {
            int x = leftPos + BOARD + 2 + i * 32;
            int y = topPos + TOP + 2;
            graphics.fill(x, y, x + 31, y + 12, view.from == ways[i] ? 0xF03A6FA0 : at == i ? 0xE0324A62 : 0xC0162A3E);
            Component name = Component.translatable("gui.reikocars.frame_table.view." + names[i]);
            graphics.drawString(font, name, x + 16 - font.width(name) / 2, y + 2, view.from == ways[i] ? 0xFFFFFFFF : 0xFFB9CBDC, false);
        }
        int x = boardRight() - 14;
        int y = topPos + TOP + 2;
        graphics.fill(x, y, x + 12, y + 12, at == 4 ? 0xE0324A62 : 0xC0162A3E);
        int shade = behind == Behind.CAR ? 0xFFFFFFFF : behind == Behind.WORKS ? 0xFF8FB3D3 : 0xFF4A6177;
        if (design.isBike()) {
            graphics.fill(x + 3, y + 5, x + 9, y + 7, shade);
            graphics.fill(x + 8, y + 2, x + 9, y + 9, shade);
            graphics.fill(x + 1, y + 7, x + 4, y + 10, shade);
            graphics.fill(x + 8, y + 7, x + 11, y + 10, shade);
            return;
        }
        graphics.fill(x + 3, y + 3, x + 8, y + 6, shade);
        graphics.fill(x + 1, y + 5, x + 11, y + 8, shade);
        graphics.fill(x + 2, y + 8, x + 5, y + 10, shade);
        graphics.fill(x + 7, y + 8, x + 10, y + 10, shade);
    }

    // ---- what's at the right ----

    /** Where what a row's set to starts: its arrow back's there. */
    private int valueX() {
        return 50;
    }

    private void drawPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = pageX();
        int y = topPos + TOP;
        int hovered = pageAt(mouseX, mouseY);
        for (int i = 0; i < pages().size(); i++) {
            Page each = pages().get(i);
            int from = x + pageFrom(i);
            int to = x + pageFrom(i + 1) - 1;
            boolean on = each == page;
            graphics.fill(from, y, to, y + 13, 0xFF373737);
            graphics.fill(from + 1, y + 1, to - 1, y + 12, on ? 0xFF2F5D86 : hovered == i ? 0xFFD7DCE3 : 0xFFAEB4BC);
            Component name = name(each);
            graphics.drawString(font, name, (from + to - font.width(name)) / 2 + 1, y + 3, on ? 0xFFFFFFFF : 0xFF25292E, false);
        }
        int row = rowAt(mouseX, mouseY);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).size == null) {
                drawPicker(graphics, rows.get(i), rowsY() + i * rowHigh(), i == row, mouseX);
            } else {
                drawSlider(graphics, rows.get(i), rowsY() + i * rowHigh(), i == row || i == sliding);
            }
        }
        int under = rowsY() + rows.size() * ROW + 4;
        switch (page) {
            case TUBES -> drawFacts(graphics, x, under);
            case TEST -> drawTest(graphics, x, rowsY());
            case BODY -> wrapped(graphics, Component.translatable("gui.reikocars.frame_table.body.about" + (design.isBike() ? ".bike" : design.isHeavy() ? ".heavy" : "")), x, under, DIM, under(under));
            default -> {
            }
        }
    }

    /** How many lines there's room for from {@code y} down to the buttons. */
    private int under(int y) {
        return Math.max(0, (topPos + imageHeight - 48 - y) / 9);
    }

    private void drawPicker(GuiGraphics graphics, Row row, int y, boolean hovered, int mouseX) {
        int from = pageX() + valueX();
        int to = pageX() + wide();
        int high = rowHigh();
        int text = y + (high > 11 ? 2 : 1);
        graphics.drawString(font, fit(row.label, valueX() - 3), pageX(), text, LABEL_COLOR, false);
        graphics.fill(from, y, to, y + high - 1, 0xFF555555);
        graphics.fill(from + 1, y + 1, to - 1, y + high - 2, hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
        boolean left = hovered && mouseX < from + 10;
        graphics.drawString(font, "<", from + 3, text, left ? 0xFF000000 : DIM, false);
        graphics.drawString(font, ">", to - 7, text, hovered && !left ? 0xFF000000 : DIM, false);
        Component value = fit(row.value.get(), to - from - 20 - (row.chip == null ? 0 : 9));
        int x = from + (to - from - font.width(value)) / 2 + 1;
        if (row.chip != null) {
            graphics.fill(x - 6, y + 2, x + 1, y + ROW - 3, 0xFF202020);
            graphics.fill(x - 5, y + 3, x, y + ROW - 4, 0xFF000000 | row.chip.getAsInt());
            x += 4;
        }
        graphics.drawString(font, value, x, text, 0xFF202020, false);
    }

    private void drawSlider(GuiGraphics graphics, Row row, int y, boolean hovered) {
        int from = pageX();
        int to = pageX() + wide();
        int[] range = design.range(row.size);
        boolean stuck = range[1] <= range[0];
        int is = design.size(row.size);
        int high = rowHigh() - 1;
        graphics.fill(from, y, to, y + high, stuck ? 0xFFB2B5BA : hovered ? 0xFFE4E8EE : 0xFFBDC1C7);
        graphics.fill(from, y + high - 2, to, y + high, stuck ? 0xFFA0A3A8 : 0xFF777C83);
        if (!stuck) {
            int x = from + 3 + Math.round((wide() - 6) * (float) (is - range[0]) / (range[1] - range[0]));
            int zero = row.size.isWheel() ? from : from + 3 + Math.round((wide() - 6) * (float) (Mth.clamp(0, range[0], range[1]) - range[0]) / (range[1] - range[0]));
            graphics.fill(Math.min(x, zero), y + high - 2, Math.max(x, zero), y + high, hovered ? 0xFF4F93CC : 0xFF3F78A8);
            graphics.fill(x - 2, y + high - 4, x + 2, y + high, 0xFF17324A);
            graphics.fill(x - 1, y + high - 3, x + 1, y + high - 1, 0xFFEAF2F9);
        }
        Component value = row.value.get();
        graphics.drawString(font, fit(row.label, wide() - 12 - font.width(value)), from + 2, y + (high > 11 ? 1 : 0), stuck ? DIM : 0xFF202020, false);
        graphics.drawString(font, value, to - 2 - font.width(value), y + (high > 11 ? 1 : 0), stuck ? DIM : 0xFF202020, false);
    }

    private int wrapped(GuiGraphics graphics, Component text, int x, int y, int color, int most) {
        List<FormattedCharSequence> lines = font.split(text, wide());
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), x, y + i * 9, color, false);
        }
        return y + Math.min(most, lines.size()) * 9;
    }

    private void drawFacts(GuiGraphics graphics, int x, int y) {
        FrameTest now = test();
        int at = wrapped(graphics, Component.translatable("gui.reikocars.frame_table.facts", design.joints.size(), design.tubes.size(), Math.round(now.length)), x, y, DIM, under(y));
        at = wrapped(graphics, Component.translatable("gui.reikocars.frame_table.weight", Math.round(now.mass), stiff(now)), x, at + 2, DIM, under(at + 2));
        // What there is to say about where it's up to: what's wrong with it, or how the tool's used.
        Fault worst = now.faults.stream().filter(Fault::isBad).findFirst().orElse(now.faults.isEmpty() ? null : now.faults.getFirst());
        wrapped(graphics, worst == null ? Component.translatable("gui.reikocars.frame_table.sound") : worst.text(), x, at + 5, worst == null ? GOOD : worst.isBad() ? BAD : FAIR, under(at + 5));
    }

    private static Component stiff(FrameTest test) {
        return !test.isSound() ? Component.literal("?") : FrameTest.stiffWord(test.stiffness / test.scale());
    }

    /** Where each thing that's wrong is written: how far down, and to where. */
    private final List<int[]> faultsAt = new ArrayList<>();

    private int faultAt(double x, double y) {
        for (int i = 0; i < faultsAt.size(); i++) {
            if (x >= pageX() && x < pageX() + wide() && y >= faultsAt.get(i)[0] && y < faultsAt.get(i)[1]) {
                return i;
            }
        }
        return -1;
    }

    private void drawTest(GuiGraphics graphics, int x, int y) {
        FrameTest now = test();
        boolean sound = now.isSound();
        y = bar(graphics, x, y, "stiffness", sound ? (float) (Math.log(Math.max(400.0, now.stiffness / now.scale()) / 400.0) / Math.log(100.0)) : 0.0F,
                sound ? String.format(Locale.ROOT, "%,d", Math.round(now.stiffness / 50.0) * 50) : "?");
        y = bar(graphics, x, y, "strength", sound ? (float) Mth.clamp(now.strength / 3.0, 0.0, 1.0) : 0.0F, sound ? String.format(Locale.ROOT, "%.1fx", Math.min(99.0, now.strength)) : "?");
        if (design.isBike()) {
            y = bar(graphics, x, y, "light", (float) Mth.clamp((42.0 - now.mass) / 30.0, 0.0, 1.0), Math.round(now.mass) + " kg");
            y = steering(graphics, x, y);
        } else {
            y = bar(graphics, x, y, "guard", (float) now.guard, Math.round(now.guard * 100.0) + "%");
            y = bar(graphics, x, y, "light", (float) Mth.clamp((design.isHeavy() ? 2100.0 - now.mass : (420.0 - now.mass) * 5.0) / 1650.0, 0.0, 1.0), Math.round(now.mass) + " kg");
            if (design.isHeavy()) {
                double slips = body.shell.lines.slips();
                y = bar(graphics, x, y, "wind", (float) Mth.clamp((slips + 0.4) / 1.4, 0.0, 1.0), String.format(Locale.ROOT, "%+d%%", Math.round(slips * 20.0)));
            }
        }
        if (sound) {
            y = wrapped(graphics, Component.translatable("gui.reikocars.frame_table.sag", String.format(Locale.ROOT, "%.1f", now.sag)), x, y, DIM, 2) + 2;
        }
        faultsAt.clear();
        if (now.faults.isEmpty()) {
            wrapped(graphics, Component.translatable("gui.reikocars.frame_table.sound"), x, y, GOOD, under(y));
        }
        for (int i = 0; i < now.faults.size() && under(y) > 0; i++) {
            Fault each = now.faults.get(i);
            int to = wrapped(graphics, Component.literal(fault == i ? "> " : "- ").append(each.text()), x, y, each.isBad() ? BAD : FAIR, under(y));
            faultsAt.add(new int[] {y, to});
            y = to + 1;
        }
    }

    /** How it steers: from quick, at the left, to steady. Neither's wrong, so there's only a mark on it. */
    private int steering(GuiGraphics graphics, int x, int y) {
        BikeStance is = design.stance;
        Component says = Component.translatable("chassis.reikocars.steers." + FrameTest.steers(is));
        graphics.drawString(font, fit(Component.translatable("gui.reikocars.frame_table.bar.steering"), wide() - 6 - font.width(says)), x, y, LABEL_COLOR, false);
        graphics.drawString(font, says, x + wide() - font.width(says), y, DIM, false);
        graphics.fill(x, y + 9, x + wide(), y + 13, 0xFF555555);
        graphics.fill(x + 1, y + 10, x + wide() - 1, y + 12, 0xFF8FB3D3);
        int at = x + 2 + Math.round((wide() - 5) * Mth.clamp(is.trail() / 5.0F, 0.0F, 1.0F));
        graphics.fill(at - 1, y + 8, at + 2, y + 14, 0xFF17324A);
        graphics.fill(at, y + 9, at + 1, y + 13, 0xFFEAF2F9);
        return wrapped(graphics, Component.translatable("gui.reikocars.frame_table.trail", Math.round(is.trail() * 100.0F / 16.0F)), x, y + 16, DIM, 2) + 2;
    }

    private int bar(GuiGraphics graphics, int x, int y, String key, float share, String says) {
        Component label = Component.translatable("gui.reikocars.frame_table.bar." + key);
        graphics.drawString(font, fit(label, wide() - 6 - font.width(says)), x, y, LABEL_COLOR, false);
        graphics.drawString(font, says, x + wide() - font.width(says), y, DIM, false);
        graphics.fill(x, y + 9, x + wide(), y + 13, 0xFF555555);
        graphics.fill(x + 1, y + 10, x + 1 + Math.round((wide() - 2) * Mth.clamp(share, 0.0F, 1.0F)), y + 12, share < 0.25F ? 0xFFE0685A : share < 0.45F ? 0xFFE8B94A : 0xFF62C77F);
        return y + 16;
    }

    private void drawCost(GuiGraphics graphics) {
        FrameTest now = test();
        ItemStack tubes = new ItemStack(FrameTableBlockEntity.tube(design.metal));
        int have = menu.carried(design.metal);
        boolean free = minecraft.player.hasInfiniteMaterials();
        String much = free ? "x" + now.tubing : have + "/" + now.tubing;
        int x = boardRight() - 20 - font.width(much);
        int y = topPos + imageHeight - 23;
        graphics.renderFakeItem(tubes, x, y);
        graphics.drawString(font, much, x + 18, y + 5, free || have >= now.tubing ? LABEL_COLOR : BAD, false);
        costX = x;
    }

    private int costX;

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        // Under the board: what's under the mouse, or what the tool in the hand does.
        Component says = page == Page.LINES ? Component.translatable("gui.reikocars.frame_table.lines") : Component.translatable("gui.reikocars.frame_table.tool." + tool.id() + (tool == Tool.TUBE && start >= 0 ? ".to" : ""));
        if (over.joint() >= 0 && design.joints.size() > over.joint()) {
            Joint at = design.joints.get(over.joint());
            says = Component.translatable("gui.reikocars.frame_table.at", blocks(at.px()), blocks(at.py()), blocks(at.pz() + body.origin - body.nose));
        } else if (over.tube() >= 0 && design.tubes.size() > over.tube()) {
            Tube is = design.tubes.get(over.tube());
            float[] a = FrameView.point(design, 0.0F, is.a(), 1);
            float[] b = FrameView.point(design, 0.0F, is.b(), is.across() ? -1 : 1);
            says = Component.translatable("gui.reikocars.frame_table.tube", is.gauge().displayName(), blocks((float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]))));
        }
        int wide = boardRight() - leftPos - EDGE;
        List<FormattedCharSequence> lines = font.split(says, wide);
        if (!lines.isEmpty() && !hasFeedback()) {
            graphics.drawString(font, lines.getFirst(), EDGE, imageHeight - 38, DIM, false);
        }
        drawFeedback(graphics, EDGE, imageHeight - 38, LABEL_COLOR);
    }

    private long feedbackSince = -10_000L;

    @Override
    public void showFeedback(Component message, boolean success) {
        super.showFeedback(message, success);
        feedbackSince = Util.getMillis();
    }

    /** Whether there's something to tell that's just happened. */
    private boolean hasFeedback() {
        if (Util.getMillis() - feedbackSince > 3500L) {
            clearFeedback();
            return false;
        }
        return true;
    }

    private static String blocks(float pixels) {
        return String.format(Locale.ROOT, "%.2f", pixels / 16.0F);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        pointedAt = null;
        super.render(graphics, mouseX, mouseY, partialTick);
        int at = toolAt(mouseX, mouseY);
        int row = rowAt(mouseX, mouseY);
        if (pointedAt != null) {
            graphics.renderTooltip(font, pointedAt, mouseX, mouseY);
        } else if (at >= 0) {
            graphics.renderTooltip(font, font.split(Component.translatable("gui.reikocars.frame_table.tool." + Tool.ALL[at].id() + ".hint"), 190), mouseX, mouseY);
        } else if (row >= 0 && rows.get(row).hint != null && (mouseX < pageX() + valueX() || rows.get(row).size != null && sliding < 0)) {
            graphics.renderTooltip(font, font.split(rows.get(row).hint, 190), mouseX, mouseY);
        } else if (onBoard(mouseX, mouseY) && cornerAt(mouseX, mouseY) == 4) {
            graphics.renderTooltip(font, Component.translatable("gui.reikocars.frame_table.behind.hint"), mouseX, mouseY);
        } else if (mouseX >= costX && mouseX < boardRight() && mouseY >= topPos + imageHeight - 24 && mouseY < topPos + imageHeight - 6) {
            graphics.renderTooltip(font, FrameTableBlockEntity.tube(design.metal).getDescription(), mouseX, mouseY);
        } else if (cut.isMouseOver(mouseX, mouseY) && !cut.active) {
            FrameTest now = test();
            graphics.renderTooltip(font, font.split(now.isSound() ? Component.translatable("gui.reikocars.frame_table.needs", now.tubing, FrameTableBlockEntity.tube(design.metal).getDescription())
                    : Component.translatable("gui.reikocars.frame_table.not_sound"), 190), mouseX, mouseY);
        }
    }

    // ---------------------------------------------------------------- for showing it off

    /** Pulls the dot called {@code line} that far over the screen, the way somebody would. */
    public void demoPull(String line, double byX, double byY) {
        Dot dot = dots().stream().filter(each -> each.line.id().equals(line)).findFirst().orElseThrow();
        Vector3f at = view.onScreen(dot.at);
        mouseClicked(at.x, at.y, 0);
        for (int i = 1; i <= 4; i++) {
            mouseDragged(at.x + byX * i / 4.0, at.y + byY * i / 4.0, 0, byX / 4.0, byY / 4.0);
        }
        mouseReleased(at.x + byX, at.y + byY, 0);
        refresh();
    }

    public FrameDesign demoDesign() {
        return design;
    }

    /** Clicks on row {@code i} at the right. */
    public void demoStep(int i) {
        rows.get(i).step.accept(1);
        refresh();
    }

    /** Has {@code shown} on the board, looked at from {@code from} (0 to 3) with {@code page} (0 to 3, or 4 for its lines) open. */
    public void demo(FrameDesign shown, int from, int page, int behind, int showing) {
        take(shown);
        startFrom();
        name.setValue(shown.name);
        look(new From[] {From.SIDE, From.TOP, From.FRONT, From.FREE}[from]);
        FrameTableScreen.page = Page.values()[page];
        FrameTableScreen.behind = Behind.values()[behind];
        this.showing = showing;
        this.shownSince = Util.getMillis() - 520L;
        fill();
        refresh();
    }
}
