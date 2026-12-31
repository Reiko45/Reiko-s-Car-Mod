package com.reiko.cars.client.mufflers;

import com.reiko.cars.client.EngineTryout;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.client.wheels.WheelSound;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.custom.MufflerPipes;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerDesign.Extra;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.mufflers.MufflerDesign.Shell;
import com.reiko.cars.mufflers.MufflerFlow;
import com.reiko.cars.mufflers.MufflerMenu;
import com.reiko.cars.mufflers.MufflerPreset;
import com.reiko.cars.mufflers.MufflerText;
import com.reiko.cars.mufflers.MufflerWork;
import com.reiko.cars.mufflers.MufflerWork.Stage;
import com.reiko.cars.network.MufflerMakingPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.sound.EngineVoice;
import com.reiko.cars.sound.Muffling;
import com.reiko.cars.sound.Muffling.Kind;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Muffler Bench's screen. First there's a muffler to draw up, sawn in half to see into: its walls can be pulled about and each room be made something else, and next to
 * it is what of the engine's noise it keeps in, from the lowest to the highest. Then it's made: holes are punched in its pipe as the marks go by, what goes in it's knocked
 * down as far as it should be, and its end's rolled on.
 */
public final class MufflerScreen extends ShopScreenBase<MufflerMenu> {
    private static final int WIDTH = 380;
    private static final int HEIGHT = 222;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int COST_Y = HEIGHT - 47;
    private static final int TOP = 18;
    private static final int VIEW_X = 8;
    private static final int VIEW_WIDTH = 194;
    private static final int VIEW_HEIGHT = 74;
    private static final int UNDER_Y = TOP + VIEW_HEIGHT + 3;
    private static final int ROOM_Y = UNDER_Y + 18;
    private static final int FIGURES_Y = ROOM_Y + 29;
    private static final int ROW = 12;
    private static final int ROWS_X = 208;
    private static final int ROWS_WIDTH = WIDTH - 8 - ROWS_X;
    private static final int CURVE_Y = TOP + 10 * ROW + 4;
    private static final int CURVE_HEIGHT = 38;
    /** What the curve goes from and to, in hertz, and how many decibels there's room for. */
    private static final double LOWEST = 40.0;
    private static final double HIGHEST = 8000.0;
    private static final double LOUDEST = 45.0;
    /** How many changes back can be undone; and how long a word about something stays, in ticks. */
    private static final int BACK = 40;
    private static final int STAYS = 70;
    /** How long after the last change what's being tried out starts again with it, in ticks. */
    private static final int SETTLES = 8;
    /** What it can be tried out on: one pipe out of the back, or two. */
    private static final List<String> EXHAUSTS = List.of("exhaust_stock", "exhaust_dual");

    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED_ON_DARK = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int BLUE = 0xFF6EC6FF;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;

    /** The last that was drawn up and what for, for the next time; and whether what's made is signed. */
    @Nullable
    private static MufflerDesign last;
    private static String lastEngine = "engine_v8";
    private static int lastExhaust = 1;
    private static boolean signed = true;

    /** What's going on: {@code WAITING} is done, but the server hasn't said how it came out yet. */
    private enum Phase {
        DRAWING, MAKING, WAITING, DONE
    }

    /** Something to pick: its name in the language file, what it's set to, going on to the next or back, and what there is to say about that. */
    private record Row(String key, Supplier<Component> value, IntConsumer step, Supplier<Component> about) {
    }

    /** What a design does for an engine, which is only worked out once: how much it takes off, new and burnt out; how much power it's worth; and what it keeps in of each note. */
    private record Known(MufflerDesign design, CustomPart engine, int exhaust, ExhaustNote note, float quiets, float burnt, double gain, double pressure, double peak, float[] keeps, float[] after) {
    }

    private MufflerDesign design;
    private CustomPart engine;
    private int exhaust = lastExhaust;
    private final List<CustomPart> engines = MufflerPipes.engines();
    private final Deque<MufflerDesign> before = new ArrayDeque<>();
    @Nullable
    private Known known;
    private int chosen;
    /** Whether it's looked at from the outside; and whether it's tried out with its packing gone. */
    private boolean outside;
    private boolean old;
    private int noted;
    private int changed = -1;

    private Phase phase = Phase.DRAWING;
    @Nullable
    private MufflerWork work;
    private MufflerDesign making;
    private final ByteArrayOutputStream trace = new ByteArrayOutputStream();
    private boolean told;
    private int seen;
    private long waiting;
    private String verdict = "good";
    private final List<Row> rows = new ArrayList<>();
    private final List<Row> roomRows = new ArrayList<>();

    private final MufflerView view = new MufflerView();
    private boolean turning;
    /** The wall that's being pulled about, by the room before it, or -1; where the mouse took hold; and what there was before that. */
    private int dragged = -1;
    private double pulledX;
    @Nullable
    private MufflerDesign untouched;

    /** Whether the button or the space bar's down while it's being made; and whether it's been, for however short, since the last step. */
    private boolean holding;
    private boolean tapped;
    private float goneBefore;
    private float pushBefore;
    private float powerBefore;
    private float inBefore;
    private int lastHole = -1;

    private Button make;
    private Button copy;
    private Button paste;
    private Button again;
    private Button back;
    private Button leave;
    private Button sign;
    private Button hear;
    private Button burnt;
    private Button undo;
    private Button more;
    private Button less;
    private final List<Button> tools = new ArrayList<>();

    public MufflerScreen(MufflerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        CustomPart held = CustomPartItem.of(inventory.player.getMainHandItem());
        design = held != null && held.design() instanceof MufflerDesign muffler ? muffler : last != null ? last : MufflerDesign.plain();
        engine = CustomParts.get(lastEngine);
        making = design;
        seen = menu.times();
        rows.add(new Row("engine", () -> engine.displayName(), by -> tryOn(engines.get(Math.floorMod(engines.indexOf(engine) + by, engines.size())), exhaust), () -> say("row.engine.about", MufflerText.revs(known().peak))));
        rows.add(new Row("pipes", () -> say("pipes." + (exhaust + 1)), by -> tryOn(engine, Math.floorMod(exhaust + by, EXHAUSTS.size())), () -> say("pipes." + (exhaust + 1) + ".hint")));
        rows.add(new Row("shell", () -> design.shell().displayName(), by -> change(design.withShell(next(Shell.values(), design.shell(), by))), () -> about("shell", design.shell())));
        rows.add(new Row("wide", () -> say("inches", design.wide()), by -> change(design.shell() == Shell.ROUND ? design.withSize(design.tall() + by, design.tall() + by) : design.withSize(Math.max(design.tall(), design.wide() + by), design.tall())),
                () -> say(design.shell() == Shell.ROUND ? "row.across.about" : "row.wide.about")));
        rows.add(new Row("tall", () -> say("inches", design.tall()), by -> change(design.withSize(design.wide(), design.tall() + by)), () -> say("row.tall.about")));
        rows.add(new Row("bore", () -> say("inches", MufflerText.inches(design.inches())), by -> change(design.withBore(design.bore() + by)), () -> say("row.bore.about", MufflerText.tenths(known().pressure))));
        rows.add(new Row("metal", () -> design.metal().displayName(), by -> change(design.withMetal(next(MufflerDesign.Metal.values(), design.metal(), by))), () -> about("metal", design.metal())));
        rows.add(new Row("finish", () -> design.finish().displayName(), by -> change(design.withFinish(next(MufflerDesign.Finish.values(), design.finish(), by))), () -> about("finish", design.finish())));
        rows.add(new Row("packing", () -> design.isPacked() ? design.packing().displayName() : say("no_packing"), by -> {
            if (design.isPacked()) {
                change(design.withPacking(next(MufflerDesign.Packing.values(), design.packing(), by)));
            } else {
                note(say("no_packing.hint"), false);
            }
        }, () -> design.isPacked() ? about("packing", design.packing()) : say("no_packing.hint")));
        rows.add(new Row("extra", () -> design.extra().displayName(), by -> change(design.withExtra(next(Extra.values(), design.extra(), by))), () -> about("extra", design.extra())));
        roomRows.add(new Row("kind", () -> kind(room().kind()), by -> change(design.withRoom(chosen, room().as(next(Kind.values(), room().kind(), by)))), () -> say("kind." + name(room().kind()) + ".hint")));
        roomRows.add(new Row("tune", this::tuned, by -> change(design.withRoom(chosen, room().withTune(room().tune() + by))), () -> say("tune." + name(room().kind()) + ".hint")));
    }

