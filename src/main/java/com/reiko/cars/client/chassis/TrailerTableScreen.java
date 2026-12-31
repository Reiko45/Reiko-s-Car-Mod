package com.reiko.cars.client.chassis;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.chassis.TrailerDesign.Dot;
import com.reiko.cars.chassis.TrailerDesign.Hitch;
import com.reiko.cars.chassis.TrailerDesign.Line;
import com.reiko.cars.chassis.TrailerTemplate;
import com.reiko.cars.chassis.TrailerTest;
import com.reiko.cars.chassis.TrailerTest.Fault;
import com.reiko.cars.client.chassis.FrameView.From;
import com.reiko.cars.client.custom.CustomLook;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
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
 * A Frame Table's screen when what's on it is a trailer: from its side there's the line of its floor and that of a roof, and from above the
 * line of its edge, over a picture of the trailer that comes of it. Those are pulled about by their dots, its wheels are slid along under it,
 * and its hitch and its tail pulled out or in. At the right there's what shape it starts from, its wheels, what it's made of, and how it does
 * when it's loaded.
 */
public final class TrailerTableScreen extends ShopScreenBase<FrameTableMenu> {
    private static final int EDGE = 8;
    private static final int TOP = 20;
    private static final int CELL = 19;
    private static final int BOARD = EDGE + CELL + 4;
    private static final int PAGE = 124;
    private static final int ROW = 13;
    private static final int DIM = 0xFF5B6470;
    private static final int GOOD = 0xFF2E8B57;
    private static final int BAD = 0xFFB3261E;
    private static final int FAIR = 0xFF8A6A12;
    private static final int PAPER = 0x15304A;
    private static final int PENCIL = 0x24FFFFFF;
    private static final int STRONG = 0x60BFE3FF;
    private static final int PICKED = 0x6FE3FF;
    private static final int POINTED = 0xFFE07A;
    private static final int WRONG = 0xFF6A58;
    private static final int UNDOS = 60;
    /** As far out as anything on a road can go. */
    private static final float ROAD = 22.2F;

    /** What's in the hand. */
    private enum Tool {
        MOVE("....#....", "...###...", "..#.#.#..", ".#..#..#.", "#########", ".#..#..#.", "..#.#.#..", "...###...", "....#...."),
        DOT("....#....", "....#....", "....#....", "....#....", "#########", "....#....", "....#....", "....#....", "....#...."),
        BEND("...###...", ".##...##.", ".#.....#.", "#.......#", "#.......#", "#.......#", "#.......#", "#.......#", "#.......#"),
        RUB("##.....##", ".##...##.", "..##.##..", "...###...", "....#....", "..##.##..", ".#..#..#.", ".#..#..#.", "..##.##..");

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
        SHAPE, WHEELS, FRAME, TEST;

        private static final Page[] ALL = values();
    }

    /** What's on it, in the picture: a closed body, low sides, only what it rolls on, or it isn't there. */
    private enum With {
        BODY, SIDES, FRAME, NOTHING
    }

    /** What the mouse can take hold of. */
    private enum Sort {
        NOTHING, DOT, LINE, AXLE, COUPLER, END
    }

    /** What's under the mouse: which line and which of its dots, or which axle; and for its edge, which side that's on. */
    private record Hold(Sort sort, @Nullable Line line, int which, int side) {
        private static final Hold NOTHING = new Hold(Sort.NOTHING, null, -1, 1);

        private boolean is(Sort sort, @Nullable Line line, int which) {
            return this.sort == sort && this.line == line && this.which == which;
        }
    }

    /** Something at the right that's picked from a few, or if it has a {@code range} slid along. */
    private record Row(Component label, Supplier<Component> value, IntConsumer step, @Nullable IntSupplier chip, @Nullable int[] range, @Nullable IntSupplier at, @Nullable IntFunction<TrailerDesign> to,
            Component hint) {
    }

    // What was last picked, for the next time.
    private static Tool tool = Tool.MOVE;
    private static Page page = Page.SHAPE;
    private static With with = With.BODY;
    private static TrailerTemplate template = TrailerTemplate.UTILITY;

    private TrailerDesign design;
    private TrailerTest test;
    private Build build;
    /** What the picture of it's of, and since when. */
    @Nullable
    private TrailerDesign pictured;
    private long picturedSince;

    private final Deque<TrailerDesign> undone = new ArrayDeque<>();
    private final Deque<TrailerDesign> redone = new ArrayDeque<>();
    /** How it was before whatever the mouse is in the middle of. */
    @Nullable
    private TrailerDesign before;
    private boolean dirty;
    private int sinceSent;

    private final FrameView view = new FrameView();
    private Hold over = Hold.NOTHING;
    private Hold held = Hold.NOTHING;
    /** The dot that was last touched, for the Delete key. */
    private Hold picked = Hold.NOTHING;
    private float[] grabbed;
    private boolean turning;
    private boolean pushing;
    private int sliding = -1;
    private int fault = -1;

    private final List<Row> rows = new ArrayList<>();
    private EditBox name;
    private Button undo;
    private Button redo;
    private Button copy;
    private Button paste;
    private Button cut;
    private Button first;
    private Button second;

