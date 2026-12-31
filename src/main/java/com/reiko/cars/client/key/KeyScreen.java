package com.reiko.cars.client.key;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.client.dash.Icon;
import com.reiko.cars.client.glass.BenchSound;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.FobButton;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyForm;
import com.reiko.cars.key.KeyMenu;
import com.reiko.cars.key.KeyPreset;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.key.Keychain;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Metal;
import com.reiko.cars.key.Teeth;
import com.reiko.cars.key.Valet;
import com.reiko.cars.key.Valets;
import com.reiko.cars.network.KeyCarsPayload;
import com.reiko.cars.network.KeyMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Key Bench: which car a key's for and what's cut into it, the fob, drawn by hand, what that's made of, and for a valet key, what it lets anybody do. Then the
 * cutting: a wheel that goes along the blank with the mouse and down into it for as long as the button's held, and a brush for the burrs.
 */
public final class KeyScreen extends ShopScreenBase<KeyMenu> {
    private static final int WIDTH = 408;
    private static final int HEIGHT = 238;
    /** How many of a screen's pixels a point of the board is. */
    private static final int POINT = 2;
    private static final int BOARD_X = 10;
    private static final int BOARD_Y = 20;
    private static final int BOARD_WIDTH = KeyDesign.WIDE * POINT;
    private static final int BOARD_HEIGHT = KeyDesign.TALL * POINT;
    /** What there is to pick from, beside it. */
    private static final int SIDE_X = BOARD_X + BOARD_WIDTH + 10;
    private static final int SIDE_WIDTH = WIDTH - 10 - SIDE_X;
    private static final int SIDE_Y = 23;
    private static final int ROW = 13;
    private static final int LABEL = 74;
    private static final int COST_Y = HEIGHT - 44;
    private static final int BUTTONS_Y = HEIGHT - 24;
    /** The blade to be drawn, on the first tab: where its shoulder and its uncut edge are, and how many pixels to each of its own measures. */
    private static final int BLADE_X = SIDE_X + 12;
    private static final int BLADE_Y = SIDE_Y + 3 * ROW + 21;
    private static final int BLADE = 2;
    /** The same, where it's cut. */
    private static final int WORK = 3;
    private static final int WORK_X = 48;
    private static final int WORK_Y = 80;

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int UNDO = 80;

    public static final int CAR = 0;
    public static final int FOB = 1;
    public static final int LOOK = 2;
    public static final int LIMITS = 3;
    private static final String[] TABS = {"car", "fob", "look", "limits"};

    /** What's going on. */
    private enum Phase {
        DRAWING, CUTTING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick, in line {@code slot} beside the board: what it is now, going on to the next or back, a color to show with it (or -1), and all there are. */
    private record Row(int slot, Component label, Component hint, Component value, IntConsumer step, int chip, @Nullable Runnable all) {
    }

    /** A little picture, drawn with its middle there. */
    private interface Picture {
        void draw(GuiGraphics graphics, int x, int y);
    }

    /** Something to press beside the board: with a picture on it, or a color, if it isn't words. {@code kind} is one that can be dragged off onto it. */
    private record Cell(int x, int y, int w, int h, Component text, @Nullable Picture picture, int color, Component hint, boolean on, boolean active, @Nullable KeyThing.Kind kind, Runnable does) {
    }

    /** One of a list to pick from: see {@link #choose}. */
    private record Choice(Component text, @Nullable Picture picture, int color, boolean on, Runnable does) {
    }

    /** Colors that go together: for whoever would sooner not choose. */
    private static final Object[][] SCHEMES = {
            {Finish.VINYL, DashColor.BLACK, DashColor.SILVER, Metal.STEEL}, {Finish.LEATHER, DashColor.SADDLE, DashColor.BRASS, Metal.BRASS}, {Finish.CARBON, DashColor.CHARCOAL, DashColor.RED, Metal.BLACK},
            {Finish.WOOD, DashColor.WALNUT, DashColor.GOLD, Metal.GOLD}, {Finish.GLOSS, DashColor.WHITE, DashColor.CYAN, Metal.STEEL}, {Finish.GLOSS, DashColor.PURPLE, DashColor.MAGENTA, Metal.BURNT},
            {Finish.SUEDE, DashColor.NAVY, DashColor.ICE, Metal.STEEL}, {Finish.VINYL, DashColor.OLIVE, DashColor.ORANGE, Metal.BLACK}, {Finish.BRUSHED, DashColor.SILVER, DashColor.BLACK, Metal.BLACK},
            {Finish.TURNED, DashColor.COPPER, DashColor.COPPER, Metal.COPPER}, {Finish.LEATHER, DashColor.OXBLOOD, DashColor.CREAM, Metal.GOLD}, {Finish.GLOSS, DashColor.PINK, DashColor.WHITE, Metal.COPPER},
            {Finish.VINYL, DashColor.LIME, DashColor.BLACK, Metal.BLACK}, {Finish.PAINTED, DashColor.RED, DashColor.SILVER, Metal.STEEL}};

    /** What was on the board last, so it's still there when somebody comes back. */
    private static KeyDesign last = KeyPreset.DAILY.design;
    private static boolean signed = true;
    private static Limits limits = Limits.PARKING;
    private static String label = "";
    @Nullable
    private static UUID lastCar;

    private KeyDesign design;
    private Phase phase = Phase.DRAWING;
    private int tab = CAR;
    /** The thing that's picked, or -1. */
    private int picked = -1;
    /** What there is to choose from just now, or null. */
    @Nullable
    private List<Choice> choices;
    private final Deque<KeyDesign> undo = new ArrayDeque<>();
    private final Random random = new Random();
    private int ticks;

    // What it's for.
    private List<KeyCarsPayload.KeyCar> cars = List.of();
    private boolean told;
    private boolean valet;
    /** Whether the locks are to be changed to {@link #teeth}. */
    private boolean fresh;
    private int teeth = Teeth.random();

    // The mouse.
    private enum Drag {
        NONE, EDGE, MOVE, SIZE, KIND, TURN, TEETH
    }

    private Drag drag = Drag.NONE;
    private float dragX;
    private float dragY;
    private int handle;
    /** What it was when the button went down, for having it back. */
    @Nullable
    private KeyDesign before;
    @Nullable
    private KeyThing.Kind carried;
    private double pointerX;
    private double pointerY;
    private float yaw = 24.0F;
    private float pitch = 8.0F;
    private boolean turned;

    // The cutting.
    private Cutting cutting = new Cutting(0);
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean used;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private String blade = "";
    private boolean holding;
    private boolean brushing;
    private int finished;
    private final List<float[]> sparks = new ArrayList<>();

    // What's being said, and till when.
    @Nullable
    private Component saying;
    private boolean sayingWell;
    private long sayingTill;

    private final List<Button> tabs = new ArrayList<>();
    private Button undoing;
    private Button one;
    private Button sign;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button brush;
    private Button done;
    private EditBox name;
    private EditBox words;
    private EditBox called;
    private EditBox only;

    public KeyScreen(KeyMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        titleLabelX = BOARD_X;
        com.reiko.cars.key.KeyWork held = com.reiko.cars.key.KeyWork.of(inventory.getSelected());
        design = held != null ? held.design() : last;
        seen = menu.times();
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.key." + key, with);
    }

    /** News of which cars are near. */
    public static void receive(KeyCarsPayload payload) {
        if (Minecraft.getInstance().screen instanceof KeyScreen screen) {
            screen.cars = payload.cars();
            screen.told = true;
            screen.refresh();
        }
    }

    // ---- buttons ----

    private Button button(Component text, Button.OnPress does, int x, int y, int w, int h) {
        return addRenderableWidget(Button.builder(text, does).bounds(leftPos + x, topPos + y, w, h).build());
    }

    private EditBox box(int x, int y, int w, int most, String what) {
        EditBox box = addRenderableWidget(new EditBox(font, leftPos + x, topPos + y, w, ROW - 1, say(what)));
        box.setMaxLength(most);
        return box;
    }