    private static String name(Enum<?> which) {
        return which.name().toLowerCase(Locale.ROOT);
    }

    private static Component kind(Kind kind) {
        return say("kind." + name(kind));
    }

    private static Component about(String what, Enum<?> which) {
        return Component.translatable("mufflers.reikocars." + what + "." + name(which) + ".hint");
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.mufflers." + key, with);
    }

    /** What comes {@code by} after {@code now} among {@code all}, round and round. */
    private static <T extends Enum<T>> T next(T[] all, T now, int by) {
        return all[Math.floorMod(now.ordinal() + by, all.length)];
    }

    // ---- drawing it up ----

    private Room room() {
        chosen = Mth.clamp(chosen, 0, design.rooms().size() - 1);
        return design.rooms().get(chosen);
    }

    /** What the second of a room's numbers is set to, in words that say what for. */
    private Component tuned() {
        Room room = room();
        return switch (room.kind()) {
            case RESONATOR -> say("tuned.resonator", swallows(room));
            case OPEN, PACKED, TURN -> say("tuned." + name(room.kind()), room.tune() + 1, MufflerDesign.TUNES + 1);
        };
    }

    /** What a room with no way through it but its holes swallows, in hertz. */
    private int swallows(Room room) {
        Muffling inside = design.inside(0);
        return (int) Math.round(inside.swallows(inside.rooms().get(design.rooms().indexOf(room))));
    }

    /** The speed at which the engine it's tried on makes a note of {@code hz}. */
    private double revs(double hz) {
        return hz * 120.0 / beats();
    }

    private int beats() {
        EngineVoice voice = known().note.voice;
        return voice == null ? MufflerDesign.BEATS : voice.firing().beats();
    }

    /** What's drawn up does for the engine it's tried on. */
    private Known known() {
        if (known == null || known.design != design || known.engine != engine || known.exhaust != exhaust) {
            CustomPart pipes = CustomParts.get(EXHAUSTS.get(exhaust));
            ExhaustNote note = MufflerPipes.tried(engine, pipes, design, 0);
            int beats = note.voice == null ? MufflerDesign.BEATS : note.voice.firing().beats();
            double redline = note.voice == null ? MufflerDesign.REDLINE : note.voice.redline();
            double peak = engine.stat("rpm", 6000.0F);
            MufflerFlow flow = MufflerPipes.flow(design, engine, pipes, false);
            float[] keeps = new float[ROWS_WIDTH];
            float[] after = new float[ROWS_WIDTH];
            Muffling now = design.inside(0);
            Muffling then = design.inside(MufflerDesign.STEPS);
            for (int i = 0; i < ROWS_WIDTH; i++) {
                keeps[i] = (float) now.keeps(hertz(i + 0.5));
                after[i] = design.isPacked() ? (float) then.keeps(hertz(i + 0.5)) : keeps[i];
            }
            known = new Known(design, engine, exhaust, note, design.quiets(beats, redline, 0), design.quiets(beats, redline, MufflerDesign.STEPS), flow.gain(peak), flow.pressure(peak), peak, keeps, after);
        }
        return known;
    }

    /** What note there is {@code x} pixels along the curve; and where on it one of {@code hz} is. */
    private static double hertz(double x) {
        return LOWEST * Math.pow(HIGHEST / LOWEST, x / ROWS_WIDTH);
    }

    private static double along(double hz) {
        return Math.log(hz / LOWEST) / Math.log(HIGHEST / LOWEST) * ROWS_WIDTH;
    }

    private void note(Component text, boolean good) {
        showFeedback(text, good);
        noted = STAYS;
    }

    private void tryOn(CustomPart engine, int exhaust) {
        this.engine = engine;
        this.exhaust = exhaust;
        changed = SETTLES;
    }

    /** Something else is drawn up now, and what was is kept to go back to. */
    private void change(MufflerDesign to) {
        if (to.equals(design)) {
            return;
        }
        before.push(design);
        while (before.size() > BACK) {
            before.removeLast();
        }
        set(to);
    }

    private void set(MufflerDesign to) {
        design = to;
        chosen = Mth.clamp(chosen, 0, design.rooms().size() - 1);
        changed = SETTLES;
        if (make != null) {
            refresh();
        }
    }

    private void preset(int by) {
        MufflerPreset now = MufflerPipes.preset(design);
        MufflerPreset to = now == null ? MufflerPreset.values()[by > 0 ? 0 : MufflerPreset.values().length - 1] : next(MufflerPreset.values(), now, by);
        change(MufflerPipes.ready(to, engine, CustomParts.get(EXHAUSTS.get(exhaust)), false));
    }

    /** Puts up a wall in the room that's chosen, or takes one down. */
    private void wall(boolean up) {
        MufflerDesign to = up ? design.split(chosen) : design.joined(chosen);
        if (to == null) {
            note(say(!up ? "one_room" : design.rooms().size() >= MufflerDesign.MOST_ROOMS ? "most_rooms" : "no_room"), false);
        } else {
            change(to);
        }
    }

    private void undo() {
        if (!before.isEmpty()) {
            set(before.pop());
        }
    }

    private void paste(@Nullable String text) {
        MufflerDesign shared = MufflerDesign.shared(text == null ? "" : text);
        if (shared == null) {
            note(say("no_code"), false);
        } else {
            change(shared);
            note(say("pasted"), true);
        }
    }

    private void hear() {
        if (EngineTryout.isGoing()) {
            EngineTryout.stop();
        } else {
            sound();
        }
    }

    private void sound() {
        ExhaustNote note = old && design.isPacked() ? MufflerPipes.tried(engine, CustomParts.get(EXHAUSTS.get(exhaust)), design, MufflerDesign.STEPS) : known().note;
        if (note.voice != null) {
            EngineTryout.start(note.voice, note.loudness, Vec3.atCenterOf(menu.pos()));
        }
    }

    // ---- buttons ----

    private Button button(Component text, Runnable does, int x, int y, int wide, int tall) {
        return addRenderableWidget(Button.builder(text, button -> does.run()).bounds(leftPos + x, topPos + y, wide, tall).build());
    }

    private Button tool(Component text, String hint, Runnable does, int x, int wide) {
        Button button = button(text, does, x, UNDER_Y, wide, 15);
        button.setTooltip(Tooltip.create(say(hint)));
        tools.add(button);
        return button;
    }

