package com.reiko.cars.client.bikeparts;

import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.BarsDesign.Bend;
import com.reiko.cars.bikeparts.BarsDesign.Spot;
import com.reiko.cars.bikeparts.BarsWork;
import com.reiko.cars.bikeparts.BikeBenchMenu;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikePartShapes;
import com.reiko.cars.bikeparts.BikePartText;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.Dial;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.Fit;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.bikeparts.TankDesign.Form;
import com.reiko.cars.bikeparts.TankDesign.Line;
import com.reiko.cars.bikeparts.TankWork;
import com.reiko.cars.bikeparts.Way;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.car.CarType;
import com.reiko.cars.network.BikePartMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * The Motorcycle Bench's screen. First there's something to draw up, on a motorcycle that can be turned round: a gas tank, handlebars, a fairing, a tail or a saddle. There are
 * dots on it to take hold of and pull about. Then it's made, as {@link BikeWork} has it: a tank's beaten out, welded and held under water, and handlebars are bent and wired.
 * What the rest of them take is drawn by {@link Handwork}.
 */
public final class BikeBenchScreen extends ShopScreenBase<BikeBenchMenu> {
    private static final int WIDTH = 384;
    private static final int HEIGHT = 222;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    private static final int TOP = 18;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 206;
    private static final int VIEW_HEIGHT = 124;
    private static final int UNDER_Y = TOP + VIEW_HEIGHT + 4;
    private static final int ROW = 13;
    private static final int ROWS_X = 220;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int ROWS_Y = TOP + 17;
    private static final int TAB = ROWS_WIDTH / 5;
    /** How many changes back can be undone, and how far on the screen from a dot to take hold of the mouse can be. */
    private static final int BACK = 40;
    private static final float NEAR = 6.0F;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int GOOD = 0xFF1F6B35;
    static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    static final int GREEN = 0xFF7BD88F;
    static final int AMBER = 0xFFFFC83D;
    static final int RED = 0xFFFF7A6B;
    private static final int BLUE = 0xFF6EC6FF;
    /** What each line of a tank's dots is colored, and what handlebars' are, to tell them apart. */
    private static final int[] LINES = {AMBER, BLUE, 0xFF9BE07A};
    private static final int[] SPOTS = {0xFFC7A6FF, AMBER, BLUE, 0xFF9BE07A, 0xFFFF9BC2};
    /** The dots on handlebars: how high they're held, the two bends, the grip, and which way that points. */
    private static final int LIFT = 0;
    private static final int GRIP = 3;
    private static final int TIP = 4;

    /** What there is to make here, and where on a motorcycle each goes. */
    enum Kind {
        TANK(PartSlot.FUEL_TANK), BARS(PartSlot.STEERING_WHEEL), FAIRING(PartSlot.FRONT_END), TAIL(PartSlot.REAR_BODY), SADDLE(PartSlot.SEATS);

        final PartSlot slot;

        Kind(PartSlot slot) {
            this.slot = slot;
        }

        static Kind of(BikePartDesign design) {
            return design instanceof TankDesign ? TANK : design instanceof BarsDesign ? BARS : design instanceof FairingDesign ? FAIRING : design instanceof TailDesign ? TAIL : SADDLE;
        }

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** The last of each that was drawn up, which it was, and what they were tried on, for the next time; and whether what's made is signed. */
    private static TankDesign lastTank = TankDesign.plain();
    private static BarsDesign lastBars = BarsDesign.plain();
    private static final Map<Kind, ShapedDesign> LAST = new EnumMap<>(Map.of(Kind.FAIRING, FairingDesign.plain(), Kind.TAIL, TailDesign.plain(), Kind.SADDLE, SaddleDesign.plain()));
    private static Kind kindLast = Kind.TANK;
    private static int bikeLast = 4;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    private enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, and what there is to say about that. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about) {
    }

    /** A motorcycle to see it on. */
    private record Bike(Component name, FrameKind frame, Build build, int color, boolean near) {
    }

    private TankDesign tank;
    private BarsDesign bars;
    /** The rest there is to draw up: a fairing, a tail and a saddle. */
    private final Map<Kind, ShapedDesign> shaped = new EnumMap<>(LAST);
    private Kind kind;
    /** Which page of what there is to pick for each is showing. */
    private final Map<Kind, Integer> pages = new EnumMap<>(Kind.class);
    private final List<Bike> bikes = new ArrayList<>();
    private int bike;
    private final Map<Integer, BikePartView.Seat> seats = new HashMap<>();
    private final Map<Integer, BikeStance> stances = new HashMap<>();
    private final Deque<BikePartDesign> before = new ArrayDeque<>();

    private Phase phase = Phase.DRAWING;
    @Nullable
    private BikeWork work;
    private BikePartDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final Row onBike = new Row("bike", () -> bikes().get(bike).name, by -> bike = Math.floorMod(bike + by, bikes().size()), () -> say(bikes().get(bike).near ? "row.bike.near" : "row.bike.about"));
    private final List<Row> tankRows = new ArrayList<>();
    private final List<Row> barsRows = new ArrayList<>();

    private final BikePartView view = new BikePartView();
    private final Handwork handwork = new Handwork(this);
    private boolean turning;
    /** The dot that's being pulled about, or -1; which side of the motorcycle that's on; and where it was, and all of it was, before that. */
    private int dragged = -1;
    /** How high and how low what's to be seen of the handlebars is. */
    private float tall = -1.0F;
    private float deep = -4.0F;
    private int side = 1;
    private double pulledX;
    private double pulledY;
    private float nearer;
    @Nullable
    private BikePartDesign untouched;

    /** Whether the button or the space bar's down, and where the hand is, 0 to 1, while it's being made. */
    private boolean holding;
    private float aim = 0.5F;
    private double mouseWas = Double.NaN;
    private final List<float[]> wire = new ArrayList<>();
    private float pulledBefore;
    private float atBefore;
    private int sinceBent = 99;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button enough;
    private Button sign;
    private Button undo;
    private final List<Button> tabs = new ArrayList<>();
    private final List<Button> tools = new ArrayList<>();

    public BikeBenchScreen(BikeBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        tank = lastTank;
        bars = lastBars;
        kind = kindLast;
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        if (held != null && held.design() instanceof BikePartDesign design) {
            put(design);
        }
        // Whatever motorcycles are standing about by the bench first, and then one of every sort there is.
        for (CustomCar car : inventory.player.level().getEntitiesOfClass(CustomCar.class, new AABB(menu.pos()).inflate(7.0), car -> car.frame().isMotorcycle())) {
            bikes.add(new Bike(say("nearby", car.getDisplayName()), car.frame(), car.build(), car.color(), true));
        }
        int near = bikes.size();
        for (CarType type : CarType.values()) {
            if (type.isCustom() && type.isBike() && FrameKind.of(type).isMotorcycle()) {
                bikes.add(new Bike(Component.translatable("custom.reikocars.weld.name." + type.id()), FrameKind.of(type), Examples.of(type), Examples.color(type), false));
            }
        }
        bike = near > 0 ? 0 : Math.min(bikeLast, bikes.size() - 1);
        making = design();
        seen = menu.times();
        fillRows();
    }

    private List<Bike> bikes() {
        return bikes;
    }

    private void fillRows() {
        tankRows.add(onBike);
        tankRows.add(new Row("round", () -> say("round." + (tank.form().round() + 1) / 2), by -> change(tank.withForm(tank.form().withRound(tank.form().round() + by * 2))), () -> say("row.round.about")));
        tankRows.add(new Row("dents", () -> say("dents." + (tank.form().dents() + 1) / 2), by -> change(tank.withForm(tank.form().withDents(tank.form().dents() + by * 2))), () -> say("row.dents.about")));
        tankRows.add(new Row("cap", () -> tank.cap().displayName(), by -> change(tank.withCap(next(TankDesign.Cap.values(), tank.cap(), by))), () -> BikePartDesign.about("cap", tank.cap())));
        tankRows.add(new Row("top", () -> tank.top().displayName(), by -> change(tank.withTop(next(TankDesign.Top.values(), tank.top(), by))), () -> BikePartDesign.about("top", tank.top())));
        tankRows.add(new Row("sides", () -> tank.sides().displayName(), by -> change(tank.withSides(next(TankDesign.Sides.values(), tank.sides(), by))), () -> BikePartDesign.about("sides", tank.sides())));
        tankRows.add(new Row("metal", () -> tank.metal().displayName(), by -> change(tank.withMetal(next(TankDesign.Metal.values(), tank.metal(), by))), () -> BikePartDesign.about("metal", tank.metal())));
        tankRows.add(new Row("finish", () -> tank.finish().displayName(), by -> change(tank.withFinish(next(TankDesign.Finish.values(), tank.finish(), by))), () -> BikePartDesign.about("finish", tank.finish())));
        barsRows.add(onBike);
        barsRows.add(new Row("gauge", () -> say("gauge." + bars.gauge()), by -> change(bars.withGauge(bars.gauge() + by)), () -> say("row.gauge.about")));
        barsRows.add(new Row("brace", () -> bars.brace().displayName(), by -> change(bars.withBrace(next(BarsDesign.Brace.values(), bars.brace(), by))), () -> BikePartDesign.about("brace", bars.brace())));
        barsRows.add(new Row("grips", () -> bars.grips().displayName(), by -> change(bars.withGrips(next(BarsDesign.Grips.values(), bars.grips(), by))), () -> BikePartDesign.about("grips", bars.grips())));
        barsRows.add(new Row("ends", () -> bars.ends().displayName(), by -> change(bars.withEnds(next(BarsDesign.Ends.values(), bars.ends(), by))), () -> BikePartDesign.about("ends", bars.ends())));
        barsRows.add(new Row("metal", () -> bars.metal().displayName(), by -> change(bars.withMetal(next(BarsDesign.Metal.values(), bars.metal(), by))), () -> BikePartDesign.about("tube", bars.metal())));
        barsRows.add(new Row("finish", () -> bars.finish().displayName(), by -> change(bars.withFinish(next(BarsDesign.Finish.values(), bars.finish(), by))), () -> BikePartDesign.about("bars_finish", bars.finish())));
    }

