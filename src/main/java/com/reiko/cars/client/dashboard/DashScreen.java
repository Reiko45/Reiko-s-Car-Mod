package com.reiko.cars.client.dashboard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.client.glass.BenchSound;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashForm;
import com.reiko.cars.dashboard.DashIcons;
import com.reiko.cars.dashboard.DashMenu;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.DashPreset;
import com.reiko.cars.dashboard.DashWork;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.dashboard.Loom;
import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.dashboard.Warning;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.DashMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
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
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * The Dashboard Bench's screen. The board on it is as wide as a car, and what's drawn on there is the dashboard itself, as it'll be: its edges are pulled about on the
 * first tab, things put on it and moved round on the second, what it's covered in picked on the third, and on the last it's tried out. Then it's cut and wired by hand
 * (see {@link DashWork} and {@link Loom}), and at the end there's how it came out.
 */
public final class DashScreen extends ShopScreenBase<DashMenu> {
    private static final int WIDTH = 408;
    private static final int HEIGHT = 236;
    /** How many of a screen's pixels a point of the board is. */
    private static final int POINT = 2;
    private static final int BOARD_X = 12;
    private static final int BOARD_Y = 21;
    private static final int BOARD_WIDTH = DashDesign.WIDE * POINT;
    private static final int BOARD_HEIGHT = DashDesign.TALL * POINT;
    /** What there is to pick from, under the board: three lines in three columns, or cells all the way across. */
    private static final int PANEL_Y = BOARD_Y + BOARD_HEIGHT + 5;
    private static final int ROW = 12;
    private static final int LINES = 3;
    private static final int COLUMN = 129;
    private static final int COLUMN_WIDTH = 126;
    private static final int LABEL = 44;
    private static final int COST_Y = HEIGHT - 45;
    private static final int BUTTONS_Y = HEIGHT - 25;
    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int UNDO = 80;
    /** How far in front of the screen a dashboard's drawn, and what's written over it. */
    private static final float FAR = 160.0F;
    private static final float OVER = 360.0F;

    public static final int SHAPE = 0;
    public static final int PARTS = 1;
    public static final int LOOK = 2;
    public static final int TRY = 3;
    private static final String[] TABS = {"shape", "parts", "look", "try"};

    /** What's going on. */
    private enum Phase {
        DRAWING, CUTTING, WIRING,
        /** It's done, but the server hasn't said how it came out yet. */
        WAITING, DONE
    }

    /** Something to pick, in place {@code slot} under the board: what it is now, going on to the next or back, a color to show with it (or -1), and all there are. */
    private record Row(int slot, Component label, Component hint, Component value, IntConsumer step, int chip, @Nullable Runnable all) {
    }

    /** Something to press under the board: with a picture on it, or a color, if it isn't words. {@code kind} is one that can be dragged off onto it. */
    private record Cell(int x, int y, int w, int h, Component text, @Nullable String icon, int color, Component hint, boolean on, boolean active, @Nullable Thing.Kind kind, Runnable does) {
    }

    /** One of a list to pick from: see {@link #pick}. */
    private record Choice(Component text, @Nullable String icon, int color, boolean on, Runnable does) {
    }

    /** Colors that go together: for whoever would sooner not choose. */
    private static final Object[][] SCHEMES = {
            {Finish.LEATHER, DashColor.BLACK, Finish.CARBON, DashColor.CHARCOAL, DashColor.RED}, {Finish.LEATHER, DashColor.SADDLE, Finish.WOOD, DashColor.WALNUT, DashColor.CREAM},
            {Finish.SUEDE, DashColor.CHARCOAL, Finish.GLOSS, DashColor.BLACK, DashColor.CYAN}, {Finish.VINYL, DashColor.CREAM, Finish.PAINTED, DashColor.RED, DashColor.WHITE},
            {Finish.LEATHER, DashColor.NAVY, Finish.BRUSHED, DashColor.SILVER, DashColor.ICE}, {Finish.SUEDE, DashColor.OXBLOOD, Finish.WOOD, DashColor.CHERRY, DashColor.GOLD},
            {Finish.VINYL, DashColor.OLIVE, Finish.VINYL, DashColor.TAN, DashColor.BLACK}, {Finish.LEATHER, DashColor.WHITE, Finish.GLOSS, DashColor.PURPLE, DashColor.MAGENTA},
            {Finish.VINYL, DashColor.BLACK, Finish.TURNED, DashColor.SILVER, DashColor.SILVER}, {Finish.LEATHER, DashColor.FOREST, Finish.WOOD, DashColor.TAN, DashColor.BRASS},
            {Finish.SUEDE, DashColor.GRAY, Finish.LEATHER, DashColor.ICE, DashColor.BLUE}, {Finish.LEATHER, DashColor.PINK, Finish.GLOSS, DashColor.WHITE, DashColor.PINK},
            {Finish.VINYL, DashColor.TEAL, Finish.BRUSHED, DashColor.COPPER, DashColor.ORANGE}, {Finish.CARBON, DashColor.CHARCOAL, Finish.SUEDE, DashColor.BLACK, DashColor.LIME}};

    /** What was on the board last, so it's still there when somebody comes back. */
    private static DashDesign last = DashPreset.DAILY.design;
    private static boolean signed = true;

    private DashDesign design;
    /** What's drawn: the same, but for a moment while something's being dragged about. */
    private DashDesign shown;
    private Phase phase = Phase.DRAWING;
    private int tab = PARTS;
    /** The thing that's picked, or -1. */
    private int picked = -1;
    /** What there is to choose from just now, or null; and whether that's to be thought of again. */
    @Nullable
    private List<Choice> choices;
    private final Deque<DashDesign> undo = new ArrayDeque<>();
    private final TryOut trying = new TryOut();
    private final Random random = new Random();
    private int ticks;

    // The mouse.
    private enum Drag {
        NONE, TOP, BOTTOM, MOVE, SIZE, KIND, TURN
    }

    private Drag drag = Drag.NONE;
    private float dragX;
    private float dragY;
    /** What it was when the button went down, for having it back. */
    @Nullable
    private DashDesign before;
    @Nullable
    private Thing.Kind carried;
    private double pointerX;
    private double pointerY;
    private float yaw = -16.0F;
    private float pitch = 10.0F;

    // The making.
    private Tracing tracing;
    private Loom loom;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private final ByteArrayOutputStream plugs = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private boolean holding;
    /** The wire that's in the hand, or -1; and where there was a spark, and when. */
    private int wire = -1;
    private int sparked = -1;
    private int sparkedAt = -100;
    private int over = -1;
    private int finished;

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
    private EditBox name;
    private EditBox words;

    public DashScreen(DashMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        titleLabelX = BOARD_X;
        CustomPart held = CustomPartItem.of(inventory.getSelected());
        design = held != null && held.design() instanceof DashDesign made ? made : last;
        shown = design;
        seen = menu.times();
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.dash." + key, with);
    }

    // ---- buttons ----