    @Override
    protected void init() {
        super.init();
        tabs.clear();
        for (int i = 0; i < TABS.length; i++) {
            int which = i;
            Button button = button(say("tab." + TABS[i]), pressed -> show(which), SIDE_X + i * 51, 4, 50, 14);
            button.setTooltip(Tooltip.create(say("tab." + TABS[i] + ".hint")));
            tabs.add(button);
        }
        undoing = button(say("undo"), button -> undo(), SIDE_X + SIDE_WIDTH - 42, 4, 42, 14);
        one = button(say("one"), button -> start(), SIDE_X, BUTTONS_Y, 82, 18);
        sign = button(Component.empty(), button -> {
            signed = !signed;
            refresh();
        }, SIDE_X + 84, BUTTONS_Y, 66, 18);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = button(say("copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            tell(say("copied"), true);
        }, SIDE_X + 152, BUTTONS_Y, 47, 18);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), button -> paste(minecraft.keyboardHandler.getClipboard()), SIDE_X + 201, BUTTONS_Y, 47, 18);
        paste.setTooltip(Tooltip.create(say("paste.hint")));
        again = button(say("again"), button -> start(), BOARD_X, BUTTONS_Y, 124, 18);
        back = button(say("back"), button -> phase(Phase.DRAWING), WIDTH - BOARD_X - 124, BUTTONS_Y, 124, 18);
        leave = button(say("leave"), button -> {
            PacketDistributor.sendToServer(KeyMakingPayload.of(KeyMakingPayload.STOP));
            phase(Phase.DRAWING);
        }, WIDTH - BOARD_X - 94, BUTTONS_Y, 94, 18);
        brush = button(say("brush"), button -> brush(), BOARD_X, BUTTONS_Y, 124, 18);
        brush.setTooltip(Tooltip.create(say("brush.hint")));
        done = button(say("done"), button -> finish(), WIDTH - BOARD_X - 124, BUTTONS_Y, 124, 18);
        name = box(BOARD_X + 32, BOARD_Y + BOARD_HEIGHT + 5, BOARD_WIDTH - 32, KeyDesign.LONGEST_NAME, "name");
        name.setResponder(text -> {
            if (name.isFocused() && !KeyDesign.tidy(text).equals(design.name)) {
                change(design.draft().named(text).done());
            }
        });
        words = box(SIDE_X + LABEL, SIDE_Y, SIDE_WIDTH - LABEL, KeyThing.LONGEST_TEXT, "words");
        words.setFilter(text -> text.length() == KeyThing.tidy(text).length() || text.isBlank());
        words.setResponder(text -> {
            KeyThing thing = thing();
            if (words.isFocused() && thing != null && thing.kind() == KeyThing.Kind.WORDS && !thing.text().equals(KeyThing.tidy(text))) {
                swap(thing.saying(text));
            }
        });
        called = box(SIDE_X + LABEL, SIDE_Y, SIDE_WIDTH - LABEL, Valet.LONGEST_LABEL, "called");
        called.setHint(say("called.hint").copy().withStyle(ChatFormatting.DARK_GRAY));
        called.setValue(label);
        called.setResponder(text -> label = Craft.tidy(text));
        only = box(SIDE_X + LABEL, SIDE_Y + ROW, SIDE_WIDTH - LABEL, Limits.LONGEST_NAME, "only");
        only.setHint(say("only.anybody").copy().withStyle(ChatFormatting.DARK_GRAY));
        only.setValue(limits.only());
        only.setResponder(text -> limits = limits.withOnly(text));
        refresh();
    }

    /** Opens tab {@code tab}. */
    public void show(int tab) {
        this.tab = tab;
        choices = null;
        picked = -1;
        refresh();
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        refresh();
    }

    private void refresh() {
        if (only == null) {
            return;
        }
        boolean drawing = phase == Phase.DRAWING;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).visible = drawing;
            tabs.get(i).active = i != tab;
        }
        undoing.visible = one.visible = sign.visible = copy.visible = paste.visible = drawing;
        undoing.active = !undo.isEmpty();
        one.active = canMake();
        one.setMessage(say(valet ? "one.valet" : "one"));
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = canMake();
        leave.visible = phase == Phase.CUTTING && !cutting.isUsed();
        brush.visible = phase == Phase.CUTTING && cutting.isUsed() && !brushing;
        done.visible = phase == Phase.CUTTING && cutting.isUsed();
        name.setHint(fit(design.displayName(), BOARD_WIDTH - 42).copy().withStyle(ChatFormatting.DARK_GRAY));
        box(name, drawing, design.name);
        KeyThing thing = thing();
        box(words, drawing && choices == null && thing != null && thing.kind() == KeyThing.Kind.WORDS, thing == null ? "" : thing.text());
        boolean held = drawing && tab == LIMITS && valet && choices == null;
        box(called, held, label);
        box(only, held, limits.only());
    }

    private static void box(EditBox box, boolean there, String says) {
        box.visible = there;
        if (!there) {
            box.setFocused(false);
        }
        if (!box.isFocused() && !box.getValue().equals(says)) {
            box.setValue(says);
        }
    }

    @Nullable
    private EditBox writing() {
        if (only != null) {
            for (EditBox box : List.of(name, words, called, only)) {
                if (box.visible && box.isFocused()) {
                    return box;
                }
            }
        }
        return null;
    }

    private void click() {
        sound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
    }

    private void sound(SoundEvent sound, float pitch, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private void tell(Component text, boolean good) {
        saying = text;
        sayingWell = good;
        sayingTill = net.minecraft.Util.getMillis() + 4500L;
    }

    // ---- what it's for ----

    /** The one that's picked: the last one again, if it's still about, or else the nearest. Null if there's none. */
    @Nullable
    public KeyCarsPayload.KeyCar car() {
        for (KeyCarsPayload.KeyCar each : cars) {
            if (each.id().equals(lastCar)) {
                return each;
            }
        }
        return cars.isEmpty() ? null : cars.get(0);
    }

    public void pick(KeyCarsPayload.KeyCar car) {
        lastCar = car.id();
        fresh = false;
        refresh();
    }

    /** Whether it's to be a valet key, and what for. */
    public void valet(boolean valet, String called, Limits what) {
        this.valet = valet;
        label = called;
        limits = what;
        refresh();
    }

    /** What's to be cut into it. */
    private int cuts() {
        KeyCarsPayload.KeyCar car = car();
        return isFresh() || car == null ? teeth : car.teeth();
    }

    /** Whether it's teeth that the locks of the car it's for haven't got yet. */
    private boolean isFresh() {
        KeyCarsPayload.KeyCar car = car();
        return car != null && (car.teeth() < 0 || fresh && !valet);
    }

    /** Has the locks changed to {@code teeth}. */
    public void teeth(int teeth) {
        this.teeth = teeth;
        fresh = true;
    }

    private KeyView.Dress dress(String blade) {
        KeyCarsPayload.KeyCar car = car();
        return new KeyView.Dress(blade, menu.badge(), car == null ? KeyModel.usual() : car.color());
    }

    /** Why it can't be made, but for what it takes; or null. */
    @Nullable
    private Component trouble() {
        KeyCarsPayload.KeyCar car = car();
        if (design.trouble() != null) {
            return design.trouble();
        }
        if (car == null) {
            return told ? say("no_cars", KeyMenu.NEAR) : null;
        }
        if (valet && car.valets() < 0) {
            return say("no_valets");
        }
        if (valet && car.teeth() < 0) {
            return say("key_first");
        }
        if (valet && car.valets() >= Valets.MOST) {
            return say("too_many", Valets.MOST);
        }
        return design.has(KeyThing.Kind.BADGE) && menu.badge() == null ? say("no_badge") : null;
    }

    private boolean canMake() {
        return car() != null && trouble() == null && menu.canMake(design);
    }

    // ---- the design ----

    /** Takes up {@code to} in place of what there is, which can be had back. */
    private void change(KeyDesign to) {
        if (!to.code().equals(design.code())) {
            remember(design);
            set(to);
        }
        refresh();
    }

    private void set(KeyDesign to) {
        design = to;
        last = to;
        if (picked >= design.things.size()) {
            picked = -1;
        }
    }

    private void remember(KeyDesign what) {
        undo.push(what);
        while (undo.size() > UNDO) {
            undo.removeLast();
        }
    }

    private void undo() {
        if (!undo.isEmpty()) {
            set(undo.pop());
            picked = -1;
            refresh();
        }
    }

    private void edit(Consumer<KeyDesign.Draft> how) {
        KeyDesign.Draft draft = design.draft();
        how.accept(draft);
        change(draft.done());
    }

    private void paste(@Nullable String text) {
        KeyDesign pasted = KeyDesign.shared(text == null ? "" : text);
        if (pasted == null) {
            tell(say("no_code"), false);
        } else {
            take(pasted);
            tell(say("pasted"), true);
        }
    }

    /** Puts {@code design} on the board. */
    public void take(KeyDesign design) {
        picked = -1;
        choices = null;
        change(design);
    }

    public KeyDesign design() {
        return design;
    }

    /** The thing that's picked, or null. */
    @Nullable
    private KeyThing thing() {
        return tab == FOB && picked >= 0 && picked < design.things.size() ? design.things.get(picked) : null;
    }

    /** Picks thing {@code index}, or none. */
    public void pick(int index) {
        picked = index;
        choices = null;
        if (words != null) {
            words.setFocused(false);
        }
        refresh();
    }

    /** Puts {@code with} in place of the thing that's picked. */
    private void swap(KeyThing with) {
        edit(draft -> draft.things.set(picked, with));
    }

    private boolean hasRoom(KeyThing.Kind kind) {
        return design.count(kind) < kind.most && design.things.size() < KeyDesign.MOST;
    }

    /** Puts {@code thing} on, and picks it. */
    private void add(KeyThing thing) {
        if (!hasRoom(thing.kind())) {
            tell(say("enough", thing.kind().most, thing.kind().displayName()), false);
            return;
        }
        int at = design.things.size();
        edit(draft -> draft.things.add(thing));
        pick(at);
        sound(ModSounds.LAMP_CLICK.get(), 1.1F, 0.5F);
    }

    private static boolean isFree(KeyDesign design, KeyThing thing) {
        for (KeyThing other : design.things) {
            boolean over = Math.abs(other.midX() - thing.midX()) < (other.w() + thing.w()) / 2.0F && Math.abs(other.midY() - thing.midY()) < (other.h() + thing.h()) / 2.0F;
            if (other.hits(thing) || over && !other.isRound() || over && Math.hypot(other.midX() - thing.midX(), other.midY() - thing.midY()) < (other.w() + thing.w()) / 2.0F) {
                return false;
            }
        }
        return design.fits(thing);
    }

    /** {@code thing}, in the nearest place to where it is that there's room for it; or if there isn't one, where it is. */
    private static KeyThing free(KeyDesign design, KeyThing thing) {
        KeyThing best = thing;
        double least = Double.MAX_VALUE;
        for (int y = 0; y <= KeyDesign.TALL - thing.h(); y += 2) {
            for (int x = 0; x <= KeyDesign.WIDE - thing.w(); x += 1) {
                double away = Math.hypot((x - thing.x()) * 1.3, y - thing.y());
                if (away < least && isFree(design, thing.at(x, y))) {
                    least = away;
                    best = thing.at(x, y);
                }
            }
        }
        return best;
    }

    /** A new one of {@code kind}: a button that does something none of the others does, if it's one of those. */
    private KeyThing fresh(KeyThing.Kind kind, int x, int y) {
        KeyThing thing = KeyThing.fresh(kind, x, y);
        if (kind == KeyThing.Kind.BUTTON) {
            for (KeyThing other : design.things) {
                if (other.kind() == kind) { // (and to go with the rest of them)
                    thing = new KeyThing(kind, 0, 0, other.w(), other.h(), other.style(), other.a(), other.b(), 0, "").middle(x, y);
                }
            }
            return following(thing.of(FobButton.LOCK.ordinal()));
        }
        return thing;
    }

    private KeyThing following(KeyThing thing) {
        if (thing.kind() != KeyThing.Kind.BUTTON) {
            return thing;
        }
        for (int i = 0; i < FobButton.values().length; i++) {
            KeyThing next = thing.of(thing.what() + i);
            if (!design.does(next.job())) {
                return next;
            }
        }
        return thing;
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        KeyCarsPayload.KeyCar car = car();
        if (car == null || !canMake()) {
            return;
        }
        cutting = new Cutting(cuts());
        trace.reset();
        sparks.clear();
        used = false;
        brushing = false;
        seen = menu.times();
        // (Where it's to be and when it was started are for the car to say.)
        Optional<Valet> with = valet ? Optional.of(new Valet(0L, label, limits, GlobalPos.of(minecraft.level.dimension(), BlockPos.ZERO), -1L)) : Optional.empty();
        PacketDistributor.sendToServer(KeyMakingPayload.start(design, car.id(), isFresh() ? teeth : -1, signed, with));
        phase(Phase.CUTTING);
        minecraft.getSoundManager().play(new BenchSound(ModSounds.KEY_WHEEL.get(), Vec3.atCenterOf(menu.pos()), () -> !isCutting() ? -1.0 : brushing ? 0.0 : cutting.isBiting() ? 0.85 : 0.35,
                () -> cutting.isBiting() ? 0.86 + 0.04 * Math.sin(ticks * 0.7) : 1.12));
    }

    private boolean isCutting() {
        return phase == Phase.CUTTING && minecraft != null && minecraft.screen == this;
    }

    /** How far from the shoulder of the blade the mouse is. */
    private float along() {
        return (float) (pointerX - leftPos - WORK_X) / WORK;
    }

    /** Puts the hand somewhere, for pictures of it being done: as if the mouse were {@code x} from the shoulder of the blade, held down. */
    public void hand(float x, boolean holding) {
        point(leftPos + WORK_X + x * WORK, topPos + 60);
        this.holding = holding;
    }

    /** Puts the mouse somewhere, for the same. */
    public void point(double x, double y) {
        pointerX = x;
        pointerY = y;
    }

    public Cutting cutting() {
        return cutting;
    }

    public boolean isDone() {
        return phase == Phase.DONE;
    }

    /** Puts the wheel away, and takes up the brush. */
    public void brush() {
        brushing = true;
        sound(SoundEvents.ITEM_PICKUP, 0.7F, 0.3F);
        refresh();
    }

    private void cut() {
        int x = Cutting.pack(along());
        int what = brushing ? holding ? Cutting.BRUSHING : Cutting.BRUSH : holding ? Cutting.DOWN : Cutting.UP;
        cutting.step(x, what);
        trace.write(x);
        trace.write(what);
        if (brushing && holding && ticks % 5 == 0) {
            sound(SoundEvents.BRUSH_GENERIC, 1.3F, 0.4F);
        }
        if (cutting.isUsed() && !used) {
            used = true;
            PacketDistributor.sendToServer(KeyMakingPayload.of(KeyMakingPayload.USED));
            refresh();
        }
        for (int i = 0; i < sparks.size(); i++) {
            float[] spark = sparks.get(i);
            spark[0] += spark[2];
            spark[1] += spark[3];
            spark[3] += 0.55F;
            spark[4]--;
        }
        sparks.removeIf(spark -> spark[4] <= 0.0F);
        if (cutting.isBiting() || brushing && holding && cutting.clean() < 0.99F) {
            for (int i = 0; i < 5; i++) {
                boolean hot = !brushing;
                sparks.add(new float[] {WORK_X + (hot ? cutting.at() : along()) * WORK, WORK_Y + (hot ? cutting.down() * WORK : 6.0F), (random.nextFloat() - 0.3F) * (hot ? 9.0F : 5.0F),
                        -random.nextFloat() * (hot ? 5.5F : 3.0F), 5 + random.nextInt(6), hot ? 1.0F : 0.0F});
            }
        }
        if (cutting.isOver()) {
            finish();
        }
    }

    /** Takes it out, as it is. */
    public void finish() {
        verdict = cutting.verdict();
        blade = cutting.profile();
        PacketDistributor.sendToServer(KeyMakingPayload.done(trace.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
        switch (phase) {
            case DRAWING -> {
                if (ticks % 60 == 0) {
                    PacketDistributor.sendToServer(KeyMakingPayload.of(KeyMakingPayload.ASK));
                }
                if (drag == Drag.NONE && !turned) {
                    yaw = 26.0F * Mth.sin(ticks * 0.03F);
                }
                refresh();
            }
            case CUTTING -> cut();
            case WAITING -> {
                if (menu.times() != seen) {
                    seen = menu.times();
                    finished = ticks;
                    fresh = false; // (that's what its locks are now)
                    phase(Phase.DONE);
                    sound(menu.result() >= KeyMenu.WASTED ? SoundEvents.ITEM_BREAK : menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
                } else if (net.minecraft.Util.getMillis() - waiting > 4000L) {
                    phase(Phase.DRAWING);
                }
            }
            default -> {
            }
        }
    }

    /** What's been started on is finished, as it is. */
    @Override
    public void onClose() {
        if (phase == Phase.CUTTING && cutting.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.CUTTING ? Phase.DRAWING : phase; // (so its noise stops)
    }

    // ---- what there is to pick beside the board ----

    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private Row row(int slot, String key, Component value, IntConsumer step, @Nullable Runnable all) {
        return new Row(slot, say("row." + key), say("row." + key + ".hint"), value, step, -1, all);
    }

    private Row color(int slot, Component label, DashColor now, Consumer<DashColor> with) {
        return new Row(slot, label, say("row.color.hint"), now.displayName(), by -> with.accept(next(DashColor.values(), now, by)), now.rgb, () -> choose(DashColor.values(), DashColor::displayName, null, now, with));
    }

    /** Shows all of {@code all} to pick from. */
    private <T> void choose(T[] all, Function<T, Component> says, @Nullable Function<T, Picture> picture, @Nullable T now, Consumer<T> with) {
        choices = new ArrayList<>();
        for (T each : all) {
            choices.add(new Choice(says.apply(each), picture == null ? null : picture.apply(each), each instanceof DashColor color ? color.rgb : -1, each == now || each.equals(now), () -> {
                choices = null;
                with.accept(each);
            }));
        }
        refresh();
    }

    private <T extends Enum<T>> Row pick(int slot, String key, T[] all, @Nullable T now, Function<T, Component> says, Consumer<T> with) {
        return row(slot, key, now == null ? say("own") : says.apply(now), by -> with.accept(now == null ? all[by > 0 ? 0 : all.length - 1] : next(all, now, by)), () -> choose(all, says, null, now, with));
    }

    private static Component emblem(int which) {
        return Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[which]);
    }

    /** A little picture of emblem {@code which}. */
    private static Picture stamped(int which) {
        int at = Stamp.SHAPES.length + which;
        return (graphics, x, y) -> graphics.blit(Stamps.SHEET, x - 7, y - 7, 14, 14, at % Stamp.COLUMNS * Stamp.CELL, at / Stamp.COLUMNS * Stamp.CELL, Stamp.CELL, Stamp.CELL, Stamp.CELL * Stamp.COLUMNS,
                Stamp.CELL * 5);
    }

    private static Picture pictured(FobButton job) {
        Icon icon = KeyArt.icon(job);
        return (graphics, x, y) -> {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0.0F);
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(job == FobButton.BACK ? 180.0F : 0.0F));
            icon.drawAt(graphics, 0.0F, 0.0F, icon == Icon.ARROW ? 8.0F : 10.0F, 0xFF202428);
            graphics.pose().popPose();
        };
    }

    /** Which car it is, with its plate, if it's got one. */
    private static Component about(KeyCarsPayload.KeyCar car) {
        return car.plate().isEmpty() ? car.name() : say("plated", car.name(), car.plate());
    }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        if (phase != Phase.DRAWING || choices != null) {
            return out;
        }
        if (tab == CAR) {
            KeyCarsPayload.KeyCar car = car();
            if (car == null) {
                return out;
            }
            KeyCarsPayload.KeyCar[] all = cars.toArray(KeyCarsPayload.KeyCar[]::new);
            int now = cars.indexOf(car);
            out.add(new Row(0, say("row.car"), say("row.car.hint", KeyMenu.NEAR), about(car), by -> pick(all[Math.floorMod(now + by, all.length)]), car.color(),
                    all.length < 2 ? null : () -> choose(all, KeyScreen::about, null, car, this::pick)));
            out.add(row(1, "which", say(valet ? "which.valet" : "which.full"), by -> valet = !valet, null));
            if (!valet) {
                out.add(row(2, "teeth", say(car.teeth() < 0 ? "teeth.first" : fresh ? "teeth.own" : "teeth.same"), by -> fresh = !fresh, null));
            }
        } else if (tab == LOOK) {
            int slot = 0;
            if (design.join != KeyDesign.Join.BARE) {
                out.add(pick(slot++, "finish", Finish.values(), design.finish, Finish::displayName, to -> edit(d -> d.finish = to)));
                if (design.finish != Finish.PAINTED) {
                    out.add(color(slot++, say("row.color"), design.color, to -> edit(d -> d.color = to)));
                }
                out.add(row(slot++, "rim", say("rim." + design.rim), by -> edit(d -> d.rim = Math.floorMod(d.rim + by, 4)), null));
                if (design.rim > 0) {
                    out.add(color(slot++, say("row.rim_color"), design.rimColor, to -> edit(d -> d.rimColor = to)));
                }
            }
            out.add(pick(slot++, "metal", Metal.values(), design.metal, Metal::displayName, to -> edit(d -> d.metal = to)));
            out.add(pick(slot++, "ring", Metal.values(), design.ring, Metal::displayName, to -> edit(d -> d.ring = to)));
            out.add(pick(slot++, "charm", Keychain.values(), design.charm, Keychain::displayName, to -> edit(d -> d.charm = to)));
            if (design.charm.isDyed()) {
                out.add(color(slot, say("row.charm_color"), design.charmColor, to -> edit(d -> d.charmColor = to)));
            }
        } else if (tab == LIMITS && valet) {
            out.add(row(2, "ready", KeyWords.ready(limits), by -> limits = KeyWords.next(limits, by), null));
            out.add(row(3, "pace", KeyWords.pace(limits), by -> limits = limits.withPace(Limits.next(Limits.PACES, limits.pace(), by)), null));
            out.add(row(4, "far", KeyWords.far(limits), by -> limits = limits.withFar(Limits.next(Limits.FARS, limits.far(), by)), null));
            out.add(row(5, "time", KeyWords.time(limits), by -> limits = limits.withMinutes(Limits.next(Limits.TIMES, limits.minutes(), by)), null));
            out.add(row(6, "power", KeyWords.power(limits), by -> limits = limits.withPower(Limits.next(Limits.POWERS, limits.power(), by)), null));
            out.add(row(7, "trunk", KeyWords.whether(limits.trunk()), by -> limits = limits.withTrunk(!limits.trunk()), null));
            out.add(row(8, "riders", KeyWords.whether(limits.riders()), by -> limits = limits.withRiders(!limits.riders()), null));
        } else if (tab == FOB && thing() == null) {
            out.add(pick(0, "preset", KeyPreset.values(), KeyPreset.of(design), KeyPreset::displayName, to -> take(to.design)));
            out.add(pick(1, "form", KeyForm.values(), KeyForm.of(design), KeyForm::displayName, to -> edit(d -> d.form(to))));
            out.add(pick(2, "edge", KeyDesign.Edge.values(), design.edge, KeyDesign.Edge::displayName, to -> edit(d -> d.edge = to)));
            out.add(pick(3, "thick", KeyDesign.Thick.values(), design.thick, KeyDesign.Thick::displayName, to -> edit(d -> d.thick = to)));
            out.add(pick(4, "join", KeyDesign.Join.values(), design.join, KeyDesign.Join::displayName, to -> edit(d -> d.join = to)));
            out.add(pick(5, "cut", KeyDesign.Cut.values(), design.cut, KeyDesign.Cut::displayName, to -> edit(d -> d.cut = to)));
        } else if (tab == FOB) {
            KeyThing thing = thing();
            int slot = thing.kind() == KeyThing.Kind.WORDS ? 1 : 0;
            switch (thing.kind()) {
                case BUTTON -> out.add(row(slot++, "does", thing.job().displayName(), by -> swap(thing.of(thing.what() + by)),
                        () -> choose(FobButton.values(), FobButton::displayName, KeyScreen::pictured, thing.job(), to -> swap(thing.of(to.ordinal())))));
                case EMBLEM -> out.add(row(slot++, "emblem", emblem(thing.what()), by -> swap(thing.of(thing.what() + by)),
                        () -> choose(java.util.stream.IntStream.range(0, Stamp.EMBLEMS.length).boxed().toArray(Integer[]::new), KeyScreen::emblem, KeyScreen::stamped, thing.what(), to -> swap(thing.of(to)))));
                case STONE -> out.add(new Row(slot++, say("row.gem"), say("row.gem.hint"), thing.gem().displayName(), by -> swap(thing.of(thing.what() + by)), thing.gem().rgb,
                        () -> choose(KeyThing.Gem.values(), KeyThing.Gem::displayName, null, thing.gem(), to -> swap(thing.of(to.ordinal())))));
                default -> {
                }
            }
            if (thing.kind().styles > 1) {
                out.add(row(slot++, "look", Component.translatable("key.reikocars.style." + thing.kind().key() + "." + thing.style()), by -> swap(thing.styled(thing.style() + by)), null));
            }
            if (thing.kind() == KeyThing.Kind.BUTTON && thing.style() != KeyThing.BUTTON_FLAT || thing.kind() == KeyThing.Kind.EMBLEM || thing.kind() == KeyThing.Kind.WORDS) {
                out.add(color(slot++, say(thing.kind() == KeyThing.Kind.BUTTON ? "row.button_color" : "row.color"), thing.a(), to -> swap(thing.colored(to, thing.b()))));
            }
            if (thing.kind() == KeyThing.Kind.BUTTON) {
                out.add(color(slot++, say("row.mark_color"), thing.b(), to -> swap(thing.colored(thing.a(), to))));
            }
            out.add(row(slot, "size", say("size", thing.w(), thing.h()), by -> swap(grown(thing, by)), null));
        }
        return out;
    }

    /** Bigger or smaller by {@code by}, about its middle. */
    private static KeyThing grown(KeyThing thing, int by) {
        return thing.sized(thing.w() + (thing.kind() == KeyThing.Kind.BUTTON && thing.style() == KeyThing.BUTTON_PILL ? 2 * by : by), thing.h() + by);
    }

    private Cell action(int slot, int which, int of, String key, boolean active, Runnable does) {
        int wide = (SIDE_WIDTH + 2) / of;
        return new Cell(SIDE_X + which * wide, SIDE_Y + slot * ROW + 3, wide - 2, ROW - 1, say("do." + key), null, -1, say("do." + key + ".hint"), false, active, null, does);
    }

    private List<Cell> cells() {
        List<Cell> out = new ArrayList<>();
        if (phase != Phase.DRAWING) {
            return out;
        }
        if (choices != null) {
            boolean colors = choices.get(0).color >= 0;
            boolean small = colors || choices.get(0).picture != null && choices.size() > 16;
            int across = colors ? 8 : small ? 8 : choices.size() > 24 ? 3 : 2;
            int wide = (SIDE_WIDTH + 1) / across;
            int high = colors ? 18 : small ? 20 : choices.get(0).picture != null ? 16 : ROW;
            for (int i = 0; i < choices.size(); i++) {
                Choice choice = choices.get(i);
                out.add(new Cell(SIDE_X + i % across * wide, SIDE_Y + i / across * high, wide - 1, high - 1, choice.text, choice.picture, choice.color, choice.text, choice.on, true, null, choice.does));
            }
            return out;
        }
        if (tab == CAR && isFresh()) {
            out.add(new Cell(SIDE_X + SIDE_WIDTH - 78, BLADE_Y + 7 + Cutting.HIGH * BLADE, 78, ROW - 1, say("do.random"), null, -1, say("do.random.hint"), false, true, null, () -> teeth = Teeth.random()));
        } else if (tab == LIMITS && !valet) {
            out.add(action(5, 0, 1, "valet", true, () -> valet = true));
        } else if (tab == LOOK) {
            out.add(action(9, 0, 2, "surprise", true, () -> {
                Object[] scheme = SCHEMES[random.nextInt(SCHEMES.length)];
                edit(d -> {
                    d.clad((Finish) scheme[0], (DashColor) scheme[1], 1 + random.nextInt(2), (DashColor) scheme[2]);
                    d.metal = d.ring = (Metal) scheme[3];
                });
            }));
        } else if (tab == FOB && thing() == null) {
            KeyThing.Kind[] kinds = KeyThing.Kind.values();
            int wide = (SIDE_WIDTH + 2) / kinds.length;
            for (int i = 0; i < kinds.length; i++) {
                KeyThing.Kind kind = kinds[i];
                boolean goes = hasRoom(kind) && (kind != KeyThing.Kind.BUTTON || design.join != KeyDesign.Join.BARE);
                out.add(new Cell(SIDE_X + i * wide, SIDE_Y + 7 * ROW + 3, wide - 2, ROW - 1, kind.displayName(), null, -1, Component.translatable("key.reikocars.thing." + kind.key() + ".hint"), false, goes, kind,
                        () -> add(free(design, fresh(kind, KeyDesign.WIDE / 2, KeyDesign.TALL / 2)))));
            }
            out.add(action(8, 0, 3, "even", true, () -> edit(d -> {
                for (int i = 1; i < KeyDesign.HANDLES / 2; i++) {
                    d.radii[KeyDesign.HANDLES - i] = d.radii[i];
                }
            })));
            out.add(action(8, 1, 3, "over", true, () -> edit(d -> {
                for (int i = 1; i < KeyDesign.HANDLES; i++) {
                    d.radii[i] = design.radius(KeyDesign.HANDLES - i);
                }
                d.things.replaceAll(KeyThing::mirrored);
            })));
            out.add(action(8, 2, 3, "clear", !design.things.isEmpty(), () -> edit(d -> d.things.clear())));
        } else if (tab == FOB) {
            KeyThing thing = thing();
            boolean room = hasRoom(thing.kind());
            out.add(action(6, 0, 2, "double", room, () -> add(free(design, following(thing)))));
            out.add(action(6, 1, 2, "mirror", room, () -> add(following(thing).mirrored())));
            out.add(action(7, 0, 2, "front", design.things.size() > 1, this::front));
            out.add(action(7, 1, 2, "delete", true, this::delete));
        }
        return out;
    }

    private void delete() {
        if (thing() != null) {
            int gone = picked;
            picked = -1;
            edit(draft -> draft.things.remove(gone));
            sound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.2F, 0.5F);
        }
    }

    /** In front of all the others; or if it is, behind them. */
    private void front() {
        int from = picked;
        int to = from == design.things.size() - 1 ? 0 : design.things.size() - 1;
        edit(draft -> draft.things.add(to, draft.things.remove(from)));
        pick(to);
    }

    // ---- where the mouse is ----

    private float boardX(double mouseX) {
        return (float) (mouseX - leftPos - BOARD_X) / POINT;
    }

    private float boardY(double mouseY) {
        return (float) (mouseY - topPos - BOARD_Y) / POINT;
    }

    private boolean overBoard(double mouseX, double mouseY) {
        float x = boardX(mouseX);
        float y = boardY(mouseY);
        return phase == Phase.DRAWING && x >= 0 && x < KeyDesign.WIDE && y >= 0 && y < KeyDesign.TALL;
    }

    @Nullable
    private Row rowAt(double mouseX, double mouseY) {
        for (Row row : rows()) {
            int x = leftPos + SIDE_X;
            int y = topPos + SIDE_Y + row.slot * ROW;
            if (mouseX >= x && mouseX < x + SIDE_WIDTH && mouseY >= y && mouseY < y + ROW) {
                return row;
            }
        }
        return null;
    }

    @Nullable
    private Cell cellAt(double mouseX, double mouseY) {
        for (Cell cell : cells()) {
            if (mouseX >= leftPos + cell.x && mouseX < leftPos + cell.x + cell.w && mouseY >= topPos + cell.y && mouseY < topPos + cell.y + cell.h) {
                return cell;
            }
        }
        return null;
    }

    /** The thing on top at that place on the board, or -1. */
    private int thingAt(float x, float y) {
        for (int i = design.things.size() - 1; i >= 0; i--) {
            KeyThing thing = design.things.get(i);
            if (thing.holds(x, y) || !thing.isRound() && x >= thing.x() && x <= thing.x() + thing.w() && y >= thing.y() && y <= thing.y() + thing.h()) {
                return i;
            }
        }
        return -1;
    }

    /** The nearest handle to that place, if it's near its edge, or -1. */
    private int handleAt(float x, float y) {
        if (Math.abs(design.inside(x, y)) > 4.0F) {
            return -1;
        }
        return Math.floorMod((int) Math.round(Math.atan2(x - KeyDesign.MID_X, KeyDesign.MID_Y - y) / (Math.PI * 2.0) * KeyDesign.HANDLES), KeyDesign.HANDLES);
    }

    private boolean onCorner(@Nullable KeyThing thing, float x, float y) {
        return thing != null && Math.abs(x - thing.x() - thing.w()) < 2.3F && Math.abs(y - thing.y() - thing.h()) < 2.3F;
    }

    /** Which notch of the blade on the first tab the mouse is over, or -1. */
    private int notchAt(double mouseX, double mouseY) {
        double x = (mouseX - leftPos - BLADE_X) / BLADE;
        double y = mouseY - topPos - BLADE_Y;
        int i = (int) Math.round((x - Cutting.FIRST) / Cutting.APART);
        return tab == CAR && phase == Phase.DRAWING && choices == null && car() != null && i >= 0 && i < Teeth.CUTS && y > -8 && y < Cutting.HIGH * BLADE ? i : -1;
    }

    // ---- the mouse and the keys ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        point(mouseX, mouseY);
        if (phase == Phase.CUTTING && button == 0 && mouseY < topPos + BUTTONS_Y - 2) {
            holding = true;
            return true;
        }
        Row row = button > 1 ? null : rowAt(mouseX, mouseY);
        if (row != null) {
            setFocused(null);
            double x = mouseX - leftPos - SIDE_X;
            boolean arrow = x >= LABEL && x < LABEL + 11 || x >= SIDE_WIDTH - 11;
            click();
            if (row.all != null && !arrow && button == 0) {
                row.all.run();
            } else {
                row.step.accept(button == 1 || x < LABEL + 11 && x >= LABEL ? -1 : 1);
            }
            refresh();
            return true;
        }
        Cell cell = button != 0 ? null : cellAt(mouseX, mouseY);
        if (cell != null) {
            setFocused(null);
            if (cell.kind != null && cell.active) {
                carried = cell.kind; // (it's put on when it's let go of)
                drag = Drag.KIND;
                before = design;
            } else if (cell.active) {
                click();
                cell.does.run();
            }
            refresh();
            return true;
        }
        int notch = button > 1 ? -1 : notchAt(mouseX, mouseY);
        if (notch >= 0 && isFresh()) {
            drag = Drag.TEETH;
            deepen(notch, mouseY);
            return true;
        }
        if (overBoard(mouseX, mouseY) && button <= 1) {
            setFocused(null);
            choices = null;
            press(boardX(mouseX), boardY(mouseY), button);
            refresh();
            return true;
        }
        if (choices != null) {
            choices = null;
            refresh();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Has notch {@code i} as deep as the mouse is. */
    private void deepen(int i, double mouseY) {
        int was = teeth;
        teeth = Teeth.with(teeth, i, (int) Math.round((mouseY - topPos - BLADE_Y) / (BLADE * Cutting.DEPTH)));
        if (teeth != was) {
            sound(ModSounds.LAMP_CLICK.get(), 1.3F - 0.06F * Teeth.at(teeth, i), 0.35F);
        }
    }

    private void press(float x, float y, int button) {
        before = design;
        if (tab != FOB) {
            drag = Drag.TURN;
            turned = true;
            return;
        }
        if (onCorner(thing(), x, y)) {
            drag = Drag.SIZE;
            return;
        }
        int on = thingAt(x, y);
        int edge = on >= 0 ? -1 : handleAt(x, y);
        pick(on);
        if (on >= 0 && button == 1) {
            delete();
        } else if (on >= 0) {
            KeyThing thing = design.things.get(on);
            drag = Drag.MOVE;
            dragX = x - thing.x();
            dragY = y - thing.y();
        } else if (edge >= 0) {
            drag = Drag.EDGE;
            handle = edge;
        }
    }

    /** Has {@code to} instead, for as long as the button's down: there's one to have back at the end of it. */
    private void slide(KeyDesign to) {
        design = to;
        last = to;
    }

    /** Pulls handle {@link #handle} to the mouse, and the one across from it the same way, unless shift's held. */
    private void pull(float x, float y) {
        double way = Math.PI * 2.0 * handle / KeyDesign.HANDLES;
        int out = (int) Math.round((x - KeyDesign.MID_X) * Math.sin(way) - (y - KeyDesign.MID_Y) * Math.cos(way));
        KeyDesign.Draft draft = design.draft();
        draft.radii[handle] = Math.clamp(out, KeyDesign.LEAST, KeyDesign.most(handle));
        if (!hasShiftDown()) {
            draft.radii[(KeyDesign.HANDLES - handle) % KeyDesign.HANDLES] = draft.radii[handle];
        }
        slide(draft.done());
    }

    /** Puts what's picked where the mouse has it, or just beside that if there it lines up with something: the middle of the fob, or another thing. */
    private KeyThing lined(KeyThing thing, boolean loose) {
        if (loose) {
            return thing;
        }
        float leastX = 1.6F;
        float leastY = 1.6F;
        int bestX = 0;
        int bestY = 0;
        float middle = KeyDesign.MID_X - thing.midX();
        if (Math.abs(middle) < leastX) {
            leastX = Math.abs(middle);
            bestX = (int) middle;
        }
        for (int i = 0; i < design.things.size(); i++) {
            KeyThing other = design.things.get(i);
            if (i == picked) {
                continue;
            }
            for (float off : new float[] {other.midX() - thing.midX(), KeyDesign.WIDE - other.midX() - thing.midX()}) {
                if (Math.abs(off) < leastX && off == Math.round(off)) {
                    leastX = Math.abs(off);
                    bestX = Math.round(off);
                }
            }
            float off = other.midY() - thing.midY();
            if (Math.abs(off) < leastY && off == Math.round(off)) {
                leastY = Math.abs(off);
                bestY = Math.round(off);
            }
        }
        return thing.at(thing.x() + bestX, thing.y() + bestY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        point(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double byX, double byY) {
        point(mouseX, mouseY);
        float x = boardX(mouseX);
        float y = boardY(mouseY);
        KeyThing thing = thing();
        switch (drag) {
            case EDGE -> pull(x, y);
            case TEETH -> {
                int notch = Math.clamp(Math.round(((float) (mouseX - leftPos - BLADE_X) / BLADE - Cutting.FIRST) / Cutting.APART), 0, Teeth.CUTS - 1);
                deepen(notch, mouseY);
            }
            case MOVE, SIZE -> {
                if (thing != null) {
                    KeyThing to;
                    if (drag == Drag.MOVE) {
                        to = lined(thing.at(Math.round(x - dragX), Math.round(y - dragY)), hasShiftDown());
                    } else {
                        int w = Math.round(x - thing.x());
                        int h = Math.round(y - thing.y());
                        boolean pill = thing.kind() == KeyThing.Kind.BUTTON && thing.style() == KeyThing.BUTTON_PILL;
                        KeyThing sized = new KeyThing(thing.kind(), thing.x(), thing.y(), pill || thing.kind() == KeyThing.Kind.WORDS ? w : Math.max(w, h),
                                thing.kind() == KeyThing.Kind.WORDS ? Math.max(h, Math.round((float) w * thing.h() / thing.w())) : h, thing.style(), thing.a(), thing.b(), thing.what(), thing.text());
                        to = sized.x() == thing.x() && sized.y() == thing.y() ? sized : thing; // (not pushed back off the edge of the board by it)
                    }
                    KeyDesign.Draft draft = design.draft();
                    draft.things.set(picked, to);
                    slide(draft.done());
                }
            }
            case TURN -> {
                yaw += (float) byX * 0.8F;
                pitch = Mth.clamp(pitch + (float) byY * 0.5F, -50.0F, 50.0F);
            }
            default -> {
                return drag == Drag.KIND || holding || super.mouseDragged(mouseX, mouseY, button, byX, byY);
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            holding = false;
        }
        if (drag != Drag.NONE) {
            Drag was = drag;
            drag = Drag.NONE;
            if (was == Drag.KIND && carried != null) {
                KeyThing.Kind kind = carried;
                carried = null;
                boolean on = overBoard(mouseX, mouseY);
                KeyThing thing = fresh(kind, on ? Math.round(boardX(mouseX)) : KeyDesign.WIDE / 2, on ? Math.round(boardY(mouseY)) : KeyDesign.TALL / 2);
                add(on ? thing : free(design, thing));
            } else if (before != null && !before.code().equals(design.code())) {
                remember(before);
            }
            before = null;
            refresh();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int by = scrollY > 0 ? 1 : -1;
        if (overBoard(mouseX, mouseY) && tab == FOB && drag == Drag.NONE) {
            int on = thing() != null ? picked : thingAt(boardX(mouseX), boardY(mouseY));
            if (on >= 0) {
                if (on != picked) {
                    pick(on);
                }
                swap(grown(thing(), by));
                return true;
            }
        }
        int notch = notchAt(mouseX, mouseY);
        if (notch >= 0 && isFresh()) {
            teeth = Teeth.with(teeth, notch, Teeth.at(teeth, notch) - by);
            return true;
        }
        Row row = rowAt(mouseX, mouseY);
        if (row != null) {
            row.step.accept(-by);
            refresh();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        EditBox writing = writing();
        if (writing != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
                setFocused(null);
                writing.setFocused(false);
                refresh();
                return true;
            }
            // (So that writing an E doesn't shut the screen.)
            return writing.keyPressed(key, scan, modifiers) || writing.canConsumeInput();
        }
        if (phase == Phase.CUTTING && key == GLFW.GLFW_KEY_SPACE) {
            holding = true;
            return true;
        }
        if (phase == Phase.DRAWING) {
            if (key == GLFW.GLFW_KEY_ESCAPE && (choices != null || thing() != null)) {
                if (choices != null) {
                    choices = null;
                    refresh();
                } else {
                    pick(-1);
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_Z && hasControlDown()) {
                undo();
                return true;
            }
            KeyThing thing = thing();
            if (thing != null) {
                int far = hasShiftDown() ? 4 : 1;
                switch (key) {
                    case GLFW.GLFW_KEY_DELETE, GLFW.GLFW_KEY_BACKSPACE -> delete();
                    case GLFW.GLFW_KEY_LEFT -> swap(thing.at(thing.x() - far, thing.y()));
                    case GLFW.GLFW_KEY_RIGHT -> swap(thing.at(thing.x() + far, thing.y()));
                    case GLFW.GLFW_KEY_UP -> swap(thing.at(thing.x(), thing.y() - far));
                    case GLFW.GLFW_KEY_DOWN -> swap(thing.at(thing.x(), thing.y() + far));
                    default -> {
                        return super.keyPressed(key, scan, modifiers);
                    }
                }
                return true;
            }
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
        if (phase != Phase.DRAWING || drag != Drag.NONE) {
            return;
        }
        Row row = rowAt(mouseX, mouseY);
        Cell cell = cellAt(mouseX, mouseY);
        if (row != null && mouseX - leftPos - SIDE_X < LABEL) {
            graphics.renderTooltip(font, font.split(row.hint, 200), mouseX, mouseY);
        } else if (cell != null && (cell.hint != cell.text || cell.color >= 0 || cell.picture != null)) {
            graphics.renderTooltip(font, font.split(cell.hint, 200), mouseX, mouseY);
        } else {
            int material = materialAt(mouseX, mouseY);
            if (material >= 0) {
                SizedIngredient wants = design.materials().get(material);
                graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(),
                        Component.translatable("gui.reikocars.wheels.carried", menu.carried(wants), wants.count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            }
        }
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
            int x = leftPos + BOARD_X;
            int y = topPos + BOARD_Y;
            sunken(graphics, x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT, 0xFF1A1D22);
            graphics.enableScissor(x, y, x + BOARD_WIDTH, y + BOARD_HEIGHT);
            drawBoard(graphics, mouseX, mouseY, partialTick);
            graphics.disableScissor();
            if (tab == CAR && choices == null && car() != null) {
                drawBlade(graphics, mouseX, mouseY);
            }
            drawRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 5;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        if (phase == Phase.CUTTING) {
            drawCutting(graphics, partialTick, x0, x1, y1);
        } else {
            graphics.fillGradient(x0, y0, x1, y1, 0xFF5A6A80, 0xFF2A333F); // (light enough for a black one)
            float turn = 34.0F * Mth.sin((ticks - finished + partialTick) * 0.04F);
            float[] at = KeyView.fitted(design, 176.0F);
            KeyView.draw(graphics, design, dress(blade), leftPos + 82.0F, (y0 + y1) / 2.0F + at[0], at[1], turn, 8.0F, 0.0F, KeyModel.Hang.DOWN, KeyModel.Press.NONE);
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    private void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x0 = leftPos + BOARD_X;
        int y0 = topPos + BOARD_Y;
        int x1 = x0 + BOARD_WIDTH;
        int y1 = y0 + BOARD_HEIGHT;
        graphics.fillGradient(x0, y0, x1, y1, 0xFF3B4757, 0xFF1F262F);
        if (tab == FOB) {
            for (int x = 0; x <= KeyDesign.WIDE; x += 8) {
                graphics.fill(x0 + x * POINT, y0, x0 + x * POINT + 1, y1, x == KeyDesign.WIDE / 2 ? 0x38FFFFFF : 0x14FFFFFF);
            }
            for (int y = 0; y <= KeyDesign.TALL; y += 8) {
                graphics.fill(x0, y0 + y * POINT, x1, y0 + y * POINT + 1, 0x14FFFFFF);
            }
            KeyView.draw(graphics, design, dress(Cutting.profile(cuts())), x0 + KeyDesign.MID_X * POINT, y0 + KeyDesign.MID_Y * POINT, POINT, 0.0F, 0.0F, 0.0F, KeyModel.Hang.DOWN, KeyModel.Press.NONE);
        } else {
            float[] at = KeyView.fitted(design, BOARD_HEIGHT - 12.0F);
            KeyView.draw(graphics, design, dress(Cutting.profile(cuts())), (x0 + x1) / 2.0F, (y0 + y1) / 2.0F + at[0], at[1], yaw, pitch, 0.0F, KeyModel.Hang.DOWN, KeyModel.Press.NONE);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, KeyView.OVER);
        if (tab == FOB) {
            drawEdge(graphics, mouseX, mouseY);
            drawThings(graphics, mouseX, mouseY);
        }
        Component trouble = trouble();
        if (net.minecraft.Util.getMillis() < sayingTill && saying != null) {
            caption(graphics, saying, x0, x1, y1, sayingWell ? GREEN : RED);
        } else if (trouble != null) {
            caption(graphics, trouble, x0, x1, y1, RED);
        }
        graphics.pose().popPose();
    }

    /** A word or two by the mouse. */
    private void hint(GuiGraphics graphics, Component text, int mouseX, int mouseY) {
        int wide = font.width(text) + 6;
        int x = Math.max(leftPos + BOARD_X, Math.min(mouseX + 9, leftPos + BOARD_X + BOARD_WIDTH - wide));
        int y = Math.max(topPos + BOARD_Y, mouseY - 14);
        graphics.fill(x, y, x + wide, y + 12, 0xD8101418);
        graphics.drawString(font, text, x + 3, y + 2, PALE, false);
    }

    private void drawEdge(GuiGraphics graphics, int mouseX, int mouseY) {
        float x0 = leftPos + BOARD_X;
        float y0 = topPos + BOARD_Y;
        float mx = boardX(mouseX);
        float my = boardY(mouseY);
        int near = drag == Drag.EDGE ? handle : drag == Drag.NONE && overBoard(mouseX, mouseY) && thingAt(mx, my) < 0 && !onCorner(thing(), mx, my) ? handleAt(mx, my) : -1;
        float[][] line = design.outline();
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            Ink.line(graphics, x0 + a[0] * POINT, y0 + a[1] * POINT, x0 + b[0] * POINT, y0 + b[1] * POINT, 1.0F, near >= 0 ? 0xF0FFFFFF : 0x80FFFFFF);
        }
        if (thing() != null && near < 0) {
            return;
        }
        for (int i = 0; i < KeyDesign.HANDLES; i++) {
            float[] at = design.handle(i);
            int x = Math.round(x0 + at[0] * POINT);
            int y = Math.round(y0 + at[1] * POINT);
            boolean on = near >= 0 && (i == near || !hasShiftDown() && i == (KeyDesign.HANDLES - near) % KeyDesign.HANDLES);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, 0xFF101214);
            graphics.fill(x - 1, y - 1, x + 2, y + 2, on ? AMBER : 0xFFE8EBEF);
        }
    }

    /** Round {@code thing}, {@code out} points off it. */
    private void outline(GuiGraphics graphics, KeyThing thing, float out, float wide, int color) {
        float x0 = leftPos + BOARD_X + (thing.x() - out) * POINT;
        float y0 = topPos + BOARD_Y + (thing.y() - out) * POINT;
        float x1 = x0 + (thing.w() + 2 * out) * POINT;
        float y1 = y0 + (thing.h() + 2 * out) * POINT;
        if (thing.isRound()) {
            Ink.arc(graphics, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F, (x1 - x0) / 2.0F - wide / 2.0F, (x1 - x0) / 2.0F + wide / 2.0F, 0.0F, 1.0F, color);
        } else {
            Ink.line(graphics, x0, y0, x1, y0, wide, color);
            Ink.line(graphics, x0, y1, x1, y1, wide, color);
            Ink.line(graphics, x0, y0, x0, y1, wide, color);
            Ink.line(graphics, x1, y0, x1, y1, wide, color);
        }
    }

    private void drawThings(GuiGraphics graphics, int mouseX, int mouseY) {
        BitSet wrong = design.misplaced();
        for (int i = wrong.nextSetBit(0); i >= 0; i = wrong.nextSetBit(i + 1)) {
            outline(graphics, design.things.get(i), 0.3F, 1.5F, RED);
        }
        KeyThing thing = thing();
        boolean here = overBoard(mouseX, mouseY);
        int on = here && drag == Drag.NONE ? thingAt(boardX(mouseX), boardY(mouseY)) : -1;
        if (on >= 0 && on != picked) {
            outline(graphics, design.things.get(on), 0.5F, 1.0F, 0xD0FFFFFF);
        }
        if (thing != null) {
            if (drag == Drag.MOVE && thing.midX() == KeyDesign.MID_X) {
                Ink.line(graphics, leftPos + BOARD_X + BOARD_WIDTH / 2.0F, topPos + BOARD_Y, leftPos + BOARD_X + BOARD_WIDTH / 2.0F, topPos + BOARD_Y + BOARD_HEIGHT, 1.0F, 0x9040DAF4);
            }
            outline(graphics, thing, 0.6F, 1.5F, AMBER);
            int x = leftPos + BOARD_X + (thing.x() + thing.w()) * POINT;
            int y = topPos + BOARD_Y + (thing.y() + thing.h()) * POINT;
            graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101214);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, drag == Drag.SIZE || here && onCorner(thing, boardX(mouseX), boardY(mouseY)) ? 0xFFFFFFFF : AMBER);
        }
        if (drag == Drag.KIND && carried != null && here) {
            KeyThing ready = fresh(carried, Math.round(boardX(mouseX)), Math.round(boardY(mouseY)));
            outline(graphics, ready, 0.0F, 1.5F, design.fits(ready) ? GREEN : RED);
        } else if (on >= 0) {
            KeyThing over = design.things.get(on);
            hint(graphics, over.kind() == KeyThing.Kind.BUTTON ? over.job().displayName() : over.kind() == KeyThing.Kind.EMBLEM ? emblem(over.what()) : over.kind() == KeyThing.Kind.STONE ? over.gem().displayName()
                    : over.kind().displayName(), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY + 1, LABEL_COLOR, false);
        if (phase != Phase.DRAWING) {
            KeyCarsPayload.KeyCar car = car();
            Component name = fit(car == null ? design.displayName() : say(valet ? "for.valet" : "for", design.displayName(), car.name()), 280);
            graphics.drawString(font, name, WIDTH - BOARD_X - font.width(name), titleLabelY + 1, DIM, false);
            return;
        }
        graphics.drawString(font, say("name"), BOARD_X, BOARD_Y + BOARD_HEIGHT + 8, LABEL_COLOR, false);
        if (choices != null) {
            return;
        }
        if (words.visible) {
            graphics.drawString(font, say("words"), SIDE_X, SIDE_Y + 3, LABEL_COLOR, false);
        }
        switch (tab) {
            case CAR -> {
                KeyCarsPayload.KeyCar car = car();
                if (car == null) {
                    says(graphics, say(told ? "no_cars.about" : "looking", KeyMenu.NEAR), 0, DIM);
                } else {
                    int y = BLADE_Y + Cutting.HIGH * BLADE + 7;
                    boolean fresh = isFresh();
                    Component about = say(valet ? "teeth.valet.about" : car.teeth() < 0 ? "teeth.first.about" : fresh ? "teeth.own.about" : "teeth.same.about");
                    List<FormattedCharSequence> lines = font.split(about, fresh ? SIDE_WIDTH - 84 : SIDE_WIDTH);
                    for (int i = 0; i < Math.min(3, lines.size()); i++) {
                        graphics.drawString(font, lines.get(i), SIDE_X, y + 2 + i * 10, fresh && car.teeth() >= 0 ? BAD : DIM, false);
                    }
                }
            }
            case FOB -> {
                if (thing() == null) {
                    graphics.drawString(font, say("put_on"), SIDE_X, SIDE_Y + 6 * ROW + 5, LABEL_COLOR, false);
                    says(graphics, say("fob.about"), 9 * ROW + 6, DIM);
                } else {
                    says(graphics, say("thing.about"), 8 * ROW + 6, DIM);
                }
            }
            case LIMITS -> {
                if (valet) {
                    graphics.drawString(font, say("called"), SIDE_X, SIDE_Y + 3, LABEL_COLOR, false);
                    graphics.drawString(font, say("only"), SIDE_X, SIDE_Y + ROW + 3, LABEL_COLOR, false);
                    says(graphics, say("limits.about"), 9 * ROW + 5, DIM);
                } else {
                    says(graphics, say("limits.none"), 0, DIM);
                }
            }
            default -> {
            }
        }
    }

    /** Some help beside the board, {@code down} from the top of that. */
    private void says(GuiGraphics graphics, Component text, int down, int color) {
        List<FormattedCharSequence> lines = font.split(text, SIDE_WIDTH);
        for (int i = 0; i < lines.size() && SIDE_Y + down + i * 10 < COST_Y - 9; i++) {
            graphics.drawString(font, lines.get(i), SIDE_X, SIDE_Y + down + i * 10, color, false);
        }
    }

    private void drawRows(GuiGraphics graphics, int mouseX, int mouseY) {
        Row hovered = rowAt(mouseX, mouseY);
        for (Row row : rows()) {
            int x = leftPos + SIDE_X;
            int y = topPos + SIDE_Y + row.slot * ROW;
            boolean on = hovered != null && hovered.slot == row.slot;
            graphics.drawString(font, fit(row.label, LABEL - 3), x, y + 3, LABEL_COLOR, false);
            int from = x + LABEL;
            int to = x + SIDE_WIDTH;
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, on ? 0xFFE4E8EE : 0xFFB4B9C0);
            graphics.drawString(font, "<", from + 4, y + 2, on && mouseX < from + 11 ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 9, y + 2, on && mouseX >= to - 11 ? 0xFF000000 : DIM, false);
            Component value = fit(row.value, to - from - 24 - (row.chip < 0 ? 0 : 12));
            int at = from + (to - from - font.width(value)) / 2;
            if (row.chip >= 0) {
                at += 6;
                graphics.fill(at - 13, y + 2, at - 3, y + ROW - 3, 0xFF202020);
                graphics.fill(at - 12, y + 3, at - 4, y + ROW - 4, 0xFF000000 | row.chip);
            }
            graphics.drawString(font, value, at, y + 2, 0xFF202020, false);
        }
        Cell over = cellAt(mouseX, mouseY);
        for (Cell cell : cells()) {
            int x = leftPos + cell.x;
            int y = topPos + cell.y;
            boolean on = over != null && over.x == cell.x && over.y == cell.y;
            graphics.fill(x, y, x + cell.w, y + cell.h, cell.on ? 0xFFFFFFFF : 0xFF555555);
            int fill = !cell.active ? 0xFF8C9198 : cell.on ? 0xFFF7E3A8 : on ? 0xFFE4E8EE : 0xFFB4B9C0;
            graphics.fill(x + 1, y + 1, x + cell.w - 1, y + cell.h - 1, cell.color >= 0 ? 0xFF000000 | cell.color : fill);
            boolean wordy = cell.color < 0 && (cell.picture == null || cell.w > 40);
            if (cell.picture != null) {
                cell.picture.draw(graphics, wordy ? x + 9 : x + cell.w / 2, y + cell.h / 2);
            }
            if (wordy) {
                int room = cell.w - 4 - (cell.picture == null ? 0 : 16);
                Component text = fit(cell.text, room);
                int at = cell.picture == null ? x + (cell.w - font.width(text)) / 2 : x + 18;
                graphics.drawString(font, text, at, y + (cell.h - 7) / 2, cell.active ? 0xFF202020 : 0xFF5B6068, false);
            }
        }
        if (drag == Drag.KIND && carried != null && !overBoard(mouseX, mouseY)) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, KeyView.OVER);
            graphics.drawString(font, carried.displayName(), mouseX + 6, mouseY - 4, PALE, true);
            graphics.pose().popPose();
        }
    }

    // ---- the blade ----

    /** A blade from the side with its shoulder at ({@code x}, {@code y}), {@code big} pixels to each of its measures: how deep it is goes by {@code deep}. */
    private void drawMetal(GuiGraphics graphics, float x, float y, float big, java.util.function.IntToDoubleFunction deep, float dark) {
        float high = Cutting.HIGH * big;
        for (int i = 0; i < Cutting.LONG; i++) {
            float a = (float) deep.applyAsDouble(i) * big;
            float b = (float) deep.applyAsDouble(i + 1) * big;
            int face = 0xFF000000 | design.metal.at(i / (float) Cutting.LONG);
            float x0 = x + i * big;
            float x1 = x0 + big;
            Ink.patch(graphics, x0, y + a, x1, y + b, x1, y + high * 0.72F, x0, y + high * 0.72F, Ink.shade(face, dark));
            Ink.patch(graphics, x0, y + a, x1, y + b, x1, y + b + 0.5F * big, x0, y + a + 0.5F * big, Ink.shade(face, dark * 1.25F));
            Ink.patch(graphics, x0, y + high * 0.72F, x1, y + high * 0.72F, x1, y + high * 0.82F, x0, y + high * 0.82F, Ink.shade(face, dark * 0.62F));
            Ink.patch(graphics, x0, y + high * 0.82F, x1, y + high * 0.82F, x1, y + high, x0, y + high, Ink.shade(face, dark * 0.92F));
        }
        // Its tip, and the shoulder it stops at.
        int face = 0xFF000000 | design.metal.at(1.0F);
        float end = x + Cutting.LONG * big;
        float low = (float) deep.applyAsDouble(Cutting.LONG) * big;
        Ink.patch(graphics, end, y + low, end + 7.0F * big, y + high * 0.62F, end + 7.0F * big, y + high * 0.7F, end, y + high, Ink.shade(face, dark * 0.95F));
        int foot = 0xFF000000 | design.metal.at(0.0F);
        graphics.fill(Math.round(x - 5.0F * big), Math.round(y - 3.0F * big), Math.round(x), Math.round(y + high + 3.0F * big), Ink.shade(foot, dark * 0.8F));
        graphics.fill(Math.round(x - 5.0F * big), Math.round(y - 3.0F * big), Math.round(x), Math.round(y - 2.5F * big), Ink.shade(foot, dark * 1.1F));
    }

    /** What's to be cut, on the first tab: with a number over each notch, for whoever would sooner go by those. */
    private void drawBlade(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + SIDE_X;
        int y0 = topPos + BLADE_Y - 17;
        int y1 = topPos + BLADE_Y + Cutting.HIGH * BLADE + 3;
        sunken(graphics, x0, y0, x0 + SIDE_WIDTH, y1, 0xFF232A33);
        graphics.fillGradient(x0, y0, x0 + SIDE_WIDTH, y1, 0xFF313B48, 0xFF1C222A);
        boolean fresh = isFresh();
        int cuts = cuts();
        int over = notchAt(mouseX, mouseY);
        int x = leftPos + BLADE_X;
        int y = topPos + BLADE_Y;
        graphics.enableScissor(x0, y0, x0 + SIDE_WIDTH, y1);
        for (int deep = 0; deep < Teeth.DEEP && fresh; deep++) {
            int at = Math.round(y + deep * Cutting.DEPTH * BLADE);
            graphics.fill(x0, at, x0 + SIDE_WIDTH, at + 1, 0x20FFFFFF);
        }
        drawMetal(graphics, x, y, BLADE, i -> Cutting.ideal(cuts, i), 1.0F);
        for (int i = 0; i < Teeth.CUTS; i++) {
            int nx = Math.round(x + Cutting.notch(i) * BLADE);
            String deep = Integer.toString(Teeth.at(cuts, i));
            boolean on = fresh && (over == i);
            graphics.drawString(font, deep, nx - font.width(deep) / 2, y0 + 3, on ? AMBER : fresh ? PALE : MUTED_ON_DARK, false);
            if (fresh) {
                int ny = Math.round(y + Teeth.at(cuts, i) * Cutting.DEPTH * BLADE);
                graphics.fill(nx - 3, ny - 2, nx + 4, ny + 3, 0xFF101214);
                graphics.fill(nx - 2, ny - 1, nx + 3, ny + 2, on ? AMBER : 0xFFE8EBEF);
            }
        }
        graphics.disableScissor();
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + SIDE_X;
        boolean free = minecraft.player.hasInfiniteMaterials();
        List<SizedIngredient> all = design.materials();
        for (SizedIngredient material : all) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        Component each = Component.translatable("gui.reikocars.paint_booth.free");
        if (free && font.width(each) < leftPos + WIDTH - BOARD_X - x) {
            graphics.drawString(font, each, x + 2, topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + SIDE_X;
        List<SizedIngredient> all = design.materials();
        for (int i = 0; i < all.size() && y >= 0 && y < 16; i++) {
            int wide = 21 + font.width("x" + all.get(i).count());
            if (mouseX >= x && mouseX < x + wide) {
                return i;
            }
            x += wide;
        }
        return -1;
    }

    // ---- the work ----

    /** The blank in its vise, a line where it's to be cut to, and the wheel. */
    private void drawCutting(GuiGraphics graphics, float partialTick, int x0, int x1, int y1) {
        int x = leftPos + WORK_X;
        int y = topPos + WORK_Y;
        int cuts = cutting.teeth();
        // The vise.
        graphics.fill(x0, y + Cutting.HIGH * WORK - 12, x1, y + Cutting.HIGH * WORK - 11, 0xFF0C0E11);
        graphics.fillGradient(x0, y + Cutting.HIGH * WORK + 3, x1, y1, 0xFF4A515B, 0xFF22262C);
        // What'll be left of it, and what's still to go.
        drawMetal(graphics, x, y, WORK, i -> cutting.cut(i), 0.98F);
        for (int i = 0; i < Cutting.LONG; i++) {
            float a = cutting.cut(i);
            float b = cutting.cut(i + 1);
            float to = Cutting.ideal(cuts, i);
            float next = Cutting.ideal(cuts, i + 1);
            if (a < to || b < next) {
                Ink.patch(graphics, x + i * WORK, y + Math.min(a, to) * WORK, x + (i + 1) * WORK, y + Math.min(b, next) * WORK, x + (i + 1) * WORK, y + next * WORK, x + i * WORK, y + to * WORK, 0x46D8442E);
            }
            if (cutting.burr(i) > 0.12F && a > 0.0F) {
                // (A ragged bright edge, till it's brushed off.)
                float high = 1.6F + 2.6F * com.reiko.cars.glass.ShapeMaker.hash(i, 3, 7);
                Ink.line(graphics, x + i * WORK + 1, y + a * WORK + 0.5F, x + i * WORK + 2.0F, y + a * WORK - high * cutting.burr(i), 1.0F, 0xFFF2E2C0);
            }
            if (i % 2 == 0) {
                Ink.line(graphics, x + i * WORK, y + to * WORK, x + (i + 1) * WORK, y + next * WORK, 1.2F, 0xC0FFE27A);
            }
        }
        for (int i = 0; i < Teeth.CUTS; i++) {
            float nx = x + Cutting.notch(i) * WORK;
            int want = Teeth.at(cuts, i);
            float off = cutting.off(i);
            int color = off > 0.35F ? RED : off > -0.35F ? GREEN : cutting.cut((int) Cutting.notch(i)) > 0.0F ? AMBER : 0xFFB8C0CA;
            for (int dash = 0; dash < 5; dash++) {
                graphics.fill(Math.round(nx), y + Cutting.HIGH * WORK - 34 + dash * 6, Math.round(nx) + 1, y + Cutting.HIGH * WORK - 31 + dash * 6, 0x50101418);
            }
            String much = Integer.toString(want);
            int tx = Math.round(nx) - font.width(much) / 2;
            graphics.fill(tx - 4, y + Cutting.HIGH * WORK - 2, tx + font.width(much) + 4, y + Cutting.HIGH * WORK + 10, 0xFF14171B);
            graphics.drawString(font, much, tx, y + Cutting.HIGH * WORK, color, false);
        }
        if (brushing) {
            drawBrush(graphics, partialTick, y);
        } else {
            drawWheel(graphics, partialTick, x, y);
        }
        for (float[] spark : sparks) {
            float sx = leftPos + spark[0] + spark[2] * partialTick;
            float sy = topPos + spark[1] + spark[3] * partialTick;
            if (spark[5] > 0.0F) {
                Ink.line(graphics, sx, sy, sx - spark[2] * 0.6F, sy - spark[3] * 0.6F, 1.2F, spark[4] > 4 ? 0xFFFFF0B0 : 0xFFFF9A3C);
            } else {
                graphics.fill(Math.round(sx), Math.round(sy), Math.round(sx) + 1, Math.round(sy) + 1, 0xFFE8E2D0);
            }
        }
        String now;
        if (brushing) {
            now = cutting.clean() > 0.85F ? "clean" : "brush";
        } else {
            int near = Math.clamp(Math.round((cutting.at() - Cutting.FIRST) / Cutting.APART), 0, Teeth.CUTS - 1);
            boolean over = Math.abs(cutting.at() - Cutting.notch(near)) < 2.2F;
            boolean all = true;
            for (int i = 0; i < Teeth.CUTS; i++) {
                all &= cutting.off(i) > -0.35F;
            }
            now = all ? "all" : !cutting.isUsed() ? "start" : !cutting.isBiting() ? "next" : !over ? "between" : cutting.off(near) > 0.35F ? "deep" : cutting.off(near) > -0.35F ? "there" : "on";
        }
        caption(graphics, say("cut." + now), x0, x1, y1, switch (now) {
            case "deep", "between" -> RED;
            case "there", "clean", "all" -> GREEN;
            default -> PALE;
        });
    }

    /** The cutting wheel, seen on its edge: as steep to either side as what it leaves. */
    private void drawWheel(GuiGraphics graphics, float partialTick, int x, int y) {
        float cx = x + cutting.at() * WORK;
        float cy = y + cutting.down() * WORK;
        float shake = cutting.isBiting() ? 0.5F * Mth.sin((ticks + partialTick) * 5.0F) : 0.0F;
        cx += shake;
        float half = Cutting.FLAT * WORK;
        float wide = 5.4F * WORK;
        float slope = (wide - half) * Cutting.STEEP;
        float top = topPos + 18.0F;
        int steel = 0xFFA9B0BA;
        Ink.patch(graphics, cx - half, cy, cx + half, cy, cx + wide, cy - slope, cx - wide, cy - slope, Ink.shade(steel, 0.8F));
        Ink.patch(graphics, cx - half * 0.4F, cy, cx + half * 0.4F, cy, cx + wide * 0.3F, cy - slope, cx - wide * 0.3F, cy - slope, Ink.shade(steel, 1.12F));
        graphics.fillGradient(Math.round(cx - wide), Math.round(Math.min(top, cy - slope)), Math.round(cx + wide), Math.round(cy - slope), 0xFF6B727C, 0xFF949BA6);
        // Its teeth go by.
        float turn = (ticks + partialTick) * 7.0F % 8.0F;
        for (float ty = cy - 2.0F + turn - 8.0F; ty > top; ty -= 8.0F) {
            float at = Math.min(wide, half + Math.max(0.0F, cy - ty) / Cutting.STEEP);
            Ink.line(graphics, cx - at, ty, cx + at, ty - 2.5F, 1.1F, 0x78202428);
        }
        // The arbor it's on.
        graphics.fill(Math.round(cx - wide - 22), Math.round(cy - 58), Math.round(cx + wide + 22), Math.round(cy - 46), 0xFF2B2F36);
        graphics.fill(Math.round(cx - wide - 22), Math.round(cy - 57), Math.round(cx + wide + 22), Math.round(cy - 55), 0xFF6A717B);
        graphics.fill(Math.round(cx - wide - 7), Math.round(cy - 64), Math.round(cx - wide), Math.round(cy - 40), 0xFF4A515B);
        graphics.fill(Math.round(cx + wide), Math.round(cy - 64), Math.round(cx + wide + 7), Math.round(cy - 40), 0xFF4A515B);
        // Where the hand's got to, which it follows.
        float hand = Mth.clamp((float) pointerX, x, x + Cutting.LONG * WORK);
        if (Math.abs(hand - cx) > 3.0F) {
            Ink.line(graphics, hand, y - 12.0F, hand, y - 4.0F, 1.0F, 0x90FFFFFF);
            Ink.patch(graphics, hand - 3.0F, y - 6.0F, hand + 3.0F, y - 6.0F, hand, y - 1.0F, hand, y - 1.0F, 0x90FFFFFF);
        }
    }

    private void drawBrush(GuiGraphics graphics, float partialTick, int y) {
        float x = Mth.clamp((float) pointerX, leftPos + WORK_X, leftPos + WORK_X + Cutting.LONG * WORK);
        float low = y + (holding ? 10.0F : -6.0F);
        for (int i = -7; i <= 7; i++) {
            float sway = holding ? 2.0F * Mth.sin((ticks + partialTick) * 1.6F + i) : 0.0F;
            Ink.line(graphics, x + i * 2.0F, low - 20.0F, x + i * 2.3F + sway, low, 1.2F, i % 2 == 0 ? 0xFFD8B45A : 0xFFB08C3C);
        }
        graphics.fill(Math.round(x - 17), Math.round(low - 30), Math.round(x + 18), Math.round(low - 19), 0xFF7A4A28);
        graphics.fill(Math.round(x - 17), Math.round(low - 30), Math.round(x + 18), Math.round(low - 28), 0xFFA36A3E);
        Ink.line(graphics, x + 14.0F, low - 26.0F, x + 52.0F, low - 42.0F, 7.0F, 0xFF7A4A28);
    }

    // ---- and what's said about it ----

    /** A line or two of help along the bottom of the view. */
    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 8);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 20.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 2 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        boolean wasted = score >= KeyMenu.WASTED;
        Component head = wasted ? say("wasted") : Component.translatable("gui.reikocars.machine.score", score);
        int half = 112;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + (wasted ? "wont_turn" : verdict)), half * 2 - 16));
        int split = lines.size();
        if (!wasted) {
            lines.addAll(font.split(say(valet ? "then.valet" : "then"), half * 2 - 16));
        }
        int height = 34 + lines.size() * 10;
        int cx = leftPos + WIDTH - 20 - half;
        int y = topPos + (18 + BUTTONS_Y - 5) / 2 - height / 2;
        int color = wasted ? 0xFFFF9C8E : score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, KeyView.OVER);
        graphics.fill(cx - half - 1, y - 1, cx + half + 1, y + height + 1, color);
        graphics.fill(cx - half, y, cx + half, y + height, 0xF4181B20);
        graphics.pose().pushPose();
        graphics.pose().translate(cx, y + 7, 0.0F);
        graphics.pose().scale(1.5F, 1.5F, 1.0F);
        graphics.drawString(font, head, -font.width(head) / 2, 0, color, false);
        graphics.pose().popPose();
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), cx - font.width(lines.get(i)) / 2, y + 24 + i * 10 + (i >= split ? 3 : 0), i < split ? PALE : MUTED_ON_DARK, false);
        }
        graphics.pose().popPose();
    }
}