    private List<Row> rows() {
        return kind == Kind.TANK ? tankRows : kind == Kind.BARS ? barsRows : shapedRows(shape());
    }

    /** What there is to pick about one of the others: the motorcycle, which page of it, and what's on that. */
    private List<Row> shapedRows(ShapedDesign design) {
        List<Row> out = new ArrayList<>();
        out.add(onBike);
        int all = design.pages().size();
        int page = Math.min(pages.getOrDefault(kind, 0), all - 1);
        out.add(new Row("page", () -> say("page." + design.pageNames().get(page), page + 1, all), by -> pages.put(kind, Math.floorMod(page + by, all)), () -> say("row.page.hint")));
        for (Dial dial : design.pages().get(page)) {
            out.add(new Row(dial.key, () -> dial.says(design.get(dial)), by -> change(design.with(dial, dial.next(design.get(dial), by))), () -> dial.about(design.get(dial))));
        }
        return out;
    }

    static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.bikeparts." + key, with);
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    // ---- drawing it up ----

    public BikePartDesign design() {
        return design(kind);
    }

    private BikePartDesign design(Kind of) {
        return of == Kind.TANK ? tank : of == Kind.BARS ? bars : shaped.get(of);
    }

    private boolean onBars() {
        return kind == Kind.BARS;
    }