    @Override
    protected void init() {
        super.init();
        tabs.clear();
        int x = leftPos + 112;
        for (int i = 0; i < TABS.length; i++) {
            int which = i;
            Button button = addRenderableWidget(Button.builder(say("tab." + TABS[i]), pressed -> show(which)).bounds(x + i * 47, topPos + 4, 46, 14).build());
            button.setTooltip(Tooltip.create(say("tab." + TABS[i] + ".hint")));
            tabs.add(button);
        }
        undoing = addRenderableWidget(Button.builder(say("undo"), button -> undo()).bounds(leftPos + WIDTH - BOARD_X - 38, topPos + 4, 38, 14).build());
        int y = topPos + BUTTONS_Y;
        one = addRenderableWidget(Button.builder(say("one"), button -> start()).bounds(leftPos + BOARD_X, y, 104, 18).build());
        sign = addRenderableWidget(Button.builder(Component.empty(), button -> {
            signed = !signed;
            refresh();
        }).bounds(leftPos + BOARD_X + 107, y, 90, 18).build());
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        copy = addRenderableWidget(Button.builder(say("copy"), button -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            tell(say("copied"), true);
        }).bounds(leftPos + WIDTH - BOARD_X - 171, y, 84, 18).build());
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = addRenderableWidget(Button.builder(say("paste"), button -> paste(minecraft.keyboardHandler.getClipboard())).bounds(leftPos + WIDTH - BOARD_X - 84, y, 84, 18).build());
        paste.setTooltip(Tooltip.create(say("paste.hint")));
        again = addRenderableWidget(Button.builder(say("again"), button -> start()).bounds(leftPos + BOARD_X, y, 124, 18).build());
        back = addRenderableWidget(Button.builder(say("back"), button -> phase(Phase.DRAWING)).bounds(leftPos + WIDTH - BOARD_X - 124, y, 124, 18).build());
        leave = addRenderableWidget(Button.builder(say("leave"), button -> {
            PacketDistributor.sendToServer(DashMakingPayload.of(DashMakingPayload.STOP));
            phase(Phase.DRAWING);
        }).bounds(leftPos + WIDTH - BOARD_X - 94, y, 94, 18).build());
        name = addRenderableWidget(new EditBox(font, leftPos + BOARD_X + 2 * COLUMN + LABEL, topPos + PANEL_Y, COLUMN_WIDTH - LABEL, ROW, say("name")));
        name.setMaxLength(DashDesign.LONGEST_NAME);
        name.setResponder(text -> {
            if (name.isFocused() && !DashDesign.tidy(text).equals(design.name)) {
                change(design.draft().named(text).done());
            }
        });
        words = addRenderableWidget(new EditBox(font, leftPos + BOARD_X + LABEL, topPos + PANEL_Y, COLUMN_WIDTH - LABEL, ROW, say("words")));
        words.setMaxLength(Thing.LONGEST_TEXT);
        words.setFilter(text -> text.length() == Thing.tidy(text).length() || text.isBlank());
        words.setResponder(text -> {
            Thing thing = thing();
            if (words.isFocused() && thing != null && thing.kind() == Thing.Kind.WORDS && !thing.text().equals(Thing.tidy(text))) {
                swap(thing.saying(text));
            }
        });
        refresh();
    }

    /** Opens tab {@code tab}. */
    public void show(int tab) {
        this.tab = tab;
        choices = null;
        picked = -1;
        trying.forget();
        trying.gas(false);
        refresh();
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = false;
        wire = -1;
        refresh();
    }

    private void refresh() {
        if (words == null) {
            return;
        }
        boolean drawing = phase == Phase.DRAWING;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).visible = drawing;
            tabs.get(i).active = i != tab;
        }
        undoing.visible = drawing;
        undoing.active = !undo.isEmpty();
        one.visible = sign.visible = copy.visible = paste.visible = drawing;
        one.active = menu.canMake(design);
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.CUTTING && !tracing.isUsed();
        name.setHint(fit(design.displayName(), COLUMN_WIDTH - LABEL - 10).copy().withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        box(name, drawing && tab == LOOK && choices == null, design.name);
        Thing thing = thing();
        box(words, drawing && tab == PARTS && choices == null && thing != null && thing.kind() == Thing.Kind.WORDS, thing == null ? "" : thing.text());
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
        return name != null && name.visible && name.isFocused() ? name : words != null && words.visible && words.isFocused() ? words : null;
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

    // ---- the design ----

    /** Takes up {@code to} in place of what there is, which can be had back. */
    private void change(DashDesign to) {
        if (!to.code().equals(design.code())) {
            remember(design);
            set(to);
        }
        refresh();
    }

    private void set(DashDesign to) {
        design = to;
        shown = to;
        last = to;
        if (picked >= design.things.size()) {
            picked = -1;
        }
    }

    private void remember(DashDesign what) {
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

    private void edit(Consumer<DashDesign.Draft> how) {
        DashDesign.Draft draft = design.draft();
        how.accept(draft);
        change(draft.done());
    }

    private void paste(@Nullable String text) {
        DashDesign pasted = DashDesign.shared(text == null ? "" : text);
        if (pasted == null) {
            tell(say("no_code"), false);
        } else {
            take(pasted);
            tell(say("pasted"), true);
        }
    }

    /** Puts {@code design} on the board. */
    public void take(DashDesign design) {
        picked = -1;
        choices = null;
        trying.forget();
        change(design);
    }

    public DashDesign design() {
        return design;
    }

    /** The thing that's picked, or null. */
    @Nullable
    private Thing thing() {
        return tab == PARTS && picked >= 0 && picked < design.things.size() ? design.things.get(picked) : null;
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
    private void swap(Thing with) {
        edit(draft -> draft.things.set(picked, with));
    }

    /** Where in the list something new goes: panels go under all that isn't one. */
    private static int place(List<Thing> things, Thing thing) {
        if (!thing.kind().isUnder()) {
            return things.size();
        }
        int at = 0;
        while (at < things.size() && things.get(at).kind().isUnder()) {
            at++;
        }
        return at;
    }

    /** Puts {@code thing} on, and picks it. */
    private void add(Thing thing) {
        if (design.count(thing.kind()) >= thing.kind().most || design.things.size() >= DashDesign.MOST) {
            tell(say("enough", thing.kind().most, thing.kind().displayName()), false);
            return;
        }
        int at = place(design.things, thing);
        edit(draft -> draft.things.add(at, thing));
        pick(at);
        sound(ModSounds.LAMP_CLICK.get(), 1.1F, 0.5F);
    }

    private static boolean isFree(DashDesign design, Thing thing) {
        return design.fits(thing) && design.things.stream().noneMatch(other -> other.hits(thing) || other.kind() == thing.kind() && other.x() == thing.x() && other.y() == thing.y());
    }

    /** {@code thing}, in the nearest place to where it is that there's room for it; or if there isn't one, where it is. */
    private static Thing free(DashDesign design, Thing thing) {
        Thing best = thing;
        double least = Double.MAX_VALUE;
        for (int y = 0; y <= DashDesign.TALL - thing.h(); y += 2) {
            for (int x = 0; x <= DashDesign.WIDE - thing.w(); x += 2) {
                double away = Math.hypot(x - thing.x(), (y - thing.y()) * 1.6);
                if (away < least && isFree(design, thing.at(x, y))) {
                    least = away;
                    best = thing.at(x, y);
                }
            }
        }
        return best;
    }

    /** What it'd be most use for another one like {@code thing} to be about: the next switch in the fuse box, or the next lamp. */
    private static Thing following(Thing thing) {
        return switch (thing.kind()) {
            case SWITCH -> thing.job().wire() >= 0 && thing.job().wire() < com.reiko.cars.wiring.Source.SWITCHES - 1 ? thing.of(thing.what() + 1) : thing;
            case LAMP -> thing.of(thing.what() + 1);
            default -> thing;
        };
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        tracing = DashWork.cutting(design);
        loom = new Loom(design);
        trace.reset();
        plugs.reset();
        told = false;
        over = -1;
        seen = menu.times();
        PacketDistributor.sendToServer(DashMakingPayload.start(design, signed));
        phase(Phase.CUTTING);
        minecraft.getSoundManager().play(new BenchSound(ModSounds.DASH_SAW.get(), Vec3.atCenterOf(menu.pos()), () -> !isCutting() ? -1.0 : holding ? 0.7 : 0.0, () -> 0.96 + 0.06 * Math.sin(ticks * 0.4)));
    }

    private boolean isCutting() {
        return phase == Phase.CUTTING && minecraft != null && minecraft.screen == this;
    }

    /** Where to cut: the middle, and how big the longer side is. */
    private float[] bench() {
        return new float[] {leftPos + WIDTH / 2.0F, topPos + 16 + (BUTTONS_Y - 34) / 2.0F, 352.0F};
    }

    /** Puts the hand somewhere, for pictures of it being done: as if the mouse were there, held down. */
    public void hand(float x, float y, boolean holding) {
        float[] bench = bench();
        point(bench[0] + x * bench[2], bench[1] + y * bench[2]);
        this.holding = holding;
    }

    /** Puts the mouse somewhere, for the same. */
    public void point(double x, double y) {
        pointerX = x;
        pointerY = y;
    }

    public Tracing tracing() {
        return tracing;
    }

    public Loom loom() {
        return loom;
    }

    /** Tries out thing {@code index}, for pictures. */
    public void flip(int index) {
        trying.flip(design, index);
    }

    public void gas(boolean down) {
        trying.gas(down);
    }

    private void cut() {
        float[] bench = bench();
        int input = holding ? Tracing.pack((float) (pointerX - bench[0]) / bench[2], (float) (pointerY - bench[1]) / bench[2]) : Tracing.NOTHING;
        tracing.step(input);
        trace.write(input >> 8);
        trace.write(input);
        if (tracing.isUsed() && !told) {
            told = true;
            PacketDistributor.sendToServer(DashMakingPayload.of(DashMakingPayload.USED));
            refresh();
        }
        if (tracing.isOver()) {
            sound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.7F, 0.6F);
            if (loom.count() == 0) {
                finish();
            } else {
                phase(Phase.WIRING);
            }
        }
    }

    /** Tries {@code wire} in {@code socket}. */
    public void plug(int wire, int socket) {
        if (plugs.size() >= Loom.TRIES || loom.isIn(wire) || loom.isIn(loom.socket(socket))) {
            return;
        }
        byte tried = Loom.pack(wire, socket);
        plugs.write(tried);
        if (loom.plug(tried)) {
            sound(ModSounds.DASH_PLUG.get(), 0.95F + 0.05F * wire, 0.8F);
            if (loom.isOver()) {
                over = ticks;
            }
        } else {
            sparked = socket;
            sparkedAt = ticks;
            sound(ModSounds.DASH_SPARK.get(), 1.0F, 0.8F);
        }
    }

    private void finish() {
        verdict = loom.sparks() > 1 ? "sparks" : tracing.verdict();
        PacketDistributor.sendToServer(new DashMakingPayload(DashMakingPayload.DONE, "", signed, trace.toByteArray(), plugs.toByteArray()));
        waiting = net.minecraft.Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ticks++;
        shown = design;
        trying.tick();
        switch (phase) {
            case DRAWING -> refresh();
            case CUTTING -> cut();
            case WIRING -> {
                if (over >= 0 && ticks - over > 12) {
                    finish();
                }
            }
            case WAITING -> {
                if (menu.times() != seen) {
                    seen = menu.times();
                    finished = ticks;
                    phase(Phase.DONE);
                    sound(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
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
        if (phase == Phase.WIRING || phase == Phase.CUTTING && tracing.isUsed()) {
            finish();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
        phase = phase == Phase.CUTTING ? Phase.DRAWING : phase; // (so its noise stops)
    }

    // ---- what there is to pick under the board ----

    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    private Row row(int slot, String key, Component value, IntConsumer step, @Nullable Runnable all) {
        return new Row(slot, say("row." + key), say("row." + key + ".hint"), value, step, -1, all);
    }

    private Row color(int slot, Component label, DashColor now, Consumer<DashColor> with) {
        return new Row(slot, label, say("row.color.hint"), now.displayName(), by -> with.accept(next(DashColor.values(), now, by)), now.rgb, () -> choose(DashColor.values(), DashColor::displayName, null, now, with));
    }

    private Row finish(int slot, String key, Finish now, Consumer<Finish> with) {
        return row(slot, key, now.displayName(), by -> with.accept(next(Finish.values(), now, by)), () -> choose(Finish.values(), Finish::displayName, null, now, with));
    }

    /** Shows all of {@code all} to pick from. */
    private <T> void choose(T[] all, java.util.function.Function<T, Component> says, @Nullable java.util.function.Function<T, String> icon, @Nullable T now, Consumer<T> with) {
        choices = new ArrayList<>();
        for (T each : all) {
            choices.add(new Choice(says.apply(each), icon == null ? null : icon.apply(each), each instanceof DashColor color ? color.rgb : -1, each == now, () -> {
                choices = null;
                with.accept(each);
            }));
        }
        refresh();
    }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        if (phase != Phase.DRAWING || choices != null) {
            return out;
        }
        if (tab == SHAPE) {
            DashPreset preset = DashPreset.of(design);
            out.add(row(0, "preset", preset == null ? say("own") : preset.displayName(), by -> take(next(DashPreset.values(), preset == null ? DashPreset.values()[by > 0 ? DashPreset.values().length - 1 : 0] : preset, by).design),
                    () -> choose(DashPreset.values(), DashPreset::displayName, null, preset, each -> take(each.design))));
            DashForm form = DashForm.of(design);
            out.add(row(1, "form", form == null ? say("own") : form.displayName(), by -> edit(d -> d.form(next(DashForm.values(), form == null ? DashForm.values()[by > 0 ? DashForm.values().length - 1 : 0] : form, by))),
                    () -> choose(DashForm.values(), DashForm::displayName, null, form, each -> edit(d -> d.form(each)))));
            out.add(row(2, "edge", design.edge.displayName(), by -> edit(d -> d.edge = next(DashDesign.Edge.values(), d.edge, by)), null));
            out.add(row(3, "lean", design.lean.displayName(), by -> edit(d -> d.lean = next(DashDesign.Lean.values(), d.lean, by)), null));
            out.add(row(4, "wrap", design.wrap.displayName(), by -> edit(d -> d.wrap = next(DashDesign.Wrap.values(), d.wrap, by)), null));
            out.add(row(5, "brow", design.brow.displayName(), by -> edit(d -> d.brow = next(DashDesign.Brow.values(), d.brow, by)), null));
        } else if (tab == LOOK) {
            out.add(finish(0, "top", design.topFinish, to -> edit(d -> d.topFinish = to)));
            out.add(color(1, say("row.top_color"), design.topColor, to -> edit(d -> d.topColor = to)));
            out.add(color(2, say("row.thread"), design.thread, to -> edit(d -> d.thread = to)));
            out.add(finish(3, "face", design.faceFinish, to -> edit(d -> d.faceFinish = to)));
            out.add(color(4, say("row.face_color"), design.faceColor, to -> edit(d -> d.faceColor = to)));
        } else if (tab == PARTS && thing() != null) {
            Thing thing = thing();
            Thing.Kind kind = thing.kind();
            int slot = kind == Thing.Kind.WORDS ? 1 : 0;
            switch (kind.of) {
                case READING -> {
                    Reading[] all = java.util.Arrays.stream(Reading.values()).filter(reading -> reading.goesOn(kind)).toArray(Reading[]::new);
                    int now = java.util.Arrays.asList(all).indexOf(thing.reading());
                    out.add(row(slot++, "shows", thing.reading().displayName(), by -> swap(thing.of(all[Math.floorMod(now + by, all.length)].ordinal())),
                            () -> choose(all, Reading::displayName, null, thing.reading(), to -> swap(thing.of(to.ordinal())))));
                }
                case WARNING -> out.add(row(slot++, "warns", thing.warning().displayName(), by -> swap(thing.of(thing.what() + by)),
                        () -> choose(Warning.values(), Warning::displayName, Warning::icon, thing.warning(), to -> swap(thing.of(to.ordinal())))));
                case JOB -> out.add(row(slot++, "does", thing.job().displayName(), by -> swap(thing.of(thing.what() + by)),
                        () -> choose(Job.values(), Job::displayName, Job::icon, thing.job(), to -> swap(thing.of(to.ordinal())))));
                case FINISH -> out.add(finish(slot++, "made_of", thing.finish(), to -> swap(thing.of(to.ordinal()))));
                default -> {
                }
            }
            out.add(row(slot++, "look", Component.translatable("dashboard.reikocars.style." + kind.key() + "." + thing.style()), by -> swap(thing.styled(thing.style() + by)), null));
            for (char which : kind.colors.toCharArray()) {
                out.add(color(slot++, Component.translatable("dashboard.reikocars.color_of." + kind.key() + "." + which), thing.color(which), to -> swap(thing.colored(which, to))));
            }
            // (One size does for what only comes in one shape.)
            out.add(row(slot++, "size", say("size", thing.w(), thing.h()), by -> swap(grown(thing, by)), null));
        }
        return out;
    }

    /** Bigger or smaller by {@code by}, about its middle. */
    private static Thing grown(Thing thing, int by) {
        boolean flat = thing.w() >= thing.h();
        Thing next = thing.sized(flat ? thing.w() + by : Math.round((thing.h() + by) * (float) thing.w() / thing.h()), flat && !thing.isSquare() && thing.kind() != Thing.Kind.WORDS
                ? Math.round((thing.w() + by) * (float) thing.h() / thing.w()) : thing.h() + by);
        return next.at(Math.round(thing.midX() - next.w() / 2.0F), Math.round(thing.midY() - next.h() / 2.0F));
    }

    /** Cells of {@code count} things, all the way across: small ones for pictures and colors, or wide enough for a word. */
    private static int[] cell(int i, int count, boolean small) {
        int across = small ? 16 : count <= LINES * 4 ? 4 : 5;
        int wide = BOARD_WIDTH / across;
        int high = small ? 18 : ROW;
        return new int[] {BOARD_X + i % across * wide, PANEL_Y + i / across * high, wide - 1, high - 1};
    }

    private Cell action(int slot, int half, String key, boolean active, Runnable does) {
        int x = BOARD_X + slot / LINES * COLUMN + half * (COLUMN_WIDTH / 2 + 1);
        return new Cell(x, PANEL_Y + slot % LINES * ROW, COLUMN_WIDTH / 2 - 1, ROW - 1, say("do." + key), null, -1, say("do." + key + ".hint"), false, active, null, does);
    }

    private List<Cell> cells() {
        List<Cell> out = new ArrayList<>();
        if (phase != Phase.DRAWING) {
            return out;
        }
        if (choices != null) {
            boolean small = choices.get(0).icon != null || choices.get(0).color >= 0;
            for (int i = 0; i < choices.size(); i++) {
                Choice choice = choices.get(i);
                int[] at = cell(i, choices.size(), small);
                out.add(new Cell(at[0], at[1], at[2], at[3], choice.text, choice.icon, choice.color, choice.text, choice.on, true, null, choice.does));
            }
            return out;
        }
        if (tab == PARTS && thing() == null) {
            Thing.Kind[] kinds = Thing.Kind.values();
            for (int i = 0; i < kinds.length; i++) {
                Thing.Kind kind = kinds[i];
                int[] at = cell(i, kinds.length, false);
                boolean room = design.count(kind) < kind.most && design.things.size() < DashDesign.MOST;
                out.add(new Cell(at[0], at[1], at[2], at[3], kind.displayName(), null, -1, Component.translatable("dashboard.reikocars.kind." + kind.key() + ".hint"), false, room, kind,
                        () -> add(free(design, Thing.fresh(kind, DashDesign.WIDE / 2, DashDesign.TALL / 2)))));
            }
        } else if (tab == PARTS) {
            Thing thing = thing();
            boolean room = design.count(thing.kind()) < thing.kind().most && design.things.size() < DashDesign.MOST;
            out.add(action(7, 0, "double", room, () -> add(free(design, following(thing).at(Math.min(DashDesign.WIDE - thing.w(), thing.x() + thing.w() + 1), thing.y())))));
            out.add(action(7, 1, "mirror", room, () -> add(thing.mirrored())));
            out.add(action(8, 0, "delete", true, this::delete));
            out.add(action(8, 1, "front", design.things.size() > 1, this::front));
        } else if (tab == SHAPE) {
            out.add(action(6, 0, "over", true, () -> edit(d -> {
                for (int i = 0; i < DashDesign.HANDLES; i++) {
                    d.top[i] = design.top(DashDesign.HANDLES - 1 - i);
                    d.bottom[i] = design.bottom(DashDesign.HANDLES - 1 - i);
                }
                d.things.replaceAll(Thing::mirrored);
            })));
            out.add(action(6, 1, "even", true, () -> edit(d -> {
                for (int i = 0; i < DashDesign.HANDLES / 2; i++) {
                    d.top[DashDesign.HANDLES - 1 - i] = d.top[i];
                    d.bottom[DashDesign.HANDLES - 1 - i] = d.bottom[i];
                }
            })));
            out.add(action(7, 0, "clear", !design.things.isEmpty(), () -> edit(d -> d.things.clear())));
        } else if (tab == LOOK) {
            out.add(action(7, 0, "surprise", true, () -> {
                Object[] scheme = SCHEMES[random.nextInt(SCHEMES.length)];
                edit(d -> d.clad((Finish) scheme[0], (DashColor) scheme[1], (Finish) scheme[2], (DashColor) scheme[3], (DashColor) scheme[4]));
            }));
        } else {
            int wide = COLUMN_WIDTH;
            out.add(new Cell(BOARD_X, PANEL_Y, wide, ROW * 2 - 1, say("try.gas"), null, -1, say("try.gas.hint"), trying.isGas(), true, null, () -> trying.gas(true)));
            out.add(new Cell(BOARD_X, PANEL_Y + ROW * 2, wide, ROW - 1, say(trying.isOn() ? "try.off" : "try.on"), null, -1, say("try.key.hint"), false, true, null, trying::turnKey));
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

    /** In front of all the others of its sort; or if it is, behind them. */
    private void front() {
        Thing thing = thing();
        int panels = place(design.things, Thing.fresh(Thing.Kind.PANEL, 0, 0));
        int first = thing.kind().isUnder() ? 0 : panels;
        int end = (thing.kind().isUnder() ? panels : design.things.size()) - 1;
        int to = picked == end ? first : end;
        int from = picked;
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
        return phase == Phase.DRAWING && x >= 0 && x < DashDesign.WIDE && y >= 0 && y < DashDesign.TALL;
    }

    @Nullable
    private Row rowAt(double mouseX, double mouseY) {
        for (Row row : rows()) {
            int x = leftPos + BOARD_X + row.slot / LINES * COLUMN;
            int y = topPos + PANEL_Y + row.slot % LINES * ROW;
            if (mouseX >= x && mouseX < x + COLUMN_WIDTH && mouseY >= y && mouseY < y + ROW) {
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

    /** The thing on top at that place on the board, or -1: something thin's picked up from a bit beside it, too. */
    private int thingAt(float x, float y) {
        for (float spare = 0.0F; spare < 2.0F; spare += 1.0F) {
            for (int i = design.things.size() - 1; i >= 0; i--) {
                Thing thing = design.things.get(i);
                if (thing.holds(x, y) || !thing.isRound() && x >= thing.x() - spare && x <= thing.x() + thing.w() + spare && y >= thing.y() - spare && y <= thing.y() + thing.h() + spare) {
                    return i;
                }
            }
        }
        return -1;
    }

    private boolean onCorner(@Nullable Thing thing, float x, float y) {
        return thing != null && Math.abs(x - thing.x() - thing.w()) < 2.3F && Math.abs(y - thing.y() - thing.h()) < 2.3F;
    }

    // ---- the mouse and the keys ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        point(mouseX, mouseY);
        if (phase == Phase.CUTTING && button == 0 && mouseY < topPos + BUTTONS_Y - 2) {
            holding = true;
            return true;
        }
        if (phase == Phase.WIRING && button == 0) {
            wire = wireAt(mouseX, mouseY);
            return true;
        }
        Row row = button > 1 ? null : rowAt(mouseX, mouseY);
        if (row != null) {
            setFocused(null);
            double x = mouseX - leftPos - BOARD_X - row.slot / LINES * COLUMN;
            boolean arrow = x >= LABEL && x < LABEL + 10 || x >= COLUMN_WIDTH - 10;
            click();
            if (row.all != null && !arrow && button == 0) {
                row.all.run();
            } else {
                row.step.accept(button == 1 || x < LABEL + 10 && x >= LABEL ? -1 : 1);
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

    private void press(float x, float y, int button) {
        before = design;
        if (tab == SHAPE) {
            drag = Math.abs(y - design.topAt(x)) <= Math.abs(y - design.bottomAt(x)) ? Drag.TOP : Drag.BOTTOM;
            dragX = x;
            dragY = y;
            pull(x, y);
        } else if (tab == PARTS) {
            if (onCorner(thing(), x, y)) {
                drag = Drag.SIZE;
                return;
            }
            int on = thingAt(x, y);
            pick(on);
            if (on >= 0 && button == 1) {
                delete();
            } else if (on >= 0) {
                Thing thing = design.things.get(on);
                drag = Drag.MOVE;
                dragX = x - thing.x();
                dragY = y - thing.y();
            }
        } else if (tab == TRY) {
            int on = handOn(pointerX, pointerY);
            if (on >= 0) {
                tryOut(on);
            } else {
                drag = Drag.TURN;
            }
        }
    }

    private void tryOut(int on) {
        Thing thing = design.things.get(on);
        boolean now = trying.flip(design, on);
        sound(thing.kind() == Thing.Kind.SWITCH ? ModSounds.LAMP_CLICK.get() : SoundEvents.WOODEN_TRAPDOOR_CLOSE, now ? 1.15F : 0.95F, 0.6F);
        Component what = thing.kind() == Thing.Kind.SWITCH ? thing.job().displayName() : thing.kind().displayName();
        tell(say(thing.kind() == Thing.Kind.SWITCH ? now ? "try.is_on" : "try.is_off" : (thing.kind() == Thing.Kind.VENT) == now ? "try.is_shut" : "try.is_open", what), true);
    }

    /** Draws an edge after the mouse, which has come from ({@link #dragX}, {@link #dragY}) to ({@code x}, {@code y}): every place it goes through on the way there. */
    private void pull(float x, float y) {
        DashDesign.Draft draft = design.draft();
        int from = Math.clamp(Math.round(dragX / DashDesign.APART), 0, DashDesign.HANDLES - 1);
        int to = Math.clamp(Math.round(x / DashDesign.APART), 0, DashDesign.HANDLES - 1);
        for (int i = Math.min(from, to); i <= Math.max(from, to); i++) {
            float at = i == to ? y : Mth.lerp((float) (i - from) / (to - from), dragY, y);
            if (drag == Drag.TOP) {
                draft.top[i] = Math.clamp(Math.round(at), 0, Math.min(DashDesign.LOWEST_TOP, draft.bottom[i] - DashDesign.LEAST));
            } else {
                draft.bottom[i] = Math.clamp(Math.round(at), Math.max(DashDesign.HIGHEST_BOTTOM, draft.top[i] + DashDesign.LEAST), DashDesign.TALL);
            }
        }
        dragX = x;
        dragY = y;
        slide(draft.done());
    }

    /** Has {@code to} instead, for as long as the button's down: there's one to have back at the end of it. */
    private void slide(DashDesign to) {
        design = to;
        last = to;
    }

    /** Puts what's picked where the mouse has it, or just beside that if there it lines up with something. */
    private Thing lined(Thing thing, boolean loose) {
        if (loose) {
            return thing;
        }
        int bestX = 0;
        int bestY = 0;
        float leastX = 1.6F;
        float leastY = 1.6F;
        for (int i = 0; i < design.things.size(); i++) {
            Thing other = design.things.get(i);
            if (i == picked) {
                continue;
            }
            for (float off : new float[] {other.midX() - thing.midX(), other.x() - thing.x(), other.x() + other.w() - thing.x() - thing.w()}) {
                if (Math.abs(off) < leastX && off == Math.round(off)) {
                    leastX = Math.abs(off);
                    bestX = Math.round(off);
                }
            }
            for (float off : new float[] {other.midY() - thing.midY(), other.y() - thing.y(), other.y() + other.h() - thing.y() - thing.h()}) {
                if (Math.abs(off) < leastY && off == Math.round(off)) {
                    leastY = Math.abs(off);
                    bestY = Math.round(off);
                }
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
        switch (drag) {
            case TOP, BOTTOM -> pull(x, y);
            case MOVE -> {
                Thing thing = thing();
                if (thing != null) {
                    Thing to = lined(thing.at(Math.round(x - dragX), Math.round(y - dragY)), hasShiftDown());
                    DashDesign.Draft draft = design.draft();
                    draft.things.set(picked, to);
                    slide(draft.done());
                }
            }
            case SIZE -> {
                Thing thing = thing();
                if (thing != null) {
                    int w = Math.round(x - thing.x());
                    int h = Math.round(y - thing.y());
                    if (thing.isSquare()) {
                        w = h = Math.max(w, h);
                    } else if (thing.kind() == Thing.Kind.WORDS) {
                        h = Math.max(h, Math.round((float) w * thing.h() / thing.w()));
                    }
                    Thing to = thing.sized(w, h);
                    if (to.x() == thing.x() && to.y() == thing.y()) { // (not pushed back off the edge of the board by it)
                        DashDesign.Draft draft = design.draft();
                        draft.things.set(picked, to);
                        slide(draft.done());
                    }
                }
            }
            case TURN -> {
                yaw = Mth.clamp(yaw + (float) byX * 0.4F, -62.0F, 62.0F);
                pitch = Mth.clamp(pitch + (float) byY * 0.4F, -22.0F, 58.0F);
            }
            default -> {
                return drag == Drag.KIND || wire >= 0 || holding || super.mouseDragged(mouseX, mouseY, button, byX, byY);
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            holding = false;
            if (tab == TRY) {
                trying.gas(false);
            }
        }
        if (wire >= 0) {
            int socket = socketAt(mouseX, mouseY);
            if (socket >= 0) {
                plug(wire, socket);
            }
            wire = -1;
            return true;
        }
        if (drag != Drag.NONE) {
            Drag was = drag;
            drag = Drag.NONE;
            if (was == Drag.KIND && carried != null) {
                Thing.Kind kind = carried;
                carried = null;
                if (overBoard(mouseX, mouseY)) {
                    add(Thing.fresh(kind, Math.round(boardX(mouseX)), Math.round(boardY(mouseY))));
                } else {
                    // (Before the driver first, which is where most of it goes.)
                    add(free(design, Thing.fresh(kind, 44, 32)));
                }
            } else if (before != null && !before.code().equals(design.code())) {
                remember(before);
                shown = design;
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
        if (overBoard(mouseX, mouseY) && tab == PARTS && drag == Drag.NONE) {
            int on = thing() != null ? picked : thingAt(boardX(mouseX), boardY(mouseY));
            if (on >= 0) {
                if (on != picked) {
                    pick(on);
                }
                swap(grown(thing(), by));
                return true;
            }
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
            if (tab == TRY && key == GLFW.GLFW_KEY_SPACE) {
                trying.gas(true);
                return true;
            }
            Thing thing = thing();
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
            trying.gas(false);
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
        if (row != null && mouseX - leftPos - BOARD_X - row.slot / LINES * COLUMN < LABEL) {
            graphics.renderTooltip(font, font.split(row.hint, 190), mouseX, mouseY);
        } else if (cell != null && cell.hint != null && (cell.hint != cell.text || cell.icon != null || cell.color >= 0)) {
            graphics.renderTooltip(font, font.split(cell.hint, 190), mouseX, mouseY);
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
            drawPanelRows(graphics, mouseX, mouseY);
            drawMaterials(graphics);
            return;
        }
        int x0 = leftPos + 8;
        int y0 = topPos + 18;
        int x1 = leftPos + WIDTH - 8;
        int y1 = topPos + BUTTONS_Y - 6;
        sunken(graphics, x0, y0, x1, y1, 0xFF15181C);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F37, 0xFF14161A);
        graphics.enableScissor(x0, y0, x1, y1);
        switch (phase) {
            case CUTTING -> drawCutting(graphics, partialTick, x0, x1, y1);
            case WIRING -> drawWiring(graphics, partialTick, x0, y0, x1, y1);
            default -> {
                float turn = 26.0F * Mth.sin((ticks - finished + partialTick) * 0.035F);
                dash(graphics, design, TryOut.STILL.at(0.0F), (x0 + x1) / 2.0F, y0 + 62.0F, 1.72F, turn, 14.0F);
            }
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    /** Draws {@code design} about (cx, cy), {@code point} of the screen's pixels to a point of its board. */
    private static void dash(GuiGraphics graphics, DashDesign design, DashState state, float cx, float cy, float point, float yaw, float pitch) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        DashModel.place(pose, cx, cy, FAR, point / DashModel.point(design), DashDesign.WIDE / 2.0F, DashWork.middle(design), yaw, pitch, design);
        DashModel.onScreen(graphics, design, state, DashModel.part(design).factoryColor());
        pose.popPose();
    }

    /** How it's put on the last tab: turned as somebody's turned it. */
    private void put(PoseStack pose) {
        DashModel.place(pose, leftPos + WIDTH / 2.0F, topPos + BOARD_Y + BOARD_HEIGHT / 2.0F - 7.0F, FAR, POINT * 0.92F / DashModel.point(design), DashDesign.WIDE / 2.0F, DashWork.middle(design), yaw, pitch, design);
    }

    /** Which thing a hand at that place would be on, on the last tab; or -1. */
    private int handOn(double mouseX, double mouseY) {
        PoseStack pose = new PoseStack();
        put(pose);
        Matrix4f back = pose.last().pose().invert(new Matrix4f());
        Vector3f from = back.transformPosition(new Vector3f((float) mouseX, (float) mouseY, FAR + 400.0F));
        Vector3f to = back.transformPosition(new Vector3f((float) mouseX, (float) mouseY, FAR - 400.0F));
        int hit = DashModel.mount(design).hit(from, to.sub(from).normalize());
        return hit == DashMount.NONE ? -1 : hit;
    }

    private void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x0 = leftPos + BOARD_X;
        int y0 = topPos + BOARD_Y;
        int x1 = x0 + BOARD_WIDTH;
        int y1 = y0 + BOARD_HEIGHT;
        graphics.fillGradient(x0, y0, x1, y1, 0xFF34404E, 0xFF1D232B);
        PoseStack pose = graphics.pose();
        if (tab == TRY) {
            pose.pushPose();
            put(pose);
            DashModel.onScreen(graphics, shown, trying.at(partialTick), DashModel.part(shown).factoryColor());
            pose.popPose();
        } else {
            for (int x = 0; x <= DashDesign.WIDE; x += DashDesign.APART) {
                graphics.fill(x0 + x * POINT, y0, x0 + x * POINT + 1, y1, x == DashDesign.WIDE / 2 ? 0x38FFFFFF : 0x14FFFFFF);
            }
            for (int y = 0; y <= DashDesign.TALL; y += 8) {
                graphics.fill(x0, y0 + y * POINT, x1, y0 + y * POINT + 1, 0x14FFFFFF);
            }
            pose.pushPose();
            DashModel.place(pose, x0, y0, FAR, POINT / DashModel.point(shown), 0.0F, 0.0F, 0.0F, 0.0F, shown);
            DashModel.onScreen(graphics, shown, TryOut.STILL, DashModel.part(shown).factoryColor());
            pose.popPose();
        }
        pose.pushPose();
        pose.translate(0.0F, 0.0F, OVER);
        if (tab == SHAPE || tab == PARTS) {
            // Where the steering wheel comes, for whoever wants to see their dials past it.
            float cx = x0 + WHEEL_X * POINT;
            float cy = y0 + WHEEL_Y * POINT;
            Ink.arc(graphics, cx, cy, WHEEL_R * POINT - 1.5F, WHEEL_R * POINT + 1.5F, 0.0F, 1.0F, 0x30FFFFFF);
            Ink.arc(graphics, cx, cy, WHEEL_HUB * POINT - 1.0F, WHEEL_HUB * POINT + 1.0F, 0.0F, 1.0F, 0x30FFFFFF);
        }
        if (tab == SHAPE) {
            drawEdges(graphics, mouseX, mouseY);
        } else if (tab == PARTS) {
            drawThings(graphics, mouseX, mouseY);
        } else if (tab == TRY && drag == Drag.NONE && overBoard(mouseX, mouseY)) {
            int on = handOn(mouseX, mouseY);
            if (on >= 0) {
                Thing thing = design.things.get(on);
                hint(graphics, thing.kind() == Thing.Kind.SWITCH ? thing.job().displayName() : thing.kind().displayName(), mouseX, mouseY);
            }
        }
        Component trouble = tab == TRY ? null : design.trouble();
        if (net.minecraft.Util.getMillis() < sayingTill && saying != null) {
            caption(graphics, saying, x0, x1, y1, sayingWell ? GREEN : RED);
        } else if (trouble != null) {
            caption(graphics, trouble, x0, x1, y1, RED);
        } else if (tab == SHAPE || design.things.isEmpty() && tab == PARTS || tab == TRY && ticks % 400 < 160) {
            caption(graphics, say(tab == SHAPE ? "shape.hint" : tab == PARTS ? "parts.hint" : "try.hint"), x0, x1, y1, PALE);
        }
        pose.popPose();
    }

    /** About where a steering wheel's middle is on the board, for whoever sits behind it, and how big it is. */
    private static final float WHEEL_X = 43.0F;
    private static final float WHEEL_Y = 33.0F;
    private static final float WHEEL_R = 30.0F;
    private static final float WHEEL_HUB = 9.0F;

    /** A word or two by the mouse. */
    private void hint(GuiGraphics graphics, Component text, int mouseX, int mouseY) {
        int wide = font.width(text) + 6;
        int x = Math.clamp(mouseX + 9, leftPos + BOARD_X, leftPos + BOARD_X + BOARD_WIDTH - wide);
        int y = Math.max(topPos + BOARD_Y, mouseY - 14);
        graphics.fill(x, y, x + wide, y + 12, 0xD8101418);
        graphics.drawString(font, text, x + 3, y + 2, PALE, false);
    }

    private void drawEdges(GuiGraphics graphics, int mouseX, int mouseY) {
        float x0 = leftPos + BOARD_X;
        float y0 = topPos + BOARD_Y;
        float mx = boardX(mouseX);
        float my = boardY(mouseY);
        boolean here = overBoard(mouseX, mouseY) || drag == Drag.TOP || drag == Drag.BOTTOM;
        boolean top = drag == Drag.TOP || drag != Drag.BOTTOM && Math.abs(my - design.topAt(mx)) <= Math.abs(my - design.bottomAt(mx));
        int near = Math.clamp(Math.round(mx / DashDesign.APART), 0, DashDesign.HANDLES - 1);
        for (int side = 0; side < 2; side++) {
            boolean on = here && top == (side == 0);
            for (int x = 0; x < DashDesign.WIDE; x += 2) {
                float a = side == 0 ? design.topAt(x) : design.bottomAt(x);
                float b = side == 0 ? design.topAt(x + 2) : design.bottomAt(x + 2);
                Ink.line(graphics, x0 + x * POINT, y0 + a * POINT, x0 + (x + 2) * POINT, y0 + b * POINT, 1.0F, on ? 0xFFFFFFFF : 0xA0FFFFFF);
            }
            for (int i = 0; i < DashDesign.HANDLES; i++) {
                int x = Math.round(x0 + i * DashDesign.APART * POINT);
                int y = Math.round(y0 + (side == 0 ? design.top(i) : design.bottom(i)) * POINT);
                graphics.fill(x - 3, y - 3, x + 3, y + 3, 0xFF101214);
                graphics.fill(x - 2, y - 2, x + 2, y + 2, on && i == near ? AMBER : 0xFFE8EBEF);
            }
        }
    }

    /** Round {@code thing}, {@code out} points off it. */
    private void outline(GuiGraphics graphics, Thing thing, float out, float wide, int color) {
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
        Thing thing = thing();
        boolean here = overBoard(mouseX, mouseY);
        int on = here && drag == Drag.NONE ? thingAt(boardX(mouseX), boardY(mouseY)) : -1;
        if (on >= 0 && on != picked) {
            outline(graphics, design.things.get(on), 0.5F, 1.0F, 0xD0FFFFFF);
        }
        if (thing != null) {
            if (drag == Drag.MOVE) {
                drawLines(graphics, thing);
            }
            outline(graphics, thing, 0.6F, 1.5F, AMBER);
            int x = leftPos + BOARD_X + (thing.x() + thing.w()) * POINT;
            int y = topPos + BOARD_Y + (thing.y() + thing.h()) * POINT;
            graphics.fill(x - 3, y - 3, x + 4, y + 4, 0xFF101214);
            graphics.fill(x - 2, y - 2, x + 3, y + 3, drag == Drag.SIZE || here && onCorner(thing, boardX(mouseX), boardY(mouseY)) ? 0xFFFFFFFF : AMBER);
        }
        if (drag == Drag.KIND && carried != null && here) {
            Thing ready = Thing.fresh(carried, Math.round(boardX(mouseX)), Math.round(boardY(mouseY)));
            outline(graphics, ready, 0.0F, 1.5F, carried.isUnder() || isFree(design, ready) ? GREEN : RED);
        } else if (on >= 0) {
            hint(graphics, about(design.things.get(on)), mouseX, mouseY);
        }
    }

    private static Component about(Thing thing) {
        return switch (thing.kind().of) {
            case READING -> say("about", thing.kind().displayName(), thing.reading().displayName());
            case WARNING -> say("about", thing.kind().displayName(), thing.warning().displayName());
            case JOB -> say("about", thing.kind().displayName(), thing.job().displayName());
            default -> thing.kind().displayName();
        };
    }

    /** Lines through what {@code thing}'s just lined up with. */
    private void drawLines(GuiGraphics graphics, Thing thing) {
        int color = 0x9040DAF4;
        int x0 = leftPos + BOARD_X;
        int y0 = topPos + BOARD_Y;
        for (int i = 0; i < design.things.size(); i++) {
            Thing other = design.things.get(i);
            if (i == picked) {
                continue;
            }
            for (int edge = 0; edge < 3; edge++) {
                float x = thing.x() + thing.w() * edge / 2.0F;
                float y = thing.y() + thing.h() * edge / 2.0F;
                if (x == other.x() + other.w() * edge / 2.0F) {
                    Ink.line(graphics, x0 + x * POINT, y0, x0 + x * POINT, y0 + BOARD_HEIGHT, 1.0F, color);
                }
                if (y == other.y() + other.h() * edge / 2.0F) {
                    Ink.line(graphics, x0, y0 + y * POINT, x0 + BOARD_WIDTH, y0 + y * POINT, 1.0F, color);
                }
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY + 1, LABEL_COLOR, false);
        if (phase != Phase.DRAWING) {
            Component name = fit(Component.literal(design.displayName().getString()), 220);
            graphics.drawString(font, name, WIDTH - BOARD_X - font.width(name), titleLabelY + 1, DIM, false);
        }
        if (phase != Phase.DRAWING || choices != null) {
            return;
        }
        if (tab == LOOK) {
            graphics.drawString(font, say("name"), BOARD_X + 2 * COLUMN, PANEL_Y + 2, LABEL_COLOR, false);
        } else if (words.visible) {
            graphics.drawString(font, say("words"), BOARD_X, PANEL_Y + 2, LABEL_COLOR, false);
        } else if (tab == TRY) {
            List<FormattedCharSequence> lines = font.split(say("try.about"), BOARD_WIDTH - COLUMN - 4);
            for (int i = 0; i < Math.min(LINES, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), BOARD_X + COLUMN + 4, PANEL_Y + 2 + i * 11, DIM, false);
            }
        }
    }

    /** {@code text}, or if there's no room for that, in fewer words, if it has them. */
    private Component brief(Component text, int wide) {
        return fit(font.width(text) > wide && text.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents said && net.minecraft.locale.Language.getInstance().has(said.getKey() + ".short")
                ? Component.translatable(said.getKey() + ".short", said.getArgs()) : text, wide);
    }

    private void drawPanelRows(GuiGraphics graphics, int mouseX, int mouseY) {
        Row hovered = rowAt(mouseX, mouseY);
        for (Row row : rows()) {
            int x = leftPos + BOARD_X + row.slot / LINES * COLUMN;
            int y = topPos + PANEL_Y + row.slot % LINES * ROW;
            boolean on = hovered != null && hovered.slot == row.slot;
            graphics.drawString(font, fit(row.label, LABEL - 3), x, y + 2, LABEL_COLOR, false);
            int from = x + LABEL;
            int to = x + COLUMN_WIDTH;
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, on ? 0xFFE4E8EE : 0xFFB4B9C0);
            graphics.drawString(font, "<", from + 3, y + 2, on && mouseX < from + 10 ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, on && mouseX >= to - 10 ? 0xFF000000 : DIM, false);
            Component value = brief(row.value, to - from - 21 - (row.chip < 0 ? 0 : 10));
            int at = from + (to - from - font.width(value)) / 2;
            if (row.chip >= 0) {
                at += 5;
                graphics.fill(at - 11, y + 2, at - 2, y + ROW - 3, 0xFF202020);
                graphics.fill(at - 10, y + 3, at - 3, y + ROW - 4, 0xFF000000 | row.chip);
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
            if (cell.icon != null) {
                icon(graphics, cell.icon, x + (cell.w - DashIcons.SIZE) / 2, y + (cell.h - DashIcons.SIZE) / 2, 0xFF202020);
            } else if (cell.color < 0) {
                Component text = brief(cell.text, cell.w - 4);
                graphics.drawString(font, text, x + (cell.w - font.width(text)) / 2, y + (cell.h - 7) / 2, cell.active ? 0xFF202020 : 0xFF5B6068, false);
            }
        }
        if (drag == Drag.KIND && carried != null && !overBoard(mouseX, mouseY)) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, OVER);
            graphics.drawString(font, carried.displayName(), mouseX + 6, mouseY - 4, PALE, true);
            graphics.pose().popPose();
        }
    }

    /** One of the little pictures, a pixel to each square; or a number. */
    private void icon(GuiGraphics graphics, String icon, int x, int y, int color) {
        if (icon.length() == 1) {
            graphics.drawString(font, icon, x + 4, y + 2, color, false);
            return;
        }
        for (DashIcons.Box box : DashIcons.boxes(icon)) {
            graphics.fill(x + box.x0(), y + box.y0(), x + box.x1(), y + box.y1(), color);
        }
    }

    // ---- what it takes ----

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + BOARD_X;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design.materials()) {
            graphics.renderFakeItem(example(material), x, topPos + COST_Y);
            String much = "x" + material.count();
            graphics.drawString(font, much, x + 17, topPos + COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 21 + font.width(much);
        }
        if (free) {
            Component each = Component.translatable("gui.reikocars.paint_booth.free");
            graphics.drawString(font, fit(each, leftPos + WIDTH - BOARD_X - x), x + 2, topPos + COST_Y + 5, DIM, false);
            x += 4 + font.width(each);
        }
        // What it's called, in what room's left.
        int room = leftPos + WIDTH - BOARD_X - x - 8;
        if (phase == Phase.DRAWING && room > 30) {
            Component called = fit(Component.literal(design.displayName().getString()), room);
            graphics.drawString(font, called, leftPos + WIDTH - BOARD_X - font.width(called), topPos + COST_Y + 5, DIM, false);
        }
    }

    private int materialAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COST_Y;
        int x = leftPos + BOARD_X;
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

    /** The sheet it's cut out of, with a line drawn on it, and the saw. */
    private void drawCutting(GuiGraphics graphics, float partialTick, int x0, int x1, int y1) {
        float[] bench = bench();
        float point = bench[2] / DashDesign.WIDE;
        float middle = DashWork.middle(design);
        float high = 34.0F * point;
        int color = design.faceColor.rgb;
        graphics.fill(Math.round(bench[0] - bench[2] / 2.0F - 8), Math.round(bench[1] - high), Math.round(bench[0] + bench[2] / 2.0F + 8), Math.round(bench[1] + high), 0xFF8A6B45);
        graphics.fillGradient(Math.round(bench[0] - bench[2] / 2.0F - 7), Math.round(bench[1] - high + 1), Math.round(bench[0] + bench[2] / 2.0F + 7), Math.round(bench[1] + high - 1), 0xFFB08D5E, 0xFF9A7A4F);
        for (int x = 0; x < DashDesign.WIDE; x += 2) {
            // (What's going to be the dashboard has its face on already.)
            float a = bench[0] + (x - DashDesign.WIDE / 2.0F) * point;
            float b = a + 2 * point;
            Ink.patch(graphics, a, bench[1] + (design.topAt(x) - middle) * point, b, bench[1] + (design.topAt(x + 2) - middle) * point, b, bench[1] + (design.bottomAt(x + 2) - middle) * point, a,
                    bench[1] + (design.bottomAt(x) - middle) * point, 0xFF000000 | Ink.shade(color, 0.86F + 0.04F * (x / 2 % 3)));
        }
        for (Thing thing : design.things) {
            // And there's a mark where everything goes.
            float cx = bench[0] + (thing.midX() - DashDesign.WIDE / 2.0F) * point;
            float cy = bench[1] + (thing.midY() - middle) * point;
            float u = thing.w() / 2.0F * point;
            float v = thing.h() / 2.0F * point;
            if (thing.isRound()) {
                Ink.arc(graphics, cx, cy, u - 0.7F, u, 0.0F, 1.0F, 0x50FFFFFF);
            } else {
                Ink.line(graphics, cx - u, cy - v, cx + u, cy - v, 0.7F, 0x50FFFFFF);
                Ink.line(graphics, cx - u, cy + v, cx + u, cy + v, 0.7F, 0x50FFFFFF);
                Ink.line(graphics, cx - u, cy - v, cx - u, cy + v, 0.7F, 0x50FFFFFF);
                Ink.line(graphics, cx + u, cy - v, cx + u, cy + v, 0.7F, 0x50FFFFFF);
            }
        }
        float[][] line = tracing.line();
        for (int i = 0; i + 1 < line.length; i++) {
            Ink.line(graphics, bench[0] + line[i][0] * bench[2], bench[1] + line[i][1] * bench[2], bench[0] + line[i + 1][0] * bench[2], bench[1] + line[i + 1][1] * bench[2], 1.5F, 0xB0FFFFFF);
        }
        float[] was = null;
        for (int i = 0; i < tracing.done(); i++) {
            float[] at = tracing.at(i / (tracing.takes() - 1.0F));
            float mark = tracing.mark(i);
            if (was != null && mark >= 0.0F) {
                Ink.line(graphics, bench[0] + was[0] * bench[2], bench[1] + was[1] * bench[2], bench[0] + at[0] * bench[2], bench[1] + at[1] * bench[2], 3.0F, mark > 0.75F ? GREEN : mark > 0.35F ? AMBER : RED);
            }
            was = at;
        }
        float[] to = tracing.target(partialTick);
        float tx = bench[0] + to[0] * bench[2];
        float ty = bench[1] + to[1] * bench[2];
        float pulse = tracing.isUsed() ? 0.0F : 2.0F * (0.5F + 0.5F * Mth.sin((ticks + partialTick) * 0.3F));
        Ink.arc(graphics, tx, ty, 6.0F + pulse, 7.5F + pulse, 0.0F, 1.0F, 0xFFFFFFFF);
        Ink.disc(graphics, tx, ty, 2.0F, 0xFFFFFFFF);
        drawSaw(graphics, (float) pointerX, (float) pointerY + (holding ? Mth.sin((ticks + partialTick) * 2.6F) * 0.8F : 0.0F));
        String now = !tracing.isUsed() ? "start" : !holding ? "hold" : tracing.done() > 0 && tracing.mark(tracing.done() - 1) < 0.35F ? "off" : "good";
        caption(graphics, say("cut." + now), x0, x1, y1, now.equals("good") || now.equals("start") ? PALE : AMBER);
        graphics.fill(x0, y1 - 2, x0 + Math.round((x1 - x0) * (float) tracing.done() / tracing.takes()), y1, GREEN);
    }

    /** A jigsaw, seen from above, with its blade at (x, y). */
    private void drawSaw(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x, y - 1.5F, x, y + 1.5F, 1.6F, 0xFFFFFFFF);
        Ink.line(graphics, x + 1.0F, y + 2.0F, x + 7.0F, y + 12.0F, 11.0F, 0x90B8BEC6);
        Ink.line(graphics, x + 3.0F, y + 6.0F, x + 15.0F, y + 26.0F, 9.0F, 0xFF2E6FC0);
        Ink.line(graphics, x + 6.0F, y + 11.0F, x + 13.0F, y + 22.7F, 4.0F, 0xFF1C2026);
        Ink.disc(graphics, x + 3.5F, y + 6.5F, 3.2F, 0xFF20242A);
        if (holding) {
            for (int i = 0; i < 6; i++) {
                float way = random.nextFloat() * Mth.TWO_PI;
                float far = 2.0F + random.nextFloat() * 9.0F;
                int px = Math.round(x + Mth.sin(way) * far);
                int py = Math.round(y - Mth.cos(way) * far);
                graphics.fill(px, py, px + 1, py + 1, 0xFFE8D2A4);
            }
        }
    }

    // ---- the wires ----

    private int left() {
        return leftPos + 8;
    }

    /** How far down wire {@code i}, or socket {@code i}, is. */
    private float line(int i) {
        float high = 134.0F;
        float gap = high / loom.count();
        return topPos + 24.0F + gap * (i + 0.5F);
    }

    /** Where a plug that's nowhere yet hangs, and where the sockets are. */
    private static final int HANGS = 104;
    private static final int SOCKETS = WIDTH - 128;

    /** For pictures: where wire {@code i}'s plug is, and socket {@code i}. */
    public float[] plugAt(int i) {
        return new float[] {left() + HANGS, line(i)};
    }

    public float[] socketAt(int i) {
        return new float[] {left() + SOCKETS, line(i)};
    }

    private int wireAt(double x, double y) {
        for (int i = 0; i < loom.count(); i++) {
            if (!loom.isIn(i) && x < left() + HANGS + 22 && Math.abs(y - line(i)) < 66.0F / loom.count()) {
                return i;
            }
        }
        return -1;
    }

    private int socketAt(double x, double y) {
        for (int i = 0; i < loom.count(); i++) {
            if (!loom.isIn(loom.socket(i)) && x > left() + SOCKETS - 26 && x < left() + SOCKETS + 56 && Math.abs(y - line(i)) < 66.0F / loom.count()) {
                return i;
            }
        }
        return -1;
    }

    /** Takes hold of wire {@code i}, for pictures. */
    public void hold(int i) {
        wire = i;
    }

    private void drawWiring(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        // The back of it, with a box of sockets screwed on.
        graphics.fillGradient(x0, y0, x1, y1, 0xFF4B4338, 0xFF2C2822);
        for (int x = x0 + 14; x < x1; x += 28) {
            graphics.fill(x, y0, x + 1, y1, 0x18000000);
        }
        int sx = left() + SOCKETS;
        graphics.fill(sx - 12, topPos + 22, sx + 58, topPos + 160, 0xFF0E1013);
        graphics.fillGradient(sx - 11, topPos + 23, sx + 57, topPos + 159, 0xFF3C424B, 0xFF22262C);
        int[] in = new int[loom.count()];
        for (int i = 0; i < loom.count(); i++) {
            in[loom.socket(i)] = i;
        }
        for (int i = 0; i < loom.count(); i++) {
            socket(graphics, loom.wire(loom.socket(i)), sx, line(i));
        }
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < loom.count(); i++) {
                boolean held = i == wire;
                if (held != (pass == 1)) {
                    continue;
                }
                float px = loom.isIn(i) ? sx - 2 : held ? (float) pointerX : left() + HANGS;
                float py = loom.isIn(i) ? line(in[i]) : held ? (float) pointerY : line(i);
                cable(graphics, loom.wire(i), x0, line(i), px - 8.0F, py);
                plug(graphics, loom.wire(i), px, py, loom.isIn(i), held || wire < 0 && wireAt(pointerX, pointerY) == i);
            }
        }
        float since = ticks + partialTick - sparkedAt;
        if (sparked >= 0 && since < 9.0F) {
            for (int i = 0; i < 14; i++) {
                float way = i * 2.4F + sparkedAt;
                float far = 4.0F + since * (2.0F + i % 4);
                Ink.line(graphics, sx + Mth.sin(way) * far * 0.6F, line(sparked) - Mth.cos(way) * far * 0.6F, sx + Mth.sin(way) * far, line(sparked) - Mth.cos(way) * far, 1.4F, i % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE070);
            }
        }
        caption(graphics, say(loom.isOver() ? "wire.done" : since < 40.0F ? "wire.spark" : "wire.hint"), x0, x1, y1, loom.isOver() ? GREEN : since < 40.0F ? AMBER : PALE);
    }

    private static float bend(float from, float to, float t) {
        return Mth.lerp(t * t * (3.0F - 2.0F * t), from, to);
    }

    private static void cable(GuiGraphics graphics, Loom.Wire wire, float x0, float y0, float x1, float y1) {
        int steps = 36;
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < steps; i++) {
                if (pass == 2 && i % 4 > 1) {
                    continue;
                }
                float a = (float) i / steps;
                float b = (i + 1.0F) / steps;
                Ink.line(graphics, Mth.lerp(a, x0, x1), bend(y0, y1, a) + (pass == 0 ? 1.5F : 0.0F), Mth.lerp(b, x0, x1), bend(y0, y1, b) + (pass == 0 ? 1.5F : 0.0F), pass == 2 ? 1.8F : 5.0F,
                        pass == 0 ? 0x50000000 : 0xFF000000 | (pass == 1 ? wire.color() : wire.stripe()).rgb);
            }
        }
    }

    /** One with its nose at (x, y), pointing right: a stripe across it, and as many pins as it has. */
    private static void plug(GuiGraphics graphics, Loom.Wire wire, float x, float y, boolean in, boolean near) {
        int x0 = Math.round(x) - 14;
        int y0 = Math.round(y) - 6;
        if (!in) {
            for (int i = 0; i < wire.pins(); i++) {
                float py = y + (i - (wire.pins() - 1) / 2.0F) * 2.8F;
                Ink.line(graphics, x + 8.0F, py, x + 12.0F, py, 1.5F, 0xFFE2C25A);
            }
        }
        graphics.fill(x0 - 1, y0 - 1, x0 + 23, y0 + 13, near && !in ? 0xFFFFFFFF : 0xFF0C0D10);
        graphics.fill(x0, y0, x0 + 22, y0 + 12, 0xFF000000 | wire.color().rgb);
        graphics.fill(x0, y0 + 9, x0 + 22, y0 + 12, 0x38000000);
        graphics.fill(x0 + 6, y0, x0 + 11, y0 + 12, 0xFF000000 | wire.stripe().rgb);
    }

    private static void socket(GuiGraphics graphics, Loom.Wire wire, float x, float y) {
        int x0 = Math.round(x) + 6;
        int y0 = Math.round(y) - 7;
        graphics.fill(x0 - 1, y0 - 1, x0 + 41, y0 + 15, 0xFF0C0D10);
        graphics.fill(x0, y0, x0 + 40, y0 + 14, 0xFF000000 | wire.color().rgb);
        graphics.fill(x0, y0 + 11, x0 + 40, y0 + 14, 0x38000000);
        graphics.fill(x0 + 26, y0, x0 + 32, y0 + 14, 0xFF000000 | wire.stripe().rgb);
        graphics.fill(x0 + 3, y0 + 1, x0 + 16, y0 + 13, 0xFF15171B);
        for (int i = 0; i < wire.pins(); i++) {
            float py = y + (i - (wire.pins() - 1) / 2.0F) * 2.8F;
            Ink.line(graphics, x0 + 6.0F, py, x0 + 13.0F, py, 1.5F, 0xFFE2C25A);
        }
    }

    // ---- and what's said about it ----

    /** A line or two of help along the bottom of the view. */
    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
        List<FormattedCharSequence> lines = font.split(text, x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 20.0F);
        graphics.fill(x0, top, x1, y1 - 1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 2 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 130;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
        int split = lines.size();
        lines.addAll(font.split(say("then"), half * 2 - 20));
        int height = 30 + lines.size() * 10;
        int cx = leftPos + WIDTH / 2;
        int y = topPos + BUTTONS_Y - 11 - height;
        int color = score >= 85 ? 0xFF8FE39A : score >= 55 ? 0xFFFFE08A : 0xFFFF9C8E;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, OVER);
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