    @Override
    protected void init() {
        super.init();
        make = button(say("make"), this::start, 8, BUTTONS_Y, 70, 18);
        sign = button(Component.empty(), () -> {
            signed = !signed;
            showSign();
        }, 80, BUTTONS_Y, 66, 18);
        sign.setTooltip(Tooltip.create(say("sign.hint")));
        hear = button(say("hear"), this::hear, 148, BUTTONS_Y, 58, 18);
        hear.setTooltip(Tooltip.create(say("hear.hint")));
        burnt = button(Component.empty(), () -> {
            old = !old;
            showSign();
            if (EngineTryout.isGoing()) {
                sound();
            }
        }, 208, BUTTONS_Y, 68, 18);
        burnt.setTooltip(Tooltip.create(say("burnt.hint")));
        copy = button(say("copy"), () -> {
            minecraft.keyboardHandler.setClipboard(design.share());
            note(say("copied"), true);
        }, WIDTH - 102, BUTTONS_Y, 46, 18);
        copy.setTooltip(Tooltip.create(say("copy.hint")));
        paste = button(say("paste"), () -> paste(minecraft.keyboardHandler.getClipboard()), WIDTH - 54, BUTTONS_Y, 46, 18);
        again = button(say("again"), this::start, 8, BUTTONS_Y, 120, 18);
        back = button(say("back"), () -> phase(Phase.DRAWING), WIDTH - 128, BUTTONS_Y, 120, 18);
        leave = button(say("leave"), this::leave, WIDTH - 98, BUTTONS_Y, 90, 18);
        tools.clear();
        tool(Component.literal("<"), "preset.hint", () -> preset(-1), VIEW_X, 13);
        tool(Component.literal(">"), "preset.hint", () -> preset(1), VIEW_X + 97, 13);
        more = tool(Component.literal("+"), "wall.hint", () -> wall(true), VIEW_X + 114, 15);
        less = tool(Component.literal("-"), "no_wall.hint", () -> wall(false), VIEW_X + 130, 15);
        undo = tool(say("undo"), "undo.hint", this::undo, VIEW_X + 146, 15);
        tool(say("look"), "look.hint", () -> outside = !outside, VIEW_X + 162, 32);
        showSign();
        refresh();
    }

    private void showSign() {
        sign.setMessage(say(signed ? "signed" : "unsigned"));
        burnt.setMessage(say(old ? "burnt" : "new"));
    }

    private void phase(Phase phase) {
        this.phase = phase;
        holding = tapped = false;
        refresh();
    }

    private void refresh() {
        boolean drawing = phase == Phase.DRAWING;
        make.visible = sign.visible = hear.visible = burnt.visible = copy.visible = paste.visible = drawing;
        tools.forEach(button -> button.visible = drawing);
        make.active = dragged < 0 && menu.canMake(design);
        undo.active = dragged < 0 && !before.isEmpty();
        more.active = design.rooms().size() < MufflerDesign.MOST_ROOMS;
        less.active = design.rooms().size() > 1;
        burnt.active = design.isPacked();
        hear.setMessage(say(EngineTryout.isGoing() ? "hush" : "hear"));
        again.visible = back.visible = phase == Phase.DONE;
        again.active = menu.canMake(design);
        leave.visible = phase == Phase.MAKING && work != null && !work.isUsed();
    }