    /** The fairing, tail or saddle that's being drawn up. */
    private ShapedDesign shape() {
        return shaped.get(kind);
    }

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(BikePartDesign to) {
        BikePartDesign was = design(Kind.of(to));
        if (to.equals(was)) {
            return;
        }
        before.push(was);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(BikePartDesign to) {
        put(to);
        if (make != null) {
            refresh();
        }
    }

    private void put(BikePartDesign to) {
        if (to instanceof BarsDesign design) {
            bars = design;
        } else if (to instanceof TankDesign design) {
            tank = design;
        } else if (to instanceof ShapedDesign design) {
            shaped.put(Kind.of(to), design);
        }
        kind = Kind.of(to);
    }

    private void tab(Kind to) {
        kind = to;
        seen(null);
        refresh();
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void preset(int by) {
        if (kind != Kind.TANK && kind != Kind.BARS) {
            List<? extends ShapedDesign.Ready> all = shape().ready();
            int now = -1;
            for (int i = 0; i < all.size(); i++) {
                now = all.get(i).design().isLike(shape()) ? i : now;
            }
            change(all.get(now < 0 ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(now + by, all.size())).design());
        } else if (onBars()) {
            BarsDesign.Preset now = null;
            for (BarsDesign.Preset preset : BarsDesign.Preset.values()) {
                now = preset.design.bend().equals(bars.bend()) ? preset : now;
            }
            BarsDesign.Preset[] all = BarsDesign.Preset.values();
            change((now == null ? all[by > 0 ? 0 : all.length - 1] : next(all, now, by)).design);
        } else {
            TankDesign.Preset now = null;
            for (TankDesign.Preset preset : TankDesign.Preset.values()) {
                now = preset.design.form().equals(tank.form()) ? preset : now;
            }
            TankDesign.Preset[] all = TankDesign.Preset.values();
            change((now == null ? all[by > 0 ? 0 : all.length - 1] : next(all, now, by)).design);
        }
    }

    /** What the one it's shaped like is called, or that it's somebody's own. */
    private Component named() {
        if (kind != Kind.TANK && kind != Kind.BARS) {
            for (ShapedDesign.Ready each : shape().ready()) {
                if (each.design().isLike(shape())) {
                    return each.displayName();
                }
            }
        } else if (onBars()) {
            for (BarsDesign.Preset preset : BarsDesign.Preset.values()) {
                if (preset.design.bend().equals(bars.bend())) {
                    return preset.displayName();
                }
            }
        } else {
            for (TankDesign.Preset preset : TankDesign.Preset.values()) {
                if (preset.design.form().equals(tank.form())) {
                    return preset.displayName();
                }
            }
        }
        return say("own");
    }

    private void paste(@Nullable String text) {
        BikePartDesign shared = BikePartDesign.shared(text == null ? "" : text);
        if (shared == null) {
            showFeedback(say("no_code"), false);
        } else {
            change(shared);
            showFeedback(say("pasted"), true);
        }
    }

    // ---- the dots ----

    private int dots() {
        return kind == Kind.TANK ? LINES.length * Form.STATIONS : onBars() ? SPOTS.length : shape().lines().size() * shape().stations();
    }

    /** Where the dot numbered {@code dot} is, on the part as it's made for the motorcycle that's here. */
    private float[] dot(int dot, BikePartView.Seat seat) {
        if (kind != Kind.TANK && kind != Kind.BARS) {
            Dial.Line line = shape().lines().get(dot / shape().stations());
            return fit().dot(shape(), line, dot % shape().stations(), shape().get(line.at(dot % shape().stations())), side);
        }
        if (onBars()) {
            Bend bend = bars.bend();
            float[] at = switch (dot) {
                case LIFT -> new float[] {0.0F, bend.high(), bend.corners()[0][2]};
                case TIP -> Way.along(bend.at(Spot.GRIP), bend.points(), Bend.OUT + 1.3F);
                default -> bend.at(Spot.values()[dot - 1]);
            };
            return new float[] {at[0] * side, at[1], at[2]};
        }
        float k = BikePartShapes.small(seat.length());
        Line line = Line.values()[dot / Form.STATIONS];
        float t = Form.AT[dot % Form.STATIONS];
        float z = BikePartShapes.START + t * seat.length();
        return switch (line) {
            case TOP -> new float[] {0.0F, tank.form().at(line, t) * k, z};
            case WIDE -> new float[] {side * tank.form().at(line, t) * k, tank.form().belly(t) * k, z};
            case LOW -> new float[] {side * tank.form().skin(t, Form.round(1.0F))[0] * k, tank.form().at(line, t) * k, z};
        };
    }

    /** Where it goes on the motorcycle that's here. (That's the same whatever's drawn.) */
    private BikePartView.Seat seat() {
        Bike on = bikes.get(bike);
        boolean turns = design() instanceof FairingDesign fairing && fairing.turns();
        return seats.computeIfAbsent((bike * Kind.values().length + kind.ordinal()) * 2 + (turns ? 1 : 0),
                key -> BikePartView.Seat.of(onBars() ? BarsDesign.plain() : kind == Kind.TANK ? TankDesign.plain() : design(), on.frame, on.build));
    }

    /** What it has to be made to fit there. */
    private Fit fit() {
        return Fit.on(shape(), stances.computeIfAbsent(bike, key -> BikeStance.of(bikes.get(key).frame))).fit();
    }

    private int color(int dot) {
        return kind == Kind.TANK ? LINES[dot / Form.STATIONS] : onBars() ? SPOTS[dot] : shape().lines().get(dot / shape().stations()).color();
    }

    /** The dot under the mouse, the nearest to it or to whoever's looking; or -1. */
    private int dotAt(double mouseX, double mouseY) {
        if (dragged >= 0) {
            return dragged;
        }
        if (!overView(mouseX, mouseY)) {
            return -1;
        }
        frame();
        side = view.near();
        BikePartView.Seat seat = seat();
        int out = -1;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < dots(); i++) {
            Vector3f on = view.onScreen(seat.on(dot(i, seat)));
            float far = (float) Math.hypot(on.x - mouseX, on.y - mouseY);
            float worse = far - on.z * 0.01F;
            if (far < NEAR && worse < best) {
                best = worse;
                out = i;
            }
        }
        return out;
    }

    private void drag(double mouseX, double mouseY) {
        if (untouched == null) {
            return;
        }
        frame();
        double dx = mouseX - pulledX;
        double dy = mouseY - pulledY;
        if (untouched instanceof TankDesign was) {
            BikePartView.Seat seat = seat();
            float k = BikePartShapes.small(seat.length());
            Line line = Line.values()[dragged / Form.STATIONS];
            int station = dragged % Form.STATIONS;
            tank = was;
            float[] from = dot(dragged, seat);
            float[] axis = line == Line.WIDE ? new float[] {side, 0.0F, 0.0F} : new float[] {0.0F, 1.0F, 0.0F};
            float by = along(seat.on(from), seat.on(Way.along(from, axis, 1.0F)), dx, dy) / k / Form.EIGHTH;
            int steps = Math.round(by);
            tank = was.withForm(hasShiftDown() ? was.form().moved(line, steps) : was.form().with(line, station, was.form().line(line).get(station) + steps));
        } else if (untouched instanceof BarsDesign was) {
            BikePartView.Seat seat = seat();
            bars = was;
            float[] from = dot(dragged, seat);
            if (dragged == LIFT) {
                float by = along(seat.on(from), seat.on(Way.along(from, new float[] {0.0F, 1.0F, 0.0F}, 1.0F)), dx, dy);
                int steps = Math.round(by / Bend.QUARTER);
                Bend bend = was.bend().withLift(was.bend().lift() + steps);
                if (hasShiftDown()) { // (and everything that's on them)
                    float up = (bend.lift() - was.bend().lift()) * Bend.QUARTER;
                    for (Spot spot : Spot.values()) {
                        bend = bend.with(spot, Way.along(was.bend().at(spot), new float[] {0.0F, 1.0F, 0.0F}, up));
                    }
                }
                bars = was.withBend(bend);
                return;
            }
            float[] to = seat.off(view.moved(seat.on(from), dx, dy, nearer));
            to[0] *= side;
            if (dragged == TIP) {
                float[] way = Way.unit(Way.minus(to, was.bend().at(Spot.GRIP)));
                int sweep = Math.round((float) Math.toDegrees(Math.atan2(way[2], Math.max(0.05F, way[0]))) / Bend.STEP);
                int droop = Math.round((float) Math.toDegrees(-Math.asin(way[1])) / Bend.STEP);
                bars = was.withBend(was.bend().withSweep(sweep).withDroop(droop));
            } else {
                bars = was.withBend(was.bend().with(Spot.values()[dragged - 1], to));
            }
        } else if (untouched instanceof ShapedDesign was) {
            BikePartView.Seat seat = seat();
            shaped.put(kind, was);
            Dial.Line line = was.lines().get(dragged / was.stations());
            Dial dial = line.at(dragged % was.stations());
            int now = was.get(dial);
            int pixel = Math.round(1.0F / ShapedDesign.EIGHTH);
            float[] from = fit().dot(was, line, dragged % was.stations(), now, side);
            float[] to = fit().dot(was, line, dragged % was.stations(), now + pixel, side);
            int steps = Math.round(along(seat.on(from), seat.on(to), dx, dy) * pixel);
            shaped.put(kind, hasShiftDown() ? was.moved(line, steps) : was.with(dial, now + steps));
        }
    }

    /** How far along the way from {@code a} to {@code b}, a pixel apart on the motorcycle, the mouse has gone; up and down, if that points at whoever's looking. */
    private float along(float[] a, float[] b, double dx, double dy) {
        Vector3f p = view.onScreen(a);
        Vector3f q = view.onScreen(b);
        double wx = q.x - p.x;
        double wy = q.y - p.y;
        double long_ = wx * wx + wy * wy;
        double scale = view.scale();
        return (float) (long_ < scale * scale * 0.12 ? -dy / scale : (dx * wx + dy * wy) / long_);
    }

    private void letGo() {
        if (dragged >= 0) {
            dragged = -1;
            BikePartDesign now = design();
            if (untouched != null && !untouched.equals(now)) {
                set(untouched);
                change(now);
            }
            untouched = null;
        }
        turning = false;
        holding = false;
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private void tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 15);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), this::start, 8, BUTTONS_Y, 92, 18);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            showSign();
        }, 102, BUTTONS_Y, 74, 18);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design().share());
            showFeedback(say("copied"), true);
        }, WIDTH - 114, BUTTONS_Y, 52, 18);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 60, BUTTONS_Y, 52, 18);
        again = button(say("again"), this::start, 8, BUTTONS_Y, 120, 18);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 18);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 18);
        enough = button(say("enough"), this::finish, WIDTH - 128, BUTTONS_Y, 120, 18);
        enough.setTooltip(Tooltip.create(say("enough.hint")));
        tabs.clear();
        for (Kind each : Kind.values()) {
            Button tab = button(Component.empty(), () -> tab(each), ROWS_X + each.ordinal() * TAB, TOP - 3, TAB - 1, 18);
            tab.setTooltip(Tooltip.create(say("tab." + each.key())));
            tabs.add(tab);
        }
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 95, 13);
        tool(say("undo"), "undo.hint", this::undo, VIEW_X + 172, 16);
        undo = tools.getLast();
        tool(say("look"), "look.hint", view::next, VIEW_X + 190, 16);
        showSign();
        refresh();
    }

    private void showSign() {
        sign.setMessage(say(signed ? "signed" : "unsigned"));
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    private void refresh() {
        boolean drawing = phase == Phase.DRAWING;
        make.visible = sign.visible = copy.visible = paste.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).visible = drawing;
            tabs.get(i).active = i != kind.ordinal();
        }
        make.active = dragged < 0 && menu.canMake(design());
        undo.active = dragged < 0 && !before.isEmpty();
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design());
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
        enough.visible = phase == Phase.MAKING && work instanceof TankWork tank && tank.stage() == 2 && !tank.isPaused();
    }

    private static void click() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    void play(SoundEvent sound, float high, float loud) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design())) {
            return;
        }
        making = design();
        work = making.work();
        trace.reset();
        wire.clear();
        told = false;
        seen = menu.times();
        pulledBefore = 0.0F;
        atBefore = 0.0F;
        sinceBent = 99;
        mouseWas = Double.NaN;
        aim = work instanceof TankWork ? 0.0F : 0.5F;
        handwork.start(work);
        clearFeedback();
        send(BikePartMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
        if (work instanceof BarsWork bending) {
            hum(ModSounds.HEADER_BEND.get(), () -> bending.stage() == 0, () -> holding && !bending.isPaused() ? 0.3 + 0.4 * aim : 0.02, () -> 0.8 + 0.5 * aim);
        }
    }

    /** A noise that goes on for as long as {@code goes} says, {@code loud} and {@code high}. */
    void hum(SoundEvent sound, java.util.function.BooleanSupplier goes, java.util.function.DoubleSupplier loud, java.util.function.DoubleSupplier high) {
        BikeWork on = work;
        minecraft.getSoundManager().play(new WheelSound(sound, Vec3.atCenterOf(menu.pos()), () -> !isGoing() || work != on || !goes.getAsBoolean() ? -1.0 : loud.getAsDouble(), high, () -> { }));
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new BikePartMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(BikePartMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        int stage = work.stage();
        int input = BikeWork.input(holding, aim);
        trace.write(input);
        sinceBent++;
        if (work instanceof TankWork tank) {
            int burnt = tank.burnt();
            long open = tank.leaks().stream().filter(leak -> leak.closed() < 1.0F).count();
            atBefore = tank.at();
            work.step(input);
            if (tank.struck() >= 0.0F) {
                play(ModSounds.BODY_HAMMER.get(), 0.9F + 0.25F * minecraft.level.random.nextFloat(), 0.45F);
            }
            if (tank.burnt() > burnt) {
                play(ModSounds.HEADER_BURN.get(), 1.0F, 0.7F);
            }
            if (tank.stage() == 2 && stage == 2 && tank.leaks().stream().filter(leak -> leak.closed() < 1.0F).count() < open) {
                play(SoundEvents.LAVA_EXTINGUISH, 1.4F, 0.3F);
            }
            if (tank.stage() == 2 && !tank.isPaused() && tank.steps() % 7 == 0) {
                play(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 0.8F + 0.5F * minecraft.level.random.nextFloat(), 0.5F);
            }
            if (tank.stage() != stage) {
                if (tank.stage() == 1) {
                    hum(ModSounds.HEADER_TORCH.get(), () -> tank.stage() == 1 || tank.stage() == 2, () -> holding && !tank.isPaused() ? 0.6 : 0.03, () -> 1.0);
                } else if (tank.stage() == 2 || tank.isTightAtOnce()) {
                    play(SoundEvents.GENERIC_SPLASH, 0.8F, 0.4F);
                }
            }
        } else if (work instanceof BarsWork bending) {
            int bent = bending.bent();
            int snags = bending.snags();
            pulledBefore = bending.pulled();
            atBefore = bending.tip();
            work.step(input);
            if (bending.bent() > bent) {
                sinceBent = 0;
                pulledBefore = 0.0F;
                play(ModSounds.HEADER_CLUNK.get(), Math.abs(bending.missed(bent)) < 1.8F ? 1.08F : 0.86F, 0.6F);
                holding = false;
            }
            if (bending.stage() == 1 && !bending.isPaused()) {
                if (bending.snags() > snags) {
                    play(SoundEvents.TRIPWIRE_ATTACH, 0.6F, 0.8F);
                    while (!wire.isEmpty() && wire.getLast()[0] > bending.along()) {
                        wire.removeLast();
                    }
                } else if (holding && !bending.isStuck()) {
                    wire.add(new float[] {bending.along(), bending.tip()});
                    if (bending.steps() % 6 == 0) {
                        play(SoundEvents.WOOL_STEP, 1.6F, 0.2F);
                    }
                }
            }
        } else {
            handwork.step(work, input);
        }
        if (work.stage() != stage) {
            holding = false;
        }
        if (work.isUsed() && !told) {
            told = true;
            send(BikePartMakingPayload.USED, new byte[0]);
        }
        refresh();
        if (work.isOver()) {
            finish();
        }
    }

    private void finish() {
        verdict = work.verdict();
        send(BikePartMakingPayload.DONE, trace.toByteArray());
        waiting = Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (phase == Phase.MAKING) {
            step();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                play(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
            } else if (Util.getMillis() - waiting > 4000L) {
                phase(Phase.DRAWING);
            }
        } else {
            refresh();
        }
    }

    /** Whatever's under way stays the way it is. */
    @Override
    public void onClose() {
        if (phase == Phase.MAKING && work.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        lastTank = tank;
        lastBars = bars;
        LAST.putAll(shaped);
        kindLast = kind;
        int near = (int) bikes.stream().filter(Bike::near).count();
        bikeLast = bike >= near ? bike - near : bikeLast;
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public BikeWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up on the motorcycle numbered {@code bike}, looks at it from somewhere else, or puts the hand where it'd be, with the button down or not.

    public void show(BikePartDesign design, int bike) {
        this.bike = Math.floorMod(bike, bikes.size());
        tall = -1.0F;
        seen(null);
        set(design);
        before.clear();
    }

    /** Where on the screen the dot numbered {@code dot} is. */
    public float[] dotOnScreen(int dot) {
        frame();
        side = view.near();
        Vector3f on = view.onScreen(seat().on(dot(dot, seat())));
        return new float[] {on.x, on.y};
    }

    public void look(float yaw, float pitch) {
        view.look(yaw, pitch);
    }

    public void hand(boolean down, float at) {
        holding = down;
        aim = at;
    }

    /** Which page of what there is to pick is showing, from 0. */
    public void page(int page) {
        pages.put(kind, page);
    }

    // For Handwork.

    boolean isHolding() {
        return holding;
    }

    boolean isMaking() {
        return phase == Phase.MAKING;
    }

    /** Nothing's held down any more till it's pressed again. */
    void letUp() {
        holding = false;
    }

    float aim() {
        return aim;
    }

    // ---- the mouse and the keys ----

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROWS_X;
        int i = Mth.floor((mouseY - topPos - ROWS_Y) / ROW);
        return phase != Phase.DRAWING || x < 0 || x >= ROWS_WIDTH || i < 0 || i >= rows().size() ? -1 : i;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private static int valueX() {
        return ROWS_X + 46;
    }

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private void frame() {
        Box box = box();
        view.frame(box.middle, box.half, leftPos + VIEW_X + 3, topPos + TOP + 3, leftPos + VIEW_X + VIEW_WIDTH - 3, topPos + TOP + VIEW_HEIGHT - 3);
    }

    /** What there is to see: its middle, and half of how wide, high and long that is. */
    private record Box(float[] middle, float[] half) {
    }

    /** What's to be seen of a fairing, a tail or a saddle: it's slow to change its mind about that. Null to start again. */
    @Nullable
    private Box shown;

    private void seen(@Nullable Box box) {
        shown = box;
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[] {Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])};
    }

    /** Everything with a dot on it, and a bit round that. */
    private Box around(BikePartView.Seat seat) {
        float[] least = {0.0F, Float.MAX_VALUE, Float.MAX_VALUE};
        float[] most = {0.0F, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int i = 0; i < dots(); i++) {
            float[] at = seat.on(dot(i, seat));
            for (int n = 1; n < 3; n++) {
                least[n] = Math.min(least[n], at[n]);
                most[n] = Math.max(most[n], at[n]);
            }
        }
        // (A screen's over the top of it, and a tail has a lamp behind.)
        most[1] += design() instanceof FairingDesign fairing && fairing.screen().isThere() ? 1.0F + fairing.screenTall() * 0.8F : 1.5F;
        least[1] -= 1.5F;
        least[2] -= kind == Kind.FAIRING ? 2.5F : 1.5F;
        most[2] += kind == Kind.TAIL ? 3.0F : 1.5F;
        return new Box(new float[] {0.0F, (least[1] + most[1]) / 2.0F, (least[2] + most[2]) / 2.0F}, new float[] {5.5F, Math.max(4.6F, (most[1] - least[1]) / 2.0F), Math.max(6.0F, (most[2] - least[2]) / 2.0F)});
    }

    private Box box() {
        BikePartView.Seat seat = seat();
        if (kind != Kind.TANK && kind != Kind.BARS) {
            if (shown == null || dragged < 0) {
                Box wants = around(seat);
                seen(shown == null ? wants : new Box(mix(shown.middle, wants.middle, 0.15F), mix(shown.half, wants.half, 0.15F)));
            }
            return shown;
        }
        if (onBars()) {
            // From under the clamp to over their highest bit; and it's slow to change its mind about that, and never does while a dot's held.
            if (dragged < 0) {
                float high = Math.max(4.0F, bars.bend().high() + 2.0F);
                float low = -4.0F;
                for (Spot spot : Spot.values()) {
                    high = Math.max(high, bars.bend().at(spot)[1] + 2.0F);
                    low = Math.min(low, bars.bend().at(spot)[1] - 2.0F);
                }
                tall = tall < 0.0F ? high : Mth.lerp(0.12F, tall, high);
                deep = Mth.lerp(0.12F, deep, low);
            }
            float[] middle = seat.on(new float[] {0.0F, (tall + deep) / 2.0F, 1.5F});
            return new Box(new float[] {0.0F, middle[1], middle[2]}, new float[] {10.5F, Math.max(4.6F, (tall - deep) / 2.0F), 7.0F});
        }
        float[] middle = seat.on(new float[] {0.0F, 1.6F, BikePartShapes.START + seat.length() / 2.0F});
        return new Box(new float[] {0.0F, middle[1], middle[2]}, new float[] {5.5F, 5.6F, seat.length() / 2.0F + 3.0F});
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            holding = true;
            return true;
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && button <= 1) {
            boolean left = mouseX - leftPos >= valueX() && mouseX - leftPos < valueX() + 10;
            rows().get(row).step.accept(button == 1 || left ? -1 : 1);
            click();
            refresh();
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            int dot = button == 0 ? dotAt(mouseX, mouseY) : -1;
            if (dot >= 0) {
                dragged = dot;
                pulledX = mouseX;
                pulledY = mouseY;
                nearer = 0.0F;
                untouched = design();
            } else {
                turning = true;
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragged >= 0) {
            drag(mouseX, mouseY);
            return true;
        }
        if (turning) {
            view.turn((float) dragX * 1.1F, (float) dragY * 0.9F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        letGo();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0 && scrollY != 0.0) {
            rows().get(row).step.accept(scrollY > 0.0 ? 1 : -1);
            refresh();
            return true;
        }
        if (dragged >= 0) { // (towards whoever's looking, or away)
            nearer += (float) scrollY * 0.25F;
            drag(mouseX, mouseY);
            return true;
        }
        if (overView(mouseX, mouseY)) {
            view.zoom(scrollY > 0.0 ? 1.12F : 1.0F / 1.12F);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING) {
            if (key == GLFW.GLFW_KEY_SPACE) {
                holding = true;
                return true;
            }
            boolean more = key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_RIGHT;
            if (more || key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_LEFT) {
                aim = Mth.clamp(aim + (more ? 0.03F : -0.03F), 0.0F, 1.0F);
                return true;
            }
        } else if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && undo.active) {
            undo();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) {
            holding = false;
        }
        return super.keyReleased(key, scan, modifiers);
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < tabs.size() && phase == Phase.DRAWING; i++) { // (what's on each tab is what'd come out)
            Kind each = Kind.values()[i];
            graphics.renderFakeItem(CustomPartItem.fresh(CustomParts.get(design(each).part()).with(design(each))), tabs.get(i).getX() + (TAB - 1 - 16) / 2, tabs.get(i).getY() + 1);
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            Row of = rows().get(row);
            graphics.renderTooltip(font, font.split(mouseX - leftPos < valueX() ? say("row." + of.key + ".hint") : of.about.get(), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || dragged >= 0 || turning) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        int dot = dotAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design().materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (dot >= 0) {
            graphics.renderComponentTooltip(font, List.of(dotName(dot), say(dot == TIP && onBars() ? "dot.tip.hint" : dot > 0 && onBars() ? "dot.bend.hint" : "dot.hint").copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }

    private Component dotName(int dot) {
        if (kind != Kind.TANK && kind != Kind.BARS) {
            return say("line." + shape().lines().get(dot / shape().stations()).key());
        }
        if (onBars()) {
            return say("dot." + switch (dot) {
                case LIFT -> "lift";
                case GRIP -> "grip";
                case TIP -> "tip";
                default -> dot == 1 ? "inner" : "outer";
            });
        }
        return say("dot." + Line.values()[dot / Form.STATIONS].name().toLowerCase(Locale.ROOT));
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        if (phase == Phase.DRAWING) {
            drawView(graphics, mouseX, mouseY);
            drawRows(graphics, mouseX, mouseY);
            drawFigures(graphics);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + TOP;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        if (work instanceof TankWork tank) {
            switch (tank.stage()) {
                case 0 -> drawMallet(graphics, tank, partialTick, mouseX, mouseY, x0, y0, x1, y1);
                case 1 -> drawSeam(graphics, tank, partialTick, mouseX, mouseY, x0, y0, x1, y1);
                default -> drawWater(graphics, tank, partialTick, mouseX, mouseY, x0, y0, x1, y1);
            }
        } else if (work instanceof BarsWork bending) {
            if (bending.stage() == 0) {
                drawBender(graphics, bending, partialTick, mouseY, x0, y0, x1, y1);
            } else {
                drawWire(graphics, bending, partialTick, mouseY, x0, y0, x1, y1);
            }
        } else if (making instanceof ShapedDesign shaped) {
            handwork.draw(graphics, work, shaped, partialTick, mouseX, mouseY, x0, y0, x1, y1);
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component named = fit((phase == Phase.DRAWING ? design() : making).displayName(), WIDTH - 24 - font.width(title));
        graphics.drawString(font, named, WIDTH - 8 - font.width(named), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING) {
            drawFeedback(graphics, 8, UNDER_Y + 18, VIEW_WIDTH, 1);
        }
    }

    // ---- drawing it up ----

    /** What the motorcycle's painted, for what's drawn on it. */
    private int paint() {
        Bike on = bikes.get(bike);
        Fitted now = on.build.get(kind.slot);
        return !onBars() && now != null && now.part().design() == null ? now.color() : on.color;
    }

    private void drawView(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7985, 0xFF343A42);
        frame();
        int dot = dotAt(mouseX, mouseY);
        side = dragged >= 0 ? side : view.near();
        Bike on = bikes.get(bike);
        PartSlot slot = kind.slot;
        CustomPart part = CustomParts.get(design().part()).with(design());
        BikePartView.Seat seat = seat();
        BarsDesign.Trouble trouble = onBars() ? bars.trouble() : null;
        boolean sketched = dragged >= 0 || trouble != null;
        graphics.enableScissor(x0, y0, x1, y1);
        // (Without whatever's fixed to it, as long as it's only a sketch.)
        Build without = on.build.without(slot);
        PartSlot also = onBars() ? PartSlot.MIRRORS : kind == Kind.FAIRING ? PartSlot.HEADLIGHTS : kind == Kind.TAIL ? PartSlot.TAILLIGHTS : null;
        view.bike(graphics, on.frame, sketched ? also != null ? without.without(also) : without : on.build.with(slot, Fitted.tight(part).withColor(paint())), on.color);
        if (sketched) {
            view.sketch(graphics, part, kind == Kind.TANK ? BikePartShapes.tank(seat.length()) : onBars() ? BikePartShapes.BARS : fit().model(), seat,
                    trouble != null ? 0xE0503F : onBars() ? 0xC9CFD8 : kind == Kind.SADDLE ? shape().color(SaddleDesign.MAIN) : paint(), kind == Kind.SADDLE ? shape().color(SaddleDesign.MAIN) : 0xAAB0BA);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 290.0F);
        graphics.drawManaged(() -> {
            if (!onBars()) { // (a line through each row of dots, to see which belong together)
                int stations = kind == Kind.TANK ? Form.STATIONS : shape().stations();
                for (int line = 0; line < dots() / stations; line++) {
                    boolean held = dot >= 0 && dot / stations == line;
                    Vector3f was = null;
                    for (int i = 0; i < stations; i++) {
                        Vector3f at = view.onScreen(seat.on(dot(line * stations + i, seat)));
                        if (was != null) {
                            Ink.line(graphics, was.x, was.y, at.x, at.y, held ? 0.9F : 0.5F, (held ? 0xE0000000 : 0x80000000) | color(line * stations) & 0xFFFFFF);
                        }
                        was = at;
                    }
                }
            } else {
                Vector3f grip = view.onScreen(seat.on(dot(GRIP, seat)));
                Vector3f tip = view.onScreen(seat.on(dot(TIP, seat)));
                Ink.line(graphics, grip.x, grip.y, tip.x, tip.y, 0.7F, SPOTS[TIP]);
            }
            for (int i = 0; i < dots(); i++) {
                Vector3f at = view.onScreen(seat.on(dot(i, seat)));
                float big = i == dot ? 4.0F : onBars() ? 2.8F : 2.3F;
                Ink.disc(graphics, at.x, at.y, big + 1.0F, 0xFF15181C);
                Ink.disc(graphics, at.x, at.y, big, trouble != null ? RED : color(i));
                if (i == dot) {
                    Ink.disc(graphics, at.x, at.y, 1.3F, 0xFF15181C);
                }
            }
        });
        if (dragged >= 0) {
            Component now = trouble != null ? trouble(trouble) : onBars() ? say("size.bars", bars.wide(), bars.high()) : kind == Kind.TANK ? holds() : comesTo(shape());
            graphics.fill(x0, y1 - 13, x1, y1, 0xC8101418);
            graphics.drawString(font, fit(now, VIEW_WIDTH - 8), x0 + 4, y1 - 10, trouble != null ? RED : PALE, false);
        }
        graphics.pose().popPose();
        graphics.disableScissor();
        Component named = fit(named(), 78);
        graphics.drawString(font, named, x0 + 14 + (80 - font.width(named)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
    }

    private Component holds() {
        return say(tank.buckets() > 1.0F ? "size.tank" : "size.tank_one", BikePartText.quarters(tank.buckets()));
    }

    private static Component trouble(BarsDesign.Trouble trouble) {
        return say("trouble." + trouble.name().toLowerCase(Locale.ROOT));
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        int hovered = rowAt(mouseX, mouseY);
        int from = leftPos + valueX();
        int to = leftPos + ROWS_X + ROWS_WIDTH;
        for (int i = 0; i < rows().size(); i++) {
            Row row = rows().get(i);
            int y = topPos + ROWS_Y + i * ROW;
            graphics.drawString(font, fit(say("row." + row.key), valueX() - ROWS_X - 3), leftPos + ROWS_X, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, i == hovered ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = i == hovered && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, i == hovered && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 20);
            graphics.drawString(font, value, from + (to - from - font.width(value)) / 2, y + 2, 0xFF202020, false);
        }
    }

    /** How much it holds or how big it is, what it weighs, and what it does to how the motorcycle rides; or whatever's wrong with it. */
    private void drawFigures(GuiGraphics graphics) {
        int x = leftPos + ROWS_X;
        int y = topPos + ROWS_Y + rows().size() * ROW + 4;
        if (kind != Kind.TANK && kind != Kind.BARS) {
            ShapedDesign shape = shape();
            graphics.drawString(font, fit(is(shape), ROWS_WIDTH), x, y, DIM, false);
            rides(graphics, x, y + 10, shape.turn(), shape.drag(), shape.mass());
            Component more = more(shape);
            if (more != null) {
                graphics.drawString(font, fit(more, ROWS_WIDTH), x, y + 30, shape.rough() > 0.0F || shape.cool() > 0.0F ? GOOD : BAD, false);
            }
            return;
        }
        if (onBars()) {
            graphics.drawString(font, fit(say("size.bars", bars.wide(), bars.high()), ROWS_WIDTH), x, y, LABEL_COLOR, false);
            BarsDesign.Trouble trouble = bars.trouble();
            if (trouble != null) {
                List<FormattedCharSequence> lines = font.split(trouble(trouble), ROWS_WIDTH);
                for (int i = 0; i < Math.min(3, lines.size()); i++) {
                    graphics.drawString(font, lines.get(i), x, y + 10 + i * 10, BAD, false);
                }
                return;
            }
            graphics.drawString(font, fit(say("sits." + bars.sits()), ROWS_WIDTH), x, y + 10, DIM, false);
            rides(graphics, x, y + 20, bars.turn(), bars.drag(), bars.mass());
            return;
        }
        // A tank, as full as it'd be against the biggest there is.
        boolean sound = tank.isSound();
        graphics.drawString(font, fit(holds(), ROWS_WIDTH), x, y, sound ? LABEL_COLOR : BAD, false);
        if (!sound) {
            graphics.drawString(font, fit(say("trouble.small"), ROWS_WIDTH), x, y + 10, BAD, false);
            return;
        }
        rides(graphics, x, y + 10, tank.turn(), tank.drag(), tank.mass());
    }

    /** What sort of fairing, tail or saddle it is, in a few words. */
    private static Component is(ShapedDesign shape) {
        return shape instanceof FairingDesign fairing ? say("is.fairing." + fairing.sort()) : shape instanceof TailDesign tail ? say("is.tail." + (tail.isCowl() ? "cowl" : "fender"))
                : say("is.saddle." + BikePartText.comfort((SaddleDesign) shape) + (((SaddleDesign) shape).isSolo() ? ".solo" : ""));
    }

    /** What it does besides: for rough ground, or for keeping an engine cool. */
    @Nullable
    private static Component more(ShapedDesign shape) {
        return Math.round(shape.rough() * 100.0F) != 0 ? say("rides.rough", BikePartText.percent(shape.rough())) : Math.round(shape.cool() * 100.0F) != 0 ? say("rides.cool", BikePartText.percent(shape.cool())) : null;
    }

    /** All of that on one line, for while it's being pulled about. */
    private static Component comesTo(ShapedDesign shape) {
        return say("size.shaped", BikePartText.percent(shape.turn()), BikePartText.percent(shape.drag()), BikePartText.kilos(shape.mass()));
    }

    private void rides(GuiGraphics graphics, int x, int y, float turn, float drag, float mass) {
        Component corners = say("rides.turn", BikePartText.percent(turn));
        Component wind = say("rides.drag", BikePartText.percent(drag));
        graphics.drawString(font, corners, x, y, Math.round(turn * 100.0F) == 0 ? LABEL_COLOR : turn > 0.0F ? GOOD : BAD, false);
        graphics.drawString(font, wind, x + 6 + font.width(corners), y, Math.round(drag * 100.0F) == 0 ? LABEL_COLOR : drag < 0.0F ? GOOD : BAD, false);
        graphics.drawString(font, say("rides.mass", BikePartText.kilos(mass)), x, y + 10, LABEL_COLOR, false);
    }

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design().materials()) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        if (free) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.paint_booth.free"), leftPos + ROWS_X - 4 - x), x + 2, topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + 8;
        List<SizedIngredient> all = design().materials();
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = 21 + font.width("x" + all.get(i).count());
            if (mouseX >= x && mouseX < x + wide) {
                return i;
            }
            x += wide;
        }
        return -1;
    }

    // ---- making it ----

    /** A line or two of help along the bottom of the view. */
    void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    void heading(GuiGraphics graphics, Component text, Component done, int x0, int y0, int x1) {
        graphics.drawString(font, text, x0 + 8, y0 + 6, PALE, false);
        graphics.drawString(font, done, x1 - 8 - font.width(done), y0 + 6, MUTED_ON_DARK, false);
    }

    int metal(float by) {
        int color = making instanceof TankDesign of ? of.metal().color : making instanceof FairingDesign of ? of.metal().color : making instanceof TailDesign of ? of.metal().color : ((BarsDesign) making).metal().color;
        return 0xFF000000 | Ink.shade(0xFF000000 | color, by);
    }

    /** The hand goes where the mouse does, when that moves: whoever'd rather use the arrow keys can. */
    void follow(double mouse, float to) {
        if (phase == Phase.MAKING && mouse != mouseWas) {
            if (!Double.isNaN(mouseWas)) {
                aim = Mth.clamp(to, 0.0F, 1.0F);
            }
            mouseWas = mouse;
        }
    }

    /** The sheet from its side, going down into a bag of sand, and how deep it should be. */
    private void drawMallet(GuiGraphics graphics, TankWork tank, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 34;
        int right = x1 - 34;
        int rim = y0 + 62;
        int wide = right - left;
        float deep = 58.0F;
        follow(mouseX, (float) (mouseX - left) / wide);
        int done = 0;
        for (int i = 0; i < TankWork.ACROSS; i++) {
            done += tank.deep(i) >= tank.wants(i) - TankWork.NEARLY ? 1 : 0;
        }
        heading(graphics, say("stage.beat"), say("percent", done * 100 / TankWork.ACROSS), x0, y0, x1);
        float hand = Mth.lerp(partialTick, atBefore, tank.at());
        graphics.drawManaged(() -> {
            // The bag of sand it's beaten into.
            for (int i = 0; i < 40; i++) {
                float a = i / 40.0F;
                float b = (i + 1) / 40.0F;
                float ya = rim + 20 + 64 * bulge(a);
                float yb = rim + 20 + 64 * bulge(b);
                float xa = left - 14 + a * (wide + 28);
                float xb = left - 14 + b * (wide + 28);
                Ink.patch(graphics, xa, rim + 3, xb, rim + 3, xb, yb, xa, ya, i % 4 == 0 ? 0xFF624327 : i % 2 == 0 ? 0xFF6B4A2C : 0xFF67472A);
            }
            // Where it should end up.
            for (int i = 0; i < TankWork.ACROSS - 1; i++) {
                float a = left + (i + 0.5F) / TankWork.ACROSS * wide;
                float b = left + (i + 1.5F) / TankWork.ACROSS * wide;
                Ink.line(graphics, a, rim + tank.wants(i) * deep + 2.5F, b, rim + tank.wants(i + 1) * deep + 2.5F, 1.2F, GREEN);
            }
            // The sheet.
            float px = left - 16;
            float py = rim;
            for (int i = 0; i <= TankWork.ACROSS; i++) {
                float x = i == TankWork.ACROSS ? right + 16 : left + (i + 0.5F) / TankWork.ACROSS * wide;
                float y = i == TankWork.ACROSS ? rim : rim + Math.min(1.5F, tank.deep(i)) * deep;
                boolean over = i < TankWork.ACROSS && tank.deep(i) > tank.wants(i) + TankWork.EASY;
                float slope = Math.abs(y - py) / Math.max(1.0F, x - px);
                Ink.line(graphics, px, py + 0.8F, x, y + 0.8F, 3.6F, 0xFF15181C);
                Ink.line(graphics, px, py, x, y, 2.6F, over ? 0xFFE0705F : metal(1.08F - 0.3F * Math.min(1.0F, slope)));
                px = x;
                py = y;
            }
        });
        // The mallet, coming down.
        float hx = left + hand * wide;
        int place = Mth.clamp((int) (hand * TankWork.ACROSS), 0, TankWork.ACROSS - 1);
        float down = rim + Math.min(1.5F, tank.deep(place)) * deep;
        float since = tank.sinceBlow() + partialTick;
        float up = since > 5.0F || !holding && since > 3.0F ? 20.0F : 20.0F * Mth.sin(Math.min(1.0F, since / 5.0F) * Mth.HALF_PI);
        graphics.drawManaged(() -> {
            float my = down - 9.0F - up;
            Ink.line(graphics, hx, my, hx + 46.0F, my - 30.0F, 4.0F, 0xFF9A6B3C);
            Ink.disc(graphics, hx, my, 9.0F, 0xFF3A2A1C);
            Ink.disc(graphics, hx, my, 8.0F, 0xFFC59A62);
            Ink.disc(graphics, hx - 2.0F, my - 2.0F, 4.6F, 0xFFD9B27A);
            Ink.line(graphics, hx, down - 1.0F, hx, down + 3.0F, 1.0F, 0x80FFFFFF);
        });
        if (phase == Phase.MAKING) {
            boolean over = tank.deep(place) > tank.wants(place) + TankWork.EASY;
            boolean there = tank.deep(place) >= tank.wants(place) - TankWork.NEARLY;
            String what = tank.isUsed() ? over ? "beat_over" : there ? "beat_there" : done > TankWork.ACROSS / 2 ? "beat_rest" : "beating" : "beat";
            caption(graphics, say("say." + what), x0, x1, y1, over ? RED : there && tank.isUsed() ? GREEN : PALE);
        }
    }

    /** How far down the bag hangs there, 0 to 1. */
    private static float bulge(float at) {
        return (float) Math.sqrt(Math.max(0.0, 1.0 - Math.pow(at * 2.0 - 1.0, 6.0)));
    }

    /** What weld that much of a bead is: too little, enough only just, right, a lump, or a hole. */
    private static int beadColor(TankWork tank, int place) {
        float bead = tank.bead(place);
        return tank.isHole(place) ? RED : bead < TankWork.JOINED ? 0xFF3A414B : bead < TankWork.TIGHT ? AMBER : bead < TankWork.LUMP ? GREEN : 0xFFFF9C57;
    }

    /** Both halves, and the seam between them, with the torch over it. */
    private void drawSeam(GuiGraphics graphics, TankWork tank, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 18;
        int right = x1 - 18;
        int wide = right - left;
        int seam = y0 + 74;
        follow(mouseX, (float) (mouseX - left) / wide);
        int joined = 0;
        for (int i = 0; i < TankWork.SEAM; i++) {
            joined += tank.bead(i) >= TankWork.JOINED ? 1 : 0;
        }
        heading(graphics, say("stage.seam"), say("percent", joined * 100 / TankWork.SEAM), x0, y0, x1);
        TankDesign of = (TankDesign) making;
        for (int i = 0; i < wide; i++) {
            float t = (i + 0.5F) / wide;
            float up = (of.form().at(Line.TOP, t) - of.form().belly(t)) * 8.2F;
            float low = (of.form().belly(t) - of.form().at(Line.LOW, t)) * 8.2F;
            graphics.fillGradient(left + i, seam - Math.round(up), left + i + 1, seam, metal(1.12F), metal(0.78F));
            graphics.fillGradient(left + i, seam, left + i + 1, seam + Math.round(low), metal(0.92F), metal(0.46F));
            graphics.fill(left + i, seam, left + i + 1, seam + 1, 0xFF15181C);
        }
        float hand = Mth.lerp(partialTick, atBefore, tank.at());
        float tx = left + hand * wide;
        boolean lit = holding && phase == Phase.MAKING && !tank.isPaused();
        long now = Util.getMillis();
        graphics.drawManaged(() -> {
            for (int i = 0; i < TankWork.SEAM; i++) {
                float x = left + (i + 0.5F) / TankWork.SEAM * wide;
                if (tank.isHole(i)) {
                    Ink.disc(graphics, x, seam, 4.6F, 0xFF0C0D0F);
                    Ink.arc(graphics, x, seam, 3.8F, 5.0F, 0.0F, 1.0F, 0xFF7A3B2A);
                } else if (tank.bead(i) > 0.12F) {
                    float r = 1.4F + 2.1F * Math.min(1.9F, tank.bead(i));
                    Ink.disc(graphics, x, seam, r + 0.5F, 0xFF2A2620);
                    Ink.disc(graphics, x, seam, r, i % 2 == 0 ? 0xFFD8B26A : 0xFFC6A05E);
                    Ink.arc(graphics, x, seam, r * 0.55F, r * 0.8F, 0.0F, 0.3F, 0xFFF4E3BD);
                }
            }
            if (lit) {
                Ink.disc(graphics, tx, seam, 13.0F, 0x50FF8A2A);
                float flicker = 0.8F + 0.2F * Mth.sin(now * 0.09F);
                Ink.disc(graphics, tx, seam, 9.0F * flicker, 0x509AD8FF);
                Ink.disc(graphics, tx, seam, 4.0F * flicker, 0xE0FFF2D0);
                for (int i = 0; i < 8; i++) {
                    float t = ((now + i * 71L) % 340L) / 340.0F;
                    float way = (i * 37 % 10 - 4.5F) * 0.22F;
                    float sx = tx + way * 34.0F * t;
                    float sy = seam - 22.0F * t + 40.0F * t * t;
                    Ink.line(graphics, sx, sy, sx + way * 3.0F, sy - 2.0F, 1.0F, Math.round(255 * (1.0F - t)) << 24 | (i % 3 == 0 ? 0xFFF0B0 : 0xFFA63C));
                }
            }
            torch(graphics, tx, seam);
        });
        // How much there is all along it.
        int gy = y1 - 36;
        graphics.fill(left - 1, gy - 1, right + 1, gy + 9, 0xFF0B0C0E);
        for (int i = 0; i < TankWork.SEAM; i++) {
            int a = left + i * wide / TankWork.SEAM;
            graphics.fill(a, gy, left + (i + 1) * wide / TankWork.SEAM - 1, gy + 8, beadColor(tank, i));
        }
        if (phase == Phase.MAKING) {
            int place = Mth.clamp((int) (tank.at() * TankWork.SEAM), 0, TankWork.SEAM - 1);
            float bead = tank.bead(place);
            String what = tank.isHole(place) ? "seam_hole" : joined == 0 ? "seam" : joined == TankWork.SEAM ? "seam_done" : bead > TankWork.LUMP ? "seam_lump" : bead >= TankWork.TIGHT ? "seam_good" : "seam_more";
            caption(graphics, say("say." + what), x0, x1, y1, what.equals("seam_hole") ? RED : what.equals("seam_good") || what.equals("seam_done") ? GREEN : what.equals("seam") ? PALE : AMBER);
        }
    }

    private static void torch(GuiGraphics graphics, float tx, float ty) {
        Ink.line(graphics, tx + 2.0F, ty - 4.0F, tx + 8.0F, ty - 16.0F, 2.0F, 0xFFD9D4C8);
        Ink.line(graphics, tx + 7.0F, ty - 14.0F, tx + 13.0F, ty - 25.0F, 7.0F, 0xFFC98C9A);
        Ink.line(graphics, tx + 12.0F, ty - 23.0F, tx + 28.0F, ty - 52.0F, 6.0F, 0xFF33383F);
        Ink.line(graphics, tx - 3.0F, ty - 2.0F, tx - 40.0F, ty - 22.0F, 1.3F, 0xFFB8BEC8);
    }

    /** Under water, full of air, with bubbles wherever that gets out. */
    private void drawWater(GuiGraphics graphics, TankWork tank, float partialTick, int mouseX, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 18;
        int right = x1 - 18;
        int wide = right - left;
        int seam = y0 + 92;
        int top = y0 + 30;
        follow(mouseX, (float) (mouseX - left) / wide);
        long open = tank.leaks().stream().filter(leak -> leak.closed() < 1.0F).count();
        heading(graphics, say("stage.water"), open == 0 ? say("tight") : say("leaks", open), x0, y0, x1);
        graphics.fillGradient(x0, top, x1, y1, 0xFF2E6F9E, 0xFF12344F);
        TankDesign of = (TankDesign) making;
        for (int i = 0; i < wide; i++) {
            float t = (i + 0.5F) / wide;
            float up = (of.form().at(Line.TOP, t) - of.form().belly(t)) * 7.4F;
            float low = (of.form().belly(t) - of.form().at(Line.LOW, t)) * 7.4F;
            graphics.fillGradient(left + i, seam - Math.round(up), left + i + 1, seam, wet(metal(1.05F)), wet(metal(0.76F)));
            graphics.fillGradient(left + i, seam, left + i + 1, seam + Math.round(low), wet(metal(0.86F)), wet(metal(0.44F)));
        }
        long now = Util.getMillis();
        float hand = Mth.lerp(partialTick, atBefore, tank.at());
        float tx = left + hand * wide;
        boolean lit = holding && phase == Phase.MAKING && !tank.isPaused();
        graphics.drawManaged(() -> {
            for (int i = 0; i < TankWork.SEAM; i++) {
                float x = left + (i + 0.5F) / TankWork.SEAM * wide;
                float r = tank.isHole(i) ? 2.0F : 1.4F + 1.7F * Math.min(1.7F, tank.bead(i));
                Ink.disc(graphics, x, seam, r, wet(i % 2 == 0 ? 0xFFD8B26A : 0xFFC6A05E));
            }
            for (TankWork.Leak leak : tank.leaks()) {
                float x = left + leak.at * wide;
                if (leak.closed() >= 1.0F) {
                    Ink.disc(graphics, x, seam, 5.0F, 0xFFE3B95B);
                    Ink.arc(graphics, x, seam, 2.8F, 4.0F, 0.0F, 0.4F, 0xFFFFF0C0);
                    continue;
                }
                Ink.disc(graphics, x, seam, leak.hole ? 4.0F : 2.4F, 0xFF0C1218);
                int many = Math.round((leak.hole ? 16 : 9) * (1.0F - 0.75F * leak.closed()));
                for (int i = 0; i < many; i++) {
                    float t = ((now + i * 1270L / many) % 1270L) / 1270.0F;
                    float y = seam - t * (seam - top - 2);
                    float bx = x + 3.5F * Mth.sin(now * 0.004F + i * 2.1F) * t + (i % 5 - 2) * 2.4F * t;
                    float r = (1.0F + 1.7F * t) * (leak.hole ? 1.35F : 1.0F);
                    Ink.disc(graphics, bx, y, r, 0x90D8F2FF);
                    Ink.disc(graphics, bx - r * 0.3F, y - r * 0.3F, r * 0.4F, 0xD0FFFFFF);
                }
                if (leak.closed() > 0.0F) {
                    Ink.arc(graphics, x, seam, 8.0F, 10.0F, 0.0F, 1.0F, 0x60101418);
                    Ink.arc(graphics, x, seam, 8.0F, 10.0F, 0.0F, leak.closed(), GREEN);
                }
            }
            for (int i = 0; i < (x1 - x0) / 8; i++) { // the water's top
                float x = x0 + i * 8.0F;
                Ink.line(graphics, x, top + 1.2F * Mth.sin(now * 0.003F + i * 0.8F), x + 8.0F, top + 1.2F * Mth.sin(now * 0.003F + (i + 1) * 0.8F), 1.6F, 0xFFB7E2F7);
            }
            if (lit) {
                float flicker = 0.8F + 0.2F * Mth.sin(now * 0.09F);
                Ink.disc(graphics, tx, seam, 10.0F * flicker, 0x60FFB04A);
                Ink.disc(graphics, tx, seam, 4.0F * flicker, 0xE0FFF2D0);
            }
            torch(graphics, tx, seam);
        });
        if (phase == Phase.MAKING) {
            caption(graphics, say(tank.isPaused() ? "say.dunk" : open == 0 ? "say.tight" : "say.leaks"), x0, x1, y1, open == 0 ? GREEN : PALE);
        }
    }

    private static int wet(int color) {
        return mix(color, 0xFF1F5A84, 0.34F);
    }

    /** A pipe seen from its side, from (x0, y0) to (x1, y1), with the light on the top of it. */
    private void rod(GuiGraphics graphics, float x0, float y0, float x1, float y1, float half) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float long_ = Math.max(0.01F, (float) Math.hypot(dx, dy));
        float nx = -dy / long_;
        float ny = dx / long_;
        float[] lights = {0.42F, 0.72F, 1.0F, 1.22F, 0.98F, 0.7F};
        for (int i = 0; i < lights.length; i++) {
            float at = half * (1.0F - (i + 0.5F) / lights.length * 2.0F);
            Ink.line(graphics, x0 + nx * at, y0 + ny * at, x1 + nx * at, y1 + ny * at, half * 2.0F / lights.length + 0.5F, metal(lights[i]));
        }
    }

    /** Which way a point on the former is, that far round from where the pipe comes on to it at the top. */
    private static float turn(float degrees) {
        return (degrees - 90.0F) * Mth.DEG_TO_RAD;
    }

    /** The bender from above, going round as fast as the lever's pulled; and next to it what's been done of the handlebars so far. */
    private void drawBender(GuiGraphics graphics, BarsWork bending, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int high = y0 + 24;
        int low = y1 - 28;
        follow(mouseY, (float) (low - mouseY) / (low - high));
        // (For a moment after it's let go, the one that's just been done is still there to look at.)
        boolean shown = sinceBent < 14 && bending.bent() > 0;
        int bend = shown ? bending.bent() - 1 : Math.min(bending.bent(), BarsWork.BENDS - 1);
        heading(graphics, say("stage.bend"), say("marks", bend + 1, BarsWork.BENDS), x0, y0, x1);
        float mark = bending.mark(bend);
        float now = shown ? mark + bending.missed(bend) : Mth.lerp(partialTick, Math.min(pulledBefore, bending.pulled()), bending.pulled());
        float half = 4.0F + ((BarsDesign) making).gauge();
        float big = 23.0F + half;
        float cx = x0 + 150.0F;
        float cy = (y0 + y1) / 2.0F + 2.0F;
        float far = 60.0F;
        graphics.drawManaged(() -> {
            Ink.disc(graphics, cx, cy, 70.0F, 0xFF20242A);
            Ink.arc(graphics, cx, cy, 68.5F, 70.0F, 0.0F, 1.0F, 0xFF4B535E);
            for (int d = 0; d <= 150; d += 15) {
                float a = turn(d);
                float in = d % 45 == 0 ? 61.0F : 65.0F;
                Ink.line(graphics, cx + Mth.cos(a) * in, cy + Mth.sin(a) * in, cx + Mth.cos(a) * 68.0F, cy + Mth.sin(a) * 68.0F, 1.0F, 0xFF66707C);
            }
            float to = turn(mark);
            for (float off = -1.8F; off <= 1.81F; off += 0.45F) {
                float a = turn(mark + off);
                Ink.line(graphics, cx + Mth.cos(a) * (big + 6.0F), cy + Mth.sin(a) * (big + 6.0F), cx + Mth.cos(a) * 69.0F, cy + Mth.sin(a) * 69.0F, 1.2F, 0x603F8A56);
            }
            Ink.line(graphics, cx + Mth.cos(to) * 14.0F, cy + Mth.sin(to) * 14.0F, cx + Mth.cos(to) * 75.0F, cy + Mth.sin(to) * 75.0F, 1.2F, bend < 2 ? GREEN : BLUE);
            float ax = cx;
            float ay = cy - big;
            rod(graphics, ax - 130.0F, ay, ax, ay, half);
            int steps = Math.max(1, (int) (now / 6.0F));
            for (int i = 0; i < steps; i++) {
                float a = turn(now * i / steps);
                float b = turn(now * (i + 1) / steps + 0.6F);
                rod(graphics, cx + Mth.cos(a) * big, cy + Mth.sin(a) * big, cx + Mth.cos(b) * big, cy + Mth.sin(b) * big, half);
            }
            float end = turn(now);
            float ex = cx + Mth.cos(end) * big;
            float ey = cy + Mth.sin(end) * big;
            float wx = -Mth.sin(end);
            float wy = Mth.cos(end);
            rod(graphics, ex, ey, ex + wx * far, ey + wy * far, half);
            Ink.disc(graphics, cx, cy, big - half - 0.5F, 0xFF3B4550);
            Ink.disc(graphics, cx, cy, big - half - 3.0F, 0xFF59616C);
            Ink.disc(graphics, cx, cy, 5.0F, 0xFF23272D);
            Ink.patch(graphics, ax - 46.0F, ay - half - 7.0F, ax - 14.0F, ay - half - 7.0F, ax - 14.0F, ay - half, ax - 46.0F, ay - half, 0xFF59616C);
            float rx = cx + Mth.cos(end) * (big + half + 5.0F) + wx * 9.0F;
            float ry = cy + Mth.sin(end) * (big + half + 5.0F) + wy * 9.0F;
            Ink.line(graphics, cx, cy, rx, ry, 4.0F, 0xFFC7514A);
            Ink.line(graphics, rx, ry, rx + Mth.cos(end) * 40.0F, ry + Mth.sin(end) * 40.0F, 4.0F, 0xFFC7514A);
            Ink.disc(graphics, rx + Mth.cos(end) * 40.0F, ry + Mth.sin(end) * 40.0F, 3.4F, 0xFF23272D);
            Ink.disc(graphics, rx, ry, 5.0F, 0xFF8D949E);
            Ink.disc(graphics, rx, ry, 1.6F, 0xFF23272D);
        });
        // How hard it's pulled.
        int gx = x0 + 12;
        graphics.fill(gx - 1, high - 1, gx + 9, low + 1, 0xFF0B0C0E);
        graphics.fillGradient(gx, high, gx + 8, low, 0xFFC7514A, 0xFF2F5C3C);
        int needle = low - Math.round(aim * (low - high));
        graphics.fill(gx - 4, needle - 1, gx + 12, needle + 2, 0xFF101317);
        graphics.fill(gx - 3, needle, gx + 11, needle + 1, 0xFFFFFFFF);
        // What the pointer says.
        int left = x1 - 122;
        int top = y0 + 22;
        int off = Math.round((now - mark) * 10.0F);
        int color = shown ? Math.abs(off) <= 18 ? GREEN : off > 0 ? RED : AMBER : PALE;
        graphics.fill(left, top, x1 - 10, top + 44, 0xFF101317);
        graphics.drawString(font, say(bend < 2 ? "bend.wanted" : "bend.match"), left + 6, top + 5, MUTED_ON_DARK, false);
        Component wanted = say("degrees", String.format(Locale.ROOT, "%.1f", mark));
        graphics.drawString(font, wanted, x1 - 16 - font.width(wanted), top + 5, bend < 2 ? GREEN : BLUE, false);
        graphics.drawString(font, say(shown ? "bend.is" : "bend.now"), left + 6, top + 20, MUTED_ON_DARK, false);
        Component is = say("degrees", String.format(Locale.ROOT, "%.1f", now));
        graphics.pose().pushPose();
        graphics.pose().translate(x1 - 16 - font.width(is) * 1.5F, top + 18, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, is, 0, 0, color, false);
        graphics.pose().popPose();
        // The handlebars from the front, each bend as it's come out.
        graphics.fill(left, top + 48, x1 - 10, top + 104, 0xFF101317);
        graphics.drawManaged(() -> bars(graphics, bending, bend, shown ? now : bending.pulled(), (left + x1 - 10) / 2.0F, top + 97.0F));
        if (phase == Phase.MAKING) {
            String what = shown ? Math.abs(off) <= 18 ? "bend_good" : off > 0 ? "bend_over" : "bend_under" : holding ? now > mark ? "bend_past" : "bending" : bending.pulls() > 0 ? "bend_more" : bend == 2 ? "bend_other" : "bend";
            Component text = say("say." + what, Math.round(((BarsDesign) making).metal().springs * 1000.0F) / 10.0F);
            caption(graphics, text, x0, x1, y1, switch (what) {
                case "bend_good" -> GREEN;
                case "bend_over" -> RED;
                case "bend_under", "bend_more" -> AMBER;
                default -> PALE;
            });
        }
    }

    /** What the tube looks like so far, laid flat: bent on the left, then on the right; the one numbered {@code bend} is at {@code now} degrees. */
    private void bars(GuiGraphics graphics, BarsWork bending, int bend, float now, float cx, float y) {
        float[][] at = ((BarsDesign) making).bend().corners();
        float whole = 0.0F;
        for (int i = 1; i < at.length; i++) {
            whole += Way.size(Way.minus(at[i], at[i - 1]));
        }
        float scale = 50.0F / whole;
        for (int side = -1; side <= 1; side += 2) {
            float x = cx;
            float h = y;
            float way = 0.0F;
            for (int i = 1; i < at.length; i++) {
                float long_ = Way.size(Way.minus(at[i], at[i - 1])) * scale;
                float nx = x + side * Mth.cos(way * Mth.DEG_TO_RAD) * long_;
                float nh = h - Mth.sin(way * Mth.DEG_TO_RAD) * long_;
                Ink.line(graphics, x, h, nx, nh, 3.0F, i == at.length - 1 ? 0xFF3A3D44 : side < 0 == bend < 2 ? metal(1.1F) : metal(0.8F));
                Ink.disc(graphics, nx, nh, 1.5F, i >= at.length - 2 ? 0xFF3A3D44 : side < 0 == bend < 2 ? metal(1.1F) : metal(0.8F));
                x = nx;
                h = nh;
                if (i == 2 || i == 3) {
                    int number = (side < 0 ? 0 : 2) + i - 2;
                    float made = number < bending.bent() ? bending.mark(number) + bending.missed(number) : number == bend ? now : 0.0F;
                    way += i == 2 ? made : -made;
                }
            }
        }
    }

    /** The inside of the tube, laid out flat, with the end of the wire going along it. */
    private void drawWire(GuiGraphics graphics, BarsWork bending, float partialTick, int mouseY, int x0, int y0, int x1, int y1) {
        int left = x0 + 14;
        int right = x1 - 14;
        int high = y0 + 22;
        int low = y1 - 28;
        int wide = right - left;
        int tall = low - high;
        follow(mouseY, (float) (low - mouseY) / tall);
        heading(graphics, say("stage.wire"), say("percent", Math.round(bending.along() * 100.0F)), x0, y0, x1);
        for (int i = 0; i < wide; i++) {
            float at = (i + 0.5F) / wide;
            float middle = bending.middle(at);
            float room = bending.room(at) + 0.03F;
            int a = low - Math.round((middle + room) * tall);
            int b = low - Math.round((middle - room) * tall);
            graphics.fillGradient(left + i, a - 6, left + i + 1, a, metal(1.15F), metal(0.62F));
            graphics.fillGradient(left + i, a, left + i + 1, b, 0xFF0C0D10, 0xFF1D2026);
            graphics.fillGradient(left + i, b, left + i + 1, b + 6, metal(0.92F), metal(0.4F));
        }
        float along = left + bending.along() * wide;
        float tip = low - Mth.lerp(partialTick, atBefore, bending.tip()) * tall;
        boolean stuck = bending.isStuck();
        graphics.drawManaged(() -> {
            float px = left - 14;
            float py = low - bending.middle(0.0F) * tall;
            for (float[] each : wire) {
                float x = left + each[0] * wide;
                float y = low - each[1] * tall;
                Ink.line(graphics, px, py, x, y, 2.6F, 0xFF1A1C20);
                Ink.line(graphics, px, py - 0.7F, x, y - 0.7F, 1.2F, 0xFFC9302C);
                Ink.line(graphics, px, py + 0.7F, x, y + 0.7F, 1.0F, 0xFFE7B93C);
                px = x;
                py = y;
            }
            Ink.line(graphics, px, py, along, tip, 2.4F, 0xFFC9302C);
            Ink.disc(graphics, along, tip, 3.6F, 0xFF101317);
            Ink.disc(graphics, along, tip, 2.6F, stuck ? RED : AMBER);
        });
        if (phase == Phase.MAKING) {
            String what = stuck ? "wire_stuck" : bending.along() <= 0.0F ? "wire" : bending.along() > 0.86F ? "wire_nearly" : "wiring";
            caption(graphics, say("say." + what), x0, x1, y1, stuck ? RED : PALE);
        }
    }

    private static int mix(int a, int b, float t) {
        return net.minecraft.util.FastColor.ARGB32.lerp(t, a, b);
    }

    // ---- how it came out ----

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + Kind.of(making).key() + "." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then"), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + TOP + (BUTTONS_Y - 24 - height) / 2;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 320.0F);
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xF4181B20);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 7, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 23 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : MUTED_ON_DARK, false);
        }
        graphics.pose().popPose();
    }
}