    private TrailerTableScreen(FrameTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 410, 226);
        TrailerDesign was = menu.lastTrailer != null ? menu.lastTrailer : menu.trailer();
        take(was != null ? was : TrailerTemplate.fresh());
        TrailerTemplate laid = TrailerTemplate.in(design);
        template = laid == null ? template : laid;
        view.look(From.SIDE);
    }

    /** A Frame Table's screen, for whatever sort of thing is on it. */
    public static ShopScreenBase<FrameTableMenu> of(FrameTableMenu menu, Inventory inventory, Component title) {
        return menu.trailer() != null ? new TrailerTableScreen(menu, inventory, title) : new FrameTableScreen(menu, inventory, title);
    }

    /** One that goes on with {@code now}, or with what was there of a trailer before, after there was a car on it. */
    static TrailerTableScreen with(FrameTableMenu menu, Inventory inventory, Component title, @Nullable TrailerDesign now) {
        menu.lastTrailer = now != null ? now : menu.lastTrailer;
        return new TrailerTableScreen(menu, inventory, title);
    }

    /** Puts this away for one that's about cars and motorcycles, with {@code now} on it. */
    private void frames(FrameDesign now) {
        menu.lastTrailer = design;
        minecraft.setScreen(FrameTableScreen.with(menu, minecraft.player.getInventory(), title, now));
    }

    // ---------------------------------------------------------------- the design

    private void take(TrailerDesign now) {
        design = now;
        test = TrailerTest.of(now);
        dirty = true;
        fault = -1;
        picked = picked.sort == Sort.DOT && picked.which < now.dots(picked.line).size() ? picked : Hold.NOTHING;
    }

    /** Has it as {@code now} from here on; what it was can be had back. */
    private boolean change(TrailerDesign now) {
        if (now.equals(design)) {
            return false;
        }
        remember(design);
        take(now);
        return true;
    }

    private void remember(TrailerDesign was) {
        undone.push(was);
        if (undone.size() > UNDOS) {
            undone.removeLast();
        }
        redone.clear();
    }

    private void back(Deque<TrailerDesign> from, Deque<TrailerDesign> to) {
        if (!from.isEmpty()) {
            to.push(design);
            take(from.pop());
            name.setValue(design.name);
            click(1.0F);
        }
    }

    /** Has the picture of it be of how it is now, or of how it was only just now: there's a lot to make. */
    private void picture() {
        long now = Util.getMillis();
        if (build == null || !design.equals(pictured) && (before == null || now - picturedSince > 60L)) {
            String wheels = design.outside ? " tfender_round" : " tfender_flaps";
            build = ExampleTrailers.over(design, 0xE8ECF0, switch (with) {
                case BODY -> "side_box gate_doors" + wheels;
                case SIDES -> "side_rail gate_ramp" + wheels;
                default -> wheels.strip();
            });
            pictured = design;
            picturedSince = now;
        }
    }

    private void send(boolean cut) {
        PacketDistributor.sendToServer(new FrameWorkPayload(design, cut));
        dirty = false;
        sinceSent = 0;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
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
        return leftPos + imageWidth - EDGE - PAGE - 5;
    }

    private int boardBottom() {
        return topPos + imageHeight - 43;
    }

    private int pageX() {
        return leftPos + imageWidth - EDGE - PAGE;
    }

    private int rowsY() {
        return topPos + TOP + 16;
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.trailer_table." + key, with);
    }

    /** What's said on a car's as well. */
    private static Component shared(String key, Object... with) {
        return Component.translatable("gui.reikocars.frame_table." + key, with);
    }

    @Override
    protected void init() {
        imageWidth = Mth.clamp(width - 10, 330, 560);
        imageHeight = Mth.clamp(height - 8, 222, 350);
        super.init();
        int nameWide = Math.min(140, imageWidth - 2 * EDGE - font.width(title) - 12);
        name = addRenderableWidget(new EditBox(font, leftPos + imageWidth - EDGE - nameWide, topPos + 4, nameWide, 13, shared("name")));
        name.setMaxLength(TrailerDesign.NAME);
        name.setValue(design.name);
        name.setHint(shared("name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setResponder(text -> {
            TrailerDesign named = design.named(text);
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
        cut = addRenderableWidget(Button.builder(shared("cut_it"), button -> {
            send(true);
            play(SoundEvents.SMITHING_TABLE_USE, 1.2F);
            showFeedback(say("done"), true);
        }).bounds(pageX(), y, PAGE, 18).build());
        int half = (PAGE - 2) / 2;
        first = addRenderableWidget(Button.builder(Component.empty(), button -> press(0)).bounds(pageX(), topPos + imageHeight - 45, half, 16).build());
        second = addRenderableWidget(Button.builder(Component.empty(), button -> press(1)).bounds(pageX() + half + 2, topPos + imageHeight - 45, half, 16).build());
        fill();
        refresh();
    }

    private Button small(int x, int y, int wide, String key, Button.OnPress press) {
        Button button = addRenderableWidget(Button.builder(shared(key), press).bounds(x, y, wide, 18).build());
        button.setTooltip(Tooltip.create(key.equals("paste") ? say("paste.hint") : shared(key + ".hint")));
        return button;
    }

    private void refresh() {
        undo.active = !undone.isEmpty();
        redo.active = !redone.isEmpty();
        cut.active = test.isSound() && (minecraft.player.hasInfiniteMaterials() || menu.carried(design.metal) >= test.tubing);
        boolean shape = page == Page.SHAPE;
        first.setMessage(shape ? shared("lay_out") : say("fit"));
        second.setMessage(shape ? shared("surprise") : say("balance"));
        first.setTooltip(Tooltip.create(say(shape ? "lay_out.hint" : "fit.hint")));
        second.setTooltip(Tooltip.create(say(shape ? "surprise.hint" : "balance.hint")));
        first.active = shape || !test.faults.isEmpty();
    }

    /** One of the two buttons under what's at the right. */
    private void press(int which) {
        if (page == Page.SHAPE) {
            change(which == 0 ? template.on(design) : TrailerTemplate.surprise(design, minecraft.level.random));
        } else {
            change(which == 0 ? TrailerTest.righted(design) : TrailerTest.balanced(design));
        }
        fill();
        refresh();
    }

    // ---- what's at the right ----

    private void fill() {
        rows.clear();
        switch (page) {
            case SHAPE -> {
                rows.add(new Row(shared("row.kind"), () -> shared("kind.trailer"), by -> {
                    // (Whatever there was of one of those, if there was any.)
                    boolean bike = by < 0;
                    FrameDesign was = menu.lastFrame != null ? menu.lastFrame : menu.design();
                    FrameDesign fresh = FrameDesign.blank(bike ? CarType.BOBBER_FRAME : CarType.MIDSIZE_FRAME);
                    frames(was.isBike() == bike ? was : FrameTemplate.usual(fresh).on(fresh));
                }, null, null, null, null, shared("row.kind.hint")));
                pick("template", template::displayName, by -> {
                    template = next(TrailerTemplate.values(), template, by);
                    fill();
                });
                pick("hitch", () -> say("hitch." + (design.hitch == Hitch.BALL ? "ball" : design.isPinUnder() ? "under" : "neck")), by -> {
                    int now = Math.floorMod((design.hitch == Hitch.BALL ? 0 : design.isPinUnder() ? 2 : 1) + by, 3);
                    // (Over a fifth wheel its front has to be higher, so that goes with it.)
                    change(TrailerTest.righted(design.on(now == 0 ? Hitch.BALL : Hitch.FIFTH, now == 0 ? 30 : now == 1 ? 32 : -16)));
                    fill();
                });
                slide("reach", () -> blocks(Math.abs(design.reach)), design.hitch.least, design.hitch.most, () -> design.reach, to -> before.reaching(to));
                slide("length", () -> blocks(design.length), design.hitch.shortest, design.hitch.longest, () -> design.length, to -> before.longer(to));
                pick("with", () -> say("with." + with.name().toLowerCase(Locale.ROOT)), by -> {
                    with = next(With.values(), with, by);
                    build = null;
                });
            }
            case WHEELS -> {
                pick("axles", () -> Component.literal(Integer.toString(design.axleCount())), by -> change(axles(1 + Math.floorMod(design.axleCount() - 1 + by, TrailerDesign.AXLES))));
                pick("wheel", () -> blocks(design.wheel * 2), by -> change(design.wheels(TrailerDesign.LEAST_WHEEL
                        + Math.floorMod(design.wheel - TrailerDesign.LEAST_WHEEL + by, TrailerDesign.MOST_WHEEL - TrailerDesign.LEAST_WHEEL + 1), design.outside, design.dual)));
                pick("place", () -> say(design.outside ? "place.beside" : "place.under"), by -> change(design.wheels(design.wheel, !design.outside, design.dual)));
                // (There's only room for two on each side of it if they're underneath.)
                pick("tires", () -> say(design.dual ? "tires.dual" : "tires.single"), by -> change(design.wheels(design.wheel, design.outside && design.dual, !design.dual)));
            }
            case FRAME -> {
                pick("rails", () -> design.gauge.displayName(), by -> change(design.of(next(Gauge.values(), design.gauge, by))));
                rows.add(new Row(shared("row.metal"), () -> design.metal.displayName(), by -> change(design.of(next(Metal.values(), design.metal, by))), null, null, null, null, shared("row.metal.hint")));
                rows.add(new Row(shared("row.finish"), this::finish, by -> change(design.finished(Math.floorMod(design.finish + by, FrameDesign.COLORS))),
                        () -> design.finish == FrameDesign.CAR_COLOR ? 0xE8ECF0 : design.finish == FrameDesign.BARE ? design.metal.light : design.color(), null, null, null, say("row.finish.hint")));
            }
            case TEST -> {
            }
        }
    }

    private void pick(String key, Supplier<Component> value, IntConsumer step) {
        rows.add(new Row(say("row." + key), value, step, null, null, null, null, say("row." + key + ".hint")));
    }

    private void slide(String key, Supplier<Component> value, int least, int most, IntSupplier at, IntFunction<TrailerDesign> to) {
        rows.add(new Row(say("row." + key), value, by -> {
            before = design;
            change(to.apply(at.getAsInt() + (key.equals("reach") && design.hitch == Hitch.FIFTH && Math.abs(at.getAsInt() + by - 7) < 13 ? by * 27 : by)));
            before = null;
        }, null, new int[] {least, most}, at, to, say("row." + key + ".hint")));
    }

    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    /** With {@code n} axles, about where they are now. */
    private TrailerDesign axles(int n) {
        int[] now = design.axlesAt();
        double middle = Arrays.stream(now).average().orElse(design.length);
        int apart = now.length > 1 ? now[1] - now[0] : TrailerDesign.apart(design.wheel) + 1;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = (int) Math.round(middle + (i - (n - 1) / 2.0) * apart);
        }
        return design.axles(out);
    }

    private Component finish() {
        return design.finish < 2 ? design.finish == FrameDesign.BARE ? shared("finish.bare") : say("finish.trailer") : Component.translatable("color.minecraft." + DyeColor.byId(design.finish - 2).getName());
    }

    private static Component blocks(float pixels) {
        return Component.literal(String.format(Locale.ROOT, "%.2f", pixels / 16.0F));
    }

    // ---------------------------------------------------------------- where things are

    /** What the view's about: how it was, for as long as it's being pulled at, so nothing moves away from the mouse. */
    private TrailerDesign viewed() {
        return before != null && held.sort != Sort.NOTHING ? before : design;
    }

    /** How much further back everything is than it'd be: a longer bed stays where its front was. */
    private float shift() {
        return viewed().front() - design.front();
    }

    private void frameView() {
        TrailerDesign shown = viewed();
        float top = 0.0F;
        for (float[] point : shown.points(Line.ROOF)) {
            top = Math.max(top, point[1]);
        }
        view.frame(Math.min(shown.coupler() - 4.0F, shown.front() - 1.0F), shown.back() + 7.0F, Math.max(shown.width(), shown.track() + shown.tread() / 2.0F) + 1.0F, top, 6.0F,
                leftPos + BOARD, topPos + TOP, boardRight(), boardBottom());
    }

    /** Where a point of a line is on the screen: {@code z} back from the bed's front, on that side of it. */
    private Vector3f onScreen(Line line, float z, float at, int side) {
        float along = design.front() + z + shift();
        return line == Line.PLAN ? view.onScreen(at * side, design.floorAt(design.front() + z), along) : view.onScreen(0.0F, at, along);
    }

    /** The lines that can be got at from here. */
    private List<Line> linesHere() {
        return view.from == From.SIDE ? List.of(Line.FLOOR, Line.ROOF) : view.from == From.TOP ? List.of(Line.PLAN) : List.of();
    }

    private float hitchHigh() {
        return design.hitch == Hitch.BALL ? TrailerDesign.BALL_HIGH : TrailerDesign.PIN_HIGH;
    }

    private Vector3f couplerAt() {
        return view.onScreen(0.0F, hitchHigh(), design.coupler() + shift());
    }

    /** What's pulled at to have it longer: behind its back edge. */
    private Vector3f endAt() {
        return view.onScreen(0.0F, design.floorAt(design.back()) + (view.from == From.SIDE ? 4.0F : 0.0F), design.back() + 4.5F + shift());
    }

    private Hold at(double mouseX, double mouseY) {
        if (!onBoard(mouseX, mouseY) || cornerAt(mouseX, mouseY) >= 0 || linesHere().isEmpty()) {
            return Hold.NOTHING;
        }
        Hold out = Hold.NOTHING;
        double best = 5.5;
        for (Line line : linesHere()) {
            List<Dot> dots = design.dots(line);
            for (int i = 0; i < dots.size(); i++) {
                for (int side = 1; side >= (line == Line.PLAN ? -1 : 1); side -= 2) {
                    double far = far(onScreen(line, dots.get(i).pz(), dots.get(i).pat(), side), mouseX, mouseY);
                    if (far < best) {
                        best = far;
                        out = new Hold(Sort.DOT, line, i, side);
                    }
                }
            }
        }
        if (tool == Tool.MOVE && out.sort == Sort.NOTHING) {
            if (far(couplerAt(), mouseX, mouseY) < 6.5) {
                return new Hold(Sort.COUPLER, null, -1, 1);
            }
            if (far(endAt(), mouseX, mouseY) < 6.5) {
                return new Hold(Sort.END, null, -1, 1);
            }
        }
        best = out.sort == Sort.NOTHING ? tool == Tool.DOT ? 8.0 : 3.5 : 0.0;
        for (Line line : linesHere()) {
            float[][] points = design.points(line);
            for (int side = 1; side >= (line == Line.PLAN ? -1 : 1); side -= 2) {
                for (int i = 1; i < points.length; i++) {
                    double far = far(onScreen(line, points[i - 1][0], points[i - 1][1], side), onScreen(line, points[i][0], points[i][1], side), mouseX, mouseY);
                    if (far < best) {
                        best = far;
                        out = new Hold(Sort.LINE, line, -1, side);
                    }
                }
            }
        }
        if (out.sort != Sort.NOTHING || tool != Tool.MOVE) {
            return out;
        }
        for (int i = 0; i < design.axleCount(); i++) {
            Vector3f hub = view.onScreen(0.0F, design.wheel, design.axle(i) + shift());
            float r = design.wheel * view.scale();
            boolean here = view.from == From.SIDE ? far(hub, mouseX, mouseY) < r
                    : Math.abs(mouseX - hub.x) < r && Math.abs(mouseY - hub.y) < (design.track() + design.tread() / 2.0F) * view.scale();
            if (here) {
                return new Hold(Sort.AXLE, null, i, 1);
            }
        }
        return Hold.NOTHING;
    }

    private static double far(Vector3f at, double x, double y) {
        return Math.hypot(at.x - x, at.y - y);
    }

    private static double far(Vector3f a, Vector3f b, double x, double y) {
        float dx = b.x - a.x;
        float dy = b.y - a.y;
        float all = dx * dx + dy * dy;
        float t = all < 0.01F ? 0.0F : Mth.clamp((float) ((x - a.x) * dx + (y - a.y) * dy) / all, 0.0F, 1.0F);
        return Math.hypot(a.x + dx * t - x, a.y + dy * t - y);
    }

    /** Where the mouse is, along the trailer from the front of what's {@link #viewed} and up, or out from the middle; in half pixels, though nothing's rounded. */
    private float[] point(double mouseX, double mouseY) {
        float[] at = view.under(mouseX, mouseY, new float[3]);
        return new float[] {(at[2] - viewed().front()) * 2.0F, (view.from == From.TOP ? at[0] * held.side : at[1]) * 2.0F};
    }

    /** To a whole pixel, or with shift to half of one. */
    private static int snapped(float half) {
        return hasShiftDown() ? Math.round(half) : Math.round(half / 2.0F) * 2;
    }

    // ---------------------------------------------------------------- the mouse

    private int rowAt(double x, double y) {
        int i = Mth.floor((y - rowsY()) / ROW);
        return x < pageX() || x >= pageX() + PAGE || i < 0 || i >= rows.size() ? -1 : i;
    }

    private static Component name(Page page) {
        return say("page." + page.name().toLowerCase(Locale.ROOT));
    }

    /** Where page {@code i}'s name starts, from the first's: each has as much room round it as the others. */
    private int pageFrom(int i) {
        int all = 0;
        int before = 0;
        for (Page each : Page.ALL) {
            all += font.width(name(each));
            before += each.ordinal() < i ? font.width(name(each)) : 0;
        }
        return before + (PAGE + 1 - all) * i / Page.ALL.length;
    }

    private int pageAt(double x, double y) {
        if (x < pageX() || x >= pageX() + PAGE || y < topPos + TOP || y >= topPos + TOP + 13) {
            return -1;
        }
        int i = Page.ALL.length - 1;
        while (i > 0 && x < pageX() + pageFrom(i)) {
            i--;
        }
        return i;
    }

    private int toolAt(double x, double y) {
        int i = Mth.floor((y - topPos - TOP) / CELL);
        return x < leftPos + EDGE || x >= leftPos + EDGE + CELL - 1 || i < 0 || i >= Tool.ALL.length ? -1 : i;
    }

    /** The four ways to look at it, along the top of the board. */
    private int cornerAt(double x, double y) {
        if (y < topPos + TOP + 2 || y >= topPos + TOP + 14) {
            return -1;
        }
        int i = Mth.floor((x - leftPos - BOARD - 2) / 32.0);
        return i >= 0 && i < 4 ? i : -1;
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (name.isFocused() && !name.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
            name.setFocused(false);
        }
        int at = pageAt(mouseX, mouseY);
        if (at >= 0) {
            page = Page.ALL[at];
            fault = -1;
            fill();
            refresh();
            click(1.0F);
            return true;
        }
        at = toolAt(mouseX, mouseY);
        if (at >= 0) {
            tool = Tool.ALL[at];
            click(1.0F);
            return true;
        }
        at = rowAt(mouseX, mouseY);
        if (at >= 0 && button <= 1) {
            Row row = rows.get(at);
            if (row.range != null && button == 0) {
                sliding = at;
                before = design;
                slide(mouseX);
            } else {
                boolean left = mouseX < pageX() + VALUE + 10 && mouseX >= pageX() + VALUE;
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
            look(at);
            click(1.0F);
            return true;
        }
        Hold hit = button == 0 ? at(mouseX, mouseY) : Hold.NOTHING;
        if (hit.sort == Sort.NOTHING) {
            turning = view.from == From.FREE && button <= 1;
            pushing = !turning;
            return true;
        }
        use(hit, mouseX, mouseY);
        return true;
    }

    private void look(int which) {
        view.look(new From[] {From.SIDE, From.TOP, From.FRONT, From.FREE}[which]);
        picked = Hold.NOTHING;
    }

    /** Does what the tool in the hand does to what's there. */
    private void use(Hold hit, double mouseX, double mouseY) {
        switch (tool) {
            case MOVE -> hold(hit, mouseX, mouseY);
            case DOT -> {
                if (hit.sort == Sort.DOT) {
                    hold(hit, mouseX, mouseY);
                } else if (design.dots(hit.line).size() >= TrailerDesign.DOTS) {
                    showFeedback(say("full"), false);
                } else {
                    // One where the line is, that's bent from there by pulling at it.
                    held = hit;
                    int z = snapped(point(mouseX, mouseY)[0]);
                    held = Hold.NOTHING;
                    if (change(design.add(hit.line, z, Math.round(design.at(hit.line, design.front() + z / 2.0F) * 2.0F), false))) {
                        play(SoundEvents.CHAIN_PLACE, 1.3F);
                        int which = 0;
                        while (design.dots(hit.line).get(which).z() != z && which < design.dots(hit.line).size() - 1) {
                            which++;
                        }
                        hold(new Hold(Sort.DOT, hit.line, which, hit.side), mouseX, mouseY);
                    }
                }
            }
            case BEND -> {
                if (hit.sort == Sort.DOT) {
                    change(design.bend(hit.line, hit.which));
                    play(SoundEvents.CHAIN_PLACE, design.dots(hit.line).get(hit.which).smooth() ? 1.4F : 1.1F);
                }
            }
            case RUB -> {
                if (hit.sort == Sort.DOT && change(design.remove(hit.line, hit.which))) {
                    play(SoundEvents.CHAIN_BREAK, 1.3F);
                }
            }
        }
    }

    private void hold(Hold hit, double mouseX, double mouseY) {
        held = hit;
        picked = hit.sort == Sort.DOT ? hit : Hold.NOTHING;
        before = design;
        grabbed = point(mouseX, mouseY);
        click(1.3F);
    }

    /** What there is with what's held where the mouse is. */
    private TrailerDesign pulled(double mouseX, double mouseY) {
        float[] to = point(mouseX, mouseY);
        switch (held.sort) {
            case DOT -> {
                return before.move(held.line, held.which, snapped(to[0]), snapped(to[1]));
            }
            case LINE -> {
                int by = snapped(to[1] - grabbed[1]);
                return before.with(held.line, before.dots(held.line).stream().map(dot -> new Dot(dot.z(), dot.at() + by, dot.smooth())).toList());
            }
            case AXLE -> {
                // It pushes along whatever's in its way.
                int[] at = before.axlesAt();
                int apart = TrailerDesign.apart(before.wheel);
                at[held.which] += snapped(to[0] - grabbed[0]);
                for (int i = held.which - 1; i >= 0; i--) {
                    at[i] = Math.min(at[i], at[i + 1] - apart);
                }
                for (int i = held.which + 1; i < at.length; i++) {
                    at[i] = Math.max(at[i], at[i - 1] + apart);
                }
                return before.axles(at);
            }
            case COUPLER -> {
                return before.reaching(Math.round(before.reach - (to[0] - grabbed[0]) / 2.0F));
            }
            case END -> {
                return before.longer(Math.round(before.length + (to[0] - grabbed[0]) / 2.0F));
            }
            default -> {
                return design;
            }
        }
    }

    private void slide(double mouseX) {
        Row row = rows.get(sliding);
        float t = Mth.clamp((float) (mouseX - pageX() - 3) / (PAGE - 6), 0.0F, 1.0F);
        TrailerDesign to = row.to.apply(Math.round(Mth.lerp(t, row.range[0], row.range[1])));
        if (!to.equals(design)) {
            take(to);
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
        if (held.sort != Sort.NOTHING) {
            TrailerDesign to = pulled(mouseX, mouseY);
            if (!to.equals(design)) {
                take(to);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (before != null) {
            if (!before.equals(design)) {
                remember(before);
            }
            before = null;
        }
        held = Hold.NOTHING;
        sliding = -1;
        turning = false;
        pushing = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row > 0 && scrollY != 0.0) { // (not what sort of thing it is: that's another screen)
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
            if ((key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) && picked.sort == Sort.DOT) {
                if (change(design.remove(picked.line, picked.which))) {
                    play(SoundEvents.CHAIN_BREAK, 1.3F);
                }
                picked = Hold.NOTHING;
                return true;
            }
            if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_4) {
                look(key - GLFW.GLFW_KEY_1);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void paste(@Nullable String text) {
        String code = text == null ? "" : text;
        TrailerDesign shared = TrailerDesign.shared(code);
        FrameDesign frame = FrameDesign.shared(code);
        if (shared == null && frame == null) {
            // A blueprint's code has the frame it's on in it.
            Blueprint blueprint = Blueprint.read(code).blueprint();
            shared = blueprint == null ? null : blueprint.build().work().form().trailer();
            frame = blueprint == null ? null : blueprint.build().work().form().design();
        }
        if (frame != null) {
            frames(frame);
            return;
        }
        if (shared == null) {
            showFeedback(say("no_code"), false);
            return;
        }
        change(shared);
        name.setValue(design.name);
        showFeedback(Component.translatable("gui.reikocars.wheels.pasted"), true);
        fill();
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
                        graphics.fill(x + 4 + i, y + 4 + j, x + 5 + i, y + 5 + j, on ? 0xFFFFFFFF : 0xFF25292E);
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
        frameView();
        view.grid(graphics, PENCIL, STRONG);
        picture();
        boolean flat = !linesHere().isEmpty();
        if (with != With.NOTHING) {
            view.body(graphics, CustomLook.of(pictured.type(), build), build, 0xE8ECF0, viewed().front() - pictured.front(), PAPER, !flat ? 0 : with == With.BODY ? 0x90 : 0x58);
        }
        over = before != null ? held : at(mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, FrameView.OVER);
        if (flat) {
            drawLines(graphics);
        }
        if (page == Page.TEST) {
            drawShares(graphics);
        }
        drawCorners(graphics, mouseX, mouseY);
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    private static int color(Line line) {
        return switch (line) {
            case PLAN -> 0xF2F6FA;
            case FLOOR -> 0xFFC463;
            case ROOF -> 0x8FD0F5;
        };
    }

    /** Its three lines with their dots, its wheels, its hitch and its tail: what there is to pull at. */
    private void drawLines(GuiGraphics graphics) {
        Fault shown = page == Page.TEST && fault >= 0 && fault < test.faults.size() ? test.faults.get(fault) : null;
        Fault.What what = shown == null ? null : shown.what();
        boolean top = view.from == From.TOP;
        if (top && design.width() > ROAD - 6.0F) { // how wide the road lets it be
            for (int side = -1; side <= 1; side += 2) {
                Vector3f edge = view.onScreen(ROAD * side, 0.0F, 0.0F);
                graphics.fill(leftPos + BOARD, Math.round(edge.y), boardRight(), Math.round(edge.y) + 1, what == Fault.What.WIDE ? 0xFFFF6A58 : 0x60FF9C8F);
            }
        }
        for (int i = 0; i < design.axleCount(); i++) {
            boolean here = over.is(Sort.AXLE, null, i);
            boolean wrong = what == Fault.What.LOW_AXLE && shown.where() == i || what == Fault.What.TIPS || what == Fault.What.SWAYS || what == Fault.What.HEAVY || what == Fault.What.NARROW && top;
            if (!here && !wrong && with != With.NOTHING) {
                continue;
            }
            int color = 0xFF000000 | (wrong ? WRONG : here ? held.sort != Sort.NOTHING ? PICKED : POINTED : 0x9FB4C6);
            float r = design.wheel * view.scale();
            if (top) {
                for (int side = -1; side <= 1; side += 2) {
                    Vector3f at = view.onScreen(design.track() * side, design.wheel, design.axle(i) + shift());
                    float half = design.tread() / 2.0F * view.scale();
                    outline(graphics, at.x - r, at.y - half, at.x + r, at.y + half, color);
                }
            } else {
                Vector3f hub = view.onScreen(0.0F, design.wheel, design.axle(i) + shift());
                Ink.arc(graphics, hub.x, hub.y, r - 1.0F, r + 0.5F, 0.0F, Mth.TWO_PI, color);
                Ink.disc(graphics, hub.x, hub.y, 1.5F, color);
            }
        }
        for (Line line : linesHere()) {
            boolean wrong = line == Line.FLOOR && (what == Fault.What.DRAGS || what == Fault.What.BENDS || what == Fault.What.LOW_PIN || what == Fault.What.LOW_AXLE)
                    || line == Line.PLAN && (what == Fault.What.NARROW || what == Fault.What.WIDE);
            boolean here = over.sort == Sort.LINE && over.line == line;
            // (A roof's only a thought, if there's nothing that has one.)
            boolean faint = line == Line.ROOF && with != With.BODY && !here;
            int color = (faint ? 0x80000000 : 0xFF000000) | (wrong ? WRONG : here ? held.sort != Sort.NOTHING ? PICKED : POINTED : color(line));
            float[][] points = design.points(line);
            for (int side = 1; side >= (line == Line.PLAN ? -1 : 1); side -= 2) {
                Vector3f from = onScreen(line, points[0][0], points[0][1], side);
                for (int i = 1; i < points.length; i++) {
                    Vector3f to = onScreen(line, points[i][0], points[i][1], side);
                    Ink.line(graphics, from.x, from.y, to.x, to.y, 1.5F, color);
                    from = to;
                }
            }
            if (line == Line.PLAN) { // (its ends as well, so it's one shape)
                for (float[] end : new float[][] {points[0], points[points.length - 1]}) {
                    Vector3f a = onScreen(line, end[0], end[1], 1);
                    Vector3f b = onScreen(line, end[0], end[1], -1);
                    Ink.line(graphics, a.x, a.y, b.x, b.y, 1.5F, color);
                }
            }
        }
        Vector3f hitch = couplerAt();
        handle(graphics, hitch, over.sort == Sort.COUPLER, what == Fault.What.LOW_PIN);
        handle(graphics, endAt(), over.sort == Sort.END, false);
        for (Line line : linesHere()) {
            List<Dot> dots = design.dots(line);
            for (int i = 0; i < dots.size(); i++) {
                for (int side = 1; side >= (line == Line.PLAN ? -1 : 1); side -= 2) {
                    boolean here = over.is(Sort.DOT, line, i) && over.side == side;
                    boolean mine = (picked.is(Sort.DOT, line, i) && picked.side == side);
                    int color = here && tool == Tool.RUB ? WRONG : mine ? PICKED : here ? POINTED : color(line);
                    dot(graphics, onScreen(line, dots.get(i).pz(), dots.get(i).pat(), side), here || mine ? 3.0F : 2.0F, dots.get(i).smooth(), color);
                }
            }
        }
    }

    private static void outline(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        graphics.renderOutline(Math.round(x0), Math.round(y0), Math.round(x1 - x0), Math.round(y1 - y0), color);
    }

    /** A square one's a corner, and a round one bends. */
    private static void dot(GuiGraphics graphics, Vector3f at, float half, boolean round, int color) {
        if (round) {
            Ink.disc(graphics, at.x, at.y, half + 1.5F, 0xFF0B1722);
            Ink.disc(graphics, at.x, at.y, half + 0.5F, 0xFF000000 | color);
            return;
        }
        int x = Math.round(at.x - half);
        int y = Math.round(at.y - half);
        int wide = Math.round(half * 2.0F);
        graphics.fill(x - 1, y - 1, x + wide + 1, y + wide + 1, 0xFF0B1722);
        graphics.fill(x, y, x + wide, y + wide, 0xFF000000 | color);
    }

    /** Two little arrows, one each way along it. */
    private static void handle(GuiGraphics graphics, Vector3f at, boolean here, boolean wrong) {
        int color = 0xFF000000 | (wrong ? WRONG : here ? POINTED : 0xC9DDF0);
        for (int way = -1; way <= 1; way += 2) {
            Ink.patch(graphics, at.x + way * 1.0F, at.y - 4.0F, at.x + way * 1.0F, at.y + 4.0F, at.x + way * 6.5F, at.y, at.x + way * 6.5F, at.y, 0xFF0B1722);
            Ink.patch(graphics, at.x + way * 2.0F, at.y - 2.5F, at.x + way * 2.0F, at.y + 2.5F, at.x + way * 5.5F, at.y, at.x + way * 5.5F, at.y, color);
        }
    }

    /** How much of what's on it is on what pulls it, and how much on its wheels. */
    private void drawShares(GuiGraphics graphics) {
        if (view.from != From.SIDE) {
            return;
        }
        int ahead = Mth.clamp(Math.round(test.balance * 100.0F), 0, 100);
        boolean right = !test.has(Fault.What.TIPS) && !test.has(Fault.What.SWAYS) && !test.has(Fault.What.HEAVY);
        int color = 0xFF000000 | (right ? 0x7BD88F : WRONG);
        for (int i = 0; i < 2; i++) {
            Vector3f at = view.onScreen(0.0F, 0.0F, (i == 0 ? design.coupler() : test.pivot()) + shift());
            String says = (i == 0 ? ahead : 100 - ahead) + "%";
            // An arrow up out of the ground, that much of it.
            float y = at.y + 13.0F;
            Ink.patch(graphics, at.x, at.y + 2.0F, at.x - 5.0F, at.y + 8.0F, at.x + 5.0F, at.y + 8.0F, at.x, at.y + 2.0F, color);
            graphics.fill(Math.round(at.x) - 1, Math.round(at.y) + 8, Math.round(at.x) + 2, Math.round(y), color);
            graphics.drawString(font, says, Math.round(at.x) - font.width(says) / 2, Math.round(y) + 1, color, true);
        }
    }

    private void drawCorners(GuiGraphics graphics, int mouseX, int mouseY) {
        int at = cornerAt(mouseX, mouseY);
        String[] names = {"side", "top", "front", "free"};
        From[] ways = {From.SIDE, From.TOP, From.FRONT, From.FREE};
        for (int i = 0; i < 4; i++) {
            int x = leftPos + BOARD + 2 + i * 32;
            int y = topPos + TOP + 2;
            graphics.fill(x, y, x + 31, y + 12, view.from == ways[i] ? 0xF03A6FA0 : at == i ? 0xE0324A62 : 0xC0162A3E);
            Component name = shared("view." + names[i]);
            graphics.drawString(font, name, x + 16 - font.width(name) / 2, y + 2, view.from == ways[i] ? 0xFFFFFFFF : 0xFFB9CBDC, false);
        }
    }

    // ---- what's at the right ----

    /** Where what a row's set to starts: its arrow back's there. */
    private static final int VALUE = 46;

    private void drawPage(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = pageX();
        int y = topPos + TOP;
        int hovered = pageAt(mouseX, mouseY);
        for (Page each : Page.ALL) {
            int from = x + pageFrom(each.ordinal());
            int to = x + pageFrom(each.ordinal() + 1) - 1;
            boolean on = each == page;
            graphics.fill(from, y, to, y + 13, 0xFF373737);
            graphics.fill(from + 1, y + 1, to - 1, y + 12, on ? 0xFF2F5D86 : hovered == each.ordinal() ? 0xFFD7DCE3 : 0xFFAEB4BC);
            Component name = name(each);
            graphics.drawString(font, name, (from + to - font.width(name)) / 2 + 1, y + 3, on ? 0xFFFFFFFF : 0xFF25292E, false);
        }
        int row = rowAt(mouseX, mouseY);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).range == null) {
                drawPicker(graphics, rows.get(i), rowsY() + i * ROW, i == row, mouseX);
            } else {
                drawSlider(graphics, rows.get(i), rowsY() + i * ROW, i == row || i == sliding);
            }
        }
        if (page == Page.TEST) {
            drawTest(graphics, x, rowsY());
        } else {
            drawFacts(graphics, x, rowsY() + rows.size() * ROW + 4);
        }
    }

    /** How many lines there's room for from {@code y} down to the buttons. */
    private int under(int y) {
        return Math.max(0, (topPos + imageHeight - 48 - y) / 9);
    }

    private void drawPicker(GuiGraphics graphics, Row row, int y, boolean hovered, int mouseX) {
        int from = pageX() + VALUE;
        int to = pageX() + PAGE;
        graphics.drawString(font, fit(row.label, VALUE - 3), pageX(), y + 2, LABEL_COLOR, false);
        graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
        graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
        boolean left = hovered && mouseX < from + 10;
        graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
        graphics.drawString(font, ">", to - 7, y + 2, hovered && !left ? 0xFF000000 : DIM, false);
        Component value = fit(row.value.get(), to - from - 20 - (row.chip == null ? 0 : 9));
        int x = from + (to - from - font.width(value)) / 2 + 1;
        if (row.chip != null) {
            graphics.fill(x - 6, y + 2, x + 1, y + ROW - 3, 0xFF202020);
            graphics.fill(x - 5, y + 3, x, y + ROW - 4, 0xFF000000 | row.chip.getAsInt());
            x += 4;
        }
        graphics.drawString(font, value, x, y + 2, 0xFF202020, false);
    }

    private void drawSlider(GuiGraphics graphics, Row row, int y, boolean hovered) {
        int from = pageX();
        int to = pageX() + PAGE;
        int high = ROW - 1;
        graphics.fill(from, y, to, y + high, hovered ? 0xFFE4E8EE : 0xFFBDC1C7);
        graphics.fill(from, y + high - 2, to, y + high, 0xFF777C83);
        int x = from + 3 + Math.round((PAGE - 6) * (float) (row.at.getAsInt() - row.range[0]) / (row.range[1] - row.range[0]));
        graphics.fill(from, y + high - 2, x, y + high, hovered ? 0xFF4F93CC : 0xFF3F78A8);
        graphics.fill(x - 2, y + high - 4, x + 2, y + high, 0xFF17324A);
        graphics.fill(x - 1, y + high - 3, x + 1, y + high - 1, 0xFFEAF2F9);
        Component value = row.value.get();
        graphics.drawString(font, fit(row.label, PAGE - 12 - font.width(value)), from + 2, y + 1, 0xFF202020, false);
        graphics.drawString(font, value, to - 2 - font.width(value), y + 1, 0xFF202020, false);
    }

    private int wrapped(GuiGraphics graphics, Component text, int x, int y, int color, int most) {
        List<FormattedCharSequence> lines = font.split(text, PAGE);
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), x, y + i * 9, color, false);
        }
        return y + Math.min(most, lines.size()) * 9;
    }

    private void drawFacts(GuiGraphics graphics, int x, int y) {
        int at = wrapped(graphics, say("facts", blocks(design.length), blocks(design.width() * 2.0F)), x, y, DIM, under(y));
        at = wrapped(graphics, say("weighs", Math.round(test.mass)), x, at + 1, DIM, under(at + 1));
        at = wrapped(graphics, say("bears", kilos(test.bears)), x, at + 1, DIM, under(at + 1));
        Fault worst = test.faults.stream().filter(Fault::isBad).findFirst().orElse(test.faults.isEmpty() ? null : test.faults.getFirst());
        wrapped(graphics, worst == null ? say("sound") : worst.text(), x, at + 5, worst == null ? GOOD : worst.isBad() ? BAD : FAIR, under(at + 5));
    }

    private static String kilos(double much) {
        return String.format(Locale.ROOT, "%,d", Math.round(much / 50.0) * 50);
    }

    /** Where each thing that's wrong is written: how far down, and to where. */
    private final List<int[]> faultsAt = new ArrayList<>();

    private int faultAt(double x, double y) {
        for (int i = 0; i < faultsAt.size(); i++) {
            if (x >= pageX() && x < pageX() + PAGE && y >= faultsAt.get(i)[0] && y < faultsAt.get(i)[1]) {
                return i;
            }
        }
        return -1;
    }

    private void drawTest(GuiGraphics graphics, int x, int y) {
        // How much it bears, against what there's room for on it; how light it is for that; and how it's balanced.
        y = bar(graphics, x, y, "strength", (float) (test.bears / test.area / 700.0), kilos(test.bears) + " kg");
        y = bar(graphics, x, y, "light", (float) Mth.clamp(1.15 - test.mass / test.area / 60.0, 0.05, 1.0), Math.round(test.mass) + " kg");
        y = balance(graphics, x, y);
        faultsAt.clear();
        if (test.faults.isEmpty()) {
            wrapped(graphics, say("sound"), x, y, GOOD, under(y));
        }
        for (int i = 0; i < test.faults.size() && under(y) > 0; i++) {
            Fault each = test.faults.get(i);
            int to = wrapped(graphics, Component.literal(fault == i ? "> " : "- ").append(each.text()), x, y, each.isBad() ? BAD : FAIR, under(y));
            faultsAt.add(new int[] {y, to});
            y = to + 1;
        }
    }

    /** How much of its load's on what pulls it: from none, at the left, to half of it or more, with where that's right marked in green. */
    private int balance(GuiGraphics graphics, int x, int y) {
        String says = Mth.clamp(Math.round(test.balance * 100.0F), 0, 100) + "%";
        graphics.drawString(font, fit(say("bar.balance"), PAGE - 6 - font.width(says)), x, y, LABEL_COLOR, false);
        graphics.drawString(font, says, x + PAGE - font.width(says), y, DIM, false);
        float[] right = test.rightly();
        float most = right[1] * 1.6F;
        graphics.fill(x, y + 9, x + PAGE, y + 13, 0xFF555555);
        graphics.fill(x + 1, y + 10, x + PAGE - 1, y + 12, 0xFFE0A05A);
        graphics.fill(x + 1 + Math.round((PAGE - 2) * right[0] / most), y + 10, x + 1 + Math.round((PAGE - 2) * right[1] / most), y + 12, 0xFF62C77F);
        int at = x + 2 + Math.round((PAGE - 5) * Mth.clamp(test.balance / most, 0.0F, 1.0F));
        graphics.fill(at - 1, y + 8, at + 2, y + 14, 0xFF17324A);
        graphics.fill(at, y + 9, at + 1, y + 13, 0xFFEAF2F9);
        return wrapped(graphics, say("balance.about"), x, y + 16, DIM, 3) + 3;
    }

    private int bar(GuiGraphics graphics, int x, int y, String key, float share, String says) {
        graphics.drawString(font, fit(say("bar." + key), PAGE - 6 - font.width(says)), x, y, LABEL_COLOR, false);
        graphics.drawString(font, says, x + PAGE - font.width(says), y, DIM, false);
        graphics.fill(x, y + 9, x + PAGE, y + 13, 0xFF555555);
        graphics.fill(x + 1, y + 10, x + 1 + Math.round((PAGE - 2) * Mth.clamp(share, 0.0F, 1.0F)), y + 12, share < 0.25F ? 0xFFE0685A : share < 0.45F ? 0xFFE8B94A : 0xFF62C77F);
        return y + 16;
    }

    private void drawCost(GuiGraphics graphics) {
        ItemStack tubes = new ItemStack(FrameTableBlockEntity.tube(design.metal));
        int have = menu.carried(design.metal);
        boolean free = minecraft.player.hasInfiniteMaterials();
        String much = free ? "x" + test.tubing : have + "/" + test.tubing;
        int x = boardRight() - 20 - font.width(much);
        int y = topPos + imageHeight - 23;
        graphics.renderFakeItem(tubes, x, y);
        graphics.drawString(font, much, x + 18, y + 5, free || have >= test.tubing ? LABEL_COLOR : BAD, false);
        costX = x;
    }

    private int costX;

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        List<FormattedCharSequence> lines = font.split(says(), boardRight() - leftPos - EDGE);
        if (!lines.isEmpty() && !hasFeedback()) {
            graphics.drawString(font, lines.getFirst(), EDGE, imageHeight - 38, DIM, false);
        }
        drawFeedback(graphics, EDGE, imageHeight - 38, LABEL_COLOR);
    }

    /** Under the board: what's under the mouse, or what the tool in the hand does. */
    private Component says() {
        if (linesHere().isEmpty()) {
            return say("only_look");
        }
        return switch (over.sort) {
            case DOT -> {
                Dot dot = design.dots(over.line).get(Math.min(over.which, design.dots(over.line).size() - 1));
                yield say("at." + over.line.id(), blocks(dot.pz()), blocks(over.line == Line.PLAN ? dot.pat() * 2.0F : dot.pat()));
            }
            case LINE -> say("line." + over.line.id());
            case AXLE -> say("at.axle", over.which + 1, blocks(design.axlesAt()[Math.min(over.which, design.axleCount() - 1)] / 2.0F));
            case COUPLER -> say("at.coupler", blocks(Math.abs(design.reach)));
            case END -> say("at.end", blocks(design.length));
            case NOTHING -> say("tool." + tool.id());
        };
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

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int at = toolAt(mouseX, mouseY);
        int row = rowAt(mouseX, mouseY);
        if (at >= 0) {
            graphics.renderTooltip(font, font.split(say("tool." + Tool.ALL[at].id() + ".hint"), 190), mouseX, mouseY);
        } else if (row >= 0 && (mouseX < pageX() + VALUE || rows.get(row).range != null && sliding < 0)) {
            graphics.renderTooltip(font, font.split(rows.get(row).hint, 190), mouseX, mouseY);
        } else if (mouseX >= costX && mouseX < boardRight() && mouseY >= topPos + imageHeight - 24 && mouseY < topPos + imageHeight - 6) {
            graphics.renderTooltip(font, FrameTableBlockEntity.tube(design.metal).getDescription(), mouseX, mouseY);
        } else if (cut.isMouseOver(mouseX, mouseY) && !cut.active) {
            graphics.renderTooltip(font, font.split(test.isSound() ? shared("needs", test.tubing, FrameTableBlockEntity.tube(design.metal).getDescription()) : say("not_sound"), 190), mouseX, mouseY);
        }
    }

    // ---------------------------------------------------------------- for showing it off

    /** Has {@code shown} on the board, looked at from {@code from} (0 to 3) with {@code page} (0 to 3) open and {@code with} (0 to 3) that much on it. */
    public void demo(TrailerDesign shown, int from, int page, int with) {
        TrailerTableScreen.with = With.values()[with];
        TrailerTableScreen.page = Page.ALL[page];
        build = null;
        take(shown);
        TrailerTemplate laid = TrailerTemplate.in(shown.named(""));
        template = laid == null ? template : laid;
        name.setValue(shown.name);
        look(from);
        fill();
        refresh();
    }
}