    private static void click() {
        ui(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
    }

    private static void ui(SoundEvent sound, float high, float loud) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, high, loud));
    }

    // ---- making it ----

    /** Starts on what's drawn up. */
    public void start() {
        if (!menu.canMake(design)) {
            return;
        }
        EngineTryout.stop();
        making = design;
        work = new MufflerWork(making);
        trace.reset();
        told = false;
        seen = menu.times();
        goneBefore = inBefore = powerBefore = 0.0F;
        pushBefore = 0.5F;
        lastHole = -1;
        clearFeedback();
        send(MufflerMakingPayload.START, new byte[0]);
        phase(Phase.MAKING);
    }

    private void send(int action, byte[] trace) {
        PacketDistributor.sendToServer(new MufflerMakingPayload(action, making, signed, trace));
    }

    private void leave() {
        send(MufflerMakingPayload.STOP, new byte[0]);
        phase(Phase.DRAWING);
    }

    /** Goes on a step. */
    private void step() {
        Stage stage = work.stage();
        int holes = work.hole();
        int strays = work.strays();
        int struck = work.struck();
        goneBefore = work.gone();
        pushBefore = work.push();
        powerBefore = work.power();
        inBefore = work.in();
        int input = holding || tapped ? MufflerWork.DOWN : 0;
        tapped = false;
        float hit = work.power();
        int knock = work.knock();
        work.step(input);
        trace.write(input);
        if (work.hole() > holes) {
            lastHole = work.hole() - 1;
            float off = work.missed(lastHole);
            if (!Float.isNaN(off)) {
                ui(ModSounds.MUFFLER_PUNCH.get(), Math.abs(off) <= 1.0F ? 1.06F : 0.9F, 0.7F);
            }
        } else if (work.strays() > strays) {
            ui(ModSounds.MUFFLER_MISS.get(), 1.0F, 0.6F);
        }
        if (stage == Stage.KNOCK && work.struck() < struck) {
            ui(ModSounds.MUFFLER_RAM.get(), (work.packs(knock) ? 0.8F : 1.15F) + 0.25F * hit, 0.35F + 0.5F * hit);
        }
        if (work.stage() != stage && work.stage() == Stage.ROLL) {
            Vec3 at = Vec3.atCenterOf(menu.pos());
            minecraft.getSoundManager().play(new WheelSound(ModSounds.MUFFLER_ROLL.get(), at, () -> !isGoing() || work.stage() != Stage.ROLL ? -1.0 : work.isPaused() ? 0.05 : 0.5,
                    () -> 0.8 + 0.4 * work.push(), () -> { }));
            minecraft.getSoundManager().play(new WheelSound(ModSounds.MUFFLER_CREAK.get(), at, () -> !isGoing() || work.stage() != Stage.ROLL ? -1.0
                    : Mth.clamp((Math.abs(off()) - work.easy()) * 7.0, 0.0, 0.7), () -> off() > 0.0F ? 1.15 : 0.7, () -> { }));
        }
        if (work.isUsed() && !told) {
            told = true;
            send(MufflerMakingPayload.USED, new byte[0]);
            refresh();
        }
        if (work.isOver()) {
            finish();
        }
    }

    /** How much harder than it should the roller's pushing. */
    private float off() {
        return work.push() - work.wants((float) work.run() / MufflerWork.SEAM);
    }

    private void finish() {
        verdict = work.verdict();
        send(MufflerMakingPayload.DONE, trace.toByteArray());
        waiting = Util.getMillis();
        phase(Phase.WAITING);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        EngineTryout.tick();
        if (noted > 0 && --noted == 0) {
            clearFeedback();
        }
        if (changed >= 0 && --changed < 0 && EngineTryout.isGoing() && dragged < 0) { // (so it's heard changing)
            sound();
        }
        if (phase == Phase.MAKING) {
            step();
        } else if (phase == Phase.WAITING) {
            if (menu.times() != seen) {
                seen = menu.times();
                phase(Phase.DONE);
                ui(menu.result() >= 85 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), 1.2F, 0.4F);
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
        EngineTryout.stop();
        last = design;
        lastEngine = engine.id();
        lastExhaust = exhaust;
        phase = phase == Phase.MAKING ? Phase.DRAWING : phase; // (so its noises stop)
    }

    private boolean isGoing() {
        return phase == Phase.MAKING && minecraft != null && minecraft.screen == this;
    }

    /** How it's going, or went; null if nothing's been started. */
    @Nullable
    public MufflerWork work() {
        return work;
    }

    // For pictures of it: draws {@code design} up for {@code engine}, picks a room, looks at it from outside, or puts the hand on the button.

    public void show(MufflerDesign design, CustomPart engine, int exhaust, int room) {
        this.engine = engine;
        this.exhaust = exhaust;
        chosen = room;
        set(design);
        before.clear();
    }

    public MufflerDesign design() {
        return design;
    }

    public void look(boolean outside, float yaw, float pitch) {
        this.outside = outside;
        view.look(yaw, pitch);
    }

    public void hand(boolean down) {
        holding = down;
    }

    /** Where on the screen the wall after room {@code which} is, or the middle of that room. */
    public double[] wall(int which) {
        return new double[] {cutaway().wall(which), topPos + TOP + VIEW_HEIGHT / 2.0};
    }

    public double[] middle(int which) {
        float[] at = cutaway().room(which);
        return new double[] {at[0], at[1]};
    }

    // ---- the mouse and the keys ----

    private boolean over(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    /** The row under the mouse: one of the room's if it's at its left, and one of the whole muffler's otherwise. */
    @Nullable
    private Row rowAt(double mouseX, double mouseY) {
        if (phase != Phase.DRAWING || dragged >= 0) {
            return null;
        }
        if (over(mouseX, mouseY, ROWS_X, TOP, ROWS_WIDTH, rows.size() * ROW)) {
            return rows.get(Mth.clamp(Mth.floor((mouseY - topPos - TOP) / ROW), 0, rows.size() - 1));
        }
        return over(mouseX, mouseY, VIEW_X, ROOM_Y, VIEW_WIDTH, roomRows.size() * ROW) ? roomRows.get(Mth.clamp(Mth.floor((mouseY - topPos - ROOM_Y) / ROW), 0, roomRows.size() - 1)) : null;
    }

    /** Where what a row's set to starts: its arrow back's there. */
    private int valueX(Row row) {
        return roomRows.contains(row) ? VIEW_X + 84 : ROWS_X + 48;
    }

    private boolean overView(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && over(mouseX, mouseY, VIEW_X, TOP, VIEW_WIDTH, VIEW_HEIGHT);
    }

    private Cutaway cutaway() {
        return new Cutaway(design, leftPos + VIEW_X + VIEW_WIDTH / 2.0F, topPos + TOP + VIEW_HEIGHT / 2.0F);
    }

    private int wallAt(double mouseX, double mouseY) {
        return dragged >= 0 ? dragged : !outside && overView(mouseX, mouseY) ? cutaway().wallAt(mouseX, mouseY) : -1;
    }

    private int roomAt(double mouseX, double mouseY) {
        return !outside && overView(mouseX, mouseY) ? cutaway().roomAt(mouseX, mouseY) : -1;
    }

    private void drag(double mouseX) {
        if (untouched == null) {
            return;
        }
        int by = (int) Math.round((mouseX - pulledX) / Cutaway.SCALE);
        MufflerDesign to;
        if (dragged < untouched.rooms().size() - 1) {
            to = untouched.withWall(dragged, by);
        } else { // (the end of it: longer or shorter, and it stays in the middle, so the mouse has twice as far to go)
            Room end = untouched.rooms().get(dragged);
            int whole = Mth.clamp(untouched.length() + 2 * by, MufflerDesign.SHORTEST, MufflerDesign.LONGEST);
            int room = Math.max(MufflerDesign.LEAST_ROOM, end.length() + whole - untouched.length());
            to = untouched.withRoom(dragged, end.withLength(room));
        }
        if (!to.equals(design)) {
            design = to;
        }
    }

    private void letGo() {
        if (dragged >= 0) {
            dragged = -1;
            MufflerDesign now = design;
            if (untouched != null && !untouched.equals(now)) {
                design = untouched;
                change(now);
            }
            untouched = null;
        }
        turning = false;
        holding = false;
    }

    private void press() {
        holding = true;
        tapped = true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (phase == Phase.MAKING && button == 0 && mouseY < topPos + BUTTONS_Y - 2 && mouseX >= leftPos && mouseX < leftPos + WIDTH) {
            press();
            return true;
        }
        Row row = rowAt(mouseX, mouseY);
        if (row != null && button <= 1) {
            int x = valueX(row);
            boolean left = mouseX - leftPos >= x && mouseX - leftPos < x + 10;
            row.step.accept(button == 1 || left ? -1 : 1);
            click();
            refresh();
            return true;
        }
        if (overView(mouseX, mouseY) && button <= 1) {
            int wall = wallAt(mouseX, mouseY);
            int room = roomAt(mouseX, mouseY);
            if (outside) {
                turning = true;
            } else if (wall >= 0 && button == 0) {
                dragged = wall;
                pulledX = mouseX;
                untouched = design;
            } else if (room >= 0) {
                boolean same = room == chosen;
                chosen = room;
                click();
                if (button == 1 || same && button == 0 && hasShiftDown()) { // (there's more than one way to make it something else)
                    roomRows.getFirst().step.accept(1);
                }
                refresh();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragged >= 0) {
            drag(mouseX);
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
        if (scrollY == 0.0 || phase != Phase.DRAWING) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int by = scrollY > 0.0 ? 1 : -1;
        Row row = rowAt(mouseX, mouseY);
        if (row != null) {
            row.step.accept(by);
            refresh();
            return true;
        }
        if (overView(mouseX, mouseY) && dragged < 0) {
            int room = roomAt(mouseX, mouseY);
            if (outside) {
                view.zoom(by > 0 ? 1.12F : 1.0F / 1.12F);
            } else if (room >= 0) {
                chosen = room;
                roomRows.getLast().step.accept(by);
                refresh();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (phase == Phase.MAKING && key == GLFW.GLFW_KEY_SPACE) {
            if (!holding) {
                press();
            }
            return true;
        }
        if (phase == Phase.DRAWING && key == GLFW.GLFW_KEY_Z && hasControlDown() && undo.active) {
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

    private boolean overCurve(double mouseX, double mouseY) {
        return phase == Phase.DRAWING && dragged < 0 && over(mouseX, mouseY, ROWS_X, CURVE_Y, ROWS_WIDTH, CURVE_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Row row = rowAt(mouseX, mouseY);
        if (row != null) {
            graphics.renderTooltip(font, font.split(mouseX - leftPos < valueX(row) ? say("row." + row.key + ".hint") : row.about.get(), 200), mouseX, mouseY);
            return;
        }
        if (phase != Phase.DRAWING || dragged >= 0 || turning) {
            return;
        }
        int material = materialAt(mouseX, mouseY);
        int wall = wallAt(mouseX, mouseY);
        int room = roomAt(mouseX, mouseY);
        if (material >= 0) {
            SizedIngredient wants = design.materials().get(material);
            graphics.renderComponentTooltip(font, List.of(example(wants).getHoverName(), say("carried", menu.carried(wants), wants.count()).copy().withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (wall >= 0) {
            graphics.renderTooltip(font, font.split(say(wall == design.rooms().size() - 1 ? "end.hint" : "drag.hint"), 170), mouseX, mouseY);
        } else if (room >= 0) {
            Room is = design.rooms().get(room);
            List<FormattedCharSequence> lines = new ArrayList<>(List.of(say("room.is", kind(is.kind()), MufflerText.inches(is.length() / 2.0)).getVisualOrderText()));
            lines.addAll(font.split(say("kind." + name(is.kind()) + ".hint").copy().withStyle(ChatFormatting.GRAY), 190));
            lines.addAll(font.split(say("room.hint").copy().withStyle(ChatFormatting.DARK_GRAY), 190));
            graphics.renderTooltip(font, lines, mouseX, mouseY);
        } else if (overCurve(mouseX, mouseY)) {
            int at = Mth.clamp(mouseX - leftPos - ROWS_X, 0, ROWS_WIDTH - 1);
            double hz = hertz(at + 0.5);
            List<FormattedCharSequence> lines = new ArrayList<>(List.of(say("curve.at", Math.round(hz), Math.round(known().keeps[at])).getVisualOrderText()));
            if (revs(hz) < known().peak * 1.15) {
                lines.addAll(font.split(say("curve.revs", engine.displayName(), MufflerText.revs(revs(hz))).copy().withStyle(ChatFormatting.GRAY), 200));
            }
            lines.addAll(font.split(say("curve.hint").copy().withStyle(ChatFormatting.DARK_GRAY), 200));
            graphics.renderTooltip(font, lines, mouseX, mouseY);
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
            drawView(graphics, mouseX, mouseY);
            drawRows(graphics, rows, ROWS_X, ROWS_WIDTH, TOP, mouseX, mouseY);
            drawRows(graphics, roomRows, VIEW_X, VIEW_WIDTH, ROOM_Y, mouseX, mouseY);
            drawCurve(graphics, mouseX, mouseY);
            if (noted <= 0) {
                drawFigures(graphics);
            }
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
        switch (work.stage()) {
            case PUNCH -> drawPunch(graphics, partialTick, x0, y0, x1, y1);
            case KNOCK -> drawMallet(graphics, partialTick, x0, y0, x1, y1);
            default -> drawRoller(graphics, partialTick, x0, y0, x1, y1);
        }
        graphics.disableScissor();
        if (phase == Phase.DONE) {
            drawResult(graphics);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        Component named = fit((phase == Phase.DRAWING ? design : making).displayName(), WIDTH - 24 - font.width(title));
        graphics.drawString(font, named, WIDTH - 8 - font.width(named), titleLabelY, DIM, false);
        if (phase == Phase.DRAWING && noted > 0) {
            drawFeedback(graphics, 8, FIGURES_Y, VIEW_WIDTH, 3);
        }
    }

    // ---- drawing it up ----

    private void drawView(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + VIEW_X;
        int y0 = topPos + TOP;
        int x1 = x0 + VIEW_WIDTH;
        int y1 = y0 + VIEW_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x1, y1, 0xFF6F7985, 0xFF343A42);
        graphics.enableScissor(x0, y0, x1, y1);
        if (outside) {
            view.draw(graphics, CustomParts.get(MufflerDesign.PART).with(design), x0, y0, x1, y1);
        } else {
            for (int x = x0 + 5; x < x1; x += 9) { // squared paper: an inch to each
                graphics.fill(x, y0, x + 1, y1, 0x14FFFFFF);
            }
            for (int y = y0 + 1; y < y1; y += 9) {
                graphics.fill(x0, y, x1, y + 1, 0x14FFFFFF);
            }
            int wall = wallAt(mouseX, mouseY);
            Cutaway cut = cutaway();
            graphics.drawManaged(() -> cut.draw(graphics, chosen, wall, old && design.isPacked() ? MufflerDesign.STEPS : 0));
            if (dragged >= 0) {
                Component now = dragged < design.rooms().size() - 1 ? say("dragging", MufflerText.inches(design.rooms().get(dragged).length() / 2.0), MufflerText.inches(design.rooms().get(dragged + 1).length() / 2.0))
                        : say("long", MufflerText.inches(design.length() / 2.0));
                graphics.fill(x0, y1 - 11, x1, y1, 0xC8101418);
                graphics.drawString(font, fit(now, VIEW_WIDTH - 8), x0 + 4, y1 - 9, PALE, false);
            }
        }
        graphics.disableScissor();
        MufflerPreset preset = MufflerPipes.preset(design);
        Component named = fit(preset == null ? say("own") : preset.displayName(), 80);
        graphics.drawString(font, named, x0 + 14 + (82 - font.width(named)) / 2, topPos + UNDER_Y + 4, LABEL_COLOR, false);
    }

    private void drawRows(GuiGraphics graphics, List<Row> rows, int x, int wide, int top, int mouseX, int mouseY) {
        Row hovered = rowAt(mouseX, mouseY);
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int from = leftPos + valueX(row);
            int to = leftPos + x + wide;
            int y = topPos + top + i * ROW;
            boolean lit = row == hovered;
            Component name = row.key.equals("kind") ? say("row.kind", chosen + 1, design.rooms().size()) : row.key.equals("tune") ? say("tune." + name(room().kind()))
                    : say("row." + (row.key.equals("wide") && design.shell() == Shell.ROUND ? "across" : row.key));
            graphics.drawString(font, fit(name, from - leftPos - x - 3), leftPos + x, y + 2, LABEL_COLOR, false);
            graphics.fill(from, y, to, y + ROW - 1, 0xFF555555);
            graphics.fill(from + 1, y + 1, to - 1, y + ROW - 2, lit ? 0xFFE4E8EE : 0xFFB4B9C0);
            boolean left = lit && mouseX < from + 10;
            graphics.drawString(font, "<", from + 3, y + 2, left ? 0xFF000000 : DIM, false);
            graphics.drawString(font, ">", to - 8, y + 2, lit && !left ? 0xFF000000 : DIM, false);
            Component value = fit(row.value.get(), to - from - 20);
            graphics.drawString(font, value, from + (to - from - font.width(value)) / 2, y + 2, 0xFF202020, false);
        }
    }

    /** What it keeps in of every note there is, low on the left and high on the right; and where the notes are that the engine makes at a steady speed. */
    private void drawCurve(GuiGraphics graphics, int mouseX, int mouseY) {
        int x0 = leftPos + ROWS_X;
        int y0 = topPos + CURVE_Y;
        int x1 = x0 + ROWS_WIDTH;
        int y1 = y0 + CURVE_HEIGHT;
        sunken(graphics, x0, y0, x1, y1, 0xFF1B1E23);
        Known now = known();
        for (int hz : new int[] {100, 1000}) {
            int x = x0 + (int) Math.round(along(hz));
            graphics.fill(x, y0, x + 1, y1, 0xFF333A44);
        }
        for (int db = 10; db < LOUDEST; db += 10) {
            int y = y1 - (int) Math.round(db / LOUDEST * CURVE_HEIGHT);
            graphics.fill(x0, y, x1, y + 1, 0xFF262B33);
        }
        int before = -1;
        for (int i = 0; i < ROWS_WIDTH; i++) {
            int y = Mth.clamp(y1 - 1 - (int) Math.round(now.keeps[i] / LOUDEST * CURVE_HEIGHT), y0, y1 - 1);
            graphics.fill(x0 + i, y, x0 + i + 1, y1, 0x406EC6FF);
            graphics.fill(x0 + i, before < 0 ? y : Math.min(y, before), x0 + i + 1, (before < 0 ? y : Math.max(y, before)) + 1, BLUE);
            before = y;
            if (design.isPacked() && i % 3 == 0) { // what's left of that once it's burnt out
                int then = Mth.clamp(y1 - 1 - (int) Math.round(now.after[i] / LOUDEST * CURVE_HEIGHT), y0, y1 - 1);
                graphics.fill(x0 + i, then, x0 + i + 1, then + 1, 0xFFE0916A);
            }
        }
        // The engine's own notes when it's cruising.
        double hz = MufflerPipes.cruises(engine);
        for (int i = 1; i <= 4; i++) {
            int x = x0 + (int) Math.round(along(hz * i));
            for (int y = y0 + 1; y < y1; y += 3) {
                graphics.fill(x, y, x + 1, y + 2, i == 1 ? AMBER : 0x80FFC83D);
            }
        }
        graphics.drawString(font, "100", x0 + (int) along(100) + 2, y0 + 2, 0xFF66707C, false);
        graphics.drawString(font, "1k Hz", x0 + (int) along(1000) + 2, y0 + 2, 0xFF66707C, false);
        if (overCurve(mouseX, mouseY)) {
            graphics.fill(mouseX, y0, mouseX + 1, y1, 0xC0FFFFFF);
        }
    }

    /** How fast the engine turns out on the road, about. */
    private double cruise() {
        return known().peak * MufflerPipes.CRUISE;
    }

    private static String db(float much) {
        return MufflerText.tenths(Math.round(much * 10.0) / 10.0);
    }

    /** How quiet it is, what it does to the engine, and what it weighs; or whatever's wrong with it. */
    private void drawFigures(GuiGraphics graphics) {
        Known now = known();
        int x = leftPos + VIEW_X;
        int y = topPos + FIGURES_Y;
        String like = design.like(old && design.isPacked() ? MufflerDesign.STEPS : 0);
        Component sounds = like == null ? say("like.plain") : say("like." + like);
        graphics.drawString(font, fit(design.isPacked() ? say("figures.packed", db(now.quiets), db(now.burnt), sounds) : say("figures.quiet", db(now.quiets), sounds), VIEW_WIDTH), x, y, LABEL_COLOR, false);
        String trouble = design.trouble();
        if (trouble != null) {
            graphics.drawString(font, fit(say("trouble." + trouble), VIEW_WIDTH), x, y + 10, BAD, false);
        } else {
            graphics.drawString(font, fit(say("figures.power", MufflerText.percent(now.gain), MufflerText.revs(now.peak)), VIEW_WIDTH), x, y + 10, now.gain < -0.03 ? BAD : LABEL_COLOR, false);
        }
        Room resonator = room().kind() == Kind.RESONATOR ? room() : design.rooms().stream().filter(room -> room.kind() == Kind.RESONATOR).findFirst().orElse(null);
        Component third = resonator == null ? say("figures.size", MufflerText.inches(design.length() / 2.0), MufflerText.tenths(design.mass()))
                : say("figures.resonator", swallows(resonator), MufflerText.revs(revs(swallows(resonator))));
        graphics.drawString(font, fit(third, VIEW_WIDTH), x, y + 20, LABEL_COLOR, false);
    }

    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (Util.getMillis() / 1200L % items.length)];
    }

    private void drawMaterials(GuiGraphics graphics) {
        int x = leftPos + 8;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : design.materials()) {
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

    // ---- making it ----

    /** A line or two of help along the bottom of the view. */
    private void caption(GuiGraphics graphics, Component text, int x0, int x1, int y1, int color) {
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

    private void heading(GuiGraphics graphics, Component text, Component done, int x0, int y0, int x1) {
        graphics.drawString(font, text, x0 + 8, y0 + 6, PALE, false);
        graphics.drawString(font, done, x1 - 8 - font.width(done), y0 + 6, MUTED_ON_DARK, false);
    }

    private static void block(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        if (x1 > x0 && y1 > y0) {
            Ink.patch(graphics, x0, y0, x0, y1, x1, y1, x1, y0, color);
        }
    }

    /** A round thing seen from its side, lying between two heights, with the light on the top of it. */
    private static void rod(GuiGraphics graphics, float x0, float x1, float cy, float half, int color) {
        float[] lights = {0.62F, 0.92F, 1.18F, 1.06F, 0.86F, 0.64F, 0.44F};
        for (int i = 0; i < lights.length; i++) {
            float a = -half + 2.0F * half * i / lights.length;
            block(graphics, x0, cy + a, x1, cy + a + 2.0F * half / lights.length + 0.3F, Ink.shade(color, lights[i]));
        }
    }

    /** The pipe going by under the punch: chalk where a hole's to go, and holes where they went. */
    private void drawPunch(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        heading(graphics, say("stage.punch"), say("hole", Math.min(work.hole() + 1, work.holes()), work.holes()), x0, y0, x1);
        float cx = (x0 + x1) / 2.0F;
        float cy = (y0 + y1) / 2.0F + 14.0F;
        float half = 9.0F + making.inches() * 3.0F;
        float each = 4.2F; // (how far it goes in a step)
        float gone = Mth.lerp(partialTick, goneBefore, work.gone());
        // The punch is down for a moment after it's been let fall.
        float since = work.struck() + partialTick;
        float down = since < 5.0F ? 1.0F - since / 5.0F : 0.0F;
        graphics.drawManaged(() -> {
            // The bed it lies on, and what it's rolled along by.
            block(graphics, x0, cy + half + 5.0F, x1, cy + half + 12.0F, 0xFF3B424C);
            block(graphics, x0, cy + half + 5.0F, x1, cy + half + 6.0F, 0xFF66707C);
            for (int i = 0; i < 9; i++) {
                float x = x0 + 24.0F + i * 40.0F;
                Ink.disc(graphics, x, cy + half + 4.0F, 4.5F, 0xFF7C8693);
                float turn = gone * each / 4.5F + i;
                Ink.line(graphics, x, cy + half + 4.0F, x + 3.6F * Mth.cos(-turn), cy + half + 4.0F + 3.6F * Mth.sin(-turn), 1.2F, 0xFF2A2F37);
            }
            float first = cx + (work.mark(0) - 18.0F - gone) * each;
            float end = cx + (work.mark(work.holes() - 1) + 16.0F - gone) * each;
            rod(graphics, Math.max(x0, first), Math.min(x1, end), cy, half, 0xFFB9BFC8);
            for (int i = 0; i < work.holes(); i++) {
                float x = cx + (work.mark(i) - gone) * each;
                if (x < x0 - 10.0F || x > x1 + 10.0F) {
                    continue;
                }
                // Chalk, across it and a ring where the hole goes.
                boolean next = i == work.hole();
                int chalk = next ? AMBER : 0xFFF2F4F7;
                Ink.line(graphics, x, cy - half + 1.0F, x, cy + half - 1.0F, 1.0F, chalk & 0x90FFFFFF);
                Ink.arc(graphics, x, cy - half * 0.25F, 5.4F, 6.6F, 0.0F, 1.0F, chalk);
                if (i < work.hole()) {
                    float off = work.missed(i);
                    if (Float.isNaN(off)) {
                        Ink.line(graphics, x - 4.0F, cy - half * 0.25F - 4.0F, x + 4.0F, cy - half * 0.25F + 4.0F, 1.6F, RED);
                        Ink.line(graphics, x - 4.0F, cy - half * 0.25F + 4.0F, x + 4.0F, cy - half * 0.25F - 4.0F, 1.6F, RED);
                    } else {
                        Ink.disc(graphics, x + off * each, cy - half * 0.25F, 4.6F, 0xFF14161A);
                        Ink.arc(graphics, x + off * each, cy - half * 0.25F, 4.6F, 5.4F, 0.0F, 1.0F, Math.abs(off) <= 1.0F ? GREEN : 0xFFE0916A);
                    }
                }
            }
            // The press it's under.
            block(graphics, cx - 34.0F, y0 + 20.0F, cx - 26.0F, cy + half + 12.0F, 0xFF2F353E);
            block(graphics, cx + 26.0F, y0 + 20.0F, cx + 34.0F, cy + half + 12.0F, 0xFF2F353E);
            block(graphics, cx - 40.0F, y0 + 18.0F, cx + 40.0F, y0 + 32.0F, 0xFF8E2A2A);
            block(graphics, cx - 40.0F, y0 + 18.0F, cx + 40.0F, y0 + 20.0F, 0xFFC04A44);
            float tip = Mth.lerp(down, cy - half - 13.0F, cy - half * 0.25F);
            block(graphics, cx - 11.0F, y0 + 32.0F, cx + 11.0F, tip - 14.0F, 0xFF98A1AD);
            block(graphics, cx - 11.0F, y0 + 32.0F, cx - 7.0F, tip - 14.0F, 0xFFD6DBE2);
            block(graphics, cx - 8.0F, tip - 14.0F, cx + 8.0F, tip - 9.0F, 0xFF4B535E);
            block(graphics, cx - 4.6F, tip - 9.0F, cx + 4.6F, tip, 0xFFDDE2E9);
            block(graphics, cx + 1.5F, tip - 9.0F, cx + 4.6F, tip, 0xFF9199A5);
            // Right under it.
            for (float y = tip + 1.0F; y < cy + half; y += 4.0F) {
                block(graphics, cx - 0.5F, y, cx + 0.5F, y + 2.0F, 0xB0FFFFFF);
            }
        });
        Component said = null;
        int color = PALE;
        if (lastHole >= 0 && work.gone() - work.mark(lastHole) < 24.0F) {
            float off = work.missed(lastHole);
            said = say(Float.isNaN(off) ? "hole.missed" : Math.abs(off) <= 1.0F ? "hole.good" : off < 0.0F ? "hole.early" : "hole.late");
            color = Float.isNaN(off) ? RED : Math.abs(off) <= 1.0F ? GREEN : AMBER;
        }
        if (said != null) {
            graphics.drawString(font, said, (int) cx + 46, y0 + 22, color, false);
        }
        caption(graphics, say("punch.how"), x0, x1, y1, PALE);
    }

    /** The muffler stood on its end with the mallet over it, and what's going in as far as it's got. */
    private void drawMallet(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        int which = Math.min(work.knock(), work.knocks() - 1);
        boolean packs = work.packs(which);
        heading(graphics, say(packs ? "stage.pack" : "stage.wall"), say("knock", which + 1, work.knocks()), x0, y0, x1);
        float cx = (x0 + x1) / 2.0F - 46.0F;
        float top = y0 + 52.0F;
        float bottom = y1 - 34.0F;
        float half = 24.0F + making.wide() * 2.4F;
        float r = 4.0F + making.inches() * 3.4F;
        float deep = bottom - top - 4.0F;
        float mark = top + work.depth(which) * deep;
        float in = top + Mth.lerp(partialTick, Math.min(inBefore, work.in()), work.in()) * deep;
        float power = holding ? Mth.lerp(partialTick, Math.min(powerBefore, work.power()), work.power()) : 0.0F;
        float since = work.struck() + partialTick;
        int shell = 0xFF000000 | making.metal().color;
        int fluff = switch (making.packing()) {
            case FIBERGLASS -> 0xFFE9C6CE;
            case STEEL_WOOL -> 0xFF9AA1AC;
            case BASALT -> 0xFF8C7B62;
            case WOOL -> 0xFFF0EBDD;
        };
        graphics.drawManaged(() -> {
            block(graphics, x0, bottom + 3.0F, x1, y1, 0xFF4A3524);
            block(graphics, x0, bottom + 3.0F, x1, bottom + 5.0F, 0xFF7A5A3C);
            block(graphics, cx - half - 3.0F, top, cx + half + 3.0F, bottom + 3.0F, Ink.shade(shell, 0.7F));
            block(graphics, cx - half - 3.0F, top, cx - half, bottom + 3.0F, Ink.shade(shell, 1.15F));
            block(graphics, cx - half, top, cx + half, bottom, 0xFF1E2228);
            // How far it's to go, and what's near enough.
            block(graphics, cx - half, mark - MufflerWork.NEAR * deep, cx + half, mark + MufflerWork.NEAR * deep, 0x503F8A56);
            block(graphics, cx - half, mark - 0.5F, cx + half, mark + 0.5F, GREEN);
            if (packs) {
                // It's squashed from the top down: the further it's in, the closer it lies.
                int rows = 11;
                for (int side = -1; side <= 1; side += 2) {
                    for (int row = 0; row < rows; row++) {
                        float y = in + (bottom - in) * (row + 0.5F) / rows;
                        for (float x = r + 3.0F; x < half - 2.0F; x += 5.0F) {
                            float rough = ((row * 37 + (int) x * 11 + side) * 7919 >>> 4 & 31) / 31.0F;
                            Ink.line(graphics, cx + side * x - 2.4F, y - 1.0F + rough, cx + side * x + 2.4F, y + 1.0F - rough, 2.2F, Ink.shade(fluff, 0.6F + 0.4F * rough));
                        }
                    }
                }
            }
            // The plate that's struck: what tamps the packing, or the wall itself.
            block(graphics, cx - half + 1.0F, in - 3.0F, cx + half - 1.0F, in, packs ? 0xFF8A6A48 : Ink.shade(shell, 1.1F));
            block(graphics, cx - half + 1.0F, in - 1.0F, cx + half - 1.0F, in, packs ? 0xFF5E4630 : Ink.shade(shell, 0.6F));
            for (int side = -1; side <= 1; side += 2) { // (what it's struck by way of)
                block(graphics, cx + side * (r + 7.0F) - 2.0F, top - 14.0F + (in - top), cx + side * (r + 7.0F) + 2.0F, in - 3.0F, 0xFF7C8693);
            }
            block(graphics, cx - r - 11.0F, top - 18.0F + (in - top), cx + r + 11.0F, top - 14.0F + (in - top), 0xFF98A1AD);
            // Its pipe, up the middle.
            block(graphics, cx - r, top - 6.0F, cx + r, bottom, 0xFF8E95A0);
            block(graphics, cx - r, top - 6.0F, cx - r * 0.4F, bottom, 0xFFC2C8D1);
            block(graphics, cx + r * 0.5F, top - 6.0F, cx + r, bottom, 0xFF666D78);
            for (float y = top + 4.0F; y < bottom; y += 9.0F) {
                Ink.disc(graphics, cx, y, 1.6F, 0xFF1E2228);
            }
            // The mallet: back as far as it's wound up, and down for a moment once it's let go.
            float falls = since < 3.0F ? 1.0F : 0.0F;
            float lift = falls > 0.0F ? 0.0F : 8.0F + 26.0F * power;
            float my = top - 18.0F + (in - top) - lift;
            float lean = 0.12F + 0.5F * power;
            float hx = cx + 86.0F;
            float hy = my + 6.0F + 40.0F * lean;
            Ink.line(graphics, cx + 4.0F, my - 7.0F, hx, hy, 4.0F, 0xFF9C7446);
            Ink.line(graphics, cx + 4.0F, my - 8.2F, hx, hy - 1.2F, 1.2F, 0xFFC79A62);
            block(graphics, cx - 13.0F, my - 14.0F, cx + 13.0F, my, 0xFF3A3F48);
            block(graphics, cx - 13.0F, my - 14.0F, cx + 13.0F, my - 11.0F, 0xFF5B6470);
            block(graphics, cx - 15.0F, my - 3.0F, cx + 15.0F, my, 0xFFB0372F);
            // How hard it'd hit.
            float gx = x1 - 40.0F;
            block(graphics, gx - 1.0F, top - 1.0F, gx + 13.0F, bottom + 1.0F, 0xFF0E1013);
            for (int i = 0; i < 20; i++) {
                float y = bottom - (i + 1) * (bottom - top) / 20.0F;
                boolean lit = power * 20.0F > i + 0.5F;
                int hue = i < 9 ? GREEN : i < 15 ? AMBER : RED;
                block(graphics, gx, y + 0.8F, gx + 12.0F, y + (bottom - top) / 20.0F - 0.4F, lit ? hue : Ink.shade(hue, 0.22F));
            }
            // How far the last blow drove it: something to go by.
            if (work.blows() > 0) {
                float from = in - work.lastBlow() * deep;
                float bx = cx + half + 12.0F;
                block(graphics, bx - 1.0F, from, bx + 1.0F, in, 0xFFE8EBEF);
                block(graphics, bx - 4.0F, from - 0.5F, bx + 4.0F, from + 0.5F, 0xFFE8EBEF);
                block(graphics, bx - 4.0F, in - 0.5F, bx + 4.0F, in + 0.5F, 0xFFE8EBEF);
            }
        });
        if (work.blows() > 0) {
            graphics.drawString(font, say("last_blow"), (int) (cx + half + 20.0F), (int) (in - work.lastBlow() * deep / 2.0F) - 4, MUTED_ON_DARK, false);
        } else if (work.isPaused() && work.knock() > 0 && work.knock() < work.knocks()) {
            float over = work.end(work.knock() - 1) - work.depth(work.knock() - 1);
            graphics.drawString(font, say(over > MufflerWork.NEAR ? "knock.over" : "knock.good"), (int) (cx + half + 14.0F), (int) top + 10, over > MufflerWork.NEAR ? RED : GREEN, false);
        }
        Component hard = say("power");
        graphics.drawString(font, hard, (int) (x1 - 34.0F - font.width(hard) / 2.0F), (int) top - 12, MUTED_ON_DARK, false);
        caption(graphics, say(packs ? "pack.how" : "wall.how"), x0, x1, y1, PALE);
    }

    /** Where {@code share} of the way round the muffler's end is, from its middle, for one {@code half} as wide. */
    private float[] rim(float share, float w, float h) {
        double turn = 2.0 * Math.PI * share;
        double sin = Math.sin(turn);
        double cos = Math.cos(turn);
        // (Rounder or squarer: each is as far out as a curve of this kind goes.)
        double square = switch (making.shell()) {
            case ROUND -> 2.0;
            case OVAL -> 2.5;
            case BOX -> 7.0;
        };
        double far = Math.pow(Math.pow(Math.abs(sin) / w, square) + Math.pow(Math.abs(cos) / h, square), -1.0 / square);
        return new float[] {(float) (sin * far), (float) (-cos * far)};
    }

    /** The end being rolled on: how far round it's got, and how hard the roller's pushing against how hard it should. */
    private void drawRoller(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        float run = Math.min(MufflerWork.SEAM, work.run() + (work.isPaused() || work.isOver() ? 0.0F : partialTick));
        heading(graphics, say("stage.roll"), say("round", Math.round(100.0F * run / MufflerWork.SEAM)), x0, y0, x1);
        float cx = x0 + 92.0F;
        float cy = (y0 + y1) / 2.0F;
        float scale = Math.min(66.0F / making.wide(), 48.0F / making.tall()) * (making.shell() == Shell.ROUND ? 1.0F : 1.05F);
        float w = making.wide() * scale;
        float h = making.tall() * scale;
        int metal = 0xFF000000 | (making.metal() == MufflerDesign.Metal.CARBON ? MufflerDesign.Metal.TITANIUM : making.metal()).color;
        float push = Mth.lerp(partialTick, pushBefore, work.push());
        int gx0 = x0 + 190;
        int gx1 = x1 - 10;
        int gy0 = y0 + 26;
        int gy1 = y1 - 36;
        float ahead = 52.0F;
        float behind = 34.0F;
        graphics.drawManaged(() -> {
            int around = 64;
            for (int i = 0; i < around; i++) { // the plate on the end of it, as a fan
                float[] a = rim((float) i / around, w, h);
                float[] b = rim((i + 1.0F) / around, w, h);
                float light = 0.62F + 0.22F * (1.0F - (a[1] / h + 1.0F) / 2.0F);
                Ink.patch(graphics, cx, cy, cx, cy, cx + a[0], cy + a[1], cx + b[0], cy + b[1], Ink.shade(metal, light));
                float[] c = rim((float) i / around, w * 0.8F, h * 0.8F);
                float[] d = rim((i + 1.0F) / around, w * 0.8F, h * 0.8F);
                Ink.line(graphics, cx + c[0], cy + c[1], cx + d[0], cy + d[1], 1.2F, Ink.shade(metal, 0.5F));
            }
            float neck = making.inches() * scale;
            Ink.disc(graphics, cx, cy, neck + 2.0F, Ink.shade(metal, 1.1F));
            Ink.disc(graphics, cx, cy, neck, 0xFF14161A);
            // The seam: shut as far as it's been round, and what kind of a job that was.
            for (int i = 0; i < MufflerWork.SEAM; i++) {
                float[] a = rim((float) i / MufflerWork.SEAM, w, h);
                float[] b = rim((i + 1.3F) / MufflerWork.SEAM, w, h);
                int color = Ink.shade(metal, 0.36F);
                if (i < work.run()) {
                    float off = work.push(i) - work.wants((float) i / MufflerWork.SEAM);
                    color = i < 12 || Math.abs(off) <= work.easy() ? Ink.shade(metal, 1.15F) : off > 0.0F ? RED : BLUE;
                }
                Ink.line(graphics, cx + a[0], cy + a[1], cx + b[0], cy + b[1], i < work.run() ? 4.0F : 2.0F, color);
            }
            float[] at = rim(run / MufflerWork.SEAM, w + 9.0F - 3.0F * push, h + 9.0F - 3.0F * push);
            Ink.line(graphics, cx + at[0], cy + at[1], cx + at[0] * 1.5F, cy + at[1] * 1.5F, 6.0F, 0xFF4B535E);
            Ink.disc(graphics, cx + at[0], cy + at[1], 7.0F, 0xFFD6DBE2);
            Ink.disc(graphics, cx + at[0], cy + at[1], 4.5F, 0xFF8E95A0);
            float turn = run * 0.6F;
            Ink.line(graphics, cx + at[0] - 4.0F * Mth.cos(turn), cy + at[1] - 4.0F * Mth.sin(turn), cx + at[0] + 4.0F * Mth.cos(turn), cy + at[1] + 4.0F * Mth.sin(turn), 1.3F, 0xFF3B424C);
            // How hard it should push, coming in from the right, and how hard it does.
            block(graphics, gx0 - 1.0F, gy0 - 1.0F, gx1 + 1.0F, gy1 + 1.0F, 0xFF0E1013);
            float tall = gy1 - gy0;
            for (int x = gx0; x < gx1; x += 2) {
                float step = run + Mth.lerp((float) (x - gx0) / (gx1 - gx0), -behind, ahead);
                if (step < 0.0F || step > MufflerWork.SEAM) {
                    continue;
                }
                float wants = work.wants(step / MufflerWork.SEAM);
                float a = gy1 - Math.min(1.0F, wants + work.easy()) * tall;
                float b = gy1 - Math.max(0.0F, wants - work.easy()) * tall;
                block(graphics, x, a, x + 2.0F, b, step < run ? 0x603F8A56 : 0xC03F8A56);
                block(graphics, x, a, x + 2.0F, a + 1.0F, 0xFF7BD88F);
                block(graphics, x, b - 1.0F, x + 2.0F, b, 0xFF7BD88F);
            }
            float here = Mth.lerp(behind / (behind + ahead), gx0, gx1);
            float each = (gx1 - gx0) / (behind + ahead);
            for (int i = Math.max(1, work.run() - (int) behind); i < work.run(); i++) {
                float xa = here - (run - i + 1.0F) * each;
                float ya = gy1 - work.push(i - 1) * tall;
                Ink.line(graphics, Math.max(gx0, xa), ya, Math.max(gx0, xa + each), gy1 - work.push(i) * tall, 1.4F, 0xFFE8EBEF);
            }
            float off = push - work.wants(Math.min(1.0F, run / MufflerWork.SEAM));
            int hue = Math.abs(off) <= work.easy() ? GREEN : off > 0.0F ? RED : BLUE;
            block(graphics, here - 0.5F, gy0, here + 0.5F, gy1, 0x60FFFFFF);
            Ink.disc(graphics, here, gy1 - push * tall, 4.6F, 0xFF14161A);
            Ink.disc(graphics, here, gy1 - push * tall, 3.4F, hue);
        });
        graphics.drawString(font, say("harder"), gx0 + 3, gy0 + 3, MUTED_ON_DARK, false);
        graphics.drawString(font, say("softer"), gx0 + 3, gy1 - 10, MUTED_ON_DARK, false);
        caption(graphics, say("roll.how"), x0, x1, y1, PALE);
    }

    private void drawResult(GuiGraphics graphics) {
        int score = menu.result();
        Component head = Component.translatable("gui.reikocars.machine.score", score);
        int half = 124;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(say("verdict." + verdict), half * 2 - 20));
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
